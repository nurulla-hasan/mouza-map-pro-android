package com.mouzamappro.feature.auth.presentation

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.mouzamappro.core.common.AppResult
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ForgotPasswordViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `three-step forgot password flow validates fields and completes reset`() =
        runTest(mainDispatcherRule.testDispatcher) {
            var resetCalledWith: Triple<String, String, String>? = null
            val repository = FakeAuthRepository().apply {
                resetPasswordHandler = { email, otp, password, _ ->
                    resetCalledWith = Triple(email, otp, password)
                    AppResult.Success(Unit)
                }
            }
            val viewModel = ForgotPasswordViewModel(repository)

            viewModel.effects.test {
                // Step 1: Request Email
                viewModel.onAction(ForgotPasswordAction.EmailChanged("karim@mouza.bd"))
                viewModel.onAction(ForgotPasswordAction.SubmitEmail)
                runCurrent()

                assertThat(viewModel.uiState.value.step).isEqualTo(ForgotPasswordStep.VerifyOtp)
                assertThat(viewModel.uiState.value.resendCooldownSeconds).isEqualTo(60)
                assertThat(awaitItem()).isInstanceOf(ForgotPasswordEffect.ShowMessage::class.java)

                // Step 2: Verify OTP
                viewModel.onAction(ForgotPasswordAction.OtpChanged("654321"))
                viewModel.onAction(ForgotPasswordAction.VerifyOtp)
                runCurrent()

                assertThat(viewModel.uiState.value.step).isEqualTo(ForgotPasswordStep.ResetPassword)

                // Step 3: Mismatched confirm password shows Bengali validation error
                viewModel.onAction(ForgotPasswordAction.NewPasswordChanged("NewPass123!"))
                viewModel.onAction(ForgotPasswordAction.ConfirmPasswordChanged("Mismatch123!"))
                viewModel.onAction(ForgotPasswordAction.ResetPassword)

                assertThat(viewModel.uiState.value.confirmPasswordError).isEqualTo("দুটি পাসওয়ার্ড মিলছে না।")
                assertThat(resetCalledWith).isNull()

                // Step 3: Valid reset
                viewModel.onAction(ForgotPasswordAction.ConfirmPasswordChanged("NewPass123!"))
                viewModel.onAction(ForgotPasswordAction.ResetPassword)
                advanceUntilIdle()

                assertThat(resetCalledWith)
                    .isEqualTo(Triple("karim@mouza.bd", "654321", "NewPass123!"))
                val completed = awaitItem()
                assertThat(completed)
                    .isInstanceOf(ForgotPasswordEffect.PasswordResetCompleted::class.java)
                cancelAndIgnoreRemainingEvents()
            }
        }
}
