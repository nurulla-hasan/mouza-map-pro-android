package com.mouzamappro.feature.calculation.presentation

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.mouzamappro.core.common.AppError
import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.common.toBengaliMessage
import com.mouzamappro.core.offline.NetworkMonitor
import com.mouzamappro.feature.calculation.domain.CalculationFilter
import com.mouzamappro.feature.calculation.domain.CalculationRecord
import com.mouzamappro.feature.calculation.domain.CalculationRepository
import com.mouzamappro.feature.calculation.domain.CalculationShare
import com.mouzamappro.feature.calculation.domain.CalculationSortBy
import com.mouzamappro.feature.calculation.domain.CreateCalculationInput
import com.mouzamappro.feature.calculation.domain.MeasurementStats
import com.mouzamappro.feature.calculation.domain.ShareUser
import com.mouzamappro.feature.calculation.domain.UpdateCalculationInput
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.launch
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
class ShareCalculationViewModelTest {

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
    fun `opening sheet loads active shares from repository`() = runTest(testDispatcher) {
        val existingShare = sampleShare(
            shareId = "sh-1",
            recipient = ShareUser("u2", "করিম উদ্দিন", "karim@example.com"),
        )
        val repo = FakeShareCalculationRepository(
            initialShares = listOf(existingShare),
        )
        val vm = ShareCalculationViewModel(
            repository = repo,
            networkMonitor = FakeShareNetworkMonitor(initialOnline = true),
        )
        val job = backgroundScope.launch { vm.uiState.collect() }

        vm.openForCalculation(sampleRecord())
        advanceUntilIdle()

        assertThat(repo.getSharesCalls).containsExactly("srv-1")
        assertThat(vm.uiState.value.calculation?.serverId).isEqualTo("srv-1")
        assertThat(vm.uiState.value.isLoadingShares).isFalse()
        assertThat(vm.uiState.value.shares).containsExactly(existingShare)
        assertThat(vm.uiState.value.sharedRecipientIds).containsExactly("u2")

        job.cancel()
    }

    @Test
    fun `search query under 2 chars does not hit network and shows 1-char hint`() =
        runTest(testDispatcher) {
            val repo = FakeShareCalculationRepository()
            val vm = ShareCalculationViewModel(
                repository = repo,
                networkMonitor = FakeShareNetworkMonitor(initialOnline = true),
            )
            val job = backgroundScope.launch { vm.uiState.collect() }

            vm.openForCalculation(sampleRecord())
            advanceUntilIdle()

            vm.onSearchQueryChange("ক")
            advanceTimeBy(400L)
            advanceUntilIdle()

            assertThat(repo.searchCalls).isEmpty()
            assertThat(vm.uiState.value.showShortQueryHint).isTrue()
            assertThat(vm.uiState.value.isSearchActive).isFalse()
            assertThat(vm.uiState.value.candidates).isEmpty()

            vm.onSearchQueryChange("   ")
            advanceTimeBy(400L)
            advanceUntilIdle()

            assertThat(repo.searchCalls).isEmpty()
            assertThat(vm.uiState.value.showShortQueryHint).isFalse()

            job.cancel()
        }

    @Test
    fun `dismiss and openForCalculation cancel in-flight share and revoke jobs without leaking effects`() =
        runTest(testDispatcher) {
            val recipient = ShareUser("u7", "নাদিয়া", "nadia@example.com")
            val existingShare = sampleShare(shareId = "sh-7", recipient = recipient)
            val shareGate = CompletableDeferred<AppResult<CalculationShare>>()
            val revokeGate = CompletableDeferred<AppResult<Unit>>()

            val repo = FakeShareCalculationRepository(
                initialShares = listOf(existingShare),
                shareGate = shareGate,
                revokeGate = revokeGate,
            )
            val vm = ShareCalculationViewModel(
                repository = repo,
                networkMonitor = FakeShareNetworkMonitor(initialOnline = true),
            )
            val job = backgroundScope.launch { vm.uiState.collect() }

            vm.effects.test {
                // Start shareWith on srv-1, then switch to srv-2 before share completes
                val candidate = ShareUser("u8", "হাসান", "hasan@example.com")
                vm.openForCalculation(sampleRecord(localId = "loc-1", serverId = "srv-1"))
                advanceUntilIdle()
                vm.shareWith(candidate)
                advanceUntilIdle()
                assertThat(vm.uiState.value.sharingUserId).isEqualTo("u8")

                vm.openForCalculation(sampleRecord(localId = "loc-2", serverId = "srv-2"))
                advanceUntilIdle()
                assertThat(vm.uiState.value.calculation?.serverId).isEqualTo("srv-2")
                assertThat(vm.uiState.value.sharingUserId).isNull()

                // Completing the old gate must not emit ShareCountChanged or ShowSnackbar
                shareGate.complete(
                    AppResult.Success(sampleShare(shareId = "sh-8", recipient = candidate)),
                )
                advanceUntilIdle()
                expectNoEvents()

                // Start revokeShare on srv-2, then dismiss before revoke completes
                vm.revokeShare(existingShare)
                advanceUntilIdle()
                assertThat(vm.uiState.value.revokingRecipientId).isEqualTo(recipient.id)

                vm.dismiss()
                advanceUntilIdle()
                assertThat(vm.uiState.value.calculation).isNull()
                assertThat(vm.uiState.value.revokingRecipientId).isNull()

                revokeGate.complete(AppResult.Error(AppError.ServerError(500)))
                advanceUntilIdle()
                expectNoEvents()

                cancelAndIgnoreRemainingEvents()
            }

            job.cancel()
        }

