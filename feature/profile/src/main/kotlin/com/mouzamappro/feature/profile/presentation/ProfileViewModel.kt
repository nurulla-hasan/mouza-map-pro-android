package com.mouzamappro.feature.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mouzamappro.core.common.AppError
import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.common.toBengaliMessage
import com.mouzamappro.feature.profile.domain.ChangePasswordInput
import com.mouzamappro.feature.profile.domain.ProfileRepository
import com.mouzamappro.feature.profile.domain.ProfileValidator
import com.mouzamappro.feature.profile.domain.UpdateProfileInput
import com.mouzamappro.feature.profile.domain.UserProfile
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** UI state for profile editing, avatar upload, and password management. */
data class ProfileUiState(
    val profile: UserProfile? = null,
    val isRefreshing: Boolean = false,
    val name: String = "",
    val phone: String = "",
    val whatsappNumber: String = "",
    val district: String = "",
    val upazila: String = "",
    val imageUrl: String = "",
    val fieldErrors: Map<String, String> = emptyMap(),
    val isSavingProfile: Boolean = false,
    val isUploadingImage: Boolean = false,
    val isChangePasswordSheetOpen: Boolean = false,
    val oldPassword: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",
    val passwordFieldErrors: Map<String, String> = emptyMap(),
    val passwordBannerError: String? = null,
    val isChangingPassword: Boolean = false,
) {
    val isBusy: Boolean
        get() = isSavingProfile || isUploadingImage || isChangingPassword
}

