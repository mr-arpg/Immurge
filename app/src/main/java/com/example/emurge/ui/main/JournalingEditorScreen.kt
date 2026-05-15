package com.example.emurge.ui.main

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Scaffold
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.CircleShape
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalingEditorScreen(
    isActive: Boolean
) {
    var text by remember { mutableStateOf("") }
    var showMoodPicker by remember { mutableStateOf(false) }
    val emojis = listOf("😭", "☹️", "😐", "🙂", "🤩")
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()
    var textHeightPx by remember { mutableStateOf(0) }
    var lineHeightPx by remember { mutableStateOf(0) }
    val density = LocalDensity.current

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButtonPosition = FabPosition.Center,
        floatingActionButton = {
            if (text.isNotBlank()) {
                FloatingActionButton(
                    onClick = { showMoodPicker = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = CircleShape,
                    modifier = Modifier.size(92.dp)
                ) {
                    Text("JOURNAL IT", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            val viewportHeightPx = with(density) { maxHeight.toPx() }
            // Objetivo: manter a última linha centrada verticalmente até o topo tocar
            val desiredCaretY = viewportHeightPx / 2f
            val contentHeightPx = textHeightPx.coerceAtLeast(lineHeightPx.coerceAtLeast(1))
            val topPadPx = (desiredCaretY - contentHeightPx).coerceAtLeast(0f)
            val topPadDp = with(density) { topPadPx.toDp() }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
            ) {
                // Espaço dinâmico em cima para simular “typewriter”
                Spacer(modifier = Modifier.height(topPadDp))
                BasicTextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester),
                    textStyle = TextStyle(
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 18.sp,
                        lineHeight = 24.sp
                    ),
                    cursorBrush = if (isActive) {
                        SolidColor(MaterialTheme.colorScheme.onBackground)
                    } else {
                        SolidColor(Color.Transparent)
                    },
                    onTextLayout = { layout: TextLayoutResult ->
                        textHeightPx = layout.size.height
                        if (layout.lineCount > 0) {
                            val lh = layout.getLineBottom(0) - layout.getLineTop(0)
                            lineHeightPx = lh.roundToInt()
                        }
                    }
                )
                Spacer(modifier = Modifier.height(160.dp))
            }
        }
    }

    LaunchedEffect(isActive) {
        if (isActive) {
            focusRequester.requestFocus()
        } else {
            focusManager.clearFocus(force = true)
            showMoodPicker = false
        }
    }

    if (showMoodPicker) {
        ModalBottomSheet(
            onDismissRequest = { showMoodPicker = false },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Como te sentes agora?", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    emojis.forEach { e ->
                        Button(
                            onClick = {
                                // TODO: guardar (text, e) de forma persistente
                                text = ""
                                showMoodPicker = false
                                focusManager.clearFocus()
                            },
                            enabled = text.isNotBlank()
                        ) {
                            Text(e)
                        }
                    }
                }
            }
        }
    }
}

