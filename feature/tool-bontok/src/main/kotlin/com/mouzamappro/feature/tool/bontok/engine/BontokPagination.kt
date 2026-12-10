package com.mouzamappro.feature.tool.bontok.engine

import java.util.Locale
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.round

/** Single A4 page slice emitted by [BontokPagination]. */
data class BontokPageSlice(
    val pageIndex: Int,
    val totalPages: Int,
    val rows: List<BontokRow>,
    val startSerial: Int,
    val blankRowCount: Int,
    val isLastPage: Boolean,
)

/** Computed typography, wrapping, and cell-padding metrics for an A4 Bontok layout. */
data class BontokDensityConfig(
    val density: BontokDensity,
    val maxVisualLinesPerPage: Int,
    val defaultRowsPerPage: Int,
    val fontSizePx: Double,
    val lineHeightPx: Double,
    val cellPaddingX: Double,
    val cellPaddingY: Double,
    val charWidthPx: Double,
    val isAutoScaled: Boolean = false,
    val reachedMinScale: Boolean = false,
)

/** Complete multi-page A4 pagination output paired with its resolved [BontokDensityConfig]. */
data class BontokLayoutResult(
    val densityConfig: BontokDensityConfig,
    val pages: List<BontokPageSlice>,
)

private data class PageBudgets(
    val theadHeightPx: Double,
    val tfootHeightPx: Double,
    val singleLineRowHeightPx: Double,
    val regularBodyBudgetPx: Double,
    val lastBodyBudgetPx: Double,
)

/**
 * Pure-Kotlin 1:1 port of web `bontokPagination.ts`:
 * handles density resolution, binary-searched auto-scaling (`9px..14px`) for explicit
 * lines-per-page budgets, vertical padding breathing passes, and multi-page A4 slicing.
 */
object BontokPagination {

    private const val A4_TABLE_WIDTH_PX = 716.0
    private const val REGULAR_PAGE_TABLE_AREA_PX = 835.0
    private const val LAST_PAGE_SIGNATURES_TABLE_AREA_PX = 737.0
    private const val AUTO_SCALE_MIN_FONT_PX = 9.0
    private const val AUTO_SCALE_MAX_FONT_PX = 14.0
    private const val MAX_AUTO_CELL_PADDING_Y = 36.0

    private val TRAILING_ZERO_DECIMALS_REGEX = Regex("""\.?0+$""")

    private val COMPACT_CONFIG = BontokDensityConfig(
        density = BontokDensity.COMPACT,
        maxVisualLinesPerPage = 25,
        defaultRowsPerPage = 24,
        fontSizePx = 12.0,
        lineHeightPx = 15.0,
        cellPaddingX = 12.0,
        cellPaddingY = 4.0,
        charWidthPx = 7.6,
    )

    private val STANDARD_CONFIG = BontokDensityConfig(
        density = BontokDensity.STANDARD,
        maxVisualLinesPerPage = 21,
        defaultRowsPerPage = 20,
        fontSizePx = 12.0,
        lineHeightPx = 16.5,
        cellPaddingX = 16.0,
        cellPaddingY = 8.0,
        charWidthPx = 7.6,
    )

    private val RELAXED_CONFIG = BontokDensityConfig(
        density = BontokDensity.RELAXED,
        maxVisualLinesPerPage = 16,
        defaultRowsPerPage = 15,
        fontSizePx = 14.0,
        lineHeightPx = 19.25,
        cellPaddingX = 20.0,
        cellPaddingY = 12.0,
        charWidthPx = 8.9,
    )

    private val SPACIOUS_CONFIG = RELAXED_CONFIG.copy(density = BontokDensity.SPACIOUS)

    private val DENSITY_CONFIG_MAP: Map<BontokDensity, BontokDensityConfig> = mapOf(
        BontokDensity.COMPACT to COMPACT_CONFIG,
        BontokDensity.STANDARD to STANDARD_CONFIG,
        BontokDensity.RELAXED to RELAXED_CONFIG,
        BontokDensity.SPACIOUS to SPACIOUS_CONFIG,
    )

