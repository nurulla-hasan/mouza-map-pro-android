package com.mouzamappro.core.offline

/** Outcome of draining a feature's pending offline mutation queue. */
enum class SyncDrainResult {
    Synced,
    RetryLater,
    CompletedWithFailures,
}

/**
 * Decoupled sync handler contract implemented by feature modules and multibound into
 * [OfflineSyncWorker] via Hilt `@IntoSet`.
 */
interface OfflineMutationSyncHandler {
    suspend fun drainPendingMutations(): SyncDrainResult
}
