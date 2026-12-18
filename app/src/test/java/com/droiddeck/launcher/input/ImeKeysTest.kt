package com.droiddeck.launcher.input

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ImeKeysTest {
    @Test
    fun whatNoKeyTypesStaysText() {
        val asked = mutableListOf<Char>()
        assertNull(ImeKeys.events('한') { asked += it; null })
        assertNull(ImeKeys.events('é') { asked += it; null })
        assertEquals(emptyList<Char>(), asked)
    }

    @Test
    fun printableAsciiIsAskedOfTheKeyMap() {
        val asked = mutableListOf<Char>()
        "aZ 9~!".forEach { c -> ImeKeys.events(c) { asked += it; null } }
        assertEquals("aZ 9~!".toList(), asked)
    }
}
