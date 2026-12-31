package com.mindnote.app.data

import org.junit.Assert.assertEquals
import org.junit.Test

class LegacyNoteTextTest {
    @Test
    fun `empty text becomes one empty line`() {
        assertEquals(listOf(""), LegacyNoteText.toLines(""))
    }

    @Test
    fun `one line stays one line`() {
        assertEquals(listOf("one"), LegacyNoteText.toLines("one"))
    }

    @Test
    fun `leading blank lines are removed`() {
        assertEquals(listOf("one", "two"), LegacyNoteText.toLines("\n\none\ntwo"))
    }

    @Test
    fun `trailing blank lines are removed`() {
        assertEquals(listOf("one", "two"), LegacyNoteText.toLines("one\ntwo\n\n"))
    }

    @Test
    fun `internal blank lines are preserved`() {
        assertEquals(listOf("one", "", "three"), LegacyNoteText.toLines("one\n\nthree"))
    }

    @Test
    fun `all blank text becomes one empty line`() {
        assertEquals(listOf(""), LegacyNoteText.toLines("\n\n\n"))
    }

    @Test
    fun `windows line endings normalize without carriage returns`() {
        assertEquals(listOf("one", "two"), LegacyNoteText.toLines("one\r\ntwo"))
    }
}
