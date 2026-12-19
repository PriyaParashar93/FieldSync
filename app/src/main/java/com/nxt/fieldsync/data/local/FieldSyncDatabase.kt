package com.nxt.fieldsync.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [VisitEntity::class], version = 1, exportSchema = false)
abstract class FieldSyncDatabase : RoomDatabase() {
    abstract fun visitDao(): VisitDao
}
