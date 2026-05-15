package com.example.emurge.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "urges")
data class UrgeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val date: String,
    val time: String,
    val journalingAnswers: List<String>,
    val emotionalState: String,
    val triggers: List<String>
)
