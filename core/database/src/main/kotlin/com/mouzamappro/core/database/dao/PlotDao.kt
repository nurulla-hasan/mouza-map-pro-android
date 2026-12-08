package com.mouzamappro.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.mouzamappro.core.database.entity.PlotEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlotDao {

    @Query("SELECT * FROM plots ORDER BY sortOrder ASC")
    fun observeAll(): Flow<List<PlotEntity>>

    @Query("SELECT * FROM plots WHERE calculationLocalId = :calculationLocalId ORDER BY sortOrder ASC")
    fun observeByCalculation(calculationLocalId: String): Flow<List<PlotEntity>>

    @Query("SELECT * FROM plots WHERE calculationLocalId = :calculationLocalId ORDER BY sortOrder ASC")
    suspend fun getByCalculation(calculationLocalId: String): List<PlotEntity>

    @Upsert
    suspend fun upsertAll(plots: List<PlotEntity>)

    @Query("DELETE FROM plots WHERE calculationLocalId = :calculationLocalId")
    suspend fun deleteByCalculation(calculationLocalId: String)
}
