package com.wearremote.wear.hid

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class HidKeyMapTest {

    @Test
    fun mapsAllLowercaseAndUppercaseLetters() {
        for ((index, ch) in ('a'..'z').withIndex()) {
            val lower = HidKeyMap.forChar(ch)
            assertNotNull("Missing lowercase $ch", lower)
            assertEquals(HidKeyMap.MOD_NONE, lower!!.modifier)
            assertEquals((0x04 + index).toByte(), lower.keyCode)

            val upper = HidKeyMap.forChar(ch.uppercaseChar())
            assertNotNull("Missing uppercase $ch", upper)
            assertEquals(HidKeyMap.MOD_LEFT_SHIFT, upper!!.modifier)
            assertEquals((0x04 + index).toByte(), upper.keyCode)
        }
    }

    @Test
    fun mapsAllDigits() {
        for ((index, ch) in ('1'..'9').withIndex()) {
            val stroke = HidKeyMap.forChar(ch)
            assertEquals(HidKeyStroke(HidKeyMap.MOD_NONE, (0x1E + index).toByte()), stroke)
        }
        assertEquals(HidKeyStroke(HidKeyMap.MOD_NONE, 0x27), HidKeyMap.forChar('0'))
    }

    @Test
    fun mapsShiftedSymbolsAndPunctuation() {
        val samples = listOf(
            '!' to HidKeyStroke(HidKeyMap.MOD_LEFT_SHIFT, 0x1E),
            '@' to HidKeyStroke(HidKeyMap.MOD_LEFT_SHIFT, 0x1F),
            '_' to HidKeyStroke(HidKeyMap.MOD_LEFT_SHIFT, 0x2D),
            '+' to HidKeyStroke(HidKeyMap.MOD_LEFT_SHIFT, 0x2E),
            '-' to HidKeyStroke(HidKeyMap.MOD_NONE, 0x2D),
            '=' to HidKeyStroke(HidKeyMap.MOD_NONE, 0x2E),
            '.' to HidKeyStroke(HidKeyMap.MOD_NONE, 0x37),
            '/' to HidKeyStroke(HidKeyMap.MOD_NONE, 0x38),
            '?' to HidKeyStroke(HidKeyMap.MOD_LEFT_SHIFT, 0x38)
        )
        for ((ch, expected) in samples) {
            assertEquals("Mismatch for $ch", expected, HidKeyMap.forChar(ch))
        }
    }

    @Test
    fun mapsWhitespaceAndRejectsNonAscii() {
        assertEquals(HidKeyStroke(HidKeyMap.MOD_NONE, HidKeyMap.KEY_SPACE), HidKeyMap.forChar(' '))
        assertEquals(HidKeyStroke(HidKeyMap.MOD_NONE, HidKeyMap.KEY_ENTER), HidKeyMap.forChar('\n'))
        assertEquals(HidKeyStroke(HidKeyMap.MOD_NONE, HidKeyMap.KEY_TAB), HidKeyMap.forChar('\t'))
        assertNull(HidKeyMap.forChar('é'))
        assertNull(HidKeyMap.forChar('✓'))
    }
}
