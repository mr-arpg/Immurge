package com.example.emurge.ui.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.Surface
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Button
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.emurge.ui.journaling.JournalTabsViewModel
import java.time.LocalDate

@Composable
fun SidePanelScreen(
    selectedDate: LocalDate,
    journalTabsViewModel: JournalTabsViewModel
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                PracticalGuideSection()
            }
            item {
                IdentitySection()
            }
            item {
                Spacer(modifier = Modifier.height(12.dp))
            }
            item {
                JournalTabsSection(
                    selectedDate = selectedDate,
                    viewModel = journalTabsViewModel
                )
            }
            item {
                Spacer(modifier = Modifier.height(64.dp))
            }
        }
    }
}

@Composable
private fun IdentitySection() {
    var expanded by rememberSaveable { mutableStateOf(true) }
    var q1 by rememberSaveable { mutableStateOf("") } // O que quero construir?
    var q2 by rememberSaveable { mutableStateOf("") } // O que me faz sentir vivo fora disto?
    var q3 by rememberSaveable { mutableStateOf("") } // Que pessoa quero ser daqui a 2 anos?
    var editing by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Quem quero ser", style = MaterialTheme.typography.titleMedium)
                Row {
                    IconButton(onClick = { editing = !editing }) {
                        Text(if (editing) "OK" else "Editar", style = MaterialTheme.typography.labelLarge)
                    }
                    IconButton(onClick = { expanded = !expanded }) {
                        Text(if (expanded) "−" else "+", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
            if (expanded) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                if (editing) {
                    OutlinedTextField(value = q1, onValueChange = { q1 = it }, label = { Text("O que quero construir?") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = q2, onValueChange = { q2 = it }, label = { Text("O que me faz sentir vivo fora disto?") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = q3, onValueChange = { q3 = it }, label = { Text("Que pessoa quero ser daqui a 2 anos?") }, modifier = Modifier.fillMaxWidth())
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("O que quero construir?", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(q1.ifBlank { "(sem resposta)" }, style = MaterialTheme.typography.bodyMedium)
                        Text("O que me faz sentir vivo fora disto?", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(q2.ifBlank { "(sem resposta)" }, style = MaterialTheme.typography.bodyMedium)
                        Text("Que pessoa quero ser daqui a 2 anos?", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(q3.ifBlank { "(sem resposta)" }, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}
