package com.mouzamappro.feature.tool.bontok.engine

import java.util.Locale
import kotlin.math.round

/**
 * Pure-Kotlin area parsing, summation, Bengali digit conversion, and column-width
 * normalization matching `new/web/src/features/bontok/utils.ts`.
 */
object BontokAreaCalculator {

    private const val DEFAULT_CUSTOM_COL_WEIGHT = 10.0

    private val BENGALI_DIGITS = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
    private val THOUSANDS_COMMA_REGEX = Regex("""(\d),(?=\d)""")
    private val FIRST_NUMBER_REGEX = Regex("""\d+(?:\.\d+)?""")
    private val TRAILING_ZERO_DECIMALS_REGEX = Regex("""\.?0+$""")

    /** Converts Bengali digits (`০-৯`) to ASCII digits (`0-9`). */
    fun toAsciiDigits(input: String): String {
        if (input.isEmpty()) return input
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '০'..'৯') {
                sb.append(('0'.code + (ch.code - '০'.code)).toChar())
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    /** Converts ASCII digits (`0-9`) in [input] to Bengali digits (`০-৯`). */
    fun formatBengaliDigits(input: String): String {
        if (input.isEmpty()) return input
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(BENGALI_DIGITS[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    /** Formats [number] using Bengali digits (`০-৯`). */
    fun formatBengaliDigits(number: Int): String = formatBengaliDigits(number.toString())

    /** Formats [number] using Bengali digits (`০-৯`). */
    fun formatBengaliDigits(number: Long): String = formatBengaliDigits(number.toString())

    private fun getUnitMultiplierToShotok(line: String): Double {
        val lower = line.lowercase(Locale.ROOT)
        return when {
            lower.contains("একর") || lower.contains("acre") -> 100.0
            lower.contains("বিঘা") || lower.contains("bigha") -> 33.0
            lower.contains("কাঠা") || lower.contains("katha") -> 1.65
            lower.contains("অযুতাংশ") || lower.contains("ojutangsho") -> 0.01
            else -> 1.0
        }
    }

    /**
     * Parses a potentially multi-line, comma-formatted Bengali/English land area string into
     * shotok (decimal). Takes only the first numeric quantity per line so trailing note numbers
     * like `"(দাগ ২)"` are ignored.
     */
    fun parseShotokValue(raw: String?): Double {
        if (raw.isNullOrBlank()) return 0.0

        val converted = toAsciiDigits(raw)
            .replace(THOUSANDS_COMMA_REGEX, "$1")

        var total = 0.0
        for (line in converted.split('\n')) {
            val trimmed = line.trim()
            if (trimmed.isEmpty()) continue
            val match = FIRST_NUMBER_REGEX.find(trimmed) ?: continue
            val num = match.value.toDoubleOrNull() ?: continue
            if (!num.isFinite() || num <= 0.0) continue
            total += num * getUnitMultiplierToShotok(trimmed)
        }

        if (total <= 0.0) return 0.0
        return round(total * 1000.0) / 1000.0
    }

    /** Calculates numeric sum (in shotok) of all values in column [key] across [rows]. */
    fun calculateColumnTotal(rows: List<BontokRow>, key: String): Double {
        var total = 0.0
        for (row in rows) {
            val raw = row.values[key]
            if (raw.isNullOrEmpty()) continue
            total += parseShotokValue(raw)
        }
        if (total <= 0.0) return 0.0
        return round(total * 1000.0) / 1000.0
    }

    /** Formats a numeric shotok value into Bengali text with unit (e.g. `273.0` -> `"২৭৩ শতক"`). */
    fun formatShotok(num: Double): String {
        if (!num.isFinite() || num <= 0.0) return ""
        val formatted = if (num % 1.0 == 0.0 && num <= Long.MAX_VALUE.toDouble()) {
            num.toLong().toString()
        } else {
            String.format(Locale.US, "%.2f", num).replace(TRAILING_ZERO_DECIMALS_REGEX, "")
        }
        return "${formatBengaliDigits(formatted)} শতক"
    }

    /**
     * Normalizes column width percentages across [visibleCols] so the sum is 100%,
     * ensuring newly added custom columns never collapse to 0%.
     */
    fun computeColumnWidths(visibleCols: List<BontokColumn>): List<Double> {
        if (visibleCols.isEmpty()) return emptyList()
        val weights = visibleCols.map { col ->
            val width = col.widthPercent
            if (width != null && width.isFinite() && width > 0.0) {
                width
            } else {
                DEFAULT_CUSTOM_COL_WEIGHT
            }
        }
        val totalWeight = weights.sum()
        if (totalWeight <= 0.0) {
            val even = 100.0 / visibleCols.size
            return List(visibleCols.size) { even }
        }
        return weights.map { w -> round((w / totalWeight) * 100.0 * 1000.0) / 1000.0 }
    }
}
