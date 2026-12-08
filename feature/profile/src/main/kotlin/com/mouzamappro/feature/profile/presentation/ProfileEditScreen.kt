package com.mouzamappro.feature.profile.presentation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mouzamappro.core.designsystem.component.MmpBadge
import com.mouzamappro.core.designsystem.component.MmpBadgeVariant
import com.mouzamappro.core.designsystem.component.MmpButton
import com.mouzamappro.core.designsystem.component.MmpButtonSize
import com.mouzamappro.core.designsystem.component.MmpButtonVariant
import com.mouzamappro.core.designsystem.component.MmpCard
import com.mouzamappro.core.designsystem.component.MmpCardVariant
import com.mouzamappro.core.designsystem.component.MmpScreenScaffold
import com.mouzamappro.core.designsystem.component.MmpSnackbarHost
import com.mouzamappro.core.designsystem.component.MmpSnackbarTone
import com.mouzamappro.core.designsystem.component.MmpTextField
import com.mouzamappro.core.designsystem.component.MmpTopBar
import com.mouzamappro.core.designsystem.component.showMmpSnackbar
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import kotlinx.coroutines.launch

/**
 * Full Bengali profile editing screen supporting Photo Picker avatar upload, profile details
 * editing with inline validation, and Change Password bottom sheet entry.
 */
