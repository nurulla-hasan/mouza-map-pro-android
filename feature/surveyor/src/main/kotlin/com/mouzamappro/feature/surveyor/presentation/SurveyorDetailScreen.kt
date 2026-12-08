package com.mouzamappro.feature.surveyor.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.RateReview
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mouzamappro.core.designsystem.component.BengaliNumberFormatter
import com.mouzamappro.core.designsystem.component.MmpBadge
import com.mouzamappro.core.designsystem.component.MmpBadgeVariant
import com.mouzamappro.core.designsystem.component.MmpBottomSheet
import com.mouzamappro.core.designsystem.component.MmpButton
import com.mouzamappro.core.designsystem.component.MmpButtonSize
import com.mouzamappro.core.designsystem.component.MmpButtonVariant
import com.mouzamappro.core.designsystem.component.MmpCard
import com.mouzamappro.core.designsystem.component.MmpCardVariant
import com.mouzamappro.core.designsystem.component.MmpEmptyState
import com.mouzamappro.core.designsystem.component.MmpScreenScaffold
import com.mouzamappro.core.designsystem.component.MmpSnackbarHost
import com.mouzamappro.core.designsystem.component.MmpSnackbarTone
import com.mouzamappro.core.designsystem.component.MmpStarRating
import com.mouzamappro.core.designsystem.component.MmpTextField
import com.mouzamappro.core.designsystem.component.MmpTopBar
import com.mouzamappro.core.designsystem.component.showMmpSnackbar
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.feature.surveyor.domain.PublicSurveyor
import com.mouzamappro.feature.surveyor.domain.SurveyorReview
import com.mouzamappro.feature.surveyor.domain.SurveyorServiceArea
import com.mouzamappro.feature.surveyor.domain.SurveyorServiceItem
import kotlinx.coroutines.launch

/**
 * Full verified surveyor profile screen with hero summary, direct Call/WhatsApp actions,
 * service areas, starting service fees, approved reviews, and an IME-safe review submission sheet.
 */
