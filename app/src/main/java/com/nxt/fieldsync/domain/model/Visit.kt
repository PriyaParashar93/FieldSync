package com.nxt.fieldsync.domain.model

enum class VisitOutcome {
    SUCCESSFUL,
    NOT_AVAILABLE,
    FOLLOW_UP_REQUIRED
}

enum class SyncStatus {
    PENDING,
    SYNCING,
    SYNCED,
    FAILED
}

data class Visit(
    val id: String,
    val shopName: String,
    val outcome: VisitOutcome,
    val note: String,
    val createdAt: Long,
    val syncStatus: SyncStatus
)