@Composable
fun ProfileEditScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    onShowSnackbar: ((messageBn: String, isError: Boolean) -> Unit)? = null,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val localSnackbarHostState = remember { SnackbarHostState() }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        coroutineScope.launch {
            when (val prepResult = prepareProfileImage(context, uri)) {
                is ProfileImagePrepResult.Success -> {
                    viewModel.uploadProfileImage(
                        bytes = prepResult.image.bytes,
                        mimeType = prepResult.image.mimeType,
                        fileName = prepResult.image.fileName,
                    )
                }

                is ProfileImagePrepResult.Error -> {
                    viewModel.onImagePreparationError(prepResult.messageBn)
                }
            }
        }
    }

    LaunchedEffect(viewModel, onShowSnackbar) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is ProfileEffect.ShowSnackbar -> {
                    if (onShowSnackbar != null) {
                        onShowSnackbar(effect.messageBn, effect.isError)
                    } else {
                        localSnackbarHostState.showMmpSnackbar(
                            message = effect.messageBn,
                            tone = if (effect.isError) MmpSnackbarTone.Error else MmpSnackbarTone.Success,
                        )
                    }
                }

                ProfileEffect.ProfileSaved -> Unit
            }
        }
    }

    MmpScreenScaffold(
        modifier = modifier,
        scrollable = true,
        topBar = {
            MmpTopBar(
                title = "প্রোফাইল এডিট",
                onNavigateBack = onNavigateBack,
                showBottomDivider = false,
            )
        },
        snackbarHost = {
            if (onShowSnackbar == null) {
                MmpSnackbarHost(hostState = localSnackbarHostState)
            }
        },
    ) {
        val profile = uiState.profile
        val displayName = uiState.name.takeIf { it.isNotBlank() } ?: profile?.name

        MmpCard(
            variant = MmpCardVariant.Elevated,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
            ) {
                ProfileAvatar(
                    name = displayName,
                    imageUrl = uiState.imageUrl.ifBlank { profile?.imageUrl.orEmpty() },
                    isPro = profile?.isSubscribed == true,
                    size = 88.dp,
                    isUploading = uiState.isUploadingImage,
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                ) {
                    if (!profile?.email.isNullOrBlank()) {
                        Text(
                            text = profile.email,
                            style = typography.bodyMedium,
                            color = colors.mutedForeground,
                        )
                    }
                    if (profile != null) {
                        MmpBadge(
                            text = if (profile.emailVerified) "ইমেইল যাচাইকৃত" else "ইমেইল অযাচাইকৃত",
                            variant = if (profile.emailVerified) {
                                MmpBadgeVariant.Pro
                            } else {
                                MmpBadgeVariant.Pending
                            },
                            leadingIcon = if (profile.emailVerified) MmpIcons.BadgeCheck else null,
                        )
                    }
                }

                MmpButton(
                    text = "ছবি পরিবর্তন করুন",
                    loadingText = "ছবি আপলোড হচ্ছে...",
                    variant = MmpButtonVariant.Outline,
                    size = MmpButtonSize.Default,
                    leadingIcon = Icons.Outlined.PhotoCamera,
                    isLoading = uiState.isUploadingImage,
                    enabled = !uiState.isBusy,
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia.ImageOnly,
                            ),
                        )
                    },
                )

                Text(
                    text = "JPG, PNG বা WebP ফরম্যাট (সর্বোচ্চ ৫ মেগাবাইট)",
                    style = typography.labelMedium,
                    color = colors.mutedForeground,
                )
            }
        }

        MmpCard(
            variant = MmpCardVariant.Outlined,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
            ) {
                Text(
                    text = "ব্যক্তিগত তথ্য",
                    style = typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.cardForeground,
                )

                MmpTextField(
                    value = uiState.name,
                    onValueChange = viewModel::onNameChanged,
                    label = "নাম",
                    placeholder = "আপনার পূর্ণ নাম লিখুন",
                    errorText = uiState.fieldErrors[ProfileViewModel.FIELD_NAME],
                    enabled = !uiState.isBusy,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth(),
                )

                MmpTextField(
                    value = uiState.phone,
                    onValueChange = viewModel::onPhoneChanged,
                    label = "মোবাইল নম্বর",
                    placeholder = "যেমন: 017XXXXXXXX",
                    errorText = uiState.fieldErrors[ProfileViewModel.FIELD_PHONE],
                    enabled = !uiState.isBusy,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone,
                        imeAction = ImeAction.Next,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )

                MmpTextField(
                    value = uiState.whatsappNumber,
                    onValueChange = viewModel::onWhatsappNumberChanged,
                    label = "হোয়াটসঅ্যাপ নম্বর",
                    placeholder = "যেমন: 017XXXXXXXX",
                    errorText = uiState.fieldErrors[ProfileViewModel.FIELD_WHATSAPP],
                    enabled = !uiState.isBusy,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone,
                        imeAction = ImeAction.Next,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                ) {
                    MmpTextField(
                        value = uiState.district,
                        onValueChange = viewModel::onDistrictChanged,
                        label = "জেলা",
                        placeholder = "যেমন: ঢাকা",
                        errorText = uiState.fieldErrors[ProfileViewModel.FIELD_DISTRICT],
                        enabled = !uiState.isBusy,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier.weight(1f),
                    )
                    MmpTextField(
                        value = uiState.upazila,
                        onValueChange = viewModel::onUpazilaChanged,
                        label = "উপজেলা",
                        placeholder = "যেমন: সাভার",
                        errorText = uiState.fieldErrors[ProfileViewModel.FIELD_UPAZILA],
                        enabled = !uiState.isBusy,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier.weight(1f),
                    )
                }

                MmpTextField(
                    value = uiState.imageUrl,
                    onValueChange = viewModel::onImageUrlChanged,
                    label = "ছবির লিংক (ঐচ্ছিক)",
                    placeholder = "https://...",
                    helperText = "উপরের বোতাম থেকে সরাসরি গ্যালারি ছবি আপলোড করতে পারবেন",
                    errorText = uiState.fieldErrors[ProfileViewModel.FIELD_IMAGE_URL],
                    enabled = !uiState.isBusy,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Uri,
                        imeAction = ImeAction.Done,
                    ),
                    onKeyboardAction = { viewModel.saveProfile() },
                    modifier = Modifier.fillMaxWidth(),
                )

                MmpButton(
                    text = "পরিবর্তন সংরক্ষণ করুন",
                    loadingText = "সংরক্ষণ করা হচ্ছে...",
                    variant = MmpButtonVariant.Primary,
                    size = MmpButtonSize.ExtraLarge,
                    leadingIcon = Icons.Outlined.Save,
                    isLoading = uiState.isSavingProfile,
                    enabled = !uiState.isBusy,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = viewModel::saveProfile,
                )
            }
        }

        MmpCard(
            variant = MmpCardVariant.Outlined,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
            ) {
                Text(
                    text = "নিরাপত্তা ও পাসওয়ার্ড",
                    style = typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.cardForeground,
                )
                Text(
                    text = "আপনার অ্যাকাউন্ট সুরক্ষিত রাখতে নিয়মিত পাসওয়ার্ড হালনাগাদ করুন।",
                    style = typography.bodyMedium,
                    color = colors.mutedForeground,
                )
                MmpButton(
                    text = "পাসওয়ার্ড পরিবর্তন করুন",
                    variant = MmpButtonVariant.Outline,
                    size = MmpButtonSize.Large,
                    leadingIcon = MmpIcons.KeyRound,
                    enabled = !uiState.isBusy,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = viewModel::openChangePasswordSheet,
                )
            }
        }
    }

    if (uiState.isChangePasswordSheetOpen) {
        ChangePasswordSheet(
            oldPassword = uiState.oldPassword,
            newPassword = uiState.newPassword,
            confirmPassword = uiState.confirmPassword,
            fieldErrors = uiState.passwordFieldErrors,
            bannerError = uiState.passwordBannerError,
            isLoading = uiState.isChangingPassword,
            onOldPasswordChanged = viewModel::onOldPasswordChanged,
            onNewPasswordChanged = viewModel::onNewPasswordChanged,
            onConfirmPasswordChanged = viewModel::onConfirmPasswordChanged,
            onSubmit = viewModel::submitChangePassword,
            onDismiss = viewModel::dismissChangePasswordSheet,
        )
    }
}
