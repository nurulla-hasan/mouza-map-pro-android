package com.mouzamappro.feature.surveyor.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mouzamappro.core.designsystem.common.EmptyState
import com.mouzamappro.core.designsystem.common.ScreenScaffold
import com.mouzamappro.core.designsystem.common.TopBar
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.AppSnackbarHost
import com.mouzamappro.core.designsystem.ui.Button
import com.mouzamappro.core.designsystem.ui.ButtonSize
import com.mouzamappro.core.designsystem.ui.ButtonVariant
import com.mouzamappro.core.designsystem.ui.Progress
import com.mouzamappro.core.designsystem.ui.SnackbarTone
import com.mouzamappro.core.designsystem.ui.showAppSnackbar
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
    val typography = MmpTheme.typography

    LaunchedEffect(slug) {
        viewModel.loadSurveyor(slug)
    }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is SurveyorDetailEffect.ShowSnackbar -> {
                    snackbarHostState.showAppSnackbar(
                        message = effect.messageBn,
                        tone = if (effect.isError) SnackbarTone.Error else SnackbarTone.Success,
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
                snackbarHostState.showAppSnackbar(
                    message = "রিভিউ লিখতে অনুগ্রহ করে লগইন করুন",
                    tone = SnackbarTone.Warning,
                )
            }
            onRequireLogin()
        }
    }

    ScreenScaffold(
        modifier = modifier,
        scrollable = true,
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
        topBar = {
            TopBar(
                title = "সার্ভেয়ার প্রোফাইল",
                showBottomDivider = false,
                onNavigateBack = onNavigateBack,
                actions = {
                    IconButton(
                        onClick = viewModel::refresh,
                        enabled = !uiState.isLoading,
                        modifier = Modifier.size(48.dp),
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
            AppSnackbarHost(hostState = snackbarHostState)
        },
    ) {
        val surveyor = uiState.surveyor
        when {
            uiState.isLoading && surveyor == null -> {
                SurveyorDetailSkeleton()
            }

            surveyor == null -> {
                EmptyState(
                    title = "সার্ভেয়ারের তথ্য পাওয়া যায়নি",
                    description = uiState.errorMessageBn ?: "অনুগ্রহ করে কিছুক্ষণ পর আবার চেষ্টা করুন।",
                    icon = MmpIcons.AlertCircle,
                    actionText = "আবার চেষ্টা করুন",
                    onActionClick = viewModel::refresh,
                )
            }

            else -> {
                if (uiState.isLoading) {
                    Progress(modifier = Modifier.fillMaxWidth())
                }

                val refreshError = uiState.errorMessageBn
                if (!refreshError.isNullOrBlank()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MmpRadius.shapeMd,
                        color = colors.destructive.copy(alpha = 0.10f),
                        border = BorderStroke(1.dp, colors.destructive.copy(alpha = 0.30f)),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = MmpSpacing.md,
                                    end = MmpSpacing.xs,
                                    top = MmpSpacing.xs,
                                    bottom = MmpSpacing.xs,
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                        ) {
                            Icon(
                                imageVector = MmpIcons.AlertCircle,
                                contentDescription = null,
                                tint = colors.destructive,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = refreshError,
                                style = typography.labelMedium,
                                color = colors.foreground,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Button(
                                text = "আবার চেষ্টা",
                                variant = ButtonVariant.Link,
                                size = ButtonSize.Default,
                                onClick = viewModel::refresh,
                            )
                        }
                    }
                }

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

                ReviewsSection(reviews = surveyor.reviews)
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
