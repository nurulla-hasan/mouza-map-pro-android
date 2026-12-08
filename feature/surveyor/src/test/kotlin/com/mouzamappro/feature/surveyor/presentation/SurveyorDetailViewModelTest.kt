package com.mouzamappro.feature.surveyor.presentation

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.mouzamappro.core.common.AppError
import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.common.toBengaliMessage
import com.mouzamappro.feature.surveyor.domain.PublicSurveyor
import com.mouzamappro.feature.surveyor.domain.SurveyorReview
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
class SurveyorDetailViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: FakeSurveyorRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = FakeSurveyorRepository()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadSurveyor populates detail by slug`() = runTest(testDispatcher) {
        val surveyor = sampleSurveyor()
        repository.detailResultsBySlug["rafiqul-islam"] = AppResult.Success(surveyor)

        val viewModel = SurveyorDetailViewModel(repository)
        viewModel.loadSurveyor("rafiqul-islam")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertThat(state.isLoading).isFalse()
        assertThat(state.surveyor).isEqualTo(surveyor)
        assertThat(state.errorMessageBn).isNull()
        assertThat(repository.requestedDetailSlugs).containsExactly("rafiqul-islam")
    }

    @Test
    fun `invalid review is blocked locally without calling repository`() = runTest(testDispatcher) {
        val surveyor = sampleSurveyor()
        repository.detailResultsBySlug["rafiqul-islam"] = AppResult.Success(surveyor)

        val viewModel = SurveyorDetailViewModel(repository)
        viewModel.loadSurveyor("rafiqul-islam")
        advanceUntilIdle()

        viewModel.openWriteReviewSheet()
        viewModel.onReviewRatingChanged(0)
        viewModel.onReviewCommentChanged("ab")
        viewModel.submitReview()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertThat(repository.submittedReviews).isEmpty()
        assertThat(state.isWriteReviewSheetOpen).isTrue()
        assertThat(state.reviewFieldErrors["rating"]).isEqualTo("১ থেকে ৫ এর মধ্যে রেটিং দিন")
        assertThat(state.reviewFieldErrors["comment"]).isEqualTo("মন্তব্য কমপক্ষে ৩ অক্ষরের হতে হবে")
    }

    @Test
    fun `valid review submits, emits snackbar and ReviewSubmitted, and refreshes detail`() = runTest(testDispatcher) {
        val initialSurveyor = sampleSurveyor()
        val submittedReview = SurveyorReview(
            id = "rev-1",
            surveyorProfileId = initialSurveyor.id,
            reviewerName = "কামরুল হাসান",
            serviceName = "জমি পরিমাপ",
            rating = 5,
            comment = "খুবই নিখুঁত ও সময়মতো কাজ করেছেন।",
        )
        val refreshedSurveyor = initialSurveyor.copy(
            totalReviews = 1,
            reviews = listOf(submittedReview),
        )
        repository.detailResultsBySlug["rafiqul-islam"] = AppResult.Success(initialSurveyor)
        repository.submitReviewResult = AppResult.Success(submittedReview)

        val viewModel = SurveyorDetailViewModel(repository)
        viewModel.loadSurveyor("rafiqul-islam")
        advanceUntilIdle()

        repository.detailResultsBySlug["rafiqul-islam"] = AppResult.Success(refreshedSurveyor)

        viewModel.effects.test {
            viewModel.openWriteReviewSheet()
            viewModel.onReviewRatingChanged(5)
            viewModel.onReviewServiceNameChanged("জমি পরিমাপ")
            viewModel.onReviewCommentChanged("খুবই নিখুঁত ও সময়মতো কাজ করেছেন।")
            viewModel.submitReview()
            advanceUntilIdle()

            assertThat(awaitItem()).isEqualTo(SurveyorDetailEffect.ReviewSubmitted)
            assertThat(awaitItem()).isEqualTo(
                SurveyorDetailEffect.ShowSnackbar(
                    messageBn = "আপনার রিভিউ সফলভাবে জমা হয়েছে",
                    isError = false,
                ),
            )
            cancelAndIgnoreRemainingEvents()
        }

        val state = viewModel.uiState.value
        assertThat(repository.submittedReviews).hasSize(1)
        assertThat(state.isWriteReviewSheetOpen).isFalse()
        assertThat(state.isSubmittingReview).isFalse()
        assertThat(state.surveyor).isEqualTo(refreshedSurveyor)
        assertThat(repository.requestedDetailSlugs).containsExactly("rafiqul-islam", "rafiqul-islam")
    }

    @Test
    fun `failed review submission keeps sheet open and emits error snackbar`() = runTest(testDispatcher) {
        val surveyor = sampleSurveyor()
        repository.detailResultsBySlug["rafiqul-islam"] = AppResult.Success(surveyor)
        repository.submitReviewResult = AppResult.Error(
            AppError.ValidationError(
                fieldErrors = mapOf("comment" to "মন্তব্য অনুপযুক্ত"),
                serverMessage = "রিভিউ জমা দেওয়া যায়নি",
            ),
        )

        val viewModel = SurveyorDetailViewModel(repository)
        viewModel.loadSurveyor("rafiqul-islam")
        advanceUntilIdle()

        viewModel.effects.test {
            viewModel.openWriteReviewSheet()
            viewModel.onReviewCommentChanged("ভালো কাজ করেছেন")
            viewModel.submitReview()
            advanceUntilIdle()

            assertThat(awaitItem()).isEqualTo(
                SurveyorDetailEffect.ShowSnackbar(
                    messageBn = "রিভিউ জমা দেওয়া যায়নি",
                    isError = true,
                ),
            )
            cancelAndIgnoreRemainingEvents()
        }

        val state = viewModel.uiState.value
        assertThat(state.isWriteReviewSheetOpen).isTrue()
        assertThat(state.reviewBannerError).isEqualTo("রিভিউ জমা দেওয়া যায়নি")
        assertThat(state.reviewFieldErrors["comment"]).isEqualTo("মন্তব্য অনুপযুক্ত")
    }

    @Test
    fun `loading a new slug clears previous surveyor`() = runTest(testDispatcher) {
        val firstSurveyor = sampleSurveyor()
        val notFoundError = AppError.NotFound("সার্ভেয়ার পাওয়া যায়নি")
        repository.detailResultsBySlug["rafiqul-islam"] = AppResult.Success(firstSurveyor)
        repository.detailResultsBySlug["unknown-slug"] = AppResult.Error(notFoundError)

        val viewModel = SurveyorDetailViewModel(repository)
        viewModel.loadSurveyor("rafiqul-islam")
        advanceUntilIdle()
        assertThat(viewModel.uiState.value.surveyor).isEqualTo(firstSurveyor)

        viewModel.loadSurveyor("unknown-slug")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertThat(state.slug).isEqualTo("unknown-slug")
        assertThat(state.surveyor).isNull()
        assertThat(state.errorMessageBn).isEqualTo(notFoundError.toBengaliMessage())
    }

    @Test
    fun `refresh failure with existing surveyor preserves surveyor and emits error snackbar`() = runTest(testDispatcher) {
        val surveyor = sampleSurveyor()
        repository.detailResultsBySlug["rafiqul-islam"] = AppResult.Success(surveyor)

        val viewModel = SurveyorDetailViewModel(repository)
        viewModel.loadSurveyor("rafiqul-islam")
        advanceUntilIdle()

        val networkError = AppError.NetworkError("offline")
        repository.detailResultsBySlug["rafiqul-islam"] = AppResult.Error(networkError)

        viewModel.effects.test {
            viewModel.refresh()
            advanceUntilIdle()

            assertThat(awaitItem()).isEqualTo(
                SurveyorDetailEffect.ShowSnackbar(
                    messageBn = networkError.toBengaliMessage(),
                    isError = true,
                ),
            )
            cancelAndIgnoreRemainingEvents()
        }

        val state = viewModel.uiState.value
        assertThat(state.surveyor).isEqualTo(surveyor)
        assertThat(state.isLoading).isFalse()
        assertThat(state.errorMessageBn).isEqualTo(networkError.toBengaliMessage())
    }

    private fun sampleSurveyor() = PublicSurveyor(
        id = "prof-1",
        userId = "user-1",
        slug = "rafiqul-islam",
        name = "মোঃ রফিকুল ইসলাম",
        headline = "লাইসেন্সপ্রাপ্ত ভূমি জরিপকারী",
        experienceYears = 8,
        isVerified = true,
        rating = 4.9,
        totalReviews = 0,
        phone = "01711000000",
        district = "ঢাকা",
    )
}
