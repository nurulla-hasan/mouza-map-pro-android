package com.mouzamappro.feature.tool.inheritance.engine

import com.mouzamappro.core.designsystem.common.BengaliNumberFormatter
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

/**
 * Pure-Kotlin Bengali digit, number, and percentage formatting helpers for inheritance outputs.
 */
object InheritanceNumberFormatter {

    /** Converts ASCII digits (`0-9`) inside [raw] to Bengali digits (`০-৯`). */
    fun toBnDigits(raw: String): String = BengaliNumberFormatter.toBengaliDigits(raw)

    /** Converts integer [value] to a Bengali digit string. */
    fun toBnDigits(value: Int): String = toBnDigits(value.toString())

    /** Converts long [value] to a Bengali digit string. */
    fun toBnDigits(value: Long): String = toBnDigits(value.toString())

    /**
     * Converts a finite [Double] into a clean Bengali digit string without trailing `.0`
     * (matching JS `String(number)` semantics for clean ratio labels).
     */
    fun toBnDigits(value: Double): String {
        if (!value.isFinite()) return "০"
        val normalized = if (value == 0.0) 0.0 else value
        val bd = BigDecimal.valueOf(normalized).stripTrailingZeros()
        val clean = if (bd.compareTo(BigDecimal.ZERO) == 0) {
            BigDecimal.ZERO
        } else if (bd.scale() < 0) {
            bd.setScale(0, RoundingMode.UNNECESSARY)
        } else {
            bd
        }
        return toBnDigits(clean.toPlainString())
    }

    /**
     * Formats [value] with `Locale.US` grouping commas and `[minDecimals, maxDecimals]` precision,
     * converting all digits to Bengali (`০-৯`). Non-finite values fall back to `"০"`.
     */
    fun formatBnNumber(
        value: Double,
        minDecimals: Int = 2,
        maxDecimals: Int = 4,
    ): String {
        if (!value.isFinite()) return "০"
        val normalized = if (value == 0.0) 0.0 else value
        val safeMin = minDecimals.coerceIn(0, 10)
        val safeMax = maxDecimals.coerceIn(safeMin, 10)
        val rounded = BigDecimal.valueOf(normalized).setScale(safeMax, RoundingMode.HALF_UP)
        val clean = if (rounded.compareTo(BigDecimal.ZERO) == 0) BigDecimal.ZERO else rounded

        val formatter = DecimalFormat("#,##0", DecimalFormatSymbols(Locale.US)).apply {
            isGroupingUsed = true
            groupingSize = 3
            minimumIntegerDigits = 1
            minimumFractionDigits = safeMin
            maximumFractionDigits = safeMax
            roundingMode = RoundingMode.HALF_UP
        }
        return toBnDigits(formatter.format(clean))
    }

    /**
     * Formats a percentage [value] with exact 2 decimals and `"%"` in Bengali digits.
     * Non-finite values fall back to `"০%"`.
     */
    fun formatBnPercent(value: Double): String {
        if (!value.isFinite()) return "০%"
        val normalized = if (value == 0.0) 0.0 else value
        val rounded = BigDecimal.valueOf(normalized).setScale(2, RoundingMode.HALF_UP)
        val clean = if (rounded.compareTo(BigDecimal.ZERO) == 0) {
            BigDecimal.ZERO.setScale(2, RoundingMode.UNNECESSARY)
        } else {
            rounded
        }
        return "${toBnDigits(clean.toPlainString())}%"
    }
}
