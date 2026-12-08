package com.mouzamappro.feature.broadcast.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.mouzamappro.core.common.AppError
import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.offline.NetworkMonitor
import com.mouzamappro.feature.broadcast.domain.BroadcastRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CancellationException

/** Periodic background worker that refreshes active announcements and posts local notifications. */
@HiltWorker
class BroadcastPollWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val broadcastRepository: BroadcastRepository,
    private val notificationHelper: BroadcastNotificationHelper,
    private val networkMonitor: NetworkMonitor,
) : CoroutineWorker(appContext, workerParams) {

    @Suppress("TooGenericExceptionCaught")
    override suspend fun doWork(): Result {
        if (!networkMonitor.isOnline.value) {
            return Result.retry()
        }

        return try {
            when (val result = broadcastRepository.refreshBroadcasts()) {
                is AppResult.Success -> {
                    if (result.data.isNotEmpty()) {
                        notificationHelper.notifyNewBroadcasts(result.data)
                    }
                    Result.success()
                }

                is AppResult.Error -> {
                    if (result.error.isRetryable()) {
                        Result.retry()
                    } else {
                        Result.success()
                    }
                }
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: Exception) {
            Result.retry()
        }
    }

    private fun AppError.isRetryable(): Boolean = when (this) {
        is AppError.NetworkError,
        is AppError.Timeout,
        is AppError.ServerError,
        is AppError.RateLimitExceeded,
        -> true

        else -> false
    }
}
