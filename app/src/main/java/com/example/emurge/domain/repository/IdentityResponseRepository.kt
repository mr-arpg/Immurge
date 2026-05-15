package com.example.emurge.domain.repository

import com.example.emurge.domain.model.IdentityResponse
import kotlinx.coroutines.flow.Flow

interface IdentityResponseRepository {
    fun getIdentityResponses(): Flow<List<IdentityResponse>>
    suspend fun upsertIdentityResponse(identityResponse: IdentityResponse)
    suspend fun upsertIdentityResponses(identityResponses: List<IdentityResponse>)
}
