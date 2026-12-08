package com.mouzamappro.feature.profile.presentation

import android.net.Uri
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mouzamappro.core.designsystem.common.FormInput
import com.mouzamappro.core.designsystem.common.ProfileAvatarUpload
import com.mouzamappro.core.designsystem.common.ScreenScaffold
import com.mouzamappro.core.designsystem.common.TopBar
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.AppSnackbarHost
import com.mouzamappro.core.designsystem.ui.AvatarSize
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
    val localSnackbarHostState = remember { SnackbarHostState() }
    var pendingCropUri by remember { mutableStateOf<Uri?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            pendingCropUri = uri
        }
    }

    LaunchedEffect(viewModel, onShowSnackbar) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is ProfileEffect.ShowSnackbar -> {
                    if (onShowSnackbar != null) {
                        onShowSnackbar(effect.messageBn, effect.isError)
                    } else {
                        localSnackbarHostState.showAppSnackbar(
                            message = effect.messageBn,
                            tone = if (effect.isError) SnackbarTone.Error else SnackbarTone.Success,
                        )
                    }
                }

                ProfileEffect.ProfileSaved -> Unit
            }
        }
    }

    ScreenScaffold(
        modifier = modifier,
        scrollable = true,
        topBar = {
            TopBar(
                title = "প্রোফাইল এডিট",
                onNavigateBack = onNavigateBack,
                showBottomDivider = false,
            )
        },
        snackbarHost = {
            if (onShowSnackbar == null) {
                AppSnackbarHost(hostState = localSnackbarHostState)
            }
        },
    ) {
        val profile = uiState.profile
        val displayName = uiState.name.takeIf { it.isNotBlank() } ?: profile?.name

        Card(
            variant = CardVariant.Default,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
            ) {
                ProfileAvatarUpload(
                    name = displayName ?: "প্রোফাইল ছবি",
                    size = AvatarSize.Xl,
                    isPro = profile?.isSubscribed == true,
                    editable = !uiState.isBusy,
                    isUploading = uiState.isUploadingImage,
                    onPickImageClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia.ImageOnly,
                            ),
                        )
                    },
                    cropSourceUri = pendingCropUri,
                    onCropDismiss = { pendingCropUri = null },
                    onImageCropped = { bytes ->
                        pendingCropUri = null
                        viewModel.uploadProfileImage(
                            bytes = bytes,
                            mimeType = "image/jpeg",
                            fileName = "avatar.jpg",
                        )
                    },
                    avatarContent = {
                        ProfileAvatar(
                            name = displayName,
                            imageUrl = uiState.imageUrl.ifBlank { profile?.imageUrl.orEmpty() },
                            isPro = false,
                            size = AvatarSize.Xl.dp,
                            isUploading = false,
                        )
                    },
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
                        Badge(
                            text = if (profile.emailVerified) "ইমেইল যাচাইকৃত" else "ইমেইল অযাচাইকৃত",
                            variant = if (profile.emailVerified) {
                                BadgeVariant.Pro
                            } else {
                                BadgeVariant.Pending
                            },
                            leadingIcon = if (profile.emailVerified) MmpIcons.BadgeCheck else null,
                        )
                    }
                }

                Button(
                    text = "ছবি পরিবর্তন করুন",
                    loadingText = "ছবি আপলোড হচ্ছে...",
                    variant = ButtonVariant.Outline,
                    size = ButtonSize.Default,
                    leadingIcon = Icons.Outlined.PhotoCamera,
                    loading = uiState.isUploadingImage,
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

        Card(
            variant = CardVariant.Outlined,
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

                FormInput(
                    value = uiState.name,
                    onValueChange = viewModel::onNameChanged,
                    label = "নাম",
                    placeholder = "আপনার পূর্ণ নাম লিখুন",
                    errorText = uiState.fieldErrors[ProfileViewModel.FIELD_NAME],
                    enabled = !uiState.isBusy,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth(),
                )

                FormInput(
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

                FormInput(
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
                    FormInput(
                        value = uiState.district,
                        onValueChange = viewModel::onDistrictChanged,
                        label = "জেলা",
                        placeholder = "যেমন: ঢাকা",
                        errorText = uiState.fieldErrors[ProfileViewModel.FIELD_DISTRICT],
                        enabled = !uiState.isBusy,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier.weight(1f),
                    )
                    FormInput(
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

                FormInput(
                    value = uiState.imageUrl,
                    onValueChange = viewModel::onImageUrlChanged,
                    label = "ছবির লিংক (ঐচ্ছিক)",
                    placeholder = "https://...",
                    description = "উপরের বোতাম থেকে সরাসরি গ্যালারি ছবি আপলোড করতে পারবেন",
                    errorText = uiState.fieldErrors[ProfileViewModel.FIELD_IMAGE_URL],
                    enabled = !uiState.isBusy,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Uri,
                        imeAction = ImeAction.Done,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )

                Button(
                    text = "পরিবর্তন সংরক্ষণ করুন",
                    loadingText = "সংরক্ষণ করা হচ্ছে...",
                    variant = ButtonVariant.Default,
                    size = ButtonSize.Xl,
                    leadingIcon = Icons.Outlined.Save,
                    loading = uiState.isSavingProfile,
                    enabled = !uiState.isBusy,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = viewModel::saveProfile,
                )
            }
        }

        Card(
            variant = CardVariant.Outlined,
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
                Button(
                    text = "পাসওয়ার্ড পরিবর্তন করুন",
                    variant = ButtonVariant.Outline,
                    size = ButtonSize.Lg,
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
