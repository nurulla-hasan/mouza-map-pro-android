package com.mouzamappro.core.offline

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkRequest
import androidx.work.workDataOf
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/** Schedules background offline mutation queue sync and periodic broadcast checks. */
interface OfflineSyncScheduler {
    fun enqueueImmediateSync()
    fun schedulePeriodicBroadcastCheck()
    fun cancelAllSyncWork()
}

@Singleton
class WorkManagerOfflineSyncScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
) : OfflineSyncScheduler {

    private val workManager: WorkManager
        get() = WorkManager.getInstance(context)

    override fun enqueueImmediateSync() {
        val request = OneTimeWorkRequestBuilder<OfflineSyncWorker>()
            .setConstraints(connectedNetworkConstraints())
            .setBackoffCriteria(
                BackoffPolicy.EXPONENTIAL,
                WorkRequest.MIN_BACKOFF_MILLIS,
                TimeUnit.MILLISECONDS,
            )
            .setInputData(
                workDataOf(
                    OfflineSyncWorker.KEY_SYNC_REASON to OfflineSyncWorker.REASON_MUTATION_QUEUE,
                ),
            )
            .build()

        workManager.enqueueUniqueWork(
            UNIQUE_SYNC_WORK_NAME,
            ExistingWorkPolicy.APPEND_OR_REPLACE,
            request,
        )
    }

    override fun schedulePeriodicBroadcastCheck() {
        val request = PeriodicWorkRequestBuilder<OfflineSyncWorker>(
            BROADCAST_CHECK_INTERVAL_HOURS,
            TimeUnit.HOURS,
        )
            .setConstraints(connectedNetworkConstraints())
            .setBackoffCriteria(
                BackoffPolicy.EXPONENTIAL,
                WorkRequest.MIN_BACKOFF_MILLIS,
                TimeUnit.MILLISECONDS,
            )
            .setInputData(
                workDataOf(
                    OfflineSyncWorker.KEY_SYNC_REASON to OfflineSyncWorker.REASON_BROADCAST_CHECK,
                ),
            )
            .build()

        workManager.enqueueUniquePeriodicWork(
            UNIQUE_BROADCAST_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request,
        )
    }

    override fun cancelAllSyncWork() {
        workManager.cancelUniqueWork(UNIQUE_SYNC_WORK_NAME)
        workManager.cancelUniqueWork(UNIQUE_BROADCAST_WORK_NAME)
    }

    private fun connectedNetworkConstraints(): Constraints =
        Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

    private companion object {
        const val UNIQUE_SYNC_WORK_NAME = "mmp_offline_mutation_sync"
        const val UNIQUE_BROADCAST_WORK_NAME = "mmp_periodic_broadcast_check"
        const val BROADCAST_CHECK_INTERVAL_HOURS = 4L
    }
}
