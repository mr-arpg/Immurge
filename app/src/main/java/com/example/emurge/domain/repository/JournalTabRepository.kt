package com.example.emurge.domain.repository

import com.example.emurge.domain.model.JournalTab
import kotlinx.coroutines.flow.Flow

interface JournalTabRepository {
    fun getJournalTabs(): Flow<List<JournalTab>>
    suspend fun getJournalTabById(id: Long): JournalTab?
    suspend fun upsertJournalTab(journalTab: JournalTab)
    suspend fun deleteJournalTab(journalTab: JournalTab)
    suspend fun deleteByCategory(category: String)
    suspend fun deleteForCategoryAndDate(category: String, date: String)
}
