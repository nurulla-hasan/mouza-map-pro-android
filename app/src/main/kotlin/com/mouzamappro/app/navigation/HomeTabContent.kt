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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.rememberAsyncImagePainter
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.mouzamappro.app.MainUiState
import com.mouzamappro.core.database.SyncStatus
import com.mouzamappro.core.database.entity.CalculationEntity
import com.mouzamappro.core.designsystem.common.BengaliNumberFormatter
import com.mouzamappro.core.designsystem.common.PagePadding
import com.mouzamappro.core.designsystem.common.PageWrapper
import com.mouzamappro.core.designsystem.common.RelativeTimeFormatter
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Avatar
import com.mouzamappro.core.designsystem.ui.AvatarFallback
import com.mouzamappro.core.designsystem.ui.AvatarImage
import com.mouzamappro.core.designsystem.ui.AvatarSize
import com.mouzamappro.core.designsystem.ui.Badge
import com.mouzamappro.core.designsystem.ui.BadgeSize
import com.mouzamappro.core.designsystem.ui.BadgeVariant
import com.mouzamappro.core.designsystem.ui.Skeleton
import com.mouzamappro.core.designsystem.ui.SkeletonCircle
import com.mouzamappro.core.offline.ProAccessStatus
import com.mouzamappro.feature.broadcast.domain.BroadcastAnnouncement
import com.mouzamappro.feature.broadcast.presentation.BroadcastBanner
import com.mouzamappro.feature.subscription.presentation.OfflineLeaseStatusCard
import com.mouzamappro.feature.surveyor.domain.PublicSurveyor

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

    val popularTools = listOf(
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

    val calculationAccents = listOf(colors.primary, colors.clay, colors.blueprint)
    val surveyorAccents = listOf(colors.primary, colors.plum, colors.clay)

    val heroSlides = listOf(
        HomeHeroSlide(
            eyebrow = "সবচেয়ে জনপ্রিয়",
            title = "জমি পরিমাপ স্টুডিও",
            subtitle = "পলিগন আঁকুন, স্কেল ক্যালিব্রেট করুন এবং শতক-কাঠায় নিখুঁত হিসাব নিন।",
            ctaLabel = "মাপ শুরু করুন",
            icon = MmpIcons.Ruler,
            accent = colors.primary,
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
            badgeText = "PRO",
            badgeVariant = BadgeVariant.Pro,
        ),
    )

    PullToRefreshBox(
        isRefreshing = homeState.isRefreshing,
        onRefresh = onRefreshHome,
        modifier = modifier.fillMaxSize(),
    ) {
        PageWrapper(
            modifier = Modifier.fillMaxSize(),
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

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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

                    !homeState.isLoadingSurveyors && homeState.topSurveyors.isEmpty() -> {
                        HomeDashedCalloutCard(
                            icon = MmpIcons.BadgeCheck,
                            iconTint = colors.primary,
                            title = "সার্ভেয়ার তালিকা লোড করা যায়নি",
                            subtitle = "ইন্টারনেট সংযোগ চালু করে পুনরায় চেষ্টা করুন।",
                            onClick = onRefreshHome,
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
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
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
                    text = subtitle,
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
    calculation: CalculationEntity,
    accentColor: Color,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val sourceLabel = calculation.mapName?.takeIf { it.isNotBlank() } ?: calculation.scaleType
    val timeLabel = RelativeTimeFormatter.formatEpochMillis(calculation.updatedAt)
    val shotokLabel =
        "${BengaliNumberFormatter.formatDecimal(calculation.totalShotok, maxDecimals = 2, minDecimals = 2)} শতক"

    val (statusLabel, statusColor, statusIcon) = when (calculation.syncStatus) {
        SyncStatus.SYNCED -> Triple("সিঙ্কড", colors.primary, Icons.Outlined.CloudDone)
        SyncStatus.PENDING_CREATE,
        SyncStatus.PENDING_UPDATE,
        SyncStatus.PENDING_DELETE -> Triple("সিঙ্ক বাকি", colors.clay, Icons.Outlined.CloudUpload)
        SyncStatus.FAILED_NEEDS_RECOVERY -> Triple("কনফ্লিক্ট", colors.destructive, Icons.Outlined.ErrorOutline)
    }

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
                .background(accentColor.copy(alpha = 0.18f))
                .border(
                    BorderStroke(1.dp, accentColor.copy(alpha = 0.28f)),
                    MmpRadius.shapeMd,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(17.dp),
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = calculation.name,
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
                    text = "$sourceLabel • $timeLabel",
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
                text = shotokLabel,
                style = typography.monoSmall,
                fontWeight = FontWeight.Bold,
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Icon(
                    imageVector = statusIcon,
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(12.dp),
                )
                Text(
                    text = statusLabel,
                    style = typography.labelMedium.copy(
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                    ),
                    color = statusColor,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun TopSurveyorSkeletonCard(modifier: Modifier = Modifier) {
    val colors = MmpTheme.colors

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MmpRadius.shapeLg,
        color = colors.card,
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
                SkeletonCircle(size = 44.dp)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Skeleton(
                        modifier = Modifier
                            .fillMaxWidth(0.55f)
                            .height(14.dp),
                    )
                    Skeleton(
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .height(12.dp),
                    )
                    Skeleton(
                        modifier = Modifier
                            .fillMaxWidth(0.45f)
                            .height(12.dp),
                    )
                }
                Skeleton(
                    modifier = Modifier
                        .width(42.dp)
                        .height(14.dp),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Skeleton(
                    modifier = Modifier
                        .width(72.dp)
                        .height(20.dp),
                    shape = MmpRadius.shapeSm,
                )
                Skeleton(
                    modifier = Modifier
                        .width(84.dp)
                        .height(20.dp),
                    shape = MmpRadius.shapeSm,
                )
            }
        }
    }
}

@Composable
private fun TopSurveyorRow(
    surveyor: PublicSurveyor,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val context = LocalContext.current
    val goldAccent = if (colors.isDark) colors.gold else colors.goldForeground

    val initial = surveyor.name.trim().firstOrNull()?.toString() ?: "স"
    val trimmedUrl = surveyor.imageUrl?.trim()?.takeIf { it.isNotEmpty() }
    var imageLoadFailed by remember(trimmedUrl) { mutableStateOf(false) }

    val tagline = surveyor.headline.ifBlank { surveyor.bio.orEmpty() }
    val districtLabel = listOfNotNull(
        surveyor.upazila?.takeIf { it.isNotBlank() },
        surveyor.district?.takeIf { it.isNotBlank() },
    ).joinToString(", ").ifBlank { "বাংলাদেশ" }
    val ratingLabel = BengaliNumberFormatter.formatDecimal(
        value = surveyor.rating,
        maxDecimals = 1,
        minDecimals = 1,
    )
    val reviewCountLabel = BengaliNumberFormatter.toBengaliDigits(surveyor.totalReviews.toString())
    val specialties = buildList {
        surveyor.services.take(2).forEach { add(it.serviceName) }
        if (surveyor.services.size > 2) {
            add("+${BengaliNumberFormatter.toBengaliDigits((surveyor.services.size - 2).toString())} আরও")
        }
    }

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
                Avatar(
                    size = AvatarSize.Lg,
                    isPro = surveyor.isSubscribed,
                    modifier = Modifier.size(44.dp),
                ) {
                    AvatarFallback(
                        initials = initial,
                        content = {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(accentColor.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = initial,
                                    style = typography.labelLarge,
                                    color = accentColor,
                                )
                            }
                        },
                    )
                    if (trimmedUrl != null && !imageLoadFailed) {
                        val painter = rememberAsyncImagePainter(
                            model = ImageRequest.Builder(context)
                                .data(trimmedUrl)
                                .crossfade(true)
                                .build(),
                            onError = { imageLoadFailed = true },
                        )
                        AvatarImage(
                            painter = painter,
                            contentDescription = surveyor.name,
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
                        if (surveyor.isVerified) {
                            Icon(
                                imageVector = MmpIcons.BadgeCheck,
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                        if (surveyor.isSubscribed) {
                            Badge(
                                text = "প্রো",
                                variant = BadgeVariant.Highlight,
                                size = BadgeSize.Sm,
                            )
                        }
                    }

                    if (tagline.isNotBlank()) {
                        Text(
                            text = tagline,
                            style = typography.labelMedium.copy(
                                fontSize = 11.5.sp,
                                lineHeight = 15.sp,
                            ),
                            color = colors.mutedForeground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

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
                                text = districtLabel,
                                style = typography.labelMedium.copy(
                                    fontSize = 11.5.sp,
                                    lineHeight = 14.sp,
                                ),
                                color = colors.mutedForeground,
                                maxLines = 1,
                            )
                        }
                        if (surveyor.experienceYears > 0) {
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
                                    text = "${BengaliNumberFormatter.toBengaliDigits(surveyor.experienceYears.toString())} বছর",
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
                        text = ratingLabel,
                        style = typography.monoSmall.copy(
                            fontSize = 12.sp,
                            lineHeight = 15.sp,
                        ),
                        fontWeight = FontWeight.Bold,
                        color = colors.cardForeground,
                        maxLines = 1,
                    )
                    Text(
                        text = "($reviewCountLabel)",
                        style = typography.labelMedium.copy(
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                        ),
                        color = colors.mutedForeground,
                        maxLines = 1,
                    )
                }
            }

            if (specialties.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    specialties.forEachIndexed { index, spec ->
                        val isFirst = index == 0
                        Surface(
                            shape = MmpRadius.shapeSm,
                            color = if (isFirst) accentColor.copy(alpha = 0.10f) else colors.secondary,
                            border = BorderStroke(
                                0.5.dp,
                                if (isFirst) accentColor.copy(alpha = 0.25f) else colors.border,
                            ),
                        ) {
                            Text(
                                text = spec,
                                style = typography.labelMedium.copy(
                                    fontSize = 10.5.sp,
                                    lineHeight = 13.sp,
                                ),
                                fontWeight = if (isFirst) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (isFirst) accentColor else colors.secondaryForeground,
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
}
