package com.example.emurge.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "daily_moods",
    indices = [Index(value = ["date"], unique = true)]
)
data class DailyMoodEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val date: String,
    val identityAnswer1: String,
    val identityAnswer2: String,
    val identityAnswer3: String
)
