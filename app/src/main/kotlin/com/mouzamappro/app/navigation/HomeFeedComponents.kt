package com.mouzamappro.app.navigation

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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.rememberAsyncImagePainter
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.mouzamappro.core.database.SyncStatus
import com.mouzamappro.core.designsystem.common.BengaliNumberFormatter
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
import com.mouzamappro.feature.calculation.domain.CalculationRecord
import com.mouzamappro.feature.surveyor.domain.PublicSurveyor

@Composable
internal fun RecentCalculationRow(
    calculation: CalculationRecord,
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
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = MmpSpacing.md, vertical = MmpSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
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
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs / 2),
        ) {
            Text(
                text = calculation.name,
                style = typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = colors.cardForeground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = colors.mutedForeground,
                    modifier = Modifier.size(12.dp),
                )
                Text(
                    text = "$sourceLabel • $timeLabel",
                    style = typography.labelMedium,
                    color = colors.mutedForeground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs / 2),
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
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
            ) {
                Icon(
                    imageVector = statusIcon,
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(12.dp),
                )
                Text(
                    text = statusLabel,
                    style = typography.labelMedium,
                    color = statusColor,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
internal fun TopSurveyorSkeletonCard(modifier: Modifier = Modifier) {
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
                .padding(MmpSpacing.md),
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                verticalAlignment = Alignment.Top,
            ) {
                SkeletonCircle(size = 40.dp)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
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
            Row(horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs)) {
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun TopSurveyorRow(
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
                .padding(MmpSpacing.md),
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                verticalAlignment = Alignment.Top,
            ) {
                Avatar(
                    size = AvatarSize.Lg,
                    isPro = surveyor.isSubscribed,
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
                    verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs / 2),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                    ) {
                        Text(
                            text = surveyor.name,
                            style = typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = colors.cardForeground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (surveyor.isVerified) {
                            Icon(
                                imageVector = MmpIcons.BadgeCheck,
                                contentDescription = "ভেরিফাইড সার্ভেয়ার",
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
                            style = typography.labelMedium,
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
                            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                        ) {
                            Icon(
                                imageVector = MmpIcons.MapPin,
                                contentDescription = null,
                                tint = colors.blueprint,
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                text = districtLabel,
                                style = typography.labelMedium,
                                color = colors.mutedForeground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (surveyor.experienceYears > 0) {
                            Spacer(modifier = Modifier.width(MmpSpacing.sm))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                            ) {
                                Icon(
                                    imageVector = MmpIcons.Briefcase,
                                    contentDescription = null,
                                    tint = colors.clay,
                                    modifier = Modifier.size(12.dp),
                                )
                                Text(
                                    text = "${BengaliNumberFormatter.toBengaliDigits(surveyor.experienceYears.toString())} বছর",
                                    style = typography.labelMedium,
                                    color = colors.mutedForeground,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs / 2),
                ) {
                    Icon(
                        imageVector = MmpIcons.StarFilled,
                        contentDescription = null,
                        tint = goldAccent,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = ratingLabel,
                        style = typography.monoSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.cardForeground,
                        maxLines = 1,
                    )
                    Text(
                        text = "($reviewCountLabel)",
                        style = typography.labelMedium,
                        color = colors.mutedForeground,
                        maxLines = 1,
                    )
                }
            }

            if (specialties.isNotEmpty()) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                ) {
                    specialties.forEachIndexed { index, spec ->
                        Badge(
                            text = spec,
                            variant = if (index == 0) BadgeVariant.Primary else BadgeVariant.Secondary,
                            size = BadgeSize.Sm,
                        )
                    }
                }
            }
        }
    }
}