    @Test
    fun `search query at least 2 chars debounces 300ms and populates candidates`() =
        runTest(testDispatcher) {
            val candidate = ShareUser("u3", "রহিম মিয়া", "rahim@example.com")
            val repo = FakeShareCalculationRepository(
                searchResults = listOf(candidate),
            )
            val vm = ShareCalculationViewModel(
                repository = repo,
                networkMonitor = FakeShareNetworkMonitor(initialOnline = true),
            )
            val job = backgroundScope.launch { vm.uiState.collect() }

            vm.openForCalculation(sampleRecord())
            advanceUntilIdle()

            vm.onSearchQueryChange("রহ")
            advanceTimeBy(299L)
            assertThat(repo.searchCalls).isEmpty()

            advanceTimeBy(1L)
            advanceUntilIdle()

            assertThat(repo.searchCalls).containsExactly("রহ")
            assertThat(vm.uiState.value.debouncedQuery).isEqualTo("রহ")
            assertThat(vm.uiState.value.isSearching).isFalse()
            assertThat(vm.uiState.value.candidates).containsExactly(candidate)

            job.cancel()
        }

    @Test
    fun `shareWith adds share, updates sharedRecipientIds, and emits count and snackbar effects`() =
        runTest(testDispatcher) {
            val recipient = ShareUser("u4", "সালমা আক্তার", "salma@example.com")
            val createdShare = sampleShare(shareId = "sh-4", recipient = recipient)
            val repo = FakeShareCalculationRepository(
                nextShareResult = AppResult.Success(createdShare),
            )
            val vm = ShareCalculationViewModel(
                repository = repo,
                networkMonitor = FakeShareNetworkMonitor(initialOnline = true),
            )
            val job = backgroundScope.launch { vm.uiState.collect() }

            vm.openForCalculation(sampleRecord())
            advanceUntilIdle()

            vm.effects.test {
                vm.shareWith(recipient)
                advanceUntilIdle()

                assertThat(repo.shareCalls).containsExactly("srv-1" to "u4")
                assertThat(vm.uiState.value.shares).containsExactly(createdShare)
                assertThat(vm.uiState.value.sharedRecipientIds).containsExactly("u4")
                assertThat(vm.uiState.value.sharingUserId).isNull()

                assertThat(awaitItem()).isEqualTo(
                    ShareCalculationEffect.ShareCountChanged(serverId = "srv-1", count = 1),
                )
                assertThat(awaitItem()).isEqualTo(
                    ShareCalculationEffect.ShowSnackbar(
                        messageBn = "সালমা আক্তার-এর সাথে প্রজেক্টটি শেয়ার করা হয়েছে।",
                        isError = false,
                    ),
                )
                cancelAndIgnoreRemainingEvents()
            }

            job.cancel()
        }

