package com.mouzamappro.app.navigation

import com.google.common.truth.Truth.assertThat
import com.mouzamappro.core.common.AppError
import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.common.toBengaliMessage
import com.mouzamappro.core.database.SyncStatus
import com.mouzamappro.core.offline.NetworkMonitor
import com.mouzamappro.core.offline.SessionData
import com.mouzamappro.core.offline.SessionStore
import com.mouzamappro.feature.calculation.domain.CalculationFilter
import com.mouzamappro.feature.calculation.domain.CalculationRecord
import com.mouzamappro.feature.calculation.domain.CalculationRepository
import com.mouzamappro.feature.calculation.domain.CalculationShare
import com.mouzamappro.feature.calculation.domain.CalculationSortBy
import com.mouzamappro.feature.calculation.domain.CreateCalculationInput
import com.mouzamappro.feature.calculation.domain.MeasurementStats
import com.mouzamappro.feature.calculation.domain.ShareUser
import com.mouzamappro.feature.calculation.domain.UpdateCalculationInput
import com.mouzamappro.feature.surveyor.domain.DistrictOption
import com.mouzamappro.feature.surveyor.domain.PublicSurveyor
import com.mouzamappro.feature.surveyor.domain.ReviewSubmissionInput
import com.mouzamappro.feature.surveyor.domain.ServiceCategory
import com.mouzamappro.feature.surveyor.domain.SurveyorApplication
import com.mouzamappro.feature.surveyor.domain.SurveyorFilter
import com.mouzamappro.feature.surveyor.domain.SurveyorProfileInput
import com.mouzamappro.feature.surveyor.domain.SurveyorRepository
import com.mouzamappro.feature.surveyor.domain.SurveyorReview
import com.mouzamappro.feature.surveyor.domain.SurveyorSortBy
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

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
    fun `emits top 3 surveyors prioritizing verified and highest rated`() = runTest(testDispatcher) {
        val repository = FakeSurveyorRepository(
            initialSurveyors = listOf(
                testSurveyor(id = "1", name = "অযাচাইকৃত ৫.০", isVerified = false, rating = 5.0),
                testSurveyor(id = "2", name = "যাচাইকৃত ৪.৫", isVerified = true, rating = 4.5),
                testSurveyor(id = "3", name = "যাচাইকৃত ৪.৯", isVerified = true, rating = 4.9),
                testSurveyor(id = "4", name = "অযাচাইকৃত ৪.৭", isVerified = false, rating = 4.7),
                testSurveyor(id = "5", name = "যাচাইকৃত ৪.২", isVerified = true, rating = 4.2),
            ),
        )
        val networkMonitor = FakeNetworkMonitor(initialOnline = false)

        val viewModel = HomeViewModel(
            surveyorRepository = repository,
            calculationRepository = FakeHomeCalculationRepository(),
            sessionStore = FakeHomeSessionStore(),
            networkMonitor = networkMonitor,
        )

        val collectJob = backgroundScope.launch { viewModel.uiState.collect() }
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertThat(state.topSurveyors.map { it.id }).containsExactly("3", "2", "5").inOrder()
        assertThat(state.isLoadingSurveyors).isFalse()
        assertThat(state.surveyorsErrorMessage).isNull()
        assertThat(repository.observedFilters).containsExactly(
            SurveyorFilter(sortBy = SurveyorSortBy.RATING_DESC, limit = 6),
        )

        collectJob.cancel()
    }

    @Test
    fun `emits top 3 recent calculations from CalculationRepository`() = runTest(testDispatcher) {
        val repository = FakeSurveyorRepository()
        val calcRepo = FakeHomeCalculationRepository(
            initialCalculations = listOf(
                testCalculation(localId = "c1", name = "দাগ ১০১", updatedAt = 400L),
                testCalculation(localId = "c2", name = "দাগ ১০২", updatedAt = 300L),
                testCalculation(localId = "c3", name = "দাগ ১০৩", updatedAt = 200L),
                testCalculation(localId = "c4", name = "দাগ ১০৪", updatedAt = 100L),
            ),
        )
        val networkMonitor = FakeNetworkMonitor(initialOnline = false)

        val viewModel = HomeViewModel(
            surveyorRepository = repository,
            calculationRepository = calcRepo,
            sessionStore = FakeHomeSessionStore(),
            networkMonitor = networkMonitor,
        )

        val collectJob = backgroundScope.launch { viewModel.uiState.collect() }
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertThat(state.recentCalculations.map { it.localId })
            .containsExactly("c1", "c2", "c3")
            .inOrder()
        assertThat(calcRepo.observedFilters).containsExactly(
            CalculationFilter(sortBy = CalculationSortBy.NEWEST),
        )

        collectJob.cancel()
    }

    @Test
    fun `auto refreshes directory when online and skips network refresh when offline`() =
        runTest(testDispatcher) {
            val offlineRepo = FakeSurveyorRepository()
            val offlineMonitor = FakeNetworkMonitor(initialOnline = false)

            val offlineVm = HomeViewModel(
                surveyorRepository = offlineRepo,
                calculationRepository = FakeHomeCalculationRepository(),
                sessionStore = FakeHomeSessionStore(),
                networkMonitor = offlineMonitor,
            )

            val offlineJob = backgroundScope.launch { offlineVm.uiState.collect() }
            advanceUntilIdle()

            assertThat(offlineRepo.refreshFilters).isEmpty()
            assertThat(offlineVm.uiState.value.isLoadingSurveyors).isFalse()
            assertThat(offlineVm.uiState.value.surveyorsErrorMessage).isNull()

            // Transitioning online later triggers the automatic initial refresh once
            offlineMonitor.setOnline(true)
            advanceUntilIdle()
            offlineMonitor.setOnline(false)
            offlineMonitor.setOnline(true)
            advanceUntilIdle()

            assertThat(offlineRepo.refreshFilters).containsExactly(
                SurveyorFilter(sortBy = SurveyorSortBy.RATING_DESC, limit = 6),
            )
            offlineJob.cancel()

            val onlineRepo = FakeSurveyorRepository()
            val onlineMonitor = FakeNetworkMonitor(initialOnline = true)

            val onlineVm = HomeViewModel(
                surveyorRepository = onlineRepo,
                calculationRepository = FakeHomeCalculationRepository(),
                sessionStore = FakeHomeSessionStore(),
                networkMonitor = onlineMonitor,
            )

            val onlineJob = backgroundScope.launch { onlineVm.uiState.collect() }
            advanceUntilIdle()

            assertThat(onlineRepo.refreshFilters).containsExactly(
                SurveyorFilter(sortBy = SurveyorSortBy.RATING_DESC, limit = 6),
            )
            assertThat(onlineVm.uiState.value.isLoadingSurveyors).isFalse()
            onlineJob.cancel()
        }

    @Test
    fun `tracks surveyor error message separately from empty state and clears on success`() =
        runTest(testDispatcher) {
            val error = AppError.ServerError(statusCode = 500)
            val surveyorRepo = FakeSurveyorRepository(
                nextRefreshResult = AppResult.Error(error),
            )
            val networkMonitor = FakeNetworkMonitor(initialOnline = true)

            val vm = HomeViewModel(
                surveyorRepository = surveyorRepo,
                calculationRepository = FakeHomeCalculationRepository(),
                sessionStore = FakeHomeSessionStore(),
                networkMonitor = networkMonitor,
            )

            val job = backgroundScope.launch { vm.uiState.collect() }
            advanceUntilIdle()

            assertThat(vm.uiState.value.topSurveyors).isEmpty()
            assertThat(vm.uiState.value.isLoadingSurveyors).isFalse()
            assertThat(vm.uiState.value.surveyorsErrorMessage).isEqualTo(error.toBengaliMessage())

            surveyorRepo.nextRefreshResult = AppResult.Success(emptyList())
            vm.refresh()
            advanceUntilIdle()

            assertThat(vm.uiState.value.surveyorsErrorMessage).isNull()
            job.cancel()
        }

    @Test
    fun `refreshes owned calculations silently only when authenticated and online`() =
        runTest(testDispatcher) {
            val calcRepo = FakeHomeCalculationRepository()
            val sessionStore = FakeHomeSessionStore(authenticated = false)
            val networkMonitor = FakeNetworkMonitor(initialOnline = true)

            val vm = HomeViewModel(
                surveyorRepository = FakeSurveyorRepository(),
                calculationRepository = calcRepo,
                sessionStore = sessionStore,
                networkMonitor = networkMonitor,
            )

            val job = backgroundScope.launch { vm.uiState.collect() }
            advanceUntilIdle()
            assertThat(calcRepo.refreshLimits).isEmpty()

            // Manual refresh while unauthenticated skips calculation sync
            vm.refresh()
            advanceUntilIdle()
            assertThat(calcRepo.refreshLimits).isEmpty()

            // Authenticating while online triggers initial silent refresh(limit = 10)
            sessionStore.setAuthenticated(true)
            advanceUntilIdle()
            assertThat(calcRepo.refreshLimits).containsExactly(10)

            // Manual refresh while authenticated & online also refreshes calculations
            vm.refresh()
            advanceUntilIdle()
            assertThat(calcRepo.refreshLimits).containsExactly(10, 10)

            job.cancel()
        }

    private fun testSurveyor(
        id: String,
        name: String,
        isVerified: Boolean,
        rating: Double,
    ) = PublicSurveyor(
        id = id,
        userId = "u-$id",
        slug = "surveyor-$id",
        name = name,
        headline = "অভিজ্ঞ সার্ভেয়ার",
        experienceYears = 5,
        isVerified = isVerified,
        rating = rating,
        totalReviews = 10,
        district = "ঢাকা",
    )

    private fun testCalculation(
        localId: String,
        name: String,
        updatedAt: Long,
    ) = CalculationRecord(
        localId = localId,
        name = name,
        mapName = "জমি পরিমাপ",
        scaleType = "16_INCH",
        totalAreaSqFt = 5000.0,
        totalShotok = 11.48,
        syncStatus = SyncStatus.SYNCED,
        createdAt = updatedAt,
        updatedAt = updatedAt,
    )
}

