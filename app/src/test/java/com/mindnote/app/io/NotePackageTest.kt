package com.mindnote.app.io

import com.mindnote.app.data.Note
import com.mindnote.app.data.NoteLine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class NotePackageTest {
    @Test
    fun `package round trip includes image bytes`() {
        val note = Note(title = "Photo", createdAt = 1, updatedAt = 2)
        val line = NoteLine(
            noteId = 7,
            position = 0,
            text = "Tree",
            imageFile = "tree.jpg",
            imageDescription = "A tree",
            createdAt = 1,
            updatedAt = 2
        )
        val output = ByteArrayOutputStream()

        NotePackage.write(
            output,
            listOf(note.copy(id = 7)),
            mapOf(7L to listOf(line)),
            mapOf("tree.jpg" to byteArrayOf(1, 2, 3))
        )
        val decoded = NotePackage.read(output.toByteArray())

        assertEquals("A tree", decoded.notes.single().lines.single().imageDescription)
        assertEquals("tree.jpg", decoded.notes.single().lines.single().imageFile)
        assertTrue(decoded.images["tree.jpg"]!!.contentEquals(byteArrayOf(1, 2, 3)))
    }

    @Test
    fun `legacy json remains accepted`() {
        val decoded = NotePackage.read(
            """{"format":"mindnote","version":1,"notes":[{"title":"Old","content":"line"}]}"""
                .toByteArray()
        )
        assertEquals("line", decoded.notes.single().lines.single().text)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `missing referenced image rejects package`() {
        val manifest = """
            {"format":"mindnote","schema_version":4,"notes":[{"title":"Photo","lines":[{"position":0,"text":"x","imageFile":"missing.jpg"}]}]}
        """.trimIndent()
        val output = ByteArrayOutputStream()
        ZipOutputStream(output).use {
            it.putNextEntry(ZipEntry("manifest.json"))
            it.write(manifest.toByteArray())
            it.closeEntry()
        }
        NotePackage.read(output.toByteArray())
    }
}
