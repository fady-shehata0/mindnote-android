package com.mindnote.app.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import androidx.room.ForeignKey
import java.time.ZoneId

@Entity(
    tableName = "notes",
    foreignKeys = [
        ForeignKey(
            entity = Folder::class,
            parentColumns = ["id"],
            childColumns = ["folderId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["isScheduled", "scheduledAt"]),
        Index(value = ["updatedAt"])
    ]
)
data class Note(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val createdAt: Long,
    val updatedAt: Long,
    val isScheduled: Boolean = false,
    val scheduledAt: Long? = null,
    @ColumnInfo(defaultValue = "UTC")
    val scheduledZoneId: String = ZoneId.systemDefault().id,
    val reminderDelivered: Boolean = false,
    @ColumnInfo(defaultValue = "0")
    val isPinned: Boolean = false,
    val repeatRule: String? = null,
    val repeatUntil: Long? = null,
    @ColumnInfo(index = true)
    val folderId: Long? = null,
    @ColumnInfo(defaultValue = "0")
    val isLocked: Boolean = false
)
