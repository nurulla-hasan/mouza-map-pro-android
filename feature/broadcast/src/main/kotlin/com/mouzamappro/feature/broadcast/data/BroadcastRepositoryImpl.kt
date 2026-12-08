package com.mouzamappro.feature.broadcast.data

import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.database.dao.CachedBroadcastDao
import com.mouzamappro.core.database.entity.CachedBroadcastEntity
import com.mouzamappro.core.offline.SystemClockProvider
import com.mouzamappro.feature.broadcast.domain.BroadcastAnnouncement
import com.mouzamappro.feature.broadcast.domain.BroadcastRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/** Offline-first [BroadcastRepository] backed by Room [CachedBroadcastDao]. */
@Singleton
class BroadcastRepositoryImpl @Inject constructor(
    private val remoteDataSource: BroadcastRemoteDataSource,
    private val cachedBroadcastDao: CachedBroadcastDao,
    private val clockProvider: SystemClockProvider,
) : BroadcastRepository {

    override fun observeActiveBroadcasts(): Flow<List<BroadcastAnnouncement>> =
        cachedBroadcastDao.observeActiveNotDismissed()
            .map { entities ->
                entities
                    .map { it.toDomain() }
                    .sortedByDescending { it.publishedAtEpochMs ?: Long.MIN_VALUE }
            }

    override fun observeUnseenCount(): Flow<Int> =
        cachedBroadcastDao.observeUnseenCount()

    override suspend fun refreshBroadcasts(): AppResult<List<BroadcastAnnouncement>> {
        val remoteDtos = when (val response = remoteDataSource.getActiveBroadcasts()) {
            is AppResult.Success -> response.data
            is AppResult.Error -> return response
        }

        val nowEpochMs = clockProvider.wallTimeMs()
        cachedBroadcastDao.deleteExpired(nowEpochMs)

        val entitiesToUpsert = mutableListOf<CachedBroadcastEntity>()
        val newlyArrived = mutableListOf<BroadcastAnnouncement>()

        for (dto in remoteDtos) {
            if (!dto.isActive) continue
            val expiresEpochMs = parseIso8601ToEpochMs(dto.expiresAt)
            if (expiresEpochMs != null && expiresEpochMs < nowEpochMs) continue

            val existing = cachedBroadcastDao.getById(dto.id)
            val entity = dto.toEntity(existing = existing, cachedAtEpochMs = nowEpochMs)
            entitiesToUpsert += entity

            if (existing == null && !entity.isSeen && !entity.isDismissed) {
                newlyArrived += entity.toDomain()
            }
        }

        if (entitiesToUpsert.isNotEmpty()) {
            cachedBroadcastDao.upsertAll(entitiesToUpsert)
        }

        return AppResult.Success(newlyArrived)
    }

    override suspend fun markSeen(id: String) {
        cachedBroadcastDao.markSeen(id)
    }

    override suspend fun markAllSeen() {
        val activeItems = cachedBroadcastDao.observeActiveNotDismissed().first()
        for (item in activeItems) {
            if (!item.isSeen) {
                cachedBroadcastDao.markSeen(item.id)
            }
        }
    }

    override suspend fun dismiss(id: String) {
        cachedBroadcastDao.markDismissed(id)
    }
}
