package com.wearremote.wear.hid

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

class HidReportBuilderTest {

    @Test
    fun mouseReportClampsDeltasAndMasksButtons() {
        val report = HidReportBuilder.mouseReport(
            buttons = 0xFF,
            dx = 300,
            dy = -200,
            wheel = 150,
            hWheel = -180
        )
        assertEquals(5, report.size)
        assertArrayEquals(
            byteArrayOf(0x07, 127.toByte(), (-127).toByte(), 127.toByte(), (-127).toByte()),
            report
        )
    }

    @Test
    fun keyboardReportAndReleaseHaveExpectedLayout() {
        val down = HidReportBuilder.keyboardReport(
            modifier = HidKeyMap.MOD_LEFT_ALT,
            keyCode = HidKeyMap.KEY_TAB
        )
        assertArrayEquals(
            byteArrayOf(HidKeyMap.MOD_LEFT_ALT, 0x00, HidKeyMap.KEY_TAB, 0x00, 0x00, 0x00, 0x00, 0x00),
            down
        )
        assertArrayEquals(ByteArray(8), HidReportBuilder.keyboardReleaseReport())
    }

    @Test
    fun consumerReportEncodesLittleEndianUsage() {
        assertArrayEquals(byteArrayOf(0x24, 0x02), HidReportBuilder.consumerReport(HidKeyMap.CONSUMER_BACK))
        assertArrayEquals(byteArrayOf(0x23, 0x02), HidReportBuilder.consumerReport(HidKeyMap.CONSUMER_HOME))
        assertArrayEquals(byteArrayOf(0x30, 0x00), HidReportBuilder.consumerReport(HidKeyMap.CONSUMER_POWER))
        assertArrayEquals(ByteArray(2), HidReportBuilder.consumerReleaseReport())
    }

    @Test
    fun touchReportEncodesFlagsAndClampsCoordinates() {
        val down = HidReportBuilder.touchReport(touching = true, x = 5000, y = 12000)
        assertEquals(5, down.size)
        // 5000 = 0x1388 -> [0x88, 0x13]; 10000 = 0x2710 -> [0x10, 0x27]
        assertArrayEquals(
            byteArrayOf(0x03, 0x88.toByte(), 0x13, 0x10, 0x27),
            down
        )

        val up = HidReportBuilder.touchReport(touching = false, x = -50, y = 256)
        // 0 -> [0x00, 0x00]; 256 = 0x0100 -> [0x00, 0x01]
        assertArrayEquals(
            byteArrayOf(0x00, 0x00, 0x00, 0x00, 0x01),
            up
        )
    }
}
