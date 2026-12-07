package com.mouzamappro.feature.auth.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.common.toBengaliMessage
import com.mouzamappro.feature.auth.domain.AuthRepository
import com.mouzamappro.feature.auth.domain.AuthUser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class VerifyOtpUiState(
    val email: String = "",
    val otp: String = "",
    val otpError: String? = null,
    val generalError: String? = null,
    val isVerifying: Boolean = false,
    val isResending: Boolean = false,
    val resendCooldownSeconds: Int = RESEND_COOLDOWN_SECONDS,
) {
    val canResend: Boolean
        get() = resendCooldownSeconds == 0 && !isResending && !isVerifying

    companion object {
        const val RESEND_COOLDOWN_SECONDS = 60
    }
}

sealed interface VerifyOtpAction {
    data class Initialize(val email: String) : VerifyOtpAction
    data class OtpChanged(val value: String) : VerifyOtpAction
    data object Submit : VerifyOtpAction
    data object ResendOtp : VerifyOtpAction
}

sealed interface VerifyOtpEffect {
    data class NavigateAuthenticated(val user: AuthUser) : VerifyOtpEffect
    data class ShowMessage(val messageBn: String, val isError: Boolean = false) : VerifyOtpEffect
}

@HiltViewModel
class VerifyOtpViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(VerifyOtpUiState())
    val uiState: StateFlow<VerifyOtpUiState> = _uiState.asStateFlow()

    private val _effects = Channel<VerifyOtpEffect>(Channel.BUFFERED)
    val effects: Flow<VerifyOtpEffect> = _effects.receiveAsFlow()

    private var timerJob: Job? = null
    private var initializedEmail: String? = null

    fun onAction(action: VerifyOtpAction) {
        when (action) {
            is VerifyOtpAction.Initialize -> {
                val normalizedEmail = action.email.trim()
                if (normalizedEmail.isNotEmpty() && initializedEmail != normalizedEmail) {
                    initializedEmail = normalizedEmail
                    _uiState.update {
                        it.copy(
                            email = normalizedEmail,
                            otp = "",
                            otpError = null,
                            generalError = null,
                        )
                    }
                    startCooldownTimer()
                }
            }

            is VerifyOtpAction.OtpChanged -> {
                _uiState.update {
                    it.copy(
                        otp = action.value,
                        otpError = null,
                        generalError = null,
                    )
                }
            }

            VerifyOtpAction.Submit -> verifyOtp()
            VerifyOtpAction.ResendOtp -> resendOtp()
        }
    }

    private fun verifyOtp() {
        val snapshot = _uiState.value
        if (snapshot.isVerifying || snapshot.isResending) return

        val otpError = AuthValidation.validateOtp(snapshot.otp)
        if (otpError != null) {
            _uiState.update { it.copy(otpError = otpError, generalError = null) }
            return
        }

        val normalizedOtp = AuthValidation.normalizeOtp(snapshot.otp)
        viewModelScope.launch {
            _uiState.update { it.copy(isVerifying = true, otpError = null, generalError = null) }
            when (val result = authRepository.verifyEmail(snapshot.email, normalizedOtp)) {
                is AppResult.Success -> {
                    timerJob?.cancel()
                    _uiState.update { it.copy(isVerifying = false) }
                    _effects.send(VerifyOtpEffect.NavigateAuthenticated(result.data))
                }

                is AppResult.Error -> {
                    val mappedOtpError = AuthValidation.extractFieldError(result.error, "otp")
                    _uiState.update {
                        it.copy(
                            isVerifying = false,
                            otpError = mappedOtpError,
                            generalError = result.error.toBengaliMessage(),
                        )
                    }
                }
            }
        }
    }

    private fun resendOtp() {
        val snapshot = _uiState.value
        if (!snapshot.canResend || snapshot.email.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isResending = true, generalError = null) }
            when (val result = authRepository.resendOtp(snapshot.email)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isResending = false) }
                    startCooldownTimer()
                    _effects.send(
                        VerifyOtpEffect.ShowMessage(
                            messageBn = "নতুন যাচাইকরণ কোড পাঠানো হয়েছে।",
                            isError = false,
                        ),
                    )
                }

                is AppResult.Error -> {
                    val message = result.error.toBengaliMessage()
                    _uiState.update {
                        it.copy(
                            isResending = false,
                            generalError = message,
                        )
                    }
                    _effects.send(VerifyOtpEffect.ShowMessage(message, isError = true))
                }
            }
        }
    }

    private fun startCooldownTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            for (remaining in VerifyOtpUiState.RESEND_COOLDOWN_SECONDS downTo 1) {
                _uiState.update { it.copy(resendCooldownSeconds = remaining) }
                delay(1_000L)
            }
            _uiState.update { it.copy(resendCooldownSeconds = 0) }
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }
}
