package com.mindnote.app.io

import com.mindnote.app.BuildConfig
import com.mindnote.app.data.Note
import com.mindnote.app.data.NoteImport
import com.mindnote.app.data.NoteLine
import com.mindnote.app.data.LegacyNoteText
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

data class PackageImport(
    val notes: List<NoteImport>,
    val images: Map<String, ByteArray>
)

object NotePackage {
    const val SCHEMA_VERSION = 4
    const val MAX_ARCHIVE_BYTES = 50L * 1024L * 1024L
    private const val MAX_ENTRY_BYTES = 20L * 1024L * 1024L

    fun encode(
        notes: List<Note>,
        linesByNote: Map<Long, List<NoteLine>>,
        images: Map<String, ByteArray>
    ): String = NoteJson.encode(notes, linesByNote, schemaVersion = SCHEMA_VERSION)

    fun write(
        output: OutputStream,
        notes: List<Note>,
        linesByNote: Map<Long, List<NoteLine>>,
        images: Map<String, ByteArray>
    ) {
        ZipOutputStream(output).use { zip ->
            zip.putNextEntry(ZipEntry(MANIFEST))
            zip.write(encode(notes, linesByNote, images).toByteArray(Charsets.UTF_8))
            zip.closeEntry()
            images.toSortedMap().forEach { (name, bytes) ->
                requireSafeImageName(name)
                zip.putNextEntry(ZipEntry("$IMAGE_DIR/$name"))
                zip.write(bytes)
                zip.closeEntry()
            }
        }
    }

    fun read(bytes: ByteArray): PackageImport {
        require(bytes.size.toLong() <= MAX_ARCHIVE_BYTES) { "Archive is too large" }
        if (!isZip(bytes)) {
            return PackageImport(NoteJson.decode(bytes.toString(Charsets.UTF_8), System.currentTimeMillis()), emptyMap())
        }
        var manifest: ByteArray? = null
        val entries = linkedMapOf<String, ByteArray>()
        ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                require(!entry.isDirectory) { "Archive directories are not allowed" }
                require(
                    (entry.name == MANIFEST && manifest == null) ||
                        (entry.name != MANIFEST && !entries.containsKey(entry.name.removePrefix("$IMAGE_DIR/")))
                ) {
                    "Duplicate archive entry: ${entry.name}"
                }
                val value = readBounded(zip)
                if (entry.name == MANIFEST) {
                    manifest = value
                } else {
                    require(entry.name.startsWith("$IMAGE_DIR/")) {
                        "Unexpected archive entry: ${entry.name}"
                    }
                    val name = entry.name.removePrefix("$IMAGE_DIR/")
                    requireSafeImageName(name)
                    entries[name] = value
                }
                zip.closeEntry()
                entry = zip.nextEntry
            }
        }
        val root = JSONObject(
            manifest?.toString(Charsets.UTF_8)
                ?: throw IllegalArgumentException("Missing manifest.json")
        )
        require(root.optInt("schema_version", -1) == SCHEMA_VERSION) {
            "Unsupported note schema version: ${root.optInt("schema_version", -1)}"
        }
        val referenced = mutableSetOf<String>()
        val notes = root.optJSONArray("notes") ?: throw IllegalArgumentException("Missing notes")
        for (noteIndex in 0 until notes.length()) {
            val lines = notes.getJSONObject(noteIndex).optJSONArray("lines") ?: continue
            for (lineIndex in 0 until lines.length()) {
                val imageName = lines.getJSONObject(lineIndex).optString("imageFile").takeIf(String::isNotBlank)
                if (imageName != null) {
                    requireSafeImageName(imageName)
                    referenced += imageName
                }
            }
        }
        referenced.forEach { name ->
            require(entries.containsKey(name)) { "Missing image: $name" }
        }
        require(entries.keys == referenced) { "Archive contains unreferenced image entries" }
        val imported = NoteJson.decode(root.toString(), System.currentTimeMillis())
        return PackageImport(imported, entries)
    }

    private fun isZip(bytes: ByteArray) =
        bytes.size >= 4 &&
            bytes[0] == 0x50.toByte() &&
            bytes[1] == 0x4b.toByte()

    private fun readBounded(input: InputStream): ByteArray {
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(8 * 1024)
        var total = 0L
        while (true) {
            val read = input.read(buffer)
            if (read < 0) break
            total += read
            require(total <= MAX_ENTRY_BYTES) { "Archive entry is too large" }
            output.write(buffer, 0, read)
        }
        return output.toByteArray()
    }

    private fun requireSafeImageName(name: String) {
        require(name.isNotBlank() && name == File(name).name) { "Unsafe image name: $name" }
        require(Regex("""[A-Za-z0-9._-]+\.jpg""").matches(name)) {
            "Unsupported image name: $name"
        }
    }

    const val MANIFEST = "manifest.json"
    private const val IMAGE_DIR = "images"
}
