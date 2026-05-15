package com.example.emurge.domain.model

data class Urge(
    val id: Long = 0L,
    val date: String,
    val time: String,
    val journalingAnswers: List<String>,
    val emotionalState: String,
    val triggers: List<String>
)
