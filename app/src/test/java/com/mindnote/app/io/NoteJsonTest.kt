package com.mindnote.app.io

import com.mindnote.app.data.Note
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NoteJsonTest {
    @Test
    fun `encode and decode preserves note content without identifiers`() {
        val note = Note(
            id = 42,
            title = "Meeting",
            content = "Bring the final plan",
            createdAt = 10,
            updatedAt = 20,
            isScheduled = true,
            scheduledAt = 200
        )

        val decoded = NoteJson.decode(NoteJson.encode(listOf(note)), now = 100).single()

        assertEquals(0, decoded.id)
        assertEquals(note.title, decoded.title)
        assertEquals(note.content, decoded.content)
        assertTrue(decoded.isScheduled)
        assertEquals(note.scheduledAt, decoded.scheduledAt)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `decode rejects an unrelated format`() {
        NoteJson.decode("""{"format":"other","version":1,"notes":[]}""", now = 100)
    }

    @Test
    fun `decode bounds user supplied content`() {
        val title = "t".repeat(NoteJson.MAX_TITLE_LENGTH + 10)
        val content = "c".repeat(NoteJson.MAX_CONTENT_LENGTH + 10)
        val json = """
            {
              "format":"mindnote",
              "version":1,
              "notes":[
                {
                  "title":"$title",
                  "content":"$content",
                  "isScheduled":false
                }
              ]
            }
        """.trimIndent()

        val decoded = NoteJson.decode(json, now = 100).single()

        assertEquals(NoteJson.MAX_TITLE_LENGTH, decoded.title.length)
        assertEquals(NoteJson.MAX_CONTENT_LENGTH, decoded.content.length)
        assertFalse(decoded.isScheduled)
    }
}
