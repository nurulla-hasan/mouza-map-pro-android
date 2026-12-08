package com.mouzamappro.feature.broadcast.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.component.MmpBottomSheet
import com.mouzamappro.core.designsystem.component.MmpButton
import com.mouzamappro.core.designsystem.component.MmpButtonVariant
import com.mouzamappro.core.designsystem.component.MmpRelativeTimeFormatter
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpColors
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.feature.broadcast.domain.BroadcastAnnouncement
import com.mouzamappro.feature.broadcast.domain.BroadcastType

internal data class BroadcastTypeVisuals(
    val labelBn: String,
    val badgeContainer: Color,
    val badgeContent: Color,
    val badgeBorder: Color,
    val accent: Color,
    val iconContainer: Color,
    val iconTint: Color,
)

internal fun resolveBroadcastTypeVisuals(
    type: BroadcastType,
    colors: MmpColors,
): BroadcastTypeVisuals = when (type) {
    BroadcastType.INFO -> BroadcastTypeVisuals(
        labelBn = "তথ্য",
        badgeContainer = colors.blueprint.copy(alpha = 0.14f),
        badgeContent = colors.blueprint,
        badgeBorder = colors.blueprint.copy(alpha = 0.35f),
        accent = colors.blueprint,
        iconContainer = colors.blueprint.copy(alpha = 0.14f),
        iconTint = colors.blueprint,
    )

    BroadcastType.WARNING -> BroadcastTypeVisuals(
        labelBn = "সতর্কতা",
        badgeContainer = colors.clay.copy(alpha = 0.14f),
        badgeContent = colors.clay,
        badgeBorder = colors.clay.copy(alpha = 0.35f),
        accent = colors.clay,
        iconContainer = colors.clay.copy(alpha = 0.14f),
        iconTint = colors.clay,
    )

    BroadcastType.PROMO -> BroadcastTypeVisuals(
        labelBn = "অফার",
        badgeContainer = colors.highlight,
        badgeContent = colors.highlightForeground,
        badgeBorder = colors.highlightForeground.copy(alpha = 0.16f),
        accent = colors.highlight,
        iconContainer = colors.highlight,
        iconTint = colors.highlightForeground,
    )

    BroadcastType.MAINTENANCE -> BroadcastTypeVisuals(
        labelBn = "রক্ষণাবেক্ষণ",
        badgeContainer = colors.destructive.copy(alpha = 0.14f),
        badgeContent = colors.destructive,
        badgeBorder = colors.destructive.copy(alpha = 0.35f),
        accent = colors.destructive,
        iconContainer = colors.destructive.copy(alpha = 0.14f),
        iconTint = colors.destructive,
    )
}

@Composable
internal fun BroadcastTypeBadge(
    type: BroadcastType,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val visuals = resolveBroadcastTypeVisuals(type, colors)

    Surface(
        modifier = modifier,
        shape = MmpRadius.shapeFull,
        color = visuals.badgeContainer,
        contentColor = visuals.badgeContent,
        border = BorderStroke(1.dp, visuals.badgeBorder),
    ) {
        Text(
            text = visuals.labelBn,
            style = MmpTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = MmpSpacing.sm, vertical = 2.dp),
        )
    }
}