@Composable
fun SurveyorDetailScreen(
    slug: String,
    isAuthenticated: Boolean,
    onNavigateBack: () -> Unit,
    onRequireLogin: () -> Unit,
    onCallSurveyor: (String) -> Unit,
    onWhatsAppSurveyor: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SurveyorDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val colors = MmpTheme.colors

    LaunchedEffect(slug) {
        viewModel.loadSurveyor(slug)
    }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is SurveyorDetailEffect.ShowSnackbar -> {
                    snackbarHostState.showMmpSnackbar(
                        message = effect.messageBn,
                        tone = if (effect.isError) MmpSnackbarTone.Error else MmpSnackbarTone.Success,
                    )
                }

                SurveyorDetailEffect.ReviewSubmitted -> Unit
            }
        }
    }

    val onWriteReviewClick: () -> Unit = {
        if (isAuthenticated) {
            viewModel.openWriteReviewSheet()
        } else {
            coroutineScope.launch {
                snackbarHostState.showMmpSnackbar(
                    message = "রিভিউ লিখতে অনুগ্রহ করে লগইন করুন",
                    tone = MmpSnackbarTone.Warning,
                )
            }
            onRequireLogin()
        }
    }

    MmpScreenScaffold(
        modifier = modifier,
        scrollable = true,
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
        topBar = {
            MmpTopBar(
                title = "সার্ভেয়ার প্রোফাইল",
                showBottomDivider = false,
                onNavigateBack = onNavigateBack,
                actions = {
                    IconButton(
                        onClick = viewModel::refresh,
                        enabled = !uiState.isLoading,
                        modifier = Modifier.size(42.dp),
                    ) {
                        Icon(
                            imageVector = MmpIcons.RotateCcw,
                            contentDescription = "রিফ্রেশ করুন",
                            tint = colors.foreground,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                },
            )
        },
        snackbarHost = {
            MmpSnackbarHost(hostState = snackbarHostState)
        },
    ) {
        val surveyor = uiState.surveyor
        when {
            uiState.isLoading && surveyor == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = MmpSpacing.xxl),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                    ) {
                        CircularProgressIndicator(color = colors.primary)
                        Text(
                            text = "সার্ভেয়ারের তথ্য লোড হচ্ছে...",
                            style = MmpTheme.typography.bodyMedium,
                            color = colors.mutedForeground,
                        )
                    }
                }
            }

            surveyor == null -> {
                MmpEmptyState(
                    title = "সার্ভেয়ারের তথ্য পাওয়া যায়নি",
                    subtitle = uiState.errorMessageBn ?: "অনুগ্রহ করে কিছুক্ষণ পর আবার চেষ্টা করুন।",
                    icon = MmpIcons.AlertCircle,
                    actionText = "আবার চেষ্টা করুন",
                    onActionClick = viewModel::refresh,
                )
            }

            else -> {
                SurveyorHeroSummaryCard(surveyor = surveyor)

                SurveyorActionRow(
                    surveyor = surveyor,
                    onCall = { normalizeDialPhone(surveyor.phone)?.let(onCallSurveyor) },
                    onWhatsApp = {
                        val waSource = surveyor.whatsappNumber?.takeIf { it.isNotBlank() }
                            ?: surveyor.phone
                        buildWhatsAppUrl(waSource)?.let(onWhatsAppSurveyor)
                    },
                    onWriteReview = onWriteReviewClick,
                )

                surveyor.bio?.trim()?.takeIf { it.isNotEmpty() }?.let { bio ->
                    AboutSectionCard(bio = bio)
                }

                if (surveyor.serviceAreas.isNotEmpty()) {
                    ServiceAreasSectionCard(areas = surveyor.serviceAreas)
                }

                if (surveyor.services.isNotEmpty()) {
                    ServicesPricingSectionCard(services = surveyor.services)
                }

                ReviewsSection(
                    reviews = surveyor.reviews,
                    onWriteReview = onWriteReviewClick,
                )

                Spacer(modifier = Modifier.height(MmpSpacing.lg))
            }
        }
    }

    if (uiState.isWriteReviewSheetOpen) {
        WriteReviewSheet(
            surveyorName = uiState.surveyor?.name.orEmpty(),
            suggestedServices = uiState.surveyor?.services?.map { it.serviceName }.orEmpty(),
            rating = uiState.reviewRating,
            serviceName = uiState.reviewServiceName,
            comment = uiState.reviewComment,
            fieldErrors = uiState.reviewFieldErrors,
            bannerError = uiState.reviewBannerError,
            isSubmitting = uiState.isSubmittingReview,
            onRatingChange = viewModel::onReviewRatingChanged,
            onServiceNameChange = viewModel::onReviewServiceNameChanged,
            onCommentChange = viewModel::onReviewCommentChanged,
            onSubmit = viewModel::submitReview,
            onDismiss = viewModel::dismissWriteReviewSheet,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SurveyorHeroSummaryCard(surveyor: PublicSurveyor) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val locationLabel = surveyor.primaryLocationLabel()
    val ratingColor = if (colors.isDark) colors.gold else colors.goldForeground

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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.md),
            ) {
                SurveyorAvatar(
                    name = surveyor.name,
                    imageUrl = surveyor.imageUrl,
                    isPro = surveyor.isSubscribed,
                    size = 72.dp,
                    accentColor = colors.primary,
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                ) {
                    Text(
                        text = surveyor.name,
                        style = typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.cardForeground,
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                    ) {
                        if (surveyor.isVerified) {
                            MmpBadge(
                                text = "যাচাইকৃত সার্ভেয়ার",
                                variant = MmpBadgeVariant.Pro,
                                leadingIcon = MmpIcons.BadgeCheck,
                            )
                        }
                        if (surveyor.isSubscribed) {
                            Surface(
                                shape = MmpRadius.shapeFull,
                                color = colors.highlight,
                                contentColor = colors.highlightForeground,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = MmpSpacing.sm, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = MmpIcons.Crown,
                                        contentDescription = null,
                                        tint = colors.highlightForeground,
                                        modifier = Modifier.size(12.dp),
                                    )
                                    Text(
                                        text = "PRO",
                                        style = typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.highlightForeground,
                                    )
                                }
                            }
                        }
                    }

                    if (!locationLabel.isNullOrBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = MmpIcons.MapPin,
                                contentDescription = null,
                                tint = colors.blueprint,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = locationLabel,
                                style = typography.bodyMedium,
                                color = colors.mutedForeground,
                            )
                        }
                    }
                }
            }

            if (surveyor.headline.isNotBlank()) {
                Text(
                    text = surveyor.headline,
                    style = typography.titleMedium,
                    color = colors.foreground,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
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
        shape = MmpRadius.shapeMd,
        color = accentColor.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.24f)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = MmpSpacing.sm, vertical = MmpSpacing.sm),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = value,
                style = typography.titleMedium,
                fontWeight = FontWeight.Bold,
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
private fun SurveyorActionRow(
    surveyor: PublicSurveyor,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
    onWriteReview: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val dialPhone = normalizeDialPhone(surveyor.phone)
    val whatsAppUrl = buildWhatsAppUrl(
        surveyor.whatsappNumber?.takeIf { it.isNotBlank() } ?: surveyor.phone,
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
    ) {
        if (dialPhone != null || whatsAppUrl != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                if (dialPhone != null) {
                    Surface(
                        onClick = onCall,
                        shape = MmpRadius.shapeMd,
                        color = colors.highlight,
                        contentColor = colors.highlightForeground,
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 46.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = MmpSpacing.md, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Phone,
                                contentDescription = null,
                                tint = colors.highlightForeground,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.size(MmpSpacing.xs))
                            Text(
                                text = "সরাসরি কল",
                                style = typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = colors.highlightForeground,
                            )
                        }
                    }
                }

                if (whatsAppUrl != null) {
                    MmpButton(
                        text = "হোয়াটসঅ্যাপ",
                        variant = MmpButtonVariant.Primary,
                        size = MmpButtonSize.Large,
                        leadingIcon = Icons.Outlined.ChatBubbleOutline,
                        onClick = onWhatsApp,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        MmpButton(
            text = "রিভিউ লিখুন",
            variant = MmpButtonVariant.Outline,
            size = MmpButtonSize.Large,
            leadingIcon = Icons.Outlined.RateReview,
            onClick = onWriteReview,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun AboutSectionCard(bio: String) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    MmpCard(
        variant = MmpCardVariant.Outlined,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm)) {
            Text(
                text = "পরিচিতি",
                style = typography.titleMedium,
                fontWeight = FontWeight.Bold,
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
private fun ServiceAreasSectionCard(areas: List<SurveyorServiceArea>) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    MmpCard(
        variant = MmpCardVariant.Outlined,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm)) {
            Text(
                text = "সেবার এলাকা",
                style = typography.titleMedium,
                fontWeight = FontWeight.Bold,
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
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = area.district,
                            style = typography.titleMedium,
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
                                Surface(
                                    shape = MmpRadius.shapeFull,
                                    color = colors.muted,
                                    border = BorderStroke(1.dp, colors.border),
                                ) {
                                    Text(
                                        text = upazila,
                                        style = typography.labelMedium,
                                        color = colors.foreground,
                                        modifier = Modifier.padding(
                                            horizontal = MmpSpacing.sm,
                                            vertical = 4.dp,
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ServicesPricingSectionCard(services: List<SurveyorServiceItem>) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    MmpCard(
        variant = MmpCardVariant.Outlined,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm)) {
            Text(
                text = "সেবা ও প্রারম্ভিক ফি",
                style = typography.titleMedium,
                fontWeight = FontWeight.Bold,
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
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = item.serviceName,
                            style = typography.bodyLarge,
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

                    Surface(
                        shape = MmpRadius.shapeMd,
                        color = colors.primary.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.28f)),
                    ) {
                        Text(
                            text = "${formatFeeBn(item.startingPrice)} থেকে",
                            style = typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = colors.primary,
                            modifier = Modifier.padding(horizontal = MmpSpacing.sm, vertical = 4.dp),
                        )
                    }
                }
                if (index < services.lastIndex) {
                    HorizontalDivider(thickness = 1.dp, color = colors.border)
                }
            }
        }
    }
}

@Composable
private fun ReviewsSection(
    reviews: List<SurveyorReview>,
    onWriteReview: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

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
                text = "গ্রাহক রিভিউ (${BengaliNumberFormatter.formatInteger(reviews.size)})",
                style = typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.foreground,
            )
            MmpButton(
                text = "রিভিউ লিখুন",
                variant = MmpButtonVariant.Ghost,
                onClick = onWriteReview,
            )
        }

        if (reviews.isEmpty()) {
            MmpCard(
                variant = MmpCardVariant.Muted,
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
                MmpCard(
                    variant = MmpCardVariant.Outlined,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(colors.blueprint.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = surveyorInitial(review.reviewerName),
                                    style = typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.blueprint,
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = review.reviewerName,
                                    style = typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.cardForeground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                MmpStarRating(
                                    rating = review.rating.toFloat(),
                                    starSize = 15.dp,
                                )
                            }

                            review.serviceName?.takeIf { it.isNotBlank() }?.let { service ->
                                MmpBadge(
                                    text = service,
                                    variant = MmpBadgeVariant.Neutral,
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun WriteReviewSheet(
    surveyorName: String,
    suggestedServices: List<String>,
    rating: Int,
    serviceName: String,
    comment: String,
    fieldErrors: Map<String, String>,
    bannerError: String?,
    isSubmitting: Boolean,
    onRatingChange: (Int) -> Unit,
    onServiceNameChange: (String) -> Unit,
    onCommentChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    MmpBottomSheet(
        onDismissRequest = onDismiss,
        title = "রিভিউ লিখুন",
        subtitle = surveyorName.takeIf { it.isNotBlank() }?.let { "$it সম্পর্কে আপনার অভিজ্ঞতা জানান" },
        footer = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                MmpButton(
                    text = "বাতিল",
                    variant = MmpButtonVariant.Outline,
                    enabled = !isSubmitting,
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                )
                MmpButton(
                    text = "রিভিউ জমা দিন",
                    variant = MmpButtonVariant.Primary,
                    isLoading = isSubmitting,
                    loadingText = "জমা হচ্ছে...",
                    onClick = onSubmit,
                    modifier = Modifier.weight(1f),
                )
            }
        },
    ) {
        if (!bannerError.isNullOrBlank()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MmpRadius.shapeMd,
                color = colors.destructive.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, colors.destructive.copy(alpha = 0.32f)),
            ) {
                Text(
                    text = bannerError,
                    style = typography.bodyMedium,
                    color = colors.destructive,
                    modifier = Modifier.padding(MmpSpacing.md),
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs)) {
            Text(
                text = "রেটিং দিন",
                style = typography.labelMedium,
                color = colors.foreground,
            )
            MmpStarRating(
                rating = rating.toFloat(),
                onRatingChange = onRatingChange,
                showNumericValue = true,
            )
            fieldErrors["rating"]?.let { err ->
                Text(
                    text = err,
                    style = typography.labelMedium,
                    color = colors.destructive,
                )
            }
        }

        if (suggestedServices.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs)) {
                Text(
                    text = "কোন সেবা নিয়েছেন? (ঐচ্ছিক)",
                    style = typography.labelMedium,
                    color = colors.mutedForeground,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                ) {
                    suggestedServices.forEach { suggestion ->
                        val selected = serviceName.equals(suggestion, ignoreCase = true)
                        Surface(
                            onClick = {
                                onServiceNameChange(if (selected) "" else suggestion)
                            },
                            shape = MmpRadius.shapeFull,
                            color = if (selected) colors.primary else colors.muted,
                            contentColor = if (selected) colors.primaryForeground else colors.foreground,
                            border = BorderStroke(
                                1.dp,
                                if (selected) colors.primary else colors.border,
                            ),
                        ) {
                            Text(
                                text = suggestion,
                                style = typography.labelMedium,
                                color = if (selected) colors.primaryForeground else colors.foreground,
                                modifier = Modifier.padding(horizontal = MmpSpacing.sm, vertical = 4.dp),
                            )
                        }
                    }
                }
            }
        }

        MmpTextField(
            value = serviceName,
            onValueChange = onServiceNameChange,
            label = "সেবার নাম (ঐচ্ছিক)",
            placeholder = "যেমন: জমি পরিমাপ ও সীমানা নির্ধারণ",
            errorText = fieldErrors["serviceName"],
            enabled = !isSubmitting,
        )

        MmpTextField(
            value = comment,
            onValueChange = onCommentChange,
            label = "আপনার মতামত",
            placeholder = "কাজের মান, সময়ানুবর্তিতা ও ব্যবহার সম্পর্কে লিখুন...",
            errorText = fieldErrors["comment"],
            enabled = !isSubmitting,
            singleLine = false,
            minLines = 3,
            maxLines = 6,
        )
    }
}
