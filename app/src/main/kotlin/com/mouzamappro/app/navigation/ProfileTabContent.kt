package com.mouzamappro.app.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mouzamappro.app.BuildConfig
import com.mouzamappro.app.MainUiState
import com.mouzamappro.core.designsystem.component.BengaliNumberFormatter
import com.mouzamappro.core.designsystem.component.MmpBadge
import com.mouzamappro.core.designsystem.component.MmpBadgeVariant
import com.mouzamappro.core.designsystem.component.MmpButton
import com.mouzamappro.core.designsystem.component.MmpButtonSize
import com.mouzamappro.core.designsystem.component.MmpButtonVariant
import com.mouzamappro.core.designsystem.component.MmpCard
import com.mouzamappro.core.designsystem.component.MmpCardVariant
import com.mouzamappro.core.designsystem.component.MmpThemeToggle
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.theme.MmpThemeMode
import com.mouzamappro.core.offline.ProAccessStatus
import com.mouzamappro.feature.subscription.presentation.OfflineLeaseStatusCard

@Composable
internal fun ProfileTabContent(
    uiState: MainUiState,
    onThemeModeSelected: (MmpThemeMode) -> Unit,
    onOpenLogin: () -> Unit,
    onOpenRegister: () -> Unit,
    onOpenPricing: () -> Unit,
    onRefreshSubscription: () -> Unit,
    onTriggerSync: () -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
    ) {
        if (uiState.isAuthenticated) {
            AuthenticatedProfileCard(
                uiState = uiState,
                onTriggerSync = onTriggerSync,
            )
        } else {
            GuestAuthCard(
                onOpenLogin = onOpenLogin,
                onOpenRegister = onOpenRegister,
            )
        }

        ProMembershipSummaryCard(
            uiState = uiState,
            onOpenPricing = onOpenPricing,
            onRefreshSubscription = onRefreshSubscription,
        )

        MmpCard(
            variant = MmpCardVariant.Outlined,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(MmpSpacing.md)) {
                Text(
                    text = "থিম পছন্দ",
                    style = MmpTheme.typography.titleMedium,
                    color = MmpTheme.colors.cardForeground,
                )
                MmpThemeToggle(
                    selectedMode = uiState.themeMode,
                    onModeSelected = onThemeModeSelected,
                )
            }
        }

        MmpCard(
            variant = MmpCardVariant.Outlined,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "অ্যাপ সংস্করণ",
                    style = MmpTheme.typography.titleMedium,
                    color = MmpTheme.colors.cardForeground,
                )
                MmpBadge(
                    text = "সংস্করণ ${BuildConfig.VERSION_NAME}",
                    variant = MmpBadgeVariant.Neutral,
                )
            }
        }

        if (uiState.isAuthenticated) {
            MmpButton(
                text = "লগআউট করুন",
                loadingText = "লগআউট হচ্ছে...",
                variant = MmpButtonVariant.Destructive,
                size = MmpButtonSize.Large,
                leadingIcon = Icons.AutoMirrored.Outlined.Logout,
                isLoading = uiState.isLoggingOut,
                modifier = Modifier.fillMaxWidth(),
                onClick = onLogoutClick,
            )
        }
    }
}

