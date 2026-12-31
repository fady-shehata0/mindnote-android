package com.mindnote.app.io

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.mindnote.app.data.Note
import com.mindnote.app.data.NoteLine
import java.io.File

object ShareUtils {
    fun shareNote(context: Context, note: Note, lines: List<NoteLine>) {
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
        file.writeText(NoteJson.encode(listOf(note), mapOf(note.id to lines)))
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

    fun shareLine(context: Context, line: NoteLine, includeImage: Boolean = false) {
        if (line.imageFile == null || !includeImage) {
            context.startActivity(
                Intent.createChooser(
                    Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, line.text)
                    },
                    line.text.take(40)
                )
            )
            return
        }
        val image = LineImageStore.file(context, line.imageFile)
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            image
        )
        context.startActivity(
            Intent.createChooser(
                Intent(Intent.ACTION_SEND).apply {
                    type = "image/jpeg"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_TEXT, line.text)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    clipData = android.content.ClipData.newRawUri(line.imageDescription, uri)
                },
                line.imageDescription?.ifBlank { line.text }.orEmpty().take(40)
            )
        )
    }
}

private const val CACHE_MAX_AGE = 24L * 60L * 60L * 1000L
