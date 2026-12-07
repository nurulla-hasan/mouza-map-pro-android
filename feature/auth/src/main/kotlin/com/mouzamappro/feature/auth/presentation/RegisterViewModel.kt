package com.mouzamappro.feature.auth.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.common.toBengaliMessage
import com.mouzamappro.feature.auth.domain.AuthRepository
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

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val nameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val generalError: String? = null,
    val isSubmitting: Boolean = false,
)

sealed interface RegisterAction {
    data class NameChanged(val value: String) : RegisterAction
    data class EmailChanged(val value: String) : RegisterAction
    data class PasswordChanged(val value: String) : RegisterAction
    data object Submit : RegisterAction
}

sealed interface RegisterEffect {
    data class NavigateToVerifyOtp(val email: String) : RegisterEffect
    data class ShowMessage(val messageBn: String, val isError: Boolean = false) : RegisterEffect
}

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    private val _effects = Channel<RegisterEffect>(Channel.BUFFERED)
    val effects: Flow<RegisterEffect> = _effects.receiveAsFlow()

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
        }
    }

    private fun submitRegister() {
        val snapshot = _uiState.value
        if (snapshot.isSubmitting) return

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
}
