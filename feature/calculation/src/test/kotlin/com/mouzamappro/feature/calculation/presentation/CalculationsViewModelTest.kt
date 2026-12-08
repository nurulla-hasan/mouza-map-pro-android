package com.mouzamappro.feature.calculation.presentation

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.mouzamappro.core.common.AppError
import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.common.toBengaliMessage
import com.mouzamappro.core.database.PendingMutationStatus
import com.mouzamappro.core.database.SyncStatus
import com.mouzamappro.core.database.dao.PendingMutationDao
import com.mouzamappro.core.database.entity.PendingMutationEntity
import com.mouzamappro.core.offline.NetworkMonitor
import com.mouzamappro.feature.calculation.domain.CalculationFilter
import com.mouzamappro.feature.calculation.domain.CalculationRecord
import com.mouzamappro.feature.calculation.domain.CalculationRepository
import com.mouzamappro.feature.calculation.domain.CalculationScope
import com.mouzamappro.feature.calculation.domain.CalculationShare
import com.mouzamappro.feature.calculation.domain.CalculationSortBy
import com.mouzamappro.feature.calculation.domain.CalculationValidator
import com.mouzamappro.feature.calculation.domain.CreateCalculationInput
import com.mouzamappro.feature.calculation.domain.MeasurementStats
import com.mouzamappro.feature.calculation.domain.PlotPoint
import com.mouzamappro.feature.calculation.domain.PlotRecord
import com.mouzamappro.feature.calculation.domain.ShareUser
import com.mouzamappro.feature.calculation.domain.UpdateCalculationInput
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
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
class CalculationsViewModelTest {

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
    fun `scope switching and search sort filter work for both owned and shared calculations`() =
        runTest(testDispatcher) {
            val repo = FakeCalculationRepository(
                initialOwned = listOf(
                    sampleRecord("o1", name = "খতিয়ান ক", mapName = "মৌজা ১", updatedAt = 100L),
                    sampleRecord("o2", name = "খতিয়ান খ", mapName = "মৌজা ২", updatedAt = 300L),
                ),
                initialShared = listOf(
                    sampleRecord(
                        localId = "s1",
                        serverId = "srv-s1",
                        name = "শেয়ার জমি ক",
                        mapName = "মৌজা উত্তর",
                        isShared = true,
                        sharedBy = ShareUser("u2", "করিম", "k@example.com"),
                        updatedAt = 200L,
                    ),
                    sampleRecord(
                        localId = "s2",
                        serverId = "srv-s2",
                        name = "শেয়ার জমি খ",
                        mapName = "মৌজা দক্ষিণ",
                        isShared = true,
                        sharedBy = ShareUser("u3", "রহিম", "r@example.com"),
                        updatedAt = 500L,
                    ),
                ),
            )
            val vm = createViewModel(repo = repo, initialOnline = false)
            val job = backgroundScope.launch { vm.uiState.collect() }
            advanceUntilIdle()

            // Default OWNED sorted by NEWEST
            assertThat(vm.uiState.value.scope).isEqualTo(CalculationScope.OWNED)
            assertThat(vm.uiState.value.displayedCalculations.map { it.localId })
                .containsExactly("o2", "o1").inOrder()

            // Sort by NAME_ASC
            vm.onSortBySelected(CalculationSortBy.NAME_ASC)
            advanceUntilIdle()
            assertThat(vm.uiState.value.displayedCalculations.map { it.localId })
                .containsExactly("o1", "o2").inOrder()

            // Switch to SHARED_WITH_ME and search by sharedBy name
            vm.onScopeSelected(CalculationScope.SHARED_WITH_ME)
            vm.onSearchChange("রহিম")
            advanceUntilIdle()
            assertThat(vm.uiState.value.displayedCalculations.map { it.localId })
                .containsExactly("s2")

            // Reset filters shows all shared sorted by NEWEST
            vm.resetFilters()
            advanceUntilIdle()
            assertThat(vm.uiState.value.displayedCalculations.map { it.localId })
                .containsExactly("s2", "s1").inOrder()

            job.cancel()
        }

