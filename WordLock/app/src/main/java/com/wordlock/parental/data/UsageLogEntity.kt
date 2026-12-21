package com.wordlock.parental.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usage_logs")
data class UsageLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: String, // "YYYY-MM-DD"
    val word: String,
    val isCorrect: Boolean,
    val chancesUsed: Int,
    val timestamp: Long = System.currentTimeMillis()
)
