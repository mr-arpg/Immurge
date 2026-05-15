package com.example.emurge.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import com.example.emurge.data.local.entity.UrgeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UrgeDao {
    @Query("SELECT * FROM urges ORDER BY date DESC, time DESC")
    fun getUrges(): Flow<List<UrgeEntity>>

    @Query("SELECT * FROM urges WHERE id = :id LIMIT 1")
    suspend fun getUrgeById(id: Long): UrgeEntity?

    @Upsert
    suspend fun upsertUrge(urge: UrgeEntity)

    @Delete
    suspend fun deleteUrge(urge: UrgeEntity)
}
