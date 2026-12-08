package com.mouzamappro.feature.auth.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.common.toBengaliMessage
import com.mouzamappro.core.network.ApiBaseUrl
import com.mouzamappro.feature.auth.data.GoogleAuthCallbackCoordinator
import com.mouzamappro.feature.auth.data.GoogleAuthCallbackResult
import com.mouzamappro.feature.auth.domain.AuthRepository
import com.mouzamappro.feature.auth.domain.AuthUser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val nameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val generalError: String? = null,
    val isSubmitting: Boolean = false,
    val isGoogleLoading: Boolean = false,
) {
    val isBusy: Boolean
        get() = isSubmitting || isGoogleLoading
}

sealed interface RegisterAction {
    data class NameChanged(val value: String) : RegisterAction
    data class EmailChanged(val value: String) : RegisterAction
    data class PasswordChanged(val value: String) : RegisterAction
    data object Submit : RegisterAction
    data object StartGoogleLogin : RegisterAction
    data object GoogleLaunchFailed : RegisterAction
    data object GoogleAuthResumed : RegisterAction
}

sealed interface RegisterEffect {
    data class LaunchGoogleAuth(val url: String) : RegisterEffect
    data class NavigateAuthenticated(val user: AuthUser) : RegisterEffect
    data class NavigateToVerifyOtp(val email: String) : RegisterEffect
    data class ShowMessage(val messageBn: String, val isError: Boolean = false) : RegisterEffect
}

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val googleAuthCallbackCoordinator: GoogleAuthCallbackCoordinator,
    @param:ApiBaseUrl private val apiBaseUrl: String,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val googlePkceSession = GooglePkceSession(
        coordinator = googleAuthCallbackCoordinator,
        savedStateHandle = savedStateHandle,
    )

    private val _uiState = MutableStateFlow(
        RegisterUiState(isGoogleLoading = googlePkceSession.hasRestoredPendingFlow),
    )
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    private val _effects = Channel<RegisterEffect>(Channel.BUFFERED)
    val effects: Flow<RegisterEffect> = _effects.receiveAsFlow()

    private var googleResumeResetJob: Job? = null

    init {
        observeGoogleCallbacks()
    }

    fun onAction(action: RegisterAction) {
        when (action) {
            is RegisterAction.NameChanged -> {
                _uiState.update { it.copy(name = action.value, nameError = null, generalError = null) }
            }

            is RegisterAction.EmailChanged -> {
                _uiState.update { it.copy(email = action.value, emailError = null, generalError = null) }
            }

            is RegisterAction.PasswordChanged -> {
                _uiState.update { it.copy(password = action.value, passwordError = null, generalError = null) }
            }

            RegisterAction.Submit -> submitRegister()
            RegisterAction.StartGoogleLogin -> startGoogleLogin()
            RegisterAction.GoogleLaunchFailed -> {
                googleResumeResetJob?.cancel()
                googlePkceSession.clearPendingFlow()
                _uiState.update {
                    it.copy(
                        isGoogleLoading = false,
                        generalError = GOOGLE_LAUNCH_ERROR_BN,
                    )
                }
            }

            RegisterAction.GoogleAuthResumed -> {
                if (googlePkceSession.isPendingWithoutCallback(_uiState.value.isGoogleLoading)) {
                    googleResumeResetJob?.cancel()
                    googleResumeResetJob = viewModelScope.launch {
                        delay(GOOGLE_RESUME_GRACE_MS)
                        if (googlePkceSession.cancelIfResumedWithoutCallback(_uiState.value.isGoogleLoading)) {
                            _uiState.update { it.copy(isGoogleLoading = false) }
                        }
                    }
                }
            }
        }
    }

    private fun submitRegister() {
        val snapshot = _uiState.value
        if (snapshot.isBusy) return

        val nameError = AuthValidation.validateName(snapshot.name)
        val emailError = AuthValidation.validateEmail(snapshot.email)
        val passwordError = AuthValidation.validateNewPassword(snapshot.password)

        if (nameError != null || emailError != null || passwordError != null) {
            _uiState.update {
                it.copy(
                    nameError = nameError,
                    emailError = emailError,
                    passwordError = passwordError,
                    generalError = null,
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    nameError = null,
                    emailError = null,
                    passwordError = null,
                    generalError = null,
                )
            }

            when (
                val result = authRepository.register(
                    name = snapshot.name.trim(),
                    email = snapshot.email.trim(),
                    password = snapshot.password,
                )
            ) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isSubmitting = false) }
                    _effects.send(RegisterEffect.NavigateToVerifyOtp(result.data))
                }

                is AppResult.Error -> {
                    val mappedNameError = AuthValidation.extractFieldError(result.error, "name")
                    val mappedEmailError = AuthValidation.extractFieldError(result.error, "email")
                    val mappedPasswordError = AuthValidation.extractFieldError(result.error, "password")
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            nameError = mappedNameError,
                            emailError = mappedEmailError,
                            passwordError = mappedPasswordError,
                            generalError = result.error.toBengaliMessage(),
                        )
                    }
                }
            }
        }
    }

    private fun startGoogleLogin() {
        if (_uiState.value.isBusy) return
        googleResumeResetJob?.cancel()

        try {
            val authUrl = googlePkceSession.beginFlow(apiBaseUrl)
            _uiState.update {
                it.copy(
                    isGoogleLoading = true,
                    generalError = null,
                )
            }
            viewModelScope.launch {
                _effects.send(RegisterEffect.LaunchGoogleAuth(authUrl))
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: Exception) {
            googlePkceSession.clearPendingFlow()
            _uiState.update {
                it.copy(
                    isGoogleLoading = false,
                    generalError = GOOGLE_AUTH_FAILED_BN,
                )
            }
        }
    }

    private fun observeGoogleCallbacks() {
        viewModelScope.launch {
            googleAuthCallbackCoordinator.pendingCallback
                .filterNotNull()
                .collect {
                    val (callback, flowNonce) = googlePkceSession.tryConsumeCallback(
                        isGoogleLoading = _uiState.value.isGoogleLoading,
                    ) ?: return@collect
                    googleResumeResetJob?.cancel()
                    handleGoogleCallback(callback, flowNonce)
                }
        }
    }

    private suspend fun handleGoogleCallback(
        callback: GoogleAuthCallbackResult,
        flowNonce: String,
    ) {
        when (callback) {
            is GoogleAuthCallbackResult.Failure -> {
                googlePkceSession.clearPendingFlow(flowNonce)
                _uiState.update {
                    it.copy(
                        isGoogleLoading = false,
                        generalError = GOOGLE_AUTH_FAILED_BN,
                    )
                }
                _effects.send(RegisterEffect.ShowMessage(GOOGLE_AUTH_FAILED_BN, isError = true))
            }

            is GoogleAuthCallbackResult.Success -> {
                val verifier = googlePkceSession.consumePendingVerifier(flowNonce)
                if (verifier.isNullOrBlank()) {
                    _uiState.update {
                        it.copy(
                            isGoogleLoading = false,
                            generalError = GOOGLE_AUTH_FAILED_BN,
                        )
                    }
                    _effects.send(RegisterEffect.ShowMessage(GOOGLE_AUTH_FAILED_BN, isError = true))
                    return
                }

                _uiState.update { it.copy(isGoogleLoading = true, generalError = null) }
                when (val result = authRepository.exchangeGoogleAuthCode(callback.code, verifier)) {
                    is AppResult.Success -> {
                        _uiState.update { it.copy(isGoogleLoading = false) }
                        _effects.send(RegisterEffect.NavigateAuthenticated(result.data))
                    }

                    is AppResult.Error -> {
                        val message = result.error.toBengaliMessage()
                        _uiState.update {
                            it.copy(
                                isGoogleLoading = false,
                                generalError = message,
                            )
                        }
                        _effects.send(RegisterEffect.ShowMessage(message, isError = true))
                    }
                }
            }
        }
    }

    private companion object {
        const val GOOGLE_RESUME_GRACE_MS = 350L
        const val GOOGLE_AUTH_FAILED_BN =
            "গুগল সাইন-ইন সম্পন্ন করা যায়নি। অনুগ্রহ করে আবার চেষ্টা করুন।"
        const val GOOGLE_LAUNCH_ERROR_BN =
            "ব্রাউজার চালু করা যায়নি। অনুগ্রহ করে ডিভাইসের ব্রাউজার যাচাই করুন।"
    }
}
