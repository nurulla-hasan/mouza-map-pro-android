package com.mouzamappro.app.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mouzamappro.app.BuildConfig
import com.mouzamappro.app.MainUiState
import com.mouzamappro.core.designsystem.common.BengaliNumberFormatter
import com.mouzamappro.core.designsystem.common.PagePadding
import com.mouzamappro.core.designsystem.common.PageWrapper
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.theme.MmpThemeMode
import com.mouzamappro.core.designsystem.ui.Button
import com.mouzamappro.core.designsystem.ui.ButtonSize
import com.mouzamappro.core.designsystem.ui.ButtonVariant
import com.mouzamappro.core.designsystem.ui.Switch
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

    val colors = MmpTheme.colors

    PageWrapper(
        modifier = modifier.fillMaxSize(),
        padding = PagePadding.Compact,
        scrollable = true,
        sectionSpacing = MmpSpacing.md,
    ) {
        if (uiState.isAuthenticated) {
            CompactProfileHeaderCard(
                uiState = uiState,
                onOpenEditProfile = onOpenEditProfile,
            )

            ContactAndAddressCard(
                uiState = uiState,
                onOpenEditProfile = onOpenEditProfile,
            )
        } else {
            CompactGuestAuthCard(
                onOpenLogin = onOpenLogin,
                onOpenRegister = onOpenRegister,
            )
        }

        if (uiState.isAuthenticated) {
            ProMembershipRowCard(
                uiState = uiState,
                onOpenPricing = onOpenPricing,
                onRefreshSubscription = onRefreshSubscription,
            )
        }

        val normalizedRole = (uiState.userProfile?.role?.takeIf { it.isNotBlank() } ?: uiState.userRole)
            ?.trim()
            ?.uppercase()
        if (uiState.isAuthenticated && normalizedRole == "SURVEYOR") {
            SurveyorActionRowCard(
                isSurveyor = true,
                onClick = onManageSurveyorProfile,
            )
        } else if (normalizedRole != "ADMIN" && normalizedRole != "SUPER_ADMIN") {
            SurveyorActionRowCard(
                isSurveyor = false,
                onClick = onJoinAsSurveyor,
            )
        }

        AccountSettingsCard(
            uiState = uiState,
            onThemeModeSelected = onThemeModeSelected,
            onOpenChangePassword = onOpenChangePassword,
            onTriggerSync = onTriggerSync,
        )

        AppVersionRowCard()

        if (uiState.isAuthenticated) {
            SoftLogoutButton(
                isLoggingOut = uiState.isLoggingOut,
                onClick = onLogoutClick,
            )
        }

        Spacer(modifier = Modifier.height(MmpSpacing.xs))
        // Keep colors reference crisp for Light/Dark consistency
        if (colors.isDark && false) {
            Spacer(modifier = Modifier.height(0.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CompactProfileHeaderCard(
    uiState: MainUiState,
    onOpenEditProfile: () -> Unit,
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

    CleanCard {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clickable(onClick = onOpenEditProfile),
                ) {
                    ProfileAvatar(
                        name = displayName,
                        imageUrl = profile?.imageUrl,
                        isPro = uiState.isPro,
                        size = 56.dp,
                    )
                    Surface(
                        shape = CircleShape,
                        color = colors.primary,
                        border = BorderStroke(1.5.dp, colors.card),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(20.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.PhotoCamera,
                                contentDescription = "ছবি পরিবর্তন",
                                tint = colors.primaryForeground,
                                modifier = Modifier.size(11.dp),
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = displayName,
                        style = typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.cardForeground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (!displayEmail.isNullOrBlank()) {
                        Text(
                            text = displayEmail,
                            style = typography.labelMedium,
                            color = colors.mutedForeground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        SoftPillBadge(
                            text = roleLabel,
                            containerColor = colors.blueprint.copy(alpha = 0.12f),
                            contentColor = colors.blueprint,
                        )
                        SoftPillBadge(
                            text = if (uiState.isPro) "PRO সদস্য" else "ফ্রি প্ল্যান",
                            containerColor = if (uiState.isPro) {
                                colors.highlight
                            } else {
                                colors.muted
                            },
                            contentColor = if (uiState.isPro) {
                                colors.highlightForeground
                            } else {
                                colors.mutedForeground
                            },
                        )
                    }
                }

                Surface(
                    onClick = onOpenEditProfile,
                    shape = MmpRadius.shapeMd,
                    color = colors.card,
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier.defaultMinSize(minHeight = 34.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = null,
                            tint = colors.foreground,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "সম্পাদনা",
                            style = typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.foreground,
                        )
                    }
                }
            }

            if (locationText.isNotEmpty() || profile != null) {
                HorizontalDivider(color = colors.border)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = MmpIcons.MapPin,
                            contentDescription = null,
                            tint = colors.clay,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = locationText.ifEmpty { "ঠিকানা যোগ করা হয়নি" },
                            style = typography.labelMedium,
                            color = colors.mutedForeground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    if (profile != null) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.VerifiedUser,
                                contentDescription = null,
                                tint = if (profile.emailVerified) colors.primary else colors.goldForeground,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = if (profile.emailVerified) "ইমেইল যাচাইকৃত" else "অযাচাইকৃত",
                                style = typography.labelMedium,
                                fontWeight = FontWeight.Medium,
                                color = if (profile.emailVerified) colors.primary else colors.mutedForeground,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ContactAndAddressCard(
    uiState: MainUiState,
    onOpenEditProfile: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val profile = uiState.userProfile

    val phoneText = profile?.phone?.trim()?.takeIf { it.isNotEmpty() }
        ?.let { BengaliNumberFormatter.toBengaliDigits(it) }
        ?: "যোগ করা হয়নি"
    val whatsappText = profile?.whatsappNumber?.trim()?.takeIf { it.isNotEmpty() }
        ?.let { BengaliNumberFormatter.toBengaliDigits(it) }
        ?: "যোগ করা হয়নি"
    val addressText = listOfNotNull(
        profile?.upazila?.trim()?.takeIf { it.isNotEmpty() },
        profile?.district?.trim()?.takeIf { it.isNotEmpty() },
    ).joinToString(", ").ifEmpty { "জেলা ও উপজেলা যোগ করুন" }

    CleanCard {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "যোগাযোগ ও ঠিকানা তথ্য",
                    style = typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.cardForeground,
                )
                Row(
                    modifier = Modifier
                        .clip(MmpRadius.shapeSm)
                        .clickable(onClick = onOpenEditProfile)
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = "এডিট",
                        style = typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.primary,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                CompactInfoTile(
                    icon = Icons.Outlined.Phone,
                    accentColor = colors.primary,
                    label = "ফোন নম্বর",
                    value = phoneText,
                    modifier = Modifier.weight(1f),
                )
                CompactInfoTile(
                    icon = Icons.Outlined.ChatBubbleOutline,
                    accentColor = colors.blueprint,
                    label = "WhatsApp",
                    value = whatsappText,
                    modifier = Modifier.weight(1f),
                )
            }

            CompactInfoTile(
                icon = Icons.Outlined.LocationOn,
                accentColor = colors.clay,
                label = "বর্তমান ঠিকানা",
                value = addressText,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun CompactInfoTile(
    icon: ImageVector,
    accentColor: Color,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    Surface(
        modifier = modifier,
        shape = MmpRadius.shapeMd,
        color = colors.muted.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, colors.border),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PastelIconBox(
                icon = icon,
                accentColor = accentColor,
                size = 32.dp,
                iconSize = 16.dp,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                Text(
                    text = label,
                    style = typography.labelMedium,
                    color = colors.mutedForeground,
                    maxLines = 1,
                )
                Text(
                    text = value,
                    style = typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.cardForeground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun CompactGuestAuthCard(
    onOpenLogin: () -> Unit,
    onOpenRegister: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    CleanCard(
        containerColor = colors.primary.copy(alpha = 0.06f),
        borderColor = colors.primary.copy(alpha = 0.25f),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PastelIconBox(
                    icon = MmpIcons.User,
                    accentColor = colors.primary,
                    size = 40.dp,
                    iconSize = 20.dp,
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "অতিথি মোড",
                            style = typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.cardForeground,
                        )
                        SoftPillBadge(
                            text = "সিঙ্ক বন্ধ",
                            containerColor = colors.highlight,
                            contentColor = colors.highlightForeground,
                        )
                    }
                    Text(
                        text = "হিসাব সংরক্ষণ ও PRO সুবিধার জন্য সাইন ইন করুন।",
                        style = typography.labelMedium,
                        color = colors.mutedForeground,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                Button(
                    text = "সাইন ইন",
                    variant = ButtonVariant.Default,
                    size = ButtonSize.Default,
                    leadingIcon = Icons.AutoMirrored.Outlined.Login,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenLogin,
                )
                Button(
                    text = "নতুন অ্যাকাউন্ট",
                    variant = ButtonVariant.Outline,
                    size = ButtonSize.Default,
                    leadingIcon = Icons.Outlined.PersonAdd,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenRegister,
                )
            }
        }
    }
}

@Composable
private fun ProMembershipRowCard(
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

    val accentColor = if (uiState.isPro) colors.primary else colors.clay

    CleanCard(onClick = onOpenPricing) {
        Column(verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm)) {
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
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = if (uiState.isPro) "প্রো মেম্বারশিপ" else "প্রো-তে আপগ্রেড করুন",
                            style = typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.cardForeground,
                        )
                        SoftPillBadge(
                            text = if (uiState.isPro) "ACTIVE" else "ফ্রি",
                            containerColor = if (uiState.isPro) {
                                colors.primary.copy(alpha = 0.14f)
                            } else {
                                accentColor.copy(alpha = 0.14f)
                            },
                            contentColor = if (uiState.isPro) colors.primary else accentColor,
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
}

@Composable
private fun SurveyorActionRowCard(
    isSurveyor: Boolean,
    onClick: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val accentColor = if (isSurveyor) colors.blueprint else colors.primary

    CleanCard(onClick = onClick) {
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
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = if (isSurveyor) "সার্ভেয়ার প্রোফাইল ম্যানেজ" else "সার্ভেয়ার হিসেবে যোগ দিন",
                        style = typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.cardForeground,
                    )
                    SoftPillBadge(
                        text = if (isSurveyor) "সার্ভেয়ার" else "নতুন",
                        containerColor = if (isSurveyor) {
                            colors.blueprint.copy(alpha = 0.14f)
                        } else {
                            colors.highlight
                        },
                        contentColor = if (isSurveyor) {
                            colors.blueprint
                        } else {
                            colors.highlightForeground
                        },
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
private fun AccountSettingsCard(
    uiState: MainUiState,
    onThemeModeSelected: (MmpThemeMode) -> Unit,
    onOpenChangePassword: () -> Unit,
    onTriggerSync: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    CleanCard {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
        ) {
            Text(
                text = "অ্যাকাউন্ট সেটিংস",
                style = typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = colors.cardForeground,
            )

            // 1. Dark/Light Theme switch row (Amber / Gold pastel)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MmpRadius.shapeMd)
                    .clickable {
                        onThemeModeSelected(if (colors.isDark) MmpThemeMode.Light else MmpThemeMode.Dark)
                    }
                    .padding(vertical = 2.dp),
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
                    onCheckedChange = { isDark ->
                        onThemeModeSelected(if (isDark) MmpThemeMode.Dark else MmpThemeMode.Light)
                    },
                )
            }

            if (uiState.isAuthenticated) {
                HorizontalDivider(color = colors.border)

                // 2. Security / Change Password row (Plum pastel)
                SettingsActionRow(
                    icon = MmpIcons.KeyRound,
                    accentColor = colors.plum,
                    title = "নিরাপত্তা",
                    subtitle = "পাসওয়ার্ড পরিবর্তন করুন",
                    actionLabel = "পরিবর্তন",
                    onClick = onOpenChangePassword,
                )

                HorizontalDivider(color = colors.border)

                // 3. Cloud Sync row (Blueprint pastel)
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
                    badgeColor = colors.clay,
                    onClick = onTriggerSync,
                )
            }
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
    badgeColor: Color = accentColor,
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
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = title,
                    style = typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.cardForeground,
                )
                if (!badgeText.isNullOrBlank()) {
                    SoftPillBadge(
                        text = badgeText,
                        containerColor = badgeColor.copy(alpha = 0.14f),
                        contentColor = badgeColor,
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

        Surface(
            onClick = onClick,
            enabled = actionEnabled,
            shape = MmpRadius.shapeMd,
            color = colors.card,
            border = BorderStroke(1.dp, colors.border),
            modifier = Modifier.defaultMinSize(minHeight = 34.dp),
        ) {
            Box(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = actionLabel,
                    style = typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (actionEnabled) colors.foreground else colors.mutedForeground,
                )
            }
        }
    }
}

@Composable
private fun AppVersionRowCard() {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    CleanCard {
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
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "মৌজা ম্যাপ প্রো",
                        style = typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.cardForeground,
                    )
                    SoftPillBadge(
                        text = "v${BuildConfig.VERSION_NAME}",
                        containerColor = colors.primary.copy(alpha = 0.13f),
                        contentColor = colors.primary,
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
private fun SoftLogoutButton(
    isLoggingOut: Boolean,
    onClick: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    Surface(
        onClick = onClick,
        enabled = !isLoggingOut,
        shape = MmpRadius.shapeLg,
        color = colors.destructive.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, colors.destructive.copy(alpha = 0.25f)),
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 46.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MmpSpacing.md, vertical = 11.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (isLoggingOut) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = colors.destructive,
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = "লগআউট হচ্ছে...",
                    style = typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.destructive,
                )
            } else {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Logout,
                    contentDescription = null,
                    tint = colors.destructive,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = "লগআউট করুন",
                    style = typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.destructive,
                )
            }
        }
    }
}

@Composable
private fun CleanCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MmpTheme.colors.card,
    borderColor: Color = MmpTheme.colors.border,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val shape = MmpRadius.shapeLg
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = containerColor,
            contentColor = MmpTheme.colors.cardForeground,
            border = BorderStroke(1.dp, borderColor),
        ) {
            Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                content()
            }
        }
    } else {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = containerColor,
            contentColor = MmpTheme.colors.cardForeground,
            border = BorderStroke(1.dp, borderColor),
        ) {
            Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                content()
            }
        }
    }
}

@Composable
private fun PastelIconBox(
    icon: ImageVector,
    accentColor: Color,
    size: androidx.compose.ui.unit.Dp = 38.dp,
    iconSize: androidx.compose.ui.unit.Dp = 19.dp,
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

@Composable
private fun SoftPillBadge(
    text: String,
    containerColor: Color,
    contentColor: Color,
) {
    Surface(
        shape = MmpRadius.shapeFull,
        color = containerColor,
        contentColor = contentColor,
    ) {
        Text(
            text = text,
            style = MmpTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
        )
    }
}
