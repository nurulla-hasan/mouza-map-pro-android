package com.mouzamappro.app.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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

/** Flagship web-grade Bengali Home Dashboard Shell for Mouza Map Pro. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTabContent(
    uiState: MainUiState,
    homeState: HomeUiState,
    onNavigateToTab: (MmpBottomTab) -> Unit,
    onOpenUnitConverter: () -> Unit = {},
    onOpenBontokSheet: () -> Unit = {},
    onRequireLogin: () -> Unit,
    onOpenPricing: () -> Unit,
    onProToolBlocked: (String) -> Unit,
    onRefreshSubscription: () -> Unit,
    onSurveyorClick: (String) -> Unit,
    onRefreshHome: () -> Unit,
    onBroadcastBannerClick: (BroadcastAnnouncement) -> Unit = {},
    onDismissBroadcastBanner: (BroadcastAnnouncement) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors

    val popularTools = remember(colors) {
        listOf(
            HomeToolShortcut(
                title = "জমি পরিমাপ",
                subtitle = "পলিগন ও শতক হিসাব",
                accentColor = colors.primary,
                icon = MmpIcons.Ruler,
                badgeVariant = BadgeVariant.Pro,
                badgeText = "PRO",
            ),
            HomeToolShortcut(
                title = "কেএমজেড মেকার",
                subtitle = "জিওরেফারেন্স ও KMZ",
                accentColor = colors.clay,
                icon = MmpIcons.MapPinned,
                badgeVariant = BadgeVariant.Pro,
                badgeText = "PRO",
            ),
            HomeToolShortcut(
                title = "প্যান্টাগ্রাফ",
                subtitle = "CS ও RS ম্যাপ তুলনা",
                accentColor = colors.plum,
                icon = MmpIcons.Layers,
                badgeVariant = BadgeVariant.Pro,
                badgeText = "PRO",
            ),
            HomeToolShortcut(
                title = "সরেজমিন মাপ",
                subtitle = "মাঠের ফিতা ও ত্রিভুজ",
                accentColor = colors.blueprint,
                icon = MmpIcons.Compass,
                badgeVariant = BadgeVariant.Free,
                badgeText = "ফ্রি",
            ),
            HomeToolShortcut(
                title = "বণ্টক ও চিঠা",
                subtitle = "অংশ বণ্টন ও চিঠা শিট",
                accentColor = if (colors.isDark) colors.gold else colors.goldForeground,
                icon = MmpIcons.Grid2x2Plus,
                badgeVariant = BadgeVariant.Free,
                badgeText = "ফ্রি",
            ),
            HomeToolShortcut(
                title = "একক রূপান্তর",
                subtitle = "শতক, কাঠা ও বিঘা",
                accentColor = colors.chart4,
                icon = MmpIcons.ArrowLeftRight,
                badgeVariant = BadgeVariant.Free,
                badgeText = "ফ্রি",
            ),
        )
    }

    val calculationAccents = remember(colors) {
        listOf(colors.primary, colors.clay, colors.blueprint)
    }
    val surveyorAccents = remember(colors) {
        listOf(colors.primary, colors.plum, colors.clay)
    }

    val heroSlides = remember(colors) {
        listOf(
            HomeHeroSlide(
                eyebrow = "সবচেয়ে জনপ্রিয়",
                title = "জমি পরিমাপ স্টুডিও",
                subtitle = "পলিগন আঁকুন, স্কেল ক্যালিব্রেট করুন এবং শতক-কাঠায় নিখুঁত হিসাব নিন।",
                ctaLabel = "মাপ শুরু করুন",
                icon = MmpIcons.Ruler,
                accent = colors.primary,
                accentForeground = colors.primaryForeground,
                eyebrowVariant = BadgeVariant.Primary,
                badgeText = "PRO",
                badgeVariant = BadgeVariant.Pro,
            ),
            HomeHeroSlide(
                eyebrow = "মাঠের ফ্রি টুল",
                title = "সরেজমিন মাপ",
                subtitle = "ফিতা বা চেইনের মাপে ত্রিভুজ ও বাঁকা আইলের নকশা এঁকে জমি ভাগ করুন।",
                ctaLabel = "শুরু করুন",
                icon = MmpIcons.Compass,
                accent = colors.blueprint,
                accentForeground = colors.blueprintForeground,
                eyebrowVariant = BadgeVariant.Blueprint,
                badgeText = "ফ্রি",
                badgeVariant = BadgeVariant.Free,
            ),
            HomeHeroSlide(
                eyebrow = "জিও স্টুডিও",
                title = "কেএমজেড ও জিও-ম্যাপ",
                subtitle = "মৌজা ম্যাপ জিওরেফারেন্স করে গুগল আর্থের জন্য KMZ ফাইল তৈরি করুন।",
                ctaLabel = "ম্যাপ খুলুন",
                icon = MmpIcons.MapPinned,
                accent = colors.clay,
                accentForeground = colors.clayForeground,
                eyebrowVariant = BadgeVariant.Clay,
                badgeText = "PRO",
                badgeVariant = BadgeVariant.Pro,
            ),
        )
    }

    PullToRefreshBox(
        isRefreshing = homeState.isRefreshing,
        onRefresh = onRefreshHome,
        modifier = modifier.fillMaxSize(),
    ) {
        PageWrapper(
            modifier = Modifier.fillMaxSize(),
            padding = PagePadding.Compact,
            scrollable = true,
            sectionSpacing = MmpSpacing.lg + MmpSpacing.xs,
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

            Column(verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm)) {
                HomeSectionHeader(
                    title = "জনপ্রিয় সার্ভে টুলস",
                    icon = MmpIcons.Compass,
                    iconTint = colors.clay,
                    actionText = "সব দেখুন (১২)",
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
                                    when {
                                        tool.title == "একক রূপান্তর" -> onOpenUnitConverter()
                                        tool.title == "বণ্টক ও চিঠা" -> onOpenBontokSheet()
                                        tool.badgeVariant == BadgeVariant.Pro && !uiState.isPro ->
                                            onProToolBlocked(tool.title)
                                        else -> onNavigateToTab(MmpBottomTab.Tools)
                                    }
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm)) {
                HomeSectionHeader(
                    title = "সংরক্ষিত হিসাব",
                    icon = MmpIcons.FileText,
                    iconTint = colors.blueprint,
                    actionText = "সব দেখুন",
                    useChevron = true,
                    onActionClick = { onNavigateToTab(MmpBottomTab.Calculations) },
                )

                when {
                    !uiState.isAuthenticated -> {
                        LoginProjectsCalloutCard(
                            onClick = onRequireLogin,
                        )
                    }

                    homeState.recentCalculations.isEmpty() -> {
                        HomeDashedCalloutCard(
                            icon = MmpIcons.FileText,
                            iconTint = colors.blueprint,
                            title = "এখনো কোনো হিসাব সংরক্ষিত নেই",
                            subtitle = "নতুন জমি পরিমাপ শুরু করলে আপনার হিসাব এখানে দেখতে পাবেন।",
                            onClick = { onNavigateToTab(MmpBottomTab.Tools) },
                        )
                    }

                    else -> {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MmpRadius.shapeLg,
                            color = colors.card,
                            contentColor = colors.cardForeground,
                            border = BorderStroke(1.dp, colors.border),
                            shadowElevation = if (colors.isDark) 0.dp else 1.dp,
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                homeState.recentCalculations.forEachIndexed { index, calculation ->
                                    RecentCalculationRow(
                                        calculation = calculation,
                                        accentColor = calculationAccents[index % calculationAccents.size],
                                        icon = MmpIcons.Ruler,
                                        onClick = { onNavigateToTab(MmpBottomTab.Calculations) },
                                    )
                                    if (index < homeState.recentCalculations.lastIndex) {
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

            Column(verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm)) {
                HomeSectionHeader(
                    title = "ভেরিফাইড সার্ভেয়ার",
                    icon = MmpIcons.BadgeCheck,
                    iconTint = colors.primary,
                    actionText = "সব দেখুন",
                    onActionClick = { onNavigateToTab(MmpBottomTab.Surveyors) },
                )

                when {
                    homeState.isLoadingSurveyors && homeState.topSurveyors.isEmpty() -> {
                        repeat(2) {
                            TopSurveyorSkeletonCard()
                        }
                    }

                    homeState.topSurveyors.isEmpty() && homeState.surveyorsErrorMessage != null -> {
                        HomeDashedCalloutCard(
                            icon = MmpIcons.BadgeCheck,
                            iconTint = colors.destructive,
                            title = "সার্ভেয়ার তালিকা লোড করা যায়নি",
                            subtitle = homeState.surveyorsErrorMessage,
                            onClick = onRefreshHome,
                        )
                    }

                    homeState.topSurveyors.isEmpty() -> {
                        HomeDashedCalloutCard(
                            icon = MmpIcons.BadgeCheck,
                            iconTint = colors.primary,
                            title = "এখনো কোনো সার্ভেয়ার পাওয়া যায়নি",
                            subtitle = "সার্ভেয়ার ডিরেক্টরি দেখতে ট্যাপ করুন অথবা রিফ্রেশ করুন।",
                            onClick = { onNavigateToTab(MmpBottomTab.Surveyors) },
                        )
                    }

                    else -> {
                        homeState.topSurveyors.forEachIndexed { index, surveyor ->
                            TopSurveyorRow(
                                surveyor = surveyor,
                                accentColor = surveyorAccents[index % surveyorAccents.size],
                                onClick = { onSurveyorClick(surveyor.slug) },
                            )
                        }
                    }
                }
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
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(17.dp),
            )
            Text(
                text = title,
                style = typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.foreground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Row(
            modifier = Modifier
                .clip(MmpRadius.shapeSm)
                .clickable(role = Role.Button, onClick = onActionClick)
                .padding(horizontal = MmpSpacing.xs, vertical = MmpSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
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
                .padding(MmpSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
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
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs / 2),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                ) {
                    Text(
                        text = tool.title,
                        style = typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.cardForeground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (tool.badgeVariant == BadgeVariant.Pro) {
                        Badge(
                            text = tool.badgeText,
                            variant = tool.badgeVariant,
                            size = BadgeSize.Xs,
                        )
                    }
                }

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
}

@Composable
private fun LoginProjectsCalloutCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    HomeDashedCalloutCard(
        icon = MmpIcons.FileText,
        iconTint = MmpTheme.colors.blueprint,
        title = "আপনার প্রজেক্ট দেখতে লগইন করুন",
        subtitle = "ক্লাউডে সংরক্ষিত সমস্ত দাগ ও পরিমাপের হিসাব পেতে সাইন ইন করুন।",
        onClick = onClick,
        modifier = modifier,
    )
}

@Composable
private fun HomeDashedCalloutCard(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val borderColor = colors.border

    Box(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(MmpRadius.shapeLg)
            .background(colors.card)
            .drawBehind {
                val radiusPx = MmpRadius.lg.toPx()
                drawRoundRect(
                    color = borderColor,
                    cornerRadius = CornerRadius(radiusPx, radiusPx),
                    style = Stroke(
                        width = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f),
                    ),
                )
            }
            .clickable(role = Role.Button, onClick = onClick)
            .padding(MmpSpacing.md),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.md),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(MmpRadius.shapeMd)
                    .background(iconTint.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs / 2),
            ) {
                Text(
                    text = title,
                    style = typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.cardForeground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = typography.labelMedium,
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
