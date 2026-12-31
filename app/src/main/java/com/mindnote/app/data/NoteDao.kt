package com.mindnote.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY isPinned DESC, updatedAt DESC")
    fun observeAll(): Flow<List<Note>>

    @Query("SELECT * FROM notes ORDER BY isPinned DESC, updatedAt DESC")
    suspend fun all(): List<Note>

    @Query("SELECT * FROM folders ORDER BY position ASC")
    fun observeFolders(): Flow<List<Folder>>

    @Insert
    suspend fun insertFolder(folder: Folder): Long

    @Update
    suspend fun updateFolder(folder: Folder)

    @Query("UPDATE notes SET folderId = NULL WHERE folderId = :folderId")
    suspend fun clearFolderFromNotes(folderId: Long)

    @Delete
    suspend fun deleteFolder(folder: Folder)

    @Transaction
    suspend fun safelyDeleteFolder(folder: Folder) {
        clearFolderFromNotes(folder.id)
        deleteFolder(folder)
    }

    @Query("UPDATE notes SET folderId = :folderId WHERE id = :noteId")
    suspend fun moveNoteToFolder(noteId: Long, folderId: Long?)

    @Query("SELECT * FROM notes WHERE folderId = :folderId ORDER BY isPinned DESC, updatedAt DESC")
    fun observeFolderNotes(folderId: Long): Flow<List<Note>>

    @Query(
        "SELECT DISTINCT notes.* FROM notes LEFT JOIN note_lines ON note_lines.noteId = notes.id " +
            "WHERE notes.title LIKE :pattern ESCAPE '\\' " +
            "OR (notes.isLocked = 0 AND note_lines.text LIKE :pattern ESCAPE '\\') " +
            "ORDER BY notes.isPinned DESC, notes.updatedAt DESC"
    )
    fun observeMatching(pattern: String): Flow<List<Note>>

    @Query("SELECT * FROM note_lines WHERE noteId = :noteId ORDER BY position ASC")
    fun observeLines(noteId: Long): Flow<List<NoteLine>>

    @Query("SELECT * FROM note_lines WHERE noteId = :noteId ORDER BY position ASC")
    suspend fun linesFor(noteId: Long): List<NoteLine>

    @Query(
        "SELECT note_lines.*, notes.title AS noteTitle FROM note_lines " +
            "INNER JOIN notes ON notes.id = note_lines.noteId " +
            "WHERE notes.isLocked = 0 AND note_lines.text LIKE :pattern ESCAPE '\\' " +
            "ORDER BY note_lines.updatedAt DESC"
    )
    fun searchLines(pattern: String): Flow<List<LineSearchResult>>

    @Query(
        "SELECT * FROM notes WHERE isScheduled = 1 AND reminderDelivered = 0 " +
            "AND scheduledAt IS NOT NULL AND scheduledAt > :now ORDER BY scheduledAt ASC"
    )
    suspend fun pendingReminders(now: Long): List<Note>

    @Query("SELECT * FROM notes WHERE id = :id LIMIT 1")
    suspend fun get(id: Long): Note?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(note: Note): Long

    @Transaction
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAll(notes: List<Note>): List<Long>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertLine(line: NoteLine): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertLines(lines: List<NoteLine>): List<Long>

    @Update
    suspend fun updateLine(line: NoteLine)

    @Delete
    suspend fun deleteLine(line: NoteLine)

    @Query("SELECT id FROM note_lines WHERE noteId = :noteId ORDER BY position ASC")
    suspend fun lineIds(noteId: Long): List<Long>

    @Query("SELECT imageFile FROM note_lines WHERE imageFile IS NOT NULL")
    suspend fun imageFiles(): List<String>

    @Query("DELETE FROM note_lines WHERE noteId = :noteId")
    suspend fun deleteLines(noteId: Long)

    @Query("UPDATE note_lines SET position = :position WHERE id = :lineId AND noteId = :noteId")
    suspend fun updateLinePosition(noteId: Long, lineId: Long, position: Int)

    @Transaction
    suspend fun reorderLines(noteId: Long, orderedIds: List<Long>) {
        require(orderedIds.toSet() == lineIds(noteId).toSet()) {
            "Line order must contain every line exactly once"
        }
        orderedIds.forEachIndexed { index, lineId ->
            updateLinePosition(noteId, lineId, -index - 1)
        }
        orderedIds.forEachIndexed { index, lineId ->
            updateLinePosition(noteId, lineId, index)
        }
    }

    @Transaction
    suspend fun insertNoteWithLines(note: Note, texts: List<String>, now: Long): Long {
        val noteId = insert(note)
        insertLines(
            texts.mapIndexed { position, text ->
                NoteLine(
                    noteId = noteId,
                    position = position,
                    text = text,
                    createdAt = now,
                    updatedAt = now
                )
            }.ifEmpty {
                listOf(
                    NoteLine(
                        noteId = noteId,
                        position = 0,
                        text = "",
                        createdAt = now,
                        updatedAt = now
                    )
                )
            }
        )
        return noteId
    }

    @Transaction
    suspend fun replaceLines(noteId: Long, texts: List<String>, now: Long) {
        deleteLines(noteId)
        insertLines(
            texts.ifEmpty { listOf("") }.mapIndexed { position, text ->
                NoteLine(
                    noteId = noteId,
                    position = position,
                    text = text,
                    createdAt = now,
                    updatedAt = now
                )
            }
        )
    }

    @Transaction
    suspend fun importNotes(notes: List<NoteImport>): List<Long> {
        return notes.map { imported ->
            val noteId = insert(imported.note)
            insertLines(
                imported.lines.ifEmpty {
                    listOf(NoteLine(noteId = 0, position = 0, text = "", createdAt = 0, updatedAt = 0))
                }.mapIndexed { position, line ->
                    line.copy(
                        id = 0,
                        noteId = noteId,
                        position = position
                    )
                }
            )
            noteId
        }
    }

    @Update
    suspend fun update(note: Note)

    @Delete
    suspend fun delete(note: Note)

    @Query("UPDATE notes SET reminderDelivered = 1 WHERE id = :id")
    suspend fun markReminderDelivered(id: Long)
}