private class FakeNetworkMonitor(initialOnline: Boolean) : NetworkMonitor {
    private val state = MutableStateFlow(initialOnline)
    override val isOnline: StateFlow<Boolean> = state

    fun setOnline(online: Boolean) {
        state.value = online
    }
}

private class FakeSurveyorRepository(
    initialSurveyors: List<PublicSurveyor> = emptyList(),
    var nextRefreshResult: AppResult<List<PublicSurveyor>>? = null,
) : SurveyorRepository {
    private val directory = MutableStateFlow(initialSurveyors)
    val observedFilters = mutableListOf<SurveyorFilter>()
    val refreshFilters = mutableListOf<SurveyorFilter>()

    override fun observeDirectory(filter: SurveyorFilter): Flow<List<PublicSurveyor>> {
        observedFilters += filter
        return directory
    }

    override suspend fun refreshDirectory(filter: SurveyorFilter): AppResult<List<PublicSurveyor>> {
        refreshFilters += filter
        return nextRefreshResult ?: AppResult.Success(directory.value)
    }

    override suspend fun getSurveyorBySlug(slug: String): AppResult<PublicSurveyor> =
        error("Unused in HomeViewModelTest")

    override fun observeDistricts(): Flow<List<DistrictOption>> = MutableStateFlow(emptyList())

    override suspend fun refreshDistricts(): AppResult<List<DistrictOption>> =
        AppResult.Success(emptyList())

    override fun observeServices(): Flow<List<ServiceCategory>> = MutableStateFlow(emptyList())

    override suspend fun refreshServices(): AppResult<List<ServiceCategory>> =
        AppResult.Success(emptyList())

    override suspend fun submitReview(input: ReviewSubmissionInput): AppResult<SurveyorReview> =
        error("Unused in HomeViewModelTest")

    override suspend fun uploadCertificate(
        bytes: ByteArray,
        mimeType: String,
        fileName: String,
    ): AppResult<String> = error("Unused in HomeViewModelTest")

    override suspend fun deleteCertificate(publicId: String): AppResult<Unit> =
        AppResult.Success(Unit)

    override suspend fun applyAsSurveyor(input: SurveyorProfileInput): AppResult<SurveyorApplication> =
        error("Unused in HomeViewModelTest")

    override suspend fun getMySurveyorProfile(): AppResult<SurveyorApplication> =
        error("Unused in HomeViewModelTest")

    override suspend fun updateMySurveyorProfile(input: SurveyorProfileInput): AppResult<SurveyorApplication> =
        error("Unused in HomeViewModelTest")
}

