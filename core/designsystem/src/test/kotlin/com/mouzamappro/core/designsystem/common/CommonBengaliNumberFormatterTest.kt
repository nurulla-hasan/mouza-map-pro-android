package com.mouzamappro.core.designsystem.common

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class CommonBengaliNumberFormatterTest {

    @Test
    fun `bengaliToAsciiDigits and toBengaliDigits round-trip all digits`() {
        assertThat(BengaliNumberFormatter.bengaliToAsciiDigits("০১২৩৪৫৬৭৮৯")).isEqualTo("0123456789")
        assertThat(BengaliNumberFormatter.toBengaliDigits("0123456789")).isEqualTo("০১২৩৪৫৬৭৮৯")
        assertThat(BengaliNumberFormatter.formatDecimal(125.5000, maxDecimals = 3)).isEqualTo("১২৫.৫")
        assertThat(BengaliNumberFormatter.formatDecimal(4.5, maxDecimals = 2, minDecimals = 2)).isEqualTo("৪.৫০")
    }

    @Test
    fun `parseBnEnNumber parses mixed Bengali and ASCII digits and strips invalid chars`() {
        assertThat(BengaliNumberFormatter.parseBnEnNumber("১২৫.৭৫")).isWithin(1e-6).of(125.75)
        assertThat(BengaliNumberFormatter.parseBnEnNumber("১২3.4৫")).isWithin(1e-6).of(123.45)
        assertThat(BengaliNumberFormatter.parseBnEnNumber("১২.৫০", integer = true)).isWithin(1e-6).of(12.0)
        assertThat(BengaliNumberFormatter.parseBnEnNumber("অবৈধ")).isWithin(1e-6).of(0.0)
        assertThat(BengaliNumberFormatter.parseBnEnNumber("")).isWithin(1e-6).of(0.0)
    }

    @Test
    fun `clampNumericValue and formatBlurDisplay match web BengaliNumericInput behavior`() {
        assertThat(BengaliNumberFormatter.clampNumericValue(2.0, min = 5.0, max = 10.0)).isWithin(1e-6).of(5.0)
        assertThat(BengaliNumberFormatter.clampNumericValue(15.0, min = 0.0, max = 10.0)).isWithin(1e-6).of(10.0)

        assertThat(BengaliNumberFormatter.formatBlurDisplay(0.0, hideZeroWhenBlurred = true)).isEmpty()
        assertThat(BengaliNumberFormatter.formatBlurDisplay(0.0, hideZeroWhenBlurred = false)).isEqualTo("০")
        assertThat(BengaliNumberFormatter.formatBlurDisplay(12.50, integer = false)).isEqualTo("১২.৫")
        assertThat(BengaliNumberFormatter.formatBlurDisplay(12.9, integer = true)).isEqualTo("১২")
    }
}
