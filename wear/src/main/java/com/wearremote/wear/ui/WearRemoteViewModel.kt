package com.wearremote.wear.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.wearremote.wear.hid.HidRemoteTransport
import com.wearremote.wear.hid.RemoteTransport
import com.wearremote.wear.model.BondedHost
import com.wearremote.wear.model.ConnectionState
import com.wearremote.wear.model.HidDiagnostics
import com.wearremote.wear.model.NavAction
import com.wearremote.wear.model.RemoteMode
import com.wearremote.wear.model.SensitivityLevel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.hypot
import kotlin.math.roundToInt

class WearRemoteViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val transport: RemoteTransport = HidRemoteTransport(application.applicationContext)

    val connectionState: StateFlow<ConnectionState> = transport.connectionState
    val bondedHosts: StateFlow<List<BondedHost>> = transport.bondedHosts
    val diagnostics: StateFlow<HidDiagnostics> = transport.diagnostics

    private val _mode = MutableStateFlow(RemoteMode.CONNECT)
    val mode: StateFlow<RemoteMode> = _mode.asStateFlow()

    private val _sensitivity = MutableStateFlow(loadSensitivity())
    val sensitivity: StateFlow<SensitivityLevel> = _sensitivity.asStateFlow()

    private val _isDragLocked = MutableStateFlow(false)
    val isDragLocked: StateFlow<Boolean> = _isDragLocked.asStateFlow()

    private val _isSwipeMode = MutableStateFlow(false)
    val isSwipeMode: StateFlow<Boolean> = _isSwipeMode.asStateFlow()

    private val _isFullscreenPad = MutableStateFlow(false)
    val isFullscreenPad: StateFlow<Boolean> = _isFullscreenPad.asStateFlow()

    private val _lastTypedFeedback = MutableStateFlow<String?>(null)
    val lastTypedFeedback: StateFlow<String?> = _lastTypedFeedback.asStateFlow()

    private var remX = 0f
    private var remY = 0f
    private var rotaryRemainder = 0f
    private var touchActive = false
    private var touchX = 5000f
    private var touchY = 5000f
    private var wasConnected = false

    init {
        viewModelScope.launch {
            connectionState.collect { state ->
                val isConnected = state is ConnectionState.Connected
                if (isConnected && !wasConnected && _mode.value == RemoteMode.CONNECT) {
                    _mode.value = RemoteMode.TRACKPAD
                }
                if (!isConnected && _isDragLocked.value) {
                    _isDragLocked.value = false
                }
                wasConnected = isConnected
            }
        }
    }

    fun startTransport() {
        transport.start()
    }

    fun refreshHosts() {
        transport.refreshBondedHosts()
    }

    fun selectMode(newMode: RemoteMode) {
        if (_isDragLocked.value && newMode != RemoteMode.TRACKPAD) {
            releaseDragLock()
        }
        if (newMode != RemoteMode.TRACKPAD) {
            _isFullscreenPad.value = false
            onTouchSwipeEnd()
        }
        _mode.value = newMode
    }

    fun toggleFullscreenPad() {
        _isFullscreenPad.value = !_isFullscreenPad.value
    }

    fun exitFullscreenPad() {
        _isFullscreenPad.value = false
    }

    fun connect(host: BondedHost) {
        transport.connect(host)
    }

    fun disconnect() {
        releaseDragLock()
        transport.disconnect()
    }

    fun cycleSensitivity() {
        val next = _sensitivity.value.next()
        _sensitivity.value = next
        prefs.edit().putString(KEY_SENSITIVITY, next.name).apply()
    }

    fun toggleSwipeMode() {
        val next = !_isSwipeMode.value
        _isSwipeMode.value = next
        if (_isDragLocked.value) {
            releaseDragLock()
        }
        if (!next) {
            onTouchSwipeEnd()
        }
    }

    fun onTrackpadDragStart() {
        remX = 0f
        remY = 0f
    }

    fun onTrackpadDrag(deltaX: Float, deltaY: Float) {
        val speed = hypot(deltaX, deltaY)
        val accelBoost = if (speed > 14f) 1.35f else 1f
        val scale = _sensitivity.value.multiplier * accelBoost

        remX += deltaX * scale
        remY += deltaY * scale

        val moveX = remX.roundToInt()
        val moveY = remY.roundToInt()
        if (moveX != 0 || moveY != 0) {
            remX -= moveX
            remY -= moveY
            val buttons = if (_isDragLocked.value) 1 else 0
            transport.moveMouse(dx = moveX, dy = moveY, buttons = buttons)
        }
    }

    fun resetTrackpadRemainder() {
        remX = 0f
        remY = 0f
    }

    fun onTouchSwipeStart(normX: Float, normY: Float) {
        touchX = (normX * 10000f).coerceIn(100f, 9900f)
        touchY = (normY * 10000f).coerceIn(100f, 9900f)
        touchActive = true
        transport.sendTouch(true, touchX.roundToInt(), touchY.roundToInt())
    }

    fun onTouchSwipeMove(normDx: Float, normDy: Float) {
        if (!touchActive) return
        touchX = (touchX + normDx * 14500f).coerceIn(0f, 10000f)
        touchY = (touchY + normDy * 14500f).coerceIn(0f, 10000f)
        transport.sendTouch(true, touchX.roundToInt(), touchY.roundToInt())
    }

    fun onTouchSwipeEnd() {
        if (touchActive) {
            touchActive = false
            transport.sendTouch(false, touchX.roundToInt(), touchY.roundToInt())
        }
    }

    fun onTrackpadTap() {
        if (_isDragLocked.value) {
            releaseDragLock()
        } else {
            transport.clickMouse(1)
        }
    }

    fun onTrackpadLongPress() {
        val next = !_isDragLocked.value
        _isDragLocked.value = next
        transport.setMouseButtons(if (next) 1 else 0)
    }

    private fun releaseDragLock() {
        if (_isDragLocked.value) {
            _isDragLocked.value = false
            transport.setMouseButtons(0)
        }
    }

    fun onRotaryScroll(verticalScrollPixels: Float) {
        rotaryRemainder += verticalScrollPixels
        val threshold = 16f
        while (rotaryRemainder >= threshold) {
            rotaryRemainder -= threshold
            transport.moveMouse(0, 0, buttons = 0, wheel = -1)
        }
        while (rotaryRemainder <= -threshold) {
            rotaryRemainder += threshold
            transport.moveMouse(0, 0, buttons = 0, wheel = 1)
        }
    }

    fun sendNavAction(action: NavAction) {
        viewModelScope.launch {
            transport.sendNavAction(action)
        }
    }

    fun sendText(text: String) {
        if (text.isBlank()) return
        _lastTypedFeedback.value = text.trim()
        viewModelScope.launch {
            transport.sendText(text)
        }
    }

    private fun loadSensitivity(): SensitivityLevel {
        val saved = prefs.getString(KEY_SENSITIVITY, null)
        return SensitivityLevel.entries.firstOrNull { it.name == saved } ?: SensitivityLevel.NORMAL
    }

    override fun onCleared() {
        super.onCleared()
        transport.stop()
    }

    private companion object {
        const val PREFS_NAME = "wear_remote_ui"
        const val KEY_SENSITIVITY = "sensitivity"
    }
}
