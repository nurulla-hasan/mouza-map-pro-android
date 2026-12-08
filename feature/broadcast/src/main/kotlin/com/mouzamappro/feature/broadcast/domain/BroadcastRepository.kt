package com.mouzamappro.feature.broadcast.domain

import com.mouzamappro.core.common.AppResult
import kotlinx.coroutines.flow.Flow

/** Offline-first repository for active announcement broadcasts and local seen/dismissed state. */
interface BroadcastRepository {
    fun observeActiveBroadcasts(): Flow<List<BroadcastAnnouncement>>

    fun observeUnseenCount(): Flow<Int>

    /**
     * Fetches active broadcasts from the server, prunes expired local entries, upserts active items
     * while preserving existing `isSeen` and `isDismissed` flags, and returns newly arrived unseen
     * and undismissed announcements.
     */
    suspend fun refreshBroadcasts(): AppResult<List<BroadcastAnnouncement>>

    suspend fun markSeen(id: String)

    suspend fun markAllSeen()

    suspend fun dismiss(id: String)
}
