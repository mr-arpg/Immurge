package com.example.emurge.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "identity_responses")
data class IdentityResponseEntity(
    @PrimaryKey val questionOrder: Int,
    val questionText: String,
    val answer: String
)
