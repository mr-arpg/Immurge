package com.example.emurge.ui.urge

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.emurge.domain.model.DailyMood
import com.example.emurge.domain.model.IdentityResponse
import com.example.emurge.domain.model.Urge
import com.example.emurge.domain.repository.DailyMoodRepository
import com.example.emurge.domain.repository.IdentityResponseRepository
import com.example.emurge.domain.repository.UrgeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val identityQuestions = listOf(
    "O que quero construir?",
    "O que me faz sentir vivo fora disto?",
    "Que pessoa quero ser daqui a 2 anos?"
)

enum class UrgeStep { BREATHING, FEELING, TRIGGER, DISTRACTION, JOURNALING, IDENTITY, FINAL }
enum class FeelingLevel { VERY_GOOD, GOOD, NEUTRAL, BAD, VERY_BAD }
enum class DistractionType { JOKE, MATH }

data class MathChallenge(
    val question: String,
    val options: List<Int>,
    val correct: Int,
    val selected: Int? = null
)

data class UrgeFlowUiState(
    val step: UrgeStep = UrgeStep.BREATHING,
    val feelingLevel: FeelingLevel? = null,
    val boredSelected: Boolean = false,
    val lowEnergySelected: Boolean = false,
    val stressSelected: Boolean = false,
    val otherSelected: Boolean = false,
    val otherText: String = "",
    val boredIntensity: Float = 0f,
    val lowEnergyIntensity: Float = 0f,
    val stressIntensity: Float = 0f,
    val otherIntensity: Float = 0f,
    val visualTrigger: Boolean? = null,
    val triggerDescription: String = "",
    val distractionType: DistractionType? = null,
    val jokeSetup: String = "",
    val jokePunchline: String = "",
    val jokeLoading: Boolean = false,
    val jokeError: String? = null,
    val mathChallenge: MathChallenge? = null,
    val journalBefore: String = "",
    val journalAvoiding: String = "",
    val identityAnswers: List<String> = listOf("", "", ""),
    val identityCompletedToday: Boolean = false,
    val identityEditing: Boolean = true,
    val saving: Boolean = false
)

