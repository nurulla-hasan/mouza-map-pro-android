package com.mouzamappro.feature.tool.bontok.engine

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class BontokAreaCalculatorTest {

    @Test
    fun `converts between Bengali and ASCII digits accurately`() {
        assertThat(BontokAreaCalculator.toAsciiDigits("০১২৩৪৫৬৭৮৯")).isEqualTo("0123456789")
        assertThat(BontokAreaCalculator.toAsciiDigits("দাগ ১০৫.৫ শতক")).isEqualTo("দাগ 105.5 শতক")

        assertThat(BontokAreaCalculator.formatBengaliDigits("0123456789")).isEqualTo("০১২৩৪৫৬৭৮৯")
        assertThat(BontokAreaCalculator.formatBengaliDigits(273)).isEqualTo("২৭৩")
        assertThat(BontokAreaCalculator.formatBengaliDigits(1024L)).isEqualTo("১০২৪")
    }

    @Test
    fun `parses comma numbers, multi-line cells, units, and ignores trailing note numbers`() {
        assertThat(BontokAreaCalculator.parseShotokValue("")).isEqualTo(0.0)
        assertThat(BontokAreaCalculator.parseShotokValue(null)).isEqualTo(0.0)
        assertThat(BontokAreaCalculator.parseShotokValue("কোনো সংখ্যা নেই")).isEqualTo(0.0)

        assertThat(BontokAreaCalculator.parseShotokValue("১,২০০.১ শতক")).isEqualTo(1200.1)
        assertThat(BontokAreaCalculator.parseShotokValue("২ একর")).isEqualTo(200.0)
        assertThat(BontokAreaCalculator.parseShotokValue("2.5 Acre")).isEqualTo(250.0)
        assertThat(BontokAreaCalculator.parseShotokValue("১ বিঘা")).isEqualTo(33.0)
        assertThat(BontokAreaCalculator.parseShotokValue("2 bigha")).isEqualTo(66.0)
        assertThat(BontokAreaCalculator.parseShotokValue("২ কাঠা")).isEqualTo(3.3)
        assertThat(BontokAreaCalculator.parseShotokValue("1 katha")).isEqualTo(1.65)
        assertThat(BontokAreaCalculator.parseShotokValue("২৫০ অযুতাংশ")).isEqualTo(2.5)
        assertThat(BontokAreaCalculator.parseShotokValue("100 ojutangsho")).isEqualTo(1.0)
        assertThat(BontokAreaCalculator.parseShotokValue("৫০ শতক\n১০ শতক")).isEqualTo(60.0)
        assertThat(BontokAreaCalculator.parseShotokValue("৬১ শতক (দাগ ২)")).isEqualTo(61.0)
    }

    @Test
    fun `calculates column totals across sample rows and multi-unit entries`() {
        assertThat(
            BontokAreaCalculator.calculateColumnTotal(BontokConstants.SAMPLE_BONTOK_ROWS, "totalArea"),
        ).isEqualTo(273.0)

        assertThat(
            BontokAreaCalculator.calculateColumnTotal(BontokConstants.SAMPLE_BONTOK_ROWS, "shareArea"),
        ).isEqualTo(210.5)

        val mixedRows = listOf(
            BontokRow(id = "r1", values = mapOf("totalArea" to "১,২০০.১ শতক")),
            BontokRow(id = "r2", values = mapOf("totalArea" to "২ একর")),
            BontokRow(id = "r3", values = mapOf("totalArea" to "৫০\n১০")),
            BontokRow(id = "r4", values = emptyMap()),
        )
        assertThat(BontokAreaCalculator.calculateColumnTotal(mixedRows, "totalArea")).isEqualTo(1460.1)
    }

    @Test
    fun `formats shotok numbers cleanly in Bengali`() {
        assertThat(BontokAreaCalculator.formatShotok(0.0)).isEqualTo("")
        assertThat(BontokAreaCalculator.formatShotok(-5.0)).isEqualTo("")
        assertThat(BontokAreaCalculator.formatShotok(Double.NaN)).isEqualTo("")
        assertThat(BontokAreaCalculator.formatShotok(273.0)).isEqualTo("২৭৩ শতক")
        assertThat(BontokAreaCalculator.formatShotok(10.5)).isEqualTo("১০.৫ শতক")
        assertThat(BontokAreaCalculator.formatShotok(3.30)).isEqualTo("৩.৩ শতক")
        assertThat(BontokAreaCalculator.formatShotok(12.345)).isEqualTo("১২.৩৫ শতক")
    }

    @Test
    fun `normalizes column widths to 100 percent including custom and subset columns`() {
        assertThat(BontokAreaCalculator.computeColumnWidths(emptyList())).isEmpty()

        val defaultWidths = BontokAreaCalculator.computeColumnWidths(BontokConstants.DEFAULT_BONTOK_COLUMNS)
        assertThat(defaultWidths).hasSize(11)
        assertThat(defaultWidths.sum()).isWithin(0.01).of(100.0)

        val withCustom = BontokAreaCalculator.computeColumnWidths(
            BontokConstants.DEFAULT_BONTOK_COLUMNS + BontokColumn(
                id = "custom_1",
                key = "custom_1",
                label = "মন্তব্য",
                visible = true,
                isCustom = true,
            ),
        )
        assertThat(withCustom).hasSize(12)
        assertThat(withCustom[11]).isGreaterThan(5.0)
        assertThat(withCustom.sum()).isWithin(0.01).of(100.0)

        val subsetWidths = BontokAreaCalculator.computeColumnWidths(
            BontokConstants.DEFAULT_BONTOK_COLUMNS.take(5),
        )
        assertThat(subsetWidths).hasSize(5)
        assertThat(subsetWidths.sum()).isWithin(0.01).of(100.0)
    }
}
