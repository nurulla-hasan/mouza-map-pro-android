package com.mouzamappro.feature.tool.bontok.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Button
import com.mouzamappro.core.designsystem.ui.ButtonSize
import com.mouzamappro.core.designsystem.ui.ButtonVariant
import com.mouzamappro.feature.tool.bontok.engine.BontokAreaCalculator
import com.mouzamappro.feature.tool.bontok.engine.BontokColumn
import com.mouzamappro.feature.tool.bontok.engine.BontokConstants
import com.mouzamappro.feature.tool.bontok.engine.BontokPageSlice
import com.mouzamappro.feature.tool.bontok.engine.BontokPagination
import com.mouzamappro.feature.tool.bontok.engine.BontokRow
import com.mouzamappro.feature.tool.bontok.engine.BontokSheetSnapshot

internal val BONTOK_PAPER_WIDTH: Dp = 680.dp
internal val BONTOK_PAPER_MIN_HEIGHT: Dp = 962.dp // ISO A4 portrait (680 * 1.4142)

/** Multi-page A4 Chitha preview & interactive Canva paper stack rendered with fixed `sheet*` tokens. */
@Composable
internal fun PaperChithaSheet(
    snapshot: BontokSheetSnapshot,
    displayTotalArea: String,
    displayShareArea: String,
    modifier: Modifier = Modifier,
    selectedRowId: String? = null,
    onHeaderClick: (() -> Unit)? = null,
    onColumnHeaderClick: (() -> Unit)? = null,
    onRowClick: ((String) -> Unit)? = null,
    onBlankRowClick: (() -> Unit)? = null,
    onFooterClick: (() -> Unit)? = null,
    onAddFirstRow: (() -> Unit)? = null,
    onLoadSample: (() -> Unit)? = null,
) {
    val visibleCols = remember(snapshot.columns) {
        snapshot.columns.filter { it.visible }.ifEmpty { BontokConstants.DEFAULT_BONTOK_COLUMNS }
    }
    val colWidths = remember(visibleCols) {
        val normalized = BontokAreaCalculator.computeColumnWidths(visibleCols)
        val innerWidth = BONTOK_PAPER_WIDTH - 24.dp
        normalized.map { pct -> innerWidth * (pct.toFloat() / 100f) }
    }
    val layout = remember(snapshot.rows, snapshot.printOptions, visibleCols) {
        BontokPagination.computeLayout(snapshot.rows, snapshot.printOptions, visibleCols)
    }

    val fontSp = (layout.densityConfig.fontSizePx * 0.94).coerceIn(8.5, 14.0).sp
    val cellPadV = ((layout.densityConfig.cellPaddingY / 2.0) * 0.85).coerceIn(1.5, 14.0).dp

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        layout.pages.forEach { page ->
            PaperA4PageSurface(
                snapshot = snapshot,
                page = page,
                reachedMinScale = layout.densityConfig.reachedMinScale,
                visibleCols = visibleCols,
                colWidths = colWidths,
                cellPadV = cellPadV,
                fontSp = fontSp,
                displayTotalArea = displayTotalArea,
                displayShareArea = displayShareArea,
                selectedRowId = selectedRowId,
                onHeaderClick = onHeaderClick,
                onColumnHeaderClick = onColumnHeaderClick,
                onRowClick = onRowClick,
                onBlankRowClick = onBlankRowClick,
                onFooterClick = onFooterClick,
                onAddFirstRow = onAddFirstRow,
                onLoadSample = onLoadSample,
            )
        }
    }
}

