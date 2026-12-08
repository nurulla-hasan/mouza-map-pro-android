package com.mouzamappro.feature.calculation.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.common.BengaliNumberFormatter
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Button
import com.mouzamappro.core.designsystem.ui.ButtonSize
import com.mouzamappro.core.designsystem.ui.ButtonVariant
import com.mouzamappro.core.designsystem.ui.Card
import com.mouzamappro.core.designsystem.ui.CardSize
import com.mouzamappro.core.designsystem.ui.CardVariant
import com.mouzamappro.core.designsystem.ui.Sheet
import com.mouzamappro.feature.calculation.domain.CalculationGeometryHelper
import com.mouzamappro.feature.calculation.domain.CalculationRecord
import com.mouzamappro.feature.calculation.domain.PlotRecord

private val BlueprintPreviewHeight = 192.dp
private val HairlineBorderWidth = 1.dp
private val PolygonStrokeWidth = 2.dp
private val PolygonVertexRadius = 3.dp

private data class CachedPolygonShape(
    val path: Path,
    val fillColor: Color,
    val strokeColor: Color,
    val vertices: List<Offset>,
)

/**
 * IME-safe Design System v2 bottom sheet showing calculation summary metadata,
 * a native Compose polygon blueprint preview, plots breakdown table,
 * and Wave 2/3 & share action hooks.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculationDetailSheet(
    calculation: CalculationRecord,
    isLoadingDetail: Boolean,
    onDismiss: () -> Unit,
    onOpenInMap: (CalculationRecord) -> Unit,
    onCreateNakshaSheet: (CalculationRecord) -> Unit,
    onShare: (CalculationRecord) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val accentPalette = remember(colors.primary, colors.blueprint, colors.clay, colors.plum) {
        listOf(
            colors.primary,
            colors.blueprint,
            colors.clay,
            colors.plum,
        )
    }

    Sheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        title = calculation.name,
        description = calculation.mapName?.takeIf { it.isNotBlank() },
    ) {
        if (isLoadingDetail) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MmpRadius.shapeFull),
                color = colors.primary,
                trackColor = colors.secondary,
            )
        }

        Card(
            variant = CardVariant.Muted,
            size = CardSize.Sm,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (calculation.isShared) {
                DetailSummaryRow(
                    label = "শেয়ার করেছেন",
                    value = calculation.sharedBy?.name?.takeIf { it.isNotBlank() }
                        ?: "অজানা ব্যবহারকারী",
                )
                HorizontalDivider(color = colors.border.copy(alpha = 0.6f))
            }

            DetailSummaryRow(
                label = "ম্যাপ ফাইল",
                value = calculation.mapName?.takeIf { it.isNotBlank() } ?: "নির্ধারিত নয়",
            )
            HorizontalDivider(color = colors.border.copy(alpha = 0.6f))

            DetailSummaryRow(
                label = "ব্যবহৃত স্কেল",
                value = CalculationGeometryHelper.formatScaleLabel(
                    scaleType = calculation.scaleType,
                    scalePxPerUnit = calculation.scalePxPerUnit,
                ),
            )
            HorizontalDivider(color = colors.border.copy(alpha = 0.6f))

            DetailSummaryRow(
                label = "মোট জমি",
                value = "${formatAreaBn(calculation.totalShotok)} শতক · ${formatAreaBn(calculation.totalKatha)} কাঠা",
            )
            HorizontalDivider(color = colors.border.copy(alpha = 0.6f))

            DetailSummaryRow(
                label = "সর্বশেষ আপডেট",
                value = formatTimestampBn(calculation.updatedAt),
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
        ) {
            Text(
                text = "নকশা প্রিভিউ",
                style = typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.foreground,
            )
            PolygonBlueprintPreview(
                plots = calculation.plots,
                accentPalette = accentPalette,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
        ) {
            Text(
                text = "দাগভিত্তিক হিসাব (${BengaliNumberFormatter.formatInteger(calculation.plots.size)}টি)",
                style = typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.foreground,
            )

            if (calculation.plots.isEmpty()) {
                Card(
                    variant = CardVariant.Outlined,
                    size = CardSize.Sm,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "কোনো দাগের তথ্য পাওয়া যায়নি",
                        style = typography.bodyMedium,
                        color = colors.mutedForeground,
                    )
                }
            } else {
                PlotsBreakdownTable(
                    plots = calculation.plots,
                    accentPalette = accentPalette,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = MmpSpacing.xs),
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                Button(
                    text = "ম্যাপে খুলুন",
                    onClick = { onOpenInMap(calculation) },
                    variant = ButtonVariant.Default,
                    size = ButtonSize.Default,
                    leadingIcon = MmpIcons.MapPinned,
                    modifier = Modifier.weight(1f),
                )
                Button(
                    text = "নকশা শিট তৈরি করুন",
                    onClick = { onCreateNakshaSheet(calculation) },
                    variant = ButtonVariant.Outline,
                    size = ButtonSize.Default,
                    leadingIcon = MmpIcons.FileText,
                    modifier = Modifier.weight(1f),
                )
            }

            if (!calculation.isShared && calculation.serverId != null) {
                Button(
                    text = "শেয়ার",
                    onClick = { onShare(calculation) },
                    variant = ButtonVariant.Secondary,
                    size = ButtonSize.Default,
                    leadingIcon = Icons.Outlined.Share,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun DetailSummaryRow(
    label: String,
    value: String,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = MmpSpacing.xs),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = typography.labelMedium,
            color = colors.mutedForeground,
        )
        Text(
            text = value,
            style = typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = colors.foreground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.End,
            modifier = Modifier
                .weight(1f)
                .padding(start = MmpSpacing.md),
        )
    }
}

@Composable
private fun PolygonBlueprintPreview(
    plots: List<PlotRecord>,
    accentPalette: List<Color>,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val hasValidPolygons = remember(plots) {
        CalculationGeometryHelper.buildNormalizedPolygons(
            plots = plots,
            width = 100.0,
            height = 100.0,
        ).isNotEmpty()
    }

    Surface(
        modifier = modifier.height(BlueprintPreviewHeight),
        shape = MmpRadius.shapeMd,
        color = colors.secondary,
        border = BorderStroke(HairlineBorderWidth, colors.border),
    ) {
        if (!hasValidPolygons) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "পলিগন প্রিভিউ উপলব্ধ নয়",
                    style = typography.bodyMedium,
                    color = colors.mutedForeground,
                )
            }
        } else {
            val gridColor = colors.border.copy(alpha = 0.25f)
            val latestPlots by rememberUpdatedState(plots)
            val latestPalette by rememberUpdatedState(accentPalette)
            val latestGridColor by rememberUpdatedState(gridColor)
            val previewDescription = remember(plots) {
                "${BengaliNumberFormatter.formatInteger(plots.size)}টি দাগের নকশা পলিগন প্রিভিউ"
            }

            Spacer(
                modifier = Modifier
                    .fillMaxSize()
                    .semantics { contentDescription = previewDescription }
                    .drawWithCache {
                        val activePlots = latestPlots
                        val activePalette = latestPalette
                        val activeGridColor = latestGridColor
                        val gridStep = MmpSpacing.xl.toPx()
                        val paddingPx = MmpSpacing.lg.toPx()
                        val strokeWidthPx = PolygonStrokeWidth.toPx()
                        val vertexRadiusPx = PolygonVertexRadius.toPx()
                        val strokeStyle = Stroke(
                            width = strokeWidthPx,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                        )
                        val shapes = CalculationGeometryHelper.buildNormalizedPolygons(
                            plots = activePlots,
                            width = size.width.toDouble(),
                            height = size.height.toDouble(),
                            padding = paddingPx.toDouble(),
                        )
                        val cachedShapes = shapes.mapNotNull { shape ->
                            if (shape.points.size < 3) return@mapNotNull null
                            val strokeColor = activePalette[shape.accentPaletteIndex % activePalette.size]
                            val path = Path().apply {
                                val first = shape.points.first()
                                moveTo(first.x.toFloat(), first.y.toFloat())
                                for (i in 1 until shape.points.size) {
                                    val pt = shape.points[i]
                                    lineTo(pt.x.toFloat(), pt.y.toFloat())
                                }
                                close()
                            }
                            CachedPolygonShape(
                                path = path,
                                fillColor = strokeColor.copy(alpha = 0.16f),
                                strokeColor = strokeColor,
                                vertices = shape.points.map { Offset(it.x.toFloat(), it.y.toFloat()) },
                            )
                        }

                        onDrawBehind {
                            var x = gridStep
                            while (x < size.width) {
                                drawLine(
                                    color = activeGridColor,
                                    start = Offset(x, 0f),
                                    end = Offset(x, size.height),
                                    strokeWidth = 1f,
                                )
                                x += gridStep
                            }
                            var y = gridStep
                            while (y < size.height) {
                                drawLine(
                                    color = activeGridColor,
                                    start = Offset(0f, y),
                                    end = Offset(size.width, y),
                                    strokeWidth = 1f,
                                )
                                y += gridStep
                            }

                            for (item in cachedShapes) {
                                drawPath(path = item.path, color = item.fillColor)
                                drawPath(path = item.path, color = item.strokeColor, style = strokeStyle)
                                for (vertex in item.vertices) {
                                    drawCircle(
                                        color = item.strokeColor,
                                        radius = vertexRadiusPx,
                                        center = vertex,
                                    )
                                }
                            }
                        }
                    },
            )
        }
    }
}

@Composable
private fun PlotsBreakdownTable(
    plots: List<PlotRecord>,
    accentPalette: List<Color>,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    Surface(
        modifier = modifier,
        shape = MmpRadius.shapeMd,
        color = colors.card,
        border = BorderStroke(HairlineBorderWidth, colors.border),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.secondary.copy(alpha = 0.7f))
                    .padding(horizontal = MmpSpacing.sm, vertical = MmpSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "দাগ নং",
                    style = typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.mutedForeground,
                    modifier = Modifier.weight(1.3f),
                )
                TableHeaderCell("শতক", Modifier.weight(1f))
                TableHeaderCell("কাঠা", Modifier.weight(0.95f))
                TableHeaderCell("বর্গলিংক", Modifier.weight(1.1f))
                TableHeaderCell("কোণ", Modifier.weight(0.65f))
            }

            plots.forEachIndexed { index, plot ->
                HorizontalDivider(color = colors.border.copy(alpha = 0.65f))
                val dotColor = accentPalette[index % accentPalette.size]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = MmpSpacing.sm, vertical = MmpSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier.weight(1.3f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(MmpSpacing.sm)
                                .clip(CircleShape)
                                .background(dotColor),
                        )
                        Text(
                            text = BengaliNumberFormatter.toBengaliDigits(plot.plotNumber),
                            style = typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.foreground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    TableValueCell(
                        text = BengaliNumberFormatter.formatDecimal(plot.areaShotok, maxDecimals = 2),
                        modifier = Modifier.weight(1f),
                    )
                    TableValueCell(
                        text = BengaliNumberFormatter.formatDecimal(plot.areaKatha, maxDecimals = 2),
                        modifier = Modifier.weight(0.95f),
                    )
                    TableValueCell(
                        text = BengaliNumberFormatter.formatDecimal(plot.areaSqLink, maxDecimals = 1),
                        modifier = Modifier.weight(1.1f),
                    )
                    TableValueCell(
                        text = BengaliNumberFormatter.formatInteger(plot.points.size),
                        modifier = Modifier.weight(0.65f),
                    )
                }
            }
        }
    }
}

@Composable
private fun TableHeaderCell(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = MmpTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = MmpTheme.colors.mutedForeground,
        textAlign = TextAlign.End,
        maxLines = 1,
        modifier = modifier,
    )
}

@Composable
private fun TableValueCell(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = MmpTheme.typography.monoSmall,
        color = MmpTheme.colors.foreground,
        textAlign = TextAlign.End,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}