@HiltViewModel
class UrgeFlowViewModel @Inject constructor(
    private val urgeRepository: UrgeRepository,
    private val dailyMoodRepository: DailyMoodRepository,
    private val identityResponseRepository: IdentityResponseRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(UrgeFlowUiState())
    val uiState: StateFlow<UrgeFlowUiState> = _uiState.asStateFlow()

    init {
        loadIdentityContext()
    }

    fun nextStep() {
        when (_uiState.value.step) {
            UrgeStep.BREATHING -> _uiState.value = _uiState.value.copy(step = UrgeStep.FEELING)
            UrgeStep.FEELING -> _uiState.value = _uiState.value.copy(step = UrgeStep.TRIGGER)
            UrgeStep.TRIGGER -> {
                val type = if (Random.nextBoolean()) DistractionType.JOKE else DistractionType.MATH
                _uiState.value = _uiState.value.copy(step = UrgeStep.DISTRACTION, distractionType = type)
                if (type == DistractionType.JOKE) loadJoke() else generateMathChallenge()
            }
            UrgeStep.DISTRACTION -> _uiState.value = _uiState.value.copy(step = UrgeStep.JOURNALING)
            UrgeStep.JOURNALING -> _uiState.value = _uiState.value.copy(step = UrgeStep.IDENTITY)
            UrgeStep.IDENTITY -> persistAndFinish()
            UrgeStep.FINAL -> Unit
        }
    }

    fun reset() {
        _uiState.value = UrgeFlowUiState()
        loadIdentityContext()
    }

    fun setFeeling(level: FeelingLevel) {
        _uiState.value = _uiState.value.copy(feelingLevel = level)
    }

    fun toggleBored() {
        _uiState.value = _uiState.value.copy(boredSelected = !_uiState.value.boredSelected)
    }

    fun toggleLowEnergy() {
        _uiState.value = _uiState.value.copy(lowEnergySelected = !_uiState.value.lowEnergySelected)
    }

    fun toggleStress() {
        _uiState.value = _uiState.value.copy(stressSelected = !_uiState.value.stressSelected)
    }

    fun toggleOther() {
        _uiState.value = _uiState.value.copy(otherSelected = !_uiState.value.otherSelected)
    }

    fun setOtherText(value: String) {
        _uiState.value = _uiState.value.copy(otherText = value)
    }

    fun setBoredIntensity(value: Float) {
        _uiState.value = _uiState.value.copy(boredIntensity = value)
    }

    fun setLowEnergyIntensity(value: Float) {
        _uiState.value = _uiState.value.copy(lowEnergyIntensity = value)
    }

    fun setStressIntensity(value: Float) {
        _uiState.value = _uiState.value.copy(stressIntensity = value)
    }

    fun setOtherIntensity(value: Float) {
        _uiState.value = _uiState.value.copy(otherIntensity = value)
    }

    fun setVisualTrigger(trigger: Boolean) {
        _uiState.value = _uiState.value.copy(visualTrigger = trigger)
    }

    fun setTriggerDescription(value: String) {
        _uiState.value = _uiState.value.copy(triggerDescription = value)
    }

    fun setJournalBefore(value: String) {
        _uiState.value = _uiState.value.copy(journalBefore = value)
    }

    fun setJournalAvoiding(value: String) {
        _uiState.value = _uiState.value.copy(journalAvoiding = value)
    }

    fun setIdentityAnswer(index: Int, value: String) {
        val updated = _uiState.value.identityAnswers.toMutableList()
        updated[index] = value
        _uiState.value = _uiState.value.copy(identityAnswers = updated)
    }

    fun setIdentityEditing(value: Boolean) {
        _uiState.value = _uiState.value.copy(identityEditing = value)
    }

    fun chooseMathOption(value: Int) {
        val challenge = _uiState.value.mathChallenge ?: return
        _uiState.value = _uiState.value.copy(mathChallenge = challenge.copy(selected = value))
    }

    fun refreshDistraction() {
        when (_uiState.value.distractionType) {
            DistractionType.JOKE -> loadJoke()
            DistractionType.MATH -> generateMathChallenge()
            null -> Unit
        }
    }

    private fun loadIdentityContext() {
        viewModelScope.launch {
            val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
            val savedIdentity = identityResponseRepository.getIdentityResponses().first()
            val byQuestion = savedIdentity.associateBy { it.questionOrder }
            val defaults = (1..3).map { byQuestion[it]?.answer.orEmpty() }
            val todayMood = dailyMoodRepository.getDailyMoodByDate(today)
            val todayAnswers = if (todayMood != null) {
                listOf(todayMood.identityAnswer1, todayMood.identityAnswer2, todayMood.identityAnswer3)
            } else {
                defaults
            }
            _uiState.value = _uiState.value.copy(
                identityAnswers = todayAnswers,
                identityCompletedToday = todayMood != null,
                identityEditing = todayMood == null
            )
        }
    }

    private fun persistAndFinish() {
        viewModelScope.launch {
            val current = _uiState.value
            val date = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
            val time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
            _uiState.value = current.copy(saving = true)

            identityResponseRepository.upsertIdentityResponses(
                identityQuestions.mapIndexed { index, question ->
                    IdentityResponse(
                        questionOrder = index + 1,
                        questionText = question,
                        answer = current.identityAnswers[index]
                    )
                }
            )

            dailyMoodRepository.upsertDailyMood(
                DailyMood(
                    date = date,
                    identityAnswer1 = current.identityAnswers[0],
                    identityAnswer2 = current.identityAnswers[1],
                    identityAnswer3 = current.identityAnswers[2]
                )
            )

            urgeRepository.upsertUrge(
                Urge(
                    date = date,
                    time = time,
                    journalingAnswers = listOf(current.journalBefore, current.journalAvoiding),
                    emotionalState = current.feelingLevel.toEmotionalState(current),
                    triggers = buildList {
                        if (current.visualTrigger == true && current.triggerDescription.isNotBlank()) {
                            add(current.triggerDescription)
                        } else if (current.visualTrigger == true) {
                            add("Gatilho visual sem descricao")
                        } else if (current.visualTrigger == false) {
                            add("Sem gatilho visual")
                        }
                    }
                )
            )

            _uiState.value = _uiState.value.copy(
                saving = false,
                identityCompletedToday = true,
                identityEditing = false,
                step = UrgeStep.FINAL
            )
        }
    }

    private fun generateMathChallenge() {
        val a = Random.nextInt(100, 1000)
        val b = Random.nextInt(100, 1000)
        val sum = a + b
        val options = mutableSetOf(sum)
        while (options.size < 4) options += sum + Random.nextInt(-40, 41)
        _uiState.value = _uiState.value.copy(
            mathChallenge = MathChallenge(
                question = "$a + $b = ?",
                options = options.shuffled(),
                correct = sum
            )
        )
    }

    private fun loadJoke() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(jokeLoading = true, jokeError = null)
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    val url = URL("https://official-joke-api.appspot.com/random_joke")
                    val conn = (url.openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"
                        connectTimeout = 5000
                        readTimeout = 5000
                    }
                    conn.inputStream.bufferedReader().use { it.readText() }.also { conn.disconnect() }
                }
            }
            result.onSuccess { json ->
                _uiState.value = _uiState.value.copy(
                    jokeLoading = false,
                    jokeSetup = extractJsonValue(json, "setup"),
                    jokePunchline = extractJsonValue(json, "punchline")
                )
            }.onFailure {
                _uiState.value = _uiState.value.copy(jokeLoading = false, jokeError = "Nao foi possivel carregar a piada.")
            }
        }
    }
}

