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

    @Query(
        "SELECT * FROM notes WHERE title LIKE :pattern ESCAPE '\\' " +
            "OR content LIKE :pattern ESCAPE '\\' " +
            "ORDER BY isPinned DESC, updatedAt DESC"
    )
    fun observeMatching(pattern: String): Flow<List<Note>>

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

    @Update
    suspend fun update(note: Note)

    @Delete
    suspend fun delete(note: Note)

    @Query("UPDATE notes SET reminderDelivered = 1 WHERE id = :id")
    suspend fun markReminderDelivered(id: Long)
}
