package com.wearremote.wear.hid

import com.wearremote.wear.model.BondedHost
import com.wearremote.wear.model.ConnectionState
import com.wearremote.wear.model.HidDiagnostics
import com.wearremote.wear.model.NavAction
import kotlinx.coroutines.flow.StateFlow

/**
 * Transport boundary for Phase 1 (Bluetooth HID) and future Phase 2 (companion app).
 */
interface RemoteTransport {
    val connectionState: StateFlow<ConnectionState>
    val bondedHosts: StateFlow<List<BondedHost>>
    val diagnostics: StateFlow<HidDiagnostics>

    fun start()
    fun stop()
    fun refreshBondedHosts()
    fun connect(host: BondedHost)
    fun disconnect()

    fun moveMouse(dx: Int, dy: Int, buttons: Int = 0, wheel: Int = 0, hWheel: Int = 0)
    fun clickMouse(buttonMask: Int = 1)
    fun setMouseButtons(buttons: Int)
    fun sendTouch(touching: Boolean, x: Int, y: Int)

    suspend fun sendNavAction(action: NavAction)
    suspend fun sendText(text: String)
}
