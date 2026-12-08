package com.mouzamappro.feature.surveyor.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mouzamappro.core.designsystem.component.MmpButton
import com.mouzamappro.core.designsystem.component.MmpButtonSize
import com.mouzamappro.core.designsystem.component.MmpButtonVariant
import com.mouzamappro.core.designsystem.component.MmpEmptyState
import com.mouzamappro.core.designsystem.component.MmpScreenScaffold
import com.mouzamappro.core.designsystem.component.MmpSnackbarHost
import com.mouzamappro.core.designsystem.component.MmpSnackbarTone
import com.mouzamappro.core.designsystem.component.MmpTopBar
import com.mouzamappro.core.designsystem.component.showMmpSnackbar
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme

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
                    snackbarHostState.showMmpSnackbar(
                        message = effect.messageBn,
                        tone = if (effect.isError) MmpSnackbarTone.Error else MmpSnackbarTone.Success,
                    )
                }

                SurveyorOnboardingEffect.ProfileUpdated -> onProfileUpdated()
                SurveyorOnboardingEffect.ApplicationSubmitted -> Unit
            }
        }
    }

    MmpScreenScaffold(
        modifier = modifier,
        scrollable = true,
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
        topBar = {
            MmpTopBar(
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
            MmpSnackbarHost(hostState = snackbarHostState)
        },
    ) {
        val application = uiState.existingApplication
        when {
            uiState.isLoadingProfile && application == null -> {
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
                            text = "সার্ভেয়ার প্রোফাইল লোড হচ্ছে...",
                            style = MmpTheme.typography.bodyMedium,
                            color = colors.mutedForeground,
                        )
                    }
                }
            }

            application == null -> {
                MmpEmptyState(
                    title = "সার্ভেয়ার প্রোফাইল পাওয়া যায়নি",
                    subtitle = uiState.loadErrorMessageBn
                        ?: "আপনার সার্ভেয়ার প্রোফাইল তথ্য লোড করা যায়নি। অনুগ্রহ করে আবার চেষ্টা করুন।",
                    icon = MmpIcons.Briefcase,
                    actionText = "আবার চেষ্টা করুন",
                    onActionClick = { viewModel.loadMyProfile(forceReload = true) },
                )
            }

            else -> {
                SurveyorVerificationStatusBanner(
                    application = application,
                    onViewPublicProfile = onViewPublicProfile,
                )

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
                )

                ServicePricingBuilderSection(
                    services = uiState.services,
                    selectedServices = uiState.selectedServices,
                    errorText = uiState.fieldErrors["services"],
                    enabled = formEnabled,
                    onToggleService = viewModel::toggleService,
                    onPriceChanged = viewModel::onServicePriceChanged,
                    onRetryMetadata = viewModel::refreshMetadata,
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

                MmpButton(
                    text = "পরিবর্তন সংরক্ষণ করুন",
                    loadingText = "সংরক্ষণ হচ্ছে...",
                    variant = MmpButtonVariant.Primary,
                    size = MmpButtonSize.ExtraLarge,
                    leadingIcon = Icons.Outlined.Save,
                    isLoading = uiState.isSubmitting,
                    enabled = !uiState.isUploadingCertificate && !uiState.isDeletingCertificate,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = viewModel::submitProfileUpdate,
                )
            }
        }
    }
}
