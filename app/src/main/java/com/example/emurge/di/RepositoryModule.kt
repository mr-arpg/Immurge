package com.example.emurge.di

import com.example.emurge.data.repository.DailyMoodRepositoryImpl
import com.example.emurge.data.repository.IdentityResponseRepositoryImpl
import com.example.emurge.data.repository.JournalTabRepositoryImpl
import com.example.emurge.data.repository.UrgeRepositoryImpl
import com.example.emurge.domain.repository.DailyMoodRepository
import com.example.emurge.domain.repository.IdentityResponseRepository
import com.example.emurge.domain.repository.JournalTabRepository
import com.example.emurge.domain.repository.UrgeRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindUrgeRepository(repository: UrgeRepositoryImpl): UrgeRepository

    @Binds
    @Singleton
    abstract fun bindJournalTabRepository(repository: JournalTabRepositoryImpl): JournalTabRepository

    @Binds
    @Singleton
    abstract fun bindDailyMoodRepository(repository: DailyMoodRepositoryImpl): DailyMoodRepository

    @Binds
    @Singleton
    abstract fun bindIdentityResponseRepository(
        repository: IdentityResponseRepositoryImpl
    ): IdentityResponseRepository
}
