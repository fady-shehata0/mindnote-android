package com.mindnote.app.io

data class TextImport(
    val title: String,
    val lines: List<String>
)

object TextNoteParser {
    const val LONG_TEXT_LIMIT = 1_000

    fun parse(name: String, text: String): List<String> {
        return text.replace("\r\n", "\n").replace('\r', '\n').split('\n')
    }

    fun title(name: String): String =
        name.substringAfterLast('/').substringBeforeLast('.', name).ifBlank { "Imported text" }

    fun split(lines: List<String>, delimiter: String): List<List<String>> {
        require(delimiter.isNotBlank()) { "Delimiter cannot be blank" }
        val result = mutableListOf<MutableList<String>>()
        var current = mutableListOf<String>()
        lines.forEach { line ->
            if (line.trim() == delimiter) {
                result += current
                current = mutableListOf()
            } else {
                current += line
            }
        }
        result += current
        return result.filter { it.any(String::isNotBlank) }
    }
}