    @Test
    fun `revokeShare removes share and emits count and snackbar effects`() =
        runTest(testDispatcher) {
            val recipient = ShareUser("u2", "করিম উদ্দিন", "karim@example.com")
            val existingShare = sampleShare(shareId = "sh-1", recipient = recipient)
            val repo = FakeShareCalculationRepository(
                initialShares = listOf(existingShare),
            )
            val vm = ShareCalculationViewModel(
                repository = repo,
                networkMonitor = FakeShareNetworkMonitor(initialOnline = true),
            )
            val job = backgroundScope.launch { vm.uiState.collect() }

            vm.openForCalculation(sampleRecord())
            advanceUntilIdle()
            assertThat(vm.uiState.value.shares).hasSize(1)

            vm.effects.test {
                vm.revokeShare(existingShare)
                advanceUntilIdle()

                assertThat(repo.revokeCalls).containsExactly("srv-1" to "u2")
                assertThat(vm.uiState.value.shares).isEmpty()
                assertThat(vm.uiState.value.revokingRecipientId).isNull()

                assertThat(awaitItem()).isEqualTo(
                    ShareCalculationEffect.ShareCountChanged(serverId = "srv-1", count = 0),
                )
                assertThat(awaitItem()).isEqualTo(
                    ShareCalculationEffect.ShowSnackbar(
                        messageBn = "করিম উদ্দিন-এর অ্যাক্সেস বাতিল করা হয়েছে।",
                        isError = false,
                    ),
                )
                cancelAndIgnoreRemainingEvents()
            }

            job.cancel()
        }

    @Test
    fun `offline mode blocks remote share, lookup, and revoke calls cleanly`() =
        runTest(testDispatcher) {
            val recipient = ShareUser("u5", "তারেক", "tarek@example.com")
            val share = sampleShare(shareId = "sh-5", recipient = recipient)
            val repo = FakeShareCalculationRepository()
            val network = FakeShareNetworkMonitor(initialOnline = false)
            val vm = ShareCalculationViewModel(
                repository = repo,
                networkMonitor = network,
            )
            val job = backgroundScope.launch { vm.uiState.collect() }

            vm.openForCalculation(sampleRecord())
            advanceUntilIdle()
            assertThat(repo.getSharesCalls).isEmpty()
            assertThat(vm.uiState.value.isOnline).isFalse()

            vm.onSearchQueryChange("তারেক")
            advanceTimeBy(400L)
            advanceUntilIdle()
            assertThat(repo.searchCalls).isEmpty()

            vm.effects.test {
                vm.shareWith(recipient)
                assertThat(repo.shareCalls).isEmpty()
                assertThat(awaitItem()).isEqualTo(
                    ShareCalculationEffect.ShowSnackbar(
                        messageBn = ShareCalculationViewModel.OFFLINE_NOTICE_BN,
                        isError = true,
                    ),
                )

                vm.revokeShare(share)
                assertThat(repo.revokeCalls).isEmpty()
                assertThat(awaitItem()).isEqualTo(
                    ShareCalculationEffect.ShowSnackbar(
                        messageBn = ShareCalculationViewModel.OFFLINE_NOTICE_BN,
                        isError = true,
                    ),
                )

                cancelAndIgnoreRemainingEvents()
            }

            job.cancel()
        }

    @Test
    fun `errors from load, search, share, and revoke surface Bengali error messages`() =
        runTest(testDispatcher) {
            val recipient = ShareUser("u6", "জামাল", "jamal@example.com")
            val share = sampleShare(shareId = "sh-6", recipient = recipient)
            val loadError = AppError.ServerError(500)
            val searchError = AppError.NetworkError()
            val shareError = AppError.Conflict("ALREADY_SHARED")
            val revokeError = AppError.Forbidden()

            val repo = FakeShareCalculationRepository(
                nextGetSharesResult = AppResult.Error(loadError),
                nextSearchResult = AppResult.Error(searchError),
                nextShareResult = AppResult.Error(shareError),
                nextRevokeResult = AppResult.Error(revokeError),
            )
            val vm = ShareCalculationViewModel(
                repository = repo,
                networkMonitor = FakeShareNetworkMonitor(initialOnline = true),
            )
            val job = backgroundScope.launch { vm.uiState.collect() }

            vm.openForCalculation(sampleRecord())
            advanceUntilIdle()
            assertThat(vm.uiState.value.sharesErrorBn).isEqualTo(loadError.toBengaliMessage())

            vm.onSearchQueryChange("জাম")
            advanceTimeBy(350L)
            advanceUntilIdle()
            assertThat(vm.uiState.value.searchErrorBn).isEqualTo(searchError.toBengaliMessage())

            vm.effects.test {
                vm.shareWith(recipient)
                advanceUntilIdle()
                assertThat(awaitItem()).isEqualTo(
                    ShareCalculationEffect.ShowSnackbar(
                        messageBn = shareError.toBengaliMessage(),
                        isError = true,
                    ),
                )

                vm.revokeShare(share)
                advanceUntilIdle()
                assertThat(awaitItem()).isEqualTo(
                    ShareCalculationEffect.ShowSnackbar(
                        messageBn = revokeError.toBengaliMessage(),
                        isError = true,
                    ),
                )

                cancelAndIgnoreRemainingEvents()
            }

            job.cancel()
        }

