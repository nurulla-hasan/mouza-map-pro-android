package com.mouzamappro.feature.auth.presentation

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.mouzamappro.core.common.AppResult
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class VerifyOtpViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `initialize starts 60s countdown timer and enables resend at zero`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = VerifyOtpViewModel(FakeAuthRepository())

            viewModel.onAction(VerifyOtpAction.Initialize("rahim@mouza.bd"))
            runCurrent()

            assertThat(viewModel.uiState.value.email).isEqualTo("rahim@mouza.bd")
            assertThat(viewModel.uiState.value.resendCooldownSeconds).isEqualTo(60)
            assertThat(viewModel.uiState.value.canResend).isFalse()

            advanceTimeBy(10_000L)
            runCurrent()
            assertThat(viewModel.uiState.value.resendCooldownSeconds).isEqualTo(50)

            advanceUntilIdle()
            assertThat(viewModel.uiState.value.resendCooldownSeconds).isEqualTo(0)
            assertThat(viewModel.uiState.value.canResend).isTrue()
        }

    @Test
    fun `submit validates 6-digit OTP and verifies email on valid input`() =
        runTest(mainDispatcherRule.testDispatcher) {
            var verifiedOtp: String? = null
            val repository = FakeAuthRepository().apply {
                verifyEmailHandler = { email, otp ->
                    verifiedOtp = otp
                    AppResult.Success(FakeAuthRepository.sampleUser(email = email))
                }
            }
            val viewModel = VerifyOtpViewModel(repository)

            viewModel.onAction(VerifyOtpAction.Initialize("rahim@mouza.bd"))
            viewModel.onAction(VerifyOtpAction.OtpChanged("123"))
            viewModel.onAction(VerifyOtpAction.Submit)

            assertThat(viewModel.uiState.value.otpError).isEqualTo("সম্পূর্ণ ৬ সংখ্যার ওটিপি কোড লিখুন।")
            assertThat(verifiedOtp).isNull()

            viewModel.effects.test {
                viewModel.onAction(VerifyOtpAction.OtpChanged("১২৩৪৫৬"))
                viewModel.onAction(VerifyOtpAction.Submit)
                runCurrent()

                assertThat(verifiedOtp).isEqualTo("123456")
                val effect = awaitItem()
                assertThat(effect).isInstanceOf(VerifyOtpEffect.NavigateAuthenticated::class.java)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `resendOtp restarts 60s countdown timer after cooldown expires`() =
        runTest(mainDispatcherRule.testDispatcher) {
            var resendCalls = 0
            val repository = FakeAuthRepository().apply {
                resendOtpHandler = {
                    resendCalls++
                    AppResult.Success(Unit)
                }
            }
            val viewModel = VerifyOtpViewModel(repository)

            viewModel.onAction(VerifyOtpAction.Initialize("rahim@mouza.bd"))
            advanceUntilIdle()
            assertThat(viewModel.uiState.value.canResend).isTrue()

            viewModel.onAction(VerifyOtpAction.ResendOtp)
            runCurrent()

            assertThat(resendCalls).isEqualTo(1)
            assertThat(viewModel.uiState.value.resendCooldownSeconds).isEqualTo(60)
            assertThat(viewModel.uiState.value.canResend).isFalse()

            advanceUntilIdle()
        }
}
