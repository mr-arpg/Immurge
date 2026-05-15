package com.example.emurge.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import com.example.emurge.data.local.entity.DailyMoodEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyMoodDao {
    @Query("SELECT * FROM daily_moods ORDER BY date DESC")
    fun getDailyMoods(): Flow<List<DailyMoodEntity>>

    @Query("SELECT * FROM daily_moods WHERE date = :date LIMIT 1")
    suspend fun getDailyMoodByDate(date: String): DailyMoodEntity?

    @Upsert
    suspend fun upsertDailyMood(dailyMood: DailyMoodEntity)

    @Delete
    suspend fun deleteDailyMood(dailyMood: DailyMoodEntity)
}
