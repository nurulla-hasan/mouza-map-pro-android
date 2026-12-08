package com.mouzamappro.app.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mouzamappro.core.common.AppError
import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.common.toBengaliMessage
import com.mouzamappro.core.offline.NetworkMonitor
import com.mouzamappro.core.offline.SessionStore
import com.mouzamappro.feature.calculation.domain.CalculationFilter
import com.mouzamappro.feature.calculation.domain.CalculationRecord
import com.mouzamappro.feature.calculation.domain.CalculationRepository
import com.mouzamappro.feature.calculation.domain.CalculationSortBy
import com.mouzamappro.feature.surveyor.domain.PublicSurveyor
import com.mouzamappro.feature.surveyor.domain.SurveyorFilter
import com.mouzamappro.feature.surveyor.domain.SurveyorRepository
import com.mouzamappro.feature.surveyor.domain.SurveyorSortBy
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Reactive state for the Home dashboard tab. */
data class HomeUiState(
    val topSurveyors: List<PublicSurveyor> = emptyList(),
    val isLoadingSurveyors: Boolean = true,
    val surveyorsErrorMessage: String? = null,
    val recentCalculations: List<CalculationRecord> = emptyList(),
    val isRefreshing: Boolean = false,
)

/**
 * Coordinates live calculation previews and offline-first top surveyor directory data
 * for the Home dashboard tab.
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val surveyorRepository: SurveyorRepository,
    private val calculationRepository: CalculationRepository,
    private val sessionStore: SessionStore,
    private val networkMonitor: NetworkMonitor,
) : ViewModel() {

    private val homeSurveyorFilter = SurveyorFilter(
        sortBy = SurveyorSortBy.RATING_DESC,
        limit = HOME_SURVEYOR_QUERY_LIMIT,
    )

    private val isInitialRefreshSettled = MutableStateFlow(false)
    private val isRefreshingState = MutableStateFlow(false)
    private val surveyorsErrorState = MutableStateFlow<String?>(null)
    private var hasAutoRefreshed = false
    private var hasAutoRefreshedCalculations = false

    val uiState: StateFlow<HomeUiState> = combine(
        surveyorRepository.observeDirectory(homeSurveyorFilter).map { surveyors ->
            surveyors
                .sortedWith(
                    compareByDescending<PublicSurveyor> { it.isVerified }
                        .thenByDescending { it.rating },
                )
                .take(HOME_TOP_ITEM_COUNT)
        },
        calculationRepository.observeOwnedCalculations(
            CalculationFilter(sortBy = CalculationSortBy.NEWEST),
        ).map { calculations ->
            calculations.take(HOME_TOP_ITEM_COUNT)
        },
        isInitialRefreshSettled,
        isRefreshingState,
        surveyorsErrorState,
    ) { topSurveyors, recentCalculations, settled, isRefreshing, surveyorsError ->
        HomeUiState(
            topSurveyors = topSurveyors,
            isLoadingSurveyors = topSurveyors.isEmpty() && !settled,
            surveyorsErrorMessage = surveyorsError,
            recentCalculations = recentCalculations,
            isRefreshing = isRefreshing,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000L),
        initialValue = HomeUiState(),
    )

    init {
        viewModelScope.launch {
            networkMonitor.isOnline.collect { online ->
                if (online && !hasAutoRefreshed) {
                    hasAutoRefreshed = true
                    refreshSurveyorsSafely()
                }
                isInitialRefreshSettled.value = true
            }
        }
        viewModelScope.launch {
            combine(
                networkMonitor.isOnline,
                sessionStore.sessionFlow.map { it.isAuthenticated }.distinctUntilChanged(),
            ) { online, authenticated ->
                online to authenticated
            }.collect { (online, authenticated) ->
                if (!authenticated) {
                    hasAutoRefreshedCalculations = false
                } else if (online && !hasAutoRefreshedCalculations) {
                    hasAutoRefreshedCalculations = true
                    refreshCalculationsSafely()
                }
            }
        }
    }

    /** Refreshes the home surveyor directory and authenticated calculations when online. */
    fun refresh() {
        if (isRefreshingState.value) return
        viewModelScope.launch {
            isRefreshingState.value = true
            try {
                if (networkMonitor.isOnline.value) {
                    hasAutoRefreshed = true
                    val isAuthenticated = sessionStore.currentSession().isAuthenticated
                    coroutineScope {
                        launch { refreshSurveyorsSafely() }
                        if (isAuthenticated) {
                            hasAutoRefreshedCalculations = true
                            launch { refreshCalculationsSafely() }
                        }
                    }
                }
            } finally {
                isInitialRefreshSettled.value = true
                isRefreshingState.value = false
            }
        }
    }

    private suspend fun refreshSurveyorsSafely() {
        try {
            when (val result = surveyorRepository.refreshDirectory(homeSurveyorFilter)) {
                is AppResult.Success -> surveyorsErrorState.value = null
                is AppResult.Error -> surveyorsErrorState.value = result.error.toBengaliMessage()
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: Exception) {
            surveyorsErrorState.value = AppError.Unknown().toBengaliMessage()
        }
    }

    private suspend fun refreshCalculationsSafely() {
        try {
            when (calculationRepository.refreshOwnedCalculations(limit = HOME_CALCULATION_QUERY_LIMIT)) {
                is AppResult.Success -> Unit
                is AppResult.Error -> Unit
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: Exception) {
            // Fail gracefully to cached repository data
        }
    }

    private companion object {
        const val HOME_SURVEYOR_QUERY_LIMIT = 6
        const val HOME_CALCULATION_QUERY_LIMIT = 10
        const val HOME_TOP_ITEM_COUNT = 3
    }
}
