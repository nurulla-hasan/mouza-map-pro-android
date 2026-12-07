package com.mouzamappro.app.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.SquareFoot
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mouzamappro.app.MainUiState
import com.mouzamappro.core.designsystem.component.MmpBadge
import com.mouzamappro.core.designsystem.component.MmpBadgeVariant
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme

private data class HomeToolShortcut(
    val title: String,
    val subtitle: String,
    val accentColor: Color,
    val icon: ImageVector,
    val badgeVariant: MmpBadgeVariant,
    val badgeText: String,
)

/** Compact, multi-accent Bengali Home Dashboard Shell for Mouza Map Pro. */
@Composable
fun HomeTabContent(
    uiState: MainUiState,
    onNavigateToTab: (MmpBottomTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    var showAnnouncement by rememberSaveable { mutableStateOf(true) }

    val popularTools = listOf(
        HomeToolShortcut(
            title = "জমি পরিমাপ",
            subtitle = "প্লট আঁকা ও ক্যালিব্রেশন",
            accentColor = colors.primary,
            icon = Icons.Outlined.SquareFoot,
            badgeVariant = MmpBadgeVariant.Pro,
            badgeText = "PRO",
        ),
        HomeToolShortcut(
            title = "সরজমিন মাপ",
            subtitle = "কর্ণ ও বাহু দিয়ে ক্ষেত্রফল",
            accentColor = colors.clay,
            icon = Icons.Outlined.Straighten,
            badgeVariant = MmpBadgeVariant.Free,
            badgeText = "ফ্রি",
        ),
        HomeToolShortcut(
            title = "বণ্টক ও ভাগ",
            subtitle = "হিস্যা অনুযায়ী পলিগন ভাগ",
            accentColor = colors.blueprint,
            icon = Icons.Outlined.GridView,
            badgeVariant = MmpBadgeVariant.Pro,
            badgeText = "PRO",
        ),
        HomeToolShortcut(
            title = "মৌজা জিও-ম্যাপ",
            subtitle = "স্যাটেলাইট ওভারলে ও GPS",
            accentColor = colors.plum,
            icon = Icons.Outlined.Map,
            badgeVariant = MmpBadgeVariant.Pro,
            badgeText = "PRO",
        ),
        HomeToolShortcut(
            title = "উত্তরাধিকার",
            subtitle = "ফারায়েজ ও হিন্দু আইন",
            accentColor = if (colors.isDark) colors.gold else colors.goldForeground,
            icon = Icons.Outlined.AccountBalance,
            badgeVariant = MmpBadgeVariant.Free,
            badgeText = "ফ্রি",
        ),
        HomeToolShortcut(
            title = "একক রূপান্তর",
            subtitle = "শতক, কাঠা, বিঘা, একর",
            accentColor = colors.chart4,
            icon = Icons.Outlined.SwapHoriz,
            badgeVariant = MmpBadgeVariant.Free,
            badgeText = "ফ্রি",
        ),
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
    ) {
        HeroDashboardCard(
            uiState = uiState,
            onMeasureClick = { onNavigateToTab(MmpBottomTab.Tools) },
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
        ) {
            QuickAccentChip(
                label = "প্রো প্ল্যান",
                icon = Icons.Outlined.Star,
                accentColor = colors.clay,
                onClick = { onNavigateToTab(MmpBottomTab.Profile) },
                modifier = Modifier.weight(1f),
            )
            QuickAccentChip(
                label = "হিসাব ও সিঙ্ক",
                icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                accentColor = colors.blueprint,
                onClick = { onNavigateToTab(MmpBottomTab.Calculations) },
                modifier = Modifier.weight(1f),
            )
            QuickAccentChip(
                label = "সার্ভেয়ার",
                icon = Icons.Outlined.People,
                accentColor = colors.plum,
                onClick = { onNavigateToTab(MmpBottomTab.Surveyors) },
                modifier = Modifier.weight(1f),
            )
        }

        if (showAnnouncement) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MmpRadius.shapeMd,
                color = colors.accent,
                contentColor = colors.accentForeground,
                border = BorderStroke(1.dp, colors.clay.copy(alpha = 0.25f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = MmpSpacing.md, end = MmpSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Campaign,
                        contentDescription = null,
                        tint = colors.clay,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "অফলাইন মৌজা ম্যাপ ও ৭২ ঘণ্টা প্রো সাপোর্ট প্রস্তুত হচ্ছে।",
                        style = typography.labelMedium,
                        color = colors.accentForeground,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = MmpSpacing.sm),
                    )
                    IconButton(
                        onClick = { showAnnouncement = false },
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "বন্ধ করুন",
                            tint = colors.accentForeground,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "জনপ্রিয় সার্ভে টুলস",
                    style = typography.titleLarge,
                    color = colors.foreground,
                )
                TextButton(
                    onClick = { onNavigateToTab(MmpBottomTab.Tools) },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                ) {
                    Text(
                        text = "সব দেখুন (১১)",
                        style = typography.labelLarge,
                        color = colors.primary,
                    )
                }
            }

            popularTools.chunked(2).forEach { rowTools ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                ) {
                    rowTools.forEach { tool ->
                        ToolShortcutCard(
                            tool = tool,
                            onClick = { onNavigateToTab(MmpBottomTab.Tools) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
        ) {
            CompactSectionSummaryCard(
                icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                accentColor = colors.primary,
                title = "সাম্প্রতিক হিসাব",
                subtitle = "সিঙ্ক ও পিডিএফ রিপোর্ট",
                onClick = { onNavigateToTab(MmpBottomTab.Calculations) },
                modifier = Modifier.weight(1f),
            )
            CompactSectionSummaryCard(
                icon = Icons.Outlined.People,
                accentColor = colors.clay,
                title = "সার্ভেয়ার ডিরেক্টরি",
                subtitle = "জেলাভিত্তিক যাচাইকৃত",
                onClick = { onNavigateToTab(MmpBottomTab.Surveyors) },
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(modifier = Modifier.height(MmpSpacing.lg))
    }
}

@Composable
private fun HeroDashboardCard(
    uiState: MainUiState,
    onMeasureClick: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (colors.isDark) 0.dp else 8.dp,
                shape = MmpRadius.shapeXl,
                ambientColor = colors.primary,
                spotColor = colors.primary,
            )
            .clip(MmpRadius.shapeXl)
            .background(Brush.linearGradient(listOf(colors.primary, colors.ring))),
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val strokeColor = colors.primaryForeground.copy(alpha = 0.10f)
            val w = size.width
            val h = size.height
            val plotPath = Path().apply {
                moveTo(w * 0.64f, h * 0.04f)
                lineTo(w * 0.96f, h * 0.08f)
                lineTo(w * 1.02f, h * 0.48f)
                lineTo(w * 0.78f, h * 0.68f)
                lineTo(w * 0.56f, h * 0.36f)
                close()
            }
            drawPath(
                path = plotPath,
                color = strokeColor,
                style = Stroke(width = 1.5.dp.toPx()),
            )
            drawLine(
                color = strokeColor,
                start = Offset(w * 0.64f, h * 0.04f),
                end = Offset(w * 0.78f, h * 0.68f),
                strokeWidth = 1.2.dp.toPx(),
            )
            drawCircle(
                color = strokeColor,
                radius = h * 0.18f,
                center = Offset(w * 0.84f, h * 0.28f),
                style = Stroke(
                    width = 1.2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f)),
                ),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MmpSpacing.md),
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = MmpSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = "আসসালামু আলাইকুম,",
                        style = typography.labelMedium,
                        color = colors.primaryForeground.copy(alpha = 0.85f),
                    )
                    Text(
                        text = uiState.userName?.takeIf { it.isNotBlank() } ?: "মৌজা ম্যাপ প্রো",
                        style = typography.titleLarge,
                        color = colors.primaryForeground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Surface(
                    shape = MmpRadius.shapeFull,
                    color = colors.primaryForeground.copy(alpha = 0.16f),
                    contentColor = colors.primaryForeground,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = MmpSpacing.sm, vertical = MmpSpacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(colors.highlight),
                        )
                        Text(
                            text = if (uiState.isOnline) "অনলাইন সিঙ্ক" else "অফলাইন রেডি",
                            style = typography.labelMedium,
                            color = colors.primaryForeground,
                            maxLines = 1,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                HeroStatBox(
                    value = "০টি",
                    label = "মোট হিসাব",
                    modifier = Modifier.weight(1f),
                )
                HeroStatBox(
                    value = "০টি",
                    label = "মাপা প্লট",
                    modifier = Modifier.weight(1f),
                )
                HeroStatBox(
                    value = if (uiState.isOnline) "সিঙ্কড" else "অফলাইন",
                    label = "অবস্থা",
                    modifier = Modifier.weight(1f),
                )
            }

            Surface(
                onClick = onMeasureClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp),
                shape = MmpRadius.shapeLg,
                color = colors.primaryForeground,
                contentColor = colors.primary,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = MmpSpacing.lg, vertical = MmpSpacing.sm),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Straighten,
                        contentDescription = null,
                        tint = colors.primary,
                    )
                    Spacer(modifier = Modifier.width(MmpSpacing.sm))
                    Text(
                        text = "নতুন জমি মাপুন",
                        style = typography.titleMedium,
                        color = colors.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.width(MmpSpacing.xs))
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroStatBox(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    Column(
        modifier = modifier
            .clip(MmpRadius.shapeMd)
            .background(colors.primaryForeground.copy(alpha = 0.14f))
            .padding(horizontal = MmpSpacing.sm, vertical = MmpSpacing.sm),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = value,
            style = typography.monoValue,
            color = colors.primaryForeground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = label,
            style = typography.labelMedium,
            color = colors.primaryForeground.copy(alpha = 0.85f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun QuickAccentChip(
    label: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val surfaceColor = accentColor.copy(alpha = 0.10f).compositeOver(colors.card)

    Surface(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
        shape = MmpRadius.shapeMd,
        color = surfaceColor,
        contentColor = accentColor,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = MmpSpacing.sm, vertical = MmpSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(MmpSpacing.xs))
            Text(
                text = label,
                style = typography.labelMedium,
                color = colors.foreground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ToolShortcutCard(
    tool: HomeToolShortcut,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val cardColor = tool.accentColor.copy(alpha = 0.045f).compositeOver(colors.card)

    Surface(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
        shape = MmpRadius.shapeLg,
        color = cardColor,
        contentColor = colors.cardForeground,
        border = BorderStroke(1.dp, tool.accentColor.copy(alpha = 0.22f)),
        shadowElevation = if (colors.isDark) 0.dp else 1.5.dp,
    ) {
        Column(modifier = Modifier.padding(MmpSpacing.md)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(MmpRadius.shapeMd)
                        .background(tool.accentColor.copy(alpha = 0.14f))
                        .border(
                            BorderStroke(1.dp, tool.accentColor.copy(alpha = 0.22f)),
                            MmpRadius.shapeMd,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = tool.icon,
                        contentDescription = null,
                        tint = tool.accentColor,
                        modifier = Modifier.size(20.dp),
                    )
                }
                MmpBadge(
                    text = tool.badgeText,
                    variant = tool.badgeVariant,
                )
            }

            Spacer(modifier = Modifier.height(MmpSpacing.sm))

            Text(
                text = tool.title,
                style = typography.titleMedium,
                color = colors.cardForeground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = tool.subtitle,
                style = typography.labelMedium,
                color = colors.mutedForeground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun CompactSectionSummaryCard(
    icon: ImageVector,
    accentColor: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val cardColor = accentColor.copy(alpha = 0.05f).compositeOver(colors.card)

    Surface(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
        shape = MmpRadius.shapeLg,
        color = cardColor,
        contentColor = colors.cardForeground,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.22f)),
        shadowElevation = if (colors.isDark) 0.dp else 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(MmpSpacing.md),
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(MmpRadius.shapeMd)
                    .background(accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(
                text = title,
                style = typography.titleMedium,
                color = colors.cardForeground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = typography.labelMedium,
                color = colors.mutedForeground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
