package com.mouzamappro.app.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mouzamappro.app.MainUiState
import com.mouzamappro.core.designsystem.component.MmpBadge
import com.mouzamappro.core.designsystem.component.MmpBadgeVariant
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.offline.ProAccessStatus
import com.mouzamappro.feature.subscription.presentation.OfflineLeaseStatusCard

private data class HomeToolShortcut(
    val title: String,
    val subtitle: String,
    val accentColor: Color,
    val icon: ImageVector,
    val badgeVariant: MmpBadgeVariant,
    val badgeText: String,
)

private data class HomeCalculationPreview(
    val title: String,
    val meta: String,
    val resultValue: String,
    val statusLabel: String,
    val accentColor: Color,
    val icon: ImageVector,
)

private data class HomeSurveyorPreview(
    val name: String,
    val initial: String,
    val district: String,
    val experience: String,
    val rating: String,
    val reviewCount: String,
    val isPro: Boolean,
    val accentColor: Color,
)

/** Flagship web-grade Bengali Home Dashboard Shell for Mouza Map Pro. */
@Composable
fun HomeTabContent(
    uiState: MainUiState,
    onNavigateToTab: (MmpBottomTab) -> Unit,
    onOpenPricing: () -> Unit,
    onProToolBlocked: (String) -> Unit,
    onRefreshSubscription: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    var showAnnouncement by rememberSaveable { mutableStateOf(true) }

    val popularTools = listOf(
        HomeToolShortcut(
            title = "জমি পরিমাপ",
            subtitle = "প্লট আঁকা ও স্কেল ক্যালিব্রেশন",
            accentColor = colors.primary,
            icon = MmpIcons.Ruler,
            badgeVariant = MmpBadgeVariant.Pro,
            badgeText = "PRO",
        ),
        HomeToolShortcut(
            title = "প্যান্টাগ্রাফ",
            subtitle = "C.S ⇄ B.S স্কেল রূপান্তর",
            accentColor = colors.clay,
            icon = MmpIcons.Layers,
            badgeVariant = MmpBadgeVariant.Free,
            badgeText = "ফ্রি",
        ),
        HomeToolShortcut(
            title = "বণ্টক ও ভাগ",
            subtitle = "হিস্যা অনুযায়ী পলিগন ভাগ",
            accentColor = colors.blueprint,
            icon = MmpIcons.Grid2x2Plus,
            badgeVariant = MmpBadgeVariant.Pro,
            badgeText = "PRO",
        ),
        HomeToolShortcut(
            title = "মৌজা জিও-ম্যাপ",
            subtitle = "কেএমজেড ও স্যাটেলাইট লেয়ার",
            accentColor = colors.plum,
            icon = MmpIcons.MapPinned,
            badgeVariant = MmpBadgeVariant.Pro,
            badgeText = "PRO",
        ),
        HomeToolShortcut(
            title = "উত্তরাধিকার",
            subtitle = "ফারায়েজ ও হিন্দু আইন হিসাব",
            accentColor = if (colors.isDark) colors.gold else colors.goldForeground,
            icon = MmpIcons.Scale,
            badgeVariant = MmpBadgeVariant.Free,
            badgeText = "ফ্রি",
        ),
        HomeToolShortcut(
            title = "একক রূপান্তর",
            subtitle = "শতক, কাঠা, বিঘা, একর",
            accentColor = colors.chart4,
            icon = MmpIcons.ArrowLeftRight,
            badgeVariant = MmpBadgeVariant.Free,
            badgeText = "ফ্রি",
        ),
    )

    val recentCalculations = listOf(
        HomeCalculationPreview(
            title = "দাগ নং ৪১২ — প্লট মাপ",
            meta = "জমি পরিমাপ • আজ",
            resultValue = "১২.৫০ শতক",
            statusLabel = "সিঙ্কড",
            accentColor = colors.primary,
            icon = MmpIcons.Ruler,
        ),
        HomeCalculationPreview(
            title = "উত্তরপাড়া ৩ বাহু ক্ষেত্রফল",
            meta = "প্যান্টাগ্রাফ • গতকাল",
            resultValue = "৮.২৫ শতক",
            statusLabel = "সিঙ্কড",
            accentColor = colors.clay,
            icon = MmpIcons.Layers,
        ),
        HomeCalculationPreview(
            title = "মৌজা বণ্টক হিস্যা (৩ ভাগ)",
            meta = "বণ্টক ও ভাগ • ২ দিন আগে",
            resultValue = "৩৩.৩০ শতক",
            statusLabel = "সিঙ্কড",
            accentColor = colors.blueprint,
            icon = MmpIcons.Grid2x2Plus,
        ),
    )

    val topSurveyors = listOf(
        HomeSurveyorPreview(
            name = "মোঃ রফিকুল ইসলাম",
            initial = "র",
            district = "ঢাকা",
            experience = "৮ বছর",
            rating = "৪.৯",
            reviewCount = "২৪",
            isPro = true,
            accentColor = colors.primary,
        ),
        HomeSurveyorPreview(
            name = "আব্দুল করিম সার্ভেয়ার",
            initial = "ক",
            district = "চট্টগ্রাম",
            experience = "১১ বছর",
            rating = "৪.৮",
            reviewCount = "১৮",
            isPro = true,
            accentColor = colors.plum,
        ),
        HomeSurveyorPreview(
            name = "তানভীর আহমেদ",
            initial = "ত",
            district = "রাজশাহী",
            experience = "৬ বছর",
            rating = "৪.৮",
            reviewCount = "১২",
            isPro = false,
            accentColor = colors.clay,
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
                icon = MmpIcons.Crown,
                accentColor = colors.clay,
                onClick = onOpenPricing,
                modifier = Modifier.weight(1f),
            )
            QuickAccentChip(
                label = "হিসাব ও সিঙ্ক",
                icon = MmpIcons.FileText,
                accentColor = colors.blueprint,
                onClick = { onNavigateToTab(MmpBottomTab.Calculations) },
                modifier = Modifier.weight(1f),
            )
            QuickAccentChip(
                label = "সার্ভেয়ার",
                icon = MmpIcons.Users,
                accentColor = colors.plum,
                onClick = { onNavigateToTab(MmpBottomTab.Surveyors) },
                modifier = Modifier.weight(1f),
            )
        }

        if (uiState.isAuthenticated &&
            !uiState.proAccessState.isPro &&
            uiState.proAccessState.status !is ProAccessStatus.NoLease
        ) {
            OfflineLeaseStatusCard(
                proAccessState = uiState.proAccessState,
                isOnline = uiState.isOnline,
                onRefreshClick = onRefreshSubscription,
                isRefreshing = uiState.isRefreshingSubscription,
            )
        }

        if (showAnnouncement) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MmpRadius.shapeMd,
                color = colors.card,
                contentColor = colors.cardForeground,
                border = BorderStroke(1.dp, colors.clay.copy(alpha = 0.25f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = MmpSpacing.md, end = MmpSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(colors.clay.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = MmpIcons.Megaphone,
                            contentDescription = null,
                            tint = colors.clay,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Text(
                        text = "অফলাইন মৌজা ম্যাপ ও ৭২ ঘণ্টা প্রো সাপোর্ট প্রস্তুত হচ্ছে।",
                        style = typography.labelMedium,
                        color = colors.cardForeground,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = MmpSpacing.sm),
                    )
                    IconButton(
                        onClick = { showAnnouncement = false },
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            imageVector = MmpIcons.X,
                            contentDescription = "বন্ধ করুন",
                            tint = colors.mutedForeground,
                            modifier = Modifier.size(16.dp),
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
                            onClick = {
                                if (tool.badgeVariant == MmpBadgeVariant.Pro && !uiState.isPro) {
                                    onProToolBlocked(tool.title)
                                } else {
                                    onNavigateToTab(MmpBottomTab.Tools)
                                }
                            },
                            modifier = Modifier.weight(1f),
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
                    text = "সাম্প্রতিক হিসাব",
                    style = typography.titleLarge,
                    color = colors.foreground,
                )
                TextButton(
                    onClick = { onNavigateToTab(MmpBottomTab.Calculations) },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                ) {
                    Text(
                        text = "সব দেখুন",
                        style = typography.labelLarge,
                        color = colors.primary,
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MmpRadius.shapeLg,
                color = colors.card,
                contentColor = colors.cardForeground,
                border = BorderStroke(1.dp, colors.border),
                shadowElevation = if (colors.isDark) 0.dp else 1.dp,
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    recentCalculations.forEachIndexed { index, calculation ->
                        RecentCalculationRow(
                            calculation = calculation,
                            onClick = { onNavigateToTab(MmpBottomTab.Calculations) },
                        )
                        if (index < recentCalculations.lastIndex) {
                            HorizontalDivider(
                                color = colors.border,
                                modifier = Modifier.padding(horizontal = MmpSpacing.md),
                            )
                        }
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
                    text = "শীর্ষ সার্ভেয়ার",
                    style = typography.titleLarge,
                    color = colors.foreground,
                )
                TextButton(
                    onClick = { onNavigateToTab(MmpBottomTab.Surveyors) },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                ) {
                    Text(
                        text = "সব দেখুন",
                        style = typography.labelLarge,
                        color = colors.primary,
                    )
                }
            }

            topSurveyors.forEach { surveyor ->
                TopSurveyorRow(
                    surveyor = surveyor,
                    onClick = { onNavigateToTab(MmpBottomTab.Surveyors) },
                )
            }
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
    val heroStart = if (colors.isDark) colors.accent else colors.primary
    val heroEnd = if (colors.isDark) colors.card else colors.ring
    val heroBorder = if (colors.isDark) colors.primary.copy(alpha = 0.25f) else colors.primary.copy(alpha = 0f)
    val heroForeground = if (colors.isDark) colors.foreground else colors.primaryForeground
    val heroTileBg = if (colors.isDark) colors.foreground.copy(alpha = 0.08f) else colors.primaryForeground.copy(alpha = 0.14f)
    val heroTileBorder = if (colors.isDark) colors.border else colors.primaryForeground.copy(alpha = 0.18f)
    val heroCtaContainer = if (colors.isDark) colors.primary else colors.primaryForeground
    val heroCtaContent = if (colors.isDark) colors.primaryForeground else colors.primary

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (colors.isDark) 0.dp else 10.dp,
                shape = MmpRadius.shapeXl,
                ambientColor = colors.primary,
                spotColor = colors.primary,
            )
            .clip(MmpRadius.shapeXl)
            .background(Brush.linearGradient(listOf(heroStart, heroEnd)))
            .border(BorderStroke(1.dp, heroBorder), MmpRadius.shapeXl),
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        if (colors.isDark) colors.primary.copy(alpha = 0.22f) else colors.highlight.copy(alpha = 0.16f),
                        heroStart.copy(alpha = 0f),
                    ),
                    center = Offset(w * 0.88f, h * 0.18f),
                    radius = h * 0.85f,
                ),
                center = Offset(w * 0.88f, h * 0.18f),
                radius = h * 0.85f,
            )

            val strokeColor = heroForeground.copy(alpha = 0.09f)
            val gridStep = 28.dp.toPx()
            var x = gridStep
            while (x < w) {
                drawLine(
                    color = strokeColor.copy(alpha = 0.045f),
                    start = Offset(x, 0f),
                    end = Offset(x, h),
                    strokeWidth = 0.8.dp.toPx(),
                )
                x += gridStep
            }

            val plotPath = Path().apply {
                moveTo(w * 0.62f, h * 0.04f)
                lineTo(w * 0.96f, h * 0.08f)
                lineTo(w * 1.02f, h * 0.48f)
                lineTo(w * 0.78f, h * 0.68f)
                lineTo(w * 0.56f, h * 0.36f)
                close()
            }
            drawPath(
                path = plotPath,
                color = strokeColor,
                style = Stroke(width = 1.4.dp.toPx()),
            )
            drawCircle(
                color = strokeColor,
                radius = h * 0.18f,
                center = Offset(w * 0.84f, h * 0.28f),
                style = Stroke(
                    width = 1.1.dp.toPx(),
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
                        color = heroForeground.copy(alpha = 0.85f),
                    )
                    Text(
                        text = uiState.userName?.takeIf { it.isNotBlank() } ?: "মৌজা ম্যাপ প্রো",
                        style = typography.titleLarge,
                        color = heroForeground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Surface(
                    shape = MmpRadius.shapeFull,
                    color = heroTileBg,
                    contentColor = heroForeground,
                    border = BorderStroke(1.dp, heroTileBorder),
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
                                .background(if (colors.isDark) colors.primary else colors.highlight),
                        )
                        Text(
                            text = if (uiState.isOnline) "অনলাইন সিঙ্ক" else "অফলাইন রেডি",
                            style = typography.labelMedium,
                            color = heroForeground,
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
                    backgroundColor = heroTileBg,
                    borderColor = heroTileBorder,
                    foregroundColor = heroForeground,
                    modifier = Modifier.weight(1f),
                )
                HeroStatBox(
                    value = "০টি",
                    label = "মাপা প্লট",
                    backgroundColor = heroTileBg,
                    borderColor = heroTileBorder,
                    foregroundColor = heroForeground,
                    modifier = Modifier.weight(1f),
                )
                HeroStatBox(
                    value = if (uiState.isOnline) "সিঙ্কড" else "অফলাইন",
                    label = "অবস্থা",
                    backgroundColor = heroTileBg,
                    borderColor = heroTileBorder,
                    foregroundColor = heroForeground,
                    modifier = Modifier.weight(1f),
                )
            }

            Surface(
                onClick = onMeasureClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 42.dp),
                shape = MmpRadius.shapeLg,
                color = heroCtaContainer,
                contentColor = heroCtaContent,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = MmpSpacing.lg, vertical = MmpSpacing.sm),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = MmpIcons.Ruler,
                        contentDescription = null,
                        tint = heroCtaContent,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(MmpSpacing.sm))
                    Text(
                        text = "নতুন জমি মাপুন",
                        style = typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = heroCtaContent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.width(MmpSpacing.xs))
                    Icon(
                        imageVector = MmpIcons.ArrowUpRight,
                        contentDescription = null,
                        tint = heroCtaContent,
                        modifier = Modifier.size(17.dp),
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
    backgroundColor: Color,
    borderColor: Color,
    foregroundColor: Color,
    modifier: Modifier = Modifier,
) {
    val typography = MmpTheme.typography

    Column(
        modifier = modifier
            .clip(MmpRadius.shapeMd)
            .background(backgroundColor)
            .border(
                BorderStroke(1.dp, borderColor),
                MmpRadius.shapeMd,
            )
            .padding(horizontal = MmpSpacing.sm, vertical = MmpSpacing.sm),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = value,
            style = typography.monoValue,
            color = foregroundColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = label,
            style = typography.labelMedium,
            color = foregroundColor.copy(alpha = 0.85f),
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

    Surface(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = 38.dp),
        shape = MmpRadius.shapeMd,
        color = colors.card,
        contentColor = colors.cardForeground,
        border = BorderStroke(1.dp, colors.border),
        shadowElevation = if (colors.isDark) 0.dp else 1.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = MmpSpacing.sm, vertical = MmpSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(13.dp),
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = colors.cardForeground,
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

    Surface(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
        shape = MmpRadius.shapeLg,
        color = colors.card,
        contentColor = colors.cardForeground,
        border = BorderStroke(1.dp, colors.border),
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
                        .size(38.dp)
                        .clip(MmpRadius.shapeMd)
                        .background(tool.accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = tool.icon,
                        contentDescription = null,
                        tint = tool.accentColor,
                        modifier = Modifier.size(20.dp),
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    MmpBadge(
                        text = tool.badgeText,
                        variant = tool.badgeVariant,
                    )
                    Icon(
                        imageVector = MmpIcons.ArrowUpRight,
                        contentDescription = null,
                        tint = colors.mutedForeground,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(MmpSpacing.sm))

            Text(
                text = tool.title,
                style = typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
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
private fun RecentCalculationRow(
    calculation: HomeCalculationPreview,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 60.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = MmpSpacing.md, vertical = MmpSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.md),
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(MmpRadius.shapeMd)
                .background(calculation.accentColor.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = calculation.icon,
                contentDescription = null,
                tint = calculation.accentColor,
                modifier = Modifier.size(19.dp),
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = calculation.title,
                style = typography.titleMedium,
                color = colors.cardForeground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = calculation.meta,
                style = typography.labelMedium,
                color = colors.mutedForeground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = calculation.resultValue,
                style = typography.monoValue,
                color = calculation.accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(colors.primary),
                )
                Text(
                    text = calculation.statusLabel,
                    style = typography.labelMedium,
                    color = colors.primary,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun TopSurveyorRow(
    surveyor: HomeSurveyorPreview,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val goldAccent = if (colors.isDark) colors.gold else colors.goldForeground
    val rainbowRing = Brush.sweepGradient(
        listOf(
            colors.primary,
            colors.blueprint,
            colors.plum,
            colors.clay,
            colors.gold,
            colors.primary,
        ),
    )

    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
        shape = MmpRadius.shapeLg,
        color = colors.card,
        contentColor = colors.cardForeground,
        border = BorderStroke(1.dp, colors.border),
        shadowElevation = if (colors.isDark) 0.dp else 1.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MmpSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.md),
        ) {
            if (surveyor.isPro) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(rainbowRing)
                        .padding(2.dp)
                        .clip(CircleShape)
                        .background(colors.card)
                        .padding(1.5.dp)
                        .clip(CircleShape)
                        .background(surveyor.accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = surveyor.initial,
                        style = typography.titleMedium,
                        color = surveyor.accentColor,
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(surveyor.accentColor.copy(alpha = 0.14f))
                        .border(
                            BorderStroke(1.dp, surveyor.accentColor.copy(alpha = 0.25f)),
                            CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = surveyor.initial,
                        style = typography.titleMedium,
                        color = surveyor.accentColor,
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = surveyor.name,
                        style = typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.cardForeground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Icon(
                        imageVector = MmpIcons.BadgeCheck,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(15.dp),
                    )
                    if (surveyor.isPro) {
                        MmpBadge(
                            text = "প্রো",
                            variant = MmpBadgeVariant.BestOffer,
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Icon(
                            imageVector = MmpIcons.MapPin,
                            contentDescription = null,
                            tint = colors.mutedForeground,
                            modifier = Modifier.size(12.dp),
                        )
                        Text(
                            text = surveyor.district,
                            style = typography.labelMedium,
                            color = colors.mutedForeground,
                            maxLines = 1,
                        )
                    }
                    Text(
                        text = "•",
                        style = typography.labelMedium,
                        color = colors.mutedForeground,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Icon(
                            imageVector = MmpIcons.Briefcase,
                            contentDescription = null,
                            tint = colors.mutedForeground,
                            modifier = Modifier.size(12.dp),
                        )
                        Text(
                            text = surveyor.experience,
                            style = typography.labelMedium,
                            color = colors.mutedForeground,
                            maxLines = 1,
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Icon(
                    imageVector = MmpIcons.StarFilled,
                    contentDescription = null,
                    tint = goldAccent,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = surveyor.rating,
                    style = typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.cardForeground,
                    maxLines = 1,
                )
                Text(
                    text = "(${surveyor.reviewCount})",
                    style = typography.labelMedium,
                    color = colors.mutedForeground,
                    maxLines = 1,
                )
            }
        }
    }
}
