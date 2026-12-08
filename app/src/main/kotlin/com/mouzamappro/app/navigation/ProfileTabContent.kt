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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mouzamappro.app.MainUiState
import com.mouzamappro.core.designsystem.common.BengaliNumberFormatter
import com.mouzamappro.core.designsystem.common.PagePadding
import com.mouzamappro.core.designsystem.common.PageWrapper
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
import com.mouzamappro.core.designsystem.ui.CardVariant
import com.mouzamappro.feature.profile.presentation.ProfileAvatar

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
            Button(
                text = "লগআউট করুন",
                onClick = onLogoutClick,
                variant = ButtonVariant.Destructive,
                size = ButtonSize.Lg,
                loading = uiState.isLoggingOut,
                loadingText = "লগআউট হচ্ছে...",
                leadingIcon = Icons.AutoMirrored.Outlined.Logout,
                modifier = Modifier.fillMaxWidth(),
            )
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

    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clickable(role = Role.Button, onClick = onOpenEditProfile),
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
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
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
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                ) {
                    Badge(
                        text = roleLabel,
                        variant = BadgeVariant.Blueprint,
                        size = BadgeSize.Sm,
                    )
                    Badge(
                        text = if (uiState.isPro) "PRO সদস্য" else "ফ্রি প্ল্যান",
                        variant = if (uiState.isPro) BadgeVariant.Highlight else BadgeVariant.Secondary,
                        size = BadgeSize.Sm,
                    )
                }
            }

            Button(
                text = "সম্পাদনা",
                onClick = onOpenEditProfile,
                variant = ButtonVariant.Outline,
                size = ButtonSize.Default,
                leadingIcon = Icons.Outlined.Edit,
            )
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
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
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
                        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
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

    Card(modifier = Modifier.fillMaxWidth()) {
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
                modifier = Modifier.weight(1f),
            )
            Button(
                text = "এডিট",
                onClick = onOpenEditProfile,
                variant = ButtonVariant.Ghost,
                size = ButtonSize.Default,
                leadingIcon = Icons.Outlined.Edit,
            )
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
                label = "হোয়াটসঅ্যাপ",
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
            modifier = Modifier.padding(horizontal = MmpSpacing.sm, vertical = MmpSpacing.sm),
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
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
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs / 2),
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

    Card(
        modifier = Modifier.fillMaxWidth(),
        variant = CardVariant.Accent,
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
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs / 2),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                ) {
                    Text(
                        text = "অতিথি মোড",
                        style = typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.cardForeground,
                    )
                    Badge(
                        text = "সিঙ্ক বন্ধ",
                        variant = BadgeVariant.Highlight,
                        size = BadgeSize.Sm,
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
