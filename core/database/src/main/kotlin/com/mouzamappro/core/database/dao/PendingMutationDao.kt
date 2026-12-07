package com.mouzamappro.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mouzamappro.core.database.PendingMutationStatus
import com.mouzamappro.core.database.entity.PendingMutationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PendingMutationDao {

    @Query("SELECT * FROM pending_mutations ORDER BY createdAt ASC, id ASC")
    suspend fun getPendingFifo(): List<PendingMutationEntity>

    @Query("SELECT COUNT(*) FROM pending_mutations")
    suspend fun countPending(): Int

    @Query("SELECT COUNT(*) FROM pending_mutations")
    fun observePendingCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(mutation: PendingMutationEntity): Long

    @Query(
        """
        UPDATE pending_mutations
        SET status = :status, retryCount = :retryCount, lastError = :lastError, updatedAt = :updatedAt
        WHERE id = :id
        """,
    )
    suspend fun updateStatusAndRetry(
        id: Long,
        status: PendingMutationStatus,
        retryCount: Int,
        lastError: String?,
        updatedAt: Long = System.currentTimeMillis(),
    )

    @Query("DELETE FROM pending_mutations WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM pending_mutations WHERE clientMutationId = :clientMutationId")
    suspend fun deleteByClientMutationId(clientMutationId: String)

    @Query("DELETE FROM pending_mutations")
    suspend fun clearAll()
}
