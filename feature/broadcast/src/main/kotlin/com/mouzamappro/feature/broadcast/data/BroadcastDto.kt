package com.mouzamappro.feature.broadcast.data

import com.mouzamappro.core.database.entity.CachedBroadcastEntity
import com.mouzamappro.feature.broadcast.domain.BroadcastAnnouncement
import com.mouzamappro.feature.broadcast.domain.BroadcastType
import kotlinx.serialization.Serializable
import java.time.Instant
import java.time.OffsetDateTime
import java.time.format.DateTimeParseException

/** Remote announcement payload returned by `GET /api/v1/broadcasts/active`. */
@Serializable
data class BroadcastDto(
    val id: String,
    val title: String,
    val message: String,
    val type: String = "INFO",
    val target: String = "ALL",
    val linkUrl: String? = null,
    val linkText: String? = null,
    val isActive: Boolean = true,
    val isPinned: Boolean = false,
    val expiresAt: String? = null,
    val lastSentAt: String? = null,
    val createdAt: String = "",
    val updatedAt: String = "",
)

/** Parses an ISO-8601 timestamp string to UTC epoch milliseconds, returning `null` if blank or invalid. */
internal fun parseIso8601ToEpochMs(raw: String?): Long? {
    val trimmed = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    return try {
        Instant.parse(trimmed).toEpochMilli()
    } catch (_: DateTimeParseException) {
        try {
            OffsetDateTime.parse(trimmed).toInstant().toEpochMilli()
        } catch (_: DateTimeParseException) {
            null
        }
    }
}

internal fun BroadcastDto.toEntity(
    existing: CachedBroadcastEntity?,
    cachedAtEpochMs: Long,
): CachedBroadcastEntity = CachedBroadcastEntity(
    id = id,
    title = title,
    message = message,
    type = BroadcastType.fromApi(type).name,
    actionUrl = linkUrl?.trim()?.takeIf { it.isNotEmpty() },
    startsAt = parseIso8601ToEpochMs(lastSentAt) ?: parseIso8601ToEpochMs(createdAt),
    expiresAt = parseIso8601ToEpochMs(expiresAt),
    isSeen = existing?.isSeen ?: false,
    isDismissed = existing?.isDismissed ?: false,
    cachedAt = cachedAtEpochMs,
)

internal fun CachedBroadcastEntity.toDomain(): BroadcastAnnouncement = BroadcastAnnouncement(
    id = id,
    title = title,
    message = message,
    type = BroadcastType.fromApi(type),
    actionUrl = actionUrl,
    publishedAtEpochMs = startsAt,
    expiresAtEpochMs = expiresAt,
    isSeen = isSeen,
    isDismissed = isDismissed,
)
