package com.mindnote.app.io

import com.mindnote.app.BuildConfig
import com.mindnote.app.data.LegacyNoteText
import com.mindnote.app.data.Note
import com.mindnote.app.data.NoteImport
import com.mindnote.app.data.NoteLine
import org.json.JSONArray
import org.json.JSONObject

object NoteJson {
    private const val FORMAT = "mindnote"
    const val SCHEMA_VERSION = 3
    const val MAX_SCHEMA_VERSION = 4
    private const val MIN_SCHEMA_VERSION = 1
    const val MAX_IMPORT_BYTES = 5L * 1024L * 1024L
    private const val MAX_NOTES = 5_000

    fun encode(
        notes: List<Note>,
        linesByNote: Map<Long, List<NoteLine>> = emptyMap(),
        schemaVersion: Int = SCHEMA_VERSION
    ): String {
        val root = JSONObject()
            .put("format", FORMAT)
            .put("schema_version", schemaVersion)
            .put("app_version", BuildConfig.VERSION_NAME)
            .put("exported_at", System.currentTimeMillis())
            .put(
                "notes",
                JSONArray().apply {
                    notes.forEach { note ->
                        put(
                            JSONObject().apply {
                                put("title", note.title)
                                put("createdAt", note.createdAt)
                                put("updatedAt", note.updatedAt)
                                put("isPinned", note.isPinned)
                                put("isLocked", note.isLocked)
                                put("isScheduled", note.isScheduled)
                                if (note.scheduledAt != null) put("scheduledAt", note.scheduledAt)
                                if (note.isScheduled) {
                                    put("scheduledZoneId", note.scheduledZoneId)
                                }
                                put(
                                    "lines",
                                    JSONArray().apply {
                                        linesByNote[note.id]
                                            .orEmpty()
                                            .sortedBy(NoteLine::position)
                                            .forEach { line ->
                                                put(
                                                    JSONObject().apply {
                                                        put("position", line.position)
                                                        put("text", line.text)
                                                        put("imageDescription", line.imageDescription.orEmpty())
                                                        if (line.imageFile != null) {
                                                            put("imageFile", line.imageFile)
                                                        }
                                                        put("hadImage", line.imageFile != null)
                                                    }
                                                )
                                            }
                                    }
                                )
                            }
                        )
                    }
                }
            )
        return root.toString(2)
    }

    fun decode(json: String, now: Long): List<NoteImport> {
        val root = JSONObject(json)
        require(root.optString("format") == FORMAT) { "Unsupported note format" }
        val schemaVersion = if (root.has("schema_version")) {
            root.optInt("schema_version", -1)
        } else {
            root.optInt("version", -1)
        }
        require(schemaVersion in MIN_SCHEMA_VERSION..MAX_SCHEMA_VERSION) {
            "Unsupported note schema version: $schemaVersion"
        }
        val array = root.optJSONArray("notes") ?: throw IllegalArgumentException("Missing notes")
        require(array.length() in 1..MAX_NOTES) { "Invalid note count" }
        return buildList {
            for (index in 0 until array.length()) {
                add(decodeNote(array.getJSONObject(index), index, schemaVersion, now))
            }
        }
    }

    private fun decodeNote(
        value: JSONObject,
        noteIndex: Int,
        schemaVersion: Int,
        now: Long
    ): NoteImport {
        val title = value.getString("title")
        require(title.length <= MAX_TITLE_LENGTH) {
            "Note ${noteIndex + 1} title exceeds $MAX_TITLE_LENGTH characters"
        }
        val lineTextsAndMetadata = if (schemaVersion < 3) {
            val content = value.getString("content")
            require(content.length <= MAX_CONTENT_LENGTH) {
                "Note ${noteIndex + 1} content exceeds $MAX_CONTENT_LENGTH characters"
            }
            LegacyNoteText.toLines(content).map {
                LineImport(text = it, imageDescription = null)
            }
        } else {
            val lines = value.optJSONArray("lines")
                ?: throw IllegalArgumentException("Note ${noteIndex + 1} is missing lines")
            require(lines.length() >= 1) { "Note ${noteIndex + 1} has no lines" }
            buildList {
                for (lineIndex in 0 until lines.length()) {
                    val line = lines.getJSONObject(lineIndex)
                    val position = line.optInt("position", lineIndex)
                    require(position == lineIndex) {
                        "Note ${noteIndex + 1} line positions must be contiguous"
                    }
                    val text = line.getString("text")
                    require(text.length <= MAX_CONTENT_LENGTH) {
                        "Note ${noteIndex + 1} line ${lineIndex + 1} exceeds $MAX_CONTENT_LENGTH characters"
                    }
                    val description = line.optString("imageDescription").takeIf { it.isNotEmpty() }
                    require((description?.length ?: 0) <= MAX_IMAGE_DESCRIPTION_LENGTH) {
                        "Note ${noteIndex + 1} line ${lineIndex + 1} image description exceeds " +
                            "$MAX_IMAGE_DESCRIPTION_LENGTH characters"
                    }
                    add(
                        LineImport(
                            text,
                            description,
                            line.optString("imageFile").takeIf(String::isNotBlank)
                        )
                    )
                }
            }
        }
        require(title.isNotBlank() || lineTextsAndMetadata.any { it.text.isNotBlank() }) {
            "Empty note at ${noteIndex + 1}"
        }
        val createdAt = value.optLong("createdAt", now).coerceAtLeast(0)
        val updatedAt = value.optLong("updatedAt", createdAt).coerceAtLeast(createdAt)
        val scheduledAt = value.takeIf { it.has("scheduledAt") }
            ?.optLong("scheduledAt")
            ?.takeIf { it > 0 }
        val isScheduled = value.optBoolean("isScheduled", false) &&
            scheduledAt != null &&
            scheduledAt > now
        val note = Note(
            title = title,
            createdAt = createdAt,
            updatedAt = updatedAt,
            isScheduled = isScheduled,
            scheduledAt = scheduledAt.takeIf { isScheduled },
            scheduledZoneId = value.optString("scheduledZoneId", "UTC"),
            isPinned = value.optBoolean("isPinned", false),
            isLocked = value.optBoolean("isLocked", false)
        )
        val lines = lineTextsAndMetadata.mapIndexed { position, line ->
            NoteLine(
                noteId = 0,
                position = position,
                text = line.text,
                imageDescription = line.imageDescription,
                imageFile = line.imageFile,
                createdAt = createdAt,
                updatedAt = updatedAt
            )
        }
        return NoteImport(note, lines)
    }

    private data class LineImport(
        val text: String,
        val imageDescription: String?,
        val imageFile: String? = null
    )

    const val MAX_TITLE_LENGTH = 160
    const val MAX_CONTENT_LENGTH = 100_000
    const val MAX_IMAGE_DESCRIPTION_LENGTH = 1_000
}
