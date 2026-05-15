package com.example.emurge.domain.model

data class DailyMood(
    val id: Long = 0L,
    val date: String,
    val identityAnswer1: String,
    val identityAnswer2: String,
    val identityAnswer3: String
)