@Composable
private fun PaperA4PageSurface(
    snapshot: BontokSheetSnapshot,
    page: BontokPageSlice,
    reachedMinScale: Boolean,
    visibleCols: List<BontokColumn>,
    colWidths: List<Dp>,
    cellPadV: Dp,
    fontSp: TextUnit,
    displayTotalArea: String,
    displayShareArea: String,
    selectedRowId: String?,
    onHeaderClick: (() -> Unit)?,
    onColumnHeaderClick: (() -> Unit)?,
    onRowClick: ((String) -> Unit)?,
    onBlankRowClick: (() -> Unit)?,
    onFooterClick: (() -> Unit)?,
    onAddFirstRow: (() -> Unit)?,
    onLoadSample: (() -> Unit)?,
) {
    val colors = MmpTheme.colors
    val meta = snapshot.metadata
    val fillPageHeight = !reachedMinScale && (page.rows.size + page.blankRowCount) in 1..30

    Surface(
        modifier = Modifier
            .width(BONTOK_PAPER_WIDTH)
            .then(
                if (fillPageHeight) {
                    Modifier.height(BONTOK_PAPER_MIN_HEIGHT)
                } else {
                    Modifier.heightIn(min = BONTOK_PAPER_MIN_HEIGHT)
                },
            ),
        shape = MmpRadius.shapeSm,
        color = colors.sheetPaper,
        contentColor = colors.sheetInk,
        border = BorderStroke(1.5.dp, colors.sheetBorderStrong),
        shadowElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (fillPageHeight) {
                        Modifier.height(BONTOK_PAPER_MIN_HEIGHT)
                    } else {
                        Modifier.heightIn(min = BONTOK_PAPER_MIN_HEIGHT)
                    },
                )
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (fillPageHeight) Modifier.weight(1f) else Modifier),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MmpRadius.shapeSm)
                        .then(
                            if (onHeaderClick != null) {
                                Modifier.clickable(role = Role.Button, onClick = onHeaderClick)
                            } else {
                                Modifier
                            },
                        ),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "মৌজা ম্যাপ প্রো | বণ্টক ও চিঠা বিবরণী",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.sheetAccent,
                            )
                            Text(
                                text = meta.title.ifBlank { BontokConstants.DEFAULT_BONTOK_METADATA.title },
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.sheetInk,
                            )
                        }

                        Box(
                            modifier = Modifier
                                .background(colors.sheetSurface, MmpRadius.shapeSm)
                                .border(1.dp, colors.sheetBorder, MmpRadius.shapeSm)
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "মোট দাগ: ${BontokAreaCalculator.formatBengaliDigits(snapshot.rows.size)}টি",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.sheetInk,
                                )
                                Text(
                                    text = meta.surveyDate.ifBlank { "A4 চিঠা শিট" },
                                    fontSize = 10.sp,
                                    color = colors.sheetInkMuted,
                                )
                            }
                        }
                    }

                    HorizontalDivider(thickness = 1.5.dp, color = colors.sheetBorderStrong)

                    PaperMetadataGrid(
                        mouza = meta.mouza,
                        jlNo = meta.jlNo,
                        thana = meta.thana,
                        district = meta.district,
                        ownerName = meta.ownerName,
                        tofshil = meta.tofshil,
                        surveyDate = meta.surveyDate,
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (fillPageHeight) Modifier.weight(1f) else Modifier),
                ) {
                    PaperDataTable(
                        visibleCols = visibleCols,
                        colWidths = colWidths,
                        rows = page.rows,
                        startSerial = page.startSerial,
                        blankCount = page.blankRowCount,
                        cellPadV = cellPadV,
                        fontSp = fontSp,
                        fillPageHeight = fillPageHeight,
                        showTotalRow = page.isLastPage && snapshot.printOptions.showTotalRow,
                        displayTotalArea = displayTotalArea,
                        displayShareArea = displayShareArea,
                        selectedRowId = selectedRowId,
                        onColumnHeaderClick = onColumnHeaderClick,
                        onRowClick = onRowClick,
                        onBlankRowClick = onBlankRowClick,
                    )

                    if (page.pageIndex == 0 &&
                        snapshot.rows.isEmpty() &&
                        (onAddFirstRow != null || onLoadSample != null)
                    ) {
                        PaperEmptyCanvasOverlay(
                            onAddFirstRow = onAddFirstRow,
                            onLoadSample = onLoadSample,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(24.dp),
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MmpRadius.shapeSm)
                    .then(
                        if (onFooterClick != null) {
                            Modifier.clickable(role = Role.Button, onClick = onFooterClick)
                        } else {
                            Modifier
                        },
                    ),
            ) {
                PaperSignatureFooter(
                    snapshot = snapshot,
                    pageIndex = page.pageIndex,
                    totalPages = page.totalPages,
                    showSignatures = page.isLastPage,
                )
            }
        }
    }
}

@Composable
private fun PaperEmptyCanvasOverlay(
    onAddFirstRow: (() -> Unit)?,
    onLoadSample: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    Surface(
        modifier = modifier,
        shape = MmpRadius.shapeLg,
        color = colors.card.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, colors.border),
        shadowElevation = 4.dp,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = MmpSpacing.lg, vertical = MmpSpacing.md),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
        ) {
            Text(
                text = "চিঠা শিট এখনো খালি",
                style = typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.foreground,
            )
            Text(
                text = "দাগের সারি যোগ করুন বা নমুনা ডাটা দিয়ে শুরু করুন",
                style = typography.bodyMedium,
                color = colors.mutedForeground,
                textAlign = TextAlign.Center,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs)) {
                if (onAddFirstRow != null) {
                    Button(
                        text = "+ প্রথম সারি যোগ করুন",
                        onClick = onAddFirstRow,
                        variant = ButtonVariant.Default,
                        size = ButtonSize.Sm,
                    )
                }
                if (onLoadSample != null) {
                    Button(
                        text = "নমুনা ডাটা",
                        onClick = onLoadSample,
                        variant = ButtonVariant.Outline,
                        size = ButtonSize.Sm,
                    )
                }
            }
        }
    }
}

