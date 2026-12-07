package com.mouzamappro.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Cached Bangladesh district & upazila metadata for offline filtering and selection. */
@Entity(tableName = "cached_districts")
data class CachedDistrictEntity(
    @PrimaryKey
    val id: String,
    val nameEn: String,
    val nameBn: String,
    val divisionEn: String,
    val divisionBn: String,
    val upazilasJson: String,
    val cachedAt: Long,
)