@Composable
fun UrgeFlowScreen(
    uiState: UrgeFlowUiState,
    onNext: () -> Unit,
    onClose: () -> Unit,
    onFeelingSelect: (FeelingLevel) -> Unit,
    onToggleBored: () -> Unit,
    onToggleLowEnergy: () -> Unit,
    onToggleStress: () -> Unit,
    onToggleOther: () -> Unit,
    onOtherTextChange: (String) -> Unit,
    onBoredIntensityChange: (Float) -> Unit,
    onLowEnergyIntensityChange: (Float) -> Unit,
    onStressIntensityChange: (Float) -> Unit,
    onOtherIntensityChange: (Float) -> Unit,
    onVisualTriggerSelect: (Boolean) -> Unit,
    onTriggerDescriptionChange: (String) -> Unit,
    onMathOptionSelect: (Int) -> Unit,
    onRefreshDistraction: () -> Unit,
    onJournalBeforeChange: (String) -> Unit,
    onJournalAvoidingChange: (String) -> Unit,
    onIdentityAnswerChange: (Int, String) -> Unit,
    onEditIdentity: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize().background(Color(0xCC000000)).padding(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxSize().align(Alignment.Center),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onClick = onClose, modifier = Modifier.align(Alignment.End)) { Text("Fechar") }
                when (uiState.step) {
                    UrgeStep.BREATHING -> BreathingStep()
                    UrgeStep.FEELING -> FeelingStep(
                        uiState, onFeelingSelect, onToggleBored, onToggleLowEnergy, onToggleStress,
                        onToggleOther, onOtherTextChange, onBoredIntensityChange, onLowEnergyIntensityChange,
                        onStressIntensityChange, onOtherIntensityChange
                    )
                    UrgeStep.TRIGGER -> TriggerStep(uiState, onVisualTriggerSelect, onTriggerDescriptionChange)
                    UrgeStep.DISTRACTION -> DistractionStep(uiState, onMathOptionSelect, onRefreshDistraction)
                    UrgeStep.JOURNALING -> JournalingStep(uiState, onJournalBeforeChange, onJournalAvoidingChange)
                    UrgeStep.IDENTITY -> IdentityStep(uiState, onIdentityAnswerChange, onEditIdentity)
                    UrgeStep.FINAL -> FinalStep()
                }

                Button(
                    onClick = if (uiState.step == UrgeStep.FINAL) onClose else onNext,
                    enabled = !uiState.saving,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val text = when (uiState.step) {
                        UrgeStep.BREATHING -> "Feito"
                        UrgeStep.FINAL -> "Concluir"
                        UrgeStep.IDENTITY -> if (uiState.saving) "A guardar..." else "Finalizar"
                        else -> "Avancar"
                    }
                    Text(text)
                }
            }
        }
    }
}

