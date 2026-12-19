package com.nxt.fieldsync.domain.usecase

import com.nxt.fieldsync.domain.model.SyncStatus
import com.nxt.fieldsync.domain.repository.VisitRepository
import com.nxt.fieldsync.domain.repository.VisitSyncService
import java.io.IOException
import kotlinx.coroutines.CancellationException

enum class SyncResult {
    COMPLETED,
    RETRY
}

class SyncVisitsUseCase(
    private val visitRepository: VisitRepository,
    private val syncService: VisitSyncService
) {
    suspend operator fun invoke(): SyncResult {
        for (visit in visitRepository.getVisitsToSync()) {
            visitRepository.updateSyncStatus(visit.id, SyncStatus.SYNCING)
            try {
                syncService.upload(visit)
                visitRepository.updateSyncStatus(visit.id, SyncStatus.SYNCED)
            } catch (error: IOException) {
                visitRepository.updateSyncStatus(visit.id, SyncStatus.PENDING)
                return SyncResult.RETRY
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                visitRepository.updateSyncStatus(visit.id, SyncStatus.FAILED)
                throw error
            }
        }
        return SyncResult.COMPLETED
    }
}
