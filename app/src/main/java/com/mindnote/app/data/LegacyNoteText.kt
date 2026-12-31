package com.mindnote.app.data

object LegacyNoteText {
    fun toLines(content: String): List<String> {
        val lines = content
            .replace("\r\n", "\n")
            .replace('\r', '\n')
            .split('\n')
            .toMutableList()
        while (lines.size > 1 && lines.first().isBlank()) {
            lines.removeAt(0)
        }
        while (lines.size > 1 && lines.last().isBlank()) {
            lines.removeAt(lines.lastIndex)
        }
        return if (lines.all { it.isBlank() }) listOf("") else lines
    }
}