@Composable
private fun BreathingStep() {
    val transition = rememberInfiniteTransition(label = "breathe")
    val scale by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(animation = tween(1800), repeatMode = RepeatMode.Reverse),
        label = "scale"
    )
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Guia de Respiração Visual", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Box(Modifier.size(140.dp).scale(scale).alpha(0.9f).background(MaterialTheme.colorScheme.primary, CircleShape))
        Text(
            "Pausa. Segue com calma:\n1) Para de respirar por alguns segundos.\n2) Pressiona o topo do nariz entre os olhos com uma mao.\n3) Pressiona o peito com a outra mao.\n4) Pensa em 3 detalhes nao sexuais do que viste (cor da roupa, objeto, expressao facial).",
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

@Composable
private fun FeelingStep(
    uiState: UrgeFlowUiState,
    onFeelingSelect: (FeelingLevel) -> Unit,
    onToggleBored: () -> Unit,
    onToggleLowEnergy: () -> Unit,
    onToggleStress: () -> Unit,
    onToggleOther: () -> Unit,
    onOtherTextChange: (String) -> Unit,
    onBoredIntensityChange: (Float) -> Unit,
    onLowEnergyIntensityChange: (Float) -> Unit,
    onStressIntensityChange: (Float) -> Unit,
    onOtherIntensityChange: (Float) -> Unit
) {
    val levels = listOf(
        FeelingLevel.VERY_GOOD to "😁",
        FeelingLevel.GOOD to "🙂",
        FeelingLevel.NEUTRAL to "😐",
        FeelingLevel.BAD to "🙁",
        FeelingLevel.VERY_BAD to "😞"
    )
    val showFactors = uiState.feelingLevel == FeelingLevel.NEUTRAL || uiState.feelingLevel == FeelingLevel.BAD || uiState.feelingLevel == FeelingLevel.VERY_BAD
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Como me estou a sentir?", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            levels.forEach { (level, emoji) ->
                Text(emoji, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.clickable { onFeelingSelect(level) })
            }
        }
        if (showFactors) {
            OptionChip("Entediado", uiState.boredSelected, onToggleBored)
            if (uiState.boredSelected) IntensitySlider("Intensidade Entediado", uiState.boredIntensity, onBoredIntensityChange)
            OptionChip("Baixa energia", uiState.lowEnergySelected, onToggleLowEnergy)
            if (uiState.lowEnergySelected) IntensitySlider("Intensidade Baixa energia", uiState.lowEnergyIntensity, onLowEnergyIntensityChange)
            OptionChip("Tensao ou stress", uiState.stressSelected, onToggleStress)
            if (uiState.stressSelected) IntensitySlider("Intensidade Stress", uiState.stressIntensity, onStressIntensityChange)
            OptionChip("Outro", uiState.otherSelected, onToggleOther)
            if (uiState.otherSelected) {
                OutlinedTextField(uiState.otherText, onOtherTextChange, label = { Text("Outro") }, modifier = Modifier.fillMaxWidth())
                IntensitySlider("Intensidade Outro", uiState.otherIntensity, onOtherIntensityChange)
            }
        }
    }
}

@Composable
private fun TriggerStep(uiState: UrgeFlowUiState, onVisualTriggerSelect: (Boolean) -> Unit, onTriggerDescriptionChange: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Gatilho Visual?", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { onVisualTriggerSelect(true) }, modifier = Modifier.weight(1f)) { Text("Sim, vi algo") }
            Button(onClick = { onVisualTriggerSelect(false) }, modifier = Modifier.weight(1f)) { Text("Nao") }
        }
        if (uiState.visualTrigger == true) {
            OutlinedTextField(
                value = uiState.triggerDescription,
                onValueChange = onTriggerDescriptionChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Descreve o gatilho visual") }
            )
        }
    }
}

