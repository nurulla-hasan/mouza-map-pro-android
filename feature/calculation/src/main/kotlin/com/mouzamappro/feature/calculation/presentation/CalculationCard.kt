package com.mouzamappro.feature.calculation.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.database.SyncStatus
import com.mouzamappro.core.designsystem.common.BengaliNumberFormatter
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Badge
import com.mouzamappro.core.designsystem.ui.BadgeSize
import com.mouzamappro.core.designsystem.ui.BadgeVariant
import com.mouzamappro.core.designsystem.ui.Card
import com.mouzamappro.core.designsystem.ui.CardVariant
import com.mouzamappro.core.designsystem.ui.Skeleton
import com.mouzamappro.feature.calculation.domain.CalculationGeometryHelper
import com.mouzamappro.feature.calculation.domain.CalculationRecord

private val QuickActionHeight = 30.dp
private val HairlineBorderWidth = 1.dp

private val CardAccentBadgeVariants = listOf(
    BadgeVariant.Primary,
    BadgeVariant.Blueprint,
    BadgeVariant.Clay,
    BadgeVariant.Plum,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CalculationCard(
    calculation: CalculationRecord,
    accentIndex: Int,
    onOpenDetail: () -> Unit,
    onShare: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val accentPalette = listOf(
        colors.primary,
        colors.blueprint,
        colors.clay,
        colors.plum,
    )
    val accentColor = accentPalette[accentIndex % accentPalette.size]
    val scaleBadgeVariant = CardAccentBadgeVariants[accentIndex % CardAccentBadgeVariants.size]

    Card(
        onClick = onOpenDetail,
        variant = CardVariant.Default,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            verticalAlignment = Alignment.Top,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
            ) {
                Text(
                    text = calculation.name,
                    style = typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.cardForeground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!calculation.mapName.isNullOrBlank()) {
                    Text(
                        text = calculation.mapName,
                        style = typography.labelMedium,
                        color = colors.mutedForeground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (calculation.isShared) {
                    Text(
                        text = "শেয়ার করেছেন: ${calculation.sharedBy?.name ?: "অজানা"}",
                        style = typography.labelMedium,
                        color = colors.blueprint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
            ) {
                if (!calculation.isShared) {
                    val syncVariant = when (calculation.syncStatus) {
                        SyncStatus.SYNCED -> BadgeVariant.Success
                        SyncStatus.PENDING_CREATE,
                        SyncStatus.PENDING_UPDATE,
                        SyncStatus.PENDING_DELETE,
                        -> BadgeVariant.Pending

                        SyncStatus.FAILED_NEEDS_RECOVERY -> BadgeVariant.Destructive
                    }
                    Badge(
                        text = calculation.syncStatus.toBengaliLabel(),
                        variant = syncVariant,
                        size = BadgeSize.Sm,
                    )
                }
                if (calculation.shareCount > 0) {
                    Badge(
                        text = "${BengaliNumberFormatter.formatInteger(calculation.shareCount)} জন শেয়ার",
                        variant = BadgeVariant.Blueprint,
                        size = BadgeSize.Sm,
                    )
                }
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
        ) {
            Badge(
                text = CalculationGeometryHelper.formatScaleLabel(
                    scaleType = calculation.scaleType,
                    scalePxPerUnit = calculation.scalePxPerUnit,
                ),
                variant = scaleBadgeVariant,
                size = BadgeSize.Default,
            )

            Badge(
                text = "${BengaliNumberFormatter.formatInteger(calculation.plots.size)}টি দাগ",
                variant = BadgeVariant.Secondary,
                size = BadgeSize.Default,
            )

            Badge(
                variant = BadgeVariant.Secondary,
                size = BadgeSize.Default,
            ) {
                Text(
                    text = "${formatAreaBn(calculation.totalShotok)} শতক · ${formatAreaBn(calculation.totalKatha)} কাঠা",
                    style = typography.monoSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.foreground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        HorizontalDivider(color = colors.border.copy(alpha = 0.65f))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = formatTimestampBn(calculation.updatedAt),
                style = typography.labelMedium,
                color = colors.mutedForeground,
                maxLines = 1,
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CardQuickActionChip(
                    label = "বিস্তারিত",
                    icon = Icons.Outlined.Visibility,
                    tint = accentColor,
                    onClick = onOpenDetail,
                )
                if (!calculation.isShared && calculation.serverId != null) {
                    CardQuickIconButton(
                        icon = Icons.Outlined.Share,
                        contentDescription = "শেয়ার",
                        tint = colors.blueprint,
                        onClick = onShare,
                    )
                }
                if (!calculation.isShared) {
                    CardQuickIconButton(
                        icon = Icons.Outlined.Edit,
                        contentDescription = "সম্পাদনা",
                        tint = colors.primary,
                        onClick = onEdit,
                    )
                }
                CardQuickIconButton(
                    icon = Icons.Outlined.DeleteOutline,
                    contentDescription = if (calculation.isShared) "তালিকা থেকে সরান" else "মুছে ফেলুন",
                    tint = colors.destructive,
                    onClick = onDelete,
                )
            }
        }
    }
}

@Composable
private fun CardQuickActionChip(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
        Surface(
            onClick = onClick,
            shape = MmpRadius.shapeSm,
            color = tint.copy(alpha = 0.10f),
            border = BorderStroke(HairlineBorderWidth, tint.copy(alpha = 0.25f)),
            modifier = Modifier.defaultMinSize(minHeight = QuickActionHeight),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = MmpSpacing.sm, vertical = MmpSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(MmpSpacing.md),
                )
                Text(
                    text = label,
                    style = typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.foreground,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun CardQuickIconButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit,
) {
    val colors = MmpTheme.colors

    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
        Surface(
            onClick = onClick,
            shape = MmpRadius.shapeSm,
            color = colors.secondary.copy(alpha = 0.7f),
            border = BorderStroke(HairlineBorderWidth, colors.border),
            modifier = Modifier.size(QuickActionHeight),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = tint,
                    modifier = Modifier.size(MmpSpacing.lg),
                )
            }
        }
    }
}

@Composable
internal fun CalculationCardSkeleton() {
    Card(
        variant = CardVariant.Default,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Skeleton(
            modifier = Modifier
                .fillMaxWidth(0.6f)
                .height(MmpSpacing.lg),
        )
        Skeleton(
            modifier = Modifier
                .fillMaxWidth(0.4f)
                .height(MmpSpacing.md),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs)) {
            Skeleton(
                modifier = Modifier
                    .weight(1f)
                    .height(MmpSpacing.xl),
                shape = MmpRadius.shapeSm,
            )
            Skeleton(
                modifier = Modifier
                    .weight(1f)
                    .height(MmpSpacing.xl),
                shape = MmpRadius.shapeSm,
            )
        }
    }
}
