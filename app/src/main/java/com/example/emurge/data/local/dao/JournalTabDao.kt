package com.example.emurge.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import com.example.emurge.data.local.entity.JournalTabEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface JournalTabDao {
    @Query("SELECT * FROM journal_tabs ORDER BY date DESC, id DESC")
    fun getJournalTabs(): Flow<List<JournalTabEntity>>

    @Query("SELECT * FROM journal_tabs WHERE id = :id LIMIT 1")
    suspend fun getJournalTabById(id: Long): JournalTabEntity?

    @Upsert
    suspend fun upsertJournalTab(journalTab: JournalTabEntity)

    @Query("DELETE FROM journal_tabs WHERE category = :category AND date = :date")
    suspend fun deleteForCategoryAndDate(category: String, date: String)

    @Delete
    suspend fun deleteJournalTab(journalTab: JournalTabEntity)

    @Query("DELETE FROM journal_tabs WHERE category = :category")
    suspend fun deleteByCategory(category: String)
}
