package com.example.emurge.domain.model

data class JournalTab(
    val id: Long = 0L,
    val category: String,
    val moodEmoji: String,
    val freeText: String,
    val date: String
)
