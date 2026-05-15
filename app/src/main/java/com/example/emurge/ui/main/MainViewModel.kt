package com.example.emurge.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.emurge.domain.model.DailyMood
import com.example.emurge.domain.model.JournalTab
import com.example.emurge.domain.model.Urge
import com.example.emurge.domain.repository.DailyMoodRepository
import com.example.emurge.domain.repository.JournalTabRepository
import com.example.emurge.domain.repository.UrgeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

private val isoDateFormatter: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE

@HiltViewModel
class MainViewModel @Inject constructor(
    urgeRepository: UrgeRepository,
    journalTabRepository: JournalTabRepository,
    dailyMoodRepository: DailyMoodRepository
) : ViewModel() {

    private val selectedDate = MutableStateFlow(LocalDate.now())
    private val currentMonth = MutableStateFlow(YearMonth.now())

    val uiState: StateFlow<MainUiState> = combine(
        urgeRepository.getUrges(),
        journalTabRepository.getJournalTabs(),
        dailyMoodRepository.getDailyMoods(),
        selectedDate,
        currentMonth
    ) { urges: List<Urge>, journalTabs: List<JournalTab>, dailyMoods: List<DailyMood>, selected: LocalDate, month: YearMonth ->
        val urgesByDay = urges.groupByDate { it.date }
        val tabsByDay = journalTabs.groupByDate { it.date }
        val dailyMoodByDay = dailyMoods.associateByDate { it.date }

        val summariesByDate = buildMap {
            (urgesByDay.keys + tabsByDay.keys + dailyMoodByDay.keys).forEach { date ->
                put(
                    date,
                    DaySummary(
                        date = date,
                        urgeCount = urgesByDay[date].orEmpty().size,
                        journalingExcerpt = urgesByDay[date].orEmpty().buildJournalingExcerpt(),
                        emotionalState = urgesByDay[date].orEmpty().firstOrNull()?.emotionalState.orEmpty(),
                        tabMoodEmojis = run {
                            val entries = tabsByDay[date].orEmpty().sortedBy { it.category }
                            entries.map { it.moodEmoji }
                        },
                        tabMoodByCategory = run {
                            val entries = tabsByDay[date].orEmpty().sortedBy { it.category }
                            entries.map { "${it.category} ${it.moodEmoji}" }
                        },
                        tabJournalExcerpts = run {
                            val entries = tabsByDay[date].orEmpty().sortedBy { it.category }
                            entries.map {
                                val trimmed = it.freeText.trim()
                                val excerpt = trimmed.take(80) + if (trimmed.length > 80) "..." else ""
                                "${it.category}: ${excerpt}"
                            }
                        },
                        dailyMood = dailyMoodByDay[date]
                    )
                )
            }
        }

        val selectedSummary = summariesByDate[selected]
        val recentPrevious = if (selectedSummary != null) {
            emptyList()
        } else {
            summariesByDate.values
                .filter { it.date.isBefore(selected) }
                .sortedByDescending { it.date }
                .take(3)
        }

        MainUiState(
            currentMonth = month,
            selectedDate = selected,
            daySummaries = summariesByDate,
            selectedDaySummary = selectedSummary,
            fallbackPreviousDays = recentPrevious
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState()
    )

    fun selectDate(date: LocalDate) {
        selectedDate.value = date
        currentMonth.value = YearMonth.from(date)
    }

    fun goToPreviousMonth() {
        val previous = currentMonth.value.minusMonths(1)
        currentMonth.value = previous
        adjustSelectionToVisibleMonth(previous)
    }

    fun goToNextMonth() {
        val next = currentMonth.value.plusMonths(1)
        currentMonth.value = next
        adjustSelectionToVisibleMonth(next)
    }

    private fun adjustSelectionToVisibleMonth(month: YearMonth) {
        if (YearMonth.from(selectedDate.value) != month) {
            selectedDate.value = month.atDay(1)
        }
    }
}

data class MainUiState(
    val currentMonth: YearMonth = YearMonth.now(),
    val selectedDate: LocalDate = LocalDate.now(),
    val daySummaries: Map<LocalDate, DaySummary> = emptyMap(),
    val selectedDaySummary: DaySummary? = null,
    val fallbackPreviousDays: List<DaySummary> = emptyList()
)

data class DaySummary(
    val date: LocalDate,
    val urgeCount: Int,
    val journalingExcerpt: String,
    val emotionalState: String,
    val tabMoodEmojis: List<String>,
    val tabMoodByCategory: List<String>,
    val tabJournalExcerpts: List<String>,
    val dailyMood: DailyMood?
)

private fun <T> List<T>.groupByDate(dateProvider: (T) -> String): Map<LocalDate, List<T>> {
    return mapNotNull { item ->
        runCatching { LocalDate.parse(dateProvider(item), isoDateFormatter) }.getOrNull()?.let { it to item }
    }.groupBy({ it.first }, { it.second })
}

private fun <T> List<T>.associateByDate(dateProvider: (T) -> String): Map<LocalDate, T> {
    return mapNotNull { item ->
        runCatching { LocalDate.parse(dateProvider(item), isoDateFormatter) }.getOrNull()?.let { it to item }
    }.toMap()
}

private fun List<Urge>.buildJournalingExcerpt(): String {
    val text = asSequence()
        .flatMap { it.journalingAnswers.asSequence() }
        .map { it.trim() }
        .firstOrNull { it.isNotEmpty() }
        .orEmpty()

    return if (text.length <= 120) text else "${text.take(117)}..."
}
