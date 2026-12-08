package com.mouzamappro.feature.surveyor.presentation

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.mouzamappro.core.common.AppError
import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.common.toBengaliMessage
import com.mouzamappro.feature.surveyor.domain.DistrictOption
import com.mouzamappro.feature.surveyor.domain.ServiceCategory
import com.mouzamappro.feature.surveyor.domain.SurveyorApplication
import com.mouzamappro.feature.surveyor.domain.SurveyorServiceArea
import com.mouzamappro.feature.surveyor.domain.SurveyorServiceItem
import com.mouzamappro.feature.surveyor.domain.SurveyorServicePricingInput
import com.mouzamappro.feature.surveyor.domain.SurveyorVerificationStatus
import com.mouzamappro.feature.surveyor.domain.UploadedCertificate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SurveyorOnboardingViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: FakeSurveyorRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = FakeSurveyorRepository().apply {
            refreshDistrictsResult = AppResult.Success(
                listOf(
                    DistrictOption(
                        id = "dist-dhaka",
                        name = "ঢাকা",
                        slug = "dhaka",
                        upazilas = listOf("সাভার", "ধামরাই"),
                    ),
                ),
            )
            refreshServicesResult = AppResult.Success(
                listOf(
                    ServiceCategory(
                        id = "srv-1",
                        name = "ডিজিটাল সার্ভে",
                        slug = "digital-survey",
                        description = "ডিজিটাল যন্ত্রে জমি পরিমাপ",
                        sortOrder = 1,
                    ),
                    ServiceCategory(
                        id = "srv-2",
                        name = "সীমানা নির্ধারণ",
                        slug = "boundary-demarcation",
                        description = "দাগ-খতিয়ান মিলিয়ে সীমানা পিলার",
                        sortOrder = 2,
                    ),
                ),
            )
        }
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `application validation errors block submit and populate Bengali field errors`() = runTest(testDispatcher) {
        val viewModel = SurveyorOnboardingViewModel(repository)
        advanceUntilIdle()

        viewModel.onHeadlineChanged("কখ")
        viewModel.onExperienceYearsChanged("৯০")
        viewModel.submitApplication()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertThat(repository.appliedProfiles).isEmpty()
        assertThat(state.isSubmitting).isFalse()
        assertThat(state.fieldErrors["headline"]).isEqualTo("পেশাগত শিরোনাম লিখুন (কমপক্ষে ৩ অক্ষর)")
        assertThat(state.fieldErrors["experienceYears"]).isEqualTo("অভিজ্ঞতা ০ থেকে ৮০ বছরের মধ্যে হতে হবে")
        assertThat(state.fieldErrors["serviceAreas"]).isEqualTo("কমপক্ষে একটি সেবার জেলা নির্বাচন করুন")
        assertThat(state.fieldErrors["services"]).isEqualTo("কমপক্ষে একটি সেবা ও সঠিক ফি নির্ধারণ করুন")
        assertThat(state.bannerErrorBn).isNotNull()
    }

    @Test
    fun `certificate upload rejects empty, invalid mime, and oversized payloads locally`() = runTest(testDispatcher) {
        val viewModel = SurveyorOnboardingViewModel(repository)
        advanceUntilIdle()

        viewModel.effects.test {
            viewModel.uploadCertificate(
                bytes = ByteArray(0),
                mimeType = "application/pdf",
                fileName = "empty.pdf",
            )
            advanceUntilIdle()
            val emptyEffect = awaitItem() as SurveyorOnboardingEffect.ShowSnackbar
            assertThat(emptyEffect.isError).isTrue()
            assertThat(viewModel.uiState.value.certificateErrorBn)
                .isEqualTo("অনুগ্রহ করে একটি বৈধ সার্টিফিকেট ফাইল নির্বাচন করুন")

            viewModel.uploadCertificate(
                bytes = "hello".encodeToByteArray(),
                mimeType = "text/plain",
                fileName = "notes.txt",
            )
            advanceUntilIdle()
            val mimeEffect = awaitItem() as SurveyorOnboardingEffect.ShowSnackbar
            assertThat(mimeEffect.isError).isTrue()
            assertThat(viewModel.uiState.value.certificateErrorBn)
                .isEqualTo("শুধুমাত্র PDF অথবা ছবি (JPG, PNG, WebP) ফাইল গ্রহণযোগ্য।")

            viewModel.uploadCertificate(
                bytes = ByteArray(MAX_CERTIFICATE_BYTES + 1),
                mimeType = "application/pdf",
                fileName = "large.pdf",
            )
            advanceUntilIdle()
            val sizeEffect = awaitItem() as SurveyorOnboardingEffect.ShowSnackbar
            assertThat(sizeEffect.isError).isTrue()
            assertThat(viewModel.uiState.value.certificateErrorBn)
                .isEqualTo("সার্টিফিকেটের আকার সর্বোচ্চ ৫ মেগাবাইট হতে পারবে।")

            cancelAndIgnoreRemainingEvents()
        }

        assertThat(repository.uploadedCertificates).isEmpty()
    }

    @Test
    fun `certificate upload and delete update state and invoke repository`() = runTest(testDispatcher) {
        repository.uploadCertificateResult = AppResult.Success(
            UploadedCertificate(
                url = "https://cdn.example.com/certs/license.pdf",
                publicId = "certs/license-1",
            ),
        )
        repository.deleteCertificateResult = AppResult.Success(Unit)

        val viewModel = SurveyorOnboardingViewModel(repository)
        advanceUntilIdle()

        viewModel.effects.test {
            viewModel.uploadCertificate(
                bytes = "%PDF-1.4".encodeToByteArray(),
                mimeType = "application/pdf",
                fileName = "license.pdf",
            )
            advanceUntilIdle()

            val uploadSnackbar = awaitItem() as SurveyorOnboardingEffect.ShowSnackbar
            assertThat(uploadSnackbar.isError).isFalse()
            assertThat(uploadSnackbar.messageBn).isEqualTo("সার্টিফিকেট সফলভাবে আপলোড হয়েছে")
            assertThat(viewModel.uiState.value.certificateUrl)
                .isEqualTo("https://cdn.example.com/certs/license.pdf")
            assertThat(viewModel.uiState.value.certificatePublicId).isEqualTo("certs/license-1")
            assertThat(viewModel.uiState.value.certificateFileName).isEqualTo("license.pdf")

            viewModel.deleteCertificate()
            advanceUntilIdle()

            val deleteSnackbar = awaitItem() as SurveyorOnboardingEffect.ShowSnackbar
            assertThat(deleteSnackbar.isError).isFalse()
            assertThat(deleteSnackbar.messageBn).isEqualTo("সার্টিফিকেট মুছে ফেলা হয়েছে")
            assertThat(repository.deletedCertificatePublicIds).containsExactly("certs/license-1")
            assertThat(viewModel.uiState.value.certificateUrl).isNull()
            assertThat(viewModel.uiState.value.certificatePublicId).isNull()
            assertThat(viewModel.uiState.value.certificateFileName).isNull()

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `successful application parses Bengali digits, submits payload, and emits effects`() = runTest(testDispatcher) {
        val submittedApp = sampleApplication(status = SurveyorVerificationStatus.PENDING)
        repository.applyAsSurveyorResult = AppResult.Success(submittedApp)

        val viewModel = SurveyorOnboardingViewModel(repository)
        advanceUntilIdle()

        viewModel.effects.test {
            viewModel.onHeadlineChanged("লাইসেন্সপ্রাপ্ত সার্ভেয়ার")
            viewModel.onBioChanged("ডিজিটাল সার্ভে ও মৌজা ম্যাপ বিশ্লেষণে দক্ষ।")
            viewModel.onExperienceYearsChanged("১২")
            viewModel.addOrUpdateServiceArea("ঢাকা", listOf("সাভার", "ধামরাই"))
            viewModel.toggleService("srv-1")
            viewModel.onServicePriceChanged("srv-1", "২৫০০")
            viewModel.submitApplication()
            advanceUntilIdle()

            assertThat(awaitItem()).isEqualTo(SurveyorOnboardingEffect.ApplicationSubmitted)
            val snackbar = awaitItem() as SurveyorOnboardingEffect.ShowSnackbar
            assertThat(snackbar.isError).isFalse()
            assertThat(snackbar.messageBn).isEqualTo("সার্ভেয়ার আবেদন সফলভাবে জমা হয়েছে")
            cancelAndIgnoreRemainingEvents()
        }

        assertThat(repository.appliedProfiles).hasSize(1)
        val sent = repository.appliedProfiles.single()
        assertThat(sent.headline).isEqualTo("লাইসেন্সপ্রাপ্ত সার্ভেয়ার")
        assertThat(sent.experienceYears).isEqualTo(12)
        assertThat(sent.serviceAreas).containsExactly(
            SurveyorServiceArea(district = "ঢাকা", upazilas = listOf("সাভার", "ধামরাই")),
        )
        assertThat(sent.services).containsExactly(
            SurveyorServicePricingInput(serviceId = "srv-1", startingPrice = 2500.0),
        )

        val state = viewModel.uiState.value
        assertThat(state.isSubmitting).isFalse()
        assertThat(state.hasSubmittedSuccessfully).isTrue()
        assertThat(state.existingApplication).isEqualTo(submittedApp)
    }

    @Test
    fun `loadMyProfile populates PENDING, APPROVED, and REJECTED states accurately`() = runTest(testDispatcher) {
        val pendingApp = sampleApplication(status = SurveyorVerificationStatus.PENDING)
        repository.mySurveyorProfileResult = AppResult.Success(pendingApp)

        val viewModel = SurveyorOnboardingViewModel(repository)
        viewModel.loadMyProfile()
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.existingApplication?.status)
            .isEqualTo(SurveyorVerificationStatus.PENDING)
        assertThat(viewModel.uiState.value.headline).isEqualTo(pendingApp.headline)
        assertThat(viewModel.uiState.value.experienceYearsText).isEqualTo("8")
        assertThat(viewModel.uiState.value.selectedServices["srv-1"]).isEqualTo("2000")

        val approvedApp = pendingApp.copy(
            status = SurveyorVerificationStatus.APPROVED,
            isVerified = true,
            rating = 4.8,
            totalReviews = 15,
        )
        repository.mySurveyorProfileResult = AppResult.Success(approvedApp)
        viewModel.loadMyProfile(forceReload = true)
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.existingApplication?.status)
            .isEqualTo(SurveyorVerificationStatus.APPROVED)
        assertThat(viewModel.uiState.value.existingApplication?.isVerified).isTrue()

        val rejectedApp = pendingApp.copy(
            status = SurveyorVerificationStatus.REJECTED,
            isVerified = false,
            adminNote = "সনদপত্রের ছবি অস্পষ্ট",
        )
        repository.mySurveyorProfileResult = AppResult.Success(rejectedApp)
        viewModel.loadMyProfile(forceReload = true)
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.existingApplication?.status)
            .isEqualTo(SurveyorVerificationStatus.REJECTED)
        assertThat(viewModel.uiState.value.existingApplication?.adminNote)
            .isEqualTo("সনদপত্রের ছবি অস্পষ্ট")
    }

    @Test
    fun `profile update validates with update rules and handles success and failure`() = runTest(testDispatcher) {
        val existing = sampleApplication(status = SurveyorVerificationStatus.APPROVED)
        val updated = existing.copy(headline = "কখ", experienceYears = 10)
        repository.mySurveyorProfileResult = AppResult.Success(existing)
        repository.updateMySurveyorProfileResult = AppResult.Success(updated)

        val viewModel = SurveyorOnboardingViewModel(repository)
        viewModel.loadMyProfile()
        advanceUntilIdle()

        viewModel.effects.test {
            // 2-character headline is allowed in update mode (isUpdate = true)
            viewModel.onHeadlineChanged("কখ")
            viewModel.onExperienceYearsChanged("১০")
            viewModel.submitProfileUpdate()
            advanceUntilIdle()

            assertThat(awaitItem()).isEqualTo(SurveyorOnboardingEffect.ProfileUpdated)
            val successSnackbar = awaitItem() as SurveyorOnboardingEffect.ShowSnackbar
            assertThat(successSnackbar.isError).isFalse()
            assertThat(successSnackbar.messageBn).isEqualTo("সার্ভেয়ার প্রোফাইল সফলভাবে আপডেট হয়েছে")

            repository.updateMySurveyorProfileResult = AppResult.Error(
                AppError.ValidationError(
                    fieldErrors = mapOf("headline" to "শিরোনাম অনুপযুক্ত"),
                    serverMessage = "প্রোফাইল আপডেট ব্যর্থ হয়েছে",
                ),
            )
            viewModel.submitProfileUpdate()
            advanceUntilIdle()

            val errorSnackbar = awaitItem() as SurveyorOnboardingEffect.ShowSnackbar
            assertThat(errorSnackbar.isError).isTrue()
            assertThat(errorSnackbar.messageBn).isEqualTo("প্রোফাইল আপডেট ব্যর্থ হয়েছে")
            assertThat(viewModel.uiState.value.fieldErrors["headline"]).isEqualTo("শিরোনাম অনুপযুক্ত")
            assertThat(viewModel.uiState.value.bannerErrorBn).isEqualTo("প্রোফাইল আপডেট ব্যর্থ হয়েছে")

            cancelAndIgnoreRemainingEvents()
        }

        assertThat(repository.updatedProfiles).hasSize(2)
        assertThat(repository.updatedProfiles.first().experienceYears).isEqualTo(10)
    }

    @Test
    fun `metadata failure surfaces error and retry clears it`() = runTest(testDispatcher) {
        val networkError = AppError.NetworkError("offline")
        val expectedDistricts = (repository.refreshDistrictsResult as AppResult.Success).data
        val expectedServices = (repository.refreshServicesResult as AppResult.Success).data
        repository.refreshDistrictsResult = AppResult.Error(networkError)
        repository.refreshServicesResult = AppResult.Error(networkError)

        val viewModel = SurveyorOnboardingViewModel(repository)
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.isLoadingMetadata).isFalse()
        assertThat(viewModel.uiState.value.metadataErrorBn).isEqualTo(networkError.toBengaliMessage())
        assertThat(viewModel.uiState.value.districts).isEmpty()
        assertThat(viewModel.uiState.value.services).isEmpty()

        repository.refreshDistrictsResult = AppResult.Success(expectedDistricts)
        repository.refreshServicesResult = AppResult.Success(expectedServices)
        viewModel.refreshMetadata()
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.isLoadingMetadata).isFalse()
        assertThat(viewModel.uiState.value.metadataErrorBn).isNull()
        assertThat(viewModel.uiState.value.districts).isEqualTo(expectedDistricts)
        assertThat(viewModel.uiState.value.services).isEqualTo(expectedServices)
    }

    private fun sampleApplication(status: SurveyorVerificationStatus) = SurveyorApplication(
        id = "sp-1",
        userId = "u-1",
        slug = "rafiqul-islam",
        status = status,
        isVerified = status == SurveyorVerificationStatus.APPROVED,
        headline = "দক্ষ সার্ভেয়ার",
        bio = "অভিজ্ঞ সার্ভেয়ার",
        experienceYears = 8,
        certificateUrl = "https://cdn.example.com/certs/cert.pdf",
        serviceAreas = listOf(SurveyorServiceArea(district = "ঢাকা", upazilas = listOf("সাভার"))),
        services = listOf(
            SurveyorServiceItem(
                id = "ss-1",
                serviceId = "srv-1",
                serviceName = "ডিজিটাল সার্ভে",
                serviceSlug = "digital-survey",
                startingPrice = 2000.0,
            ),
        ),
    )
}
