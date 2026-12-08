package com.mouzamappro.app

import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mouzamappro.app.version.AppUpdateState
import com.mouzamappro.app.version.AppVersionComparator
import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.common.SessionEvent
import com.mouzamappro.core.common.SessionEventBus
import com.mouzamappro.core.common.toBengaliMessage
import com.mouzamappro.core.database.dao.PendingMutationDao
import com.mouzamappro.core.designsystem.theme.MmpThemeMode
import com.mouzamappro.core.network.AppConfigRemoteDataSource
import com.mouzamappro.core.offline.NetworkMonitor
import com.mouzamappro.core.offline.OfflineSyncScheduler
import com.mouzamappro.core.offline.SessionData
import com.mouzamappro.core.offline.SessionStore
import com.mouzamappro.feature.auth.data.GoogleAuthCallbackCoordinator
import com.mouzamappro.feature.auth.domain.AuthRepository
import com.mouzamappro.feature.auth.domain.LogoutResult
import com.mouzamappro.feature.broadcast.domain.BroadcastAnnouncement
import com.mouzamappro.feature.broadcast.domain.BroadcastPollScheduler
import com.mouzamappro.feature.broadcast.domain.BroadcastRepository
import com.mouzamappro.feature.profile.domain.ProfileRepository
import com.mouzamappro.feature.profile.domain.UserProfile
import com.mouzamappro.feature.subscription.domain.ProAccessState
import com.mouzamappro.feature.subscription.domain.SubscriptionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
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
    val proAccessState: ProAccessState = ProAccessState(),
    val isRefreshingSubscription: Boolean = false,
    val userId: String? = null,
    val userName: String? = null,
    val userEmail: String? = null,
    val userRole: String? = null,
    val userProfile: UserProfile? = null,
    val subscriptionEndDate: String? = null,
    val isLoggingOut: Boolean = false,
    val logoutPendingCount: Int? = null,
    val unreadBroadcastCount: Int = 0,
    val latestBannerBroadcast: BroadcastAnnouncement? = null,
)

/** One-shot shell effects observed by [com.mouzamappro.app.navigation.MmpAppShell]. */
sealed interface MainEffect {
    data class ShowSessionRevoked(val messageBn: String) : MainEffect
    data class ShowSnackbar(val messageBn: String, val isError: Boolean = false) : MainEffect
    data object OpenLoginForGoogleCallback : MainEffect
}

