package com.mouzamappro.feature.tool.inheritance.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Badge
import com.mouzamappro.core.designsystem.ui.BadgeSize
import com.mouzamappro.core.designsystem.ui.BadgeVariant
import com.mouzamappro.core.designsystem.ui.Button
import com.mouzamappro.core.designsystem.ui.ButtonSize
import com.mouzamappro.core.designsystem.ui.ButtonVariant
import com.mouzamappro.core.designsystem.ui.Card
import com.mouzamappro.core.designsystem.ui.CardContent
import com.mouzamappro.core.designsystem.ui.CardDescription
import com.mouzamappro.core.designsystem.ui.CardHeader
import com.mouzamappro.core.designsystem.ui.CardSize
import com.mouzamappro.core.designsystem.ui.CardTitle
import com.mouzamappro.core.designsystem.ui.Separator
import com.mouzamappro.feature.tool.inheritance.engine.CalculationSummary
import com.mouzamappro.feature.tool.inheritance.engine.HeirBadgeTone
import com.mouzamappro.feature.tool.inheritance.engine.HeirShare
import com.mouzamappro.feature.tool.inheritance.engine.InheritanceConstants
import com.mouzamappro.feature.tool.inheritance.engine.InheritanceLandUnitKey
import com.mouzamappro.feature.tool.inheritance.engine.InheritanceNumberFormatter

private data class InheritanceKpiMetric(
    val labelBn: String,
    val valueBn: String,
    val accentColor: Color,
)

