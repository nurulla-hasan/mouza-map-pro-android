package com.mouzamappro.core.offline

import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Test

class OfflineSyncCoordinatorTest {

    @Test
    fun `offline returns RetryLater without invoking handlers`() = runTest {
        var invoked = false
        val handler = object : OfflineMutationSyncHandler {
            override suspend fun drainPendingMutations(): SyncDrainResult {
                invoked = true
                return SyncDrainResult.Synced
            }
        }

        val result = executeSync(isOnline = false, handlers = setOf(handler))

        assertThat(result).isEqualTo(SyncDrainResult.RetryLater)
        assertThat(invoked).isFalse()
    }

    @Test
    fun `online with all Synced returns Synced`() = runTest {
        val h1 = object : OfflineMutationSyncHandler {
            override suspend fun drainPendingMutations(): SyncDrainResult = SyncDrainResult.Synced
        }
        val h2 = object : OfflineMutationSyncHandler {
            override suspend fun drainPendingMutations(): SyncDrainResult = SyncDrainResult.Synced
        }

        val result = executeSync(isOnline = true, handlers = setOf(h1, h2))

        assertThat(result).isEqualTo(SyncDrainResult.Synced)
    }

    @Test
    fun `online with any RetryLater invokes all handlers and returns RetryLater`() = runTest {
        val calls = mutableListOf<String>()
        val h1 = object : OfflineMutationSyncHandler {
            override suspend fun drainPendingMutations(): SyncDrainResult {
                calls += "h1"
                return SyncDrainResult.RetryLater
            }
        }
        val h2 = object : OfflineMutationSyncHandler {
            override suspend fun drainPendingMutations(): SyncDrainResult {
                calls += "h2"
                return SyncDrainResult.CompletedWithFailures
            }
        }

        val result = executeSync(isOnline = true, handlers = setOf(h1, h2))

        assertThat(calls).containsExactly("h1", "h2").inOrder()
        assertThat(result).isEqualTo(SyncDrainResult.RetryLater)
    }

    @Test
    fun `online with CompletedWithFailures and no RetryLater returns CompletedWithFailures`() = runTest {
        val h1 = object : OfflineMutationSyncHandler {
            override suspend fun drainPendingMutations(): SyncDrainResult = SyncDrainResult.Synced
        }
        val h2 = object : OfflineMutationSyncHandler {
            override suspend fun drainPendingMutations(): SyncDrainResult = SyncDrainResult.CompletedWithFailures
        }

        val result = executeSync(isOnline = true, handlers = setOf(h1, h2))

        assertThat(result).isEqualTo(SyncDrainResult.CompletedWithFailures)
    }
}
