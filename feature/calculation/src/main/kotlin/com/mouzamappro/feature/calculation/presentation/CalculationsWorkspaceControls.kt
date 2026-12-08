package com.mouzamappro.feature.calculation.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.common.BengaliNumberFormatter
import com.mouzamappro.core.designsystem.common.PagePadding
import com.mouzamappro.core.designsystem.common.PageWrapper
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Button
import com.mouzamappro.core.designsystem.ui.ButtonSize
import com.mouzamappro.core.designsystem.ui.ButtonVariant
import com.mouzamappro.core.designsystem.ui.Card
import com.mouzamappro.core.designsystem.ui.CardVariant
import com.mouzamappro.core.designsystem.ui.DropdownMenu
import com.mouzamappro.core.designsystem.ui.DropdownMenuItem
import com.mouzamappro.feature.calculation.domain.CalculationScope
import com.mouzamappro.feature.calculation.domain.CalculationSortBy

private val AuthPromptIconBadgeSize = 48.dp
private val HairlineBorderWidth = 1.dp
private val ScopeSegmentHeight = 34.dp
private val SortTriggerHeight = 38.dp
private val SyncPillHeight = 30.dp

@Composable
internal fun UnauthenticatedCalculationsPrompt(
    onRequireLogin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    PageWrapper(
        modifier = modifier.fillMaxSize(),
        padding = PagePadding.Compact,
        scrollable = false,
    ) {
        Card(
            variant = CardVariant.Outlined,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MmpSpacing.md),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
            ) {
                Box(
                    modifier = Modifier
                        .size(AuthPromptIconBadgeSize)
                        .clip(MmpRadius.shapeLg)
                        .background(colors.primary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = MmpIcons.FileText,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(MmpSpacing.xl),
                    )
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                ) {
                    Text(
                        text = "সংরক্ষিত হিসাব দেখতে লগইন করুন",
                        style = typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.foreground,
                    )
                    Text(
                        text = "আপনার পরিমাপকৃত দাগ, ক্লাউড সিঙ্ক ও শেয়ার করা হিসাব দেখতে সাইন ইন করুন।",
                        style = typography.bodyMedium,
                        color = colors.mutedForeground,
                    )
                }
                Button(
                    text = "লগইন করুন",
                    onClick = onRequireLogin,
                    variant = ButtonVariant.Default,
                    size = ButtonSize.Default,
                    leadingIcon = Icons.AutoMirrored.Outlined.Login,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
internal fun CalculationSyncButton(
    pendingSyncCount: Int,
    onClick: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
        Surface(
            onClick = onClick,
            shape = MmpRadius.shapeSm,
            color = colors.primary.copy(alpha = 0.12f),
            border = BorderStroke(HairlineBorderWidth, colors.primary.copy(alpha = 0.30f)),
            modifier = Modifier.defaultMinSize(minHeight = SyncPillHeight),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = MmpSpacing.sm, vertical = MmpSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Sync,
                    contentDescription = "সিঙ্ক করুন",
                    tint = colors.primary,
                    modifier = Modifier.size(MmpSpacing.md),
                )
                Text(
                    text = "সিঙ্ক (${BengaliNumberFormatter.formatInteger(pendingSyncCount)})",
                    style = typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.primary,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
internal fun CalculationsErrorBanner(
    errorMessage: String,
    onRetry: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MmpRadius.shapeMd,
        color = colors.destructive.copy(alpha = 0.10f),
        border = BorderStroke(HairlineBorderWidth, colors.destructive.copy(alpha = 0.30f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = MmpSpacing.md,
                    end = MmpSpacing.xs,
                    top = MmpSpacing.xs,
                    bottom = MmpSpacing.xs,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
        ) {
            Icon(
                imageVector = MmpIcons.AlertCircle,
                contentDescription = null,
                tint = colors.destructive,
                modifier = Modifier.size(MmpSpacing.lg),
            )
            Text(
                text = errorMessage,
                style = typography.labelMedium,
                color = colors.foreground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Button(
                text = "আবার চেষ্টা",
                onClick = onRetry,
                variant = ButtonVariant.Link,
                size = ButtonSize.Default,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun InlineCalculationStatsRow(
    totalCalculations: Int,
    totalPlots: Int,
    lastActivityText: String,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        InlineStatMetaItem(
            icon = MmpIcons.FileText,
            text = "মোট ${BengaliNumberFormatter.formatInteger(totalCalculations)}টি",
            accentColor = colors.primary,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = "·",
            style = typography.labelMedium,
            color = colors.mutedForeground,
        )
        InlineStatMetaItem(
            icon = MmpIcons.MapPin,
            text = "দাগ ${BengaliNumberFormatter.formatInteger(totalPlots)}টি",
            accentColor = colors.blueprint,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = "·",
            style = typography.labelMedium,
            color = colors.mutedForeground,
        )
        InlineStatMetaItem(
            icon = Icons.Outlined.Schedule,
            text = lastActivityText,
            accentColor = colors.clay,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun InlineStatMetaItem(
    icon: ImageVector,
    text: String,
    accentColor: Color,
    fontWeight: FontWeight,
) {
    val typography = MmpTheme.typography

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(MmpSpacing.md),
        )
        Text(
            text = text,
            style = typography.labelMedium,
            fontWeight = fontWeight,
            color = accentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
internal fun CalculationScopeToggle(
    selectedScope: CalculationScope,
    ownedCount: Int,
    sharedCount: Int,
    onScopeSelected: (CalculationScope) -> Unit,
) {
    val colors = MmpTheme.colors

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MmpRadius.shapeMd,
        color = colors.secondary,
        border = BorderStroke(HairlineBorderWidth, colors.border),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MmpSpacing.xs),
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
        ) {
            ScopeSegmentButton(
                label = "আমার হিসাব (${BengaliNumberFormatter.formatInteger(ownedCount)})",
                isSelected = selectedScope == CalculationScope.OWNED,
                onClick = { onScopeSelected(CalculationScope.OWNED) },
                modifier = Modifier.weight(1f),
            )
            ScopeSegmentButton(
                label = "শেয়ার করা (${BengaliNumberFormatter.formatInteger(sharedCount)})",
                isSelected = selectedScope == CalculationScope.SHARED_WITH_ME,
                onClick = { onScopeSelected(CalculationScope.SHARED_WITH_ME) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun ScopeSegmentButton(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
        Box(
            modifier = modifier
                .defaultMinSize(minHeight = ScopeSegmentHeight)
                .clip(MmpRadius.shapeSm)
                .background(if (isSelected) colors.card else Color.Transparent)
                .then(
                    if (isSelected) {
                        Modifier.border(HairlineBorderWidth, colors.border, MmpRadius.shapeSm)
                    } else {
                        Modifier
                    },
                )
                .clickable(role = Role.Tab, onClick = onClick)
                .semantics { selected = isSelected }
                .padding(horizontal = MmpSpacing.sm, vertical = MmpSpacing.xs),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = typography.labelMedium,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (isSelected) colors.foreground else colors.mutedForeground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
internal fun CompactSortTrigger(
    selectedSort: CalculationSortBy,
    onSortSelected: (CalculationSortBy) -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    var menuExpanded by remember { mutableStateOf(false) }
    val isNonDefault = selectedSort != CalculationSortBy.NEWEST

    Box {
        CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
            Surface(
                onClick = { menuExpanded = true },
                shape = MmpRadius.shapeMd,
                color = if (isNonDefault) colors.primary.copy(alpha = 0.10f) else colors.card,
                border = BorderStroke(
                    width = HairlineBorderWidth,
                    color = if (isNonDefault) colors.primary.copy(alpha = 0.45f) else colors.border,
                ),
                modifier = Modifier.height(SortTriggerHeight),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = MmpSpacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Sort,
                        contentDescription = "সাজানোর ধরন",
                        tint = if (isNonDefault) colors.primary else colors.mutedForeground,
                        modifier = Modifier.size(MmpSpacing.lg),
                    )
                    Text(
                        text = selectedSort.toCompactTriggerLabel(),
                        style = typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isNonDefault) colors.primary else colors.foreground,
                        maxLines = 1,
                    )
                }
            }
        }

        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
        ) {
            CalculationSortBy.entries.forEach { sortBy ->
                val isSelected = sortBy == selectedSort
                DropdownMenuItem(
                    text = sortBy.toDropdownOptionLabel(),
                    trailingIcon = if (isSelected) Icons.Outlined.Check else null,
                    onClick = {
                        menuExpanded = false
                        onSortSelected(sortBy)
                    },
                )
            }
        }
    }
}

private fun CalculationSortBy.toCompactTriggerLabel(): String = when (this) {
    CalculationSortBy.NEWEST -> "নতুন"
    CalculationSortBy.OLDEST -> "পুরনো"
    CalculationSortBy.NAME_ASC -> "A-Z"
    CalculationSortBy.NAME_DESC -> "Z-A"
}

private fun CalculationSortBy.toDropdownOptionLabel(): String = when (this) {
    CalculationSortBy.NEWEST -> "নতুন প্রথম"
    CalculationSortBy.OLDEST -> "পুরনো প্রথম"
    CalculationSortBy.NAME_ASC -> "নাম (A-Z)"
    CalculationSortBy.NAME_DESC -> "নাম (Z-A)"
}
