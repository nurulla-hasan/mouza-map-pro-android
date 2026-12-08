package com.mouzamappro.feature.subscription.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.common.BengaliNumberFormatter
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpColors
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Badge
import com.mouzamappro.core.designsystem.ui.BadgeSize
import com.mouzamappro.core.designsystem.ui.BadgeVariant
import com.mouzamappro.core.designsystem.ui.Button
import com.mouzamappro.core.designsystem.ui.ButtonSize
import com.mouzamappro.core.designsystem.ui.ButtonVariant
import com.mouzamappro.core.designsystem.ui.Card
import com.mouzamappro.core.designsystem.ui.CardVariant
import com.mouzamappro.core.offline.ProAccessStatus
import com.mouzamappro.feature.subscription.domain.SubscriptionPlan
import com.mouzamappro.feature.subscription.domain.UserSubscription

@Composable
internal fun ActiveSubscriptionBanner(
    activeSubscription: UserSubscription?,
    endDateFallback: String?,
    uiState: PricingUiState,
    onRefreshClick: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val planName = activeSubscription?.plan?.name ?: "প্রো মেম্বারশিপ"
    val endDateLabel = formatBengaliDate(activeSubscription?.endDate ?: endDateFallback)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MmpRadius.shapeLg,
        color = colors.primary.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.35f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MmpSpacing.md),
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(MmpRadius.shapeMd)
                        .background(colors.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = colors.primaryForeground,
                        modifier = Modifier.size(18.dp),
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
                            text = "সক্রিয় প্ল্যান: $planName",
                            style = typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.foreground,
                            modifier = Modifier.weight(1f, fill = false),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Badge(
                            text = "সক্রিয়",
                            variant = BadgeVariant.Pro,
                            size = BadgeSize.Sm,
                        )
                    }
                    Text(
                        text = "মেয়াদ শেষ: $endDateLabel • সকল প্রো টুল আনলকড",
                        style = typography.labelMedium,
                        color = colors.mutedForeground,
                    )
                }
            }

            if (uiState.proAccessState.status is ProAccessStatus.Valid) {
                OfflineLeaseStatusCard(
                    proAccessState = uiState.proAccessState,
                    isOnline = uiState.isOnline,
                    compact = true,
                    onRefreshClick = onRefreshClick,
                    isRefreshing = uiState.isRefreshing,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
internal fun PendingApprovalBanner(pendingSubscription: UserSubscription) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val planName = pendingSubscription.plan?.name ?: "প্রো প্ল্যান"
    val methodBn = formatPaymentMethodBn(pendingSubscription.paymentMethod)
    val trxId = pendingSubscription.transactionId.orEmpty()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MmpRadius.shapeLg,
        color = colors.clay.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, colors.clay.copy(alpha = 0.35f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MmpSpacing.md),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(MmpRadius.shapeMd)
                    .background(colors.clay.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = colors.clay,
                    modifier = Modifier.size(18.dp),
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
                        text = "পেমেন্ট যাচাই চলছে: $planName",
                        style = typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.foreground,
                        modifier = Modifier.weight(1f, fill = false),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Badge(
                        text = "পর্যালোচনাধীন",
                        variant = BadgeVariant.BestOffer,
                        size = BadgeSize.Sm,
                    )
                }

                Text(
                    text = buildString {
                        append("মাধ্যম: $methodBn")
                        if (trxId.isNotBlank()) {
                            append(" • TrxID: $trxId")
                        }
                    },
                    style = typography.labelMedium,
                    color = colors.foreground,
                )

                Text(
                    text = "আমাদের টিম ট্রানজ্যাকশনটি যাচাই করছে। সাধারণত ১৫–৩০ মিনিটের মধ্যে (সর্বোচ্চ ২ ঘণ্টা) আপনার প্রো মেম্বারশিপ সক্রিয় হয়ে যাবে।",
                    style = typography.bodyMedium,
                    color = colors.mutedForeground,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PlanTierCard(
    plan: SubscriptionPlan,
    tierStyle: TierAccentStyle,
    isActivePlan: Boolean,
    isPendingPlan: Boolean,
    isDowngrade: Boolean,
    isUpgrade: Boolean,
    isPopular: Boolean,
    isAuthenticated: Boolean,
    activeEndDate: String?,
    onSelect: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val priceBn = BengaliNumberFormatter.formatInteger(plan.priceBdt)
    val periodLabel = formatBillingPeriodBn(plan)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MmpRadius.shapeLg,
        color = colors.card,
        contentColor = colors.cardForeground,
        border = BorderStroke(
            width = if (isActivePlan || isPopular) 1.5.dp else 1.dp,
            color = when {
                isActivePlan -> colors.primary
                isPopular -> colors.primary.copy(alpha = 0.45f)
                else -> colors.border
            },
        ),
        shadowElevation = if (colors.isDark) 0.dp else 1.5.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MmpSpacing.md),
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = MmpSpacing.sm),
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(MmpRadius.shapeMd)
                            .background(tierStyle.iconBg),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = tierStyle.icon,
                            contentDescription = null,
                            tint = tierStyle.iconTint,
                            modifier = Modifier.size(18.dp),
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs)) {
                        Text(
                            text = plan.name,
                            style = typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.cardForeground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = formatDurationLabelBn(plan.durationDays),
                            style = typography.labelMedium,
                            color = colors.mutedForeground,
                        )
                    }
                }

                when {
                    isActivePlan -> Badge(
                        text = "বর্তমান প্ল্যান",
                        variant = BadgeVariant.Pro,
                        size = BadgeSize.Sm,
                    )
                    isPendingPlan -> Badge(
                        text = "পেন্ডিং",
                        variant = BadgeVariant.BestOffer,
                        size = BadgeSize.Sm,
                    )
                    isPopular -> Badge(
                        text = plan.discountBadge?.takeIf { it.isNotBlank() } ?: "সেরা পছন্দ",
                        variant = BadgeVariant.Pending,
                        size = BadgeSize.Sm,
                    )
                    !plan.discountBadge.isNullOrBlank() -> Badge(
                        text = plan.discountBadge,
                        variant = tierStyle.badgeVariant,
                        size = BadgeSize.Sm,
                    )
                }
            }

            if (!plan.description.isNullOrBlank()) {
                Text(
                    text = plan.description,
                    style = typography.bodyMedium,
                    color = colors.mutedForeground,
                )
            }

            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                Text(
                    text = "৳$priceBn",
                    style = typography.displayLarge,
                    color = colors.foreground,
                )
                val original = plan.originalPriceBdt
                if (original != null && original > plan.priceBdt) {
                    Text(
                        text = "৳${BengaliNumberFormatter.formatInteger(original)}",
                        style = typography.bodyMedium.copy(
                            textDecoration = TextDecoration.LineThrough,
                        ),
                        color = colors.mutedForeground,
                        modifier = Modifier.padding(bottom = MmpSpacing.xs),
                    )
                }
                if (periodLabel.isNotBlank()) {
                    Text(
                        text = periodLabel,
                        style = typography.labelMedium,
                        color = colors.mutedForeground,
                        modifier = Modifier.padding(bottom = MmpSpacing.xs),
                    )
                }
            }

            if (isActivePlan && !activeEndDate.isNullOrBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MmpRadius.shapeSm,
                    color = colors.primary.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.25f)),
                ) {
                    Text(
                        text = "মেয়াদ শেষ: ${formatBengaliDate(activeEndDate)}",
                        style = typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.primary,
                        modifier = Modifier.padding(horizontal = MmpSpacing.sm, vertical = MmpSpacing.xs),
                    )
                }
            }

            HorizontalDivider(thickness = 1.dp, color = colors.border)

            if (plan.tools.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                ) {
                    plan.tools.forEach { toolName ->
                        Badge(
                            text = toolName,
                            variant = tierStyle.badgeVariant,
                            size = BadgeSize.Sm,
                        )
                    }
                }
            }

            if (plan.features.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs)) {
                    plan.features.forEach { feature ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = MmpSpacing.xs)
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(tierStyle.checkBg),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = null,
                                    tint = tierStyle.checkTint,
                                    modifier = Modifier.size(11.dp),
                                )
                            }
                            Text(
                                text = feature,
                                style = typography.bodyMedium,
                                color = colors.cardForeground,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            val ctaText = when {
                isDowngrade -> "ডাউনগ্রেড অনুপলব্ধ"
                isPendingPlan -> "পেমেন্ট ভেরিফিকেশন চলছে"
                !isAuthenticated -> "সাইন ইন করে সাবস্ক্রাইব করুন"
                isActivePlan -> "মেয়াদ বাড়ান"
                isUpgrade -> "আপগ্রেড করুন"
                isPopular -> "এখনই সাবস্ক্রাইব করুন"
                else -> "প্ল্যান নির্বাচন করুন"
            }

            val buttonVariant = when {
                isDowngrade || isPendingPlan -> ButtonVariant.Outline
                isPopular || isUpgrade -> ButtonVariant.Default
                else -> ButtonVariant.Outline
            }

            Button(
                text = ctaText,
                variant = buttonVariant,
                size = ButtonSize.Default,
                enabled = !isDowngrade && !isPendingPlan,
                modifier = Modifier.fillMaxWidth(),
                onClick = onSelect,
            )
        }
    }
}