    @Test
    fun `refresh calls all cloud endpoints when online and emits offline snackbar when offline`() =
        runTest(testDispatcher) {
            val repo = FakeCalculationRepository()
            val network = FakeNetworkMonitor(initialOnline = false)
            val vm = createViewModel(repo = repo, network = network)
            val job = backgroundScope.launch { vm.uiState.collect() }
            val effects = mutableListOf<CalculationsEffect>()
            val effectsJob = backgroundScope.launch { vm.effects.collect { effects += it } }
            advanceUntilIdle()

            vm.refresh(silent = false)
            advanceUntilIdle()
            assertThat(repo.refreshOwnedCalls).isEqualTo(0)
            assertThat(repo.refreshSharedCalls).isEqualTo(0)
            assertThat(repo.refreshStatsCalls).isEqualTo(0)
            assertThat(effects.last()).isEqualTo(
                CalculationsEffect.ShowSnackbar(
                    messageBn = "অফলাইনে থাকায় ক্লাউড রিফ্রেশ করা যায়নি",
                    isError = false,
                ),
            )

            network.setOnline(true)
            vm.refresh(silent = false)
            advanceUntilIdle()
            assertThat(repo.refreshOwnedCalls).isEqualTo(1)
            assertThat(repo.refreshSharedCalls).isEqualTo(1)
            assertThat(repo.refreshStatsCalls).isEqualTo(1)

            job.cancel()
            effectsJob.cancel()
        }

    @Test
    fun `openDetail cancels previous detailJob and dismissDetail clears loading state`() =
        runTest(testDispatcher) {
            val gate1 = CompletableDeferred<AppResult<CalculationRecord>>()
            val gate2 = CompletableDeferred<AppResult<CalculationRecord>>()
            val record1 = sampleRecord("o1", name = "প্রথম হিসাব")
            val record2 = sampleRecord("o2", name = "দ্বিতীয় হিসাব")
            val record2Enriched = record2.copy(mapName = "এনরিচড_ম্যাপ.jpg")

            val repo = FakeCalculationRepository(initialOwned = listOf(record1, record2))
            repo.detailGates["o1"] = gate1
            repo.detailGates["o2"] = gate2

            val vm = createViewModel(repo = repo, initialOnline = true)
            val job = backgroundScope.launch { vm.uiState.collect() }
            advanceUntilIdle()

            // Open first detail (suspends on gate1)
            vm.openDetail(record1)
            advanceUntilIdle()
            assertThat(vm.uiState.value.detailCalculation).isEqualTo(record1)
            assertThat(vm.uiState.value.isLoadingDetail).isTrue()

            // Open second detail before first completes: cancels gate1 job, keeps loading true for o2
            vm.openDetail(record2)
            advanceUntilIdle()
            assertThat(vm.uiState.value.detailCalculation).isEqualTo(record2)
            assertThat(vm.uiState.value.isLoadingDetail).isTrue()

            // Stale error on gate1 must not clear o2's loading flag
            gate1.complete(AppResult.Error(AppError.NetworkError()))
            advanceUntilIdle()
            assertThat(vm.uiState.value.detailCalculation).isEqualTo(record2)
            assertThat(vm.uiState.value.isLoadingDetail).isTrue()

            // Complete o2 detail
            gate2.complete(AppResult.Success(record2Enriched))
            advanceUntilIdle()
            assertThat(vm.uiState.value.detailCalculation).isEqualTo(record2Enriched)
            assertThat(vm.uiState.value.isLoadingDetail).isFalse()

            // Dismissing while loading cancels detailJob and clears state
            val gate3 = CompletableDeferred<AppResult<CalculationRecord>>()
            repo.detailGates["o1"] = gate3
            vm.openDetail(record1)
            advanceUntilIdle()
            assertThat(vm.uiState.value.isLoadingDetail).isTrue()

            vm.dismissDetail()
            advanceUntilIdle()
            assertThat(vm.uiState.value.detailCalculation).isNull()
            assertThat(vm.uiState.value.isLoadingDetail).isFalse()

            gate3.complete(AppResult.Success(record1))
            advanceUntilIdle()
            assertThat(vm.uiState.value.detailCalculation).isNull()
            assertThat(vm.uiState.value.isLoadingDetail).isFalse()

            job.cancel()
        }

