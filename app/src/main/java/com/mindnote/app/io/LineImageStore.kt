package com.mindnote.app.io

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.util.UUID
import kotlin.math.max

object LineImageStore {
    fun import(context: Context, uri: Uri): String {
        val bounds = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, bounds)
        } ?: throw IllegalArgumentException("Unreadable image")
        require(bounds.outWidth > 0 && bounds.outHeight > 0) {
            "Unsupported image"
        }
        val options = BitmapFactory.Options().apply {
            inSampleSize = sampleSize(
                bounds.outWidth,
                bounds.outHeight,
                MAX_IMAGE_EDGE
            )
        }
        val bitmap = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, options)
        } ?: throw IllegalArgumentException("Unreadable image")
        directory(context).mkdirs()
        val file = File(directory(context), "${UUID.randomUUID()}.jpg")
        try {
            file.outputStream().use { output ->
                require(bitmap.compress(Bitmap.CompressFormat.JPEG, QUALITY, output)) {
                    "Could not save image"
                }
            }
        } finally {
            bitmap.recycle()
        }
        return file.name
    }

    fun file(context: Context, name: String): File {
        require(name == File(name).name) { "Invalid image filename" }
        return File(directory(context), name)
    }

    fun delete(context: Context, name: String?) {
        if (name != null) file(context, name).delete()
    }

    fun install(context: Context, name: String, bytes: ByteArray) {
        requireSafeName(name)
        directory(context).mkdirs()
        val file = File(directory(context), name)
        file.outputStream().use { it.write(bytes) }
    }

    fun nextName(): String = "${UUID.randomUUID()}.jpg"

    private fun requireSafeName(name: String) {
        require(name == File(name).name && Regex("""[A-Za-z0-9._-]+\\.jpg""").matches(name)) {
            "Invalid image filename"
        }
    }

    fun cleanupOrphans(context: Context, usedNames: Set<String>) {
        directory(context).listFiles().orEmpty()
            .asSequence()
            .filter { it.isFile && it.name !in usedNames }
            .forEach(File::delete)
    }

    fun directory(context: Context): File = File(context.filesDir, DIRECTORY)

    private fun sampleSize(width: Int, height: Int, maxEdge: Int): Int {
        var sample = 1
        var largest = max(width, height)
        while (largest / 2 >= maxEdge) {
            sample *= 2
            largest /= 2
        }
        return sample
    }

    private const val DIRECTORY = "lines"
    private const val MAX_IMAGE_EDGE = 2_048
    private const val QUALITY = 88
}
