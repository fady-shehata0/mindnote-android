package com.mindnote.app.data

import androidx.room.Embedded

data class LineSearchResult(
    @Embedded val line: NoteLine,
    val noteTitle: String
)