/** One-shot events emitted by [ProfileViewModel]. */
sealed interface ProfileEffect {
    data class ShowSnackbar(val messageBn: String, val isError: Boolean = false) : ProfileEffect
    data object ProfileSaved : ProfileEffect
}

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private val _effects = Channel<ProfileEffect>(Channel.BUFFERED)
    val effects: Flow<ProfileEffect> = _effects.receiveAsFlow()

    private var hasFormSeeded = false
    private var isFormDirty = false

    init {
        observeSessionProfile()
        refreshProfile(silent = true)
    }

    fun onNameChanged(value: String) {
        isFormDirty = true
        _uiState.update { state ->
            state.copy(
                name = value,
                fieldErrors = state.fieldErrors - FIELD_NAME,
            )
        }
    }

    fun onPhoneChanged(value: String) {
        isFormDirty = true
        _uiState.update { state ->
            state.copy(
                phone = value,
                fieldErrors = state.fieldErrors - FIELD_PHONE,
            )
        }
    }

    fun onWhatsappNumberChanged(value: String) {
        isFormDirty = true
        _uiState.update { state ->
            state.copy(
                whatsappNumber = value,
                fieldErrors = state.fieldErrors - FIELD_WHATSAPP,
            )
        }
    }

    fun onDistrictChanged(value: String) {
        isFormDirty = true
        _uiState.update { state ->
            state.copy(
                district = value,
                fieldErrors = state.fieldErrors - FIELD_DISTRICT,
            )
        }
    }

    fun onUpazilaChanged(value: String) {
        isFormDirty = true
        _uiState.update { state ->
            state.copy(
                upazila = value,
                fieldErrors = state.fieldErrors - FIELD_UPAZILA,
            )
        }
    }

    fun onImageUrlChanged(value: String) {
        isFormDirty = true
        _uiState.update { state ->
            state.copy(
                imageUrl = value,
                fieldErrors = state.fieldErrors - FIELD_IMAGE_URL,
            )
        }
    }

    fun refreshProfile(silent: Boolean = false) {
        if (_uiState.value.isRefreshing) return
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            when (val result = profileRepository.getProfile()) {
                is AppResult.Success -> {
                    val refreshed = result.data
                    _uiState.update { state ->
                        val shouldUpdateFields = !hasFormSeeded || !isFormDirty
                        if (shouldUpdateFields) {
                            hasFormSeeded = true
                            isFormDirty = false
                            state.copy(
                                profile = refreshed,
                                isRefreshing = false,
                                name = refreshed.name,
                                phone = refreshed.phone.orEmpty(),
                                whatsappNumber = refreshed.whatsappNumber.orEmpty(),
                                district = refreshed.district.orEmpty(),
                                upazila = refreshed.upazila.orEmpty(),
                                imageUrl = refreshed.imageUrl.orEmpty(),
                                fieldErrors = emptyMap(),
                            )
                        } else {
                            state.copy(
                                profile = refreshed,
                                isRefreshing = false,
                            )
                        }
                    }
                }

                is AppResult.Error -> {
                    _uiState.update { it.copy(isRefreshing = false) }
                    if (!silent) {
                        _effects.send(
                            ProfileEffect.ShowSnackbar(
                                messageBn = result.error.toBengaliMessage(),
                                isError = true,
                            ),
                        )
                    }
                }
            }
        }
    }

    fun saveProfile() {
        val current = _uiState.value
        if (current.isBusy) return

        val rawInput = UpdateProfileInput(
            name = current.name,
            phone = current.phone,
            whatsappNumber = current.whatsappNumber,
            district = current.district,
            upazila = current.upazila,
            imageUrl = current.imageUrl,
        )
        val validation = ProfileValidator.validateUpdateProfile(rawInput)
        if (!validation.isValid) {
            _uiState.update { it.copy(fieldErrors = validation.fieldErrors) }
            return
        }

        val normalized = validation.normalizedInput
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSavingProfile = true,
                    fieldErrors = emptyMap(),
                )
            }
            when (val result = profileRepository.updateProfile(normalized)) {
                is AppResult.Success -> {
                    val updated = result.data
                    hasFormSeeded = true
                    isFormDirty = false
                    _uiState.update {
                        it.copy(
                            profile = updated,
                            isSavingProfile = false,
                            name = updated.name,
                            phone = updated.phone.orEmpty(),
                            whatsappNumber = updated.whatsappNumber.orEmpty(),
                            district = updated.district.orEmpty(),
                            upazila = updated.upazila.orEmpty(),
                            imageUrl = updated.imageUrl.orEmpty(),
                            fieldErrors = emptyMap(),
                        )
                    }
                    _effects.send(
                        ProfileEffect.ShowSnackbar(
                            messageBn = SUCCESS_PROFILE_UPDATED,
                            isError = false,
                        ),
                    )
                    _effects.send(ProfileEffect.ProfileSaved)
                }

                is AppResult.Error -> {
                    val error = result.error
                    val serverFieldErrors = (error as? AppError.ValidationError)?.fieldErrors.orEmpty()
                    _uiState.update {
                        it.copy(
                            isSavingProfile = false,
                            fieldErrors = serverFieldErrors,
                        )
                    }
                    _effects.send(
                        ProfileEffect.ShowSnackbar(
                            messageBn = error.toBengaliMessage(),
                            isError = true,
                        ),
                    )
                }
            }
        }
    }

    fun uploadProfileImage(
        bytes: ByteArray,
        mimeType: String,
        fileName: String,
    ) {
        if (_uiState.value.isUploadingImage) return
        viewModelScope.launch {
            _uiState.update { it.copy(isUploadingImage = true) }
            when (val result = profileRepository.uploadProfileImage(bytes, mimeType, fileName)) {
                is AppResult.Success -> {
                    val updated = result.data
                    _uiState.update { state ->
                        state.copy(
                            profile = updated,
                            imageUrl = updated.imageUrl.orEmpty(),
                            isUploadingImage = false,
                            fieldErrors = state.fieldErrors - FIELD_IMAGE_URL,
                        )
                    }
                    _effects.send(
                        ProfileEffect.ShowSnackbar(
                            messageBn = SUCCESS_IMAGE_UPLOADED,
                            isError = false,
                        ),
                    )
                }

                is AppResult.Error -> {
                    _uiState.update { it.copy(isUploadingImage = false) }
                    val errorMessage = (result.error as? AppError.ValidationError)
                        ?.fieldErrors
                        ?.get(FIELD_IMAGE)
                        ?: result.error.toBengaliMessage()
                    _effects.send(
                        ProfileEffect.ShowSnackbar(
                            messageBn = errorMessage,
                            isError = true,
                        ),
                    )
                }
            }
        }
    }

    fun onImagePreparationError(messageBn: String) {
        viewModelScope.launch {
            _effects.send(
                ProfileEffect.ShowSnackbar(
                    messageBn = messageBn,
                    isError = true,
                ),
            )
        }
    }

    fun openChangePasswordSheet() {
        _uiState.update {
            it.copy(
                isChangePasswordSheetOpen = true,
                oldPassword = "",
                newPassword = "",
                confirmPassword = "",
                passwordFieldErrors = emptyMap(),
                passwordBannerError = null,
            )
        }
    }

    fun dismissChangePasswordSheet() {
        if (_uiState.value.isChangingPassword) return
        _uiState.update {
            it.copy(
                isChangePasswordSheetOpen = false,
                oldPassword = "",
                newPassword = "",
                confirmPassword = "",
                passwordFieldErrors = emptyMap(),
                passwordBannerError = null,
            )
        }
    }

    fun onOldPasswordChanged(value: String) {
        _uiState.update { state ->
            state.copy(
                oldPassword = value,
                passwordFieldErrors = state.passwordFieldErrors - FIELD_OLD_PASSWORD,
                passwordBannerError = null,
            )
        }
    }

    fun onNewPasswordChanged(value: String) {
        _uiState.update { state ->
            state.copy(
                newPassword = value,
                passwordFieldErrors = state.passwordFieldErrors - FIELD_NEW_PASSWORD,
                passwordBannerError = null,
            )
        }
    }

    fun onConfirmPasswordChanged(value: String) {
        _uiState.update { state ->
            state.copy(
                confirmPassword = value,
                passwordFieldErrors = state.passwordFieldErrors - FIELD_CONFIRM_PASSWORD,
                passwordBannerError = null,
            )
        }
    }

    fun submitChangePassword() {
        val current = _uiState.value
        if (current.isChangingPassword) return

        val input = ChangePasswordInput(
            oldPassword = current.oldPassword.takeIf { it.isNotBlank() },
            newPassword = current.newPassword,
            confirmPassword = current.confirmPassword,
        )
        val validation = ProfileValidator.validateChangePassword(input)
        if (!validation.isValid) {
            _uiState.update {
                it.copy(
                    passwordFieldErrors = validation.fieldErrors,
                    passwordBannerError = null,
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isChangingPassword = true,
                    passwordFieldErrors = emptyMap(),
                    passwordBannerError = null,
                )
            }
            when (val result = profileRepository.changePassword(input)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isChangingPassword = false,
                            isChangePasswordSheetOpen = false,
                            oldPassword = "",
                            newPassword = "",
                            confirmPassword = "",
                            passwordFieldErrors = emptyMap(),
                            passwordBannerError = null,
                        )
                    }
                    _effects.send(
                        ProfileEffect.ShowSnackbar(
                            messageBn = result.data,
                            isError = false,
                        ),
                    )
                }

                is AppResult.Error -> {
                    val error = result.error
                    val validationError = error as? AppError.ValidationError
                    val message = validationError?.serverMessage
                        ?.takeIf { it.isNotBlank() }
                        ?: error.toBengaliMessage()
                    _uiState.update {
                        it.copy(
                            isChangingPassword = false,
                            passwordFieldErrors = validationError?.fieldErrors.orEmpty(),
                            passwordBannerError = message,
                        )
                    }
                    _effects.send(
                        ProfileEffect.ShowSnackbar(
                            messageBn = message,
                            isError = true,
                        ),
                    )
                }
            }
        }
    }

    private fun observeSessionProfile() {
        viewModelScope.launch {
            profileRepository.observeSessionProfile().collect { profile ->
                if (profile == null) {
                    hasFormSeeded = false
                    isFormDirty = false
                    _uiState.update { it.copy(profile = null) }
                } else {
                    _uiState.update { state ->
                        if (!hasFormSeeded || !isFormDirty) {
                            hasFormSeeded = true
                            isFormDirty = false
                            state.copy(
                                profile = profile,
                                name = profile.name,
                                phone = profile.phone.orEmpty(),
                                whatsappNumber = profile.whatsappNumber.orEmpty(),
                                district = profile.district.orEmpty(),
                                upazila = profile.upazila.orEmpty(),
                                imageUrl = profile.imageUrl.orEmpty(),
                            )
                        } else {
                            state.copy(profile = profile)
                        }
                    }
                }
            }
        }
    }

    companion object {
        const val FIELD_NAME = "name"
        const val FIELD_PHONE = "phone"
        const val FIELD_WHATSAPP = "whatsappNumber"
        const val FIELD_DISTRICT = "district"
        const val FIELD_UPAZILA = "upazila"
        const val FIELD_IMAGE_URL = "imageUrl"
        const val FIELD_IMAGE = "image"
        const val FIELD_OLD_PASSWORD = "oldPassword"
        const val FIELD_NEW_PASSWORD = "newPassword"
        const val FIELD_CONFIRM_PASSWORD = "confirmPassword"

        private const val SUCCESS_PROFILE_UPDATED = "প্রোফাইল সফলভাবে হালনাগাদ হয়েছে।"
        private const val SUCCESS_IMAGE_UPLOADED = "প্রোফাইল ছবি সফলভাবে পরিবর্তন হয়েছে।"
    }
}
