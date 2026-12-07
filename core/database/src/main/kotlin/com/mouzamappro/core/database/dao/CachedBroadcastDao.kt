package com.mouzamappro.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.mouzamappro.core.database.entity.CachedBroadcastEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CachedBroadcastDao {

    @Query("SELECT * FROM cached_broadcasts WHERE isDismissed = 0 ORDER BY cachedAt DESC")
    fun observeActiveNotDismissed(): Flow<List<CachedBroadcastEntity>>

    @Query("SELECT COUNT(*) FROM cached_broadcasts WHERE isSeen = 0 AND isDismissed = 0")
    fun observeUnseenCount(): Flow<Int>

    @Query("SELECT * FROM cached_broadcasts WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): CachedBroadcastEntity?

    @Upsert
    suspend fun upsertAll(broadcasts: List<CachedBroadcastEntity>)

    @Query("UPDATE cached_broadcasts SET isSeen = 1 WHERE id = :id")
    suspend fun markSeen(id: String)

    @Query("UPDATE cached_broadcasts SET isDismissed = 1, isSeen = 1 WHERE id = :id")
    suspend fun markDismissed(id: String)

    @Query("DELETE FROM cached_broadcasts WHERE expiresAt IS NOT NULL AND expiresAt < :nowEpochMs")
    suspend fun deleteExpired(nowEpochMs: Long)
}
