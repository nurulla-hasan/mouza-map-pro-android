package com.mouzamappro.feature.broadcast.domain

/** Immutable domain model representing an announcement broadcast in the inbox. */
data class BroadcastAnnouncement(
    val id: String,
    val title: String,
    val message: String,
    val type: BroadcastType,
    val actionUrl: String? = null,
    val publishedAtEpochMs: Long? = null,
    val expiresAtEpochMs: Long? = null,
    val isSeen: Boolean = false,
    val isDismissed: Boolean = false,
)