@Composable
private fun PaperMetadataGrid(
    mouza: String,
    jlNo: String,
    thana: String,
    district: String,
    ownerName: String,
    tofshil: String,
    surveyDate: String,
) {
    val colors = MmpTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.sheetSurface)
            .border(1.dp, colors.sheetBorder),
    ) {
        Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max)) {
            MetaCell("মৌজা", mouza, Modifier.weight(1f))
            VerticalDivider(color = colors.sheetBorder)
            MetaCell("জে.এল নং", jlNo, Modifier.weight(1f))
            VerticalDivider(color = colors.sheetBorder)
            MetaCell("থানা", thana, Modifier.weight(1f))
            VerticalDivider(color = colors.sheetBorder)
            MetaCell("জেলা", district, Modifier.weight(1f))
        }
        HorizontalDivider(color = colors.sheetBorder)
        Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max)) {
            MetaCell("মালিক / শরিক", ownerName, Modifier.weight(2f))
            VerticalDivider(color = colors.sheetBorder)
            MetaCell("তফসিল", tofshil, Modifier.weight(1f))
            VerticalDivider(color = colors.sheetBorder)
            MetaCell("তারিখ", surveyDate, Modifier.weight(1f))
        }
    }
}

@Composable
private fun MetaCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    Row(
        modifier = modifier
            .fillMaxHeight()
            .padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = "$label:", fontSize = 10.sp, color = colors.sheetInkMuted)
        Text(
            text = value.ifBlank { "..." },
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.sheetInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun PaperDataTable(
    visibleCols: List<BontokColumn>,
    colWidths: List<Dp>,
    rows: List<BontokRow>,
    startSerial: Int,
    blankCount: Int,
    cellPadV: Dp,
    fontSp: TextUnit,
    fillPageHeight: Boolean,
    showTotalRow: Boolean,
    displayTotalArea: String,
    displayShareArea: String,
    selectedRowId: String? = null,
    onColumnHeaderClick: (() -> Unit)? = null,
    onRowClick: ((String) -> Unit)? = null,
    onBlankRowClick: (() -> Unit)? = null,
) {
    val colors = MmpTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (fillPageHeight) Modifier.fillMaxHeight() else Modifier)
            .border(1.2.dp, colors.sheetBorderStrong),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max)
                .background(colors.sheetSurface)
                .then(
                    if (onColumnHeaderClick != null) {
                        Modifier.clickable(role = Role.Button, onClick = onColumnHeaderClick)
                    } else {
                        Modifier
                    },
                ),
        ) {
            visibleCols.forEachIndexed { idx, col ->
                Box(
                    modifier = Modifier
                        .width(colWidths[idx])
                        .fillMaxHeight()
                        .padding(horizontal = 3.dp, vertical = cellPadV),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = col.label,
                        fontSize = fontSp,
                        fontWeight = FontWeight.Bold,
                        color = colors.sheetInk,
                        textAlign = TextAlign.Center,
                    )
                }
                if (idx < visibleCols.lastIndex) {
                    VerticalDivider(color = colors.sheetBorderStrong)
                }
            }
        }
        HorizontalDivider(color = colors.sheetBorderStrong)

        val effectiveRowPadV = if (fillPageHeight) 2.dp else cellPadV

        rows.forEachIndexed { rowIdx, row ->
            val rowLineWeight = if (fillPageHeight) {
                val maxLines = row.values.values
                    .maxOfOrNull { it.count { c -> c == '\n' } + 1 }
                    ?.coerceIn(1, 4)
                    ?: 1
                maxLines * 1.15f + 0.55f
            } else {
                1f
            }
            PaperTableRow(
                serialNo = startSerial + rowIdx,
                visibleCols = visibleCols,
                colWidths = colWidths,
                values = row.values,
                cellPadV = effectiveRowPadV,
                fontSp = fontSp,
                fillHeight = fillPageHeight,
                isSelected = row.id == selectedRowId,
                onClick = onRowClick?.let { callback -> { callback(row.id) } },
                modifier = if (fillPageHeight) Modifier.weight(rowLineWeight) else Modifier,
            )
            HorizontalDivider(color = colors.sheetBorder)
        }

        repeat(blankCount) { idx ->
            PaperTableRow(
                serialNo = startSerial + rows.size + idx,
                visibleCols = visibleCols,
                colWidths = colWidths,
                values = emptyMap(),
                cellPadV = effectiveRowPadV,
                fontSp = fontSp,
                fillHeight = fillPageHeight,
                onClick = onBlankRowClick,
                modifier = if (fillPageHeight) Modifier.weight(1.7f) else Modifier,
            )
            HorizontalDivider(color = colors.sheetBorder)
        }

        val renderTotal = showTotalRow &&
            visibleCols.any { it.key == "totalArea" || it.key == "shareArea" }
        if (renderTotal) {
            val firstAreaIdx = visibleCols.indexOfFirst { it.key == "totalArea" || it.key == "shareArea" }
            val labelSpanWidth = colWidths.take(firstAreaIdx.coerceAtLeast(0)).fold(0.dp) { acc, w -> acc + w }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max)
                    .background(colors.sheetSurface),
            ) {
                if (firstAreaIdx > 0) {
                    Box(
                        modifier = Modifier
                            .width(labelSpanWidth)
                            .fillMaxHeight()
                            .padding(horizontal = 6.dp, vertical = cellPadV),
                        contentAlignment = Alignment.CenterEnd,
                    ) {
                        Text(
                            text = "মোট শতক / সর্বমোট:",
                            fontSize = fontSp,
                            fontWeight = FontWeight.Bold,
                            color = colors.sheetInk,
                        )
                    }
                    VerticalDivider(color = colors.sheetBorderStrong)
                }
                for (idx in firstAreaIdx.coerceAtLeast(0) until visibleCols.size) {
                    val col = visibleCols[idx]
                    val cellText = when (col.key) {
                        "totalArea" -> displayTotalArea
                        "shareArea" -> displayShareArea
                        else -> ""
                    }
                    Box(
                        modifier = Modifier
                            .width(colWidths[idx])
                            .fillMaxHeight()
                            .padding(horizontal = 3.dp, vertical = cellPadV),
                        contentAlignment = Alignment.CenterEnd,
                    ) {
                        Text(
                            text = cellText,
                            fontSize = fontSp,
                            fontWeight = FontWeight.Bold,
                            color = colors.sheetAccent,
                            textAlign = TextAlign.End,
                        )
                    }
                    if (idx < visibleCols.lastIndex) {
                        VerticalDivider(color = colors.sheetBorderStrong)
                    }
                }
            }
        }
    }
}

