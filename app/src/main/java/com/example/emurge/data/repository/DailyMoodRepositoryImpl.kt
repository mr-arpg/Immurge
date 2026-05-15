package com.example.emurge.data.repository

import com.example.emurge.data.local.dao.DailyMoodDao
import com.example.emurge.data.mapper.toDomain
import com.example.emurge.data.mapper.toEntity
import com.example.emurge.domain.model.DailyMood
import com.example.emurge.domain.repository.DailyMoodRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class DailyMoodRepositoryImpl @Inject constructor(
    private val dailyMoodDao: DailyMoodDao
) : DailyMoodRepository {
    override fun getDailyMoods(): Flow<List<DailyMood>> = dailyMoodDao.getDailyMoods().map { entities ->
        entities.map { it.toDomain() }
    }

    override suspend fun getDailyMoodByDate(date: String): DailyMood? =
        dailyMoodDao.getDailyMoodByDate(date)?.toDomain()

    override suspend fun upsertDailyMood(dailyMood: DailyMood) {
        dailyMoodDao.upsertDailyMood(dailyMood.toEntity())
    }

    override suspend fun deleteDailyMood(dailyMood: DailyMood) {
        dailyMoodDao.deleteDailyMood(dailyMood.toEntity())
    }
}
