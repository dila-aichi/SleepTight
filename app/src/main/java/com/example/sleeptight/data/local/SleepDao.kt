package com.example.sleeptight.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SleepDao {

    @Query("SELECT * FROM sleep_sessions ORDER BY bedtime DESC")
    fun getAllSessions(): Flow<List<SleepSession>>

    @Query("SELECT * FROM sleep_sessions WHERE date = :date LIMIT 1")
    suspend fun getSessionByDate(date: String): SleepSession?

    @Query("SELECT * FROM sleep_sessions WHERE bedtime >= :startTime ORDER BY bedtime DESC")
    fun getSessionsFrom(startTime: Long): Flow<List<SleepSession>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: SleepSession)

    @Delete
    suspend fun deleteSession(session: SleepSession)

    @Query("DELETE FROM sleep_sessions")
    suspend fun deleteAll()

    @Query("SELECT * FROM sleep_sessions ORDER BY bedtime DESC LIMIT 1")
    suspend fun getLastSession(): SleepSession?
}