/** Results summary section: 2x2 KPI grid, special legal alert, heir share cards, export actions, and notes. */
@Composable
internal fun InheritanceResultsSection(
    summary: CalculationSummary,
    onCopyReport: () -> Unit,
    onShareReport: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val unitDef = InheritanceConstants.INHERITANCE_LAND_UNITS[summary.unit]
        ?: InheritanceConstants.INHERITANCE_LAND_UNITS.getValue(InheritanceLandUnitKey.SHOTOK)

    val kpiMetrics = listOf(
        InheritanceKpiMetric(
            labelBn = "মোট জমি",
            valueBn = "${InheritanceNumberFormatter.formatBnNumber(summary.totalLand)} ${unitDef.labelBn}",
            accentColor = colors.primary,
        ),
        InheritanceKpiMetric(
            labelBn = "বণ্টিত জমি",
            valueBn = "${InheritanceNumberFormatter.formatBnNumber(summary.totalDistributedLand)} ${unitDef.labelBn}",
            accentColor = colors.blueprint,
        ),
        InheritanceKpiMetric(
            labelBn = "মোট শতাংশ",
            valueBn = InheritanceNumberFormatter.formatBnPercent(summary.totalDistributedPercentage),
            accentColor = colors.plum,
        ),
        InheritanceKpiMetric(
            labelBn = "অবশিষ্ট জমি",
            valueBn = "${InheritanceNumberFormatter.formatBnNumber(summary.remainingLand)} ${unitDef.labelBn}",
            accentColor = colors.clay,
        ),
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
    ) {
        InheritanceKpiGrid(metrics = kpiMetrics)

        if (summary.isSpecialApplied && !summary.specialNoteTitleBn.isNullOrBlank()) {
            val alertAccent = if (summary.isSpecialWarning) {
                colors.destructive
            } else {
                modeAccentColor(summary.mode)
            }
            val alertIcon = if (summary.isSpecialWarning) {
                MmpIcons.AlertCircle
            } else {
                Icons.Outlined.Info
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MmpRadius.shapeLg,
                color = alertAccent.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, alertAccent.copy(alpha = 0.35f)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(MmpSpacing.md),
                    verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                    ) {
                        Icon(
                            imageVector = alertIcon,
                            contentDescription = null,
                            tint = alertAccent,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = summary.specialNoteTitleBn.orEmpty(),
                            style = typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = alertAccent,
                        )
                    }
                    if (!summary.specialNoteDescriptionBn.isNullOrBlank()) {
                        Text(
                            text = summary.specialNoteDescriptionBn.orEmpty(),
                            style = typography.bodyMedium,
                            color = colors.foreground,
                        )
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            size = CardSize.Default,
        ) {
            CardHeader {
                CardTitle(text = "হিস্যা বণ্টন তালিকা")
                CardDescription(text = "প্রত্যেক ওয়ারিশ বা অংশীদারের নির্ধারিত অংশ ও জমির পরিমাণ")
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    text = "রিপোর্ট কপি",
                    onClick = onCopyReport,
                    variant = ButtonVariant.Outline,
                    size = ButtonSize.Default,
                    leadingIcon = Icons.Outlined.ContentCopy,
                    modifier = Modifier.weight(1f),
                )
                Button(
                    text = "শেয়ার",
                    onClick = onShareReport,
                    variant = ButtonVariant.Secondary,
                    size = ButtonSize.Default,
                    leadingIcon = Icons.Outlined.Share,
                    modifier = Modifier.weight(1f),
                )
            }

            Separator()

            CardContent {
                if (summary.heirs.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = MmpSpacing.xl),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = colors.mutedForeground,
                            modifier = Modifier.size(24.dp),
                        )
                        Text(
                            text = "কোনো ওয়ারিশ বা অংশীদার নির্বাচন করা হয়নি।",
                            style = typography.bodyMedium,
                            color = colors.mutedForeground,
                            textAlign = TextAlign.Center,
                        )
                    }
                } else {
                    summary.heirs.forEachIndexed { index, heir ->
                        HeirShareResultCard(
                            index = index,
                            heir = heir,
                            unitLabelBn = unitDef.labelBn,
                        )
                    }

                    val totalSqFt = summary.heirs.sumOf { it.sqFeet }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MmpRadius.shapeMd,
                        color = colors.secondary.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, colors.border),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = MmpSpacing.md, vertical = MmpSpacing.sm),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = "সর্বমোট বণ্টিত",
                                    style = typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.foreground,
                                )
                                Text(
                                    text = "${InheritanceNumberFormatter.formatBnNumber(totalSqFt, 1, 2)} বর্গফুট",
                                    style = typography.monoSmall,
                                    color = colors.mutedForeground,
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${InheritanceNumberFormatter.formatBnNumber(summary.totalDistributedLand)} ${unitDef.labelBn}",
                                    style = typography.monoValue,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.primary,
                                )
                                Text(
                                    text = InheritanceNumberFormatter.formatBnPercent(summary.totalDistributedPercentage),
                                    style = typography.monoSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.foreground,
                                )
                            }
                        }
                    }
                }
            }
        }

        if (summary.notesBn.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                size = CardSize.Default,
            ) {
                CardHeader {
                    CardTitle(text = "আইনি ও বণ্টন পর্যবেক্ষণ")
                    CardDescription(text = "উত্তরাধিকার আইন ও হিসাবের মূল ভিত্তি")
                }
                Separator()
                CardContent {
                    summary.notesBn.forEach { note ->
                        Text(
                            text = "• $note",
                            style = typography.bodyMedium,
                            color = colors.mutedForeground,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InheritanceKpiGrid(
    metrics: List<InheritanceKpiMetric>,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
    ) {
        metrics.chunked(2).forEach { rowMetrics ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                rowMetrics.forEach { metric ->
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = MmpRadius.shapeMd,
                        color = metric.accentColor.copy(alpha = 0.06f),
                        border = BorderStroke(1.dp, metric.accentColor.copy(alpha = 0.30f)),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = MmpSpacing.sm, vertical = MmpSpacing.sm),
                            verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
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
                                style = typography.monoTitle,
                                fontWeight = FontWeight.Bold,
                                color = metric.accentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeirShareResultCard(
    index: Int,
    heir: HeirShare,
    unitLabelBn: String,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MmpRadius.shapeMd,
        color = colors.muted.copy(alpha = 0.25f),
        border = BorderStroke(1.dp, colors.border.copy(alpha = 0.70f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MmpSpacing.md, vertical = MmpSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = MmpSpacing.sm),
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${InheritanceNumberFormatter.toBnDigits(index + 1)}.",
                        style = typography.monoSmall,
                        color = colors.mutedForeground,
                    )
                    Text(
                        text = heir.relationBn,
                        style = typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.foreground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (heir.count > 1) {
                        Badge(
                            text = "${InheritanceNumberFormatter.toBnDigits(heir.count)} জন",
                            variant = BadgeVariant.Secondary,
                            size = BadgeSize.Xs,
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${InheritanceNumberFormatter.formatBnNumber(heir.landAmount)} $unitLabelBn",
                        style = typography.monoValue,
                        fontWeight = FontWeight.Bold,
                        color = colors.foreground,
                        maxLines = 1,
                    )
                    Text(
                        text = InheritanceNumberFormatter.formatBnPercent(heir.percentage),
                        style = typography.monoSmall,
                        color = colors.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Badge(
                    text = heir.shareFractionBn,
                    variant = heir.badgeTone.toBadgeVariant(),
                    size = BadgeSize.Xs,
                    modifier = Modifier.weight(1f, fill = false),
                )
                Text(
                    text = "${InheritanceNumberFormatter.formatBnNumber(heir.sqFeet, 1, 2)} বর্গফুট",
                    style = typography.monoSmall,
                    color = colors.mutedForeground,
                )
            }

            if (heir.count > 1) {
                Text(
                    text = "জনপ্রতি: ${InheritanceNumberFormatter.formatBnNumber(heir.individualLandAmount)} $unitLabelBn (${InheritanceNumberFormatter.formatBnNumber(heir.individualSqFeet, 1, 2)} বর্গফুট)",
                    style = typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    color = colors.blueprint,
                )
            }

            if (!heir.legalNoteBn.isNullOrBlank()) {
                Text(
                    text = heir.legalNoteBn.orEmpty(),
                    style = typography.labelMedium,
                    color = colors.mutedForeground,
                )
            }
        }
    }
}

private fun HeirBadgeTone.toBadgeVariant(): BadgeVariant = when (this) {
    HeirBadgeTone.PRIMARY -> BadgeVariant.Primary
    HeirBadgeTone.SECONDARY -> BadgeVariant.Secondary
    HeirBadgeTone.OUTLINE -> BadgeVariant.Outline
    HeirBadgeTone.DESTRUCTIVE -> BadgeVariant.Destructive
}