@Composable
internal fun FreeVsProComparisonCard(plans: List<SubscriptionPlan>) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val lowestPrice = plans.minOfOrNull { it.priceBdt } ?: 299
    val lowestPriceBn = BengaliNumberFormatter.formatInteger(lowestPrice)

    val freeItems = listOf(
        "জমির একক রূপান্তর (শতক, কাঠা, বিঘা, একর)",
        "জমি বণ্টন ও মুসলিম ফারায়েজ ক্যালকুলেটর",
        "সার্ভেয়ার ডিরেক্টরি সার্চ ও সরাসরি যোগাযোগ",
    )
    val proItems = listOf(
        "সব ফ্রি টুল + ডিজিটাল দাগ পরিমাপ ও মৌজা স্টুডিও",
        "CS-BS প্যান্টাগ্রাফ, ভেক্টর ট্রেসার ও ম্যাপ জয়েন্ট",
        "Google Earth KMZ মেকার, ক্লাউড সিঙ্ক ও PDF রিপোর্ট",
    )

    Card(
        variant = CardVariant.Outlined,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ফ্রি বনাম প্রো সুবিধা",
                        style = typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.cardForeground,
                    )
                    Text(
                        text = "আপনার কাজের ধরন অনুযায়ী সঠিক প্ল্যান বেছে নিন",
                        style = typography.bodyMedium,
                        color = colors.mutedForeground,
                    )
                }
                Badge(
                    text = "তুলনা",
                    variant = BadgeVariant.Free,
                    size = BadgeSize.Sm,
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MmpRadius.shapeMd,
                color = colors.muted,
                border = BorderStroke(1.dp, colors.border),
            ) {
                Column(
                    modifier = Modifier.padding(MmpSpacing.md),
                    verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = null,
                                tint = colors.blueprint,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "ফ্রি অ্যাক্সেস (৳০)",
                                style = typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.foreground,
                            )
                        }
                        Badge(text = "ফ্রি", variant = BadgeVariant.Free, size = BadgeSize.Sm)
                    }
                    freeItems.forEach { item ->
                        ComparisonFeatureRow(text = item, tint = colors.blueprint)
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MmpRadius.shapeMd,
                color = colors.primary.copy(alpha = 0.06f),
                border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.25f)),
            ) {
                Column(
                    modifier = Modifier.padding(MmpSpacing.md),
                    verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Star,
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "প্রো স্টুডিও (৳$lowestPriceBn থেকে)",
                                style = typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.foreground,
                            )
                        }
                        Badge(text = "PRO", variant = BadgeVariant.Pro, size = BadgeSize.Sm)
                    }
                    proItems.forEach { item ->
                        ComparisonFeatureRow(text = item, tint = colors.primary)
                    }
                }
            }
        }
    }
}

