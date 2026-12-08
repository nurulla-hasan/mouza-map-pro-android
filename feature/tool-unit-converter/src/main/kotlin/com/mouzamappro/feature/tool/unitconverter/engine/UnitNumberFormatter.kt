package com.mouzamappro.feature.tool.unitconverter.engine

import com.mouzamappro.core.designsystem.common.BengaliNumberFormatter
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs

/**
 * Pure-Kotlin numeric parsing and Bengali/English formatting helpers for the Unit Converter engine.
 */
object UnitNumberFormatter {
    private const val SCIENTIFIC_THRESHOLD = 1_000_000_000.0
    private val EXPONENT_ZERO_REGEX = Regex("e([+-])0+(\\d+)")

    /** Converts ASCII digits (`0-9`) in [raw] to Bengali digits (`০-৯`). */
    fun toBnDigits(raw: String): String = BengaliNumberFormatter.toBengaliDigits(raw)

    /** Converts the string representation of [number] to Bengali digits (`০-৯`). */
    fun toBnDigits(number: Number): String = BengaliNumberFormatter.toBengaliDigits(number.toString())

    /** Converts Bengali digits (`০-৯`) in [raw] to ASCII digits (`0-9`). */
    fun normalizeBnDigits(raw: String): String = BengaliNumberFormatter.bengaliToAsciiDigits(raw)

    /** Parses mixed Bengali/English numeric input into a non-negative [Double]. */
    fun parseBnEnNumber(raw: String, integer: Boolean = false): Double =
        BengaliNumberFormatter.parseBnEnNumber(raw, integer)

    /**
     * Formats [value] in `Locale.US` grouping style with up to [maxDecimals] fraction digits,
     * falling back to `"0"` for non-finite values and scientific notation at `|value| >= 1e9`.
     */
    fun formatEnValue(value: Double, maxDecimals: Int = 4): String {
        if (!value.isFinite()) return "0"
        val normalized = if (value == 0.0) 0.0 else value
        if (abs(normalized) >= SCIENTIFIC_THRESHOLD) {
            return String.format(Locale.US, "%.4e", normalized)
                .replace(EXPONENT_ZERO_REGEX, "e$1$2")
        }

        val safeMax = maxDecimals.coerceIn(0, 10)
        val rounded = BigDecimal.valueOf(normalized).setScale(safeMax, RoundingMode.HALF_UP)
        if (rounded.compareTo(BigDecimal.ZERO) == 0) return "0"

        val formatter = DecimalFormat("#,##0", DecimalFormatSymbols(Locale.US)).apply {
            isGroupingUsed = true
            groupingSize = 3
            minimumIntegerDigits = 1
            minimumFractionDigits = 0
            maximumFractionDigits = safeMax
            roundingMode = RoundingMode.HALF_UP
        }
        return formatter.format(rounded)
    }

    /** Formats [value] using [formatEnValue] and converts digits `0-9` to Bengali digits `০-৯`. */
    fun formatBnValue(value: Double, maxDecimals: Int = 4): String =
        toBnDigits(formatEnValue(value, maxDecimals))
}
