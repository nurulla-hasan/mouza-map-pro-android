package com.mouzamappro.feature.subscription.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.component.BengaliNumberFormatter
import com.mouzamappro.core.designsystem.component.MmpBadge
import com.mouzamappro.core.designsystem.component.MmpBadgeVariant
import com.mouzamappro.core.designsystem.component.MmpButton
import com.mouzamappro.core.designsystem.component.MmpButtonVariant
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.offline.ProAccessStatus
import com.mouzamappro.feature.subscription.domain.ProAccessState

/**
 * Reusable Bengali status card or compact pill displaying offline Pro lease validity,
 * remaining 72-hour offline hours, expiry, or clock-tamper warnings.
 */
@Composable
fun OfflineLeaseStatusCard(
    proAccessState: ProAccessState,
    isOnline: Boolean,
    modifier: Modifier = Modifier,
    onRefreshClick: (() -> Unit)? = null,
    isRefreshing: Boolean = false,
    compact: Boolean = false,
) {
    val status = proAccessState.status
    if (status is ProAccessStatus.NoLease) return

    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val presentation = resolveLeasePresentation(
        proAccessState = proAccessState,
        isOnline = isOnline,
        colors = colors,
    )

    if (compact) {
        Surface(
            modifier = modifier,
            shape = MmpRadius.shapeMd,
            color = presentation.accentColor.copy(alpha = 0.12f),
            contentColor = presentation.accentColor,
            border = BorderStroke(1.dp, presentation.accentColor.copy(alpha = 0.30f)),
        ) {
            Row(
                modifier = Modifier
                    .defaultMinSize(minHeight = 40.dp)
                    .padding(horizontal = MmpSpacing.md, vertical = MmpSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                Icon(
                    imageVector = presentation.icon,
                    contentDescription = null,
                    tint = presentation.accentColor,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = presentation.compactLabel,
                    style = typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = presentation.accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (onRefreshClick != null && isOnline) {
                    IconButton(
                        onClick = onRefreshClick,
                        enabled = !isRefreshing,
                        modifier = Modifier.size(48.dp),
                    ) {
                        if (isRefreshing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = presentation.accentColor,
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = "স্ট্যাটাস রিফ্রেশ করুন",
                                tint = presentation.accentColor,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }
        return
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MmpRadius.shapeLg,
        color = presentation.accentColor.copy(alpha = 0.08f),
        contentColor = colors.foreground,
        border = BorderStroke(1.dp, presentation.accentColor.copy(alpha = 0.32f)),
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
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.md),
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(MmpRadius.shapeMd)
                        .background(presentation.accentColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = presentation.icon,
                        contentDescription = null,
                        tint = presentation.accentColor,
                        modifier = Modifier.size(20.dp),
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                    ) {
                        Text(
                            text = presentation.title,
                            style = typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.foreground,
                            modifier = Modifier.weight(1f, fill = false),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        MmpBadge(
                            text = presentation.badgeText,
                            variant = presentation.badgeVariant,
                        )
                    }
                    Text(
                        text = presentation.description,
                        style = typography.bodyMedium,
                        color = colors.mutedForeground,
                    )
                }
            }

            if (onRefreshClick != null) {
                MmpButton(
                    text = if (isOnline) "সাবস্ক্রিপশন রিফ্রেশ করুন" else "অফলাইন — অনলাইন হলে রিফ্রেশ করুন",
                    loadingText = "যাচাই হচ্ছে...",
                    variant = MmpButtonVariant.Outline,
                    enabled = isOnline && !isRefreshing,
                    isLoading = isRefreshing,
                    leadingIcon = Icons.Outlined.Refresh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp),
                    onClick = onRefreshClick,
                )
            }
        }
    }
}

private data class LeasePresentation(
    val title: String,
    val compactLabel: String,
    val description: String,
    val badgeText: String,
    val badgeVariant: MmpBadgeVariant,
    val accentColor: Color,
    val icon: ImageVector,
)

private fun resolveLeasePresentation(
    proAccessState: ProAccessState,
    isOnline: Boolean,
    colors: com.mouzamappro.core.designsystem.theme.MmpColors,
): LeasePresentation = when (proAccessState.status) {
    is ProAccessStatus.Valid -> {
        val hours = proAccessState.remainingOfflineHours ?: 72
        val hoursBn = BengaliNumberFormatter.formatInteger(hours)
        LeasePresentation(
            title = "অফলাইন প্রো লাইসেন্স সক্রিয়",
            compactLabel = "অফলাইন প্রো সক্রিয় • বাকি $hoursBn ঘণ্টা",
            description = "ইন্টারনেট ছাড়াই আরও $hoursBn ঘণ্টা সকল প্রো টুল ব্যবহার করতে পারবেন।",
            badgeText = "$hoursBn ঘণ্টা বাকি",
            badgeVariant = MmpBadgeVariant.Pro,
            accentColor = colors.primary,
            icon = Icons.Outlined.VerifiedUser,
        )
    }

    is ProAccessStatus.OfflineExpired -> {
        LeasePresentation(
            title = "৭২ ঘণ্টার অফলাইন মেয়াদ শেষ",
            compactLabel = "অফলাইন মেয়াদ শেষ • অনলাইন যাচাই প্রয়োজন",
            description = if (isOnline) {
                "৭২ ঘণ্টার অফলাইন লাইসেন্স শেষ হয়েছে। প্রো অ্যাক্সেস নবায়ন করতে রিফ্রেশ করুন।"
            } else {
                "৭২ ঘণ্টার অফলাইন মেয়াদ শেষ হয়েছে। অনুগ্রহ করে ইন্টারনেট সংযোগ চালু করে রিফ্রেশ করুন।"
            },
            badgeText = "মেয়াদ শেষ",
            badgeVariant = MmpBadgeVariant.Pending,
            accentColor = colors.clay,
            icon = Icons.Outlined.Schedule,
        )
    }

    ProAccessStatus.OnlineRevalidationRequired -> {
        LeasePresentation(
            title = "অনলাইন যাচাই প্রয়োজন",
            compactLabel = "অনলাইন যাচাই প্রয়োজন",
            description = "আপনার সাবস্ক্রিপশন স্ট্যাটাস হালনাগাদ করতে ইন্টারনেট সংযোগে রিফ্রেশ করুন।",
            badgeText = "যাচাই বাকি",
            badgeVariant = MmpBadgeVariant.Free,
            accentColor = colors.blueprint,
            icon = Icons.Outlined.CheckCircle,
        )
    }

    ProAccessStatus.ClockTampered -> {
        LeasePresentation(
            title = "ডিভাইসের সময় সঠিক নয়",
            compactLabel = "ডিভাইসের তারিখ/সময় ঠিক করুন",
            description = "ডিভাইসের তারিখ ও সময় পেছানো থাকায় অফলাইন প্রো লক রয়েছে। ফোনের স্বয়ংক্রিয় সময় (Automatic date & time) চালু করে ইন্টারনেটে রিফ্রেশ করুন।",
            badgeText = "সময় ত্রুটি",
            badgeVariant = MmpBadgeVariant.Destructive,
            accentColor = colors.destructive,
            icon = Icons.Outlined.WarningAmber,
        )
    }

    ProAccessStatus.InvalidSignature -> {
        LeasePresentation(
            title = "অফলাইন লাইসেন্স যাচাই ব্যর্থ",
            compactLabel = "অফলাইন লাইসেন্স অবৈধ",
            description = "স্থানীয় প্রো লাইসেন্স যাচাই করা যায়নি। অনলাইনে যুক্ত হয়ে রিফ্রেশ করুন অথবা আবার সাইন ইন করুন।",
            badgeText = "ত্রুটি",
            badgeVariant = MmpBadgeVariant.Destructive,
            accentColor = colors.destructive,
            icon = MmpIcons.AlertCircle,
        )
    }

    ProAccessStatus.NoLease -> {
        LeasePresentation(
            title = "সক্রিয় প্রো লাইসেন্স নেই",
            compactLabel = "প্রো লাইসেন্স নেই",
            description = "প্রো সুবিধা পেতে সাবস্ক্রিপশন চালু করুন।",
            badgeText = "ফ্রি",
            badgeVariant = MmpBadgeVariant.Neutral,
            accentColor = colors.mutedForeground,
            icon = MmpIcons.Crown,
        )
    }
}
