package com.example.emurge.data.mapper

import com.example.emurge.data.local.entity.DailyMoodEntity
import com.example.emurge.data.local.entity.IdentityResponseEntity
import com.example.emurge.data.local.entity.JournalTabEntity
import com.example.emurge.data.local.entity.UrgeEntity
import com.example.emurge.domain.model.DailyMood
import com.example.emurge.domain.model.IdentityResponse
import com.example.emurge.domain.model.JournalTab
import com.example.emurge.domain.model.Urge

fun UrgeEntity.toDomain(): Urge = Urge(
    id = id,
    date = date,
    time = time,
    journalingAnswers = journalingAnswers,
    emotionalState = emotionalState,
    triggers = triggers
)

fun Urge.toEntity(): UrgeEntity = UrgeEntity(
    id = id,
    date = date,
    time = time,
    journalingAnswers = journalingAnswers,
    emotionalState = emotionalState,
    triggers = triggers
)

fun JournalTabEntity.toDomain(): JournalTab = JournalTab(
    id = id,
    category = category,
    moodEmoji = moodEmoji,
    freeText = freeText,
    date = date
)

fun JournalTab.toEntity(): JournalTabEntity = JournalTabEntity(
    id = id,
    category = category,
    moodEmoji = moodEmoji,
    freeText = freeText,
    date = date
)

fun DailyMoodEntity.toDomain(): DailyMood = DailyMood(
    id = id,
    date = date,
    identityAnswer1 = identityAnswer1,
    identityAnswer2 = identityAnswer2,
    identityAnswer3 = identityAnswer3
)

fun DailyMood.toEntity(): DailyMoodEntity = DailyMoodEntity(
    id = id,
    date = date,
    identityAnswer1 = identityAnswer1,
    identityAnswer2 = identityAnswer2,
    identityAnswer3 = identityAnswer3
)

fun IdentityResponseEntity.toDomain(): IdentityResponse = IdentityResponse(
    questionOrder = questionOrder,
    questionText = questionText,
    answer = answer
)

fun IdentityResponse.toEntity(): IdentityResponseEntity = IdentityResponseEntity(
    questionOrder = questionOrder,
    questionText = questionText,
    answer = answer
)
