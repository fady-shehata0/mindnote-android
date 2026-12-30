package com.mindnote.app.io

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.mindnote.app.data.Note
import java.io.File

object ShareUtils {
    fun shareNote(context: Context, note: Note) {
        val directory = File(context.cacheDir, "shared").apply { mkdirs() }
        directory.listFiles().orEmpty()
            .asSequence()
            .filter { it.isFile && it.lastModified() < System.currentTimeMillis() - CACHE_MAX_AGE }
            .forEach { it.delete() }
        val safeName = note.title
            .replace(Regex("""[\\/:*?"<>|]"""), "_")
            .take(60)
            .ifBlank { "note" }
        val file = File(directory, "$safeName.mindnote")
        file.writeText(NoteJson.encode(listOf(note)))
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/x-mindnote"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, note.title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            clipData = android.content.ClipData.newRawUri(note.title, uri)
        }
        context.startActivity(Intent.createChooser(intent, note.title.ifBlank { "MindNote" }))
    }
}

private const val CACHE_MAX_AGE = 24L * 60L * 60L * 1000L
