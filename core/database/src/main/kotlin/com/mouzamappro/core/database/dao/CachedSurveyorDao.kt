package com.mouzamappro.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.mouzamappro.core.database.entity.CachedSurveyorEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CachedSurveyorDao {

    @Query("SELECT * FROM cached_surveyors ORDER BY ratingAverage DESC, reviewCount DESC")
    fun observeAll(): Flow<List<CachedSurveyorEntity>>

    @Query("SELECT * FROM cached_surveyors WHERE district = :district ORDER BY ratingAverage DESC, reviewCount DESC")
    fun observeByDistrict(district: String): Flow<List<CachedSurveyorEntity>>

    @Query("SELECT * FROM cached_surveyors WHERE slug = :slug LIMIT 1")
    suspend fun getBySlug(slug: String): CachedSurveyorEntity?

    @Upsert
    suspend fun upsertAll(surveyors: List<CachedSurveyorEntity>)

    @Query("DELETE FROM cached_surveyors")
    suspend fun clearAll()
}
