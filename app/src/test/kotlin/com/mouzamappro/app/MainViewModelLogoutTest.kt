package com.mouzamappro.app

import com.google.common.truth.Truth.assertThat
import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.common.SessionEvent
import com.mouzamappro.core.common.SessionEventBus
import com.mouzamappro.core.database.dao.PendingMutationDao
import com.mouzamappro.core.network.AppConfigRemoteDataSource
import com.mouzamappro.core.network.AppVersionConfigDto
import com.mouzamappro.core.offline.NetworkMonitor
import com.mouzamappro.core.offline.OfflineSyncScheduler
import com.mouzamappro.core.offline.SessionData
import com.mouzamappro.core.offline.SessionStore
import com.mouzamappro.feature.auth.data.GoogleAuthCallbackCoordinator
import com.mouzamappro.feature.auth.domain.AuthRepository
import com.mouzamappro.feature.auth.domain.LogoutResult
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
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
class MainViewModelLogoutTest {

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
    fun `safe logout guard shows dialog when pending mutations exist and supports sync or force`() =
        runTest(testDispatcher) {
            val sessionStore = mockk<SessionStore>(relaxed = true)
            every { sessionStore.sessionFlow } returns MutableStateFlow(
                SessionData(accessToken = "token", userName = "করিম"),
            )
            val networkMonitor = mockk<NetworkMonitor>()
            every { networkMonitor.isOnline } returns MutableStateFlow(true)
            val appConfigRemoteDataSource = mockk<AppConfigRemoteDataSource>()
            coEvery { appConfigRemoteDataSource.getVersionConfig() } returns AppResult.Success(
                AppVersionConfigDto(latestVersion = "2.0.0", minVersion = "2.0.0"),
            )
            val sessionEventBus = mockk<SessionEventBus>()
            every { sessionEventBus.events } returns MutableSharedFlow<SessionEvent>()
            val pendingMutationDao = mockk<PendingMutationDao>()
            every { pendingMutationDao.observePendingCount() } returns MutableStateFlow(2)
            val syncScheduler = mockk<OfflineSyncScheduler>(relaxed = true)
            val authRepository = mockk<AuthRepository>()
            coEvery { authRepository.logout(force = false) } returns AppResult.Success(
                LogoutResult.BlockedByPendingSync(
                    pendingCount = 2,
                    messageBn = "অপেক্ষমাণ হিসাব রয়েছে",
                ),
            )
            coEvery { authRepository.logout(force = true) } returns AppResult.Success(
                LogoutResult.LoggedOut,
            )

            val viewModel = MainViewModel(
                sessionStore = sessionStore,
                networkMonitor = networkMonitor,
                appConfigRemoteDataSource = appConfigRemoteDataSource,
                sessionEventBus = sessionEventBus,
                pendingMutationDao = pendingMutationDao,
                offlineSyncScheduler = syncScheduler,
                authRepository = authRepository,
                googleAuthCallbackCoordinator = GoogleAuthCallbackCoordinator(),
            )

            val collectJob = backgroundScope.launch {
                viewModel.uiState.collect()
            }
            advanceUntilIdle()

            // Step 1: Request logout when pendingCount > 0 -> opens SafeLogoutDialog
            viewModel.onLogoutRequested()
            advanceUntilIdle()
            assertThat(viewModel.uiState.value.logoutPendingCount).isEqualTo(2)
            coVerify(exactly = 1) { authRepository.logout(force = false) }

            // Step 2: User chooses "সিঙ্ক করে লগআউট" -> triggers immediate sync & dismisses dialog
            viewModel.onSyncAndLogout()
            advanceUntilIdle()
            verify(exactly = 1) { syncScheduler.enqueueImmediateSync() }
            assertThat(viewModel.uiState.value.logoutPendingCount).isNull()

            // Step 3: User requests logout again and chooses "সিঙ্ক ছাড়াই লগআউট" -> force logout
            viewModel.onLogoutRequested()
            advanceUntilIdle()
            assertThat(viewModel.uiState.value.logoutPendingCount).isEqualTo(2)

            viewModel.onForceLogout()
            advanceUntilIdle()
            coVerify(exactly = 1) { authRepository.logout(force = true) }
            assertThat(viewModel.uiState.value.logoutPendingCount).isNull()

            collectJob.cancel()
        }
}
