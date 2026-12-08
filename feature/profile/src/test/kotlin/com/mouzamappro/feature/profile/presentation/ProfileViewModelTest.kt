package com.mouzamappro.feature.profile.presentation

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.mouzamappro.core.common.AppError
import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.common.toBengaliMessage
import com.mouzamappro.feature.profile.domain.ChangePasswordInput
import com.mouzamappro.feature.profile.domain.ProfileRepository
import com.mouzamappro.feature.profile.domain.UpdateProfileInput
import com.mouzamappro.feature.profile.domain.UserProfile
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `cached profile populates form immediately and background refresh updates state`() =
        runTest(testDispatcher) {
            val cached = sampleProfile(
                name = "করিম উদ্দিন",
                phone = "01711111111",
                district = "ঢাকা",
            )
            val refreshed = sampleProfile(
                name = "করিম আহমেদ",
                phone = "01822222222",
                whatsappNumber = "01822222222",
                district = "গাজীপুর",
                upazila = "টঙ্গী",
                imageUrl = "https://cdn.example.com/avatar.jpg",
            )
            val repository = FakeProfileRepository(initialProfile = cached).apply {
                getProfileResult = AppResult.Success(refreshed)
            }

            val viewModel = ProfileViewModel(repository)

            // Let initial observeSessionProfile + refreshProfile settle
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertThat(repository.getProfileCalls).isEqualTo(1)
            assertThat(state.profile).isEqualTo(refreshed)
            assertThat(state.name).isEqualTo("করিম আহমেদ")
            assertThat(state.phone).isEqualTo("01822222222")
            assertThat(state.whatsappNumber).isEqualTo("01822222222")
            assertThat(state.district).isEqualTo("গাজীপুর")
            assertThat(state.upazila).isEqualTo("টঙ্গী")
            assertThat(state.imageUrl).isEqualTo("https://cdn.example.com/avatar.jpg")
            assertThat(state.isRefreshing).isFalse()
        }

    @Test
    fun `invalid name and BD phone prevent updateProfile API call and set Bengali inline errors`() =
        runTest(testDispatcher) {
            val repository = FakeProfileRepository(initialProfile = sampleProfile())
            val viewModel = ProfileViewModel(repository)
            advanceUntilIdle()

            viewModel.onNameChanged("ক")
            viewModel.onPhoneChanged("12345")
            viewModel.onWhatsappNumberChanged("01100000000")
            viewModel.saveProfile()
            advanceUntilIdle()

            assertThat(repository.updateProfileCalls).isEqualTo(0)
            val errors = viewModel.uiState.value.fieldErrors
            assertThat(errors[ProfileViewModel.FIELD_NAME]).isEqualTo("নাম লিখুন (কমপক্ষে ২ অক্ষর)")
            assertThat(errors[ProfileViewModel.FIELD_PHONE])
                .isEqualTo("সঠিক বাংলাদেশি মোবাইল নম্বর লিখুন (যেমন: 017XXXXXXXX)")
            assertThat(errors[ProfileViewModel.FIELD_WHATSAPP])
                .isEqualTo("সঠিক বাংলাদেশি মোবাইল নম্বর লিখুন (যেমন: 017XXXXXXXX)")
        }

    @Test
    fun `valid updateProfile normalizes Bengali digits, calls repository, and emits snackbar and saved effects`() =
        runTest(testDispatcher) {
            val repository = FakeProfileRepository(initialProfile = sampleProfile())
            val viewModel = ProfileViewModel(repository)
            advanceUntilIdle()

            viewModel.effects.test {
                viewModel.onNameChanged("  নতুন নাম  ")
                viewModel.onPhoneChanged("০১৭১২-৩৪৫৬৭৮")
                viewModel.onWhatsappNumberChanged("০১৮১২-৩৪৫৬৭৮")
                viewModel.onDistrictChanged("রাজশাহী")
                viewModel.onUpazilaChanged("পবা")
                viewModel.saveProfile()
                advanceUntilIdle()

                assertThat(repository.updateProfileCalls).isEqualTo(1)
                assertThat(repository.lastUpdateInput).isEqualTo(
                    UpdateProfileInput(
                        name = "নতুন নাম",
                        phone = "01712345678",
                        whatsappNumber = "01812345678",
                        district = "রাজশাহী",
                        upazila = "পবা",
                        imageUrl = "",
                    ),
                )

                val snackbar = awaitItem() as ProfileEffect.ShowSnackbar
                assertThat(snackbar.isError).isFalse()
                assertThat(snackbar.messageBn).contains("হালনাগাদ")

                assertThat(awaitItem()).isEqualTo(ProfileEffect.ProfileSaved)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `uploadProfileImage updates imageUrl and emits success snackbar`() =
        runTest(testDispatcher) {
            val initial = sampleProfile(imageUrl = null)
            val updated = initial.copy(imageUrl = "https://cdn.example.com/new-avatar.jpg")
            val repository = FakeProfileRepository(initialProfile = initial).apply {
                uploadImageResult = AppResult.Success(updated)
            }
            val viewModel = ProfileViewModel(repository)
            advanceUntilIdle()

            viewModel.effects.test {
                viewModel.uploadProfileImage(
                    bytes = byteArrayOf(1, 2, 3),
                    mimeType = "image/jpeg",
                    fileName = "avatar.jpg",
                )
                advanceUntilIdle()

                assertThat(repository.uploadImageCalls).isEqualTo(1)
                assertThat(viewModel.uiState.value.imageUrl)
                    .isEqualTo("https://cdn.example.com/new-avatar.jpg")
                assertThat(viewModel.uiState.value.profile?.imageUrl)
                    .isEqualTo("https://cdn.example.com/new-avatar.jpg")

                val snackbar = awaitItem() as ProfileEffect.ShowSnackbar
                assertThat(snackbar.isError).isFalse()
                assertThat(snackbar.messageBn).contains("পরিবর্তন হয়েছে")
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `short password and mismatch prevent changePassword API call and set Bengali inline errors`() =
        runTest(testDispatcher) {
            val repository = FakeProfileRepository(initialProfile = sampleProfile())
            val viewModel = ProfileViewModel(repository)
            advanceUntilIdle()

            viewModel.openChangePasswordSheet()
            viewModel.onOldPasswordChanged("oldpass123")
            viewModel.onNewPasswordChanged("12345")
            viewModel.onConfirmPasswordChanged("different")
            viewModel.submitChangePassword()
            advanceUntilIdle()

            assertThat(repository.changePasswordCalls).isEqualTo(0)
            val state = viewModel.uiState.value
            assertThat(state.isChangePasswordSheetOpen).isTrue()
            assertThat(state.passwordFieldErrors[ProfileViewModel.FIELD_NEW_PASSWORD])
                .isEqualTo("নতুন পাসওয়ার্ড কমপক্ষে ৮ অক্ষরের হতে হবে")
            assertThat(state.passwordFieldErrors[ProfileViewModel.FIELD_CONFIRM_PASSWORD])
                .isEqualTo("পাসওয়ার্ড দুটি মিলছে না")
        }

    @Test
    fun `valid changePassword calls repository, closes sheet, clears inputs, and emits success snackbar`() =
        runTest(testDispatcher) {
            val repository = FakeProfileRepository(initialProfile = sampleProfile())
            val viewModel = ProfileViewModel(repository)
            advanceUntilIdle()

            viewModel.effects.test {
                viewModel.openChangePasswordSheet()
                viewModel.onOldPasswordChanged("oldPass123")
                viewModel.onNewPasswordChanged("newPass123")
                viewModel.onConfirmPasswordChanged("newPass123")
                viewModel.submitChangePassword()
                advanceUntilIdle()

                assertThat(repository.changePasswordCalls).isEqualTo(1)
                assertThat(repository.lastChangePasswordInput).isEqualTo(
                    ChangePasswordInput(
                        oldPassword = "oldPass123",
                        newPassword = "newPass123",
                        confirmPassword = "newPass123",
                    ),
                )

                val state = viewModel.uiState.value
                assertThat(state.isChangePasswordSheetOpen).isFalse()
                assertThat(state.oldPassword).isEmpty()
                assertThat(state.newPassword).isEmpty()
                assertThat(state.confirmPassword).isEmpty()
                assertThat(state.passwordFieldErrors).isEmpty()

                val snackbar = awaitItem() as ProfileEffect.ShowSnackbar
                assertThat(snackbar.isError).isFalse()
                assertThat(snackbar.messageBn).isEqualTo("পাসওয়ার্ড সফলভাবে পরিবর্তন হয়েছে")
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `offline AppError maps to Bengali error snackbar across update, upload, and changePassword`() =
        runTest(testDispatcher) {
            val offlineError = AppError.NetworkError()
            val expectedMessage = offlineError.toBengaliMessage()
            val repository = FakeProfileRepository(initialProfile = sampleProfile()).apply {
                getProfileResult = AppResult.Error(offlineError)
                updateProfileResult = AppResult.Error(offlineError)
                uploadImageResult = AppResult.Error(offlineError)
                changePasswordResult = AppResult.Error(offlineError)
            }
            val viewModel = ProfileViewModel(repository)
            advanceUntilIdle()

            viewModel.effects.test {
                viewModel.saveProfile()
                advanceUntilIdle()
                val updateSnackbar = awaitItem() as ProfileEffect.ShowSnackbar
                assertThat(updateSnackbar.isError).isTrue()
                assertThat(updateSnackbar.messageBn).isEqualTo(expectedMessage)

                viewModel.uploadProfileImage(
                    bytes = byteArrayOf(1, 2, 3),
                    mimeType = "image/jpeg",
                    fileName = "avatar.jpg",
                )
                advanceUntilIdle()
                val uploadSnackbar = awaitItem() as ProfileEffect.ShowSnackbar
                assertThat(uploadSnackbar.isError).isTrue()
                assertThat(uploadSnackbar.messageBn).isEqualTo(expectedMessage)

                viewModel.openChangePasswordSheet()
                viewModel.onNewPasswordChanged("newPass123")
                viewModel.onConfirmPasswordChanged("newPass123")
                viewModel.submitChangePassword()
                advanceUntilIdle()
                val passwordSnackbar = awaitItem() as ProfileEffect.ShowSnackbar
                assertThat(passwordSnackbar.isError).isTrue()
                assertThat(passwordSnackbar.messageBn).isEqualTo(expectedMessage)
                assertThat(viewModel.uiState.value.passwordBannerError).isEqualTo(expectedMessage)

                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `uploadProfileImage is ignored while saveProfile is busy`() =
        runTest(testDispatcher) {
            val saveGate = CompletableDeferred<Unit>()
            val baseRepo = FakeProfileRepository(initialProfile = sampleProfile())
            val viewModel = ProfileViewModel(
                object : ProfileRepository by baseRepo {
                    override suspend fun updateProfile(input: UpdateProfileInput): AppResult<UserProfile> {
                        saveGate.await()
                        return baseRepo.updateProfile(input)
                    }
                },
            )
            advanceUntilIdle()

            viewModel.saveProfile()
            runCurrent()
            assertThat(viewModel.uiState.value.isSavingProfile).isTrue()
            assertThat(viewModel.uiState.value.isBusy).isTrue()

            viewModel.uploadProfileImage(
                bytes = byteArrayOf(1, 2, 3),
                mimeType = "image/jpeg",
                fileName = "avatar.jpg",
            )
            runCurrent()

            assertThat(baseRepo.uploadImageCalls).isEqualTo(0)

            saveGate.complete(Unit)
            advanceUntilIdle()
        }

    private fun sampleProfile(
        id: String = "user-1",
        name: String = "আব্দুল করিম",
        email: String = "karim@example.com",
        phone: String? = "01711111111",
        whatsappNumber: String? = null,
        district: String? = "ঢাকা",
        upazila: String? = "সাভার",
        imageUrl: String? = null,
    ): UserProfile = UserProfile(
        id = id,
        name = name,
        email = email,
        role = "SURVEYOR",
        phone = phone,
        whatsappNumber = whatsappNumber,
        district = district,
        upazila = upazila,
        imageUrl = imageUrl,
        isSubscribed = true,
        emailVerified = true,
    )

    private class FakeProfileRepository(
        initialProfile: UserProfile?,
    ) : ProfileRepository {
        private val profileFlow = MutableStateFlow(initialProfile)

        var getProfileCalls = 0
        var updateProfileCalls = 0
        var uploadImageCalls = 0
        var changePasswordCalls = 0
        var lastUpdateInput: UpdateProfileInput? = null
        var lastChangePasswordInput: ChangePasswordInput? = null

        var getProfileResult: AppResult<UserProfile> = if (initialProfile != null) {
            AppResult.Success(initialProfile)
        } else {
            AppResult.Error(AppError.NotFound())
        }
        var updateProfileResult: AppResult<UserProfile>? = null
        var uploadImageResult: AppResult<UserProfile>? = null
        var changePasswordResult: AppResult<String> =
            AppResult.Success("পাসওয়ার্ড সফলভাবে পরিবর্তন হয়েছে")

        override fun observeSessionProfile(): Flow<UserProfile?> = profileFlow

        override suspend fun getProfile(): AppResult<UserProfile> {
            getProfileCalls++
            if (getProfileResult is AppResult.Success) {
                profileFlow.value = (getProfileResult as AppResult.Success).data
            }
            return getProfileResult
        }

        override suspend fun updateProfile(input: UpdateProfileInput): AppResult<UserProfile> {
            updateProfileCalls++
            lastUpdateInput = input
            val override = updateProfileResult
            if (override != null) {
                if (override is AppResult.Success) {
                    profileFlow.value = override.data
                }
                return override
            }
            val current = profileFlow.value ?: return AppResult.Error(AppError.NotFound())
            val updated = current.copy(
                name = input.name ?: current.name,
                phone = input.phone ?: current.phone,
                whatsappNumber = input.whatsappNumber ?: current.whatsappNumber,
                district = input.district ?: current.district,
                upazila = input.upazila ?: current.upazila,
                imageUrl = input.imageUrl ?: current.imageUrl,
            )
            profileFlow.value = updated
            return AppResult.Success(updated)
        }

        override suspend fun uploadProfileImage(
            bytes: ByteArray,
            mimeType: String,
            fileName: String,
        ): AppResult<UserProfile> {
            uploadImageCalls++
            val override = uploadImageResult
            if (override != null) {
                if (override is AppResult.Success) {
                    profileFlow.value = override.data
                }
                return override
            }
            val current = profileFlow.value ?: return AppResult.Error(AppError.NotFound())
            val updated = current.copy(imageUrl = "https://cdn.example.com/$fileName")
            profileFlow.value = updated
            return AppResult.Success(updated)
        }

        override suspend fun changePassword(input: ChangePasswordInput): AppResult<String> {
            changePasswordCalls++
            lastChangePasswordInput = input
            return changePasswordResult
        }
    }
}