@Composable
private fun ComparisonFeatureRow(
    text: String,
    tint: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
    ) {
        Icon(
            imageVector = Icons.Outlined.Check,
            contentDescription = null,
            tint = tint,
            modifier = Modifier
                .padding(top = MmpSpacing.xs)
                .size(16.dp),
        )
        Text(
            text = text,
            style = MmpTheme.typography.bodyMedium,
            color = MmpTheme.colors.foreground,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
internal fun ManualPaymentPolicyCard() {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    val policies = listOf(
        Triple(
            Icons.Outlined.Payments,
            "বিকাশ, নগদ ও রকেট যাচাই",
            "TrxID জমা দেওয়ার পর সাধারণত ১৫–৩০ মিনিটের মধ্যে (সর্বোচ্চ ২ ঘণ্টা) যাচাই শেষে অনুমোদনের তারিখ থেকে মেয়াদ শুরু হয়।",
        ),
        Triple(
            Icons.Outlined.Shield,
            "৭২ ঘণ্টা অফলাইন ও ডিভাইস সুরক্ষা",
            "অ্যাক্টিভ হলে ইন্টারনেট ছাড়াই ৭২ ঘণ্টা প্রো টুল চলবে। অ্যাকাউন্ট শেয়ারিং রোধে ডিভাইস-ভিত্তিক নিরাপত্তা কার্যকর থাকে।",
        ),
        Triple(
            Icons.Outlined.Storage,
            "সংরক্ষিত হিসাবের নিরাপত্তা",
            "সাবস্ক্রিপশন মেয়াদ শেষ হলেও আপনার সংরক্ষিত সকল পরিমাপ, প্লট ও ক্যালকুলেশন অ্যাকাউন্টে নিরাপদ থাকে।",
        ),
    )

    Card(
        variant = CardVariant.Muted,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "ব্যবহার ও পেমেন্ট নীতি",
                    style = typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.foreground,
                )
                Badge(
                    text = "স্বচ্ছ নীতি",
                    variant = BadgeVariant.BestOffer,
                    size = BadgeSize.Sm,
                )
            }

            policies.forEachIndexed { idx, (icon, title, body) ->
                val accent = when (idx % 3) {
                    0 -> colors.blueprint
                    1 -> colors.primary
                    else -> colors.clay
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(MmpRadius.shapeMd)
                            .background(accent.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                    ) {
                        Text(
                            text = title,
                            style = typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.foreground,
                        )
                        Text(
                            text = body,
                            style = typography.bodyMedium,
                            color = colors.mutedForeground,
                        )
                    }
                }
            }
        }
    }
}

