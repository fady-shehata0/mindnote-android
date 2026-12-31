package com.mindnote.app.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "note_lines",
    foreignKeys = [
        ForeignKey(
            entity = Note::class,
            parentColumns = ["id"],
            childColumns = ["noteId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("noteId"),
        Index(value = ["noteId", "position"], unique = true)
    ]
)
data class NoteLine(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val noteId: Long,
    val position: Int,
    val text: String,
    val imageFile: String? = null,
    val imageDescription: String? = null,
    val createdAt: Long,
    val updatedAt: Long
)
