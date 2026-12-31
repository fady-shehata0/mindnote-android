package com.mindnote.app.data

import kotlinx.coroutines.flow.Flow

class NoteRepository(private val dao: NoteDao) {
    val notes: Flow<List<Note>> = dao.observeAll()
    suspend fun all(): List<Note> = dao.all()
    val folders: Flow<List<Folder>> = dao.observeFolders()
    suspend fun saveFolder(folder: Folder) = if (folder.id == 0L) dao.insertFolder(folder) else {
        dao.updateFolder(folder); folder.id
    }
    suspend fun deleteFolder(folder: Folder) = dao.safelyDeleteFolder(folder)
    suspend fun moveNoteToFolder(note: Note, folderId: Long?) =
        dao.moveNoteToFolder(note.id, folderId)
    fun folderNotes(folderId: Long) = dao.observeFolderNotes(folderId)

    fun search(query: String): Flow<List<Note>> {
        val escaped = query.trim().replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_")
        return if (escaped.isBlank()) notes else dao.observeMatching("%$escaped%")
    }

    fun searchLines(query: String): Flow<List<LineSearchResult>> {
        val escaped = query.trim().replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_")
        return dao.searchLines("%$escaped%")
    }

    suspend fun save(note: Note): Long = if (note.id == 0L) {
        dao.insert(note)
    } else {
        dao.update(note)
        note.id
    }

    suspend fun save(note: Note, lines: List<String>, now: Long): Long =
        if (note.id == 0L) {
            dao.insertNoteWithLines(note, lines, now)
        } else {
            dao.update(note)
            dao.replaceLines(note.id, lines, now)
            note.id
        }

    suspend fun saveAll(notes: List<NoteImport>): List<Long> = dao.importNotes(notes)

    fun observeLines(noteId: Long): Flow<List<NoteLine>> = dao.observeLines(noteId)

    suspend fun linesFor(noteId: Long): List<NoteLine> = dao.linesFor(noteId)

    suspend fun saveLine(line: NoteLine) = if (line.id == 0L) {
        dao.insertLine(line)
    } else {
        dao.updateLine(line)
        line.id
    }

    suspend fun deleteLine(line: NoteLine) = dao.deleteLine(line)

    suspend fun reorderLines(noteId: Long, orderedIds: List<Long>) =
        dao.reorderLines(noteId, orderedIds)

    suspend fun get(id: Long): Note? = dao.get(id)

    suspend fun delete(note: Note) = dao.delete(note)

    suspend fun imageFiles(): List<String> = dao.imageFiles()

    suspend fun pendingReminders(now: Long): List<Note> = dao.pendingReminders(now)

    suspend fun markReminderDelivered(id: Long) = dao.markReminderDelivered(id)
}
