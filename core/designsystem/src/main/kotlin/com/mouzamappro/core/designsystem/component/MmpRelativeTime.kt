package com.mouzamappro.core.designsystem.component

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import com.mouzamappro.core.designsystem.theme.MmpTheme
import java.time.Instant
import java.time.OffsetDateTime
import java.time.format.DateTimeParseException

/**
 * Pure Kotlin Bengali relative-time formatter (zero Android framework dependencies).
 * Safely parses ISO-8601 timestamps into natural Bengali strings (e.g., `এইমাত্র`, `৫ মিনিট আগে`, `গতকাল`).
 */
object MmpRelativeTimeFormatter {
    private const val MILLIS_PER_SECOND = 1_000L
    private const val SECONDS_PER_MINUTE = 60L
    private const val SECONDS_PER_HOUR = 3_600L
    private const val SECONDS_PER_DAY = 86_400L
    private const val SECONDS_PER_MONTH = 30L * SECONDS_PER_DAY
    private const val SECONDS_PER_YEAR = 365L * SECONDS_PER_DAY

    /** Parses an ISO-8601 string into epoch milliseconds, or returns `null` if invalid/blank. */
    fun parseIsoToEpochMillisOrNull(isoTimestamp: String?): Long? {
        val raw = isoTimestamp?.trim()
        if (raw.isNullOrEmpty()) return null
        return try {
            Instant.parse(raw).toEpochMilli()
        } catch (_: DateTimeParseException) {
            try {
                OffsetDateTime.parse(raw).toInstant().toEpochMilli()
            } catch (_: DateTimeParseException) {
                null
            }
        }
    }

    /** Formats an ISO-8601 timestamp relative to [nowEpochMillis], returning `"-"` on invalid input. */
    fun formatIso(
        isoTimestamp: String?,
        nowEpochMillis: Long = System.currentTimeMillis(),
    ): String {
        val targetMillis = parseIsoToEpochMillisOrNull(isoTimestamp) ?: return "-"
        return formatEpochMillis(
            targetEpochMillis = targetMillis,
            nowEpochMillis = nowEpochMillis,
        )
    }

    /** Formats [targetEpochMillis] relative to [nowEpochMillis] in Bengali. */
    fun formatEpochMillis(
        targetEpochMillis: Long,
        nowEpochMillis: Long = System.currentTimeMillis(),
    ): String {
        val diffSeconds = (nowEpochMillis - targetEpochMillis) / MILLIS_PER_SECOND

        if (diffSeconds >= 0L) {
            return when {
                diffSeconds < 45L -> "এইমাত্র"
                diffSeconds < SECONDS_PER_HOUR -> {
                    val mins = (diffSeconds / SECONDS_PER_MINUTE).coerceAtLeast(1L)
                    "${BengaliNumberFormatter.formatInteger(mins)} মিনিট আগে"
                }
                diffSeconds < SECONDS_PER_DAY -> {
                    val hours = (diffSeconds / SECONDS_PER_HOUR).coerceAtLeast(1L)
                    "${BengaliNumberFormatter.formatInteger(hours)} ঘণ্টা আগে"
                }
                diffSeconds < 2L * SECONDS_PER_DAY -> "গতকাল"
                diffSeconds < SECONDS_PER_MONTH -> {
                    val days = diffSeconds / SECONDS_PER_DAY
                    "${BengaliNumberFormatter.formatInteger(days)} দিন আগে"
                }
                diffSeconds < SECONDS_PER_YEAR -> {
                    val months = (diffSeconds / SECONDS_PER_MONTH).coerceAtLeast(1L)
                    "${BengaliNumberFormatter.formatInteger(months)} মাস আগে"
                }
                else -> {
                    val years = (diffSeconds / SECONDS_PER_YEAR).coerceAtLeast(1L)
                    "${BengaliNumberFormatter.formatInteger(years)} বছর আগে"
                }
            }
        } else {
            val aheadSeconds = -diffSeconds
            return when {
                aheadSeconds < 45L -> "এইমাত্র"
                aheadSeconds < SECONDS_PER_HOUR -> {
                    val mins = (aheadSeconds / SECONDS_PER_MINUTE).coerceAtLeast(1L)
                    "${BengaliNumberFormatter.formatInteger(mins)} মিনিট বাকি"
                }
                aheadSeconds < SECONDS_PER_DAY -> {
                    val hours = (aheadSeconds / SECONDS_PER_HOUR).coerceAtLeast(1L)
                    "${BengaliNumberFormatter.formatInteger(hours)} ঘণ্টা বাকি"
                }
                aheadSeconds < 2L * SECONDS_PER_DAY -> "আগামীকাল"
                aheadSeconds < SECONDS_PER_MONTH -> {
                    val days = aheadSeconds / SECONDS_PER_DAY
                    "${BengaliNumberFormatter.formatInteger(days)} দিন বাকি"
                }
                aheadSeconds < SECONDS_PER_YEAR -> {
                    val months = (aheadSeconds / SECONDS_PER_MONTH).coerceAtLeast(1L)
                    "${BengaliNumberFormatter.formatInteger(months)} মাস বাকি"
                }
                else -> {
                    val years = (aheadSeconds / SECONDS_PER_YEAR).coerceAtLeast(1L)
                    "${BengaliNumberFormatter.formatInteger(years)} বছর বাকি"
                }
            }
        }
    }
}

/**
 * Renders an ISO-8601 timestamp as a safe Bengali relative-time label (`৫ মিনিট আগে`, `গতকাল`, `-`).
 */
@Composable
fun MmpRelativeTime(
    isoTimestamp: String?,
    modifier: Modifier = Modifier,
    nowEpochMillis: Long = remember(isoTimestamp) { System.currentTimeMillis() },
    style: TextStyle = MmpTheme.typography.labelMedium,
    color: Color = MmpTheme.colors.mutedForeground,
) {
    val label = remember(isoTimestamp, nowEpochMillis) {
        MmpRelativeTimeFormatter.formatIso(
            isoTimestamp = isoTimestamp,
            nowEpochMillis = nowEpochMillis,
        )
    }
    Text(
        text = label,
        modifier = modifier,
        style = style,
        color = color,
    )
}
