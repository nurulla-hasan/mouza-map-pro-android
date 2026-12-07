package com.mouzamappro.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mouzamappro.app.version.AppUpdateState
import com.mouzamappro.app.version.AppVersionComparator
import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.common.SessionEvent
import com.mouzamappro.core.common.SessionEventBus
import com.mouzamappro.core.database.dao.PendingMutationDao
import com.mouzamappro.core.designsystem.theme.MmpThemeMode
import com.mouzamappro.core.network.AppConfigRemoteDataSource
import com.mouzamappro.core.offline.NetworkMonitor
import com.mouzamappro.core.offline.OfflineSyncScheduler
import com.mouzamappro.core.offline.SessionData
import com.mouzamappro.core.offline.SessionStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Root UI state for the Mouza Map Pro application shell. */
data class MainUiState(
    val themeMode: MmpThemeMode = MmpThemeMode.System,
    val isOnline: Boolean = true,
    val pendingSyncCount: Int = 0,
    val updateState: AppUpdateState = AppUpdateState.None,
    val isAuthenticated: Boolean = false,
    val isPro: Boolean = false,
    val userName: String? = null,
)

/** One-shot shell effects observed by [com.mouzamappro.app.navigation.MmpAppShell]. */
sealed interface MainEffect {
    data class ShowSessionRevoked(val messageBn: String) : MainEffect
}

@HiltViewModel
class MainViewModel @Inject constructor(
    private val sessionStore: SessionStore,
    networkMonitor: NetworkMonitor,
    private val appConfigRemoteDataSource: AppConfigRemoteDataSource,
    private val sessionEventBus: SessionEventBus,
    pendingMutationDao: PendingMutationDao,
    private val offlineSyncScheduler: OfflineSyncScheduler,
) : ViewModel() {

    private val _updateState = MutableStateFlow<AppUpdateState>(AppUpdateState.None)
    private val _effects = Channel<MainEffect>(Channel.BUFFERED)
    val effects: Flow<MainEffect> = _effects.receiveAsFlow()

    val uiState: StateFlow<MainUiState> = combine(
        sessionStore.sessionFlow,
        networkMonitor.isOnline,
        pendingMutationDao.observePendingCount(),
        _updateState,
    ) { session, isOnline, pendingCount, updateState ->
        MainUiState(
            themeMode = session.themeMode.toMmpThemeMode(),
            isOnline = isOnline,
            pendingSyncCount = pendingCount,
            updateState = updateState,
            isAuthenticated = session.isAuthenticated,
            isPro = session.isSubscribed,
            userName = session.userName,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000L),
        initialValue = MainUiState(),
    )

    init {
        offlineSyncScheduler.schedulePeriodicBroadcastCheck()
        checkAppVersion()
        observeSessionEvents()
    }

    fun onThemeModeSelected(mode: MmpThemeMode) {
        viewModelScope.launch {
            sessionStore.updateThemeMode(mode.toSessionThemeMode())
        }
    }

    fun onDismissOptionalUpdate() {
        if (_updateState.value is AppUpdateState.OptionalUpdate) {
            _updateState.value = AppUpdateState.None
        }
    }

    fun onTriggerSync() {
        offlineSyncScheduler.enqueueImmediateSync()
    }

    private fun checkAppVersion() {
        viewModelScope.launch {
            when (val result = appConfigRemoteDataSource.getVersionConfig()) {
                is AppResult.Success -> {
                    _updateState.value = AppVersionComparator.evaluateUpdate(
                        currentVersion = BuildConfig.VERSION_NAME,
                        config = result.data,
                    )
                }
                is AppResult.Error -> {
                    // Fail open silently on startup network error so offline usage is never blocked.
                }
            }
        }
    }

    private fun observeSessionEvents() {
        viewModelScope.launch {
            sessionEventBus.events.collect { event ->
                when (event) {
                    is SessionEvent.SessionRevoked -> {
                        _effects.send(MainEffect.ShowSessionRevoked(event.messageBn))
                    }
                }
            }
        }
    }

    private fun String.toMmpThemeMode(): MmpThemeMode = when (this) {
        SessionData.THEME_LIGHT -> MmpThemeMode.Light
        SessionData.THEME_DARK -> MmpThemeMode.Dark
        else -> MmpThemeMode.System
    }

    private fun MmpThemeMode.toSessionThemeMode(): String = when (this) {
        MmpThemeMode.Light -> SessionData.THEME_LIGHT
        MmpThemeMode.Dark -> SessionData.THEME_DARK
        MmpThemeMode.System -> SessionData.THEME_SYSTEM
    }
}
