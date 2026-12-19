package com.nxt.fieldsync.data.repository

import com.nxt.fieldsync.data.local.VisitDao
import com.nxt.fieldsync.data.local.VisitEntity
import com.nxt.fieldsync.domain.model.SyncStatus
import com.nxt.fieldsync.domain.model.Visit
import com.nxt.fieldsync.domain.model.VisitOutcome
import com.nxt.fieldsync.domain.repository.VisitRepository
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

class RoomVisitRepository @Inject constructor(
    private val visitDao: VisitDao
) : VisitRepository {
    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeVisitsForToday(): Flow<List<Visit>> {
        val zone = ZoneId.systemDefault()
        return todayRanges(zone).flatMapLatest { (start, end) ->
            visitDao.observeVisitsBetween(start, end).map { entities ->
                entities.map(VisitEntity::toDomain)
            }
        }
    }

    override suspend fun addVisit(shopName: String, outcome: VisitOutcome, note: String) {
        val createdAt = System.currentTimeMillis()
        visitDao.insertIfNotRecentDuplicate(
            VisitEntity(
                id = UUID.randomUUID().toString(),
                shopName = shopName.trim(),
                outcome = outcome.name,
                note = note.trim(),
                createdAt = createdAt,
                syncStatus = SyncStatus.PENDING.name
            ),
            windowStart = createdAt - DUPLICATE_WINDOW_MS
        )
    }

    private companion object {
        const val DUPLICATE_WINDOW_MS = 2_000L
    }

    override suspend fun getVisitsToSync(): List<Visit> =
        visitDao.getVisitsToSync().map(VisitEntity::toDomain)

    override suspend fun updateSyncStatus(visitId: String, status: SyncStatus) {
        visitDao.updateSyncStatus(visitId, status.name)
    }

    private fun todayRanges(zone: ZoneId): Flow<Pair<Long, Long>> = flow {
        while (true) {
            val today = LocalDate.now(zone)
            val start = today.atStartOfDay(zone).toInstant()
            val nextDay = today.plusDays(1).atStartOfDay(zone).toInstant()
            emit(start.toEpochMilli() to nextDay.toEpochMilli())
            val waitMillis = Duration.between(Instant.now(), nextDay).toMillis()
            delay(waitMillis.coerceAtLeast(1L))
        }
    }
}

private fun VisitEntity.toDomain() = Visit(
    id = id,
    shopName = shopName,
    outcome = VisitOutcome.valueOf(outcome),
    note = note,
    createdAt = createdAt,
    syncStatus = SyncStatus.valueOf(syncStatus)
)
