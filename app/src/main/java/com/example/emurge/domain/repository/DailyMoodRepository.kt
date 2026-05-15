package com.example.emurge.domain.repository

import com.example.emurge.domain.model.DailyMood
import kotlinx.coroutines.flow.Flow

interface DailyMoodRepository {
    fun getDailyMoods(): Flow<List<DailyMood>>
    suspend fun getDailyMoodByDate(date: String): DailyMood?
    suspend fun upsertDailyMood(dailyMood: DailyMood)
    suspend fun deleteDailyMood(dailyMood: DailyMood)
}
