package com.mindnote.app.backup

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.mindnote.app.MindNoteApplication
import com.mindnote.app.R
import com.mindnote.app.io.LineImageStore
import com.mindnote.app.io.NotePackage
import java.io.File

class WeeklyBackupWorker(
    context: Context,
    parameters: WorkerParameters
) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result {
        val app = applicationContext as MindNoteApplication
        return runCatching {
            val notes = app.repository.all()
            val lines = notes.associate { note ->
                note.id to app.repository.linesFor(note.id)
            }
            val unlocked = notes.filterNot { it.isLocked }
            val unlockedIds = unlocked.mapTo(hashSetOf()) { it.id }
            val unlockedLines = lines.filterKeys(unlockedIds::contains)
            val images = unlockedLines.values.flatten()
                .mapNotNull { line ->
                    line.imageFile?.let { name ->
                        val file = LineImageStore.file(applicationContext, name)
                        if (file.isFile) name to file.readBytes() else null
                    }
                }
                .toMap()
            val directory = File(applicationContext.filesDir, "backups").apply { mkdirs() }
            val timestamp = System.currentTimeMillis()
            val file = File(directory, "mindnote-$timestamp.mindnote")
            file.outputStream().use {
                NotePackage.write(it, unlocked, unlockedLines, images)
            }
            prune(directory)
            copyToSelectedFolder(file)
            app.preferences.lastBackupTime = timestamp
            app.preferences.lastBackupResult = "success"
            notifySuccess(timestamp, file.name)
        }.fold(
            onSuccess = { Result.success() },
            onFailure = {
                app.preferences.lastBackupResult = it.message ?: "failed"
                Result.retry()
            }
        )
    }

    private fun prune(directory: File) {
        directory.listFiles().orEmpty()
            .filter(File::isFile)
            .sortedByDescending(File::lastModified)
            .drop(3)
            .forEach(File::delete)
    }

    private fun copyToSelectedFolder(file: File) {
        val app = applicationContext as MindNoteApplication
        val value = app.preferences.backupFolderUri ?: return
        runCatching {
            val tree = Uri.parse(value)
            val created = DocumentsContract.createDocument(
                applicationContext.contentResolver,
                tree,
                MIME_TYPE,
                file.name
            ) ?: return
            applicationContext.contentResolver.openOutputStream(created)?.use { output ->
                file.inputStream().use { input -> input.copyTo(output) }
            }
        }.getOrElse {
            app.preferences.lastBackupResult = "folder_unavailable"
        }
    }

    private fun notifySuccess(timestamp: Long, name: String) {
        val manager = applicationContext.getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            CHANNEL,
            applicationContext.getString(R.string.backups_channel),
            NotificationManager.IMPORTANCE_LOW
        )
        channel.setSound(null, null)
        manager.createNotificationChannel(channel)
        val notification = NotificationCompat.Builder(applicationContext, CHANNEL)
            .setSmallIcon(android.R.drawable.stat_notify_sync_noanim)
            .setContentTitle(applicationContext.getString(R.string.backup_success))
            .setContentText(name)
            .setSilent(true)
            .build()
        manager.notify(9001, notification)
    }

    companion object {
        private const val CHANNEL = "mindnote_backup"
        private const val MIME_TYPE = "application/zip"
    }
}
