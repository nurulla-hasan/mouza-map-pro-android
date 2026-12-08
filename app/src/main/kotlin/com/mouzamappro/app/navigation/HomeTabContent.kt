package com.mouzamappro.app.navigation

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mouzamappro.app.MainUiState
import com.mouzamappro.core.designsystem.common.PagePadding
import com.mouzamappro.core.designsystem.common.PageWrapper
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Badge
import com.mouzamappro.core.designsystem.ui.BadgeSize
import com.mouzamappro.core.designsystem.ui.BadgeVariant
import com.mouzamappro.core.offline.ProAccessStatus
import com.mouzamappro.feature.broadcast.domain.BroadcastAnnouncement
import com.mouzamappro.feature.broadcast.presentation.BroadcastBanner
import com.mouzamappro.feature.subscription.presentation.OfflineLeaseStatusCard

private data class HomeToolShortcut(
    val title: String,
    val subtitle: String,
    val accentColor: Color,
    val icon: ImageVector,
    val badgeVariant: BadgeVariant,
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
    val tagline: String,
    val district: String,
    val experience: String,
    val rating: String,
    val reviewCount: String,
    val isPro: Boolean,
    val accentColor: Color,
    val specialties: List<String>,
)

/** Flagship web-grade Bengali Home Dashboard Shell for Mouza Map Pro. */
@Composable
fun HomeTabContent(
    uiState: MainUiState,
    onNavigateToTab: (MmpBottomTab) -> Unit,
    onOpenPricing: () -> Unit,
    onProToolBlocked: (String) -> Unit,
    onRefreshSubscription: () -> Unit,
    onBroadcastBannerClick: (BroadcastAnnouncement) -> Unit = {},
    onDismissBroadcastBanner: (BroadcastAnnouncement) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors

    val popularTools = listOf(
        HomeToolShortcut(
            title = "জমি পরিমাপ",
            subtitle = "প্লট ও স্কেল মাপ",
            accentColor = colors.primary,
            icon = MmpIcons.Ruler,
            badgeVariant = BadgeVariant.Pro,
            badgeText = "PRO",
        ),
        HomeToolShortcut(
            title = "মৌজা জিও-ম্যাপ",
            subtitle = "কেএমজেড ও স্যাটেলাইট",
            accentColor = colors.blueprint,
            icon = MmpIcons.MapPinned,
            badgeVariant = BadgeVariant.Pro,
            badgeText = "PRO",
        ),
        HomeToolShortcut(
            title = "প্যান্টাগ্রাফ",
            subtitle = "সাবেক ও হাল তুলনা",
            accentColor = colors.clay,
            icon = MmpIcons.Layers,
            badgeVariant = BadgeVariant.Free,
            badgeText = "ফ্রি",
        ),
        HomeToolShortcut(
            title = "বণ্টক ও ভাগ",
            subtitle = "হিস্যা অনুযায়ী ভাগ",
            accentColor = colors.plum,
            icon = MmpIcons.Grid2x2Plus,
            badgeVariant = BadgeVariant.Pro,
            badgeText = "PRO",
        ),
        HomeToolShortcut(
            title = "উত্তরাধিকার",
            subtitle = "ফারায়েজ ও বণ্টন",
            accentColor = if (colors.isDark) colors.gold else colors.goldForeground,
            icon = MmpIcons.Scale,
            badgeVariant = BadgeVariant.Free,
            badgeText = "ফ্রি",
        ),
        HomeToolShortcut(
            title = "একক রূপান্তর",
            subtitle = "শতক, কাঠা ও একর",
            accentColor = colors.chart4,
            icon = MmpIcons.ArrowLeftRight,
            badgeVariant = BadgeVariant.Free,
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
            tagline = "ডিজিটাল সার্ভেয়ার ও অভিজ্ঞ জমি পরিমাপক",
            district = "ঢাকা",
            experience = "৮ বছর",
            rating = "৪.৯",
            reviewCount = "২৪",
            isPro = true,
            accentColor = colors.primary,
            specialties = listOf("পরিমাপ রিপোর্ট", "মৌজা ম্যাপ", "+৪ আরও"),
        ),
        HomeSurveyorPreview(
            name = "আব্দুল করিম সার্ভেয়ার",
            initial = "ক",
            tagline = "সিএস ও বিএস নকশা বিশ্লেষক ও ম্যাপ কনসালটেন্ট",
            district = "চট্টগ্রাম",
            experience = "১১ বছর",
            rating = "৪.৮",
            reviewCount = "১৮",
            isPro = true,
            accentColor = colors.plum,
            specialties = listOf("বণ্টননামা ও ভাগ", "খতিয়ান যাচাই", "+৩ আরও"),
        ),
        HomeSurveyorPreview(
            name = "তানভীর আহমেদ",
            initial = "ত",
            tagline = "ফিল্ড লেআউট ও কেএমজেড জিও-ম্যাপ বিশেষজ্ঞ",
            district = "রাজশাহী",
            experience = "৬ বছর",
            rating = "৪.৮",
            reviewCount = "১২",
            isPro = false,
            accentColor = colors.clay,
            specialties = listOf("ডিজিটাল প্লট মাপ", "সীমানা নির্ধারণ", "+২ আরও"),
        ),
    )

    val heroSlides = listOf(
        HomeHeroSlide(
            eyebrow = "নতুন ফিচার",
            title = "মৌজা জিও-ম্যাপ",
            subtitle = "কেএমজেড, খতিয়ান ও স্যাটেলাইট লেয়ার একসাথে দেখুন নিখুঁতভাবে।",
            ctaLabel = "ম্যাপ খুলুন",
            icon = MmpIcons.MapPinned,
            accent = colors.blueprint,
            badgeText = "PRO",
            badgeVariant = BadgeVariant.Pro,
        ),
        HomeHeroSlide(
            eyebrow = "সবচেয়ে জনপ্রিয়",
            title = "জমি পরিমাপ",
            subtitle = "প্লট আঁকুন, স্কেল ক্যালিব্রেট করুন এবং শতকে হিসাব নিন।",
            ctaLabel = "মাপ শুরু করুন",
            icon = MmpIcons.Ruler,
            accent = colors.primary,
            badgeText = "ফ্রি",
            badgeVariant = BadgeVariant.Free,
        ),
        HomeHeroSlide(
            eyebrow = "দ্রুত হিসাব",
            title = "বণ্টক ও ভাগ",
            subtitle = "হিস্যা অনুযায়ী জমি ভাগ করুন নিখুঁত জ্যামিতিতে।",
            ctaLabel = "বণ্টন করুন",
            icon = MmpIcons.Grid2x2Plus,
            accent = colors.clay,
            badgeText = "PRO",
            badgeVariant = BadgeVariant.Pro,
        ),
    )

    PageWrapper(
        modifier = modifier.fillMaxSize(),
        padding = PagePadding.Compact,
        scrollable = true,
        sectionSpacing = MmpSpacing.xl,
    ) {
        val bannerBroadcast = uiState.latestBannerBroadcast
        if (bannerBroadcast != null) {
            BroadcastBanner(
                announcement = bannerBroadcast,
                onClick = { onBroadcastBannerClick(bannerBroadcast) },
                onDismiss = { onDismissBroadcastBanner(bannerBroadcast) },
            )
        }

        HomeHeroSlider(
            slides = heroSlides,
            onSlideClick = { slide ->
                if (slide.badgeVariant == BadgeVariant.Pro && !uiState.isPro) {
                    onProToolBlocked(slide.title)
                } else {
                    onNavigateToTab(MmpBottomTab.Tools)
                }
            },
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            HomeSectionHeader(
                title = "জনপ্রিয় সার্ভে টুলস",
                icon = MmpIcons.Compass,
                iconTint = colors.clay,
                actionText = "সব দেখুন (১১)",
                onActionClick = { onNavigateToTab(MmpBottomTab.Tools) },
            )

            popularTools.chunked(2).forEach { rowTools ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                ) {
                    rowTools.forEach { tool ->
                        ToolShortcutCard(
                            tool = tool,
                            onClick = {
                                if (tool.badgeVariant == BadgeVariant.Pro && !uiState.isPro) {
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

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            HomeSectionHeader(
                title = "সংরক্ষিত হিসাব",
                icon = MmpIcons.FileText,
                iconTint = colors.blueprint,
                actionText = "সব দেখুন",
                useChevron = true,
                onActionClick = { onNavigateToTab(MmpBottomTab.Calculations) },
            )

            if (!uiState.isAuthenticated) {
                LoginProjectsCalloutCard(
                    onClick = { onNavigateToTab(MmpBottomTab.Profile) },
                )
            } else {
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

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            HomeSectionHeader(
                title = "ভেরিফাইড সার্ভেয়ার",
                icon = MmpIcons.BadgeCheck,
                iconTint = colors.primary,
                actionText = "সব দেখুন",
                onActionClick = { onNavigateToTab(MmpBottomTab.Surveyors) },
            )

            topSurveyors.forEach { surveyor ->
                TopSurveyorRow(
                    surveyor = surveyor,
                    onClick = { onNavigateToTab(MmpBottomTab.Surveyors) },
                )
            }
        }
    }
}

@Composable
private fun HomeSectionHeader(
    title: String,
    icon: ImageVector,
    iconTint: Color,
    actionText: String,
    onActionClick: () -> Unit,
    useChevron: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(17.dp),
            )
            Text(
                text = title,
                style = typography.labelLarge.copy(
                    fontSize = 15.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = colors.foreground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Row(
            modifier = Modifier
                .clip(MmpRadius.shapeSm)
                .clickable(onClick = onActionClick)
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = actionText,
                style = typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.primary,
                maxLines = 1,
            )
            Icon(
                imageVector = if (useChevron) {
                    Icons.Outlined.ChevronRight
                } else {
                    Icons.AutoMirrored.Outlined.ArrowForward
                },
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(14.dp),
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
        border = BorderStroke(1.dp, tool.accentColor.copy(alpha = 0.22f)),
        shadowElevation = if (colors.isDark) 0.dp else 1.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(MmpRadius.shapeMd)
                    .background(tool.accentColor.copy(alpha = 0.14f))
                    .border(
                        BorderStroke(1.dp, tool.accentColor.copy(alpha = 0.26f)),
                        MmpRadius.shapeMd,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = tool.icon,
                    contentDescription = null,
                    tint = tool.accentColor,
                    modifier = Modifier.size(18.dp),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = tool.title,
                        style = typography.labelLarge.copy(
                            fontSize = 13.sp,
                            lineHeight = 16.sp,
                        ),
                        fontWeight = FontWeight.Bold,
                        color = colors.cardForeground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (tool.badgeVariant == BadgeVariant.Pro) {
                        Surface(
                            shape = MmpRadius.shapeSm,
                            color = tool.accentColor.copy(alpha = 0.14f),
                        ) {
                            Text(
                                text = tool.badgeText,
                                style = typography.labelMedium.copy(
                                    fontSize = 9.sp,
                                    lineHeight = 11.sp,
                                ),
                                fontWeight = FontWeight.Bold,
                                color = tool.accentColor,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                            )
                        }
                    }
                }

                Text(
                    text = tool.subtitle,
                    style = typography.labelMedium.copy(
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                    ),
                    color = colors.mutedForeground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun LoginProjectsCalloutCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val borderColor = colors.border

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(MmpRadius.shapeLg)
            .background(colors.card)
            .drawBehind {
                val radiusPx = 12.dp.toPx()
                drawRoundRect(
                    color = borderColor,
                    cornerRadius = CornerRadius(radiusPx, radiusPx),
                    style = Stroke(
                        width = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f),
                    ),
                )
            }
            .clickable(onClick = onClick)
            .padding(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(MmpRadius.shapeMd)
                    .background(colors.blueprint.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = MmpIcons.FileText,
                    contentDescription = null,
                    tint = colors.blueprint,
                    modifier = Modifier.size(18.dp),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = "আপনার প্রজেক্ট দেখতে লগইন করুন",
                    style = typography.labelLarge.copy(
                        fontSize = 13.5.sp,
                        lineHeight = 17.sp,
                    ),
                    fontWeight = FontWeight.Bold,
                    color = colors.cardForeground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "ক্লাউডে সংরক্ষিত সমস্ত দাগ ও পরিমাপের হিসাব পেতে সাইন ইন করুন।",
                    style = typography.labelMedium.copy(
                        fontSize = 11.5.sp,
                        lineHeight = 15.sp,
                    ),
                    color = colors.mutedForeground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = colors.mutedForeground,
                modifier = Modifier.size(18.dp),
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
            .defaultMinSize(minHeight = 52.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = MmpSpacing.md, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(MmpRadius.shapeMd)
                .background(calculation.accentColor.copy(alpha = 0.18f))
                .border(
                    BorderStroke(1.dp, calculation.accentColor.copy(alpha = 0.28f)),
                    MmpRadius.shapeMd,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = calculation.icon,
                contentDescription = null,
                tint = calculation.accentColor,
                modifier = Modifier.size(17.dp),
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = calculation.title,
                style = typography.labelLarge.copy(
                    fontSize = 13.sp,
                    lineHeight = 16.sp,
                ),
                fontWeight = FontWeight.SemiBold,
                color = colors.cardForeground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = colors.mutedForeground,
                    modifier = Modifier.size(12.dp),
                )
                Text(
                    text = calculation.meta,
                    style = typography.labelMedium.copy(
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                    ),
                    color = colors.mutedForeground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = calculation.resultValue,
                style = typography.monoSmall,
                fontWeight = FontWeight.Bold,
                color = calculation.accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.CloudDone,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(12.dp),
                )
                Text(
                    text = calculation.statusLabel,
                    style = typography.labelMedium.copy(
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                    ),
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
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top,
            ) {
                if (surveyor.isPro) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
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
                            style = typography.labelLarge,
                            color = surveyor.accentColor,
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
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
                            style = typography.labelLarge,
                            color = surveyor.accentColor,
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = surveyor.name,
                            style = typography.labelLarge.copy(
                                fontSize = 13.5.sp,
                                lineHeight = 17.sp,
                            ),
                            fontWeight = FontWeight.Bold,
                            color = colors.cardForeground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        Icon(
                            imageVector = MmpIcons.BadgeCheck,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(14.dp),
                        )
                        if (surveyor.isPro) {
                            Badge(
                                text = "প্রো",
                                variant = BadgeVariant.Highlight,
                                size = BadgeSize.Sm,
                            )
                        }
                    }

                    Text(
                        text = surveyor.tagline,
                        style = typography.labelMedium.copy(
                            fontSize = 11.5.sp,
                            lineHeight = 15.sp,
                        ),
                        color = colors.mutedForeground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Icon(
                                imageVector = MmpIcons.MapPin,
                                contentDescription = null,
                                tint = colors.blueprint,
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                text = surveyor.district,
                                style = typography.labelMedium.copy(
                                    fontSize = 11.5.sp,
                                    lineHeight = 14.sp,
                                ),
                                color = colors.mutedForeground,
                                maxLines = 1,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Icon(
                                imageVector = MmpIcons.Briefcase,
                                contentDescription = null,
                                tint = colors.clay,
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                text = surveyor.experience,
                                style = typography.labelMedium.copy(
                                    fontSize = 11.5.sp,
                                    lineHeight = 14.sp,
                                ),
                                color = colors.mutedForeground,
                                maxLines = 1,
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Icon(
                        imageVector = MmpIcons.StarFilled,
                        contentDescription = null,
                        tint = goldAccent,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = surveyor.rating,
                        style = typography.monoSmall.copy(
                            fontSize = 12.sp,
                            lineHeight = 15.sp,
                        ),
                        fontWeight = FontWeight.Bold,
                        color = colors.cardForeground,
                        maxLines = 1,
                    )
                    Text(
                        text = "(${surveyor.reviewCount})",
                        style = typography.labelMedium.copy(
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                        ),
                        color = colors.mutedForeground,
                        maxLines = 1,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                surveyor.specialties.forEachIndexed { index, spec ->
                    val isFirst = index == 0
                    Surface(
                        shape = MmpRadius.shapeSm,
                        color = if (isFirst) surveyor.accentColor.copy(alpha = 0.10f) else colors.secondary,
                        border = BorderStroke(
                            0.5.dp,
                            if (isFirst) surveyor.accentColor.copy(alpha = 0.25f) else colors.border,
                        ),
                    ) {
                        Text(
                            text = spec,
                            style = typography.labelMedium.copy(
                                fontSize = 10.5.sp,
                                lineHeight = 13.sp,
                            ),
                            fontWeight = if (isFirst) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (isFirst) surveyor.accentColor else colors.secondaryForeground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        )
                    }
                }
            }
        }
    }
}
