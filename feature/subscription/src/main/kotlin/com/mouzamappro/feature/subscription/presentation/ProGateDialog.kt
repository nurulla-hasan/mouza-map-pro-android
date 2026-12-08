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
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.component.MmpBadge
import com.mouzamappro.core.designsystem.component.MmpBadgeVariant
import com.mouzamappro.core.designsystem.component.MmpButton
import com.mouzamappro.core.designsystem.component.MmpButtonSize
import com.mouzamappro.core.designsystem.component.MmpButtonVariant
import com.mouzamappro.core.designsystem.component.MmpDialog
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.offline.ProAccessStatus
import com.mouzamappro.feature.subscription.domain.ProAccessState

/**
 * Reusable Pro gate dialog built on [MmpDialog] that cleanly distinguishes
 * `NoLease`, `OfflineExpired`, `OnlineRevalidationRequired`, `InvalidSignature`, and `ClockTampered`.
 */
@Composable
fun ProGateDialog(
    proAccessState: ProAccessState,
    isAuthenticated: Boolean,
    isOnline: Boolean,
    onDismiss: () -> Unit,
    onNavigateToPricing: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onRefreshAccess: () -> Unit,
    featureTitle: String? = null,
    isRefreshing: Boolean = false,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val gate = resolveGateContent(
        status = proAccessState.status,
        isAuthenticated = isAuthenticated,
        isOnline = isOnline,
        featureTitle = featureTitle,
        colors = colors,
    )

    MmpDialog(
        onDismissRequest = onDismiss,
        title = gate.title,
        subtitle = featureTitle?.takeIf { it.isNotBlank() }?.let { "প্রো টুল: $it" },
        footer = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                when (proAccessState.status) {
                    ProAccessStatus.NoLease -> {
                        if (!isAuthenticated) {
                            MmpButton(
                                text = "সাইন ইন করুন",
                                variant = MmpButtonVariant.Primary,
                                size = MmpButtonSize.ExtraLarge,
                                leadingIcon = Icons.AutoMirrored.Outlined.Login,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    onDismiss()
                                    onNavigateToLogin()
                                },
                            )
                            MmpButton(
                                text = "প্রো প্ল্যান দেখুন",
                                variant = MmpButtonVariant.Outline,
                                size = MmpButtonSize.ExtraLarge,
                                leadingIcon = Icons.Outlined.WorkspacePremium,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    onDismiss()
                                    onNavigateToPricing()
                                },
                            )
                        } else {
                            MmpButton(
                                text = "প্রো প্ল্যানে আপগ্রেড করুন",
                                variant = MmpButtonVariant.Primary,
                                size = MmpButtonSize.ExtraLarge,
                                leadingIcon = Icons.Outlined.WorkspacePremium,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    onDismiss()
                                    onNavigateToPricing()
                                },
                            )
                            if (isOnline) {
                                MmpButton(
                                    text = "ইতোমধ্যে সাবস্ক্রিপশন থাকলে রিফ্রেশ করুন",
                                    loadingText = "যাচাই হচ্ছে...",
                                    variant = MmpButtonVariant.Outline,
                                    size = MmpButtonSize.ExtraLarge,
                                    leadingIcon = Icons.Outlined.Refresh,
                                    isLoading = isRefreshing,
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = onRefreshAccess,
                                )
                            }
                        }
                    }

                    is ProAccessStatus.OfflineExpired,
                    ProAccessStatus.OnlineRevalidationRequired,
                    ProAccessStatus.InvalidSignature,
                    -> {
                        MmpButton(
                            text = if (isOnline) "অনলাইনে রিফ্রেশ করুন" else "ইন্টারনেট সংযোগ দিয়ে রিফ্রেশ করুন",
                            loadingText = "যাচাই হচ্ছে...",
                            variant = MmpButtonVariant.Primary,
                            size = MmpButtonSize.ExtraLarge,
                            leadingIcon = Icons.Outlined.Refresh,
                            enabled = isOnline && !isRefreshing,
                            isLoading = isRefreshing,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = onRefreshAccess,
                        )
                        MmpButton(
                            text = "প্রো প্ল্যান দেখুন",
                            variant = MmpButtonVariant.Outline,
                            size = MmpButtonSize.ExtraLarge,
                            leadingIcon = Icons.Outlined.WorkspacePremium,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                onDismiss()
                                onNavigateToPricing()
                            },
                        )
                    }

                    ProAccessStatus.ClockTampered -> {
                        MmpButton(
                            text = if (isOnline) "সময় ঠিক করে পুনরায় যাচাই করুন" else "ইন্টারনেট সংযোগ চালু করে যাচাই করুন",
                            loadingText = "যাচাই হচ্ছে...",
                            variant = MmpButtonVariant.Destructive,
                            size = MmpButtonSize.ExtraLarge,
                            leadingIcon = Icons.Outlined.Refresh,
                            enabled = isOnline && !isRefreshing,
                            isLoading = isRefreshing,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = onRefreshAccess,
                        )
                        MmpButton(
                            text = "বন্ধ করুন",
                            variant = MmpButtonVariant.Outline,
                            size = MmpButtonSize.ExtraLarge,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = onDismiss,
                        )
                    }

                    is ProAccessStatus.Valid -> {
                        MmpButton(
                            text = "ঠিক আছে",
                            variant = MmpButtonVariant.Primary,
                            size = MmpButtonSize.ExtraLarge,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = onDismiss,
                        )
                    }
                }
            }
        },
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MmpRadius.shapeLg,
            color = gate.accentColor.copy(alpha = 0.08f),
            border = BorderStroke(1.dp, gate.accentColor.copy(alpha = 0.28f)),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .padding(MmpSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.md),
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(MmpRadius.shapeMd)
                        .background(gate.accentColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = gate.icon,
                        contentDescription = null,
                        tint = gate.accentColor,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                ) {
                    MmpBadge(
                        text = gate.badgeText,
                        variant = gate.badgeVariant,
                    )
                    Text(
                        text = gate.headline,
                        style = typography.titleMedium,
                        color = colors.popoverForeground,
                    )
                }
            }
        }

        Text(
            text = gate.message,
            style = typography.bodyLarge,
            color = colors.popoverForeground,
        )

        if (!gate.hint.isNullOrBlank()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MmpRadius.shapeMd,
                color = colors.muted,
                border = BorderStroke(1.dp, colors.border),
            ) {
                Text(
                    text = gate.hint,
                    style = typography.bodyMedium,
                    color = colors.mutedForeground,
                    modifier = Modifier.padding(MmpSpacing.md),
                )
            }
        }
    }
}

