package com.nxt.fieldsync.di

import com.nxt.fieldsync.domain.repository.VisitRepository
import com.nxt.fieldsync.domain.repository.VisitSyncService
import com.nxt.fieldsync.domain.usecase.SyncVisitsUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {
    @Provides
    fun provideSyncVisitsUseCase(
        visitRepository: VisitRepository,
        syncService: VisitSyncService
    ): SyncVisitsUseCase = SyncVisitsUseCase(visitRepository, syncService)
}
