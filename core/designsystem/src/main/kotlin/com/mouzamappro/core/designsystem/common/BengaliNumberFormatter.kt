package com.mouzamappro.core.designsystem.common

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Pure Kotlin Bengali (`০-৯`) <-> ASCII (`0-9`) numeric normalizer and formatter.
 * Zero Android framework dependencies so it runs identically in JVM unit tests and UI inputs.
 */
object BengaliNumberFormatter {
    private const val BENGALI_ZERO_CODE = '\u09E6'.code
    private val BENGALI_DIGITS = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    /** Converts any Bengali digits (`০-৯`) in [input] to ASCII digits (`0-9`), leaving other chars intact. */
    fun bengaliToAsciiDigits(input: String): String {
        if (input.isEmpty()) return input
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '০'..'৯') {
                sb.append(('0'.code + (ch.code - BENGALI_ZERO_CODE)).toChar())
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    /** Converts any ASCII digits (`0-9`) in [input] to Bengali digits (`০-৯`), leaving other chars intact. */
    fun toBengaliDigits(input: String): String {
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

    /** Formats an integer value using Bengali digits (`০-৯`). */
    fun formatInteger(value: Long): String = toBengaliDigits(value.toString())

    /** Formats an integer value using Bengali digits (`০-৯`). */
    fun formatInteger(value: Int): String = toBengaliDigits(value.toString())

    /**
     * Formats a floating-point [value] into Bengali digits with up to [maxDecimals] decimal places,
     * stripping trailing fractional zeros unless [minDecimals] requires them.
     */
    fun formatDecimal(
        value: Double,
        maxDecimals: Int = 4,
        minDecimals: Int = 0,
    ): String {
        if (!value.isFinite()) return "০"
        val safeMax = maxDecimals.coerceIn(0, 10)
        val safeMin = minDecimals.coerceIn(0, safeMax)
        val bd = BigDecimal.valueOf(value).setScale(safeMax, RoundingMode.HALF_UP)
        val normalized = if (bd.compareTo(BigDecimal.ZERO) == 0) {
            BigDecimal.ZERO.setScale(safeMin, RoundingMode.UNNECESSARY)
        } else {
            val stripped = bd.stripTrailingZeros()
            when {
                stripped.scale() < safeMin -> stripped.setScale(safeMin, RoundingMode.UNNECESSARY)
                stripped.scale() < 0 -> stripped.setScale(0, RoundingMode.UNNECESSARY)
                else -> stripped
            }
        }
        return toBengaliDigits(normalized.toPlainString())
    }

    /**
     * Validates and normalizes user-typed numeric text (Bengali or ASCII digits) into a clean ASCII
     * numeric draft string suitable for live input state.
     *
     * Returns `null` if [raw] contains invalid characters, multiple decimal points, or disallowed signs.
     */
    fun normalizeNumericInput(
        raw: String,
        allowDecimal: Boolean = true,
        allowNegative: Boolean = false,
    ): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return ""

        val ascii = bengaliToAsciiDigits(trimmed)
        val sb = StringBuilder(ascii.length)
        var hasDecimal = false

        for (i in ascii.indices) {
            when (val ch = ascii[i]) {
                in '0'..'9' -> sb.append(ch)
                '-' -> {
                    if (!allowNegative || i != 0) return null
                    sb.append(ch)
                }
                '.' -> {
                    if (!allowDecimal || hasDecimal) return null
                    hasDecimal = true
                    if (sb.isEmpty() || (sb.length == 1 && sb[0] == '-')) {
                        sb.append('0')
                    }
                    sb.append('.')
                }
                else -> return null
            }
        }
        return sb.toString()
    }

    /** Parses a Bengali or ASCII numeric string into a [Double], or returns `null` if blank or invalid. */
    fun parseDoubleOrNull(
        raw: String,
        allowNegative: Boolean = false,
    ): Double? {
        val normalized = normalizeNumericInput(
            raw = raw,
            allowDecimal = true,
            allowNegative = allowNegative,
        ) ?: return null
        if (normalized.isEmpty() || normalized == "-") return null
        if (normalized == "0." || normalized == "-0.") return 0.0
        return normalized.toDoubleOrNull()?.takeIf { it.isFinite() }
    }

    /** Parses a Bengali or ASCII integer string into a [Long], or returns `null` if blank or invalid. */
    fun parseLongOrNull(
        raw: String,
        allowNegative: Boolean = false,
    ): Long? {
        val normalized = normalizeNumericInput(
            raw = raw,
            allowDecimal = false,
            allowNegative = allowNegative,
        ) ?: return null
        if (normalized.isEmpty() || normalized == "-") return null
        return normalized.toLongOrNull()
    }

    /**
     * Parses mixed Bengali/ASCII input into a non-negative [Double] (mirroring `parseBnEnNumber` in
     * `new/web/src/components/common/bengali-numeric-input.tsx`), returning `0.0` when empty/invalid.
     */
    fun parseBnEnNumber(raw: String, integer: Boolean = false): Double {
        val ascii = bengaliToAsciiDigits(raw)
        val sb = StringBuilder(ascii.length)
        var hasDecimal = false
        for (ch in ascii) {
            when {
                ch in '0'..'9' -> sb.append(ch)
                ch == '.' && !hasDecimal -> {
                    hasDecimal = true
                    sb.append(ch)
                }
            }
        }
        if (sb.isEmpty()) return 0.0
        val parsed = if (integer) {
            sb.toString().substringBefore('.').toLongOrNull()?.toDouble()
        } else {
            sb.toString().toDoubleOrNull()
        }
        return if (parsed != null && parsed.isFinite() && parsed >= 0.0) parsed else 0.0
    }

    /** Clamps [value] between [min] and optional [max]. */
    fun clampNumericValue(value: Double, min: Double = 0.0, max: Double? = null): Double {
        var next = maxOf(min, value)
        if (max != null) {
            next = minOf(max, next)
        }
        return next
    }

    /** Formats a numeric value for blurred display or focus-draft initialization. */
    fun formatBlurDisplay(
        value: Double,
        integer: Boolean = false,
        hideZeroWhenBlurred: Boolean = true,
        useBengaliDigits: Boolean = true,
    ): String {
        if (!value.isFinite() || (value == 0.0 && hideZeroWhenBlurred)) {
            return ""
        }
        val ascii = if (integer) {
            value.toLong().toString()
        } else {
            BigDecimal.valueOf(value).stripTrailingZeros().let { bd ->
                if (bd.scale() < 0) bd.setScale(0, RoundingMode.UNNECESSARY) else bd
            }.toPlainString()
        }
        return if (useBengaliDigits) toBengaliDigits(ascii) else ascii
    }
}
