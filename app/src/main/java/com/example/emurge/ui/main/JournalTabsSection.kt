package com.example.emurge.ui.main

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.emurge.ui.journaling.JournalTabsViewModel
import com.example.emurge.ui.journaling.MoodScale
import java.time.LocalDate

@Composable
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
fun JournalTabsSection(
    selectedDate: LocalDate,
    viewModel: JournalTabsViewModel
) {
    LaunchedEffect(selectedDate) {
        viewModel.setSelectedDate(selectedDate)
    }

    val uiState by viewModel.uiState.collectAsState()
    // null = sem rascunho visível; "" = rascunho novo vazio; "Foo" = rascunho com texto
    var draftCategoryText by rememberSaveable { mutableStateOf<String?>(null) }
    // Se estiver a renomear, guarda o nome original
    var renameSourceCategory by rememberSaveable { mutableStateOf<String?>(null) }
    // Qual categoria abre o bottom sheet (mood + journaling)
    var editorCategory by rememberSaveable { mutableStateOf<String?>(null) }
    // Qual categoria tem o menu de contexto aberto (long press)
    var contextMenuFor by rememberSaveable { mutableStateOf<String?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }

    // Chips diretamente, sem contentor
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        uiState.categories.forEach { category ->
            val isSelected = category == uiState.selectedCategory
            val accent = categoryAccentColor(category)

            // Box permite combinedClickable funcionar corretamente
            Box {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(
                            width = if (isSelected) 1.dp else 0.dp,
                            color = if (isSelected) accent
                            else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .combinedClickable(
                            onClick = {
                                viewModel.openCategoryEditor(
                                    category = category,
                                    isNewCategory = false
                                )
                                editorCategory = category
                            },
                            onLongClick = {
                                contextMenuFor = category
                            }
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Barra de acento à esquerda
                    Box(
                        modifier = Modifier
                            .width(if (isSelected) 6.dp else 4.dp)
                            .heightIn(min = 24.dp)
                            .background(accent)
                    )
                    // Conteúdo do chip
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = category,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Menu de contexto ancorado a este chip
                DropdownMenu(
                    expanded = contextMenuFor == category,
                    onDismissRequest = { contextMenuFor = null }
                ) {
                    DropdownMenuItem(
                        text = { Text("Editar") },
                        onClick = {
                            contextMenuFor = null
                            renameSourceCategory = category
                            draftCategoryText = category
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Eliminar") },
                        onClick = {
                            contextMenuFor = null
                            if (editorCategory == category) editorCategory = null
                            if (renameSourceCategory == category) renameSourceCategory = null
                            viewModel.deleteCategory(category)
                        }
                    )
                }
            }
        }

        // Editor inline para criar / renomear uma aba
        val currentDraft = draftCategoryText
        if (currentDraft != null) {
            // Controla se o campo já foi focado pelo menos uma vez,
            // para não reagir à composição inicial sem foco.
            var hasFocused by remember { mutableStateOf(false) }

            OutlinedTextField(
                value = currentDraft,
                onValueChange = { draftCategoryText = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
                    .onFocusChanged { focus ->
                        if (focus.isFocused) {
                            hasFocused = true
                        } else if (hasFocused) {
                            // Perdeu o foco depois de ter sido focado → confirmar ou cancelar
                            val normalized = draftCategoryText.orEmpty().trim()
                            if (normalized.isNotBlank()) {
                                val renameFrom = renameSourceCategory
                                if (renameFrom != null) {
                                    viewModel.renameCategory(renameFrom, normalized)
                                } else {
                                    viewModel.createCategory(normalized)
                                }
                            }
                            renameSourceCategory = null
                            draftCategoryText = null
                        }
                    },
                singleLine = true,
                label = { Text("Nome da aba") },
                placeholder = { Text("ex.: Trabalho") },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = {
                        val normalized = draftCategoryText.orEmpty().trim()
                        if (normalized.isNotBlank()) {
                            val renameFrom = renameSourceCategory
                            if (renameFrom != null) {
                                viewModel.renameCategory(renameFrom, normalized)
                            } else {
                                viewModel.createCategory(normalized)
                            }
                        }
                        renameSourceCategory = null
                        draftCategoryText = null
                        focusManager.clearFocus()
                    }
                )
            )

            // Auto-foco no campo de texto quando aparece
            LaunchedEffect(Unit) {
                focusRequester.requestFocus()
            }
        }

        // Botão "+" sempre no fundo
        AssistChip(
            onClick = {
                if (draftCategoryText == null) {
                    renameSourceCategory = null
                    draftCategoryText = ""
                }
            },
            label = { Text("+") }
        )
    }

    // Bottom sheet para mood + journaling ao tocar numa aba
    val openedCategory = editorCategory
    if (openedCategory != null) {
        ModalBottomSheet(
            onDismissRequest = { editorCategory = null },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = openedCategory,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MoodScale.values().forEach { scale ->
                        val selected = scale == uiState.moodScale
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.selectMood(scale) },
                            label = { Text(scale.emoji()) }
                        )
                    }
                }

                OutlinedTextField(
                    value = uiState.freeText,
                    onValueChange = viewModel::setFreeText,
                    label = { Text("Journaling") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 160.dp),
                    minLines = 6
                )

                val exists = uiState.existingEntryForDayAndCategory
                Button(
                    onClick = {
                        viewModel.save()
                        editorCategory = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !uiState.saving && openedCategory.isNotBlank()
                ) {
                    Text(if (exists) "Atualizar" else "Guardar")
                }

                Text(
                    text = "Guardado por dia e ligado ao calendário.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun MoodScale.emoji(): String = when (this) {
    MoodScale.VERY_GOOD -> "😁"
    MoodScale.GOOD -> "🙂"
    MoodScale.NEUTRAL -> "😐"
    MoodScale.BAD -> "🙁"
    MoodScale.VERY_BAD -> "😞"
}

@Composable
private fun categoryAccentColor(name: String): androidx.compose.ui.graphics.Color {
    // Paleta de acentos agradável em dark mode
    val palette = listOf(
        0xFF80CBC4, // Teal 200
        0xFF81D4FA, // Light Blue 200
        0xFFE6EE9C, // Lime 200
        0xFFFFAB91, // Deep Orange 200
        0xFFCE93D8, // Purple 200
        0xFFA5D6A7, // Green 200
        0xFFFFCC80, // Orange 200
        0xFF90CAF9, // Blue 200
        0xFFF48FB1, // Pink 200
        0xFFB39DDB  // Deep Purple 200
    ).map { androidx.compose.ui.graphics.Color(it) }
    val idx = kotlin.math.abs(name.hashCode()) % palette.size
    return palette[idx]
}
