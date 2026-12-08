package com.mouzamappro.feature.surveyor.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mouzamappro.core.designsystem.common.ScreenScaffold
import com.mouzamappro.core.designsystem.common.TopBar
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.AppSnackbarHost
import com.mouzamappro.core.designsystem.ui.Badge
import com.mouzamappro.core.designsystem.ui.BadgeVariant
import com.mouzamappro.core.designsystem.ui.Button
import com.mouzamappro.core.designsystem.ui.ButtonSize
import com.mouzamappro.core.designsystem.ui.ButtonVariant
import com.mouzamappro.core.designsystem.ui.Card
import com.mouzamappro.core.designsystem.ui.CardVariant
import com.mouzamappro.core.designsystem.ui.SnackbarTone
import com.mouzamappro.core.designsystem.ui.showAppSnackbar

/**
 * Surveyor onboarding screen allowing an authenticated standard `USER` to apply
 * for listing in the verified surveyor directory (`POST /api/v1/surveyor/profile`).
 */
@Composable
fun JoinAsSurveyorScreen(
    onNavigateBack: () -> Unit,
    onApplicationSubmitted: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: SurveyorOnboardingViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    LaunchedEffect(Unit) {
        viewModel.initApplyMode()
    }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is SurveyorOnboardingEffect.ShowSnackbar -> {
                    snackbarHostState.showAppSnackbar(
                        message = effect.messageBn,
                        tone = if (effect.isError) SnackbarTone.Error else SnackbarTone.Success,
                    )
                }

                SurveyorOnboardingEffect.ApplicationSubmitted -> onApplicationSubmitted()
                SurveyorOnboardingEffect.ProfileUpdated -> Unit
            }
        }
    }

    ScreenScaffold(
        modifier = modifier,
        scrollable = true,
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
        topBar = {
            TopBar(
                title = "সার্ভেয়ার হিসেবে যোগ দিন",
                showBottomDivider = false,
                onNavigateBack = onNavigateBack,
            )
        },
        snackbarHost = {
            AppSnackbarHost(hostState = snackbarHostState)
        },
    ) {
        if (uiState.hasSubmittedSuccessfully) {
            Card(
                variant = CardVariant.Accent,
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
                            text = "আবেদন সফলভাবে জমা হয়েছে",
                            style = typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = colors.accentForeground,
                            modifier = Modifier.weight(1f),
                        )
                        Badge(
                            text = "যাচাই অপেক্ষমাণ",
                            variant = BadgeVariant.Pending,
                        )
                    }

                    Text(
                        text = "ধন্যবাদ! আপনার সার্ভেয়ার আবেদন পর্যালোচনার জন্য জমা হয়েছে। যাচাই সম্পন্ন হলে ডিরেক্টরিতে আপনার প্রোফাইল প্রদর্শিত হবে।",
                        style = typography.bodyMedium,
                        color = colors.accentForeground.copy(alpha = 0.88f),
                    )

                    Button(
                        text = "ডিরেক্টরিতে ফিরে যান",
                        variant = ButtonVariant.Default,
                        size = ButtonSize.Lg,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onNavigateBack,
                    )
                }
            }
            return@ScreenScaffold
        }

        // Intro hero card
        Card(
            variant = CardVariant.Accent,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                Surface(
                    shape = MmpRadius.shapeFull,
                    color = colors.highlight,
                    contentColor = colors.highlightForeground,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = MmpSpacing.md, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                    ) {
                        Icon(
                            imageVector = MmpIcons.BadgeCheck,
                            contentDescription = null,
                            tint = colors.highlightForeground,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "যাচাইকৃত সার্ভেয়ার ডিরেক্টরি",
                            style = typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.highlightForeground,
                        )
                    }
                }

                Text(
                    text = "দেশের জমি মালিকদের কাছে আপনার সেবা পৌঁছে দিন",
                    style = typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.accentForeground,
                )
                Text(
                    text = "পেশাগত তথ্য, সেবার জেলা-উপজেলা, প্রারম্ভিক ফি এবং সনদপত্র যুক্ত করে যাচাইয়ের জন্য আবেদন করুন।",
                    style = typography.bodyMedium,
                    color = colors.accentForeground.copy(alpha = 0.86f),
                )
            }
        }

        val bannerError = uiState.bannerErrorBn
        if (!bannerError.isNullOrBlank()) {
            SurveyorValidationErrorBanner(message = bannerError)
        }

        val formEnabled = !uiState.isSubmitting
        SurveyorBasicDetailsSection(
            headline = uiState.headline,
            bio = uiState.bio,
            experienceYearsText = uiState.experienceYearsText,
            fieldErrors = uiState.fieldErrors,
            enabled = formEnabled,
            onHeadlineChanged = viewModel::onHeadlineChanged,
            onBioChanged = viewModel::onBioChanged,
            onExperienceYearsChanged = viewModel::onExperienceYearsChanged,
        )

        ServiceAreaPickerSection(
            districts = uiState.districts,
            serviceAreas = uiState.serviceAreas,
            errorText = uiState.fieldErrors["serviceAreas"],
            enabled = formEnabled,
            onAddOrUpdateArea = viewModel::addOrUpdateServiceArea,
            onRemoveArea = viewModel::removeServiceArea,
            onRetryMetadata = viewModel::refreshMetadata,
            isLoadingMetadata = uiState.isLoadingMetadata,
            metadataErrorBn = uiState.metadataErrorBn,
        )

        ServicePricingBuilderSection(
            services = uiState.services,
            selectedServices = uiState.selectedServices,
            errorText = uiState.fieldErrors["services"],
            enabled = formEnabled,
            onToggleService = viewModel::toggleService,
            onPriceChanged = viewModel::onServicePriceChanged,
            onRetryMetadata = viewModel::refreshMetadata,
            isLoadingMetadata = uiState.isLoadingMetadata,
            metadataErrorBn = uiState.metadataErrorBn,
        )

        CertificateUploadSection(
            certificateUrl = uiState.certificateUrl,
            certificateFileName = uiState.certificateFileName,
            isUploading = uiState.isUploadingCertificate,
            isDeleting = uiState.isDeletingCertificate,
            errorText = uiState.certificateErrorBn ?: uiState.fieldErrors["certificateUrl"],
            enabled = formEnabled,
            onUploadPreparedFile = { prepared ->
                viewModel.uploadCertificate(
                    bytes = prepared.bytes,
                    mimeType = prepared.mimeType,
                    fileName = prepared.fileName,
                )
            },
            onPreparationError = viewModel::onCertificatePreparationError,
            onDeleteCertificate = viewModel::deleteCertificate,
        )

        Button(
            text = "আবেদন জমা দিন",
            loadingText = "আবেদন জমা হচ্ছে...",
            variant = ButtonVariant.Default,
            size = ButtonSize.Xl,
            leadingIcon = Icons.AutoMirrored.Outlined.Send,
            loading = uiState.isSubmitting,
            enabled = !uiState.isUploadingCertificate && !uiState.isDeletingCertificate,
            modifier = Modifier.fillMaxWidth(),
            onClick = viewModel::submitApplication,
        )
    }
}
