package com.mouzamappro.app.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mouzamappro.core.database.dao.CalculationDao
import com.mouzamappro.core.database.entity.CalculationEntity
import com.mouzamappro.core.offline.NetworkMonitor
import com.mouzamappro.feature.surveyor.domain.PublicSurveyor
import com.mouzamappro.feature.surveyor.domain.SurveyorFilter
import com.mouzamappro.feature.surveyor.domain.SurveyorRepository
import com.mouzamappro.feature.surveyor.domain.SurveyorSortBy
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Reactive state for the Home dashboard tab. */
data class HomeUiState(
    val topSurveyors: List<PublicSurveyor> = emptyList(),
    val isLoadingSurveyors: Boolean = true,
    val recentCalculations: List<CalculationEntity> = emptyList(),
    val isRefreshing: Boolean = false,
)

/**
 * Coordinates live Room calculation previews and offline-first top surveyor directory data
 * for the Home dashboard tab.
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val surveyorRepository: SurveyorRepository,
    private val calculationDao: CalculationDao,
    private val networkMonitor: NetworkMonitor,
) : ViewModel() {

    private val homeSurveyorFilter = SurveyorFilter(
        sortBy = SurveyorSortBy.RATING_DESC,
        limit = HOME_SURVEYOR_QUERY_LIMIT,
    )

    private val isInitialRefreshSettled = MutableStateFlow(false)
    private val isRefreshingState = MutableStateFlow(false)
    private var hasAutoRefreshed = false

    val uiState: StateFlow<HomeUiState> = combine(
        surveyorRepository.observeDirectory(homeSurveyorFilter).map { surveyors ->
            surveyors
                .sortedWith(
                    compareByDescending<PublicSurveyor> { it.isVerified }
                        .thenByDescending { it.rating },
                )
                .take(HOME_TOP_ITEM_COUNT)
        },
        calculationDao.observeAll().map { calculations ->
            calculations.take(HOME_TOP_ITEM_COUNT)
        },
        isInitialRefreshSettled,
        isRefreshingState,
    ) { topSurveyors, recentCalculations, settled, isRefreshing ->
        HomeUiState(
            topSurveyors = topSurveyors,
            isLoadingSurveyors = topSurveyors.isEmpty() && !settled,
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
    }

    /** Refreshes the home surveyor directory when online, falling back gracefully to cached data. */
    fun refresh() {
        if (isRefreshingState.value) return
        viewModelScope.launch {
            isRefreshingState.value = true
            try {
                if (networkMonitor.isOnline.value) {
                    hasAutoRefreshed = true
                    refreshSurveyorsSafely()
                }
            } finally {
                isInitialRefreshSettled.value = true
                isRefreshingState.value = false
            }
        }
    }

    private suspend fun refreshSurveyorsSafely() {
        try {
            surveyorRepository.refreshDirectory(homeSurveyorFilter)
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: Throwable) {
            // Fail gracefully to cached Room data
        }
    }

    private companion object {
        const val HOME_SURVEYOR_QUERY_LIMIT = 6
        const val HOME_TOP_ITEM_COUNT = 3
    }
}
