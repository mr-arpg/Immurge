package com.example.emurge.data.repository

import com.example.emurge.data.local.dao.UrgeDao
import com.example.emurge.data.mapper.toDomain
import com.example.emurge.data.mapper.toEntity
import com.example.emurge.domain.model.Urge
import com.example.emurge.domain.repository.UrgeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class UrgeRepositoryImpl @Inject constructor(
    private val urgeDao: UrgeDao
) : UrgeRepository {
    override fun getUrges(): Flow<List<Urge>> = urgeDao.getUrges().map { entities ->
        entities.map { it.toDomain() }
    }

    override suspend fun getUrgeById(id: Long): Urge? = urgeDao.getUrgeById(id)?.toDomain()

    override suspend fun upsertUrge(urge: Urge) {
        urgeDao.upsertUrge(urge.toEntity())
    }

    override suspend fun deleteUrge(urge: Urge) {
        urgeDao.deleteUrge(urge.toEntity())
    }
}
