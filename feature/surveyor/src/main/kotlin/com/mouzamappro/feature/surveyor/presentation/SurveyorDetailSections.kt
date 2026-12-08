package com.mouzamappro.feature.surveyor.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.RateReview
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.common.BengaliNumberFormatter
import com.mouzamappro.core.designsystem.common.StarRating
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Badge
import com.mouzamappro.core.designsystem.ui.BadgeVariant
import com.mouzamappro.core.designsystem.ui.Button
import com.mouzamappro.core.designsystem.ui.ButtonSize
import com.mouzamappro.core.designsystem.ui.ButtonVariant
import com.mouzamappro.core.designsystem.ui.Card
import com.mouzamappro.core.designsystem.ui.CardVariant
import com.mouzamappro.core.designsystem.ui.Skeleton
import com.mouzamappro.core.designsystem.ui.SkeletonCircle
import com.mouzamappro.feature.surveyor.domain.PublicSurveyor
import com.mouzamappro.feature.surveyor.domain.SurveyorReview
import com.mouzamappro.feature.surveyor.domain.SurveyorServiceArea
import com.mouzamappro.feature.surveyor.domain.SurveyorServiceItem

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SurveyorHeroSummaryCard(surveyor: PublicSurveyor) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val locationLabel = surveyor.primaryLocationLabel()
    val ratingColor = if (colors.isDark) colors.gold else colors.goldForeground

    Card(
        variant = CardVariant.Default,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                SurveyorAvatar(
                    name = surveyor.name,
                    imageUrl = surveyor.imageUrl,
                    isPro = surveyor.isSubscribed,
                    size = 56.dp,
                    accentColor = colors.primary,
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = surveyor.name,
                        style = typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.cardForeground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                    ) {
                        if (surveyor.isVerified) {
                            Badge(
                                text = "যাচাইকৃত সার্ভেয়ার",
                                variant = BadgeVariant.Pro,
                                leadingIcon = MmpIcons.BadgeCheck,
                            )
                        }
                        if (surveyor.isSubscribed) {
                            Badge(
                                text = "প্রো",
                                variant = BadgeVariant.Highlight,
                                leadingIcon = MmpIcons.Crown,
                            )
                        }
                    }

                    if (!locationLabel.isNullOrBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                        ) {
                            Icon(
                                imageVector = MmpIcons.MapPin,
                                contentDescription = null,
                                tint = colors.blueprint,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = locationLabel,
                                style = typography.labelMedium,
                                color = colors.mutedForeground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            if (surveyor.headline.isNotBlank()) {
                Text(
                    text = surveyor.headline,
                    style = typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = colors.foreground,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
            ) {
                HeroStatBox(
                    label = "গড় রেটিং",
                    value = formatRatingBn(surveyor.rating),
                    accentColor = ratingColor,
                    modifier = Modifier.weight(1f),
                )
                HeroStatBox(
                    label = "মোট রিভিউ",
                    value = BengaliNumberFormatter.formatInteger(surveyor.totalReviews),
                    accentColor = colors.blueprint,
                    modifier = Modifier.weight(1f),
                )
                HeroStatBox(
                    label = "অভিজ্ঞতা",
                    value = formatExperienceBn(surveyor.experienceYears),
                    accentColor = colors.clay,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun HeroStatBox(
    label: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    Surface(
        modifier = modifier,
        shape = MmpRadius.shapeSm,
        color = accentColor.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.20f)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = MmpSpacing.xs, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            Text(
                text = value,
                style = typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = label,
                style = typography.labelMedium,
                color = colors.mutedForeground,
                maxLines = 1,
            )
        }
    }
}

@Composable
internal fun SurveyorActionRow(
    surveyor: PublicSurveyor,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
    onWriteReview: () -> Unit,
) {
    val dialPhone = normalizeDialPhone(surveyor.phone)
    val whatsAppUrl = buildWhatsAppUrl(
        surveyor.whatsappNumber?.takeIf { it.isNotBlank() } ?: surveyor.phone,
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
    ) {
        if (dialPhone != null || whatsAppUrl != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                if (dialPhone != null) {
                    Button(
                        text = "সরাসরি কল",
                        variant = ButtonVariant.Highlight,
                        size = ButtonSize.Default,
                        leadingIcon = Icons.Outlined.Phone,
                        onClick = onCall,
                        modifier = Modifier.weight(1f),
                    )
                }

                if (whatsAppUrl != null) {
                    Button(
                        text = "হোয়াটসঅ্যাপ",
                        variant = ButtonVariant.Default,
                        size = ButtonSize.Default,
                        leadingIcon = Icons.Outlined.ChatBubbleOutline,
                        onClick = onWhatsApp,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        Button(
            text = "রিভিউ লিখুন",
            variant = ButtonVariant.Outline,
            size = ButtonSize.Default,
            leadingIcon = Icons.Outlined.RateReview,
            onClick = onWriteReview,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
internal fun AboutSectionCard(bio: String) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    Card(
        variant = CardVariant.Outlined,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs)) {
            Text(
                text = "পরিচিতি",
                style = typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = colors.cardForeground,
            )
            Text(
                text = bio,
                style = typography.bodyMedium,
                color = colors.foreground,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ServiceAreasSectionCard(areas: List<SurveyorServiceArea>) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    Card(
        variant = CardVariant.Outlined,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm)) {
            Text(
                text = "সেবার এলাকা",
                style = typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = colors.cardForeground,
            )

            areas.forEach { area ->
                Column(verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                    ) {
                        Icon(
                            imageVector = MmpIcons.MapPin,
                            contentDescription = null,
                            tint = colors.blueprint,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = area.district,
                            style = typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.blueprint,
                        )
                    }

                    if (area.upazilas.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                            verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                        ) {
                            area.upazilas.forEach { upazila ->
                                Badge(
                                    text = upazila,
                                    variant = BadgeVariant.Secondary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun ServicesPricingSectionCard(services: List<SurveyorServiceItem>) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    Card(
        variant = CardVariant.Outlined,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs)) {
            Text(
                text = "সেবা ও প্রারম্ভিক ফি",
                style = typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = colors.cardForeground,
            )

            services.forEachIndexed { index, item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = MmpSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = MmpSpacing.sm),
                        verticalArrangement = Arrangement.spacedBy(1.dp),
                    ) {
                        Text(
                            text = item.serviceName,
                            style = typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = colors.cardForeground,
                        )
                        item.description?.takeIf { it.isNotBlank() }?.let { desc ->
                            Text(
                                text = desc,
                                style = typography.labelMedium,
                                color = colors.mutedForeground,
                            )
                        }
                    }

                    Badge(
                        text = "${formatFeeBn(item.startingPrice)} থেকে",
                        variant = BadgeVariant.Success,
                    )
                }
                if (index < services.lastIndex) {
                    HorizontalDivider(thickness = 1.dp, color = colors.border)
                }
            }
        }
    }
}

@Composable
internal fun ReviewsSection(reviews: List<SurveyorReview>) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
    ) {
        Text(
            text = "গ্রাহক রিভিউ (${BengaliNumberFormatter.formatInteger(reviews.size)})",
            style = typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = colors.foreground,
        )

        if (reviews.isEmpty()) {
            Card(
                variant = CardVariant.Muted,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "এখনো কোনো রিভিউ যুক্ত হয়নি। প্রথম রিভিউ দিয়ে অন্যদের সাহায্য করুন।",
                    style = typography.bodyMedium,
                    color = colors.mutedForeground,
                )
            }
        } else {
            reviews.forEach { review ->
                Card(
                    variant = CardVariant.Outlined,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(colors.blueprint.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = surveyorInitial(review.reviewerName),
                                    style = typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.blueprint,
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(1.dp),
                            ) {
                                Text(
                                    text = review.reviewerName,
                                    style = typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.cardForeground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                StarRating(
                                    rating = review.rating.toFloat(),
                                    starSize = 14.dp,
                                )
                            }

                            review.serviceName?.takeIf { it.isNotBlank() }?.let { service ->
                                Badge(
                                    text = service,
                                    variant = BadgeVariant.Secondary,
                                )
                            }
                        }

                        Text(
                            text = review.comment,
                            style = typography.bodyMedium,
                            color = colors.foreground,
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun SurveyorDetailSkeleton() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
    ) {
        Card(
            variant = CardVariant.Default,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                ) {
                    SkeletonCircle(size = 56.dp)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                    ) {
                        Skeleton(
                            modifier = Modifier
                                .fillMaxWidth(0.6f)
                                .height(18.dp),
                            shape = MmpRadius.shapeSm,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs)) {
                            Skeleton(
                                modifier = Modifier
                                    .width(96.dp)
                                    .height(20.dp),
                                shape = MmpRadius.shapeSm,
                            )
                            Skeleton(
                                modifier = Modifier
                                    .width(48.dp)
                                    .height(20.dp),
                                shape = MmpRadius.shapeSm,
                            )
                        }
                        Skeleton(
                            modifier = Modifier
                                .fillMaxWidth(0.45f)
                                .height(12.dp),
                            shape = MmpRadius.shapeSm,
                        )
                    }
                }
                Skeleton(
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .height(14.dp),
                    shape = MmpRadius.shapeSm,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                ) {
                    repeat(3) {
                        Skeleton(
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = MmpRadius.shapeSm,
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                Skeleton(
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp),
                    shape = MmpRadius.shapeMd,
                )
                Skeleton(
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp),
                    shape = MmpRadius.shapeMd,
                )
            }
            Skeleton(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp),
                shape = MmpRadius.shapeMd,
            )
        }

        Card(
            variant = CardVariant.Outlined,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm)) {
                Skeleton(
                    modifier = Modifier
                        .fillMaxWidth(0.35f)
                        .height(15.dp),
                    shape = MmpRadius.shapeSm,
                )
                Skeleton(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(13.dp),
                    shape = MmpRadius.shapeSm,
                )
                Skeleton(
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .height(13.dp),
                    shape = MmpRadius.shapeSm,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs)) {
                    repeat(3) {
                        Skeleton(
                            modifier = Modifier
                                .width(68.dp)
                                .height(24.dp),
                            shape = MmpRadius.shapeSm,
                        )
                    }
                }
            }
        }

        Card(
            variant = CardVariant.Outlined,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm)) {
                Skeleton(
                    modifier = Modifier
                        .fillMaxWidth(0.42f)
                        .height(15.dp),
                    shape = MmpRadius.shapeSm,
                )
                repeat(2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Skeleton(
                            modifier = Modifier
                                .fillMaxWidth(0.5f)
                                .height(14.dp),
                            shape = MmpRadius.shapeSm,
                        )
                        Skeleton(
                            modifier = Modifier
                                .width(84.dp)
                                .height(24.dp),
                            shape = MmpRadius.shapeSm,
                        )
                    }
                }
            }
        }
    }
}
