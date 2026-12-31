package com.mindnote.app

import android.app.Application
import com.mindnote.app.data.AppPreferences
import com.mindnote.app.data.MindNoteDatabase
import com.mindnote.app.data.NoteRepository
import com.mindnote.app.io.LineImageStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.mindnote.app.backup.WeeklyBackupWorker
import java.util.concurrent.TimeUnit

class MindNoteApplication : Application() {
    lateinit var repository: NoteRepository
        private set
    lateinit var preferences: AppPreferences
        private set

    override fun onCreate() {
        super.onCreate()
        repository = NoteRepository(MindNoteDatabase.get(this).noteDao())
        preferences = AppPreferences(this)
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "mindnote-weekly-backup",
            ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<WeeklyBackupWorker>(7, TimeUnit.DAYS).build()
        )
        CoroutineScope(Dispatchers.IO).launch {
            LineImageStore.cleanupOrphans(
                this@MindNoteApplication,
                repository.imageFiles().toSet()
            )
        }
    }
}
