package com.nxt.fieldsync.data.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.nxt.fieldsync.domain.usecase.SyncResult
import com.nxt.fieldsync.domain.usecase.SyncVisitsUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class SyncVisitsWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val syncVisits: SyncVisitsUseCase
) : CoroutineWorker(appContext, workerParams) {
    override suspend fun doWork(): Result =
        when (syncVisits()) {
            SyncResult.COMPLETED -> Result.success()
            SyncResult.RETRY -> Result.retry()
        }
}
