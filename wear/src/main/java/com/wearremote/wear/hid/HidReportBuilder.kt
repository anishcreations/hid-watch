package com.wearremote.wear.hid

/**
 * Builds raw HID report payloads (without the Report ID byte, which
 * BluetoothHidDevice.sendReport prepends automatically).
 */
object HidReportBuilder {
    fun mouseReport(
        buttons: Int,
        dx: Int,
        dy: Int,
        wheel: Int = 0,
        hWheel: Int = 0
    ): ByteArray {
        val maskedButtons = (buttons and 0x07).toByte()
        val clampedDx = dx.coerceIn(-127, 127).toByte()
        val clampedDy = dy.coerceIn(-127, 127).toByte()
        val clampedWheel = wheel.coerceIn(-127, 127).toByte()
        val clampedHWheel = hWheel.coerceIn(-127, 127).toByte()
        return byteArrayOf(maskedButtons, clampedDx, clampedDy, clampedWheel, clampedHWheel)
    }

    fun keyboardReport(
        modifier: Byte = 0,
        keyCode: Byte = 0
    ): ByteArray = byteArrayOf(
        modifier,
        0x00,
        keyCode,
        0x00,
        0x00,
        0x00,
        0x00,
        0x00
    )

    fun keyboardReleaseReport(): ByteArray = ByteArray(HidDescriptor.KEYBOARD_REPORT_SIZE)

    fun consumerReport(usage: Int): ByteArray = byteArrayOf(
        (usage and 0xFF).toByte(),
        ((usage shr 8) and 0xFF).toByte()
    )

    fun consumerReleaseReport(): ByteArray = ByteArray(HidDescriptor.CONSUMER_REPORT_SIZE)

    fun touchReport(
        touching: Boolean,
        x: Int,
        y: Int
    ): ByteArray {
        val flags = if (touching) 0x03.toByte() else 0x00.toByte()
        val cx = x.coerceIn(0, HidDescriptor.TOUCH_MAX)
        val cy = y.coerceIn(0, HidDescriptor.TOUCH_MAX)
        return byteArrayOf(
            flags,
            (cx and 0xFF).toByte(),
            ((cx shr 8) and 0xFF).toByte(),
            (cy and 0xFF).toByte(),
            ((cy shr 8) and 0xFF).toByte()
        )
    }
}