private class FakeHomeSessionStore(authenticated: Boolean = false) : SessionStore {
    private val state = MutableStateFlow(
        if (authenticated) SessionData(accessToken = "token", userId = "user-1") else SessionData(),
    )
    override val sessionFlow: Flow<SessionData> = state

    fun setAuthenticated(authenticated: Boolean) {
        state.value = if (authenticated) {
            SessionData(accessToken = "token", userId = "user-1")
        } else {
            SessionData()
        }
    }

    override suspend fun currentSession(): SessionData = state.value
    override suspend fun getOrCreateDeviceId(): String = "device-1"
    override suspend fun saveTokens(accessToken: String, refreshToken: String) = Unit
    override suspend fun saveSession(session: SessionData) {
        state.value = session
    }
    override suspend fun updateThemeMode(themeMode: String) = Unit
    override suspend fun clearAuthSession() {
        state.value = SessionData()
    }
}

private class FakeHomeCalculationRepository(
    initialCalculations: List<CalculationRecord> = emptyList(),
) : CalculationRepository {
    private val ownedCalculations = MutableStateFlow(initialCalculations)
    val observedFilters = mutableListOf<CalculationFilter>()
    val refreshLimits = mutableListOf<Int>()

    override fun observeOwnedCalculations(filter: CalculationFilter): Flow<List<CalculationRecord>> {
        observedFilters += filter
        return ownedCalculations.map { list ->
            list.filter { it.syncStatus != SyncStatus.PENDING_DELETE }
                .sortedByDescending { it.updatedAt }
        }
    }

    override fun observeSharedWithMe(): Flow<List<CalculationRecord>> = MutableStateFlow(emptyList())

    override fun observeMeasurementStats(): Flow<MeasurementStats?> = MutableStateFlow(null)

    override suspend fun refreshOwnedCalculations(
        page: Int,
        limit: Int,
        searchTerm: String?,
        sortBy: CalculationSortBy,
    ): AppResult<Unit> {
        refreshLimits += limit
        return AppResult.Success(Unit)
    }

    override suspend fun refreshSharedWithMe(
        page: Int,
        limit: Int,
        searchTerm: String?,
        sortBy: CalculationSortBy,
    ): AppResult<Unit> = AppResult.Success(Unit)

    override suspend fun refreshMeasurementStats(): AppResult<MeasurementStats> =
        error("Unused in HomeViewModelTest")

    override suspend fun incrementPlotCount(): AppResult<MeasurementStats> =
        error("Unused in HomeViewModelTest")

    override suspend fun getCalculationDetail(localOrServerId: String): AppResult<CalculationRecord> =
        error("Unused in HomeViewModelTest")

    override suspend fun createCalculation(input: CreateCalculationInput): AppResult<CalculationRecord> =
        error("Unused in HomeViewModelTest")

    override suspend fun updateCalculation(
        localId: String,
        input: UpdateCalculationInput,
    ): AppResult<CalculationRecord> = error("Unused in HomeViewModelTest")

    override suspend fun deleteCalculation(localId: String): AppResult<Unit> = AppResult.Success(Unit)

    override suspend fun searchShareRecipients(query: String): AppResult<List<ShareUser>> =
        AppResult.Success(emptyList())

    override suspend fun getCalculationShares(serverId: String): AppResult<List<CalculationShare>> =
        AppResult.Success(emptyList())

    override suspend fun shareCalculation(serverId: String, recipientId: String): AppResult<CalculationShare> =
        error("Unused in HomeViewModelTest")

    override suspend fun revokeCalculationShare(serverId: String, recipientId: String): AppResult<Unit> =
        AppResult.Success(Unit)

    override fun triggerManualSync() = Unit
}