@Composable
private fun GuestAuthCard(
    onOpenLogin: () -> Unit,
    onOpenRegister: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    MmpCard(
        variant = MmpCardVariant.Accent,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "অতিথি মোড",
                    style = typography.titleLarge,
                    color = colors.accentForeground,
                )
                MmpBadge(
                    text = "অ্যাকাউন্ট",
                    variant = MmpBadgeVariant.BestOffer,
                )
            }

            Text(
                text = "আপনার সার্ভে হিসাব ক্লাউডে সংরক্ষণ এবং PRO সুবিধা সক্রিয় করতে সাইন ইন করুন বা নতুন অ্যাকাউন্ট খুলুন।",
                style = typography.bodyMedium,
                color = colors.accentForeground.copy(alpha = 0.88f),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                MmpButton(
                    text = "সাইন ইন করুন",
                    variant = MmpButtonVariant.Primary,
                    size = MmpButtonSize.Default,
                    leadingIcon = Icons.AutoMirrored.Outlined.Login,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenLogin,
                )
                MmpButton(
                    text = "নতুন অ্যাকাউন্ট",
                    variant = MmpButtonVariant.Outline,
                    size = MmpButtonSize.Default,
                    leadingIcon = Icons.Outlined.PersonAdd,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenRegister,
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedProfileCard(
    uiState: MainUiState,
    onTriggerSync: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val displayName = uiState.userName?.takeIf { it.isNotBlank() } ?: "ব্যবহারকারী"
    val initial = displayName.trim().firstOrNull()?.uppercase() ?: "ম"

    val roleLabel = when (uiState.userRole?.trim()?.uppercase()) {
        "SURVEYOR" -> "সার্ভেয়ার"
        "ADMIN" -> "অ্যাডমিন"
        else -> "ব্যবহারকারী"
    }

    MmpCard(
        variant = MmpCardVariant.Elevated,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ProfileAvatar(
                    initial = initial,
                    isPro = uiState.isPro,
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                ) {
                    Text(
                        text = displayName,
                        style = typography.titleLarge,
                        color = colors.cardForeground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (!uiState.userEmail.isNullOrBlank()) {
                        Text(
                            text = uiState.userEmail,
                            style = typography.bodyMedium,
                            color = colors.mutedForeground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        MmpBadge(
                            text = if (uiState.isPro) "PRO সদস্য" else "ফ্রি অ্যাকাউন্ট",
                            variant = if (uiState.isPro) MmpBadgeVariant.Pro else MmpBadgeVariant.Free,
                            leadingIcon = if (uiState.isPro) MmpIcons.Crown else null,
                        )
                        MmpBadge(
                            text = roleLabel,
                            variant = MmpBadgeVariant.Neutral,
                        )
                    }
                }
            }

            if (uiState.pendingSyncCount > 0) {
                val countBn = BengaliNumberFormatter.formatInteger(uiState.pendingSyncCount)
                MmpCard(
                    variant = MmpCardVariant.Muted,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                        ) {
                            MmpBadge(
                                text = "অপেক্ষমাণ সিঙ্ক: ${countBn}টি",
                                variant = MmpBadgeVariant.Pending,
                                leadingIcon = Icons.Outlined.CloudSync,
                            )
                            Text(
                                text = "ক্লাউডে সংরক্ষণের জন্য প্রস্তুত",
                                style = typography.bodyMedium,
                                color = colors.mutedForeground,
                            )
                        }
                        if (uiState.isOnline) {
                            MmpButton(
                                text = "সিঙ্ক",
                                variant = MmpButtonVariant.Blueprint,
                                size = MmpButtonSize.Default,
                                onClick = onTriggerSync,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileAvatar(
    initial: String,
    isPro: Boolean,
) {
    val colors = MmpTheme.colors
    val avatarSize = MmpSpacing.xxl + MmpSpacing.lg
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

    if (isPro) {
        Box(
            modifier = Modifier
                .size(avatarSize)
                .clip(CircleShape)
                .background(rainbowRing)
                .padding(MmpSpacing.xs)
                .clip(CircleShape)
                .background(colors.accent),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = initial,
                style = MmpTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.accentForeground,
                maxLines = 1,
            )
        }
    } else {
        Box(
            modifier = Modifier
                .size(avatarSize)
                .clip(CircleShape)
                .background(colors.accent)
                .border(1.dp, colors.border, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = initial,
                style = MmpTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.accentForeground,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ProMembershipSummaryCard(
    uiState: MainUiState,
    onOpenPricing: () -> Unit,
    onRefreshSubscription: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    MmpCard(
        variant = if (uiState.isPro) MmpCardVariant.Accent else MmpCardVariant.Outlined,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(MmpSpacing.md)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "প্রো মেম্বারশিপ",
                    style = typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.cardForeground,
                )
                MmpBadge(
                    text = if (uiState.isPro) "PRO সক্রিয়" else "ফ্রি প্ল্যান",
                    variant = if (uiState.isPro) MmpBadgeVariant.Pro else MmpBadgeVariant.Free,
                    leadingIcon = if (uiState.isPro) MmpIcons.Crown else null,
                )
            }

            Text(
                text = if (uiState.isPro) {
                    val endDateBn = uiState.subscriptionEndDate
                        ?.takeIf { it.isNotBlank() }
                        ?.take(10)
                        ?.let { BengaliNumberFormatter.toBengaliDigits(it) }
                    if (endDateBn != null) {
                        "সকল প্রো টুল ও ৭২ ঘণ্টা অফলাইন অ্যাক্সেস সক্রিয় রয়েছে (মেয়াদ: $endDateBn)।"
                    } else {
                        "সকল প্রো সার্ভে টুল ও ৭২ ঘণ্টা অফলাইন অ্যাক্সেস সক্রিয় রয়েছে।"
                    }
                } else {
                    "ডিজিটাল দাগ পরিমাপ, প্যান্টাগ্রাফ, বণ্টক ও প্রিন্ট-রেডি পিডিএফ রিপোর্ট পেতে প্রো প্ল্যানে আপগ্রেড করুন।"
                },
                style = typography.bodyMedium,
                color = colors.mutedForeground,
            )

            if (uiState.isAuthenticated && uiState.proAccessState.status !is ProAccessStatus.NoLease) {
                OfflineLeaseStatusCard(
                    proAccessState = uiState.proAccessState,
                    isOnline = uiState.isOnline,
                    compact = uiState.isPro,
                    onRefreshClick = onRefreshSubscription,
                    isRefreshing = uiState.isRefreshingSubscription,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            MmpButton(
                text = if (uiState.isPro) "প্রো প্ল্যান ও মেয়াদ দেখুন" else "প্রো-তে আপগ্রেড করুন",
                variant = if (uiState.isPro) MmpButtonVariant.Outline else MmpButtonVariant.Primary,
                size = MmpButtonSize.ExtraLarge,
                leadingIcon = Icons.Outlined.WorkspacePremium,
                modifier = Modifier.fillMaxWidth(),
                onClick = onOpenPricing,
            )
        }
    }
}
