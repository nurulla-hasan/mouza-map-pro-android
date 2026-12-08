package com.mouzamappro.app.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mouzamappro.app.BuildConfig
import com.mouzamappro.app.MainUiState
import com.mouzamappro.core.designsystem.common.BengaliNumberFormatter
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.theme.MmpThemeMode
import com.mouzamappro.core.designsystem.ui.Badge
import com.mouzamappro.core.designsystem.ui.BadgeSize
import com.mouzamappro.core.designsystem.ui.BadgeVariant
import com.mouzamappro.core.designsystem.ui.Button
import com.mouzamappro.core.designsystem.ui.ButtonSize
import com.mouzamappro.core.designsystem.ui.ButtonVariant
import com.mouzamappro.core.designsystem.ui.Card
import com.mouzamappro.core.designsystem.ui.Switch
import com.mouzamappro.core.offline.ProAccessStatus
import com.mouzamappro.feature.subscription.presentation.OfflineLeaseStatusCard

@Composable
internal fun ProMembershipRowCard(
    uiState: MainUiState,
    onOpenPricing: () -> Unit,
    onRefreshSubscription: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    val endDateBn = uiState.subscriptionEndDate
        ?.takeIf { it.isNotBlank() }
        ?.take(10)
        ?.let { BengaliNumberFormatter.toBengaliDigits(it) }

    val subtitleText = if (uiState.isPro) {
        if (endDateBn != null) {
            "মেয়াদ: $endDateBn • ৭২ ঘণ্টা অফলাইন অ্যাক্সেস"
        } else {
            "সকল প্রো টুল ও ৭২ ঘণ্টা অফলাইন অ্যাক্সেস সক্রিয়"
        }
    } else {
        "মৌজা ম্যাপ, প্যান্টাগ্রাফ ও PDF রিপোর্টের জন্য আপগ্রেড করুন"
    }

    Card(
        onClick = onOpenPricing,
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PastelIconBox(
                icon = Icons.Outlined.WorkspacePremium,
                accentColor = if (uiState.isPro) colors.primary else colors.goldForeground,
                backgroundColor = if (uiState.isPro) {
                    colors.primary.copy(alpha = 0.13f)
                } else {
                    colors.highlight.copy(alpha = 0.28f)
                },
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs / 2),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                ) {
                    Text(
                        text = if (uiState.isPro) "প্রো মেম্বারশিপ" else "প্রো-তে আপগ্রেড করুন",
                        style = typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.cardForeground,
                    )
                    Badge(
                        text = if (uiState.isPro) "ACTIVE" else "ফ্রি",
                        variant = if (uiState.isPro) BadgeVariant.Success else BadgeVariant.Clay,
                        size = BadgeSize.Sm,
                    )
                }
                Text(
                    text = subtitleText,
                    style = typography.labelMedium,
                    color = colors.mutedForeground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.mutedForeground,
                modifier = Modifier.size(20.dp),
            )
        }

        if (uiState.isAuthenticated && uiState.proAccessState.status !is ProAccessStatus.NoLease) {
            OfflineLeaseStatusCard(
                proAccessState = uiState.proAccessState,
                isOnline = uiState.isOnline,
                compact = true,
                onRefreshClick = onRefreshSubscription,
                isRefreshing = uiState.isRefreshingSubscription,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
internal fun SurveyorActionRowCard(
    isSurveyor: Boolean,
    onClick: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val accentColor = if (isSurveyor) colors.blueprint else colors.primary

    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PastelIconBox(
                icon = MmpIcons.Briefcase,
                accentColor = accentColor,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs / 2),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                ) {
                    Text(
                        text = if (isSurveyor) "সার্ভেয়ার প্রোফাইল ম্যানেজ" else "সার্ভেয়ার হিসেবে যোগ দিন",
                        style = typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.cardForeground,
                    )
                    Badge(
                        text = if (isSurveyor) "সার্ভেয়ার" else "নতুন",
                        variant = if (isSurveyor) BadgeVariant.Blueprint else BadgeVariant.Highlight,
                        size = BadgeSize.Sm,
                    )
                }
                Text(
                    text = if (isSurveyor) {
                        "যাচাই অবস্থা, সেবার এলাকা ও প্রারম্ভিক ফি সম্পাদনা করুন"
                    } else {
                        "পেশাদার প্রোফাইল তৈরি করে নতুন ক্লায়েন্ট পান"
                    },
                    style = typography.labelMedium,
                    color = colors.mutedForeground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.mutedForeground,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
internal fun AccountSettingsCard(
    uiState: MainUiState,
    onThemeModeSelected: (MmpThemeMode) -> Unit,
    onOpenChangePassword: () -> Unit,
    onTriggerSync: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    Card(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "অ্যাকাউন্ট সেটিংস",
            style = typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = colors.cardForeground,
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .clip(MmpRadius.shapeMd)
                .toggleable(
                    value = colors.isDark,
                    role = Role.Switch,
                    onValueChange = { isDark ->
                        onThemeModeSelected(if (isDark) MmpThemeMode.Dark else MmpThemeMode.Light)
                    },
                )
                .padding(vertical = MmpSpacing.xs),
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PastelIconBox(
                icon = if (colors.isDark) Icons.Outlined.DarkMode else Icons.Outlined.LightMode,
                accentColor = if (colors.isDark) colors.gold else colors.goldForeground,
                backgroundColor = colors.gold.copy(alpha = 0.22f),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "ডার্ক মোড",
                    style = typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.cardForeground,
                )
                Text(
                    text = if (colors.isDark) "ডার্ক মোড চালু আছে" else "লাইট মোড চালু আছে",
                    style = typography.labelMedium,
                    color = colors.mutedForeground,
                )
            }
            Switch(
                checked = colors.isDark,
                onCheckedChange = null,
            )
        }

        if (uiState.isAuthenticated) {
            HorizontalDivider(color = colors.border)

            SettingsActionRow(
                icon = MmpIcons.KeyRound,
                accentColor = colors.plum,
                title = "নিরাপত্তা",
                subtitle = "পাসওয়ার্ড পরিবর্তন করুন",
                actionLabel = "পরিবর্তন",
                onClick = onOpenChangePassword,
            )

            HorizontalDivider(color = colors.border)

            val pendingCountBn = BengaliNumberFormatter.formatInteger(uiState.pendingSyncCount)
            SettingsActionRow(
                icon = Icons.Outlined.CloudSync,
                accentColor = colors.blueprint,
                title = "ক্লাউড সিঙ্ক",
                subtitle = if (uiState.pendingSyncCount > 0) {
                    "অপেক্ষমাণ হিসাব: ${pendingCountBn}টি"
                } else {
                    "সব হিসাব ক্লাউডে সিঙ্ক রয়েছে"
                },
                actionLabel = if (uiState.isOnline) "সিঙ্ক" else "অফলাইন",
                actionEnabled = uiState.isOnline,
                badgeText = if (uiState.pendingSyncCount > 0) "${pendingCountBn}টি" else null,
                onClick = onTriggerSync,
            )
        }
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    accentColor: Color,
    title: String,
    subtitle: String,
    actionLabel: String,
    onClick: () -> Unit,
    actionEnabled: Boolean = true,
    badgeText: String? = null,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PastelIconBox(
            icon = icon,
            accentColor = accentColor,
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs / 2),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
            ) {
                Text(
                    text = title,
                    style = typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.cardForeground,
                )
                if (!badgeText.isNullOrBlank()) {
                    Badge(
                        text = badgeText,
                        variant = BadgeVariant.Clay,
                        size = BadgeSize.Sm,
                    )
                }
            }
            Text(
                text = subtitle,
                style = typography.labelMedium,
                color = colors.mutedForeground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Button(
            text = actionLabel,
            onClick = onClick,
            enabled = actionEnabled,
            variant = ButtonVariant.Outline,
            size = ButtonSize.Default,
        )
    }
}

@Composable
internal fun AppVersionRowCard() {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PastelIconBox(
                icon = Icons.Outlined.Info,
                accentColor = colors.primary,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs / 2),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                ) {
                    Text(
                        text = "মৌজা ম্যাপ প্রো",
                        style = typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.cardForeground,
                    )
                    Badge(
                        text = "v${BuildConfig.VERSION_NAME}",
                        variant = BadgeVariant.Primary,
                        size = BadgeSize.Sm,
                    )
                }
                Text(
                    text = "ডিজিটাল ল্যান্ড ও মৌজা ম্যাপ প্ল্যাটফর্ম",
                    style = typography.labelMedium,
                    color = colors.mutedForeground,
                )
            }
        }
    }
}

@Composable
internal fun PastelIconBox(
    icon: ImageVector,
    accentColor: Color,
    size: Dp = 38.dp,
    iconSize: Dp = 19.dp,
    backgroundColor: Color = accentColor.copy(alpha = 0.13f),
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(MmpRadius.shapeMd)
            .background(backgroundColor),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(iconSize),
        )
    }
}
