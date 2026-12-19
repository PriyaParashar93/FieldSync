package com.nxt.fieldsync.di

import android.content.Context
import androidx.room.Room
import com.nxt.fieldsync.data.local.FieldSyncDatabase
import com.nxt.fieldsync.data.local.VisitDao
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
    fun provideDatabase(@ApplicationContext context: Context): FieldSyncDatabase =
        Room.databaseBuilder(context, FieldSyncDatabase::class.java, "fieldsync.db").build()

    @Provides
    fun provideVisitDao(database: FieldSyncDatabase): VisitDao = database.visitDao()
}