    private fun sampleRecord(
        localId: String = "loc-1",
        serverId: String? = "srv-1",
    ) = CalculationRecord(
        localId = localId,
        serverId = serverId,
        name = "দাগ ১০১ - উত্তর পাড়া",
        mapName = "মৌজা_সিট_০৪.jpg",
        createdAt = 1_000L,
        updatedAt = 2_000L,
    )

    private fun sampleShare(
        shareId: String,
        recipient: ShareUser,
    ) = CalculationShare(
        id = shareId,
        calculationId = "srv-1",
        ownerId = "owner-1",
        recipientId = recipient.id,
        permission = "VIEW",
        createdAt = "2026-12-01T10:00:00Z",
        recipient = recipient,
    )
}

private class FakeShareNetworkMonitor(initialOnline: Boolean) : NetworkMonitor {
    private val state = MutableStateFlow(initialOnline)
    override val isOnline: StateFlow<Boolean> = state
}

private class FakeShareCalculationRepository(
    initialShares: List<CalculationShare> = emptyList(),
    private val searchResults: List<ShareUser> = emptyList(),
    private val nextGetSharesResult: AppResult<List<CalculationShare>>? = null,
    private val nextSearchResult: AppResult<List<ShareUser>>? = null,
    private val nextShareResult: AppResult<CalculationShare>? = null,
    private val nextRevokeResult: AppResult<Unit> = AppResult.Success(Unit),
    private val shareGate: CompletableDeferred<AppResult<CalculationShare>>? = null,
    private val revokeGate: CompletableDeferred<AppResult<Unit>>? = null,
) : CalculationRepository {

    private var shares = initialShares

    val getSharesCalls = mutableListOf<String>()
    val searchCalls = mutableListOf<String>()
    val shareCalls = mutableListOf<Pair<String, String>>()
    val revokeCalls = mutableListOf<Pair<String, String>>()

    override suspend fun getCalculationShares(serverId: String): AppResult<List<CalculationShare>> {
        getSharesCalls += serverId
        return nextGetSharesResult ?: AppResult.Success(shares)
    }

    override suspend fun searchShareRecipients(query: String): AppResult<List<ShareUser>> {
        searchCalls += query
        return nextSearchResult ?: AppResult.Success(searchResults)
    }

    override suspend fun shareCalculation(
        serverId: String,
        recipientId: String,
    ): AppResult<CalculationShare> {
        shareCalls += serverId to recipientId
        shareGate?.let { return it.await() }
        return nextShareResult ?: AppResult.Error(AppError.Unknown())
    }

    override suspend fun revokeCalculationShare(
        serverId: String,
        recipientId: String,
    ): AppResult<Unit> {
        revokeCalls += serverId to recipientId
        revokeGate?.let { return it.await() }
        if (nextRevokeResult is AppResult.Success) {
            shares = shares.filterNot { it.recipient.id == recipientId }
        }
        return nextRevokeResult
    }

    override fun observeOwnedCalculations(filter: CalculationFilter): Flow<List<CalculationRecord>> =
        emptyFlow()

    override fun observeSharedWithMe(): Flow<List<CalculationRecord>> = emptyFlow()

    override fun observeMeasurementStats(): Flow<MeasurementStats?> = emptyFlow()

    override suspend fun refreshOwnedCalculations(
        page: Int,
        limit: Int,
        searchTerm: String?,
        sortBy: CalculationSortBy,
    ): AppResult<Unit> = AppResult.Success(Unit)

    override suspend fun refreshSharedWithMe(
        page: Int,
        limit: Int,
        searchTerm: String?,
        sortBy: CalculationSortBy,
    ): AppResult<Unit> = AppResult.Success(Unit)

    override suspend fun refreshMeasurementStats(): AppResult<MeasurementStats> =
        error("Unused")

    override suspend fun incrementPlotCount(): AppResult<MeasurementStats> = error("Unused")

    override suspend fun getCalculationDetail(localOrServerId: String): AppResult<CalculationRecord> =
        error("Unused")

    override suspend fun createCalculation(input: CreateCalculationInput): AppResult<CalculationRecord> =
        error("Unused")

    override suspend fun updateCalculation(
        localId: String,
        input: UpdateCalculationInput,
    ): AppResult<CalculationRecord> = error("Unused")

    override suspend fun deleteCalculation(localId: String): AppResult<Unit> = error("Unused")

    override fun triggerManualSync() = Unit
}
