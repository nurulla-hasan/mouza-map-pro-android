package com.mouzamappro.feature.calculation.presentation

import com.mouzamappro.core.database.SyncStatus
import com.mouzamappro.core.designsystem.common.BengaliNumberFormatter
import com.mouzamappro.feature.calculation.domain.CalculationSortBy
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

private val BENGALI_MONTHS = arrayOf(
    "জানু",
    "ফেব্রু",
    "মার্চ",
    "এপ্রি",
    "মে",
    "জুন",
    "জুলা",
    "আগ",
    "সেপ্টে",
    "অক্টো",
    "নভে",
    "ডিসে",
)

internal fun formatAreaBn(value: Double, maxDecimals: Int = 2): String =
    BengaliNumberFormatter.formatDecimal(value = value, maxDecimals = maxDecimals)

internal fun formatTimestampBn(epochMs: Long): String {
    if (epochMs <= 0L) return "নির্ধারিত নয়"
    return runCatching {
        val zoned = Instant.ofEpochMilli(epochMs).atZone(ZoneId.systemDefault())
        formatZonedDateTimeBn(zoned)
    }.getOrDefault("নির্ধারিত নয়")
}

internal fun formatIsoTimestampBn(iso: String?): String {
    val trimmed = iso?.trim().orEmpty()
    if (trimmed.isEmpty()) return "এখনো নেই"
    return runCatching {
        val zoned = Instant.parse(trimmed).atZone(ZoneId.systemDefault())
        formatZonedDateTimeBn(zoned)
    }.getOrElse {
        trimmed
    }
}

private fun formatZonedDateTimeBn(zoned: ZonedDateTime): String {
    val day = BengaliNumberFormatter.formatInteger(zoned.dayOfMonth)
    val month = BENGALI_MONTHS.getOrElse(zoned.monthValue - 1) { "" }
    val year = BengaliNumberFormatter.formatInteger(zoned.year)
    return "$day $month $year"
}

internal fun SyncStatus.toBengaliLabel(): String = when (this) {
    SyncStatus.SYNCED -> "সিঙ্ক সম্পন্ন"
    SyncStatus.PENDING_CREATE,
    SyncStatus.PENDING_UPDATE,
    SyncStatus.PENDING_DELETE,
    -> "অপেক্ষমাণ"

    SyncStatus.FAILED_NEEDS_RECOVERY -> "ত্রুটি"
}

internal fun CalculationSortBy.toBengaliChipLabel(): String = when (this) {
    CalculationSortBy.NEWEST -> "নতুন"
    CalculationSortBy.OLDEST -> "পুরনো"
    CalculationSortBy.NAME_ASC -> "নাম (A-Z)"
    CalculationSortBy.NAME_DESC -> "নাম (Z-A)"
}
