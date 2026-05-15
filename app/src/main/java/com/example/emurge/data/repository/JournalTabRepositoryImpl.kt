package com.example.emurge.data.repository

import com.example.emurge.data.local.dao.JournalTabDao
import com.example.emurge.data.mapper.toDomain
import com.example.emurge.data.mapper.toEntity
import com.example.emurge.domain.model.JournalTab
import com.example.emurge.domain.repository.JournalTabRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class JournalTabRepositoryImpl @Inject constructor(
    private val journalTabDao: JournalTabDao
) : JournalTabRepository {
    override fun getJournalTabs(): Flow<List<JournalTab>> = journalTabDao.getJournalTabs().map { entities ->
        entities.map { it.toDomain() }
    }

    override suspend fun getJournalTabById(id: Long): JournalTab? =
        journalTabDao.getJournalTabById(id)?.toDomain()

    override suspend fun upsertJournalTab(journalTab: JournalTab) {
        // Garantir 1 entrada por (categoria, data) para que o histórico no calendário seja previsível.
        journalTabDao.deleteForCategoryAndDate(journalTab.category, journalTab.date)
        journalTabDao.upsertJournalTab(journalTab.toEntity())
    }

    override suspend fun deleteJournalTab(journalTab: JournalTab) {
        journalTabDao.deleteJournalTab(journalTab.toEntity())
    }

    override suspend fun deleteByCategory(category: String) {
        journalTabDao.deleteByCategory(category)
    }

    override suspend fun deleteForCategoryAndDate(category: String, date: String) {
        journalTabDao.deleteForCategoryAndDate(category, date)
    }
}
