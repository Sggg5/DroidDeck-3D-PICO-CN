package com.droiddeck.launcher.input

import android.view.KeyEvent

/** The key presses that type one character of an on-screen keyboard's text; see SessionActivity.sendImeText. */
object ImeKeys {
    /**
     * Null for a character no key types. [typed] is the device's key map; it is asked only about printable
     * ASCII, which is what the guest's own layout has on the same keys.
     */
    fun events(c: Char, typed: (Char) -> Array<KeyEvent>?): List<KeyEvent>? {
        val editing = when (c) {
            '\r', '\n' -> KeyEvent.KEYCODE_ENTER
            '\b' -> KeyEvent.KEYCODE_DEL
            '\u007f' -> KeyEvent.KEYCODE_FORWARD_DEL
            '\t' -> KeyEvent.KEYCODE_TAB
            else -> 0
        }
        if (editing != 0) return listOf(KeyEvent(KeyEvent.ACTION_DOWN, editing), KeyEvent(KeyEvent.ACTION_UP, editing))
        if (c < ' ' || c > '~') return null
        return typed(c)?.toList()?.takeIf { it.isNotEmpty() }
    }
}
