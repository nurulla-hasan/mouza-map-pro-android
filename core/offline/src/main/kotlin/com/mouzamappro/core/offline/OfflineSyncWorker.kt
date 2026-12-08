package com.mouzamappro.core.offline

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.mouzamappro.core.database.dao.PendingMutationDao
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CancellationException

/**
 * Wave 0 base WorkManager worker injected via Hilt (`@HiltWorker`).
 * Wave 1+ feature sync handlers will drain [PendingMutationDao] and refresh active broadcasts here.
 */
@HiltWorker
class OfflineSyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val pendingMutationDao: PendingMutationDao,
    private val networkMonitor: NetworkMonitor,
    private val syncHandlers: Set<@JvmSuppressWildcards OfflineMutationSyncHandler>,
) : CoroutineWorker(appContext, workerParams) {

    @Suppress("TooGenericExceptionCaught")
    override suspend fun doWork(): Result {
        if (!networkMonitor.isOnline.value) {
            return Result.retry()
        }

        return try {
            pendingMutationDao.countPending()
            when (executeSync(isOnline = networkMonitor.isOnline.value, handlers = syncHandlers)) {
                SyncDrainResult.RetryLater -> Result.retry()
                SyncDrainResult.Synced,
                SyncDrainResult.CompletedWithFailures,
                -> Result.success()
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: Exception) {
            Result.retry()
        }
    }

    companion object {
        const val KEY_SYNC_REASON = "sync_reason"
        const val REASON_MUTATION_QUEUE = "mutation_queue"
        const val REASON_BROADCAST_CHECK = "broadcast_check"
    }
}

internal suspend fun executeSync(
    isOnline: Boolean,
    handlers: Set<OfflineMutationSyncHandler>,
): SyncDrainResult {
    if (!isOnline) {
        return SyncDrainResult.RetryLater
    }
    var shouldRetry = false
    var hasTerminalFailures = false
    for (handler in handlers) {
        when (handler.drainPendingMutations()) {
            SyncDrainResult.Synced -> Unit
            SyncDrainResult.RetryLater -> shouldRetry = true
            SyncDrainResult.CompletedWithFailures -> hasTerminalFailures = true
        }
    }
    return when {
        shouldRetry -> SyncDrainResult.RetryLater
        hasTerminalFailures -> SyncDrainResult.CompletedWithFailures
        else -> SyncDrainResult.Synced
    }
}
