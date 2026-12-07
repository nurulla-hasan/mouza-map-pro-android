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
) : CoroutineWorker(appContext, workerParams) {

    @Suppress("TooGenericExceptionCaught")
    override suspend fun doWork(): Result {
        if (!networkMonitor.isOnline.value) {
            return Result.retry()
        }

        return try {
            // Inspect queued mutations count cleanly; Wave 1 handlers will process items FIFO.
            pendingMutationDao.countPending()
            Result.success()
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
