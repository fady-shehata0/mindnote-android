package com.mindnote.app

import android.app.Application
import com.mindnote.app.data.AppPreferences
import com.mindnote.app.data.MindNoteDatabase
import com.mindnote.app.data.NoteRepository

class MindNoteApplication : Application() {
    lateinit var repository: NoteRepository
        private set
    lateinit var preferences: AppPreferences
        private set

    override fun onCreate() {
        super.onCreate()
        repository = NoteRepository(MindNoteDatabase.get(this).noteDao())
        preferences = AppPreferences(this)
    }
}
