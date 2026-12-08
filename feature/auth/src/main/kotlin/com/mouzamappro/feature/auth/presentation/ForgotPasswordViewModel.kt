package com.mouzamappro.feature.auth.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.common.toBengaliMessage
import com.mouzamappro.feature.auth.domain.AuthRepository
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

enum class ForgotPasswordStep {
    RequestEmail,
    VerifyOtp,
    ResetPassword,
}

data class ForgotPasswordUiState(
    val step: ForgotPasswordStep = ForgotPasswordStep.RequestEmail,
    val email: String = "",
    val otp: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",
    val emailError: String? = null,
    val otpError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val generalError: String? = null,
    val isSubmitting: Boolean = false,
    val isResending: Boolean = false,
    val resendCooldownSeconds: Int = 0,
) {
    val canResend: Boolean
        get() = resendCooldownSeconds == 0 && !isResending && !isSubmitting
}

sealed interface ForgotPasswordAction {
    data class EmailChanged(val value: String) : ForgotPasswordAction
    data class OtpChanged(val value: String) : ForgotPasswordAction
    data class NewPasswordChanged(val value: String) : ForgotPasswordAction
    data class ConfirmPasswordChanged(val value: String) : ForgotPasswordAction
    data object SubmitEmail : ForgotPasswordAction
    data object VerifyOtp : ForgotPasswordAction
    data object ResendOtp : ForgotPasswordAction
    data object ResetPassword : ForgotPasswordAction
    data object StepBack : ForgotPasswordAction
}

sealed interface ForgotPasswordEffect {
    data class PasswordResetCompleted(val messageBn: String) : ForgotPasswordEffect
    data class ShowMessage(val messageBn: String, val isError: Boolean = false) : ForgotPasswordEffect
}

