package com.mouzamappro.feature.surveyor.presentation

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.mouzamappro.core.common.AppError
import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.common.toBengaliMessage
import com.mouzamappro.feature.surveyor.domain.DistrictOption
import com.mouzamappro.feature.surveyor.domain.PublicSurveyor
import com.mouzamappro.feature.surveyor.domain.ServiceCategory
import com.mouzamappro.feature.surveyor.domain.SurveyorServiceItem
import com.mouzamappro.feature.surveyor.domain.SurveyorSortBy
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SurveyorDirectoryViewModelTest {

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
    fun `initializes and observes directory, districts, and services`() = runTest(testDispatcher) {
        val surveyors = listOf(
            sampleSurveyor(id = "s1", name = "রফিকুল ইসলাম", district = "ঢাকা", rating = 4.9, experienceYears = 8),
            sampleSurveyor(id = "s2", name = "আব্দুল করিম", district = "চট্টগ্রাম", rating = 4.5, experienceYears = 12),
        )
        val districts = listOf(DistrictOption(id = "d1", name = "ঢাকা", slug = "dhaka"))
        val services = listOf(ServiceCategory(id = "c1", name = "জমি পরিমাপ", slug = "land-survey"))

        repository.refreshDirectoryResult = AppResult.Success(surveyors)
        repository.refreshDistrictsResult = AppResult.Success(districts)
        repository.refreshServicesResult = AppResult.Success(services)

        val viewModel = SurveyorDirectoryViewModel(repository)

        viewModel.uiState.test {
            advanceUntilIdle()
            val latest = expectMostRecentItem()
            assertThat(latest.surveyors).hasSize(2)
            assertThat(latest.districts).isEqualTo(districts)
            assertThat(latest.services).isEqualTo(services)
            assertThat(latest.isRefreshing).isFalse()
            assertThat(latest.hasCompletedInitialLoad).isTrue()
            assertThat(latest.errorMessageBn).isNull()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `search, filter, sort, and clearFilters update observed directory and refresh calls`() = runTest(testDispatcher) {
        val dhakaSurveyor = sampleSurveyor(
            id = "s1",
            name = "রফিকুল ইসলাম",
            district = "ঢাকা",
            rating = 4.9,
            experienceYears = 8,
            serviceName = "জমি পরিমাপ",
        )
        val ctgSurveyor = sampleSurveyor(
            id = "s2",
            name = "আব্দুল করিম",
            district = "চট্টগ্রাম",
            rating = 4.2,
            experienceYears = 14,
            serviceName = "বণ্টক ও ভাগ",
        )
        repository.directoryFlow.value = listOf(dhakaSurveyor, ctgSurveyor)
        repository.refreshDirectoryResult = AppResult.Success(emptyList())

        val viewModel = SurveyorDirectoryViewModel(repository)

        viewModel.uiState.test {
            advanceUntilIdle()
            expectMostRecentItem()

            viewModel.onSearchChange("করিম")
            advanceTimeBy(350L)
            advanceUntilIdle()
            val searched = expectMostRecentItem()
            assertThat(searched.filter.searchTerm).isEqualTo("করিম")
            assertThat(searched.surveyors.map { it.id }).containsExactly("s2")

            viewModel.onSearchChange("")
            advanceTimeBy(350L)
            advanceUntilIdle()
            expectMostRecentItem()

            viewModel.applyFilters(
                district = "ঢাকা",
                service = "জমি পরিমাপ",
                minRating = 4.5,
                sortBy = SurveyorSortBy.EXPERIENCE_DESC,
            )
            advanceUntilIdle()
            val filtered = expectMostRecentItem()
            assertThat(filtered.filter.district).isEqualTo("ঢাকা")
            assertThat(filtered.filter.service).isEqualTo("জমি পরিমাপ")
            assertThat(filtered.filter.minRating).isEqualTo(4.5)
            assertThat(filtered.filter.sortBy).isEqualTo(SurveyorSortBy.EXPERIENCE_DESC)
            assertThat(filtered.activeFilterCount).isEqualTo(3)
            assertThat(filtered.surveyors.map { it.id }).containsExactly("s1")

            viewModel.clearFilters()
            advanceUntilIdle()
            val cleared = expectMostRecentItem()
            assertThat(cleared.hasActiveFilters).isFalse()
            assertThat(cleared.surveyors).hasSize(2)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `preserves offline cached surveyors on refresh failure and clears error on retry`() = runTest(testDispatcher) {
        val cached = listOf(
            sampleSurveyor(id = "cached-1", name = "তানভীর আহমেদ", district = "রাজশাহী", rating = 4.7, experienceYears = 6),
        )
        repository.directoryFlow.value = cached
        val networkError = AppError.NetworkError("offline")
        repository.refreshDirectoryResult = AppResult.Error(networkError)

        val viewModel = SurveyorDirectoryViewModel(repository)

        viewModel.uiState.test {
            advanceUntilIdle()
            val offlineState = expectMostRecentItem()
            assertThat(offlineState.surveyors).isEqualTo(cached)
            assertThat(offlineState.isRefreshing).isFalse()
            assertThat(offlineState.hasCompletedInitialLoad).isTrue()
            assertThat(offlineState.errorMessageBn).isEqualTo(networkError.toBengaliMessage())

            repository.refreshDirectoryResult = AppResult.Success(cached)
            viewModel.refresh()
            advanceUntilIdle()
            val recoveredState = expectMostRecentItem()
            assertThat(recoveredState.surveyors).isEqualTo(cached)
            assertThat(recoveredState.errorMessageBn).isNull()

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `tracks metadata failure and clears error on retryMetadata`() = runTest(testDispatcher) {
        val networkError = AppError.NetworkError("offline")
        repository.refreshDistrictsResult = AppResult.Error(networkError)
        repository.refreshServicesResult = AppResult.Error(networkError)

        val viewModel = SurveyorDirectoryViewModel(repository)

        viewModel.uiState.test {
            advanceUntilIdle()
            val failedState = expectMostRecentItem()
            assertThat(failedState.isMetadataLoading).isFalse()
            assertThat(failedState.metadataErrorMessageBn).isEqualTo(networkError.toBengaliMessage())
            assertThat(failedState.districts).isEmpty()
            assertThat(failedState.services).isEmpty()

            val districts = listOf(DistrictOption(id = "d1", name = "ঢাকা", slug = "dhaka"))
            val services = listOf(ServiceCategory(id = "c1", name = "জমি পরিমাপ", slug = "land-survey"))
            repository.refreshDistrictsResult = AppResult.Success(districts)
            repository.refreshServicesResult = AppResult.Success(services)

            viewModel.retryMetadata()
            advanceUntilIdle()
            val recoveredState = expectMostRecentItem()
            assertThat(recoveredState.isMetadataLoading).isFalse()
            assertThat(recoveredState.metadataErrorMessageBn).isNull()
            assertThat(recoveredState.districts).isEqualTo(districts)
            assertThat(recoveredState.services).isEqualTo(services)

            cancelAndIgnoreRemainingEvents()
        }
    }

    private fun sampleSurveyor(
        id: String,
        name: String,
        district: String,
        rating: Double,
        experienceYears: Int,
        serviceName: String = "জমি পরিমাপ",
    ) = PublicSurveyor(
        id = id,
        userId = "user-$id",
        slug = "slug-$id",
        name = name,
        headline = "অভিজ্ঞ সার্ভেয়ার",
        experienceYears = experienceYears,
        isVerified = true,
        rating = rating,
        totalReviews = 10,
        district = district,
        services = listOf(
            SurveyorServiceItem(
                id = "srv-$id",
                serviceId = "cat-1",
                serviceName = serviceName,
                startingPrice = 1500.0,
            ),
        ),
    )
}
