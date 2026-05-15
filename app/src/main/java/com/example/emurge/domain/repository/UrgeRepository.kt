package com.example.emurge.domain.repository

import com.example.emurge.domain.model.Urge
import kotlinx.coroutines.flow.Flow

interface UrgeRepository {
    fun getUrges(): Flow<List<Urge>>
    suspend fun getUrgeById(id: Long): Urge?
    suspend fun upsertUrge(urge: Urge)
    suspend fun deleteUrge(urge: Urge)
}