    @Test
    fun `pro gated metadata edit validates input, submits update, and handles subscription error`() =
        runTest(testDispatcher) {
            val record = sampleRecord("c1", name = "পুরাতন নাম", mapName = "ম্যাপ_১.jpg")
            val repo = FakeCalculationRepository(initialOwned = listOf(record))
            val vm = createViewModel(repo = repo, initialOnline = true)
            val job = backgroundScope.launch { vm.uiState.collect() }
            advanceUntilIdle()

            vm.effects.test {
                // Non-PRO opens RequirePro
                vm.openEdit(record, isPro = false)
                assertThat(vm.uiState.value.editState).isNull()
                assertThat(awaitItem()).isEqualTo(CalculationsEffect.RequirePro("হিসাব সম্পাদনা"))

                // PRO opens edit sheet
                vm.openEdit(record, isPro = true)
                advanceUntilIdle()
                assertThat(vm.uiState.value.editState).isNotNull()

                // Blank name triggers Bengali validation error
                vm.onEditNameChange("   ")
                vm.submitEdit(isPro = true)
                advanceUntilIdle()
                assertThat(vm.uiState.value.editState?.fieldErrors?.get("name"))
                    .isEqualTo(CalculationValidator.ERROR_NAME_BLANK)
                assertThat(repo.updateCalls).isEmpty()

                // Valid update succeeds
                vm.onEditNameChange("নতুন হিসাব")
                vm.onEditMapNameChange("")
                vm.submitEdit(isPro = true)
                advanceUntilIdle()
                assertThat(vm.uiState.value.editState).isNull()
                assertThat(repo.updateCalls).containsExactly(
                    "c1" to UpdateCalculationInput(
                        name = "নতুন হিসাব",
                        mapName = null,
                        clearMapName = true,
                    ),
                )
                assertThat(awaitItem()).isEqualTo(
                    CalculationsEffect.ShowSnackbar("হিসাব সফলভাবে আপডেট হয়েছে", isError = false),
                )

                // Backend SubscriptionInactive closes edit sheet and triggers RequirePro
                repo.nextUpdateResult = AppResult.Error(AppError.SubscriptionInactive())
                vm.openEdit(record, isPro = true)
                vm.onEditNameChange("আরেকটি নাম")
                vm.submitEdit(isPro = true)
                advanceUntilIdle()
                assertThat(vm.uiState.value.editState).isNull()
                assertThat(awaitItem()).isEqualTo(CalculationsEffect.RequirePro("হিসাব সম্পাদনা"))

                cancelAndIgnoreRemainingEvents()
            }

            job.cancel()
        }

    @Test
    fun `delete removes owned calculation and revokes share for shared calculation`() =
        runTest(testDispatcher) {
            val owned = sampleRecord("o1", serverId = "srv-o1", name = "নিজস্ব হিসাব")
            val shared = sampleRecord(
                localId = "s1",
                serverId = "srv-s1",
                name = "শেয়ারকৃত হিসাব",
                isShared = true,
            )
            val repo = FakeCalculationRepository(
                initialOwned = listOf(owned),
                initialShared = listOf(shared),
            )
            val vm = createViewModel(repo = repo, initialOnline = true)
            val job = backgroundScope.launch { vm.uiState.collect() }
            val effects = mutableListOf<CalculationsEffect>()
            val effectsJob = backgroundScope.launch { vm.effects.collect { effects += it } }
            advanceUntilIdle()

            // Owned delete
            vm.requestDelete(owned)
            vm.confirmDelete(currentUserId = "user-1")
            advanceUntilIdle()
            assertThat(repo.deletedLocalIds).containsExactly("o1")
            assertThat(vm.uiState.value.pendingDeleteCalculation).isNull()
            assertThat(effects.last()).isEqualTo(
                CalculationsEffect.ShowSnackbar("হিসাব মুছে ফেলা হয়েছে", isError = false),
            )

            // Shared remove
            vm.requestDelete(shared)
            vm.confirmDelete(currentUserId = "user-1")
            advanceUntilIdle()
            assertThat(repo.revokedShares).containsExactly("srv-s1" to "user-1")
            assertThat(effects.last()).isEqualTo(
                CalculationsEffect.ShowSnackbar("শেয়ার তালিকা থেকে সরানো হয়েছে", isError = false),
            )

            job.cancel()
            effectsJob.cancel()
        }

