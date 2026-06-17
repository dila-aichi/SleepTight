package com.example.sleeptight.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sleep_sessions")
data class SleepSession(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: String,          // e.g. "2026-05-10" (yyyy-MM-dd) for grouping/display
    val bedtime: Long,         // timestamp — when user fell asleep (screen off + 30 min)
    val wakeUpTime: Long,      // timestamp — when user woke up (screen on + 15 min)
    val durationMinutes: Long, // total sleep in minutes
    val quality: String        // "Poor" (<6h), "Good" (6–8h), "Excellent" (>8h)
)
