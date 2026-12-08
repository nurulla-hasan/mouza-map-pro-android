package com.mouzamappro.feature.broadcast.presentation

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.mouzamappro.core.common.AppError
import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.common.toBengaliMessage
import com.mouzamappro.feature.broadcast.domain.BroadcastAnnouncement
import com.mouzamappro.feature.broadcast.domain.BroadcastRepository
import com.mouzamappro.feature.broadcast.domain.BroadcastType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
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
class BroadcastViewModelTest {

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
    fun `observes active broadcasts and unseen count and supports markSeen, markAllSeen, and dismiss`() =
        runTest(testDispatcher) {
            val initialItems = listOf(
                sampleAnnouncement(id = "b-1", type = BroadcastType.PROMO, isSeen = false),
                sampleAnnouncement(id = "b-2", type = BroadcastType.INFO, isSeen = false),
            )
            val repository = FakeBroadcastRepository(initialItems)
            val viewModel = BroadcastViewModel(repository)

            val collectJob = backgroundScope.launch {
                viewModel.uiState.collect()
            }
            advanceUntilIdle()

            assertThat(viewModel.uiState.value.broadcasts).hasSize(2)
            assertThat(viewModel.uiState.value.unseenCount).isEqualTo(2)

            viewModel.markSeen("b-1")
            advanceUntilIdle()
            assertThat(repository.seenIds).containsExactly("b-1")
            assertThat(viewModel.uiState.value.unseenCount).isEqualTo(1)
            assertThat(viewModel.uiState.value.broadcasts.first { it.id == "b-1" }.isSeen).isTrue()

            viewModel.markAllSeen()
            advanceUntilIdle()
            assertThat(repository.markAllSeenCalls).isEqualTo(1)
            assertThat(viewModel.uiState.value.unseenCount).isEqualTo(0)

            viewModel.dismiss("b-1")
            advanceUntilIdle()
            assertThat(repository.dismissedIds).containsExactly("b-1")
            assertThat(viewModel.uiState.value.broadcasts.map { it.id }).containsExactly("b-2")

            collectJob.cancel()
        }

    @Test
    fun `refresh error sets Bengali errorMessageBn and emits error snackbar effect`() =
        runTest(testDispatcher) {
            val repository = FakeBroadcastRepository(emptyList()).apply {
                nextRefreshResult = AppResult.Error(AppError.NetworkError())
            }
            val viewModel = BroadcastViewModel(repository)
            val expectedMessage = AppError.NetworkError().toBengaliMessage()

            val collectJob = backgroundScope.launch {
                viewModel.uiState.collect()
            }
            advanceUntilIdle()

            viewModel.effects.test {
                viewModel.refresh()
                advanceUntilIdle()

                val effect = awaitItem()
                assertThat(effect).isEqualTo(
                    BroadcastEffect.ShowSnackbar(
                        messageBn = expectedMessage,
                        isError = true,
                    ),
                )
                cancelAndIgnoreRemainingEvents()
            }

            assertThat(viewModel.uiState.value.isRefreshing).isFalse()
            assertThat(viewModel.uiState.value.errorMessageBn).isEqualTo(expectedMessage)

            collectJob.cancel()
        }

    @Test
    fun `openActionUrl marks seen and emits OpenExternalUrl only for valid http or https urls`() =
        runTest(testDispatcher) {
            val validPromo = sampleAnnouncement(
                id = "b-valid",
                type = BroadcastType.PROMO,
                actionUrl = "https://mouzamappro.com/pricing",
            )
            val invalidUrlItem = sampleAnnouncement(
                id = "b-invalid",
                type = BroadcastType.WARNING,
                actionUrl = "javascript:alert(1)",
            )
            val blankUrlItem = sampleAnnouncement(
                id = "b-blank",
                type = BroadcastType.INFO,
                actionUrl = "   ",
            )
            val repository = FakeBroadcastRepository(listOf(validPromo, invalidUrlItem, blankUrlItem))
            val viewModel = BroadcastViewModel(repository)

            viewModel.effects.test {
                viewModel.openActionUrl(validPromo)
                advanceUntilIdle()
                assertThat(awaitItem()).isEqualTo(
                    BroadcastEffect.OpenExternalUrl("https://mouzamappro.com/pricing"),
                )

                viewModel.openActionUrl(invalidUrlItem)
                viewModel.openActionUrl(blankUrlItem)
                advanceUntilIdle()
                expectNoEvents()
            }

            assertThat(repository.seenIds).containsExactly("b-valid", "b-invalid", "b-blank")
        }

    private fun sampleAnnouncement(
        id: String,
        type: BroadcastType,
        actionUrl: String? = null,
        isSeen: Boolean = false,
        isDismissed: Boolean = false,
    ): BroadcastAnnouncement = BroadcastAnnouncement(
        id = id,
        title = "শিরোনাম $id",
        message = "বিস্তারিত বার্তা $id",
        type = type,
        actionUrl = actionUrl,
        publishedAtEpochMs = 1_700_000_000_000L,
        expiresAtEpochMs = null,
        isSeen = isSeen,
        isDismissed = isDismissed,
    )

    private class FakeBroadcastRepository(
        initialItems: List<BroadcastAnnouncement>,
    ) : BroadcastRepository {
        private val itemsFlow = MutableStateFlow(initialItems)

        val seenIds = mutableListOf<String>()
        val dismissedIds = mutableListOf<String>()
        var markAllSeenCalls: Int = 0
        var nextRefreshResult: AppResult<List<BroadcastAnnouncement>> = AppResult.Success(emptyList())

        override fun observeActiveBroadcasts(): Flow<List<BroadcastAnnouncement>> =
            itemsFlow.map { items -> items.filterNot { it.isDismissed } }

        override fun observeUnseenCount(): Flow<Int> =
            itemsFlow.map { items -> items.count { !it.isSeen && !it.isDismissed } }

        override suspend fun refreshBroadcasts(): AppResult<List<BroadcastAnnouncement>> =
            nextRefreshResult

        override suspend fun markSeen(id: String) {
            seenIds.add(id)
            itemsFlow.value = itemsFlow.value.map { item ->
                if (item.id == id) item.copy(isSeen = true) else item
            }
        }

        override suspend fun markAllSeen() {
            markAllSeenCalls += 1
            itemsFlow.value = itemsFlow.value.map { item ->
                item.copy(isSeen = true)
            }
        }

        override suspend fun dismiss(id: String) {
            dismissedIds.add(id)
            itemsFlow.value = itemsFlow.value.map { item ->
                if (item.id == id) item.copy(isDismissed = true) else item
            }
        }
    }
}