    private fun roundToStep(value: Double, step: Double): Double = round(value / step) * step

    private fun buildScaledDensityConfig(
        rawT: Double,
        reachedMinScale: Boolean = false,
    ): BontokDensityConfig {
        val t = rawT.coerceIn(0.0, 1.0)
        val fontSizePx = roundToStep(
            AUTO_SCALE_MIN_FONT_PX + t * (AUTO_SCALE_MAX_FONT_PX - AUTO_SCALE_MIN_FONT_PX),
            0.25,
        )
        val lineHeightRatio = 1.22 + t * (1.375 - 1.22)
        val lineHeightPx = roundToStep(fontSizePx * lineHeightRatio, 0.25)
        val cellPaddingX = roundToStep(6.0 + t * (20.0 - 6.0), 1.0)
        val cellPaddingY = roundToStep(2.0 + t * (12.0 - 2.0), 1.0)
        val charWidthPx = round(fontSizePx * 0.635 * 100.0) / 100.0
        val density = when {
            t < 0.35 -> BontokDensity.COMPACT
            t < 0.75 -> BontokDensity.STANDARD
            else -> BontokDensity.RELAXED
        }
        val base = DENSITY_CONFIG_MAP[density] ?: STANDARD_CONFIG
        return base.copy(
            density = density,
            fontSizePx = fontSizePx,
            lineHeightPx = lineHeightPx,
            cellPaddingX = cellPaddingX,
            cellPaddingY = cellPaddingY,
            charWidthPx = charWidthPx,
            isAutoScaled = true,
            reachedMinScale = reachedMinScale,
        )
    }

    /** Resolves concrete visual config for preset densities and row-count-based auto mode. */
    fun resolveDensityConfig(
        density: BontokDensity,
        rowCount: Int,
    ): BontokDensityConfig {
        if (density != BontokDensity.AUTO) {
            return DENSITY_CONFIG_MAP[density] ?: STANDARD_CONFIG
        }
        return when {
            rowCount > 22 -> COMPACT_CONFIG
            rowCount > 14 -> STANDARD_CONFIG
            else -> RELAXED_CONFIG
        }
    }

    private fun estimateWrappedLineCount(
        text: String,
        colWidthPx: Double,
        densityConfig: BontokDensityConfig,
    ): Int {
        val innerWidthPx = max(20.0, colWidthPx - densityConfig.cellPaddingX)
        val charsPerLine = max(1, floor(innerWidthPx / densityConfig.charWidthPx).toInt())

        var lines = 0
        for (segment in text.split('\n')) {
            val trimmed = segment.trim()
            lines += if (trimmed.isEmpty()) {
                1
            } else {
                max(1, ceil(trimmed.length.toDouble() / charsPerLine).toInt())
            }
        }
        return max(1, lines)
    }

    private fun estimateHeaderHeightPx(
        visibleCols: List<BontokColumn>?,
        colWidths: List<Double>?,
        densityConfig: BontokDensityConfig,
    ): Double {
        var maxHeaderLines = 1
        if (!visibleCols.isNullOrEmpty() && !colWidths.isNullOrEmpty()) {
            for (i in visibleCols.indices) {
                val col = visibleCols[i]
                val colWidthPx = (A4_TABLE_WIDTH_PX * (colWidths.getOrNull(i) ?: 10.0)) / 100.0
                val lines = estimateWrappedLineCount(col.label, colWidthPx, densityConfig)
                if (lines > maxHeaderLines) {
                    maxHeaderLines = lines
                }
            }
        }
        return maxHeaderLines * densityConfig.lineHeightPx + densityConfig.cellPaddingY + 2.0
    }

