package com.mouzamappro.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.mouzamappro.core.database.entity.CachedDistrictEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CachedDistrictDao {

    @Query("SELECT * FROM cached_districts ORDER BY nameBn ASC")
    fun observeAll(): Flow<List<CachedDistrictEntity>>

    @Query("SELECT * FROM cached_districts WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): CachedDistrictEntity?

    @Upsert
    suspend fun upsertAll(districts: List<CachedDistrictEntity>)

    @Query("DELETE FROM cached_districts")
    suspend fun clearAll()
}
