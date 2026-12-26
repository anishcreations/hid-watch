package com.wearremote.wear.hid

data class HidKeyStroke(
    val modifier: Byte,
    val keyCode: Byte
)

object HidKeyMap {
    const val MOD_NONE: Byte = 0x00
    const val MOD_LEFT_CTRL: Byte = 0x01
    const val MOD_LEFT_SHIFT: Byte = 0x02
    const val MOD_LEFT_ALT: Byte = 0x04
    const val MOD_LEFT_GUI: Byte = 0x08

    const val KEY_ENTER: Byte = 0x28
    const val KEY_ESC: Byte = 0x29
    const val KEY_BACKSPACE: Byte = 0x2A
    const val KEY_TAB: Byte = 0x2B
    const val KEY_SPACE: Byte = 0x2C

    const val KEY_RIGHT: Byte = 0x4F
    const val KEY_LEFT: Byte = 0x50
    const val KEY_DOWN: Byte = 0x51
    const val KEY_UP: Byte = 0x52

    const val CONSUMER_POWER: Int = 0x0030
    const val CONSUMER_HOME: Int = 0x0223
    const val CONSUMER_BACK: Int = 0x0224

    fun forChar(ch: Char): HidKeyStroke? = when (ch) {
        in 'a'..'z' -> HidKeyStroke(MOD_NONE, (0x04 + (ch - 'a')).toByte())
        in 'A'..'Z' -> HidKeyStroke(MOD_LEFT_SHIFT, (0x04 + (ch - 'A')).toByte())
        in '1'..'9' -> HidKeyStroke(MOD_NONE, (0x1E + (ch - '1')).toByte())
        '0' -> HidKeyStroke(MOD_NONE, 0x27)

        '!' -> HidKeyStroke(MOD_LEFT_SHIFT, 0x1E)
        '@' -> HidKeyStroke(MOD_LEFT_SHIFT, 0x1F)
        '#' -> HidKeyStroke(MOD_LEFT_SHIFT, 0x20)
        '$' -> HidKeyStroke(MOD_LEFT_SHIFT, 0x21)
        '%' -> HidKeyStroke(MOD_LEFT_SHIFT, 0x22)
        '^' -> HidKeyStroke(MOD_LEFT_SHIFT, 0x23)
        '&' -> HidKeyStroke(MOD_LEFT_SHIFT, 0x24)
        '*' -> HidKeyStroke(MOD_LEFT_SHIFT, 0x25)
        '(' -> HidKeyStroke(MOD_LEFT_SHIFT, 0x26)
        ')' -> HidKeyStroke(MOD_LEFT_SHIFT, 0x27)

        '\n', '\r' -> HidKeyStroke(MOD_NONE, KEY_ENTER)
        '\t' -> HidKeyStroke(MOD_NONE, KEY_TAB)
        ' ' -> HidKeyStroke(MOD_NONE, KEY_SPACE)

        '-' -> HidKeyStroke(MOD_NONE, 0x2D)
        '_' -> HidKeyStroke(MOD_LEFT_SHIFT, 0x2D)
        '=' -> HidKeyStroke(MOD_NONE, 0x2E)
        '+' -> HidKeyStroke(MOD_LEFT_SHIFT, 0x2E)
        '[' -> HidKeyStroke(MOD_NONE, 0x2F)
        '{' -> HidKeyStroke(MOD_LEFT_SHIFT, 0x2F)
        ']' -> HidKeyStroke(MOD_NONE, 0x30)
        '}' -> HidKeyStroke(MOD_LEFT_SHIFT, 0x30)
        '\\' -> HidKeyStroke(MOD_NONE, 0x31)
        '|' -> HidKeyStroke(MOD_LEFT_SHIFT, 0x31)
        ';' -> HidKeyStroke(MOD_NONE, 0x33)
        ':' -> HidKeyStroke(MOD_LEFT_SHIFT, 0x33)
        '\'' -> HidKeyStroke(MOD_NONE, 0x34)
        '"' -> HidKeyStroke(MOD_LEFT_SHIFT, 0x34)
        '`' -> HidKeyStroke(MOD_NONE, 0x35)
        '~' -> HidKeyStroke(MOD_LEFT_SHIFT, 0x35)
        ',' -> HidKeyStroke(MOD_NONE, 0x36)
        '<' -> HidKeyStroke(MOD_LEFT_SHIFT, 0x36)
        '.' -> HidKeyStroke(MOD_NONE, 0x37)
        '>' -> HidKeyStroke(MOD_LEFT_SHIFT, 0x37)
        '/' -> HidKeyStroke(MOD_NONE, 0x38)
        '?' -> HidKeyStroke(MOD_LEFT_SHIFT, 0x38)

        else -> null
    }
}
