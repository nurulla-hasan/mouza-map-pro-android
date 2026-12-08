package com.mouzamappro.feature.broadcast.worker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.mouzamappro.feature.broadcast.R
import com.mouzamappro.feature.broadcast.domain.BroadcastAnnouncement
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages the `mmp_broadcasts` local notification channel and safely posts local notifications
 * for newly arrived unseen announcements without any FCM dependency.
 */
@Singleton
class BroadcastNotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    fun ensureChannelCreated() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME_BN,
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = CHANNEL_DESCRIPTION_BN
        }
        NotificationManagerCompat.from(context).createNotificationChannel(channel)
    }

    fun hasNotificationPermission(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED

    fun notifyNewBroadcasts(announcements: List<BroadcastAnnouncement>) {
        if (announcements.isEmpty()) return

        ensureChannelCreated()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val notificationManager = NotificationManagerCompat.from(context)
        if (!notificationManager.areNotificationsEnabled()) {
            return
        }

        val contentIntent = createLaunchPendingIntent()

        announcements.take(MAX_NOTIFICATIONS_PER_BATCH).forEach { announcement ->
            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_broadcast_notification)
                .setContentTitle(announcement.title)
                .setContentText(announcement.message)
                .setStyle(NotificationCompat.BigTextStyle().bigText(announcement.message))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .apply {
                    if (contentIntent != null) {
                        setContentIntent(contentIntent)
                    }
                }
                .build()

            val notificationId = NOTIFICATION_ID_BASE + (announcement.id.hashCode() and ID_MASK)
            try {
                notificationManager.notify(notificationId, notification)
            } catch (_: SecurityException) {
                return
            }
        }
    }

    private fun createLaunchPendingIntent(): PendingIntent? {
        val launchIntent = context.packageManager
            .getLaunchIntentForPackage(context.packageName)
            ?.apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            ?: return null

        return PendingIntent.getActivity(
            context,
            LAUNCH_REQUEST_CODE,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    companion object {
        const val CHANNEL_ID = "mmp_broadcasts"
        const val CHANNEL_NAME_BN = "ঘোষণা ও আপডেট"
        const val CHANNEL_DESCRIPTION_BN =
            "মৌজা ম্যাপ প্রো-এর নতুন ঘোষণা, সতর্কতা ও অফার সংক্রান্ত বিজ্ঞপ্তি"
        private const val NOTIFICATION_ID_BASE = 4100
        private const val ID_MASK = 0x7FFF
        private const val LAUNCH_REQUEST_CODE = 4101
        private const val MAX_NOTIFICATIONS_PER_BATCH = 3
    }
}
