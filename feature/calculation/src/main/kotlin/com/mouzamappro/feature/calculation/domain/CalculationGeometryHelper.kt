package com.mouzamappro.feature.calculation.domain

import com.mouzamappro.core.designsystem.common.BengaliNumberFormatter

/** Pure-Kotlin geometry and Bengali scale label helpers for saved calculation previews. */
object CalculationGeometryHelper {

    private const val FEET_PER_LINK = 0.66
    private const val FEET_PER_METER = 3.28084
    private const val PALETTE_SIZE = 4

    const val LABEL_LINK = "গুণিয়া / লিংক"
    const val LABEL_FEET = "ফুট স্কেল"
    const val LABEL_METER = "মিটার স্কেল"

    /**
     * Formats [scaleType] into its Bengali label and optionally appends `(${ftPerPx} ft/px)`
     * using [BengaliNumberFormatter] when [scalePxPerUnit] is positive and finite.
     */
    fun formatScaleLabel(
        scaleType: String?,
        scalePxPerUnit: Double? = null,
    ): String {
        val normalized = scaleType?.trim()?.lowercase().orEmpty()
        val baseLabel = when (normalized) {
            "", "link" -> LABEL_LINK
            "feet", "ft" -> LABEL_FEET
            "meter", "m" -> LABEL_METER
            else -> scaleType?.trim().orEmpty().ifEmpty { LABEL_LINK }
        }

        if (scalePxPerUnit == null || !scalePxPerUnit.isFinite() || scalePxPerUnit <= 0.0) {
            return baseLabel
        }

        val unitFeet = when (normalized) {
            "", "link" -> FEET_PER_LINK
            "meter", "m" -> FEET_PER_METER
            else -> 1.0
        }
        val ftPerPx = unitFeet / scalePxPerUnit
        val formattedRate = BengaliNumberFormatter.formatDecimal(ftPerPx, maxDecimals = 2)
        return "$baseLabel ($formattedRate ft/px)"
    }

    /**
     * Normalizes all valid plot polygons (`>= 3` finite points) into a centered bounding box
     * inside `[padding, width - padding] x [padding, height - padding]` while preserving
     * aspect ratio and assigning deterministic domain accent palette indices (`0..3`).
     */
    fun buildNormalizedPolygons(
        plots: List<PlotRecord>,
        width: Double,
        height: Double,
        padding: Double = 0.0,
    ): List<NormalizedPlotShape> {
        if (!width.isFinite() || !height.isFinite() || width <= 0.0 || height <= 0.0) {
            return emptyList()
        }

        val safePadding = padding.coerceAtLeast(0.0).coerceAtMost(minOf(width, height) / 2.0)
        val validPlots = plots.filter { plot ->
            plot.points.size >= CalculationValidator.MIN_PLOT_POINTS &&
                plot.points.all { it.x.isFinite() && it.y.isFinite() }
        }
        if (validPlots.isEmpty()) {
            return emptyList()
        }

        var minX = Double.POSITIVE_INFINITY
        var maxX = Double.NEGATIVE_INFINITY
        var minY = Double.POSITIVE_INFINITY
        var maxY = Double.NEGATIVE_INFINITY

        for (plot in validPlots) {
            for (point in plot.points) {
                if (point.x < minX) minX = point.x
                if (point.x > maxX) maxX = point.x
                if (point.y < minY) minY = point.y
                if (point.y > maxY) maxY = point.y
            }
        }

        val availableWidth = (width - 2.0 * safePadding).coerceAtLeast(1.0)
        val availableHeight = (height - 2.0 * safePadding).coerceAtLeast(1.0)
        val spanX = maxX - minX
        val spanY = maxY - minY

        val scale = when {
            spanX > 0.0 && spanY > 0.0 -> minOf(availableWidth / spanX, availableHeight / spanY)
            spanX > 0.0 -> availableWidth / spanX
            spanY > 0.0 -> availableHeight / spanY
            else -> 1.0
        }

        val drawnWidth = spanX * scale
        val drawnHeight = spanY * scale
        val offsetX = safePadding + (availableWidth - drawnWidth) / 2.0
        val offsetY = safePadding + (availableHeight - drawnHeight) / 2.0

        return validPlots.mapIndexed { index, plot ->
            val normalizedPoints = plot.points.map { pt ->
                PlotPoint(
                    x = offsetX + (pt.x - minX) * scale,
                    y = offsetY + (pt.y - minY) * scale,
                )
            }
            NormalizedPlotShape(
                plotNumber = plot.plotNumber,
                points = normalizedPoints,
                accentPaletteIndex = index % PALETTE_SIZE,
            )
        }
    }
}
