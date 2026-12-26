package com.wearremote.wear.hid

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HidDescriptorTest {

    @Test
    fun descriptorContainsAllFourReportIds() {
        val bytes = HidDescriptor.DESCRIPTOR
        assertTrue(bytes.isNotEmpty())

        val reportIds = mutableListOf<Int>()
        for (i in 0 until bytes.size - 1) {
            if (bytes[i] == 0x85.toByte()) {
                reportIds += (bytes[i + 1].toInt() and 0xFF)
            }
        }
        assertEquals(
            listOf(
                HidDescriptor.REPORT_ID_MOUSE,
                HidDescriptor.REPORT_ID_KEYBOARD,
                HidDescriptor.REPORT_ID_CONSUMER,
                HidDescriptor.REPORT_ID_TOUCH
            ),
            reportIds
        )
    }

    @Test
    fun collectionsAreBalanced() {
        val bytes = HidDescriptor.DESCRIPTOR
        var depth = 0
        var i = 0
        while (i < bytes.size) {
            val tag = bytes[i].toInt() and 0xFF
            when (tag) {
                0xA1 -> {
                    depth++
                    i += 2
                }
                0xC0 -> {
                    depth--
                    assertTrue("Unmatched End Collection at index $i", depth >= 0)
                    i += 1
                }
                else -> {
                    val sizeCode = tag and 0x03
                    val dataBytes = when (sizeCode) {
                        0 -> 0
                        1 -> 1
                        2 -> 2
                        else -> 4
                    }
                    i += 1 + dataBytes
                }
            }
        }
        assertEquals(0, depth)
    }

    @Test
    fun descriptorUsesUnsignedTwoByteMaxForKeyboardConsumerAndTouch() {
        val bytes = HidDescriptor.DESCRIPTOR.map { it.toInt() and 0xFF }
        val hasKeyboardMax = bytes.windowed(3).any { it == listOf(0x26, 0xFF, 0x00) }
        val hasConsumerMax = bytes.windowed(3).any { it == listOf(0x26, 0xFF, 0x03) }
        val hasTouchMax = bytes.windowed(3).any { it == listOf(0x26, 0x10, 0x27) }
        assertTrue(hasKeyboardMax)
        assertTrue(hasConsumerMax)
        assertTrue(hasTouchMax)
    }

    @Test
    fun zeroReportForReturnsExpectedSizes() {
        assertArrayEquals(ByteArray(5), HidDescriptor.zeroReportFor(HidDescriptor.REPORT_ID_MOUSE))
        assertArrayEquals(ByteArray(8), HidDescriptor.zeroReportFor(HidDescriptor.REPORT_ID_KEYBOARD))
        assertArrayEquals(ByteArray(2), HidDescriptor.zeroReportFor(HidDescriptor.REPORT_ID_CONSUMER))
        assertArrayEquals(ByteArray(5), HidDescriptor.zeroReportFor(HidDescriptor.REPORT_ID_TOUCH))
        assertArrayEquals(ByteArray(0), HidDescriptor.zeroReportFor(99))
    }
}
