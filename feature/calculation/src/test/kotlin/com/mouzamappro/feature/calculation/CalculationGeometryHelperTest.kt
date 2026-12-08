package com.mouzamappro.feature.calculation

import com.google.common.truth.Truth.assertThat
import com.mouzamappro.feature.calculation.domain.CalculationGeometryHelper
import com.mouzamappro.feature.calculation.domain.PlotPoint
import com.mouzamappro.feature.calculation.domain.PlotRecord
import org.junit.Test

class CalculationGeometryHelperTest {

    @Test
    fun `formatScaleLabel maps Bengali scale names and formats ft per px`() {
        assertThat(CalculationGeometryHelper.formatScaleLabel("link"))
            .isEqualTo("গুণিয়া / লিংক")
        assertThat(CalculationGeometryHelper.formatScaleLabel("ft"))
            .isEqualTo("ফুট স্কেল")
        assertThat(CalculationGeometryHelper.formatScaleLabel("meter"))
            .isEqualTo("মিটার স্কেল")

        assertThat(CalculationGeometryHelper.formatScaleLabel("feet", scalePxPerUnit = 2.0))
            .isEqualTo("ফুট স্কেল (০.৫ ft/px)")
        assertThat(CalculationGeometryHelper.formatScaleLabel("link", scalePxPerUnit = 0.66))
            .isEqualTo("গুণিয়া / লিংক (১ ft/px)")
    }

    @Test
    fun `buildNormalizedPolygons normalizes within padded canvas bounds and cycles palette indices`() {
        val plots = (0 until 5).map { idx ->
            val offset = idx * 50.0
            PlotRecord(
                localId = "p-$idx",
                plotNumber = "দাগ-$idx",
                points = listOf(
                    PlotPoint(100.0 + offset, 200.0),
                    PlotPoint(200.0 + offset, 200.0),
                    PlotPoint(200.0 + offset, 300.0),
                    PlotPoint(100.0 + offset, 300.0),
                ),
                areaSqLink = 1000.0,
                areaShotok = 1.0,
                areaKatha = 0.6,
            )
        }

        val normalized = CalculationGeometryHelper.buildNormalizedPolygons(
            plots = plots,
            width = 400.0,
            height = 200.0,
            padding = 20.0,
        )

        assertThat(normalized).hasSize(5)
        assertThat(normalized.map { it.accentPaletteIndex })
            .containsExactly(0, 1, 2, 3, 0)
            .inOrder()

        val allPoints = normalized.flatMap { it.points }
        assertThat(allPoints.minOf { it.x }).isAtLeast(20.0 - 1e-6)
        assertThat(allPoints.maxOf { it.x }).isAtMost(380.0 + 1e-6)
        assertThat(allPoints.minOf { it.y }).isAtLeast(20.0 - 1e-6)
        assertThat(allPoints.maxOf { it.y }).isAtMost(180.0 + 1e-6)
    }

    @Test
    fun `buildNormalizedPolygons ignores invalid plots and non-positive viewport`() {
        val invalidPlot = PlotRecord(
            localId = "bad",
            plotNumber = "১",
            points = listOf(PlotPoint(0.0, 0.0), PlotPoint(10.0, 10.0)),
            areaSqLink = 0.0,
            areaShotok = 0.0,
            areaKatha = 0.0,
        )

        assertThat(
            CalculationGeometryHelper.buildNormalizedPolygons(
                plots = listOf(invalidPlot),
                width = 200.0,
                height = 200.0,
            ),
        ).isEmpty()

        assertThat(
            CalculationGeometryHelper.buildNormalizedPolygons(
                plots = listOf(
                    invalidPlot.copy(
                        points = listOf(
                            PlotPoint(0.0, 0.0),
                            PlotPoint(10.0, 0.0),
                            PlotPoint(10.0, 10.0),
                        ),
                    ),
                ),
                width = 0.0,
                height = 200.0,
            ),
        ).isEmpty()
    }
}