@Composable
private fun DistractionStep(uiState: UrgeFlowUiState, onMathOptionSelect: (Int) -> Unit, onRefreshDistraction: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Distracao", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        when (uiState.distractionType) {
            DistractionType.JOKE -> {
                Text("Piada aleatoria")
                if (uiState.jokeLoading) Text("A carregar...") else if (uiState.jokeError != null) Text(uiState.jokeError) else {
                    Text(uiState.jokeSetup, fontWeight = FontWeight.SemiBold)
                    Text(uiState.jokePunchline)
                }
            }
            DistractionType.MATH -> {
                val challenge = uiState.mathChallenge
                Text("Calculo Mental")
                if (challenge != null) {
                    Text(challenge.question, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    challenge.options.forEach { option ->
                        OptionChip(option.toString(), challenge.selected == option) { onMathOptionSelect(option) }
                    }
                }
            }
            null -> Text("A preparar distracao...")
        }
        TextButton(onClick = onRefreshDistraction) { Text("Nova distracao") }
    }
}

@Composable
private fun JournalingStep(uiState: UrgeFlowUiState, onJournalBeforeChange: (String) -> Unit, onJournalAvoidingChange: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Journaling do momento", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = uiState.journalBefore,
            onValueChange = onJournalBeforeChange,
            label = { Text("O que estava a fazer antes disto surgir?") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = uiState.journalAvoiding,
            onValueChange = onJournalAvoidingChange,
            label = { Text("O que estou a evitar agora mesmo?") },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun IdentityStep(uiState: UrgeFlowUiState, onIdentityAnswerChange: (Int, String) -> Unit, onEditIdentity: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Perguntas de Identidade", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        if (uiState.identityCompletedToday && !uiState.identityEditing) {
            identityQuestions.forEachIndexed { index, question ->
                Text(question, fontWeight = FontWeight.SemiBold)
                Text(uiState.identityAnswers[index].ifBlank { "Sem resposta." })
                Spacer(Modifier.height(4.dp))
            }
            TextButton(onClick = onEditIdentity) { Text("Editar / Adicionar") }
        } else {
            identityQuestions.forEachIndexed { index, question ->
                OutlinedTextField(
                    value = uiState.identityAnswers[index],
                    onValueChange = { onIdentityAnswerChange(index, it) },
                    label = { Text(question) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Text(
                text = if (uiState.identityCompletedToday) "Ja preenchido hoje: podes editar ou acrescentar."
                else "Preenche uma vez por dia. Depois podes rever e editar.",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun FinalStep() {
    Box(modifier = Modifier.fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
        Text(
            "Nao precisas de motivacao para comecar. Precisas de fazer uma vez. A motivacao vem depois.",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = Color(0xFFFF5252)
        )
    }
}

@Composable
private fun OptionChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxWidth().background(
            if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
            RoundedCornerShape(10.dp)
        ).clickable(onClick = onClick).padding(12.dp)
    ) { Text(label) }
}

@Composable
private fun IntensitySlider(label: String, value: Float, onValueChange: (Float) -> Unit) {
    Column {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Slider(value = value, onValueChange = onValueChange, valueRange = 0f..10f, steps = 8)
    }
}

private fun extractJsonValue(json: String, key: String): String {
    val regex = """"$key"\s*:\s*"([^"]*)"""".toRegex()
    return regex.find(json)?.groupValues?.getOrNull(1).orEmpty()
}

private fun FeelingLevel?.toEmotionalState(state: UrgeFlowUiState): String {
    val base = when (this) {
        FeelingLevel.VERY_GOOD -> "Muito bem"
        FeelingLevel.GOOD -> "Bem"
        FeelingLevel.NEUTRAL -> "Neutro"
        FeelingLevel.BAD -> "Mal"
        FeelingLevel.VERY_BAD -> "Muito mal"
        null -> "Nao definido"
    }
    val extras = buildList {
        if (state.boredSelected) add("entediado:${state.boredIntensity.toInt()}")
        if (state.lowEnergySelected) add("baixa_energia:${state.lowEnergyIntensity.toInt()}")
        if (state.stressSelected) add("stress:${state.stressIntensity.toInt()}")
        if (state.otherSelected && state.otherText.isNotBlank()) add("${state.otherText}:${state.otherIntensity.toInt()}")
    }
    return if (extras.isEmpty()) base else "$base | ${extras.joinToString(", ")}"
}
