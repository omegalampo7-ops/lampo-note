package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "highlights")
data class HighlightEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val noteId: Long,
    val textSnippet: String,
    val annotationText: String = "",
    val colorHex: String = "#00F2FE",
    val startIndex: Int = 0,
    val endIndex: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)
