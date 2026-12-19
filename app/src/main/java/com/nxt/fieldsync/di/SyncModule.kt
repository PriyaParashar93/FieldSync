package com.nxt.fieldsync.di

import com.nxt.fieldsync.data.remote.FakeVisitSyncService
import com.nxt.fieldsync.data.worker.WorkManagerVisitSyncScheduler
import com.nxt.fieldsync.domain.repository.VisitSyncScheduler
import com.nxt.fieldsync.domain.repository.VisitSyncService
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SyncModule {
    @Binds
    @Singleton
    abstract fun bindVisitSyncService(service: FakeVisitSyncService): VisitSyncService

    @Binds
    @Singleton
    abstract fun bindVisitSyncScheduler(scheduler: WorkManagerVisitSyncScheduler): VisitSyncScheduler
}
