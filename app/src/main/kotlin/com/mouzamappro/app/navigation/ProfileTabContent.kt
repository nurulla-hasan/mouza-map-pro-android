package com.mouzamappro.app.navigation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.theme.MmpThemeMode
import com.mouzamappro.core.offline.ProAccessStatus
import com.mouzamappro.feature.profile.presentation.ProfileAvatar
import com.mouzamappro.feature.subscription.presentation.OfflineLeaseStatusCard

@Composable
internal fun ProfileTabContent(
    uiState: MainUiState,
    onThemeModeSelected: (MmpThemeMode) -> Unit,
    onOpenLogin: () -> Unit,
    onOpenRegister: () -> Unit,
    onOpenPricing: () -> Unit,
    onOpenEditProfile: () -> Unit,
    onOpenChangePassword: () -> Unit,
    onJoinAsSurveyor: () -> Unit = {},
    onManageSurveyorProfile: () -> Unit = {},
    onRefreshSubscription: () -> Unit,
    onRefreshProfile: () -> Unit,
    onTriggerSync: () -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(uiState.isAuthenticated, uiState.isOnline) {
        if (uiState.isAuthenticated && uiState.isOnline) {
            onRefreshProfile()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
    ) {
        if (uiState.isAuthenticated) {
            AuthenticatedProfileCard(
                uiState = uiState,
                onOpenEditProfile = onOpenEditProfile,
                onOpenChangePassword = onOpenChangePassword,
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

        val normalizedRole = (uiState.userProfile?.role?.takeIf { it.isNotBlank() } ?: uiState.userRole)
            ?.trim()
            ?.uppercase()
        if (uiState.isAuthenticated && normalizedRole == "SURVEYOR") {
            SurveyorEntryCard(
                isSurveyor = true,
                onClick = onManageSurveyorProfile,
            )
        } else if (normalizedRole != "ADMIN" && normalizedRole != "SUPER_ADMIN") {
            SurveyorEntryCard(
                isSurveyor = false,
                onClick = onJoinAsSurveyor,
            )
        }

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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AuthenticatedProfileCard(
    uiState: MainUiState,
    onOpenEditProfile: () -> Unit,
    onOpenChangePassword: () -> Unit,
    onTriggerSync: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val profile = uiState.userProfile
    val displayName = profile?.name?.takeIf { it.isNotBlank() }
        ?: uiState.userName?.takeIf { it.isNotBlank() }
        ?: "ব্যবহারকারী"
    val displayEmail = profile?.email?.takeIf { it.isNotBlank() } ?: uiState.userEmail
    val displayRole = profile?.role?.takeIf { it.isNotBlank() } ?: uiState.userRole

    val roleLabel = when (displayRole?.trim()?.uppercase()) {
        "SURVEYOR" -> "সার্ভেয়ার"
        "ADMIN" -> "অ্যাডমিন"
        "SUPER_ADMIN" -> "সুপার অ্যাডমিন"
        else -> "ব্যবহারকারী"
    }

    val locationText = listOfNotNull(
        profile?.upazila?.trim()?.takeIf { it.isNotEmpty() },
        profile?.district?.trim()?.takeIf { it.isNotEmpty() },
    ).joinToString(", ")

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
                    name = displayName,
                    imageUrl = profile?.imageUrl,
                    isPro = uiState.isPro,
                    size = MmpSpacing.xxl + MmpSpacing.lg,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onOpenEditProfile),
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
                    if (!displayEmail.isNullOrBlank()) {
                        Text(
                            text = displayEmail,
                            style = typography.bodyMedium,
                            color = colors.mutedForeground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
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
                        if (profile != null) {
                            MmpBadge(
                                text = if (profile.emailVerified) "যাচাইকৃত" else "অযাচাইকৃত",
                                variant = if (profile.emailVerified) {
                                    MmpBadgeVariant.Pro
                                } else {
                                    MmpBadgeVariant.Pending
                                },
                                leadingIcon = if (profile.emailVerified) MmpIcons.BadgeCheck else null,
                            )
                        }
                    }
                }
            }

            val phoneText = profile?.phone?.trim()?.takeIf { it.isNotEmpty() }
            if (phoneText != null || locationText.isNotEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                ) {
                    if (phoneText != null) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Phone,
                                contentDescription = null,
                                tint = colors.mutedForeground,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = BengaliNumberFormatter.toBengaliDigits(phoneText),
                                style = typography.bodyMedium,
                                color = colors.cardForeground,
                            )
                        }
                    }
                    if (locationText.isNotEmpty()) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = MmpIcons.MapPin,
                                contentDescription = null,
                                tint = colors.mutedForeground,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = locationText,
                                style = typography.bodyMedium,
                                color = colors.cardForeground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                MmpButton(
                    text = "প্রোফাইল এডিট করুন",
                    variant = MmpButtonVariant.Primary,
                    size = MmpButtonSize.Default,
                    leadingIcon = Icons.Outlined.Edit,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onOpenEditProfile,
                )
                MmpButton(
                    text = "পাসওয়ার্ড পরিবর্তন করুন",
                    variant = MmpButtonVariant.Outline,
                    size = MmpButtonSize.Default,
                    leadingIcon = MmpIcons.KeyRound,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onOpenChangePassword,
                )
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

@Composable
private fun SurveyorEntryCard(
    isSurveyor: Boolean,
    onClick: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    MmpCard(
        variant = if (isSurveyor) MmpCardVariant.Outlined else MmpCardVariant.Accent,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(MmpSpacing.md)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (isSurveyor) "সার্ভেয়ার প্রোফাইল" else "সার্ভেয়ার হিসেবে যোগ দিন",
                    style = typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isSurveyor) colors.cardForeground else colors.accentForeground,
                )
                if (isSurveyor) {
                    MmpBadge(
                        text = "সার্ভেয়ার",
                        variant = MmpBadgeVariant.Pro,
                        leadingIcon = MmpIcons.BadgeCheck,
                    )
                } else {
                    Surface(
                        shape = MmpRadius.shapeFull,
                        color = colors.highlight,
                        contentColor = colors.highlightForeground,
                    ) {
                        Text(
                            text = "ডিরেক্টরি",
                            style = typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.highlightForeground,
                            modifier = Modifier.padding(horizontal = MmpSpacing.sm, vertical = 2.dp),
                        )
                    }
                }
            }

            Text(
                text = if (isSurveyor) {
                    "আপনার পাবলিক সার্ভেয়ার প্রোফাইল, যাচাই অবস্থা, সেবার এলাকা ও প্রারম্ভিক ফি ম্যানেজ করুন।"
                } else {
                    "যাচাইকৃত সার্ভেয়ার ডিরেক্টরিতে যুক্ত হয়ে জমি পরিমাপের কাজের জন্য সরাসরি কল ও অনুরোধ পান।"
                },
                style = typography.bodyMedium,
                color = if (isSurveyor) colors.mutedForeground else colors.accentForeground.copy(alpha = 0.85f),
            )

            MmpButton(
                text = if (isSurveyor) "সার্ভেয়ার প্রোফাইল ম্যানেজ করুন" else "সার্ভেয়ার হিসেবে আবেদন করুন",
                variant = if (isSurveyor) MmpButtonVariant.Blueprint else MmpButtonVariant.Primary,
                size = MmpButtonSize.Large,
                leadingIcon = MmpIcons.Briefcase,
                trailingIcon = MmpIcons.ArrowUpRight,
                modifier = Modifier.fillMaxWidth(),
                onClick = onClick,
            )
        }
    }
}
