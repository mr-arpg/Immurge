package com.example.emurge.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val monthFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", Locale("pt", "PT"))

@Composable
fun MainScreen(
    uiState: MainUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    onUrgeClick: () -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButtonPosition = FabPosition.Center,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onUrgeClick,
                containerColor = Color(0xFFD50000),
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.size(92.dp)
            ) {
                Text("URGE", fontWeight = FontWeight.Bold)
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    CalendarHeader(
                        month = uiState.currentMonth,
                        onPreviousMonth = onPreviousMonth,
                        onNextMonth = onNextMonth
                    )
                }
                item {
                    MonthlyCalendar(
                        month = uiState.currentMonth,
                        selectedDate = uiState.selectedDate,
                        summaries = uiState.daySummaries,
                        onSelectDate = onSelectDate
                    )
                }
                item {
                    // Novo timeline formatado (colapsado por defeito)
                    BetterDailyTimeline(summary = uiState.selectedDaySummary)
                }
                item { Spacer(Modifier.height(84.dp)) }
            }
        }
    }
}

@Composable
private fun CalendarHeader(
    month: YearMonth,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onPreviousMonth) {
            Text("<", style = MaterialTheme.typography.titleLarge)
        }
        Text(
            text = month.format(monthFormatter).replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold
        )
        IconButton(onClick = onNextMonth) {
            Text(">", style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
private fun MonthlyCalendar(
    month: YearMonth,
    selectedDate: LocalDate,
    summaries: Map<LocalDate, DaySummary>,
    onSelectDate: (LocalDate) -> Unit
) {
    val firstDayOfMonth = month.atDay(1)
    val leadingEmptyCells = (firstDayOfMonth.dayOfWeek.value - DayOfWeek.MONDAY.value + 7) % 7
    val daysInMonth = month.lengthOfMonth()
    val totalCells = ((leadingEmptyCells + daysInMonth + 6) / 7) * 7

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            listOf("S", "T", "Q", "Q", "S", "S", "D").forEach { dayLabel ->
                Text(
                    text = dayLabel,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        repeat(totalCells / 7) { week ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                repeat(7) { weekday ->
                    val cellIndex = week * 7 + weekday
                    val dayNumber = cellIndex - leadingEmptyCells + 1
                    if (dayNumber in 1..daysInMonth) {
                        val date = month.atDay(dayNumber)
                        val summary = summaries[date]
                        DayCell(
                            dayNumber = dayNumber,
                            moodColor = summary?.emotionalState.toMoodColor(),
                            tabMoodEmojis = summary?.tabMoodEmojis.orEmpty(),
                            isSelected = date == selectedDate,
                            onClick = { onSelectDate(date) },
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f).height(44.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    dayNumber: Int,
    moodColor: Color?,
    tabMoodEmojis: List<String>,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .padding(2.dp)
            .clip(RoundedCornerShape(10.dp))
            .border(
                width = if (isSelected) 1.5.dp else 0.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = dayNumber.toString(),
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(4.dp))
        // Pequena bolha colorida baseada na média do humor do dia
        val avgColor = averageMoodBubbleColor(tabMoodEmojis) ?: (moodColor ?: MaterialTheme.colorScheme.outlineVariant)
        Box(
            modifier = Modifier
                .width(22.dp)
                .height(8.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(avgColor)
        )
    }
}

@Composable
private fun BetterDailyTimeline(summary: DaySummary?) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Linha temporal do dia", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            // Placeholder estruturado no formato pedido (sem dados reais horários por agora)
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                TimelineEntry(
                    time = "09:32",
                    iconAndTitle = "🔴 Urge",
                    mood = "😐 Neutro",
                    details = listOf(
                        "📍 O que estava a fazer antes disto surgir?" to "Estava a trabalhar no projeto",
                        "🔍 O que estou a evitar agora mesmo?" to "Responder a um email difícil"
                    )
                )
                TimelineEntry(
                    time = "11:15",
                    iconAndTitle = "💼 Trabalho",
                    mood = "😤 Stressado",
                    details = listOf(
                        null to "Reunião correu muito mal, não me sinto ouvido"
                    )
                )
                TimelineEntry(
                    time = "14:00",
                    iconAndTitle = "✍️ Journaling livre",
                    mood = null,
                    details = listOf(
                        null to "Fui dar uma volta e senti-me melhor. Preciso de sair mais."
                    )
                )
                TimelineEntry(
                    time = "16:45",
                    iconAndTitle = "🔴 Urge",
                    mood = "😊 Bem",
                    details = listOf(
                        "📍 O que estava a fazer antes disto surgir?" to "Estava no telemóvel sem fazer nada",
                        "🔍 O que estou a evitar agora mesmo?" to "Começar a estudar"
                    )
                )
            }
        }
    }
}

@Composable
private fun MoodSparkline(series: List<Int>) {
    val stroke = 3.dp
    val values = series.filter { it in 1..5 }
    val lineColor = MaterialTheme.colorScheme.primary
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(8.dp)
    ) {
        if (values.isEmpty()) {
            Text("Sem dados de humor.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val stepX = if (values.size <= 1) w else w / (values.size - 1)
                val path = Path()
                values.forEachIndexed { index, v ->
                    val x = stepX * index
                    val y = h - (v - 1) / 4f * h
                    if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(
                    path = path,
                    color = lineColor,
                    style = Stroke(width = stroke.toPx(), cap = StrokeCap.Round)
                )
            }
        }
    }
}

@Composable
private fun TimelineEntry(
    time: String,
    iconAndTitle: String,
    mood: String?,
    details: List<Pair<String?, String>>
) {
    var expanded by remember { mutableStateOf(false) }
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("$time  $iconAndTitle", style = MaterialTheme.typography.labelLarge)
            Text(if (expanded) "▲" else "▼", modifier = Modifier.clickable { expanded = !expanded })
        }
        if (expanded) {
            if (mood != null) Text(mood, style = MaterialTheme.typography.bodyMedium)
            details.forEach { (label, content) ->
                if (label != null) {
                    Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text("→ $content", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
fun PracticalGuideSection() {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Guia Rápido",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Text("1. Nomeia: Estou a ter um pensamento mau. Ok.", style = MaterialTheme.typography.bodyMedium)
            Text("2. Não lutes: Não o sigas, observa só que existe.", style = MaterialTheme.typography.bodyMedium)
            Text(
                "3. Pergunta-te: O que estava a fazer antes disto aparecer?",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                "4. Move a atenção para algo físico: Os pés no chão, a respiração, o que está à tua frente.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun SummaryContent(summary: DaySummary) {
    Text("Urges registadas: ${summary.urgeCount}", style = MaterialTheme.typography.bodyMedium)
    Text(
        text = if (summary.journalingExcerpt.isBlank()) {
            "Journaling: sem excerto"
        } else {
            "Journaling: ${summary.journalingExcerpt}"
        },
        style = MaterialTheme.typography.bodyMedium
    )
    Text(
        text = "Estado emocional: ${summary.emotionalState.ifBlank { "sem registo" }}",
        style = MaterialTheme.typography.bodyMedium
    )
    Text(
        text = if (summary.tabMoodByCategory.isEmpty()) {
            "Mood das tabs: sem registo"
        } else {
            "Mood das tabs: ${summary.tabMoodByCategory.joinToString("  ")}"
        },
        style = MaterialTheme.typography.bodyMedium
    )
    Spacer(modifier = Modifier.height(4.dp))
    if (summary.tabJournalExcerpts.isEmpty()) {
        Text("Journaling tabs: sem registo", style = MaterialTheme.typography.bodyMedium)
    } else {
        summary.tabJournalExcerpts.forEach { excerpt ->
            Text("• ${excerpt}", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

private fun String.emojiToMoodColor(): Color? {
    val e = trim()
    return when (e) {
        "😁", "🙂" -> Color(0xFF43A047)
        "😐" -> Color(0xFFB0BEC5)
        "🙁" -> Color(0xFF5C6BC0)
        "😞" -> Color(0xFFE53935)
        else -> null
    }
}

private fun String?.toMoodColor(): Color? {
    val mood = this?.trim()?.lowercase().orEmpty()
    if (mood.isBlank()) return null
    return when {
        mood.contains("ansioso") || mood.contains("nervoso") -> Color(0xFFFFA000)
        mood.contains("triste") || mood.contains("deprim") -> Color(0xFF5C6BC0)
        mood.contains("calmo") || mood.contains("bem") || mood.contains("estável") || mood.contains("estavel") -> Color(0xFF43A047)
        mood.contains("irritado") || mood.contains("raiva") -> Color(0xFFE53935)
        else -> Color(0xFF8E24AA)
    }
}

private fun emojiToValue(e: String): Int = when (e.trim()) {
    "😁" -> 5
    "🙂" -> 4
    "😐" -> 3
    "🙁" -> 2
    "😞" -> 1
    else -> 0
}

private fun averageMoodValue(emojis: List<String>): Int? {
    val vals = emojis.map { emojiToValue(it) }.filter { it in 1..5 }
    if (vals.isEmpty()) return null
    return (vals.sum().toFloat() / vals.size).let { avg ->
        when {
            avg >= 4.5f -> 5
            avg >= 3.5f -> 4
            avg >= 2.5f -> 3
            avg >= 1.5f -> 2
            else -> 1
        }
    }
}

private fun averageMoodBubbleColor(emojis: List<String>): Color? {
    val v = averageMoodValue(emojis) ?: return null
    return when (v) {
        5, 4 -> Color(0xFF43A047) // verde
        3 -> Color(0xFFFFC107) // amarelo
        else -> Color(0xFFE53935) // vermelho
    }
}
