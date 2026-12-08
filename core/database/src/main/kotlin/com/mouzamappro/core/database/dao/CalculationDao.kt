package com.mouzamappro.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.mouzamappro.core.database.SyncStatus
import com.mouzamappro.core.database.entity.CalculationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CalculationDao {

    @Query("SELECT * FROM calculations WHERE syncStatus != 'PENDING_DELETE' ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<CalculationEntity>>

    @Query("SELECT * FROM calculations WHERE localId = :localId LIMIT 1")
    fun observeByLocalId(localId: String): Flow<CalculationEntity?>

    @Query("SELECT * FROM calculations WHERE syncStatus = 'SYNCED'")
    suspend fun getSynced(): List<CalculationEntity>

    @Query("SELECT * FROM calculations WHERE localId = :localId LIMIT 1")
    suspend fun getByLocalId(localId: String): CalculationEntity?

    @Query("SELECT * FROM calculations WHERE serverId = :serverId LIMIT 1")
    suspend fun getByServerId(serverId: String): CalculationEntity?

    @Upsert
    suspend fun upsert(calculation: CalculationEntity)

    @Upsert
    suspend fun upsertAll(calculations: List<CalculationEntity>)

    @Query(
        """
        UPDATE calculations
        SET syncStatus = :syncStatus, serverId = COALESCE(:serverId, serverId), updatedAt = :updatedAt
        WHERE localId = :localId
        """,
    )
    suspend fun updateSyncStatus(
        localId: String,
        syncStatus: SyncStatus,
        serverId: String? = null,
        updatedAt: Long = System.currentTimeMillis(),
    )

    @Query("DELETE FROM calculations WHERE localId = :localId")
    suspend fun deleteByLocalId(localId: String)
}
