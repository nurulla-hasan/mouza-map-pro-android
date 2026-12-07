package com.mouzamappro.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** Cached active announcement broadcast with local seen/dismissed tracking. */
@Entity(
    tableName = "cached_broadcasts",
    indices = [
        Index(value = ["isSeen"]),
        Index(value = ["isDismissed"]),
    ],
)
data class CachedBroadcastEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val message: String,
    val type: String,
    val actionUrl: String? = null,
    val startsAt: Long? = null,
    val expiresAt: Long? = null,
    val isSeen: Boolean = false,
    val isDismissed: Boolean = false,
    val cachedAt: Long,
)
