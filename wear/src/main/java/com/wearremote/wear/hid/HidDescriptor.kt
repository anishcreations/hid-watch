package com.wearremote.wear.hid

/**
 * Composite USB HID Report Descriptor for a combo Mouse + Keyboard + Consumer Control + Touch Screen device.
 *
 * Report IDs:
 * - 1: Mouse (5 bytes: [buttons, dx, dy, wheel, hPan])
 * - 2: Keyboard (8 bytes: [modifiers, reserved, key1..key6])
 * - 3: Consumer Control (2 bytes LE: [usageLow, usageHigh])
 * - 4: Touch Screen Digitizer (5 bytes: [flags, xLow, xHigh, yLow, yHigh])
 */
object HidDescriptor {
    const val REPORT_ID_MOUSE: Int = 1
    const val REPORT_ID_KEYBOARD: Int = 2
    const val REPORT_ID_CONSUMER: Int = 3
    const val REPORT_ID_TOUCH: Int = 4

    const val MOUSE_REPORT_SIZE: Int = 5
    const val KEYBOARD_REPORT_SIZE: Int = 8
    const val CONSUMER_REPORT_SIZE: Int = 2
    const val TOUCH_REPORT_SIZE: Int = 5

    const val TOUCH_MAX: Int = 10000

    val DESCRIPTOR: ByteArray = byteArrayOf(
        // =====================================================
        // Report ID 1: Mouse (3 buttons, X, Y, Vertical Wheel, Horizontal Pan)
        // =====================================================
        0x05, 0x01,                         // Usage Page (Generic Desktop)
        0x09, 0x02,                         // Usage (Mouse)
        0xA1.toByte(), 0x01,                // Collection (Application)
        0x85.toByte(), REPORT_ID_MOUSE.toByte(), // Report ID (1)
        0x09, 0x01,                         //   Usage (Pointer)
        0xA1.toByte(), 0x00,                //   Collection (Physical)
        0x05, 0x09,                         //     Usage Page (Button)
        0x19, 0x01,                         //     Usage Minimum (Button 1)
        0x29, 0x03,                         //     Usage Maximum (Button 3)
        0x15, 0x00,                         //     Logical Minimum (0)
        0x25, 0x01,                         //     Logical Maximum (1)
        0x95.toByte(), 0x03,                //     Report Count (3)
        0x75, 0x01,                         //     Report Size (1)
        0x81.toByte(), 0x02,                //     Input (Data, Var, Abs)
        0x95.toByte(), 0x01,                //     Report Count (1)
        0x75, 0x05,                         //     Report Size (5)
        0x81.toByte(), 0x03,                //     Input (Const, Var, Abs) - padding
        0x05, 0x01,                         //     Usage Page (Generic Desktop)
        0x09, 0x30,                         //     Usage (X)
        0x09, 0x31,                         //     Usage (Y)
        0x09, 0x38,                         //     Usage (Wheel)
        0x15, 0x81.toByte(),                //     Logical Minimum (-127)
        0x25, 0x7F,                         //     Logical Maximum (127)
        0x75, 0x08,                         //     Report Size (8)
        0x95.toByte(), 0x03,                //     Report Count (3)
        0x81.toByte(), 0x06,                //     Input (Data, Var, Rel)
        0x05, 0x0C,                         //     Usage Page (Consumer)
        0x0A, 0x38, 0x02,                   //     Usage (AC Pan = 0x0238)
        0x15, 0x81.toByte(),                //     Logical Minimum (-127)
        0x25, 0x7F,                         //     Logical Maximum (127)
        0x75, 0x08,                         //     Report Size (8)
        0x95.toByte(), 0x01,                //     Report Count (1)
        0x81.toByte(), 0x06,                //     Input (Data, Var, Rel) - Horizontal Pan
        0xC0.toByte(),                      //   End Collection (Physical)
        0xC0.toByte(),                      // End Collection (Application)

        // =====================================================
        // Report ID 2: Standard 6KRO Keyboard
        // =====================================================
        0x05, 0x01,                         // Usage Page (Generic Desktop)
        0x09, 0x06,                         // Usage (Keyboard)
        0xA1.toByte(), 0x01,                // Collection (Application)
        0x85.toByte(), REPORT_ID_KEYBOARD.toByte(), // Report ID (2)
        0x05, 0x07,                         //   Usage Page (Keyboard/Keypad)
        0x19, 0xE0.toByte(),                //   Usage Minimum (Left Control)
        0x29, 0xE7.toByte(),                //   Usage Maximum (Right GUI)
        0x15, 0x00,                         //   Logical Minimum (0)
        0x25, 0x01,                         //   Logical Maximum (1)
        0x75, 0x01,                         //   Report Size (1)
        0x95.toByte(), 0x08,                //   Report Count (8)
        0x81.toByte(), 0x02,                //   Input (Data, Var, Abs) - modifiers
        0x95.toByte(), 0x01,                //   Report Count (1)
        0x75, 0x08,                         //   Report Size (8)
        0x81.toByte(), 0x03,                //   Input (Const, Var, Abs) - reserved byte
        0x95.toByte(), 0x06,                //   Report Count (6)
        0x75, 0x08,                         //   Report Size (8)
        0x15, 0x00,                         //   Logical Minimum (0)
        0x26, 0xFF.toByte(), 0x00,          //   Logical Maximum (255)
        0x05, 0x07,                         //   Usage Page (Keyboard/Keypad)
        0x19, 0x00,                         //   Usage Minimum (0)
        0x2A, 0xFF.toByte(), 0x00,          //   Usage Maximum (255)
        0x81.toByte(), 0x00,                //   Input (Data, Array) - 6 keycodes
        0xC0.toByte(),                      // End Collection (Application)

        // =====================================================
        // Report ID 3: Consumer Control (Home, Back, Power)
        // =====================================================
        0x05, 0x0C,                         // Usage Page (Consumer)
        0x09, 0x01,                         // Usage (Consumer Control)
        0xA1.toByte(), 0x01,                // Collection (Application)
        0x85.toByte(), REPORT_ID_CONSUMER.toByte(), // Report ID (3)
        0x15, 0x00,                         //   Logical Minimum (0)
        0x26, 0xFF.toByte(), 0x03,          //   Logical Maximum (1023)
        0x19, 0x00,                         //   Usage Minimum (0)
        0x2A, 0xFF.toByte(), 0x03,          //   Usage Maximum (1023)
        0x75, 0x10,                         //   Report Size (16)
        0x95.toByte(), 0x01,                //   Report Count (1)
        0x81.toByte(), 0x00,                //   Input (Data, Array)
        0xC0.toByte(),                      // End Collection (Application)

        // =====================================================
        // Report ID 4: Single-Touch Digitizer (Touch Screen)
        // =====================================================
        0x05, 0x0D,                         // Usage Page (Digitizers)
        0x09, 0x04,                         // Usage (Touch Screen)
        0xA1.toByte(), 0x01,                // Collection (Application)
        0x85.toByte(), REPORT_ID_TOUCH.toByte(), // Report ID (4)
        0x09, 0x22,                         //   Usage (Finger)
        0xA1.toByte(), 0x02,                //   Collection (Logical)
        0x09, 0x42,                         //     Usage (Tip Switch)
        0x09, 0x32,                         //     Usage (In Range)
        0x15, 0x00,                         //     Logical Minimum (0)
        0x25, 0x01,                         //     Logical Maximum (1)
        0x75, 0x01,                         //     Report Size (1)
        0x95.toByte(), 0x02,                //     Report Count (2)
        0x81.toByte(), 0x02,                //     Input (Data, Var, Abs)
        0x95.toByte(), 0x01,                //     Report Count (1)
        0x75, 0x06,                         //     Report Size (6)
        0x81.toByte(), 0x03,                //     Input (Const, Var, Abs) - padding
        0x05, 0x01,                         //     Usage Page (Generic Desktop)
        0x09, 0x30,                         //     Usage (X)
        0x09, 0x31,                         //     Usage (Y)
        0x15, 0x00,                         //     Logical Minimum (0)
        0x26, 0x10, 0x27,                   //     Logical Maximum (10000 = 0x2710)
        0x75, 0x10,                         //     Report Size (16)
        0x95.toByte(), 0x02,                //     Report Count (2)
        0x81.toByte(), 0x02,                //     Input (Data, Var, Abs)
        0xC0.toByte(),                      //   End Collection (Logical)
        0xC0.toByte()                       // End Collection (Application)
    )

    fun zeroReportFor(reportId: Int): ByteArray = when (reportId) {
        REPORT_ID_MOUSE -> ByteArray(MOUSE_REPORT_SIZE)
        REPORT_ID_KEYBOARD -> ByteArray(KEYBOARD_REPORT_SIZE)
        REPORT_ID_CONSUMER -> ByteArray(CONSUMER_REPORT_SIZE)
        REPORT_ID_TOUCH -> ByteArray(TOUCH_REPORT_SIZE)
        else -> ByteArray(0)
    }
}
