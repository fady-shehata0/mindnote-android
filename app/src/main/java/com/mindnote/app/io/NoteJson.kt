package com.mindnote.app.io

import com.mindnote.app.data.Note
import com.mindnote.app.BuildConfig
import org.json.JSONArray
import org.json.JSONObject

object NoteJson {
    private const val FORMAT = "mindnote"
    const val SCHEMA_VERSION = 2
    private const val LEGACY_SCHEMA_VERSION = 1
    const val MAX_IMPORT_BYTES = 5L * 1024L * 1024L
    private const val MAX_NOTES = 5_000

    fun encode(notes: List<Note>): String {
        val root = JSONObject()
            .put("format", FORMAT)
            .put("schema_version", SCHEMA_VERSION)
            .put("app_version", BuildConfig.VERSION_NAME)
            .put("exported_at", System.currentTimeMillis())
            .put("notes", JSONArray().apply {
                notes.forEach { note ->
                    put(JSONObject().apply {
                        put("title", note.title)
                        put("content", note.content)
                        put("createdAt", note.createdAt)
                        put("updatedAt", note.updatedAt)
                        put("isPinned", note.isPinned)
                        put("isScheduled", note.isScheduled)
                        if (note.scheduledAt != null) put("scheduledAt", note.scheduledAt)
                        if (note.isScheduled) put("scheduledZoneId", note.scheduledZoneId)
                    })
                }
            })
        return root.toString(2)
    }

    fun decode(json: String, now: Long): List<Note> {
        val root = JSONObject(json)
        require(root.optString("format") == FORMAT) { "Unsupported note format" }
        val schemaVersion = if (root.has("schema_version")) {
            root.optInt("schema_version", -1)
        } else {
            root.optInt("version", -1)
        }
        require(schemaVersion in LEGACY_SCHEMA_VERSION..SCHEMA_VERSION) {
            "Unsupported note schema version: $schemaVersion"
        }
        val array = root.optJSONArray("notes") ?: throw IllegalArgumentException("Missing notes")
        require(array.length() in 1..MAX_NOTES) { "Invalid note count" }
        return buildList {
            for (index in 0 until array.length()) {
                val value = array.getJSONObject(index)
                val title = value.getString("title")
                val content = value.getString("content")
                require(title.length <= MAX_TITLE_LENGTH) {
                    "Note ${index + 1} title exceeds $MAX_TITLE_LENGTH characters"
                }
                require(content.length <= MAX_CONTENT_LENGTH) {
                    "Note ${index + 1} content exceeds $MAX_CONTENT_LENGTH characters"
                }
                require(title.isNotBlank() || content.isNotBlank()) { "Empty note" }
                val createdAt = value.optLong("createdAt", now).coerceAtLeast(0)
                val updatedAt = value.optLong("updatedAt", createdAt).coerceAtLeast(createdAt)
                val scheduledAt = if (value.has("scheduledAt")) {
                    value.optLong("scheduledAt").takeIf { it > 0 }
                } else {
                    null
                }
                val isScheduled =
                    value.optBoolean("isScheduled", false) &&
                        scheduledAt != null &&
                        scheduledAt > now
                val scheduledZoneId = value.optString("scheduledZoneId", "UTC")
                add(
                    Note(
                        title = title,
                        content = content,
                        createdAt = createdAt,
                        updatedAt = updatedAt,
                        isScheduled = isScheduled,
                        scheduledAt = if (isScheduled) scheduledAt else null,
                        scheduledZoneId = scheduledZoneId,
                        isPinned = value.optBoolean("isPinned", false)
                    )
                )
            }
        }
    }

    const val MAX_TITLE_LENGTH = 160
    const val MAX_CONTENT_LENGTH = 100_000
}