@Composable
private fun PaperTableRow(
    serialNo: Int,
    visibleCols: List<BontokColumn>,
    colWidths: List<Dp>,
    values: Map<String, String>,
    cellPadV: Dp,
    fontSp: TextUnit,
    modifier: Modifier = Modifier,
    fillHeight: Boolean = false,
    isSelected: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val colors = MmpTheme.colors
    val selectionTint = colors.primary.copy(alpha = 0.12f)
    val selectionStripColor = colors.primary

    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (!fillHeight) Modifier.height(IntrinsicSize.Max) else Modifier)
            .then(
                if (isSelected) {
                    Modifier
                        .background(selectionTint)
                        .drawBehind {
                            drawRect(
                                color = selectionStripColor,
                                size = Size(3.dp.toPx(), size.height),
                            )
                        }
                } else {
                    Modifier
                },
            )
            .then(
                if (onClick != null) {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                },
            ),
    ) {
        visibleCols.forEachIndexed { idx, col ->
            val text = if (col.key == "sl") {
                BontokAreaCalculator.formatBengaliDigits(serialNo)
            } else {
                values[col.key].orEmpty()
            }
            val align = when (col.key) {
                "sl" -> TextAlign.Center
                "totalArea", "shareArea" -> TextAlign.End
                else -> TextAlign.Start
            }
            Box(
                modifier = Modifier
                    .width(colWidths[idx])
                    .fillMaxHeight()
                    .padding(horizontal = 3.dp, vertical = cellPadV),
                contentAlignment = when (col.key) {
                    "sl" -> Alignment.Center
                    "totalArea", "shareArea" -> Alignment.CenterEnd
                    else -> Alignment.CenterStart
                },
            ) {
                Text(
                    text = text.ifEmpty { " " },
                    fontSize = fontSp,
                    lineHeight = (fontSp.value * 1.25f).sp,
                    color = if (col.key == "sl") colors.sheetInkMuted else colors.sheetInk,
                    fontWeight = if (col.key == "sl" || col.key == "totalArea" || col.key == "shareArea") {
                        FontWeight.SemiBold
                    } else {
                        FontWeight.Normal
                    },
                    textAlign = align,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (idx < visibleCols.lastIndex) {
                VerticalDivider(color = colors.sheetBorder)
            }
        }
    }
}
