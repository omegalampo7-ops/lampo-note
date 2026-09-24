package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "note_lists")
data class NoteListEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val iconName: String = "Star",
    val colorHex: String = "#00F2FE",
    val createdAt: Long = System.currentTimeMillis()
)
