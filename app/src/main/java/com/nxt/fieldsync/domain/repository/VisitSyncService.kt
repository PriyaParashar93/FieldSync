package com.nxt.fieldsync.domain.repository

import com.nxt.fieldsync.domain.model.Visit

interface VisitSyncService {
    suspend fun upload(visit: Visit)
}
