package com.wordlock.parental.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface WordDao {
    @Query("SELECT * FROM words WHERE ageGroup = :ageGroup ORDER BY RANDOM()")
    fun getWordsByAge(ageGroup: String): Flow<List<WordEntity>>

    @Query("SELECT * FROM words WHERE ageGroup = :ageGroup ORDER BY RANDOM() LIMIT :limit")
    suspend fun getRandomWordsForLock(ageGroup: String, limit: Int): List<WordEntity>

    @Query("SELECT * FROM words WHERE ageGroup = :ageGroup")
    suspend fun getAllWordsByAge(ageGroup: String): List<WordEntity>

    @Query("SELECT COUNT(*) FROM words")
    suspend fun getWordCount(): Int

    @Query("SELECT word FROM words")
    suspend fun getAllWordNames(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWords(words: List<WordEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWord(word: WordEntity): Long

    @Delete
    suspend fun deleteWord(word: WordEntity)

    @Query("SELECT * FROM words ORDER BY id DESC")
    fun getAllWords(): Flow<List<WordEntity>>
}

@Dao
interface UsageLogDao {
    @Insert
    suspend fun insertLog(log: UsageLogEntity)

    @Query("SELECT COUNT(*) FROM usage_logs WHERE date = :date")
    suspend fun getTodayTotalWords(date: String): Int

    @Query("SELECT COUNT(*) FROM usage_logs WHERE date = :date AND isCorrect = 1")
    suspend fun getTodayCorrectWords(date: String): Int

    @Query("SELECT * FROM usage_logs ORDER BY timestamp DESC LIMIT 100")
    fun getRecentLogs(): Flow<List<UsageLogEntity>>
}
