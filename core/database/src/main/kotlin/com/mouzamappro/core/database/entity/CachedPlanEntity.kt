package com.mouzamappro.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Cached subscription plan catalog entry for offline viewing. */
@Entity(tableName = "cached_plans")
data class CachedPlanEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val slug: String,
    val description: String? = null,
    val priceBdt: Int,
    val durationDays: Int,
    val featuresJson: String,
    val isPopular: Boolean = false,
    val isActive: Boolean = true,
    val cachedAt: Long,
)