private data class GateDialogContent(
    val title: String,
    val badgeText: String,
    val badgeVariant: MmpBadgeVariant,
    val headline: String,
    val message: String,
    val hint: String? = null,
    val accentColor: Color,
    val icon: ImageVector,
)

private fun resolveGateContent(
    status: ProAccessStatus,
    isAuthenticated: Boolean,
    isOnline: Boolean,
    featureTitle: String?,
    colors: com.mouzamappro.core.designsystem.theme.MmpColors,
): GateDialogContent {
    val toolPrefix = featureTitle?.takeIf { it.isNotBlank() }?.let { "“$it” " } ?: "এই "
    return when (status) {
        ProAccessStatus.NoLease -> GateDialogContent(
            title = "প্রো মেম্বারশিপ প্রয়োজন",
            badgeText = "PRO ফিচার",
            badgeVariant = MmpBadgeVariant.Pro,
            headline = if (isAuthenticated) "সক্রিয় প্রো প্ল্যান নেই" else "অ্যাকাউন্টে সাইন ইন করুন",
            message = if (isAuthenticated) {
                "${toolPrefix}টুলটি ব্যবহার করতে মৌজা ম্যাপ প্রো প্ল্যানে আপগ্রেড করুন। বিকাশ, নগদ বা রকেটের মাধ্যমে সহজেই সক্রিয় করা যাবে।"
            } else {
                "${toolPrefix}টুলটি ব্যবহার করতে আপনার অ্যাকাউন্টে সাইন ইন করুন অথবা প্রো প্ল্যান দেখুন।"
            },
            hint = "একবার সক্রিয় হলে ইন্টারনেট ছাড়াও একটানা ৭২ ঘণ্টা অফলাইনে কাজ করতে পারবেন।",
            accentColor = colors.primary,
            icon = Icons.Outlined.Lock,
        )

        is ProAccessStatus.OfflineExpired -> GateDialogContent(
            title = "অফলাইন মেয়াদ শেষ হয়েছে",
            badgeText = "৭২ ঘণ্টা পূর্ণ",
            badgeVariant = MmpBadgeVariant.Pending,
            headline = "অনলাইন যাচাই প্রয়োজন",
            message = "নিরাপত্তার জন্য অফলাইন প্রো লাইসেন্স প্রতি ৭২ ঘণ্টা পরপর একবার ইন্টারনেটে যাচাই করতে হয়।",
            hint = if (isOnline) {
                "নিচের ‘অনলাইনে রিফ্রেশ করুন’ বাটনে চাপ দিলে আপনার লাইসেন্স সাথে সাথে নবায়ন হবে।"
            } else {
                "আপনি এখন অফলাইনে আছেন। ওয়াই-ফাই বা মোবাইল ডেটা চালু করে রিফ্রেশ করুন।"
            },
            accentColor = colors.clay,
            icon = Icons.Outlined.Schedule,
        )

        ProAccessStatus.OnlineRevalidationRequired -> GateDialogContent(
            title = "সাবস্ক্রিপশন পুনঃযাচাই প্রয়োজন",
            badgeText = "নবায়ন",
            badgeVariant = MmpBadgeVariant.Free,
            headline = "মেয়াদ শেষ বা হালনাগাদ বাকি",
            message = "আপনার প্রো সাবস্ক্রিপশনের সর্বশেষ অবস্থা যাচাই করতে ইন্টারনেটে যুক্ত হয়ে রিফ্রেশ করুন।",
            hint = "সাবস্ক্রিপশনের মেয়াদ শেষ হয়ে থাকলে প্রো প্ল্যান পেজ থেকে মেয়াদ বাড়িয়ে নিন।",
            accentColor = colors.blueprint,
            icon = Icons.Outlined.Refresh,
        )

        ProAccessStatus.ClockTampered -> GateDialogContent(
            title = "ডিভাইসের সময় ত্রুটি",
            badgeText = "সময় অসামঞ্জস্য",
            badgeVariant = MmpBadgeVariant.Destructive,
            headline = "ফোনের তারিখ ও সময় সঠিক নয়",
            message = "ডিভাইসের তারিখ বা সময় পেছানো শনাক্ত হওয়ায় নিরাপত্তার স্বার্থে অফলাইন প্রো অ্যাক্সেস সাময়িকভাবে বন্ধ রাখা হয়েছে।",
            hint = "ফোনের Settings > Date & time থেকে ‘Automatic date & time’ চালু করুন এবং ইন্টারনেটে যুক্ত হয়ে পুনরায় যাচাই করুন।",
            accentColor = colors.destructive,
            icon = Icons.Outlined.WarningAmber,
        )

        ProAccessStatus.InvalidSignature -> GateDialogContent(
            title = "লাইসেন্স যাচাই ব্যর্থ",
            badgeText = "পুনঃযাচাই",
            badgeVariant = MmpBadgeVariant.Destructive,
            headline = "স্থানীয় প্রো লাইসেন্স মেলেনি",
            message = "সংরক্ষিত অফলাইন প্রো লাইসেন্সটি এই অ্যাকাউন্টের সাথে মেলেনি বা ক্ষতিগ্রস্ত হয়েছে।",
            hint = "অনলাইনে যুক্ত হয়ে রিফ্রেশ করুন অথবা প্রো প্ল্যান পেজ থেকে অবস্থা দেখুন।",
            accentColor = colors.destructive,
            icon = MmpIcons.AlertCircle,
        )

        is ProAccessStatus.Valid -> GateDialogContent(
            title = "প্রো অ্যাক্সেস সক্রিয়",
            badgeText = "PRO",
            badgeVariant = MmpBadgeVariant.Pro,
            headline = "সকল প্রো টুল আনলকড",
            message = "আপনার প্রো মেম্বারশিপ সক্রিয় রয়েছে।",
            accentColor = colors.primary,
            icon = Icons.Outlined.WorkspacePremium,
        )
    }
}
