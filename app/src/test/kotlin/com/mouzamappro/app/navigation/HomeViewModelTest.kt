package com.mouzamappro.app.navigation

import com.google.common.truth.Truth.assertThat
import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.database.SyncStatus
import com.mouzamappro.core.database.dao.CalculationDao
import com.mouzamappro.core.database.entity.CalculationEntity
import com.mouzamappro.core.offline.NetworkMonitor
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
        val calculationDao = FakeCalculationDao()
        val networkMonitor = FakeNetworkMonitor(initialOnline = false)

        val viewModel = HomeViewModel(
            surveyorRepository = repository,
            calculationDao = calculationDao,
            networkMonitor = networkMonitor,
        )

        val collectJob = backgroundScope.launch { viewModel.uiState.collect() }
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertThat(state.topSurveyors.map { it.id }).containsExactly("3", "2", "5").inOrder()
        assertThat(state.isLoadingSurveyors).isFalse()
        assertThat(repository.observedFilters).containsExactly(
            SurveyorFilter(sortBy = SurveyorSortBy.RATING_DESC, limit = 6),
        )

        collectJob.cancel()
    }

    @Test
    fun `emits top 3 recent calculations from CalculationDao`() = runTest(testDispatcher) {
        val repository = FakeSurveyorRepository()
        val calculationDao = FakeCalculationDao(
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
            calculationDao = calculationDao,
            networkMonitor = networkMonitor,
        )

        val collectJob = backgroundScope.launch { viewModel.uiState.collect() }
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertThat(state.recentCalculations.map { it.localId })
            .containsExactly("c1", "c2", "c3")
            .inOrder()

        collectJob.cancel()
    }

    @Test
    fun `auto refreshes directory when online and skips network refresh when offline`() =
        runTest(testDispatcher) {
            val offlineRepo = FakeSurveyorRepository()
            val offlineMonitor = FakeNetworkMonitor(initialOnline = false)

            val offlineVm = HomeViewModel(
                surveyorRepository = offlineRepo,
                calculationDao = FakeCalculationDao(),
                networkMonitor = offlineMonitor,
            )

            val offlineJob = backgroundScope.launch { offlineVm.uiState.collect() }
            advanceUntilIdle()

            assertThat(offlineRepo.refreshFilters).isEmpty()
            assertThat(offlineVm.uiState.value.isLoadingSurveyors).isFalse()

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
                calculationDao = FakeCalculationDao(),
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
    ) = CalculationEntity(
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

private class FakeCalculationDao(
    initialCalculations: List<CalculationEntity> = emptyList(),
) : CalculationDao {
    private val items = MutableStateFlow(initialCalculations)

    override fun observeAll(): Flow<List<CalculationEntity>> =
        items.map { list ->
            list.filter { it.syncStatus != SyncStatus.PENDING_DELETE }
                .sortedByDescending { it.updatedAt }
        }

    override suspend fun getByLocalId(localId: String): CalculationEntity? =
        items.value.firstOrNull { it.localId == localId }

    override suspend fun getByServerId(serverId: String): CalculationEntity? =
        items.value.firstOrNull { it.serverId == serverId }

    override suspend fun upsert(calculation: CalculationEntity) {
        items.value = items.value.filterNot { it.localId == calculation.localId } + calculation
    }

    override suspend fun upsertAll(calculations: List<CalculationEntity>) {
        calculations.forEach { upsert(it) }
    }

    override suspend fun updateSyncStatus(
        localId: String,
        syncStatus: SyncStatus,
        serverId: String?,
        updatedAt: Long,
    ) = Unit

    override suspend fun deleteByLocalId(localId: String) {
        items.value = items.value.filterNot { it.localId == localId }
    }
}

private class FakeSurveyorRepository(
    initialSurveyors: List<PublicSurveyor> = emptyList(),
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
        return AppResult.Success(directory.value)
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
