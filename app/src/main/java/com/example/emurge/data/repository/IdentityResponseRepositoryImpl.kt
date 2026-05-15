package com.example.emurge.data.repository

import com.example.emurge.data.local.dao.IdentityResponseDao
import com.example.emurge.data.mapper.toDomain
import com.example.emurge.data.mapper.toEntity
import com.example.emurge.domain.model.IdentityResponse
import com.example.emurge.domain.repository.IdentityResponseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class IdentityResponseRepositoryImpl @Inject constructor(
    private val identityResponseDao: IdentityResponseDao
) : IdentityResponseRepository {
    override fun getIdentityResponses(): Flow<List<IdentityResponse>> =
        identityResponseDao.getIdentityResponses().map { entities ->
            entities.map { it.toDomain() }
        }

    override suspend fun upsertIdentityResponse(identityResponse: IdentityResponse) {
        identityResponseDao.upsertIdentityResponse(identityResponse.toEntity())
    }

    override suspend fun upsertIdentityResponses(identityResponses: List<IdentityResponse>) {
        identityResponseDao.upsertIdentityResponses(identityResponses.map { it.toEntity() })
    }
}
