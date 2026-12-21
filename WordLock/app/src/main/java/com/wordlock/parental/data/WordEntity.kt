package com.wordlock.parental.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "words")
data class WordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val word: String,
    val syllableBreakdown: String,
    val pronunciationGuide: String,
    val ageGroup: String, // "4-6 Years", "7-9 Years", "10-12 Years", "13+ Years"
    val difficulty: String, // "Easy", "Medium", "Hard"
    val isCustom: Boolean = false
)
