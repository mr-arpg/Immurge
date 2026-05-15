package com.example.emurge.di

import android.content.Context
import androidx.room.Room
import com.example.emurge.data.local.AppDatabase
import com.example.emurge.data.local.dao.DailyMoodDao
import com.example.emurge.data.local.dao.IdentityResponseDao
import com.example.emurge.data.local.dao.JournalTabDao
import com.example.emurge.data.local.dao.UrgeDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "emurge_database"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    fun provideUrgeDao(database: AppDatabase): UrgeDao = database.urgeDao()

    @Provides
    fun provideJournalTabDao(database: AppDatabase): JournalTabDao = database.journalTabDao()

    @Provides
    fun provideDailyMoodDao(database: AppDatabase): DailyMoodDao = database.dailyMoodDao()

    @Provides
    fun provideIdentityResponseDao(database: AppDatabase): IdentityResponseDao =
        database.identityResponseDao()
}
