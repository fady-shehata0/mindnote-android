package com.mindnote.app.data

import kotlinx.coroutines.flow.Flow

class NoteRepository(private val dao: NoteDao) {
    val notes: Flow<List<Note>> = dao.observeAll()

    fun search(query: String): Flow<List<Note>> {
        val escaped = query.trim().replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_")
        return if (escaped.isBlank()) notes else dao.observeMatching("%$escaped%")
    }

    suspend fun save(note: Note): Long = if (note.id == 0L) {
        dao.insert(note)
    } else {
        dao.update(note)
        note.id
    }

    suspend fun saveAll(notes: List<Note>): List<Long> = dao.insertAll(notes)

    suspend fun get(id: Long): Note? = dao.get(id)

    suspend fun delete(note: Note) = dao.delete(note)

    suspend fun pendingReminders(now: Long): List<Note> = dao.pendingReminders(now)

    suspend fun markReminderDelivered(id: Long) = dao.markReminderDelivered(id)
}
