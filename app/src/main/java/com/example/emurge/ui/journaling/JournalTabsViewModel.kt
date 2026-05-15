package com.example.emurge.ui.journaling

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.emurge.domain.model.JournalTab
import com.example.emurge.domain.repository.JournalTabRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private val isoDate: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE

enum class MoodScale { VERY_GOOD, GOOD, NEUTRAL, BAD, VERY_BAD }

private fun MoodScale.emoji(): String = when (this) {
    MoodScale.VERY_GOOD -> "😁"
    MoodScale.GOOD -> "🙂"
    MoodScale.NEUTRAL -> "😐"
    MoodScale.BAD -> "🙁"
    MoodScale.VERY_BAD -> "😞"
}

@HiltViewModel
class JournalTabsViewModel @Inject constructor(
    private val journalTabRepository: JournalTabRepository
) : ViewModel() {

    data class JournalTabsUiState(
        val selectedDate: LocalDate = LocalDate.now(),
        val categories: List<String> = emptyList(),
        val selectedCategory: String? = null,
        val newCategoryText: String = "",
        val moodScale: MoodScale = MoodScale.NEUTRAL,
        val moodEmoji: String = MoodScale.NEUTRAL.emoji(),
        val freeText: String = "",
        val existingEntryForDayAndCategory: Boolean = false,
        val saving: Boolean = false
    )

    private val _uiState = MutableStateFlow(JournalTabsUiState())
    val uiState: StateFlow<JournalTabsUiState> = _uiState.asStateFlow()

    private val latestTabsCache = MutableStateFlow<List<JournalTab>>(emptyList())
    private var isDirty: Boolean = false

    init {
        viewModelScope.launch {
            journalTabRepository.getJournalTabs().collectLatest { tabs ->
                latestTabsCache.value = tabs
                val computedCategories = tabs.map { it.category }.distinct().sorted()
                var selectedAfterUpdate: String? = null
                var selectedDateAfterUpdate: LocalDate = _uiState.value.selectedDate
                var shouldReloadEntry = false
                _uiState.update { state ->
                    val pending = state.newCategoryText.trim()
                    val withPending = if (pending.isNotBlank() && !computedCategories.contains(pending)) {
                        computedCategories + pending
                    } else computedCategories
                    val finalCategories = withPending.sorted()

                    val selected = state.selectedCategory?.takeIf { it in finalCategories } ?: finalCategories.firstOrNull()
                    selectedAfterUpdate = selected
                    selectedDateAfterUpdate = state.selectedDate
                    shouldReloadEntry = !isDirty
                    state.copy(categories = finalCategories, selectedCategory = selected)
                }
                if (shouldReloadEntry) {
                    loadEntryForSelectedDayAndCategory(
                        categories = _uiState.value.categories,
                        selectedCategory = selectedAfterUpdate,
                        selectedDate = selectedDateAfterUpdate,
                        tabs = tabs
                    )
                }
            }
        }
    }

    fun setSelectedDate(date: LocalDate) {
        _uiState.update { it.copy(selectedDate = date) }
        loadEntryForSelectedDayAndCategory(
            categories = uiState.value.categories,
            selectedCategory = uiState.value.selectedCategory,
            selectedDate = date,
            tabs = latestTabsCache.value
        )
    }

    fun selectCategory(category: String) {
        isDirty = false
        _uiState.update { it.copy(selectedCategory = category) }
        loadEntryForSelectedDayAndCategory(
            categories = uiState.value.categories,
            selectedCategory = category,
            selectedDate = uiState.value.selectedDate,
            tabs = latestTabsCache.value
        )
    }

    fun openCategoryEditor(category: String, isNewCategory: Boolean) {
        if (isNewCategory) {
            isDirty = false
            _uiState.update {
                it.copy(
                    selectedCategory = category,
                    moodScale = MoodScale.NEUTRAL,
                    moodEmoji = MoodScale.NEUTRAL.emoji(),
                    freeText = "",
                    existingEntryForDayAndCategory = false
                )
            }
            return
        }
        selectCategory(category)
    }

    fun setNewCategoryText(value: String) {
        _uiState.update { it.copy(newCategoryText = value) }
    }

    fun createPendingCategory() {
        val pending = _uiState.value.newCategoryText.trim()
        if (pending.isBlank()) return
        isDirty = false
        selectCategory(pending)
        _uiState.update { it.copy(newCategoryText = "") }
    }

    fun beginDraftCategory() {
        _uiState.update { it.copy(newCategoryText = "") }
    }

    fun cancelDraftCategory() {
        _uiState.update { it.copy(newCategoryText = "") }
    }

    fun commitDraftCategoryIfAny() {
        val pending = _uiState.value.newCategoryText.trim()
        if (pending.isBlank()) {
            cancelDraftCategory()
            return
        }
        createPendingCategory()
    }

    fun selectMood(scale: MoodScale) {
        isDirty = true
        _uiState.update {
            it.copy(
                moodScale = scale,
                moodEmoji = scale.emoji()
            )
        }
    }

    fun setFreeText(value: String) {
        isDirty = true
        _uiState.update { it.copy(freeText = value) }
    }

    fun save() {
        val category = _uiState.value.selectedCategory ?: return
        val dateIso = _uiState.value.selectedDate.format(isoDate)
        val moodEmoji = _uiState.value.moodEmoji
        val text = _uiState.value.freeText

        viewModelScope.launch {
            _uiState.update { it.copy(saving = true) }
            journalTabRepository.upsertJournalTab(
                JournalTab(
                    id = 0L,
                    category = category,
                    moodEmoji = moodEmoji,
                    freeText = text,
                    date = dateIso
                )
            )
            isDirty = false
            _uiState.update { it.copy(saving = false, existingEntryForDayAndCategory = true) }
        }
    }

    fun beginRenameCategory(category: String) {
        _uiState.update { it.copy(selectedCategory = category, newCategoryText = category) }
    }

    fun commitRenameCategory() {
        val original = _uiState.value.selectedCategory ?: return
        val renamed = _uiState.value.newCategoryText.trim()
        if (renamed.isBlank() || renamed == original) {
            _uiState.update { it.copy(newCategoryText = "") }
            return
        }
        viewModelScope.launch {
            val dateIso = _uiState.value.selectedDate.format(isoDate)
            // migrate today's entry if exists
            val entry = latestTabsCache.value.firstOrNull { it.category == original && it.date == dateIso }
            if (entry != null) {
                journalTabRepository.deleteForCategoryAndDate(original, dateIso) // will need DAO; fallback: upsert overwrites
                journalTabRepository.upsertJournalTab(
                    entry.copy(category = renamed)
                )
            }
            _uiState.update { it.copy(selectedCategory = renamed, newCategoryText = "") }
        }
    }

    fun deleteCategory(category: String) {
        viewModelScope.launch {
            journalTabRepository.deleteByCategory(category)
        }
    }

    fun createCategory(category: String) {
        val normalized = category.trim()
        if (normalized.isBlank()) return
        val dateIso = _uiState.value.selectedDate.format(isoDate)
        viewModelScope.launch {
            val existsToday = latestTabsCache.value.any { it.category == normalized && it.date == dateIso }
            if (!existsToday) {
                journalTabRepository.upsertJournalTab(
                    JournalTab(
                        id = 0L,
                        category = normalized,
                        moodEmoji = MoodScale.NEUTRAL.emoji(),
                        freeText = "",
                        date = dateIso
                    )
                )
            }
            isDirty = false
            _uiState.update { it.copy(selectedCategory = normalized, newCategoryText = "") }
        }
    }

    fun renameCategory(oldCategory: String, newCategory: String) {
        val oldNormalized = oldCategory.trim()
        val newNormalized = newCategory.trim()
        if (oldNormalized.isBlank() || newNormalized.isBlank() || oldNormalized == newNormalized) return
        viewModelScope.launch {
            val entries = latestTabsCache.value.filter { it.category == oldNormalized }
            entries.forEach { entry ->
                journalTabRepository.upsertJournalTab(
                    entry.copy(
                        id = 0L,
                        category = newNormalized
                    )
                )
            }
            journalTabRepository.deleteByCategory(oldNormalized)
            _uiState.update { it.copy(selectedCategory = newNormalized, newCategoryText = "") }
        }
    }

    private fun loadEntryForSelectedDayAndCategory(
        categories: List<String>,
        selectedCategory: String?,
        selectedDate: LocalDate,
        tabs: List<JournalTab>
    ) {
        val cat = selectedCategory?.takeIf { it in categories } ?: return
        val dateIso = selectedDate.format(isoDate)
        val entry = tabs.firstOrNull { it.category == cat && it.date == dateIso }
        if (entry != null) {
            _uiState.update {
                it.copy(
                    categories = categories,
                    selectedCategory = cat,
                    moodScale = moodScaleFromEmoji(entry.moodEmoji),
                    moodEmoji = entry.moodEmoji,
                    freeText = entry.freeText,
                    existingEntryForDayAndCategory = true
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    categories = categories,
                    selectedCategory = cat,
                    moodScale = MoodScale.NEUTRAL,
                    moodEmoji = MoodScale.NEUTRAL.emoji(),
                    freeText = "",
                    existingEntryForDayAndCategory = false
                )
            }
        }
    }
}

private fun moodScaleFromEmoji(emoji: String): MoodScale = when (emoji.trim()) {
    "😁" -> MoodScale.VERY_GOOD
    "🙂" -> MoodScale.GOOD
    "😐" -> MoodScale.NEUTRAL
    "🙁" -> MoodScale.BAD
    "😞" -> MoodScale.VERY_BAD
    else -> MoodScale.NEUTRAL
}