internal data class TierAccentStyle(
    val icon: ImageVector,
    val iconBg: Color,
    val iconTint: Color,
    val checkBg: Color,
    val checkTint: Color,
    val badgeVariant: BadgeVariant,
)

internal fun resolveTierStyle(
    index: Int,
    isActivePlan: Boolean,
    colors: MmpColors,
): TierAccentStyle {
    if (isActivePlan) {
        return TierAccentStyle(
            icon = MmpIcons.Crown,
            iconBg = colors.primary.copy(alpha = 0.16f),
            iconTint = colors.primary,
            checkBg = colors.primary.copy(alpha = 0.16f),
            checkTint = colors.primary,
            badgeVariant = BadgeVariant.Pro,
        )
    }

    return when (index % 3) {
        0 -> TierAccentStyle(
            icon = Icons.Outlined.Bolt,
            iconBg = colors.blueprint.copy(alpha = 0.15f),
            iconTint = colors.blueprint,
            checkBg = colors.blueprint.copy(alpha = 0.15f),
            checkTint = colors.blueprint,
            badgeVariant = BadgeVariant.Free,
        )

        1 -> TierAccentStyle(
            icon = Icons.Outlined.AutoAwesome,
            iconBg = colors.highlight.copy(alpha = 0.24f),
            iconTint = if (colors.isDark) colors.highlight else colors.highlightForeground,
            checkBg = colors.primary.copy(alpha = 0.15f),
            checkTint = colors.primary,
            badgeVariant = BadgeVariant.Pending,
        )

        else -> TierAccentStyle(
            icon = MmpIcons.Crown,
            iconBg = colors.plum.copy(alpha = 0.15f),
            iconTint = colors.plum,
            checkBg = colors.plum.copy(alpha = 0.15f),
            checkTint = colors.plum,
            badgeVariant = BadgeVariant.BestOffer,
        )
    }
}
