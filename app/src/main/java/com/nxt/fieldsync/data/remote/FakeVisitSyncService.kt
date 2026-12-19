package com.nxt.fieldsync.data.remote

import com.nxt.fieldsync.domain.model.Visit
import com.nxt.fieldsync.domain.repository.VisitSyncService
import kotlinx.coroutines.delay
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FakeVisitSyncService @Inject constructor() : VisitSyncService {
    private val acceptedIds = ConcurrentHashMap.newKeySet<String>()

    override suspend fun upload(visit: Visit) {
        if (visit.id in acceptedIds) return
        delay(500)
        acceptedIds.add(visit.id)
    }
}
