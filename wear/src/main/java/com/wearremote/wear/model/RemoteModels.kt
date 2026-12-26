package com.wearremote.wear.model

enum class RemoteMode {
    TRACKPAD,
    NAV_PAD,
    KEYBOARD,
    CONNECT
}

data class BondedHost(
    val name: String,
    val address: String,
    val isPhone: Boolean
)

sealed interface ConnectionState {
    data object PermissionRequired : ConnectionState
    data object BluetoothDisabled : ConnectionState
    data object Initializing : ConnectionState
    data class HidUnavailable(val reason: String) : ConnectionState
    data class Disconnected(val lastError: String? = null) : ConnectionState
    data class Connecting(val host: BondedHost) : ConnectionState
    data class Connected(val host: BondedHost) : ConnectionState
}

data class HidDiagnostics(
    val profileProxyReady: Boolean = false,
    val sdpRegistered: Boolean = false,
    val lastCallbackEvent: String = "Not started"
)

enum class NavAction {
    BACK,
    HOME,
    RECENTS,
    QUICK_SWITCH_APP,
    UP,
    DOWN,
    LEFT,
    RIGHT,
    OK,
    ENTER,
    BACKSPACE,
    SPACE,
    TAB,
    ESCAPE,
    WAKE_SCREEN
}

enum class SensitivityLevel(val label: String, val multiplier: Float) {
    SLOW("0.7x", 0.7f),
    NORMAL("1.2x", 1.2f),
    FAST("1.9x", 1.9f),
    TURBO("2.6x", 2.6f);

    fun next(): SensitivityLevel {
        val values = entries
        return values[(ordinal + 1) % values.size]
    }
}
