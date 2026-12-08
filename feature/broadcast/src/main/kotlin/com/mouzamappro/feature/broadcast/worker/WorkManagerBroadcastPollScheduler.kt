package com.mouzamappro.feature.broadcast.worker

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
import com.mouzamappro.feature.broadcast.domain.BroadcastPollScheduler
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/** WorkManager-backed [BroadcastPollScheduler] running a 4-hour periodic connected check. */
@Singleton
class WorkManagerBroadcastPollScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
) : BroadcastPollScheduler {

    private val workManager: WorkManager
        get() = WorkManager.getInstance(context)

    override fun schedulePeriodicPolling() {
        val request = PeriodicWorkRequestBuilder<BroadcastPollWorker>(
            POLL_INTERVAL_HOURS,
            TimeUnit.HOURS,
        )
            .setConstraints(connectedNetworkConstraints())
            .setBackoffCriteria(
                BackoffPolicy.EXPONENTIAL,
                WorkRequest.MIN_BACKOFF_MILLIS,
                TimeUnit.MILLISECONDS,
            )
            .build()

        workManager.enqueueUniquePeriodicWork(
            UNIQUE_PERIODIC_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request,
        )
    }

    override fun triggerImmediateCheck() {
        val request = OneTimeWorkRequestBuilder<BroadcastPollWorker>()
            .setConstraints(connectedNetworkConstraints())
            .setBackoffCriteria(
                BackoffPolicy.EXPONENTIAL,
                WorkRequest.MIN_BACKOFF_MILLIS,
                TimeUnit.MILLISECONDS,
            )
            .build()

        workManager.enqueueUniqueWork(
            UNIQUE_IMMEDIATE_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            request,
        )
    }

    override fun cancelPolling() {
        workManager.cancelUniqueWork(UNIQUE_PERIODIC_WORK_NAME)
        workManager.cancelUniqueWork(UNIQUE_IMMEDIATE_WORK_NAME)
    }

    private fun connectedNetworkConstraints(): Constraints =
        Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

    private companion object {
        const val UNIQUE_PERIODIC_WORK_NAME = "mmp_broadcast_periodic_poll"
        const val UNIQUE_IMMEDIATE_WORK_NAME = "mmp_broadcast_immediate_poll"
        const val POLL_INTERVAL_HOURS = 4L
    }
}