@HiltViewModel
class MainViewModel @Inject constructor(
    private val sessionStore: SessionStore,
    private val networkMonitor: NetworkMonitor,
    private val appConfigRemoteDataSource: AppConfigRemoteDataSource,
    private val sessionEventBus: SessionEventBus,
    pendingMutationDao: PendingMutationDao,
    private val offlineSyncScheduler: OfflineSyncScheduler,
    private val authRepository: AuthRepository,
    private val googleAuthCallbackCoordinator: GoogleAuthCallbackCoordinator,
    private val subscriptionRepository: SubscriptionRepository,
    private val profileRepository: ProfileRepository,
    private val broadcastRepository: BroadcastRepository,
    private val broadcastPollScheduler: BroadcastPollScheduler,
) : ViewModel() {

    private val _updateState = MutableStateFlow<AppUpdateState>(AppUpdateState.None)
    private val _isLoggingOut = MutableStateFlow(false)
    private val _logoutPendingCount = MutableStateFlow<Int?>(null)
    private val _isRefreshingSubscription = MutableStateFlow(false)

    private val _effects = Channel<MainEffect>(Channel.BUFFERED)
    val effects: Flow<MainEffect> = _effects.receiveAsFlow()

    val uiState: StateFlow<MainUiState> = combine(
        sessionStore.sessionFlow,
        networkMonitor.isOnline,
        pendingMutationDao.observePendingCount(),
        _updateState,
        _isLoggingOut,
        _logoutPendingCount,
        subscriptionRepository.observeProAccess(),
        _isRefreshingSubscription,
        profileRepository.observeSessionProfile(),
        broadcastRepository.observeUnseenCount(),
        broadcastRepository.observeActiveBroadcasts(),
    ) { values ->
        val session = values[0] as SessionData
        val isOnline = values[1] as Boolean
        val pendingCount = values[2] as Int
        val updateState = values[3] as AppUpdateState
        val isLoggingOut = values[4] as Boolean
        val logoutPendingCount = values[5] as Int?
        val proAccess = values[6] as ProAccessState
        val isRefreshingSubscription = values[7] as Boolean
        val userProfile = values[8] as UserProfile?
        val unreadBroadcastCount = values[9] as Int
        @Suppress("UNCHECKED_CAST")
        val activeBroadcasts = values[10] as List<BroadcastAnnouncement>
        val latestBannerBroadcast = activeBroadcasts.firstOrNull { !it.isSeen && !it.isDismissed }

        MainUiState(
            themeMode = session.themeMode.toMmpThemeMode(),
            isOnline = isOnline,
            pendingSyncCount = pendingCount,
            updateState = updateState,
            isAuthenticated = session.isAuthenticated,
            isPro = proAccess.isPro,
            proAccessState = proAccess,
            isRefreshingSubscription = isRefreshingSubscription,
            userId = userProfile?.id?.takeIf { it.isNotBlank() } ?: session.userId,
            userName = userProfile?.name?.takeIf { it.isNotBlank() } ?: session.userName,
            userEmail = userProfile?.email?.takeIf { it.isNotBlank() } ?: session.userEmail,
            userRole = userProfile?.role?.takeIf { it.isNotBlank() } ?: session.userRole,
            userProfile = userProfile,
            subscriptionEndDate = session.subscriptionEndDate,
            isLoggingOut = isLoggingOut,
            logoutPendingCount = logoutPendingCount,
            unreadBroadcastCount = unreadBroadcastCount,
            latestBannerBroadcast = latestBannerBroadcast,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000L),
        initialValue = MainUiState(),
    )

    init {
        offlineSyncScheduler.schedulePeriodicBroadcastCheck()
        broadcastPollScheduler.schedulePeriodicPolling()
        checkAppVersion()
        observeSessionEvents()
        observeAuthenticatedConnectivityAndRefreshSubscription()
        observeConnectivityAndRefreshBroadcasts()
    }

    fun onDeepLinkIntent(intent: Intent?): Boolean {
        val handled = googleAuthCallbackCoordinator.handleUri(intent?.data)
        if (handled) {
            viewModelScope.launch {
                _effects.send(MainEffect.OpenLoginForGoogleCallback)
            }
        }
        return handled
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

    fun onRefreshProfileSilently() {
        viewModelScope.launch {
            if (sessionStore.currentSession().isAuthenticated && networkMonitor.isOnline.value) {
                profileRepository.getProfile()
            }
        }
    }

    fun onRefreshSubscription() {
        if (_isRefreshingSubscription.value) return
        viewModelScope.launch {
            if (!sessionStore.currentSession().isAuthenticated) {
                _effects.send(
                    MainEffect.ShowSnackbar(
                        messageBn = "সাবস্ক্রিপশন যাচাই করতে সাইন ইন করুন।",
                        isError = true,
                    ),
                )
                return@launch
            }
            if (!networkMonitor.isOnline.value) {
                _effects.send(
                    MainEffect.ShowSnackbar(
                        messageBn = "রিফ্রেশ করতে ইন্টারনেট সংযোগ প্রয়োজন।",
                        isError = true,
                    ),
                )
                return@launch
            }
            _isRefreshingSubscription.value = true
            when (val result = subscriptionRepository.refreshMySubscription()) {
                is AppResult.Success -> {
                    _isRefreshingSubscription.value = false
                    _effects.send(
                        MainEffect.ShowSnackbar(
                            messageBn = "সাবস্ক্রিপশন স্ট্যাটাস হালনাগাদ হয়েছে।",
                            isError = false,
                        ),
                    )
                }

                is AppResult.Error -> {
                    _isRefreshingSubscription.value = false
                    _effects.send(
                        MainEffect.ShowSnackbar(
                            messageBn = result.error.toBengaliMessage(),
                            isError = true,
                        ),
                    )
                }
            }
        }
    }

    fun onLogoutRequested() {
        if (_isLoggingOut.value) return
        viewModelScope.launch {
            _isLoggingOut.value = true
            when (val result = authRepository.logout(force = false)) {
                is AppResult.Success -> {
                    _isLoggingOut.value = false
                    when (val outcome = result.data) {
                        LogoutResult.LoggedOut -> {
                            _logoutPendingCount.value = null
                            _effects.send(
                                MainEffect.ShowSnackbar(
                                    messageBn = "সফলভাবে লগআউট সম্পন্ন হয়েছে।",
                                    isError = false,
                                ),
                            )
                        }

                        is LogoutResult.BlockedByPendingSync -> {
                            _logoutPendingCount.value = outcome.pendingCount
                        }
                    }
                }

                is AppResult.Error -> {
                    _isLoggingOut.value = false
                    _effects.send(
                        MainEffect.ShowSnackbar(
                            messageBn = result.error.toBengaliMessage(),
                            isError = true,
                        ),
                    )
                }
            }
        }
    }

    fun onSyncAndLogout() {
        offlineSyncScheduler.enqueueImmediateSync()
        _logoutPendingCount.value = null
        viewModelScope.launch {
            _effects.send(
                MainEffect.ShowSnackbar(
                    messageBn = "অফলাইন হিসাব সিঙ্ক শুরু হয়েছে। সিঙ্ক সম্পন্ন হলে আবার লগআউট করুন।",
                    isError = false,
                ),
            )
        }
    }

    fun onForceLogout() {
        if (_isLoggingOut.value) return
        _logoutPendingCount.value = null
        viewModelScope.launch {
            _isLoggingOut.value = true
            when (val result = authRepository.logout(force = true)) {
                is AppResult.Success -> {
                    _isLoggingOut.value = false
                    _effects.send(
                        MainEffect.ShowSnackbar(
                            messageBn = "লগআউট সম্পন্ন হয়েছে।",
                            isError = false,
                        ),
                    )
                }

                is AppResult.Error -> {
                    _isLoggingOut.value = false
                    _effects.send(
                        MainEffect.ShowSnackbar(
                            messageBn = result.error.toBengaliMessage(),
                            isError = true,
                        ),
                    )
                }
            }
        }
    }

    fun onDismissLogoutDialog() {
        _logoutPendingCount.value = null
    }

    fun onMarkBroadcastSeen(id: String) {
        viewModelScope.launch {
            broadcastRepository.markSeen(id)
        }
    }

    fun onDismissBroadcast(id: String) {
        viewModelScope.launch {
            broadcastRepository.dismiss(id)
        }
    }

    fun onRefreshBroadcasts() {
        viewModelScope.launch {
            if (networkMonitor.isOnline.value) {
                broadcastRepository.refreshBroadcasts()
            }
        }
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

    private fun observeAuthenticatedConnectivityAndRefreshSubscription() {
        viewModelScope.launch {
            combine(
                sessionStore.sessionFlow.map { it.isAuthenticated }.distinctUntilChanged(),
                networkMonitor.isOnline,
            ) { isAuthenticated, isOnline ->
                isAuthenticated && isOnline
            }
                .distinctUntilChanged()
                .collect { canRefresh ->
                    if (canRefresh) {
                        launch { subscriptionRepository.refreshMySubscription() }
                        launch { profileRepository.getProfile() }
                    }
                }
        }
    }

    private fun observeConnectivityAndRefreshBroadcasts() {
        viewModelScope.launch {
            combine(
                networkMonitor.isOnline,
                sessionStore.sessionFlow.map { it.isAuthenticated }.distinctUntilChanged(),
            ) { isOnline, isAuthenticated ->
                isOnline to isAuthenticated
            }
                .distinctUntilChanged()
                .collect { (isOnline, _) ->
                    if (isOnline) {
                        launch { broadcastRepository.refreshBroadcasts() }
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
