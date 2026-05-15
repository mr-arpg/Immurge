package com.example.emurge.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "journal_tabs")
data class JournalTabEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val category: String,
    val moodEmoji: String,
    val freeText: String,
    val date: String
)
