package com.mouzamappro.core.designsystem.component

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class BengaliNumberFormatterTest {

    @Test
    fun `bengaliToAsciiDigits converts all Bengali digits while preserving punctuation`() {
        assertThat(BengaliNumberFormatter.bengaliToAsciiDigits("০১২৩৪৫৬৭৮৯")).isEqualTo("0123456789")
        assertThat(BengaliNumberFormatter.bengaliToAsciiDigits("১২৩.৪৫")).isEqualTo("123.45")
        assertThat(BengaliNumberFormatter.bengaliToAsciiDigits("৭৮9.০১")).isEqualTo("789.01")
    }

    @Test
    fun `toBengaliDigits and formatters render Bengali numerals accurately`() {
        assertThat(BengaliNumberFormatter.toBengaliDigits("0123456789")).isEqualTo("০১২৩৪৫৬৭৮৯")
        assertThat(BengaliNumberFormatter.formatInteger(2026)).isEqualTo("২০২৬")
        assertThat(BengaliNumberFormatter.formatInteger(0L)).isEqualTo("০")
        assertThat(BengaliNumberFormatter.formatDecimal(125.5000, maxDecimals = 3)).isEqualTo("১২৫.৫")
        assertThat(BengaliNumberFormatter.formatDecimal(4.5, maxDecimals = 2, minDecimals = 2)).isEqualTo("৪.৫০")
        assertThat(BengaliNumberFormatter.formatDecimal(Double.NaN)).isEqualTo("০")
    }

    @Test
    fun `normalizeNumericInput accepts valid Bengali and ASCII integers and decimals`() {
        assertThat(BengaliNumberFormatter.normalizeNumericInput("")).isEqualTo("")
        assertThat(BengaliNumberFormatter.normalizeNumericInput("  ৪৫০  ")).isEqualTo("450")
        assertThat(BengaliNumberFormatter.normalizeNumericInput("১২.৭৫")).isEqualTo("12.75")
        assertThat(BengaliNumberFormatter.normalizeNumericInput(".৫")).isEqualTo("0.5")
        assertThat(
            BengaliNumberFormatter.normalizeNumericInput("-১২.৫", allowDecimal = true, allowNegative = true),
        ).isEqualTo("-12.5")
        assertThat(
            BengaliNumberFormatter.normalizeNumericInput("-.৫", allowDecimal = true, allowNegative = true),
        ).isEqualTo("-0.5")
    }

    @Test
    fun `normalizeNumericInput rejects invalid characters, multiple decimals, and disallowed negatives`() {
        assertThat(BengaliNumberFormatter.normalizeNumericInput("১২abc")).isNull()
        assertThat(BengaliNumberFormatter.normalizeNumericInput("১২.৩.৪")).isNull()
        assertThat(BengaliNumberFormatter.normalizeNumericInput("12..5")).isNull()
        assertThat(BengaliNumberFormatter.normalizeNumericInput("১২.৫", allowDecimal = false)).isNull()
        assertThat(BengaliNumberFormatter.normalizeNumericInput("-১২", allowNegative = false)).isNull()
        assertThat(BengaliNumberFormatter.normalizeNumericInput("12-3", allowNegative = true)).isNull()
        assertThat(BengaliNumberFormatter.normalizeNumericInput("১,২০০")).isNull()
    }

    @Test
    fun `parseDoubleOrNull and parseLongOrNull parse valid inputs and reject invalid inputs`() {
        assertThat(BengaliNumberFormatter.parseDoubleOrNull("১২৫.৭৫")).isWithin(1e-6).of(125.75)
        assertThat(BengaliNumberFormatter.parseDoubleOrNull("০.০৫")).isWithin(1e-6).of(0.05)
        assertThat(BengaliNumberFormatter.parseDoubleOrNull("১২.")).isWithin(1e-6).of(12.0)
        assertThat(BengaliNumberFormatter.parseDoubleOrNull("")).isNull()
        assertThat(BengaliNumberFormatter.parseDoubleOrNull("অবৈধ")).isNull()

        assertThat(BengaliNumberFormatter.parseLongOrNull("৯৮৭৬৫৪")).isEqualTo(987654L)
        assertThat(BengaliNumberFormatter.parseLongOrNull("১২.৫")).isNull()
    }
}
