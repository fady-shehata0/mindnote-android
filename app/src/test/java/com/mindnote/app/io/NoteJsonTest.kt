package com.mindnote.app.io

import com.mindnote.app.data.Note
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.json.JSONObject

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

    @Test(expected = IllegalArgumentException::class)
    fun `decode rejects oversized title`() {
        val title = "t".repeat(NoteJson.MAX_TITLE_LENGTH + 10)
        val json = """
            {
              "format":"mindnote",
              "version":1,
              "notes":[
                {
                  "title":"$title",
                  "content":"short",
                  "isScheduled":false
                }
              ]
            }
        """.trimIndent()

        NoteJson.decode(json, now = 100)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `decode rejects oversized content`() {
        val content = "c".repeat(NoteJson.MAX_CONTENT_LENGTH + 10)
        NoteJson.decode(
            """{"format":"mindnote","version":1,"notes":[{"title":"short","content":"$content"}]}""",
            now = 100
        )
    }

    @Test
    fun `encode emits schema and release metadata`() {
        val json = JSONObject(NoteJson.encode(emptyList()))

        assertEquals("mindnote", json.getString("format"))
        assertEquals(NoteJson.SCHEMA_VERSION, json.getInt("schema_version"))
        assertTrue(json.has("app_version"))
        assertTrue(json.getLong("exported_at") > 0)
    }

    @Test
    fun `round trip preserves pinned state and zone`() {
        val note = Note(
            title = "Pinned",
            content = "Zone",
            createdAt = 10,
            updatedAt = 20,
            isScheduled = true,
            scheduledAt = 5_000,
            scheduledZoneId = "Africa/Cairo",
            isPinned = true
        )

        val decoded = NoteJson.decode(NoteJson.encode(listOf(note)), now = 100).single()

        assertTrue(decoded.isPinned)
        assertEquals("Africa/Cairo", decoded.scheduledZoneId)
    }

    @Test
    fun `decode accepts legacy schema version one`() {
        val decoded = NoteJson.decode(
            """{"format":"mindnote","version":1,"notes":[{"title":"Old","content":"Import","isScheduled":false}]}""",
            now = 100
        ).single()

        assertEquals("Old", decoded.title)
        assertEquals("UTC", decoded.scheduledZoneId)
        assertFalse(decoded.isPinned)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `decode rejects newer schema versions`() {
        NoteJson.decode(
            """{"format":"mindnote","schema_version":999,"notes":[{"title":"Future","content":"No"}]}""",
            now = 100
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun `decode rejects invalid future field data`() {
        NoteJson.decode(
            """{"format":"mindnote","schema_version":"future","notes":[]}""",
            now = 100
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun `decode rejects too many notes`() {
        val notes = (1..5_001).joinToString(",") {
            """{"title":"N$it","content":"C","isScheduled":false}"""
        }
        NoteJson.decode(
            """{"format":"mindnote","schema_version":2,"notes":[$notes]}""",
            now = 100
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun `decode rejects empty note collection`() {
        NoteJson.decode(
            """{"format":"mindnote","schema_version":2,"notes":[]}""",
            now = 100
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun `decode rejects a note without title or content`() {
        NoteJson.decode(
            """{"format":"mindnote","schema_version":2,"notes":[{"title":" ","content":" ","isScheduled":false}]}""",
            now = 100
        )
    }

    @Test
    fun `decode drops expired reminders`() {
        val decoded = NoteJson.decode(
            """{"format":"mindnote","schema_version":2,"notes":[{"title":"Old","content":"","isScheduled":true,"scheduledAt":50}]}""",
            now = 100
        ).single()

        assertFalse(decoded.isScheduled)
        assertEquals(null, decoded.scheduledAt)
    }

    @Test
    fun `decode bounds timestamps from below`() {
        val decoded = NoteJson.decode(
            """{"format":"mindnote","schema_version":2,"notes":[{"title":"Time","content":"","createdAt":-2,"updatedAt":-1}]}""",
            now = 100
        ).single()

        assertEquals(0, decoded.createdAt)
        assertEquals(0, decoded.updatedAt)
    }
}
