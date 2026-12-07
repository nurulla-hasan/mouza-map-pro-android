package com.mouzamappro.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** Cached public surveyor directory entry for offline lookup. */
@Entity(
    tableName = "cached_surveyors",
    indices = [
        Index(value = ["slug"]),
        Index(value = ["district"]),
    ],
)
data class CachedSurveyorEntity(
    @PrimaryKey
    val id: String,
    val slug: String,
    val name: String,
    val headline: String? = null,
    val district: String? = null,
    val upazila: String? = null,
    val experienceYears: Int = 0,
    val ratingAverage: Double = 0.0,
    val reviewCount: Int = 0,
    val imageUrl: String? = null,
    val phone: String? = null,
    val whatsappNumber: String? = null,
    val isVerified: Boolean = false,
    val payloadJson: String,
    val cachedAt: Long,
)