@HiltViewModel
class ForgotPasswordViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ForgotPasswordUiState())
    val uiState: StateFlow<ForgotPasswordUiState> = _uiState.asStateFlow()

    private val _effects = Channel<ForgotPasswordEffect>(Channel.BUFFERED)
    val effects: Flow<ForgotPasswordEffect> = _effects.receiveAsFlow()

    private var timerJob: Job? = null

    fun onAction(action: ForgotPasswordAction) {
        when (action) {
            is ForgotPasswordAction.EmailChanged -> {
                _uiState.update { it.copy(email = action.value, emailError = null, generalError = null) }
            }

            is ForgotPasswordAction.OtpChanged -> {
                _uiState.update { it.copy(otp = action.value, otpError = null, generalError = null) }
            }

            is ForgotPasswordAction.NewPasswordChanged -> {
                _uiState.update {
                    it.copy(
                        newPassword = action.value,
                        passwordError = null,
                        generalError = null,
                    )
                }
            }

            is ForgotPasswordAction.ConfirmPasswordChanged -> {
                _uiState.update {
                    it.copy(
                        confirmPassword = action.value,
                        confirmPasswordError = null,
                        generalError = null,
                    )
                }
            }

            ForgotPasswordAction.SubmitEmail -> submitEmail()
            ForgotPasswordAction.VerifyOtp -> verifyResetOtp()
            ForgotPasswordAction.ResendOtp -> resendResetOtp()
            ForgotPasswordAction.ResetPassword -> resetPassword()
            ForgotPasswordAction.StepBack -> stepBack()
        }
    }

    private fun submitEmail() {
        val snapshot = _uiState.value
        if (snapshot.isSubmitting) return

        val emailError = AuthValidation.validateEmail(snapshot.email)
        if (emailError != null) {
            _uiState.update { it.copy(emailError = emailError, generalError = null) }
            return
        }

        val normalizedEmail = snapshot.email.trim()
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, emailError = null, generalError = null) }
            when (val result = authRepository.forgotPassword(normalizedEmail)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            email = normalizedEmail,
                            otp = "",
                            step = ForgotPasswordStep.VerifyOtp,
                        )
                    }
                    startCooldownTimer()
                    _effects.send(
                        ForgotPasswordEffect.ShowMessage(
                            messageBn = "আপনার ইমেইলে ৬ সংখ্যার রিসেট কোড পাঠানো হয়েছে।",
                            isError = false,
                        ),
                    )
                }

                is AppResult.Error -> {
                    val mappedEmailError = AuthValidation.extractFieldError(result.error, "email")
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            emailError = mappedEmailError,
                            generalError = result.error.toBengaliMessage(),
                        )
                    }
                }
            }
        }
    }

    private fun verifyResetOtp() {
        val snapshot = _uiState.value
        if (snapshot.isSubmitting || snapshot.isResending) return

        val otpError = AuthValidation.validateOtp(snapshot.otp)
        if (otpError != null) {
            _uiState.update { it.copy(otpError = otpError, generalError = null) }
            return
        }

        val normalizedOtp = AuthValidation.normalizeOtp(snapshot.otp)
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, otpError = null, generalError = null) }
            when (val result = authRepository.verifyResetOtp(snapshot.email, normalizedOtp)) {
                is AppResult.Success -> {
                    timerJob?.cancel()
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            otp = normalizedOtp,
                            resendCooldownSeconds = 0,
                            step = ForgotPasswordStep.ResetPassword,
                        )
                    }
                }

                is AppResult.Error -> {
                    val mappedOtpError = AuthValidation.extractFieldError(result.error, "otp")
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            otpError = mappedOtpError,
                            generalError = result.error.toBengaliMessage(),
                        )
                    }
                }
            }
        }
    }

    private fun resendResetOtp() {
        val snapshot = _uiState.value
        if (!snapshot.canResend || snapshot.email.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isResending = true, generalError = null) }
            when (val result = authRepository.resendResetOtp(snapshot.email)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isResending = false) }
                    startCooldownTimer()
                    _effects.send(
                        ForgotPasswordEffect.ShowMessage(
                            messageBn = "নতুন রিসেট কোড পাঠানো হয়েছে।",
                            isError = false,
                        ),
                    )
                }

                is AppResult.Error -> {
                    val message = result.error.toBengaliMessage()
                    _uiState.update { it.copy(isResending = false, generalError = message) }
                    _effects.send(ForgotPasswordEffect.ShowMessage(message, isError = true))
                }
            }
        }
    }

    private fun resetPassword() {
        val snapshot = _uiState.value
        if (snapshot.isSubmitting) return

        val passwordError = AuthValidation.validateNewPassword(snapshot.newPassword)
        val confirmError = AuthValidation.validateConfirmPassword(
            password = snapshot.newPassword,
            confirmPassword = snapshot.confirmPassword,
        )
        if (passwordError != null || confirmError != null) {
            _uiState.update {
                it.copy(
                    passwordError = passwordError,
                    confirmPasswordError = confirmError,
                    generalError = null,
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    passwordError = null,
                    confirmPasswordError = null,
                    generalError = null,
                )
            }
            when (
                val result = authRepository.resetPassword(
                    email = snapshot.email,
                    otp = snapshot.otp,
                    password = snapshot.newPassword,
                    confirmPassword = snapshot.confirmPassword,
                )
            ) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isSubmitting = false) }
                    _effects.send(
                        ForgotPasswordEffect.PasswordResetCompleted(
                            messageBn = "পাসওয়ার্ড সফলভাবে পরিবর্তন হয়েছে। নতুন পাসওয়ার্ড দিয়ে সাইন ইন করুন।",
                        ),
                    )
                }

                is AppResult.Error -> {
                    val mappedPassError = AuthValidation.extractFieldError(result.error, "password")
                    val mappedConfirmError = AuthValidation.extractFieldError(
                        result.error,
                        "confirmPassword",
                    )
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            passwordError = mappedPassError,
                            confirmPasswordError = mappedConfirmError,
                            generalError = result.error.toBengaliMessage(),
                        )
                    }
                }
            }
        }
    }

    private fun stepBack() {
        val current = _uiState.value
        if (current.isSubmitting || current.isResending) return

        when (current.step) {
            ForgotPasswordStep.ResetPassword -> {
                _uiState.update {
                    it.copy(
                        step = ForgotPasswordStep.VerifyOtp,
                        passwordError = null,
                        confirmPasswordError = null,
                        generalError = null,
                    )
                }
            }

            ForgotPasswordStep.VerifyOtp -> {
                timerJob?.cancel()
                _uiState.update {
                    it.copy(
                        step = ForgotPasswordStep.RequestEmail,
                        otpError = null,
                        generalError = null,
                        resendCooldownSeconds = 0,
                    )
                }
            }

            ForgotPasswordStep.RequestEmail -> Unit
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
