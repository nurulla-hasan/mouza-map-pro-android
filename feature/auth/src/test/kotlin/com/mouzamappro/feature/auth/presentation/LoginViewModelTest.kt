package com.mouzamappro.feature.auth.presentation

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.mouzamappro.core.common.AppError
import com.mouzamappro.core.common.AppResult
import com.mouzamappro.feature.auth.data.GoogleAuthCallbackCoordinator
import com.mouzamappro.feature.auth.data.GooglePkceHelper
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `submit with blank or invalid fields sets Bengali errors without calling repository`() =
        runTest(mainDispatcherRule.testDispatcher) {
            var loginCalled = false
            val repository = FakeAuthRepository().apply {
                loginHandler = { _, _ ->
                    loginCalled = true
                    AppResult.Success(FakeAuthRepository.sampleUser())
                }
            }
            val viewModel = createViewModel(repository = repository)

            viewModel.onAction(LoginAction.EmailChanged("invalid-email"))
            viewModel.onAction(LoginAction.PasswordChanged(""))
            viewModel.onAction(LoginAction.Submit)

            val state = viewModel.uiState.value
            assertThat(loginCalled).isFalse()
            assertThat(state.emailError).isEqualTo("সঠিক ইমেইল ঠিকানা লিখুন।")
            assertThat(state.passwordError).isEqualTo("অনুগ্রহ করে পাসওয়ার্ড লিখুন।")
        }

    @Test
    fun `submit shows loading state and emits NavigateAuthenticated on success`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val gate = CompletableDeferred<Unit>()
            val repository = FakeAuthRepository().apply {
                loginHandler = { email, _ ->
                    gate.await()
                    AppResult.Success(FakeAuthRepository.sampleUser(email = email))
                }
            }
            val viewModel = createViewModel(repository = repository)

            viewModel.effects.test {
                viewModel.onAction(LoginAction.EmailChanged("surveyor@mouza.bd"))
                viewModel.onAction(LoginAction.PasswordChanged("Secret123!"))
                viewModel.onAction(LoginAction.Submit)

                runCurrent()
                assertThat(viewModel.uiState.value.isSubmitting).isTrue()

                gate.complete(Unit)
                advanceUntilIdle()

                assertThat(viewModel.uiState.value.isSubmitting).isFalse()
                val effect = awaitItem()
                assertThat(effect).isInstanceOf(LoginEffect.NavigateAuthenticated::class.java)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `submit maps Unauthorized to Bengali error message`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val repository = FakeAuthRepository().apply {
                loginHandler = { _, _ ->
                    AppResult.Error(AppError.Unauthorized("Invalid credentials"))
                }
            }
            val viewModel = createViewModel(repository = repository)

            viewModel.onAction(LoginAction.EmailChanged("surveyor@mouza.bd"))
            viewModel.onAction(LoginAction.PasswordChanged("WrongPass1"))
            viewModel.onAction(LoginAction.Submit)
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertThat(state.isSubmitting).isFalse()
            assertThat(state.generalError)
                .isEqualTo("ইমেইল বা পাসওয়ার্ড সঠিক নয়। অনুগ্রহ করে আবার চেষ্টা করুন।")
        }

    @Test
    fun `google pkce flow launches custom tab url and exchanges callback code with stored verifier`() =
        runTest(mainDispatcherRule.testDispatcher) {
            var exchangedCode: String? = null
            var exchangedVerifier: String? = null
            val repository = FakeAuthRepository().apply {
                googleExchangeHandler = { code, verifier ->
                    exchangedCode = code
                    exchangedVerifier = verifier
                    AppResult.Success(FakeAuthRepository.sampleUser(email = "google@mouza.bd"))
                }
            }
            val coordinator = GoogleAuthCallbackCoordinator()
            val viewModel = createViewModel(
                repository = repository,
                coordinator = coordinator,
            )

            viewModel.effects.test {
                viewModel.onAction(LoginAction.StartGoogleLogin)
                runCurrent()

                val launchEffect = awaitItem() as LoginEffect.LaunchGoogleAuth
                assertThat(launchEffect.url)
                    .startsWith("https://api.mouzamap.pro/api/v1/auth/google?client=mobile&codeChallenge=")
                assertThat(viewModel.uiState.value.isGoogleLoading).isTrue()

                val verifierFromCoordinator = coordinator.consumePendingCodeVerifier()
                assertThat(verifierFromCoordinator).isNotNull() // SavedStateHandle holds fallback verifier too

                coordinator.dispatchCallback(code = "auth-code-99", error = null)
                advanceUntilIdle()

                val authEffect = awaitItem()
                assertThat(authEffect).isInstanceOf(LoginEffect.NavigateAuthenticated::class.java)
                assertThat(exchangedCode).isEqualTo("auth-code-99")
                assertThat(exchangedVerifier).isNotNull()
                assertThat(launchEffect.url)
                    .endsWith(GooglePkceHelper.sha256HexLowercase(exchangedVerifier!!))
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `google error callback clears loading and shows Bengali error`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val coordinator = GoogleAuthCallbackCoordinator()
            val viewModel = createViewModel(coordinator = coordinator)

            viewModel.onAction(LoginAction.StartGoogleLogin)
            runCurrent()

            coordinator.dispatchCallback(code = null, error = "google_auth_failed")
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertThat(state.isGoogleLoading).isFalse()
            assertThat(state.generalError)
                .isEqualTo("গুগল সাইন-ইন সম্পন্ন করা যায়নি। অনুগ্রহ করে আবার চেষ্টা করুন।")
        }

    private fun createViewModel(
        repository: FakeAuthRepository = FakeAuthRepository(),
        coordinator: GoogleAuthCallbackCoordinator = GoogleAuthCallbackCoordinator(),
        savedStateHandle: SavedStateHandle = SavedStateHandle(),
    ): LoginViewModel = LoginViewModel(
        authRepository = repository,
        googleAuthCallbackCoordinator = coordinator,
        apiBaseUrl = "https://api.mouzamap.pro/api/v1",
        savedStateHandle = savedStateHandle,
    )
}