    private fun estimateRowHeightPx(
        row: BontokRow,
        visibleCols: List<BontokColumn>?,
        colWidths: List<Double>?,
        densityConfig: BontokDensityConfig,
    ): Double {
        var maxVisualLines = 1
        if (!visibleCols.isNullOrEmpty() && !colWidths.isNullOrEmpty()) {
            for (i in visibleCols.indices) {
                val col = visibleCols[i]
                if (col.key == "sl") continue
                val value = row.values[col.key]
                if (value.isNullOrEmpty()) continue
                val colWidthPx = (A4_TABLE_WIDTH_PX * (colWidths.getOrNull(i) ?: 10.0)) / 100.0
                val lines = estimateWrappedLineCount(value, colWidthPx, densityConfig)
                if (lines > maxVisualLines) {
                    maxVisualLines = lines
                }
            }
        } else {
            val keys = row.values.keys
            val fallbackWidthPx = A4_TABLE_WIDTH_PX / max(1, keys.size)
            for (key in keys) {
                val value = row.values[key]
                if (value.isNullOrEmpty()) continue
                val lines = estimateWrappedLineCount(value, fallbackWidthPx, densityConfig)
                if (lines > maxVisualLines) {
                    maxVisualLines = lines
                }
            }
        }
        return maxVisualLines * densityConfig.lineHeightPx + densityConfig.cellPaddingY + 1.0
    }

    private fun computePageBudgets(
        visibleCols: List<BontokColumn>?,
        colWidths: List<Double>?,
        densityConfig: BontokDensityConfig,
        printOptions: BontokPrintOptions,
    ): PageBudgets {
        val hasSignatures = printOptions.showSurveyorSign ||
            printOptions.showClientSign ||
            printOptions.showSealBox
        val hasAreaCol = visibleCols == null ||
            visibleCols.any { it.key == "totalArea" || it.key == "shareArea" }
        val showTotalRow = printOptions.showTotalRow && hasAreaCol

        val theadHeightPx = estimateHeaderHeightPx(visibleCols, colWidths, densityConfig)
        val tfootHeightPx = if (showTotalRow) {
            ceil(densityConfig.lineHeightPx * 1.2) + densityConfig.cellPaddingY + 2.0
        } else {
            0.0
        }
        val singleLineRowHeightPx = densityConfig.lineHeightPx + densityConfig.cellPaddingY + 1.0

        val regularBodyBudgetPx = max(
            singleLineRowHeightPx,
            REGULAR_PAGE_TABLE_AREA_PX - theadHeightPx,
        )
        val lastPageArea = if (hasSignatures) {
            LAST_PAGE_SIGNATURES_TABLE_AREA_PX
        } else {
            REGULAR_PAGE_TABLE_AREA_PX
        }
        val lastBodyBudgetPx = max(
            singleLineRowHeightPx,
            lastPageArea - theadHeightPx - tfootHeightPx,
        )

        return PageBudgets(
            theadHeightPx = theadHeightPx,
            tfootHeightPx = tfootHeightPx,
            singleLineRowHeightPx = singleLineRowHeightPx,
            regularBodyBudgetPx = regularBodyBudgetPx,
            lastBodyBudgetPx = lastBodyBudgetPx,
        )
    }

