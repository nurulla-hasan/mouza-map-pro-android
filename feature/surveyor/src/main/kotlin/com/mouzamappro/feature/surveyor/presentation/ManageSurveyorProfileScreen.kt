package com.mouzamappro.feature.surveyor.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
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
import com.mouzamappro.core.designsystem.ui.Card
import com.mouzamappro.core.designsystem.ui.CardVariant
import com.mouzamappro.core.designsystem.ui.Progress
import com.mouzamappro.core.designsystem.ui.Skeleton
import com.mouzamappro.core.designsystem.ui.SnackbarTone
import com.mouzamappro.core.designsystem.ui.showAppSnackbar

/**
 * Self-management screen for existing `SURVEYOR` accounts to inspect live verification status
 * (`PENDING` / `APPROVED` / `REJECTED`) and update public directory profile details.
 */
@Composable
fun ManageSurveyorProfileScreen(
    onNavigateBack: () -> Unit,
    onViewPublicProfile: ((String) -> Unit)? = null,
    onProfileUpdated: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: SurveyorOnboardingViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val colors = MmpTheme.colors

    LaunchedEffect(Unit) {
        viewModel.loadMyProfile()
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

                SurveyorOnboardingEffect.ProfileUpdated -> onProfileUpdated()
                SurveyorOnboardingEffect.ApplicationSubmitted -> Unit
            }
        }
    }

    ScreenScaffold(
        modifier = modifier,
        scrollable = true,
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
        topBar = {
            TopBar(
                title = "সার্ভেয়ার প্রোফাইল ম্যানেজ",
                showBottomDivider = false,
                onNavigateBack = onNavigateBack,
                actions = {
                    IconButton(
                        onClick = { viewModel.loadMyProfile(forceReload = true) },
                        enabled = !uiState.isLoadingProfile && !uiState.isSubmitting,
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
        val application = uiState.existingApplication
        when {
            uiState.isLoadingProfile && application == null -> {
                ManageSurveyorProfileSkeleton()
            }

            application == null -> {
                EmptyState(
                    title = "সার্ভেয়ার প্রোফাইল পাওয়া যায়নি",
                    description = uiState.loadErrorMessageBn
                        ?: "আপনার সার্ভেয়ার প্রোফাইল তথ্য লোড করা যায়নি। অনুগ্রহ করে আবার চেষ্টা করুন।",
                    icon = MmpIcons.Briefcase,
                    actionText = "আবার চেষ্টা করুন",
                    onActionClick = { viewModel.loadMyProfile(forceReload = true) },
                )
            }

            else -> {
                if (uiState.isLoadingProfile) {
                    Progress(modifier = Modifier.fillMaxWidth())
                }

                SurveyorVerificationStatusBanner(
                    application = application,
                    onViewPublicProfile = onViewPublicProfile,
                )

                val bannerError = uiState.bannerErrorBn
                if (!bannerError.isNullOrBlank()) {
                    SurveyorValidationErrorBanner(message = bannerError)
                }

                val formEnabled = !uiState.isLoadingProfile && !uiState.isSubmitting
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
                    text = "পরিবর্তন সংরক্ষণ করুন",
                    loadingText = "সংরক্ষণ হচ্ছে...",
                    variant = ButtonVariant.Default,
                    size = ButtonSize.Xl,
                    leadingIcon = Icons.Outlined.Save,
                    loading = uiState.isSubmitting,
                    enabled = !uiState.isLoadingProfile &&
                        !uiState.isUploadingCertificate &&
                        !uiState.isDeletingCertificate,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = viewModel::submitProfileUpdate,
                )
            }
        }
    }
}

@Composable
private fun ManageSurveyorProfileSkeleton() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
    ) {
        Skeleton(
            modifier = Modifier
                .fillMaxWidth()
                .height(76.dp),
            shape = MmpRadius.shapeLg,
        )

        repeat(3) {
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
                        Column(verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs)) {
                            Skeleton(
                                modifier = Modifier
                                    .fillMaxWidth(0.28f)
                                    .height(12.dp),
                                shape = MmpRadius.shapeSm,
                            )
                            Skeleton(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(40.dp),
                                shape = MmpRadius.shapeMd,
                            )
                        }
                    }
                }
            }
        }
    }
}
