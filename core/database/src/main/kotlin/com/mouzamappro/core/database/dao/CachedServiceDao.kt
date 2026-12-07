package com.mouzamappro.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.mouzamappro.core.database.entity.CachedServiceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CachedServiceDao {

    @Query("SELECT * FROM cached_services ORDER BY sortOrder ASC, name ASC")
    fun observeAll(): Flow<List<CachedServiceEntity>>

    @Query("SELECT * FROM cached_services WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): CachedServiceEntity?

    @Upsert
    suspend fun upsertAll(services: List<CachedServiceEntity>)

    @Query("DELETE FROM cached_services")
    suspend fun clearAll()
}
