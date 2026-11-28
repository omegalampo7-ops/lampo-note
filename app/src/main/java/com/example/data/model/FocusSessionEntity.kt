package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class FocusMode(val titleEn: String, val titleAr: String, val defaultMinutes: Int) {
    WORK("Focus Sprint", "جلسة تركيز", 25),
    SHORT_BREAK("Short Rest", "استراحة قصيرة", 5),
    LONG_BREAK("Deep Recharge", "استراحة طويلة", 15)
}

@Entity(tableName = "focus_sessions")
data class FocusSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val noteId: Long = 0,
    val noteTitle: String = "",
    val durationMinutes: Int = 25,
    val mode: String = "WORK",
    val soundscapeTrack: String = "",
    val wordsWritten: Int = 0,
    val completedAt: Long = System.currentTimeMillis()
)