    /**
     * Resolves effective visual config, running binary-searched auto-scaling (`9px..14px`) when
     * explicit `pageBreakAfterRow` + `AUTO` density is active.
     */
    fun resolveEffectiveDensityConfig(
        rows: List<BontokRow>,
        printOptions: BontokPrintOptions,
        visibleCols: List<BontokColumn>? = null,
    ): BontokDensityConfig {
        val explicitRowsPerPage = printOptions.pageBreakAfterRow?.takeIf { it >= 1 }
            ?: return resolveDensityConfig(printOptions.density, rows.size)

        val colWidths = visibleCols?.takeIf { it.isNotEmpty() }
            ?.let { BontokAreaCalculator.computeColumnWidths(it) }
        val fillBlank = printOptions.fillBlankRows

        fun fitsConfig(cfg: BontokDensityConfig): Boolean {
            val budgets = computePageBudgets(visibleCols, colWidths, cfg, printOptions)
            if (rows.isEmpty()) {
                return explicitRowsPerPage * budgets.singleLineRowHeightPx <= budgets.lastBodyBudgetPx
            }
            if (rows.size <= explicitRowsPerPage) {
                var totalHeight = rows.sumOf { estimateRowHeightPx(it, visibleCols, colWidths, cfg) }
                if (fillBlank) {
                    totalHeight += (explicitRowsPerPage - rows.size) * budgets.singleLineRowHeightPx
                }
                return totalHeight <= budgets.lastBodyBudgetPx
            }

            val sliceCount = (rows.size + explicitRowsPerPage - 1) / explicitRowsPerPage
            for (i in 0 until sliceCount) {
                val start = i * explicitRowsPerPage
                val end = min(rows.size, start + explicitRowsPerPage)
                var sliceHeight = 0.0
                for (j in start until end) {
                    sliceHeight += estimateRowHeightPx(rows[j], visibleCols, colWidths, cfg)
                }
                val budget = if (i == sliceCount - 1) {
                    budgets.lastBodyBudgetPx
                } else {
                    budgets.regularBodyBudgetPx
                }
                if (sliceHeight > budget) {
                    return false
                }
            }
            return true
        }

        fun expandVerticalPadding(cfg: BontokDensityConfig): BontokDensityConfig {
            var padLo = cfg.cellPaddingY.toInt()
            var padHi = MAX_AUTO_CELL_PADDING_Y.toInt()
            if (padHi <= padLo) return cfg
            while (padLo < padHi) {
                val padMid = (padLo + padHi + 1) / 2
                if (fitsConfig(cfg.copy(cellPaddingY = padMid.toDouble()))) {
                    padLo = padMid
                } else {
                    padHi = padMid - 1
                }
            }
            return cfg.copy(cellPaddingY = padLo.toDouble())
        }

        if (printOptions.density != BontokDensity.AUTO) {
            val baseConfig = resolveDensityConfig(printOptions.density, rows.size)
            return if (fitsConfig(baseConfig)) expandVerticalPadding(baseConfig) else baseConfig
        }

        fun fitsAtScale(t: Double): Boolean = fitsConfig(buildScaledDensityConfig(t))

        var bestConfig: BontokDensityConfig = when {
            fitsAtScale(1.0) -> buildScaledDensityConfig(1.0, reachedMinScale = false)
            !fitsAtScale(0.0) -> return buildScaledDensityConfig(0.0, reachedMinScale = true)
            else -> {
                var lo = 0.0
                var hi = 1.0
                repeat(14) {
                    val mid = (lo + hi) / 2.0
                    if (fitsAtScale(mid)) {
                        lo = mid
                    } else {
                        hi = mid
                    }
                }
                buildScaledDensityConfig(lo, reachedMinScale = false)
            }
        }

        val minLineHeightPx = bestConfig.lineHeightPx
        val maxLineHeightPx = roundToStep(bestConfig.fontSizePx * 1.375, 0.25)
        val lineHeightSteps = round((maxLineHeightPx - minLineHeightPx) / 0.25).toInt()
        if (lineHeightSteps > 0) {
            var sLo = 0
            var sHi = lineHeightSteps
            while (sLo < sHi) {
                val sMid = (sLo + sHi + 1) / 2
                val candidateLineHeight = roundToStep(minLineHeightPx + sMid * 0.25, 0.25)
                if (fitsConfig(bestConfig.copy(lineHeightPx = candidateLineHeight))) {
                    sLo = sMid
                } else {
                    sHi = sMid - 1
                }
            }
            bestConfig = bestConfig.copy(
                lineHeightPx = roundToStep(minLineHeightPx + sLo * 0.25, 0.25),
            )
        }

        return expandVerticalPadding(bestConfig)
    }

