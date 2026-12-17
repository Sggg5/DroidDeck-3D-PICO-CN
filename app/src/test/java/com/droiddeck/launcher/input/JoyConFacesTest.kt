package com.droiddeck.launcher.input

import android.view.KeyEvent
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test

class JoyConFacesTest {
    private val south = 0x130
    private val east = 0x131
    private val north = 0x133
    private val west = 0x134

    @After fun reset() { JoyCon.facesByLabel = false }

    private fun faces() = listOf(south, east, north, west).map { JoyCon.padKey(JoyCon.RIGHT, it) }

    @Test fun byPositionTheLowestButtonIsA() {
        JoyCon.facesByLabel = false
        assertEquals(listOf(KeyEvent.KEYCODE_BUTTON_A, KeyEvent.KEYCODE_BUTTON_B, KeyEvent.KEYCODE_BUTTON_Y, KeyEvent.KEYCODE_BUTTON_X), faces())
    }

    /** The kernel driver reports the button printed B as south, A as east, X as north and Y as west. */
    @Test fun byLabelEachButtonIsWhatItSays() {
        JoyCon.facesByLabel = true
        assertEquals(listOf(KeyEvent.KEYCODE_BUTTON_B, KeyEvent.KEYCODE_BUTTON_A, KeyEvent.KEYCODE_BUTTON_X, KeyEvent.KEYCODE_BUTTON_Y), faces())
    }

    @Test fun theOtherButtonsAndTheLeftJoyConStayAsTheyAre() {
        val others = listOf(0x137, 0x139, 0x13b, 0x13e, 0x13c)
        val left = listOf(0x220, 0x221, 0x222, 0x223, 0x136, 0x138, 0x13a, 0x13d)
        val before = others.map { JoyCon.padKey(JoyCon.RIGHT, it) } + left.map { JoyCon.padKey(JoyCon.LEFT, it) }
        JoyCon.facesByLabel = true
        assertEquals(before, others.map { JoyCon.padKey(JoyCon.RIGHT, it) } + left.map { JoyCon.padKey(JoyCon.LEFT, it) })
    }
}
