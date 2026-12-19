package com.nxt.fieldsync

import android.app.Application
import androidx.room.Room
import com.nxt.fieldsync.data.local.FieldSyncDatabase
import com.nxt.fieldsync.data.repository.RoomVisitRepository
import com.nxt.fieldsync.domain.model.SyncStatus
import com.nxt.fieldsync.domain.model.Visit
import com.nxt.fieldsync.domain.model.VisitOutcome
import com.nxt.fieldsync.domain.repository.VisitSyncService
import com.nxt.fieldsync.domain.usecase.SyncResult
import com.nxt.fieldsync.domain.usecase.SyncVisitsUseCase
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.util.concurrent.atomic.AtomicInteger
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class VisitRepositoryTest {
    private val context: Application
        get() = RuntimeEnvironment.getApplication()

    @Test
    fun repeatedSaveWithinDuplicateWindowStoresOnlyOneVisit() = runBlocking {
        val database = inMemoryDatabase()
        try {
            val repository = repository(database)
            repeat(5) {
                repository.addVisit("Northside Grocer", VisitOutcome.SUCCESSFUL, "Order placed")
            }

            assertEquals(1, repository.observeVisitsForToday().first().size)
        } finally {
            database.close()
        }
    }

    @Test
    fun visitRemainsAvailableAfterDatabaseIsReopened() = runBlocking {
        val databaseName = "visit-test-${UUID.randomUUID()}.db"
        try {
            val firstDatabase = diskDatabase(databaseName)
            repository(firstDatabase).addVisit(
                "Northside Grocer",
                VisitOutcome.SUCCESSFUL,
                "Order placed"
            )
            firstDatabase.close()

            val reopenedDatabase = diskDatabase(databaseName)
            val visits = repository(reopenedDatabase).observeVisitsForToday().first()
            assertEquals(1, visits.size)
            assertEquals("Northside Grocer", visits.single().shopName)
            assertEquals(SyncStatus.PENDING, visits.single().syncStatus)
            reopenedDatabase.close()
        } finally {
            context.deleteDatabase(databaseName)
        }
    }

    @Test
    fun failedSyncCanRetryAndEventuallyMarksVisitSynced() = runBlocking {
        val database = inMemoryDatabase()
        try {
            val repository = repository(database)
            val syncVisits = SyncVisitsUseCase(repository, FailOnceSyncService())
            repository.addVisit("Central Pharmacy", VisitOutcome.FOLLOW_UP_REQUIRED, "")

            assertEquals(SyncResult.RETRY, syncVisits())
            assertEquals(
                SyncStatus.PENDING,
                repository.observeVisitsForToday().first().single().syncStatus
            )

            assertEquals(SyncResult.COMPLETED, syncVisits())
            assertEquals(
                SyncStatus.SYNCED,
                repository.observeVisitsForToday().first().single().syncStatus
            )
        } finally {
            database.close()
        }
    }

    @Test
    fun activeUploadIsVisibleAsSyncingBeforeItCompletes() = runBlocking {
        val database = inMemoryDatabase()
        val syncService = BlockingSyncService()
        try {
            val repository = repository(database)
            val syncVisits = SyncVisitsUseCase(repository, syncService)
            repository.addVisit("Harbor Books", VisitOutcome.SUCCESSFUL, "")

            val sync = async { syncVisits() }
            syncService.started.await()
            val syncingVisit = repository.observeVisitsForToday().first {
                it.single().syncStatus == SyncStatus.SYNCING
            }.single()
            assertEquals(SyncStatus.SYNCING, syncingVisit.syncStatus)

            syncService.completeUpload.complete(Unit)
            assertEquals(SyncResult.COMPLETED, sync.await())
            assertEquals(
                SyncStatus.SYNCED,
                repository.observeVisitsForToday().first().single().syncStatus
            )
        } finally {
            syncService.completeUpload.complete(Unit)
            database.close()
        }
    }

    @Test
    fun syncUploadsVisitsConcurrentlyInBoundedBatches() = runBlocking {
        val database = inMemoryDatabase()
        val syncService = ConcurrentBatchSyncService(expectedConcurrentUploads = 5)
        try {
            val repository = repository(database)
            repeat(5) { index ->
                repository.addVisit("Shop $index", VisitOutcome.SUCCESSFUL, "")
            }
            val syncVisits = SyncVisitsUseCase(repository, syncService)

            val sync = async { syncVisits() }
            syncService.allUploadsStarted.await()
            assertEquals(5, syncService.maxConcurrentUploads.get())

            syncService.completeUploads.complete(Unit)
            assertEquals(SyncResult.COMPLETED, sync.await())
            assertEquals(
                List(5) { SyncStatus.SYNCED },
                repository.observeVisitsForToday().first().map { it.syncStatus }
            )
        } finally {
            syncService.completeUploads.complete(Unit)
            database.close()
        }
    }

    private fun repository(database: FieldSyncDatabase) = RoomVisitRepository(database.visitDao())

    private fun inMemoryDatabase() =
        Room.inMemoryDatabaseBuilder(context, FieldSyncDatabase::class.java)
            .allowMainThreadQueries()
            .build()

    private fun diskDatabase(name: String): FieldSyncDatabase =
        Room.databaseBuilder(context, FieldSyncDatabase::class.java, name)
            .allowMainThreadQueries()
            .build()

    private class FailOnceSyncService : VisitSyncService {
        private var hasFailed = false

        override suspend fun upload(visit: Visit) {
            if (!hasFailed) {
                hasFailed = true
                throw IOException("Simulated network interruption")
            }
        }
    }

    private class BlockingSyncService : VisitSyncService {
        val started = CompletableDeferred<Unit>()
        val completeUpload = CompletableDeferred<Unit>()

        override suspend fun upload(visit: Visit) {
            started.complete(Unit)
            completeUpload.await()
        }
    }

    private class ConcurrentBatchSyncService(
        private val expectedConcurrentUploads: Int
    ) : VisitSyncService {
        val allUploadsStarted = CompletableDeferred<Unit>()
        val completeUploads = CompletableDeferred<Unit>()
        val maxConcurrentUploads = AtomicInteger()
        private val activeUploads = AtomicInteger()

        override suspend fun upload(visit: Visit) {
            val active = activeUploads.incrementAndGet()
            maxConcurrentUploads.updateAndGet { current -> maxOf(current, active) }
            if (active == expectedConcurrentUploads) allUploadsStarted.complete(Unit)
            try {
                completeUploads.await()
            } finally {
                activeUploads.decrementAndGet()
            }
        }
    }
}