    private fun paginateWithDensityConfig(
        rows: List<BontokRow>,
        printOptions: BontokPrintOptions,
        visibleCols: List<BontokColumn>?,
        densityConfig: BontokDensityConfig,
    ): List<BontokPageSlice> {
        val fillBlank = printOptions.fillBlankRows
        val colWidths = visibleCols?.takeIf { it.isNotEmpty() }
            ?.let { BontokAreaCalculator.computeColumnWidths(it) }
        val budgets = computePageBudgets(visibleCols, colWidths, densityConfig, printOptions)
        val explicitRowsPerPage = printOptions.pageBreakAfterRow?.takeIf { it >= 1 }

        val chunks = mutableListOf<List<BontokRow>>()
        if (rows.isEmpty()) {
            chunks.add(emptyList())
        } else {
            var cursor = 0
            while (cursor < rows.size) {
                var usedHeightPx = 0.0
                val pageBatch = mutableListOf<BontokRow>()
                while (cursor < rows.size) {
                    val rowHeightPx = estimateRowHeightPx(rows[cursor], visibleCols, colWidths, densityConfig)
                    val isPotentiallyLast = cursor == rows.lastIndex
                    val pageBudgetPx = if (isPotentiallyLast) {
                        budgets.lastBodyBudgetPx
                    } else {
                        budgets.regularBodyBudgetPx
                    }

                    val exceedsExplicitLimit = explicitRowsPerPage != null && pageBatch.size >= explicitRowsPerPage
                    val exceedsHeightBudget = usedHeightPx + rowHeightPx > pageBudgetPx

                    if (pageBatch.isNotEmpty() && (exceedsExplicitLimit || exceedsHeightBudget)) {
                        break
                    }

                    pageBatch.add(rows[cursor])
                    usedHeightPx += rowHeightPx
                    cursor += 1
                }
                chunks.add(pageBatch)
            }
        }

        val totalPages = chunks.size
        var runningSerial = 1

        return chunks.mapIndexed { pageIndex, pageRows ->
            val startSerial = runningSerial
            runningSerial += pageRows.size
            val isLastPage = pageIndex == totalPages - 1

            var blankRowCount = 0
            if (fillBlank && isLastPage) {
                val usedHeightPx = pageRows.sumOf {
                    estimateRowHeightPx(it, visibleCols, colWidths, densityConfig)
                }
                val remainingPx = max(0.0, budgets.lastBodyBudgetPx - usedHeightPx)
                val maxBlankByHeight = floor(remainingPx / budgets.singleLineRowHeightPx).toInt()
                blankRowCount = if (explicitRowsPerPage != null) {
                    min(maxBlankByHeight, max(0, explicitRowsPerPage - pageRows.size))
                } else {
                    maxBlankByHeight
                }
            }

            BontokPageSlice(
                pageIndex = pageIndex,
                totalPages = totalPages,
                rows = pageRows,
                startSerial = startSerial,
                blankRowCount = blankRowCount,
                isLastPage = isLastPage,
            )
        }
    }

    /** Computes resolved density config and A4 page slices for [rows] under [printOptions]. */
    fun computeLayout(
        rows: List<BontokRow>,
        printOptions: BontokPrintOptions,
        visibleCols: List<BontokColumn>? = null,
    ): BontokLayoutResult {
        val densityConfig = resolveEffectiveDensityConfig(rows, printOptions, visibleCols)
        val pages = paginateWithDensityConfig(rows, printOptions, visibleCols, densityConfig)
        return BontokLayoutResult(densityConfig = densityConfig, pages = pages)
    }

    /** Formats a font size in px into compact Bengali text (e.g. `১১.২৫`). */
    fun formatFontSizeBn(fontSizePx: Double): String {
        val rounded = round(fontSizePx * 100.0) / 100.0
        val clean = String.format(Locale.ROOT, "%.2f", rounded)
            .replace(TRAILING_ZERO_DECIMALS_REGEX, "")
        return BontokAreaCalculator.formatBengaliDigits(clean)
    }
}
