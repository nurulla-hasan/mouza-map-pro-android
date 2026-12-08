package com.mouzamappro.feature.tool.unitconverter.engine

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class UnitNumberFormatterTest {

    @Test
    fun `toBnDigits converts string and number digits to Bengali`() {
        assertThat(UnitNumberFormatter.toBnDigits("123.45")).isEqualTo("১২৩.৪৫")
        assertThat(UnitNumberFormatter.toBnDigits(9876543210L)).isEqualTo("৯৮৭৬৫৪৩২১০")
        assertThat(UnitNumberFormatter.toBnDigits("16 আনা 0 তিল")).isEqualTo("১৬ আনা ০ তিল")
    }

    @Test
    fun `normalizeBnDigits converts Bengali digits to ASCII`() {
        assertThat(UnitNumberFormatter.normalizeBnDigits("৪৩৫.৬০")).isEqualTo("435.60")
        assertThat(UnitNumberFormatter.normalizeBnDigits("abc ১২৩")).isEqualTo("abc 123")
    }

    @Test
    fun `parseBnEnNumber handles mixed Bengali and English input`() {
        assertThat(UnitNumberFormatter.parseBnEnNumber("১২.৫")).isWithin(1e-9).of(12.5)
        assertThat(UnitNumberFormatter.parseBnEnNumber("1,234.56")).isWithin(1e-9).of(1234.56)
        assertThat(UnitNumberFormatter.parseBnEnNumber("১২.৯৯", integer = true)).isWithin(1e-9).of(12.0)
        assertThat(UnitNumberFormatter.parseBnEnNumber("")).isEqualTo(0.0)
        assertThat(UnitNumberFormatter.parseBnEnNumber("invalid")).isEqualTo(0.0)
    }

    @Test
    fun `formatEnValue formats grouping, decimals, non-finite, and scientific threshold`() {
        assertThat(UnitNumberFormatter.formatEnValue(Double.NaN)).isEqualTo("0")
        assertThat(UnitNumberFormatter.formatEnValue(Double.POSITIVE_INFINITY)).isEqualTo("0")
        assertThat(UnitNumberFormatter.formatEnValue(Double.NEGATIVE_INFINITY)).isEqualTo("0")
        assertThat(UnitNumberFormatter.formatEnValue(-0.0)).isEqualTo("0")
        assertThat(UnitNumberFormatter.formatEnValue(0.00001, maxDecimals = 4)).isEqualTo("0")
        assertThat(UnitNumberFormatter.formatEnValue(435.6000)).isEqualTo("435.6")
        assertThat(UnitNumberFormatter.formatEnValue(43560.0)).isEqualTo("43,560")
        assertThat(UnitNumberFormatter.formatEnValue(1.23456, maxDecimals = 4)).isEqualTo("1.2346")
        assertThat(UnitNumberFormatter.formatEnValue(1_000_000_000.0)).isEqualTo("1.0000e+9")
        assertThat(UnitNumberFormatter.formatEnValue(-2_500_000_000.0)).isEqualTo("-2.5000e+9")
    }

    @Test
    fun `formatBnValue renders formatted English output with Bengali digits`() {
        assertThat(UnitNumberFormatter.formatBnValue(Double.NaN)).isEqualTo("০")
        assertThat(UnitNumberFormatter.formatBnValue(43560.0)).isEqualTo("৪৩,৫৬০")
        assertThat(UnitNumberFormatter.formatBnValue(435.6)).isEqualTo("৪৩৫.৬")
        assertThat(UnitNumberFormatter.formatBnValue(1_000_000_000.0)).isEqualTo("১.০০০০e+৯")
    }
}