/** Edge-to-edge & IME-safe modal bottom sheet displaying active broadcast announcements. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BroadcastInboxSheet(
    uiState: BroadcastInboxUiState,
    onDismiss: () -> Unit,
    onRefresh: () -> Unit,
    onMarkSeen: (String) -> Unit,
    onMarkAllSeen: () -> Unit,
    onDismissBroadcast: (String) -> Unit,
    onOpenActionUrl: (BroadcastAnnouncement) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    MmpBottomSheet(
        onDismissRequest = onDismiss,
        title = "ঘোষণা ও আপডেট",
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
        ) {
            if (uiState.unseenCount > 0) {
                TextButton(
                    onClick = onMarkAllSeen,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                ) {
                    Text(
                        text = "সব দেখা হয়েছে",
                        style = typography.labelLarge,
                        color = colors.primary,
                    )
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            MmpButton(
                icon = MmpIcons.RotateCcw,
                contentDescription = "রিফ্রেশ করুন",
                onClick = onRefresh,
                variant = MmpButtonVariant.Outline,
                isLoading = uiState.isRefreshing,
            )
        }

        val errorMessage = uiState.errorMessageBn
        if (errorMessage != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MmpRadius.shapeMd,
                color = colors.destructive.copy(alpha = 0.12f),
                contentColor = colors.destructive,
                border = BorderStroke(1.dp, colors.destructive.copy(alpha = 0.30f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(MmpSpacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                ) {
                    Icon(
                        imageVector = MmpIcons.AlertCircle,
                        contentDescription = null,
                        tint = colors.destructive,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = errorMessage,
                        style = typography.bodyMedium,
                        color = colors.destructive,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        if (uiState.broadcasts.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = MmpSpacing.xl, horizontal = MmpSpacing.md),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(colors.muted),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = MmpIcons.Bell,
                        contentDescription = null,
                        tint = colors.mutedForeground,
                        modifier = Modifier.size(26.dp),
                    )
                }
                Text(
                    text = "এখন কোনো নতুন ঘোষণা নেই",
                    style = typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.foreground,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "নতুন আপডেট বা গুরুত্বপূর্ণ নোটিশ এলে এখানে দেখতে পাবেন।",
                    style = typography.bodyMedium,
                    color = colors.mutedForeground,
                    textAlign = TextAlign.Center,
                )
                MmpButton(
                    text = "আবার চেষ্টা করুন",
                    onClick = onRefresh,
                    variant = MmpButtonVariant.Outline,
                    isLoading = uiState.isRefreshing,
                )
            }
        } else {
            uiState.broadcasts.forEach { item ->
                BroadcastAnnouncementCard(
                    announcement = item,
                    onCardClick = { onMarkSeen(item.id) },
                    onDismissClick = { onDismissBroadcast(item.id) },
                    onOpenActionUrl = { onOpenActionUrl(item) },
                )
            }
        }
    }
}

@Composable
private fun BroadcastAnnouncementCard(
    announcement: BroadcastAnnouncement,
    onCardClick: () -> Unit,
    onDismissClick: () -> Unit,
    onOpenActionUrl: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val visuals = resolveBroadcastTypeVisuals(announcement.type, colors)
    val hasValidUrl = announcement.actionUrl.toSafeBroadcastUrlOrNull() != null
    val timeLabel = announcement.publishedAtEpochMs?.let { epochMs ->
        MmpRelativeTimeFormatter.formatEpochMillis(epochMs)
    }

    Surface(
        onClick = onCardClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MmpRadius.shapeLg,
        color = colors.card,
        contentColor = colors.cardForeground,
        border = BorderStroke(
            width = 1.dp,
            color = if (!announcement.isSeen) visuals.badgeBorder else colors.border,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MmpSpacing.md),
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                BroadcastTypeBadge(type = announcement.type)

                if (!announcement.isSeen) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(colors.primary),
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                if (timeLabel != null) {
                    Text(
                        text = timeLabel,
                        style = typography.labelMedium,
                        color = colors.mutedForeground,
                        maxLines = 1,
                    )
                }
            }

            Text(
                text = announcement.title,
                style = typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.cardForeground,
            )

            Text(
                text = announcement.message,
                style = typography.bodyMedium,
                color = colors.mutedForeground,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                if (hasValidUrl) {
                    if (announcement.type == BroadcastType.PROMO) {
                        Button(
                            onClick = onOpenActionUrl,
                            shape = MmpRadius.shapeMd,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.highlight,
                                contentColor = colors.highlightForeground,
                            ),
                            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
                            modifier = Modifier.defaultMinSize(minWidth = 42.dp, minHeight = 42.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                            ) {
                                Text(
                                    text = "বিস্তারিত দেখুন",
                                    style = typography.labelLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Icon(
                                    imageVector = MmpIcons.ArrowUpRight,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    } else {
                        MmpButton(
                            text = "বিস্তারিত দেখুন",
                            onClick = onOpenActionUrl,
                            variant = MmpButtonVariant.Primary,
                            trailingIcon = MmpIcons.ArrowUpRight,
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                TextButton(
                    onClick = onDismissClick,
                    modifier = Modifier.defaultMinSize(minHeight = 42.dp),
                ) {
                    Text(
                        text = "বন্ধ করুন",
                        style = typography.labelLarge,
                        color = colors.mutedForeground,
                    )
                }
            }
        }
    }
}
