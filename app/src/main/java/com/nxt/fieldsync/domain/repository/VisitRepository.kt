package com.nxt.fieldsync.domain.repository

import com.nxt.fieldsync.domain.model.Visit
import com.nxt.fieldsync.domain.model.VisitOutcome
import com.nxt.fieldsync.domain.model.SyncStatus
import kotlinx.coroutines.flow.Flow

interface VisitRepository {
    fun observeVisitsForToday(): Flow<List<Visit>>
    suspend fun addVisit(shopName: String, outcome: VisitOutcome, note: String)
    suspend fun getVisitsToSync(): List<Visit>
    suspend fun updateSyncStatus(visitId: String, status: SyncStatus)
}
