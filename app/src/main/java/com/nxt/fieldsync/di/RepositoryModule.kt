package com.nxt.fieldsync.di

import com.nxt.fieldsync.data.repository.RoomVisitRepository
import com.nxt.fieldsync.domain.repository.VisitRepository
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
    abstract fun bindVisitRepository(repository: RoomVisitRepository): VisitRepository
}
