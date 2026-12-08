package com.mouzamappro.feature.calculation

import com.google.common.truth.Truth.assertThat
import com.mouzamappro.feature.calculation.domain.CalculationValidator
import com.mouzamappro.feature.calculation.domain.CreateCalculationInput
import com.mouzamappro.feature.calculation.domain.PlotInput
import com.mouzamappro.feature.calculation.domain.PlotPoint
import org.junit.Test

class CalculationValidatorTest {

    private val triangle = listOf(
        PlotPoint(0.0, 0.0),
        PlotPoint(10.0, 0.0),
        PlotPoint(5.0, 10.0),
    )

    @Test
    fun `validateMetadata succeeds for valid Bengali name and optional mapName`() {
        val result = CalculationValidator.validateMetadata(
            name = "  মৌজা ১২ - উত্তর পাড়া  ",
            mapName = "  মৌজা_১২.jpg ",
        )

        assertThat(result.isValid).isTrue()
        assertThat(result.fieldErrors).isEmpty()
        assertThat(result.message).isNull()
    }

    @Test
    fun `validateMetadata returns Bengali error when name is blank`() {
        val result = CalculationValidator.validateMetadata(name = "   ", mapName = null)

        assertThat(result.isValid).isFalse()
        assertThat(result.fieldErrors["name"]).isEqualTo(CalculationValidator.ERROR_NAME_BLANK)
        assertThat(result.message).isEqualTo("হিসাবের নাম লিখুন")
    }

    @Test
    fun `validateMetadata returns Bengali error when name or mapName exceeds 200 chars`() {
        val result = CalculationValidator.validateMetadata(
            name = "ক".repeat(201),
            mapName = "ম".repeat(201),
        )

        assertThat(result.isValid).isFalse()
        assertThat(result.fieldErrors["name"]).isEqualTo("হিসাবের নাম ২০০ অক্ষরের মধ্যে রাখুন")
        assertThat(result.fieldErrors["mapName"]).isEqualTo("ম্যাপের নাম ২০০ অক্ষরের মধ্যে রাখুন")
    }

    @Test
    fun `validateCreateInput fails with Bengali error when plots list is empty`() {
        val result = CalculationValidator.validateCreateInput(
            CreateCalculationInput(
                name = "নতুন হিসাব",
                plots = emptyList(),
            ),
        )

        assertThat(result.isValid).isFalse()
        assertThat(result.fieldErrors["plots"]).isEqualTo("কমপক্ষে একটি দাগ যোগ করুন")
    }

    @Test
    fun `validateCreateInput validates plot number and polygon vertex bounds`() {
        val result = CalculationValidator.validateCreateInput(
            CreateCalculationInput(
                name = "দাগ যাচাই",
                plots = listOf(
                    PlotInput(
                        plotNumber = " ",
                        points = listOf(PlotPoint(0.0, 0.0), PlotPoint(1.0, 1.0)),
                    ),
                ),
            ),
        )

        assertThat(result.isValid).isFalse()
        assertThat(result.fieldErrors["plots[0].plotNumber"]).isEqualTo(CalculationValidator.ERROR_PLOT_NUMBER_BLANK)
        assertThat(result.fieldErrors["plots[0].points"]).isEqualTo(CalculationValidator.ERROR_PLOT_POINTS_TOO_FEW)
    }

    @Test
    fun `validateCreateInput succeeds for valid input`() {
        val result = CalculationValidator.validateCreateInput(
            CreateCalculationInput(
                name = "সঠিক হিসাব",
                mapName = "sheet-1",
                plots = listOf(
                    PlotInput(
                        plotNumber = "১০১",
                        points = triangle,
                        areaSqLink = 1000.0,
                        areaShotok = 1.0,
                        areaKatha = 0.606,
                    ),
                ),
            ),
        )

        assertThat(result.isValid).isTrue()
        assertThat(result.fieldErrors).isEmpty()
    }

    @Test
    fun `validateShareSearch enforces 2 to 120 trimmed characters`() {
        val shortResult = CalculationValidator.validateShareSearch(" a ")
        assertThat(shortResult.isValid).isFalse()
        assertThat(shortResult.message).isEqualTo("খুঁজতে অন্তত ২টি অক্ষর লিখুন")

        val longResult = CalculationValidator.validateShareSearch("a".repeat(121))
        assertThat(longResult.isValid).isFalse()
        assertThat(longResult.message).isEqualTo(CalculationValidator.ERROR_SHARE_QUERY_TOO_LONG)

        val validResult = CalculationValidator.validateShareSearch("  ab  ")
        assertThat(validResult.isValid).isTrue()
    }
}
