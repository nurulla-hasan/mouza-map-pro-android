package com.mouzamappro.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Cached surveying service category metadata. */
@Entity(tableName = "cached_services")
data class CachedServiceEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val slug: String,
    val description: String? = null,
    val iconName: String? = null,
    val sortOrder: Int = 0,
    val cachedAt: Long,
)
