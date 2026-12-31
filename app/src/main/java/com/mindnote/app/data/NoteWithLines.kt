package com.mindnote.app.data

import androidx.room.Embedded
import androidx.room.Relation

data class NoteWithLines(
    @Embedded val note: Note,
    @Relation(parentColumn = "id", entityColumn = "noteId")
    val lines: List<NoteLine>
)
