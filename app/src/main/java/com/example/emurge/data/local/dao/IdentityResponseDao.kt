package com.example.emurge.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.emurge.data.local.entity.IdentityResponseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface IdentityResponseDao {
    @Query("SELECT * FROM identity_responses ORDER BY questionOrder ASC")
    fun getIdentityResponses(): Flow<List<IdentityResponseEntity>>

    @Upsert
    suspend fun upsertIdentityResponse(identityResponse: IdentityResponseEntity)

    @Upsert
    suspend fun upsertIdentityResponses(identityResponses: List<IdentityResponseEntity>)
}
