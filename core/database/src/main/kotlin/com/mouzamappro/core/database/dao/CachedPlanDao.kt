package com.mouzamappro.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.mouzamappro.core.database.entity.CachedPlanEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CachedPlanDao {

    @Query("SELECT * FROM cached_plans WHERE isActive = 1 ORDER BY priceBdt ASC")
    fun observeActivePlans(): Flow<List<CachedPlanEntity>>

    @Query("SELECT * FROM cached_plans WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): CachedPlanEntity?

    @Upsert
    suspend fun upsertAll(plans: List<CachedPlanEntity>)

    @Query("DELETE FROM cached_plans")
    suspend fun clearAll()
}
