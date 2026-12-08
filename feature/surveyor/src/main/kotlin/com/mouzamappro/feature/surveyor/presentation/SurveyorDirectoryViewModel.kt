package com.mouzamappro.feature.surveyor.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.common.toBengaliMessage
import com.mouzamappro.feature.surveyor.domain.DistrictOption
import com.mouzamappro.feature.surveyor.domain.PublicSurveyor
import com.mouzamappro.feature.surveyor.domain.ServiceCategory
import com.mouzamappro.feature.surveyor.domain.SurveyorFilter
import com.mouzamappro.feature.surveyor.domain.SurveyorRepository
import com.mouzamappro.feature.surveyor.domain.SurveyorSortBy
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** UI state for the verified surveyor directory screen. */
data class SurveyorDirectoryUiState(
    val filter: SurveyorFilter = SurveyorFilter(),
    val surveyors: List<PublicSurveyor> = emptyList(),
    val districts: List<DistrictOption> = emptyList(),
    val services: List<ServiceCategory> = emptyList(),
    val isRefreshing: Boolean = false,
    val hasCompletedInitialLoad: Boolean = false,
    val errorMessageBn: String? = null,
    val isMetadataLoading: Boolean = false,
    val metadataErrorMessageBn: String? = null,
) {
    val activeFilterCount: Int
        get() = listOfNotNull(
            filter.district?.takeIf { it.isNotBlank() },
            filter.service?.takeIf { it.isNotBlank() },
            filter.minRating,
        ).size

    val hasActiveFilters: Boolean
        get() = filter.searchTerm.isNotBlank() ||
            activeFilterCount > 0 ||
            filter.sortBy != SurveyorSortBy.RATING_DESC
}

private data class DirectoryRefreshState(
    val isRefreshing: Boolean = false,
    val hasCompletedInitialLoad: Boolean = false,
    val errorMessageBn: String? = null,
    val isMetadataLoading: Boolean = false,
    val metadataErrorMessageBn: String? = null,
)

/**
 * Offline-first ViewModel for the verified surveyor directory (`সার্ভেয়ার` tab).
 * Combines live Room observations with remote refresh while keeping offline cache intact on error.
 */
@HiltViewModel
class SurveyorDirectoryViewModel @Inject constructor(
    private val repository: SurveyorRepository,
) : ViewModel() {

    private val _filter = MutableStateFlow(SurveyorFilter())
    private val _refreshState = MutableStateFlow(DirectoryRefreshState())

    private var directoryRefreshJob: Job? = null
    private var metadataRefreshJob: Job? = null

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<SurveyorDirectoryUiState> = combine(
        _filter,
        _filter.flatMapLatest { filter -> repository.observeDirectory(filter) },
        repository.observeDistricts(),
        repository.observeServices(),
        _refreshState,
    ) { filter, surveyors, districts, services, refreshState ->
        SurveyorDirectoryUiState(
            filter = filter,
            surveyors = surveyors,
            districts = districts,
            services = services,
            isRefreshing = refreshState.isRefreshing,
            hasCompletedInitialLoad = refreshState.hasCompletedInitialLoad,
            errorMessageBn = refreshState.errorMessageBn,
            isMetadataLoading = refreshState.isMetadataLoading,
            metadataErrorMessageBn = refreshState.metadataErrorMessageBn,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SurveyorDirectoryUiState(),
    )

    init {
        refresh()
    }

    fun onSearchChange(query: String) {
        val updated = _filter.value.copy(searchTerm = query, page = 1)
        _filter.value = updated
        scheduleDirectoryRefresh(updated, debounceMs = SEARCH_DEBOUNCE_MS)
    }

    fun onDistrictSelected(district: String?) {
        val normalized = district?.trim()?.takeIf { it.isNotEmpty() }
        val updated = _filter.value.copy(district = normalized, page = 1)
        _filter.value = updated
        scheduleDirectoryRefresh(updated, debounceMs = 0L)
    }

    fun onServiceSelected(service: String?) {
        val normalized = service?.trim()?.takeIf { it.isNotEmpty() }
        val updated = _filter.value.copy(service = normalized, page = 1)
        _filter.value = updated
        scheduleDirectoryRefresh(updated, debounceMs = 0L)
    }

    fun onMinRatingSelected(minRating: Double?) {
        val updated = _filter.value.copy(minRating = minRating, page = 1)
        _filter.value = updated
        scheduleDirectoryRefresh(updated, debounceMs = 0L)
    }

    fun applyFilters(
        district: String?,
        service: String?,
        minRating: Double?,
        sortBy: SurveyorSortBy,
    ) {
        val updated = _filter.value.copy(
            district = district?.trim()?.takeIf { it.isNotEmpty() },
            service = service?.trim()?.takeIf { it.isNotEmpty() },
            minRating = minRating,
            sortBy = sortBy,
            page = 1,
        )
        _filter.value = updated
        scheduleDirectoryRefresh(updated, debounceMs = 0L)
    }

    fun clearFilters() {
        val updated = SurveyorFilter()
        _filter.value = updated
        scheduleDirectoryRefresh(updated, debounceMs = 0L)
    }

    fun refresh() {
        scheduleDirectoryRefresh(_filter.value, debounceMs = 0L)
        refreshMetadata()
    }

    fun retryMetadata() {
        refreshMetadata(force = true)
    }

    private fun scheduleDirectoryRefresh(
        filter: SurveyorFilter,
        debounceMs: Long,
    ) {
        directoryRefreshJob?.cancel()
        directoryRefreshJob = viewModelScope.launch {
            if (debounceMs > 0L) {
                delay(debounceMs)
            }
            _refreshState.update { it.copy(isRefreshing = true) }
            when (val result = repository.refreshDirectory(filter)) {
                is AppResult.Success -> {
                    _refreshState.update {
                        it.copy(
                            isRefreshing = false,
                            hasCompletedInitialLoad = true,
                            errorMessageBn = null,
                        )
                    }
                }
                is AppResult.Error -> {
                    _refreshState.update {
                        it.copy(
                            isRefreshing = false,
                            hasCompletedInitialLoad = true,
                            errorMessageBn = result.error.toBengaliMessage(),
                        )
                    }
                }
            }
        }
    }

    private fun refreshMetadata(force: Boolean = false) {
        if (!force && metadataRefreshJob?.isActive == true) return
        if (force) {
            metadataRefreshJob?.cancel()
        }
        metadataRefreshJob = viewModelScope.launch {
            _refreshState.update {
                it.copy(
                    isMetadataLoading = true,
                    metadataErrorMessageBn = null,
                )
            }
            val districtsDeferred = async { repository.refreshDistricts() }
            val servicesDeferred = async { repository.refreshServices() }
            val districtsResult = districtsDeferred.await()
            val servicesResult = servicesDeferred.await()

            val errorMessage = (districtsResult as? AppResult.Error)?.error?.toBengaliMessage()
                ?: (servicesResult as? AppResult.Error)?.error?.toBengaliMessage()

            _refreshState.update {
                it.copy(
                    isMetadataLoading = false,
                    metadataErrorMessageBn = errorMessage,
                )
            }
        }
    }

    private companion object {
        const val SEARCH_DEBOUNCE_MS = 300L
    }
}
