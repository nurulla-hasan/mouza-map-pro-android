package com.mouzamappro.app.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.common.PagePadding
import com.mouzamappro.core.designsystem.common.PageWrapper
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Badge
import com.mouzamappro.core.designsystem.ui.BadgeSize
import com.mouzamappro.core.designsystem.ui.BadgeVariant

private data class HubToolItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accentColor: Color,
    val isActive: Boolean,
    val isProOnly: Boolean = false,
)

/** Clean, spacious 2-column Bengali Tools Hub matching `new/web` tools catalog. */
@Composable
fun ToolsTabContent(
    isPro: Boolean,
    onOpenUnitConverter: () -> Unit,
    onOpenInheritanceCalculator: () -> Unit,
    onOpenBontokSheet: () -> Unit,
    onOpenAllMouzaMaps: () -> Unit,
    onProToolBlocked: (String) -> Unit = {},
    onComingSoonClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val highlightAccent = if (colors.isDark) colors.highlight else colors.highlightForeground

    val studioTools = remember(colors, highlightAccent) {
        listOf(
            HubToolItem(
                id = "land-measurement",
                title = "ডিজিটাল দাগ পরিমাপ ও স্টুডিও",
                subtitle = "পলিগন আঁকা ও শতক হিসাব",
                icon = MmpIcons.Ruler,
                accentColor = colors.primary,
                isActive = false,
                isProOnly = true,
            ),
            HubToolItem(
                id = "demarcation-sheet",
                title = "ডিমার্কেশন ও নকশা শিট মেকার",
                subtitle = "A4 প্রিন্ট ও সার্ভে শিট",
                icon = MmpIcons.FileText,
                accentColor = colors.primary,
                isActive = false,
                isProOnly = true,
            ),
            HubToolItem(
                id = "mouza-geo-studio",
                title = "জিও স্টুডিও ও কেএমজেড মেকার",
                subtitle = "জিওরেফারেন্স ও KMZ তৈরি",
                icon = MmpIcons.MapPinned,
                accentColor = colors.clay,
                isActive = false,
                isProOnly = true,
            ),
            HubToolItem(
                id = "kmz-viewer",
                title = "কেএমজেড ও স্যাটেলাইট ভিউয়ার",
                subtitle = "স্যাটেলাইট ম্যাপে বাউন্ডারি",
                icon = MmpIcons.MapPin,
                accentColor = highlightAccent,
                isActive = false,
                isProOnly = false,
            ),
            HubToolItem(
                id = "pantagraph",
                title = "ডিজিটাল প্যান্টাগ্রাফ (CS ও RS)",
                subtitle = "CS ও RS ম্যাপ তুলনা",
                icon = MmpIcons.Layers,
                accentColor = colors.plum,
                isActive = false,
                isProOnly = true,
            ),
            HubToolItem(
                id = "map-joint",
                title = "মৌজা ম্যাপ জয়েন্ট",
                subtitle = "একাধিক মৌজা সিট জোড়া",
                icon = MmpIcons.Grid2x2Plus,
                accentColor = colors.primary,
                isActive = false,
                isProOnly = true,
            ),
            HubToolItem(
                id = "tracer",
                title = "ডিজিটাল ম্যাপ ট্রেসার",
                subtitle = "ভেক্টর ট্রেসিং ও নকশা",
                icon = MmpIcons.Compass,
                accentColor = colors.blueprint,
                isActive = false,
                isProOnly = true,
            ),
            HubToolItem(
                id = "sarjomin-maap",
                title = "সরেজমিন মাপ স্টুডিও",
                subtitle = "মাঠের ফিতা ও ত্রিভুজ মাপ",
                icon = MmpIcons.Ruler,
                accentColor = colors.primary,
                isActive = false,
                isProOnly = false,
            ),
        )
    }

    val utilityTools = remember(colors, highlightAccent) {
        listOf(
            HubToolItem(
                id = "unit-converter",
                title = "জমি একক রূপান্তর",
                subtitle = "শতক, কাঠা ও বিঘা রূপান্তর",
                icon = MmpIcons.ArrowLeftRight,
                accentColor = colors.primary,
                isActive = true,
                isProOnly = false,
            ),
            HubToolItem(
                id = "inheritance-calculator",
                title = "উত্তরাধিকার ও ফারায়েজ ক্যালকুলেটর",
                subtitle = "মুসলিম ফারায়েজ বণ্টন",
                icon = MmpIcons.Scale,
                accentColor = colors.plum,
                isActive = true,
                isProOnly = false,
            ),
            HubToolItem(
                id = "bontok-sheet",
                title = "জমি বণ্টক ও চিঠা শিট",
                subtitle = "অংশ বণ্টন ও চিঠা শিট",
                icon = MmpIcons.Grid2x2Plus,
                accentColor = colors.clay,
                isActive = true,
                isProOnly = false,
            ),
            HubToolItem(
                id = "scale-guide",
                title = "মৌজা স্কেল ও পরিমাপ গাইড",
                subtitle = "১৬ ইঞ্চি ও গুনিয়া সূত্র",
                icon = MmpIcons.Scale,
                accentColor = highlightAccent,
                isActive = false,
                isProOnly = false,
            ),
        )
    }

    val onToolSelected: (HubToolItem) -> Unit = { item ->
        when {
            item.isActive && item.id == "unit-converter" -> onOpenUnitConverter()
            item.isActive && item.id == "inheritance-calculator" -> onOpenInheritanceCalculator()
            item.isActive && item.id == "bontok-sheet" -> onOpenBontokSheet()
            item.isProOnly && !isPro -> onProToolBlocked(item.title)
            else -> onComingSoonClick(item.title)
        }
    }

    PageWrapper(
        modifier = modifier.fillMaxSize(),
        padding = PagePadding.Compact,
        scrollable = true,
        sectionSpacing = MmpSpacing.xl,
    ) {
        val mapBannerBackground = colors.blueprint
            .copy(alpha = if (colors.isDark) 0.08f else 0.04f)
            .compositeOver(colors.card)

        Surface(
            onClick = onOpenAllMouzaMaps,
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
            shape = MmpRadius.shapeLg,
            color = mapBannerBackground,
            contentColor = colors.cardForeground,
            border = BorderStroke(1.dp, colors.blueprint.copy(alpha = 0.25f)),
            shadowElevation = if (colors.isDark) 0.dp else 1.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MmpSpacing.md),
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(MmpRadius.shapeMd)
                        .background(colors.blueprint.copy(alpha = if (colors.isDark) 0.16f else 0.10f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = MmpIcons.MapPinned,
                        contentDescription = null,
                        tint = colors.blueprint,
                        modifier = Modifier.size(20.dp),
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                    ) {
                        Text(
                            text = "সারা দেশের মৌজা ম্যাপ",
                            style = typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.foreground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        Badge(
                            text = "ফ্রি",
                            variant = BadgeVariant.Free,
                            size = BadgeSize.Sm,
                        )
                    }
                    Text(
                        text = "৬৪ জেলার মৌজা ম্যাপ Google Drive থেকে দেখুন ও ডাউনলোড করুন",
                        style = typography.bodyMedium,
                        color = colors.mutedForeground,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Icon(
                    imageVector = MmpIcons.ArrowUpRight,
                    contentDescription = "মৌজা ম্যাপ খুলুন",
                    tint = colors.blueprint,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        ToolsGroupSection(
            groupTitle = "ম্যাপিং ও জিও স্টুডিও",
            countLabel = "৮টি টুল",
            groupIcon = MmpIcons.Compass,
            groupIconTint = colors.primary,
            tools = studioTools,
            onToolClick = onToolSelected,
        )

        ToolsGroupSection(
            groupTitle = "হিসাব, রূপান্তর ও স্কেল গাইড",
            countLabel = "৪টি টুল",
            groupIcon = MmpIcons.ArrowLeftRight,
            groupIconTint = colors.clay,
            tools = utilityTools,
            onToolClick = onToolSelected,
        )
    }
}

@Composable
private fun ToolsGroupSection(
    groupTitle: String,
    countLabel: String,
    groupIcon: ImageVector,
    groupIconTint: Color,
    tools: List<HubToolItem>,
    onToolClick: (HubToolItem) -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
            ) {
                Icon(
                    imageVector = groupIcon,
                    contentDescription = null,
                    tint = groupIconTint,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = groupTitle,
                    style = typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.foreground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = countLabel,
                style = typography.labelMedium,
                color = colors.mutedForeground,
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
        ) {
            tools.chunked(2).forEach { rowTools ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.md),
                ) {
                    rowTools.forEach { tool ->
                        ToolHubGridCard(
                            tool = tool,
                            onClick = { onToolClick(tool) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        )
                    }
                    if (rowTools.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolHubGridCard(
    tool: HubToolItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    val cardBackground = if (tool.isActive) {
        tool.accentColor
            .copy(alpha = if (colors.isDark) 0.10f else 0.05f)
            .compositeOver(colors.card)
    } else {
        colors.card
    }

    val borderColor = if (tool.isActive) {
        tool.accentColor.copy(alpha = 0.40f)
    } else {
        colors.border.copy(alpha = 0.65f)
    }

    Surface(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
        shape = MmpRadius.shapeLg,
        color = cardBackground,
        contentColor = colors.cardForeground,
        border = BorderStroke(width = 1.dp, color = borderColor),
        shadowElevation = if (colors.isDark) 0.dp else 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(MmpSpacing.md),
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(MmpRadius.shapeMd)
                        .background(
                            tool.accentColor.copy(alpha = if (colors.isDark) 0.16f else 0.10f),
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

                when {
                    tool.isActive && !tool.isProOnly -> {
                        Badge(
                            text = "ফ্রি",
                            variant = BadgeVariant.Free,
                            size = BadgeSize.Xs,
                        )
                    }
                    tool.isProOnly -> {
                        Badge(
                            text = "PRO",
                            variant = BadgeVariant.Pro,
                            size = BadgeSize.Xs,
                        )
                    }
                    else -> {
                        Badge(
                            text = "শীঘ্রই",
                            variant = BadgeVariant.Secondary,
                            size = BadgeSize.Xs,
                        )
                    }
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
            ) {
                Text(
                    text = tool.title,
                    style = typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.foreground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = tool.subtitle,
                    style = typography.bodyMedium,
                    color = colors.mutedForeground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
