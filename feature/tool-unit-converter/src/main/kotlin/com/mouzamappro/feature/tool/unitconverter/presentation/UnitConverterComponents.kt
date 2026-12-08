package com.mouzamappro.feature.tool.unitconverter.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Button
import com.mouzamappro.core.designsystem.ui.ButtonSize
import com.mouzamappro.core.designsystem.ui.ButtonVariant
import com.mouzamappro.feature.tool.unitconverter.engine.ConverterMode

internal data class UnitKpiMetric(
    val labelBn: String,
    val valueBn: String,
    val unitSuffixBn: String,
    val accentColor: Color,
)

@Composable
internal fun modeAccentColor(mode: ConverterMode): Color {
    val colors = MmpTheme.colors
    return when (mode) {
        ConverterMode.ALL_IN_ONE -> colors.primary
        ConverterMode.PAIR -> colors.blueprint
        ConverterMode.KHATIAN -> colors.clay
        ConverterMode.SURVEYOR -> colors.plum
    }
}

@Composable
internal fun UnitKpiGrid(
    metrics: List<UnitKpiMetric>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
    ) {
        metrics.chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                rowItems.forEach { metric ->
                    UnitKpiCard(
                        metric = metric,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun UnitKpiCard(
    metric: UnitKpiMetric,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    Surface(
        modifier = modifier,
        shape = MmpRadius.shapeMd,
        color = colors.card,
        border = BorderStroke(1.dp, metric.accentColor.copy(alpha = 0.28f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MmpSpacing.sm, vertical = MmpSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = metric.labelBn,
                style = typography.labelMedium,
                color = colors.mutedForeground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = metric.valueBn,
                style = typography.titleLarge.merge(typography.monoValue),
                color = metric.accentColor,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = metric.unitSuffixBn,
                style = typography.labelMedium,
                color = colors.mutedForeground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
internal fun UnitReportActionRow(
    copyLabelBn: String,
    shareLabelBn: String,
    onCopyClick: () -> Unit,
    onShareClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Button(
            text = copyLabelBn,
            onClick = onCopyClick,
            variant = ButtonVariant.Outline,
            size = ButtonSize.Sm,
            leadingIcon = Icons.Outlined.ContentCopy,
            modifier = Modifier.weight(1f),
        )
        Button(
            text = shareLabelBn,
            onClick = onShareClick,
            variant = ButtonVariant.Secondary,
            size = ButtonSize.Sm,
            leadingIcon = Icons.Outlined.Share,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
internal fun CompactPillChip(
    label: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = MmpRadius.shapeSm,
            color = if (selected) accentColor.copy(alpha = 0.14f) else colors.card,
            border = BorderStroke(
                width = 1.dp,
                color = if (selected) accentColor else colors.border,
            ),
        ) {
            Text(
                text = label,
                style = typography.labelMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) accentColor else colors.foreground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            )
        }
    }
}

@Composable
internal fun CompactCopyIconButton(
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = MmpTheme.colors.mutedForeground,
) {
    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = MmpRadius.shapeSm,
            color = MmpTheme.colors.muted.copy(alpha = 0.55f),
        ) {
            Icon(
                imageVector = Icons.Outlined.ContentCopy,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier
                    .padding(6.dp)
                    .size(16.dp),
            )
        }
    }
}
