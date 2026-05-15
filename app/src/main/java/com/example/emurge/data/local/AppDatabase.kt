package com.example.emurge.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.emurge.data.local.converter.StringListConverter
import com.example.emurge.data.local.dao.DailyMoodDao
import com.example.emurge.data.local.dao.IdentityResponseDao
import com.example.emurge.data.local.dao.JournalTabDao
import com.example.emurge.data.local.dao.UrgeDao
import com.example.emurge.data.local.entity.DailyMoodEntity
import com.example.emurge.data.local.entity.IdentityResponseEntity
import com.example.emurge.data.local.entity.JournalTabEntity
import com.example.emurge.data.local.entity.UrgeEntity

@Database(
    entities = [UrgeEntity::class, JournalTabEntity::class, DailyMoodEntity::class, IdentityResponseEntity::class],
    version = 1,
    exportSchema = true
)
@TypeConverters(StringListConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun urgeDao(): UrgeDao
    abstract fun journalTabDao(): JournalTabDao
    abstract fun dailyMoodDao(): DailyMoodDao
    abstract fun identityResponseDao(): IdentityResponseDao
}
