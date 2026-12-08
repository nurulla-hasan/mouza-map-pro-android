package com.mouzamappro.feature.auth.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mouzamappro.core.common.AppError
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

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val generalError: String? = null,
    val isSubmitting: Boolean = false,
    val isGoogleLoading: Boolean = false,
) {
    val isBusy: Boolean
        get() = isSubmitting || isGoogleLoading
}

sealed interface LoginAction {
    data class EmailChanged(val value: String) : LoginAction
    data class PasswordChanged(val value: String) : LoginAction
    data object Submit : LoginAction
    data object StartGoogleLogin : LoginAction
    data object GoogleLaunchFailed : LoginAction
    data object GoogleAuthResumed : LoginAction
}

sealed interface LoginEffect {
    data class LaunchGoogleAuth(val url: String) : LoginEffect
    data class NavigateAuthenticated(val user: AuthUser) : LoginEffect
    data class ShowMessage(val messageBn: String, val isError: Boolean = false) : LoginEffect
}

@HiltViewModel
class LoginViewModel @Inject constructor(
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
        LoginUiState(isGoogleLoading = googlePkceSession.hasRestoredPendingFlow),
    )
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _effects = Channel<LoginEffect>(Channel.BUFFERED)
    val effects: Flow<LoginEffect> = _effects.receiveAsFlow()

    private var googleResumeResetJob: Job? = null

    init {
        observeGoogleCallbacks()
    }

    fun onAction(action: LoginAction) {
        when (action) {
            is LoginAction.EmailChanged -> {
                _uiState.update {
                    it.copy(
                        email = action.value,
                        emailError = null,
                        generalError = null,
                    )
                }
            }

            is LoginAction.PasswordChanged -> {
                _uiState.update {
                    it.copy(
                        password = action.value,
                        passwordError = null,
                        generalError = null,
                    )
                }
            }

            LoginAction.Submit -> submitLogin()
            LoginAction.StartGoogleLogin -> startGoogleLogin()
            LoginAction.GoogleLaunchFailed -> {
                googleResumeResetJob?.cancel()
                googlePkceSession.clearPendingFlow()
                _uiState.update {
                    it.copy(
                        isGoogleLoading = false,
                        generalError = GOOGLE_LAUNCH_ERROR_BN,
                    )
                }
            }

            LoginAction.GoogleAuthResumed -> {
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

    private fun submitLogin() {
        val snapshot = _uiState.value
        if (snapshot.isBusy) return

        val emailError = AuthValidation.validateEmail(snapshot.email)
        val passwordError = AuthValidation.validateLoginPassword(snapshot.password)
        if (emailError != null || passwordError != null) {
            _uiState.update {
                it.copy(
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
                    emailError = null,
                    passwordError = null,
                    generalError = null,
                )
            }
            when (val result = authRepository.login(snapshot.email.trim(), snapshot.password)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isSubmitting = false) }
                    _effects.send(LoginEffect.NavigateAuthenticated(result.data))
                }

                is AppResult.Error -> {
                    val mappedEmailError = AuthValidation.extractFieldError(result.error, "email")
                    val mappedPasswordError = AuthValidation.extractFieldError(result.error, "password")
                    val generalMessage = resolveLoginErrorMessage(result.error)
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            emailError = mappedEmailError,
                            passwordError = mappedPasswordError,
                            generalError = generalMessage,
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
                _effects.send(LoginEffect.LaunchGoogleAuth(authUrl))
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
                _effects.send(LoginEffect.ShowMessage(GOOGLE_AUTH_FAILED_BN, isError = true))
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
                    _effects.send(LoginEffect.ShowMessage(GOOGLE_AUTH_FAILED_BN, isError = true))
                    return
                }

                _uiState.update { it.copy(isGoogleLoading = true, generalError = null) }
                when (val result = authRepository.exchangeGoogleAuthCode(callback.code, verifier)) {
                    is AppResult.Success -> {
                        _uiState.update { it.copy(isGoogleLoading = false) }
                        _effects.send(LoginEffect.NavigateAuthenticated(result.data))
                    }

                    is AppResult.Error -> {
                        val message = result.error.toBengaliMessage()
                        _uiState.update {
                            it.copy(
                                isGoogleLoading = false,
                                generalError = message,
                            )
                        }
                        _effects.send(LoginEffect.ShowMessage(message, isError = true))
                    }
                }
            }
        }
    }

    private fun resolveLoginErrorMessage(error: AppError): String = when (error) {
        is AppError.Unauthorized -> "ইমেইল বা পাসওয়ার্ড সঠিক নয়। অনুগ্রহ করে আবার চেষ্টা করুন।"
        else -> error.toBengaliMessage()
    }

    private companion object {
        const val GOOGLE_RESUME_GRACE_MS = 350L
        const val GOOGLE_AUTH_FAILED_BN =
            "গুগল সাইন-ইন সম্পন্ন করা যায়নি। অনুগ্রহ করে আবার চেষ্টা করুন।"
        const val GOOGLE_LAUNCH_ERROR_BN =
            "ব্রাউজার চালু করা যায়নি। অনুগ্রহ করে ডিভাইসের ব্রাউজার যাচাই করুন।"
    }
}
