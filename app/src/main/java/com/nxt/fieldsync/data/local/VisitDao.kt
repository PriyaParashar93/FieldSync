package com.nxt.fieldsync.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface VisitDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(visit: VisitEntity)

    @Query("SELECT * FROM visits WHERE createdAt >= :start AND createdAt < :end ORDER BY createdAt DESC")
    fun observeVisitsBetween(start: Long, end: Long): Flow<List<VisitEntity>>

    @Query("SELECT * FROM visits WHERE syncStatus IN ('PENDING', 'SYNCING', 'FAILED') ORDER BY createdAt ASC")
    suspend fun getVisitsToSync(): List<VisitEntity>

    @Query("UPDATE visits SET syncStatus = :status WHERE id = :id")
    suspend fun updateSyncStatus(id: String, status: String)

    @Query(
        "SELECT COUNT(*) FROM visits WHERE shopName = :shopName AND outcome = :outcome " +
            "AND note = :note AND createdAt >= :since"
    )
    suspend fun countRecentDuplicate(
        shopName: String,
        outcome: String,
        note: String,
        since: Long
    ): Int

    @Transaction
    suspend fun insertIfNotRecentDuplicate(visit: VisitEntity, windowStart: Long) {
        val duplicateCount = countRecentDuplicate(
            shopName = visit.shopName,
            outcome = visit.outcome,
            note = visit.note,
            since = windowStart
        )
        if (duplicateCount == 0) {
            insert(visit)
        }
    }
}
