package com.nxt.fieldsync.domain.usecase

import com.nxt.fieldsync.domain.model.SyncStatus
import com.nxt.fieldsync.domain.model.Visit
import com.nxt.fieldsync.domain.repository.VisitRepository
import com.nxt.fieldsync.domain.repository.VisitSyncService
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.supervisorScope

enum class SyncResult {
    COMPLETED,
    RETRY
}

class SyncVisitsUseCase(
    private val visitRepository: VisitRepository,
    private val syncService: VisitSyncService
) {
    suspend operator fun invoke(): SyncResult {
        var shouldRetry = false
        for (batch in visitRepository.getVisitsToSync().chunked(BATCH_SIZE)) {
            val outcomes = supervisorScope {
                batch.map { visit ->
                    async { syncVisit(visit) }
                }.awaitAll()
            }

            outcomes.filterIsInstance<UploadOutcome.Failure>()
                .firstOrNull()
                ?.let { throw it.error }
            if (UploadOutcome.Retry in outcomes) shouldRetry = true
        }

        return if (shouldRetry) SyncResult.RETRY else SyncResult.COMPLETED
    }

    private suspend fun syncVisit(visit: Visit): UploadOutcome {
        visitRepository.updateSyncStatus(visit.id, SyncStatus.SYNCING)
        return try {
            syncService.upload(visit)
            visitRepository.updateSyncStatus(visit.id, SyncStatus.SYNCED)
            UploadOutcome.Success
        } catch (error: IOException) {
            visitRepository.updateSyncStatus(visit.id, SyncStatus.PENDING)
            UploadOutcome.Retry
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            visitRepository.updateSyncStatus(visit.id, SyncStatus.FAILED)
            UploadOutcome.Failure(error)
        }
    }

    private companion object {
        const val BATCH_SIZE = 5
    }
}

private sealed class UploadOutcome {
    object Success : UploadOutcome()
    object Retry : UploadOutcome()
    data class Failure(val error: Exception) : UploadOutcome()
}