    @Test
    fun `manual sync trigger checks connectivity and delegates to repository`() =
        runTest(testDispatcher) {
            val repo = FakeCalculationRepository()
            val network = FakeNetworkMonitor(initialOnline = false)
            val vm = createViewModel(repo = repo, network = network)

            vm.effects.test {
                vm.triggerManualSync()
                assertThat(repo.manualSyncCount).isEqualTo(0)
                assertThat(awaitItem()).isEqualTo(
                    CalculationsEffect.ShowSnackbar("সিঙ্ক করতে ইন্টারনেট সংযোগ প্রয়োজন", isError = true),
                )

                network.setOnline(true)
                vm.triggerManualSync()
                assertThat(repo.manualSyncCount).isEqualTo(1)
                assertThat(awaitItem()).isEqualTo(
                    CalculationsEffect.ShowSnackbar("অপেক্ষমাণ হিসাব সিঙ্ক শুরু হয়েছে", isError = false),
                )

                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `refresh and delete errors surface Bengali error messages`() =
        runTest(testDispatcher) {
            val owned = sampleRecord("o1", name = "টেস্ট হিসাব")
            val repo = FakeCalculationRepository(initialOwned = listOf(owned))
            repo.nextRefreshOwnedResult = AppResult.Error(AppError.ServerError(500))
            repo.nextDeleteResult = AppResult.Error(AppError.Forbidden())

            val vm = createViewModel(repo = repo, initialOnline = true)
            val job = backgroundScope.launch { vm.uiState.collect() }
            val effects = mutableListOf<CalculationsEffect>()
            val effectsJob = backgroundScope.launch { vm.effects.collect { effects += it } }
            advanceUntilIdle()

            vm.refresh(silent = false)
            advanceUntilIdle()
            assertThat(vm.uiState.value.errorMessageBn)
                .isEqualTo(AppError.ServerError(500).toBengaliMessage())

            vm.requestDelete(owned)
            vm.confirmDelete(currentUserId = "user-1")
            advanceUntilIdle()
            assertThat(effects.last()).isEqualTo(
                CalculationsEffect.ShowSnackbar(
                    messageBn = AppError.Forbidden().toBengaliMessage(),
                    isError = true,
                ),
            )

            job.cancel()
            effectsJob.cancel()
        }

    private fun createViewModel(
        repo: FakeCalculationRepository = FakeCalculationRepository(),
        pendingDao: FakePendingMutationDao = FakePendingMutationDao(),
        initialOnline: Boolean = true,
        network: FakeNetworkMonitor = FakeNetworkMonitor(initialOnline),
    ) = CalculationsViewModel(
        repository = repo,
        pendingMutationDao = pendingDao,
        networkMonitor = network,
    )

    private fun sampleRecord(
        localId: String,
        serverId: String? = null,
        name: String,
        mapName: String? = null,
        isShared: Boolean = false,
        sharedBy: ShareUser? = null,
        updatedAt: Long = 100L,
    ) = CalculationRecord(
        localId = localId,
        serverId = serverId,
        name = name,
        mapName = mapName,
        plots = listOf(
            PlotRecord(
                localId = "$localId-p1",
                plotNumber = "১০১",
                points = listOf(PlotPoint(0.0, 0.0), PlotPoint(10.0, 0.0), PlotPoint(10.0, 10.0)),
                areaSqLink = 1000.0,
                areaShotok = 1.0,
                areaKatha = 0.61,
            ),
        ),
        totalShotok = 1.0,
        isShared = isShared,
        sharedBy = sharedBy,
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

private class FakePendingMutationDao(initialCount: Int = 0) : PendingMutationDao {
    private val countFlow = MutableStateFlow(initialCount)

    override suspend fun getPendingFifo(): List<PendingMutationEntity> = emptyList()
    override suspend fun countPending(): Int = countFlow.value
    override fun observePendingCount(): Flow<Int> = countFlow
    override suspend fun insert(mutation: PendingMutationEntity): Long = 1L
    override suspend fun updateStatusAndRetry(
        id: Long,
        status: PendingMutationStatus,
        retryCount: Int,
        lastError: String?,
        updatedAt: Long,
    ) = Unit

    override suspend fun deleteById(id: Long) = Unit
    override suspend fun deleteByClientMutationId(clientMutationId: String) = Unit
    override suspend fun clearAll() = Unit
}

private class FakeCalculationRepository(
    initialOwned: List<CalculationRecord> = emptyList(),
    initialShared: List<CalculationRecord> = emptyList(),
) : CalculationRepository {

    private val ownedFlow = MutableStateFlow(initialOwned)
    private val sharedFlow = MutableStateFlow(initialShared)
    private val statsFlow = MutableStateFlow<MeasurementStats?>(null)

    var refreshOwnedCalls = 0
    var refreshSharedCalls = 0
    var refreshStatsCalls = 0
    var manualSyncCount = 0
    val updateCalls = mutableListOf<Pair<String, UpdateCalculationInput>>()
    val deletedLocalIds = mutableListOf<String>()
    val revokedShares = mutableListOf<Pair<String, String>>()

    var nextRefreshOwnedResult: AppResult<Unit> = AppResult.Success(Unit)
    var nextUpdateResult: AppResult<CalculationRecord>? = null
    var nextDeleteResult: AppResult<Unit> = AppResult.Success(Unit)
    val detailGates = mutableMapOf<String, CompletableDeferred<AppResult<CalculationRecord>>>()

    override fun observeOwnedCalculations(filter: CalculationFilter): Flow<List<CalculationRecord>> =
        ownedFlow.map { items ->
            val query = filter.searchTerm.trim()
            val filtered = if (query.isEmpty()) {
                items
            } else {
                items.filter {
                    it.name.contains(query, ignoreCase = true) ||
                        (it.mapName?.contains(query, ignoreCase = true) == true)
                }
            }
            when (filter.sortBy) {
                CalculationSortBy.NEWEST -> filtered.sortedByDescending { it.updatedAt }
                CalculationSortBy.OLDEST -> filtered.sortedBy { it.updatedAt }
                CalculationSortBy.NAME_ASC -> filtered.sortedBy { it.name.lowercase() }
                CalculationSortBy.NAME_DESC -> filtered.sortedByDescending { it.name.lowercase() }
            }
        }

    override fun observeSharedWithMe(): Flow<List<CalculationRecord>> = sharedFlow

    override fun observeMeasurementStats(): Flow<MeasurementStats?> = statsFlow

    override suspend fun refreshOwnedCalculations(
        page: Int,
        limit: Int,
        searchTerm: String?,
        sortBy: CalculationSortBy,
    ): AppResult<Unit> {
        refreshOwnedCalls++
        return nextRefreshOwnedResult
    }

    override suspend fun refreshSharedWithMe(
        page: Int,
        limit: Int,
        searchTerm: String?,
        sortBy: CalculationSortBy,
    ): AppResult<Unit> {
        refreshSharedCalls++
        return AppResult.Success(Unit)
    }

    override suspend fun refreshMeasurementStats(): AppResult<MeasurementStats> {
        refreshStatsCalls++
        val stats = MeasurementStats(
            userId = "user-1",
            plotsCompleted = 4,
            calculationsCount = ownedFlow.value.size,
            lastActivityAt = "2026-12-01T10:00:00Z",
        )
        statsFlow.value = stats
        return AppResult.Success(stats)
    }

    override suspend fun incrementPlotCount(): AppResult<MeasurementStats> =
        error("Unused in CalculationsViewModelTest")

    override suspend fun getCalculationDetail(localOrServerId: String): AppResult<CalculationRecord> {
        detailGates[localOrServerId]?.let { return it.await() }
        val match = (ownedFlow.value + sharedFlow.value).firstOrNull {
            it.localId == localOrServerId || it.serverId == localOrServerId
        }
        return if (match != null) AppResult.Success(match) else AppResult.Error(AppError.NotFound())
    }

    override suspend fun createCalculation(input: CreateCalculationInput): AppResult<CalculationRecord> =
        error("Unused in CalculationsViewModelTest")

    override suspend fun updateCalculation(
        localId: String,
        input: UpdateCalculationInput,
    ): AppResult<CalculationRecord> {
        updateCalls += localId to input
        nextUpdateResult?.let { return it }
        val existing = ownedFlow.value.first { it.localId == localId }
        val updated = existing.copy(
            name = input.name ?: existing.name,
            mapName = if (input.clearMapName) null else (input.mapName ?: existing.mapName),
        )
        ownedFlow.value = ownedFlow.value.map { if (it.localId == localId) updated else it }
        return AppResult.Success(updated)
    }

    override suspend fun deleteCalculation(localId: String): AppResult<Unit> {
        deletedLocalIds += localId
        if (nextDeleteResult is AppResult.Error) return nextDeleteResult
        ownedFlow.value = ownedFlow.value.filterNot { it.localId == localId }
        return nextDeleteResult
    }

    override suspend fun searchShareRecipients(query: String): AppResult<List<ShareUser>> =
        AppResult.Success(emptyList())

    override suspend fun getCalculationShares(serverId: String): AppResult<List<CalculationShare>> =
        AppResult.Success(emptyList())

    override suspend fun shareCalculation(serverId: String, recipientId: String): AppResult<CalculationShare> =
        error("Unused in CalculationsViewModelTest")

    override suspend fun revokeCalculationShare(serverId: String, recipientId: String): AppResult<Unit> {
        revokedShares += serverId to recipientId
        sharedFlow.value = sharedFlow.value.filterNot { it.serverId == serverId }
        return AppResult.Success(Unit)
    }

    override fun triggerManualSync() {
        manualSyncCount++
    }
}
