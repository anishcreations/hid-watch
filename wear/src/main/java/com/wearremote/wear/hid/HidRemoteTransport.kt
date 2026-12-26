package com.wearremote.wear.hid

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothClass
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothHidDevice
import android.bluetooth.BluetoothHidDeviceAppSdpSettings
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.wearremote.wear.model.BondedHost
import com.wearremote.wear.model.ConnectionState
import com.wearremote.wear.model.HidDiagnostics
import com.wearremote.wear.model.NavAction
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@SuppressLint("MissingPermission")
class HidRemoteTransport(
    private val context: Context
) : RemoteTransport {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val bluetoothManager = context.getSystemService(BluetoothManager::class.java)
    private val bluetoothAdapter: BluetoothAdapter? get() = bluetoothManager?.adapter

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val hidExecutor: ExecutorService = Executors.newSingleThreadExecutor()
    private val keySendMutex = Mutex()

    private var hidDevice: BluetoothHidDevice? = null
    private var activeDevice: BluetoothDevice? = null
    private var connectingDevice: BluetoothDevice? = null
    private var pendingHost: BondedHost? = null
    private var proxyTimeoutJob: Job? = null
    private var connectTimeoutJob: Job? = null
    private var started = false

    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Initializing)
    override val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    private val _bondedHosts = MutableStateFlow<List<BondedHost>>(emptyList())
    override val bondedHosts: StateFlow<List<BondedHost>> = _bondedHosts.asStateFlow()

    private val _diagnostics = MutableStateFlow(HidDiagnostics())
    override val diagnostics: StateFlow<HidDiagnostics> = _diagnostics.asStateFlow()

    private val hidCallback = object : BluetoothHidDevice.Callback() {
        override fun onAppStatusChanged(pluggedDevice: BluetoothDevice?, registered: Boolean) {
            _diagnostics.update {
                it.copy(
                    sdpRegistered = registered,
                    lastCallbackEvent = "App registered=$registered"
                )
            }
            if (!registered) {
                if (_connectionState.value !is ConnectionState.HidUnavailable) {
                    _connectionState.value = ConnectionState.Disconnected("HID app unregistered")
                }
                return
            }

            val pending = pendingHost
            if (pending != null) {
                pendingHost = null
                connectByAddress(pending.address, pending)
                return
            }

            if (pluggedDevice != null) {
                activeDevice = pluggedDevice
                val host = pluggedDevice.toBondedHost()
                _connectionState.value = ConnectionState.Connected(host)
                saveLastHostAddress(host.address)
            } else if (_connectionState.value is ConnectionState.Initializing) {
                _connectionState.value = ConnectionState.Disconnected()
            }
        }

        override fun onConnectionStateChanged(device: BluetoothDevice, state: Int) {
            val host = device.toBondedHost()
            val stateName = when (state) {
                BluetoothProfile.STATE_CONNECTED -> "CONNECTED"
                BluetoothProfile.STATE_CONNECTING -> "CONNECTING"
                BluetoothProfile.STATE_DISCONNECTING -> "DISCONNECTING"
                BluetoothProfile.STATE_DISCONNECTED -> "DISCONNECTED"
                else -> "STATE_$state"
            }
            _diagnostics.update {
                it.copy(lastCallbackEvent = "${host.name}: $stateName")
            }

            when (state) {
                BluetoothProfile.STATE_CONNECTING -> {
                    connectingDevice = device
                    _connectionState.value = ConnectionState.Connecting(host)
                }
                BluetoothProfile.STATE_CONNECTED -> {
                    connectTimeoutJob?.cancel()
                    connectingDevice = null
                    activeDevice = device
                    saveLastHostAddress(host.address)
                    _connectionState.value = ConnectionState.Connected(host)
                }
                BluetoothProfile.STATE_DISCONNECTED -> {
                    connectTimeoutJob?.cancel()
                    if (connectingDevice?.address == device.address) {
                        connectingDevice = null
                    }
                    if (activeDevice?.address == device.address) {
                        activeDevice = null
                    }
                    _connectionState.value = ConnectionState.Disconnected()
                }
            }
        }

        override fun onGetReport(device: BluetoothDevice, type: Byte, id: Byte, bufferSize: Int) {
            try {
                val report = HidDescriptor.zeroReportFor(id.toInt())
                hidDevice?.replyReport(device, type, id, report)
            } catch (_: Throwable) {
                // Ignore if device disconnected mid-callback
            }
        }

        override fun onSetProtocol(device: BluetoothDevice, protocol: Byte) {
            _diagnostics.update {
                it.copy(lastCallbackEvent = "Protocol=${protocol.toInt()}")
            }
        }

        override fun onSetReport(device: BluetoothDevice, type: Byte, id: Byte, data: ByteArray) {
            _diagnostics.update {
                it.copy(lastCallbackEvent = "SetReport id=${id.toInt()}")
            }
        }
    }

    private val profileListener = object : BluetoothProfile.ServiceListener {
        override fun onServiceConnected(profile: Int, proxy: BluetoothProfile) {
            if (profile != BluetoothProfile.HID_DEVICE) return
            proxyTimeoutJob?.cancel()
            val deviceProxy = proxy as? BluetoothHidDevice
            hidDevice = deviceProxy
            _diagnostics.update {
                it.copy(
                    profileProxyReady = deviceProxy != null,
                    lastCallbackEvent = "HID proxy connected"
                )
            }
            if (deviceProxy == null) {
                _connectionState.value = ConnectionState.HidUnavailable(
                    "HID Device profile proxy was null."
                )
                return
            }

            val sdp = BluetoothHidDeviceAppSdpSettings(
                "Wear Remote",
                "Bluetooth Mouse & Keyboard",
                "WearRemote",
                BluetoothHidDevice.SUBCLASS1_COMBO,
                HidDescriptor.DESCRIPTOR
            )
            val registered = try {
                deviceProxy.registerApp(sdp, null, null, hidExecutor, hidCallback)
            } catch (t: Throwable) {
                _connectionState.value = ConnectionState.HidUnavailable(
                    "Failed to register HID app: ${t.message ?: "unknown error"}"
                )
                false
            }
            if (!registered) {
                _diagnostics.update { it.copy(lastCallbackEvent = "registerApp returned false") }
            }
        }

        override fun onServiceDisconnected(profile: Int) {
            if (profile != BluetoothProfile.HID_DEVICE) return
            hidDevice = null
            activeDevice = null
            _diagnostics.update {
                it.copy(
                    profileProxyReady = false,
                    sdpRegistered = false,
                    lastCallbackEvent = "HID proxy disconnected"
                )
            }
            _connectionState.value = ConnectionState.Disconnected("HID service disconnected")
        }
    }

    override fun start() {
        if (!hasBluetoothConnectPermission()) {
            _connectionState.value = ConnectionState.PermissionRequired
            return
        }

        val adapter = bluetoothAdapter
        if (adapter == null) {
            _connectionState.value = ConnectionState.HidUnavailable("No Bluetooth adapter found.")
            return
        }
        if (!adapter.isEnabled) {
            _connectionState.value = ConnectionState.BluetoothDisabled
            return
        }

        refreshBondedHosts()

        if (started && hidDevice != null) {
            return
        }
        started = true
        _connectionState.value = ConnectionState.Initializing

        val proxyRequested = adapter.getProfileProxy(
            context,
            profileListener,
            BluetoothProfile.HID_DEVICE
        )
        if (!proxyRequested) {
            _connectionState.value = ConnectionState.HidUnavailable(
                "Bluetooth HID Device profile is not enabled on this watch firmware. Phase 2 companion app mode will be needed."
            )
            return
        }

        proxyTimeoutJob?.cancel()
        proxyTimeoutJob = scope.launch {
            delay(PROXY_TIMEOUT_MS)
            if (hidDevice == null && _connectionState.value is ConnectionState.Initializing) {
                _connectionState.value = ConnectionState.HidUnavailable(
                    "Bluetooth HID Device profile timed out. Phase 2 companion app mode will be needed."
                )
            }
        }
    }

    override fun stop() {
        proxyTimeoutJob?.cancel()
        val adapter = bluetoothAdapter
        val currentHid = hidDevice
        val currentDevice = activeDevice
        if (currentHid != null && hasBluetoothConnectPermission()) {
            try {
                if (currentDevice != null) {
                    currentHid.disconnect(currentDevice)
                }
                currentHid.unregisterApp()
            } catch (_: Throwable) {
                // Best-effort cleanup
            }
            try {
                adapter?.closeProfileProxy(BluetoothProfile.HID_DEVICE, currentHid)
            } catch (_: Throwable) {
                // Best-effort cleanup
            }
        }
        hidDevice = null
        activeDevice = null
        started = false
    }

    override fun refreshBondedHosts() {
        if (!hasBluetoothConnectPermission()) {
            _bondedHosts.value = emptyList()
            return
        }
        val adapter = bluetoothAdapter ?: return
        val lastAddress = prefs.getString(KEY_LAST_HOST_ADDRESS, null)
        val devices = adapter.bondedDevices.orEmpty()
            .map { it.toBondedHost() }
            .sortedWith(
                compareByDescending<BondedHost> { it.address == lastAddress }
                    .thenByDescending { it.isPhone }
                    .thenBy { it.name.lowercase() }
            )
        _bondedHosts.value = devices
    }

    override fun connect(host: BondedHost) {
        if (!hasBluetoothConnectPermission()) {
            _connectionState.value = ConnectionState.PermissionRequired
            return
        }
        val currentHid = hidDevice
        if (currentHid == null || !_diagnostics.value.sdpRegistered) {
            pendingHost = host
            _connectionState.value = ConnectionState.Connecting(host)
            start()
            return
        }
        connectByAddress(host.address, host)
    }

    private fun connectByAddress(address: String, host: BondedHost) {
        val adapter = bluetoothAdapter ?: return
        val currentHid = hidDevice ?: return
        val target = adapter.bondedDevices?.firstOrNull { it.address == address }
            ?: run {
                _connectionState.value = ConnectionState.Disconnected("Device not paired")
                return
            }

        _connectionState.value = ConnectionState.Connecting(host)
        connectingDevice = target
        val initiated = try {
            currentHid.connect(target)
        } catch (t: Throwable) {
            connectingDevice = null
            _connectionState.value = ConnectionState.Disconnected(t.message ?: "Connect failed")
            false
        }
        if (!initiated) {
            connectingDevice = null
            _connectionState.value = ConnectionState.Disconnected(
                "Could not connect to ${host.name}. Make sure Bluetooth is on and screen is awake."
            )
            return
        }

        connectTimeoutJob?.cancel()
        connectTimeoutJob = scope.launch {
            delay(CONNECT_TIMEOUT_MS)
            if (_connectionState.value is ConnectionState.Connecting && activeDevice == null) {
                disconnect()
                _connectionState.value = ConnectionState.Disconnected(
                    "Timed out connecting to ${host.name}. Tap to retry."
                )
            }
        }
    }

    override fun disconnect() {
        connectTimeoutJob?.cancel()
        pendingHost = null
        val currentHid = hidDevice
        val target = activeDevice ?: connectingDevice
        if (currentHid != null && target != null && hasBluetoothConnectPermission()) {
            try {
                currentHid.disconnect(target)
            } catch (_: Throwable) {
                // Ignore
            }
        }
        activeDevice = null
        connectingDevice = null
        _connectionState.value = ConnectionState.Disconnected()
    }

    override fun moveMouse(dx: Int, dy: Int, buttons: Int, wheel: Int, hWheel: Int) {
        if (dx == 0 && dy == 0 && wheel == 0 && hWheel == 0 && buttons == 0) return
        sendRawReport(
            HidDescriptor.REPORT_ID_MOUSE,
            HidReportBuilder.mouseReport(buttons, dx, dy, wheel, hWheel)
        )
    }

    override fun clickMouse(buttonMask: Int) {
        scope.launch {
            keySendMutex.withLock {
                sendRawReport(
                    HidDescriptor.REPORT_ID_MOUSE,
                    HidReportBuilder.mouseReport(buttonMask, 0, 0, 0)
                )
                delay(CLICK_HOLD_MS)
                sendRawReport(
                    HidDescriptor.REPORT_ID_MOUSE,
                    HidReportBuilder.mouseReport(0, 0, 0, 0)
                )
            }
        }
    }

    override fun setMouseButtons(buttons: Int) {
        sendRawReport(
            HidDescriptor.REPORT_ID_MOUSE,
            HidReportBuilder.mouseReport(buttons, 0, 0, 0, 0)
        )
    }

    override fun sendTouch(touching: Boolean, x: Int, y: Int) {
        sendRawReport(
            HidDescriptor.REPORT_ID_TOUCH,
            HidReportBuilder.touchReport(touching, x, y)
        )
    }

    override suspend fun sendNavAction(action: NavAction) {
        keySendMutex.withLock {
            when (action) {
                NavAction.BACK -> sendConsumerKey(HidKeyMap.CONSUMER_BACK)
                NavAction.HOME -> sendConsumerKey(HidKeyMap.CONSUMER_HOME)
                NavAction.WAKE_SCREEN -> sendConsumerKey(HidKeyMap.CONSUMER_POWER)
                NavAction.RECENTS -> sendKeyStroke(HidKeyMap.MOD_LEFT_GUI, HidKeyMap.KEY_TAB)
                NavAction.QUICK_SWITCH_APP -> sendKeyStroke(HidKeyMap.MOD_LEFT_ALT, HidKeyMap.KEY_TAB)
                NavAction.UP -> sendKeyStroke(HidKeyMap.MOD_NONE, HidKeyMap.KEY_UP)
                NavAction.DOWN -> sendKeyStroke(HidKeyMap.MOD_NONE, HidKeyMap.KEY_DOWN)
                NavAction.LEFT -> sendKeyStroke(HidKeyMap.MOD_NONE, HidKeyMap.KEY_LEFT)
                NavAction.RIGHT -> sendKeyStroke(HidKeyMap.MOD_NONE, HidKeyMap.KEY_RIGHT)
                NavAction.OK, NavAction.ENTER -> sendKeyStroke(HidKeyMap.MOD_NONE, HidKeyMap.KEY_ENTER)
                NavAction.BACKSPACE -> sendKeyStroke(HidKeyMap.MOD_NONE, HidKeyMap.KEY_BACKSPACE)
                NavAction.SPACE -> sendKeyStroke(HidKeyMap.MOD_NONE, HidKeyMap.KEY_SPACE)
                NavAction.TAB -> sendKeyStroke(HidKeyMap.MOD_NONE, HidKeyMap.KEY_TAB)
                NavAction.ESCAPE -> sendKeyStroke(HidKeyMap.MOD_NONE, HidKeyMap.KEY_ESC)
            }
        }
    }

    override suspend fun sendText(text: String) {
        if (text.isEmpty()) return
        keySendMutex.withLock {
            for (ch in text) {
                val stroke = HidKeyMap.forChar(ch) ?: continue
                sendKeyStroke(stroke.modifier, stroke.keyCode)
            }
        }
    }

    private suspend fun sendKeyStroke(modifier: Byte, keyCode: Byte) {
        sendRawReport(
            HidDescriptor.REPORT_ID_KEYBOARD,
            HidReportBuilder.keyboardReport(modifier, keyCode)
        )
        delay(KEY_HOLD_MS)
        sendRawReport(
            HidDescriptor.REPORT_ID_KEYBOARD,
            HidReportBuilder.keyboardReleaseReport()
        )
        delay(INTER_KEY_GAP_MS)
    }

    private suspend fun sendConsumerKey(usage: Int) {
        sendRawReport(
            HidDescriptor.REPORT_ID_CONSUMER,
            HidReportBuilder.consumerReport(usage)
        )
        delay(KEY_HOLD_MS)
        sendRawReport(
            HidDescriptor.REPORT_ID_CONSUMER,
            HidReportBuilder.consumerReleaseReport()
        )
        delay(INTER_KEY_GAP_MS)
    }

    private fun sendRawReport(reportId: Int, payload: ByteArray) {
        val currentHid = hidDevice ?: return
        val target = activeDevice ?: return
        if (!hasBluetoothConnectPermission()) return
        try {
            currentHid.sendReport(target, reportId, payload)
        } catch (_: Throwable) {
            // Ignore transient send errors when link drops
        }
    }

    private fun hasBluetoothConnectPermission(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.BLUETOOTH_CONNECT
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun saveLastHostAddress(address: String) {
        prefs.edit().putString(KEY_LAST_HOST_ADDRESS, address).apply()
    }

    private fun BluetoothDevice.toBondedHost(): BondedHost {
        val safeName = try {
            name?.takeIf { it.isNotBlank() } ?: address
        } catch (_: SecurityException) {
            address
        }
        val isPhone = try {
            bluetoothClass?.majorDeviceClass == BluetoothClass.Device.Major.PHONE
        } catch (_: SecurityException) {
            false
        }
        return BondedHost(
            name = safeName,
            address = address,
            isPhone = isPhone
        )
    }

    private companion object {
        const val PREFS_NAME = "wear_remote_hid"
        const val KEY_LAST_HOST_ADDRESS = "last_host_address"
        const val PROXY_TIMEOUT_MS = 5000L
        const val CONNECT_TIMEOUT_MS = 10000L
        const val CLICK_HOLD_MS = 28L
        const val KEY_HOLD_MS = 20L
        const val INTER_KEY_GAP_MS = 18L
    }
}
