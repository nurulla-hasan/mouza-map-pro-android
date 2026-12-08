package com.mouzamappro.feature.calculation.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mouzamappro.core.common.AppError
import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.common.toBengaliMessage
import com.mouzamappro.core.database.dao.PendingMutationDao
import com.mouzamappro.core.offline.NetworkMonitor
import com.mouzamappro.feature.calculation.domain.CalculationFilter
import com.mouzamappro.feature.calculation.domain.CalculationRecord
import com.mouzamappro.feature.calculation.domain.CalculationRepository
import com.mouzamappro.feature.calculation.domain.CalculationScope
import com.mouzamappro.feature.calculation.domain.CalculationSortBy
import com.mouzamappro.feature.calculation.domain.CalculationValidator
import com.mouzamappro.feature.calculation.domain.MeasurementStats
import com.mouzamappro.feature.calculation.domain.UpdateCalculationInput
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Modal edit form state for updating saved calculation metadata (`name` & `mapName`). */
data class CalculationEditState(
    val calculation: CalculationRecord,
    val name: String,
    val mapName: String,
    val fieldErrors: Map<String, String> = emptyMap(),
    val bannerError: String? = null,
    val isSaving: Boolean = false,
)

/** Reactive UI state for the saved calculations workspace (`হিসাব` tab). */
data class CalculationsUiState(
    val scope: CalculationScope = CalculationScope.OWNED,
    val filter: CalculationFilter = CalculationFilter(),
    val ownedCalculations: List<CalculationRecord> = emptyList(),
    val sharedCalculations: List<CalculationRecord> = emptyList(),
    val displayedCalculations: List<CalculationRecord> = emptyList(),
    val stats: MeasurementStats? = null,
    val pendingSyncCount: Int = 0,
    val isOnline: Boolean = true,
    val isRefreshing: Boolean = false,
    val hasCompletedInitialLoad: Boolean = false,
    val errorMessageBn: String? = null,
    val detailCalculation: CalculationRecord? = null,
    val isLoadingDetail: Boolean = false,
    val editState: CalculationEditState? = null,
    val pendingDeleteCalculation: CalculationRecord? = null,
    val isDeleting: Boolean = false,
) {
    val hasActiveFilters: Boolean
        get() = filter.searchTerm.isNotBlank() || filter.sortBy != CalculationSortBy.NEWEST

    val totalCalculationsCount: Int
        get() = maxOf(stats?.calculationsCount ?: 0, ownedCalculations.size)

    val totalPlotsCount: Int
        get() = maxOf(stats?.plotsCompleted ?: 0, ownedCalculations.sumOf { it.plots.size })
}

/** One-shot events emitted by [CalculationsViewModel]. */
sealed interface CalculationsEffect {
    data class ShowSnackbar(val messageBn: String, val isError: Boolean = false) : CalculationsEffect
    data class RequirePro(val featureTitle: String) : CalculationsEffect
    data class OpenShareSheet(val calculation: CalculationRecord) : CalculationsEffect
}

private data class TransientCalculationsState(
    val isRefreshing: Boolean = false,
    val hasCompletedInitialLoad: Boolean = false,
    val errorMessageBn: String? = null,
    val detailCalculation: CalculationRecord? = null,
    val isLoadingDetail: Boolean = false,
    val editState: CalculationEditState? = null,
    val pendingDeleteCalculation: CalculationRecord? = null,
    val isDeleting: Boolean = false,
)

/**
 * Coordinates the offline-first Calculations workspace (`আমার হিসাব` / `শেয়ার করা`), search & sort
 * filters, measurement stats, manual sync triggers, detail blueprints, PRO-gated metadata editing,
 * and deletion / share removal confirmations.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CalculationsViewModel @Inject constructor(
    private val repository: CalculationRepository,
    pendingMutationDao: PendingMutationDao,
    private val networkMonitor: NetworkMonitor,
) : ViewModel() {

    private val _scope = MutableStateFlow(CalculationScope.OWNED)
    private val _filter = MutableStateFlow(CalculationFilter())
    private val _transient = MutableStateFlow(TransientCalculationsState())
    private val _effects = Channel<CalculationsEffect>(Channel.BUFFERED)
    val effects: Flow<CalculationsEffect> = _effects.receiveAsFlow()

    private var isAuthenticatedFlag = false
    private var hasAutoRefreshed = false
    private var detailJob: Job? = null

    val uiState: StateFlow<CalculationsUiState> = combine(
        _scope,
        _filter,
        _filter.flatMapLatest { filter -> repository.observeOwnedCalculations(filter) },
        repository.observeSharedWithMe(),
        repository.observeMeasurementStats(),
        pendingMutationDao.observePendingCount(),
        networkMonitor.isOnline,
        _transient,
    ) { values ->
        val scope = values[0] as CalculationScope
        val filter = values[1] as CalculationFilter
        @Suppress("UNCHECKED_CAST")
        val owned = values[2] as List<CalculationRecord>
        @Suppress("UNCHECKED_CAST")
        val shared = values[3] as List<CalculationRecord>
        val stats = values[4] as MeasurementStats?
        val pendingCount = values[5] as Int
        val isOnline = values[6] as Boolean
        val transient = values[7] as TransientCalculationsState
        val displayed = when (scope) {
            CalculationScope.OWNED -> owned
            CalculationScope.SHARED_WITH_ME -> filterAndSortShared(shared, filter)
        }

        CalculationsUiState(
            scope = scope,
            filter = filter,
            ownedCalculations = owned,
            sharedCalculations = shared,
            displayedCalculations = displayed,
            stats = stats,
            pendingSyncCount = pendingCount,
            isOnline = isOnline,
            isRefreshing = transient.isRefreshing,
            hasCompletedInitialLoad = transient.hasCompletedInitialLoad,
            errorMessageBn = transient.errorMessageBn,
            detailCalculation = transient.detailCalculation,
            isLoadingDetail = transient.isLoadingDetail,
            editState = transient.editState,
            pendingDeleteCalculation = transient.pendingDeleteCalculation,
            isDeleting = transient.isDeleting,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000L),
        initialValue = CalculationsUiState(),
    )

    init {
        viewModelScope.launch {
            networkMonitor.isOnline.collect { online ->
                if (online && isAuthenticatedFlag && !hasAutoRefreshed) {
                    hasAutoRefreshed = true
                    refresh(silent = true)
                }
            }
        }
    }

    /** Notifies the ViewModel of shell authentication changes to trigger or reset cloud sync. */
    fun onAuthStateChanged(isAuthenticated: Boolean) {
        if (isAuthenticatedFlag == isAuthenticated) return
        isAuthenticatedFlag = isAuthenticated
        if (isAuthenticated) {
            if (networkMonitor.isOnline.value && !hasAutoRefreshed) {
                hasAutoRefreshed = true
                refresh(silent = true)
            } else {
                _transient.update { it.copy(hasCompletedInitialLoad = true) }
            }
        } else {
            hasAutoRefreshed = false
            detailJob?.cancel()
            detailJob = null
            _transient.value = TransientCalculationsState()
        }
    }

    fun onScopeSelected(scope: CalculationScope) {
        _scope.value = scope
    }

    fun onSearchChange(query: String) {
        _filter.update { it.copy(searchTerm = query) }
    }

    fun onSortBySelected(sortBy: CalculationSortBy) {
        _filter.update { it.copy(sortBy = sortBy) }
    }

    fun resetFilters() {
        _filter.value = CalculationFilter()
    }

    fun refresh(silent: Boolean = false) {
        if (_transient.value.isRefreshing) return
        if (!networkMonitor.isOnline.value) {
            _transient.update { it.copy(hasCompletedInitialLoad = true) }
            if (!silent) {
                _effects.trySend(
                    CalculationsEffect.ShowSnackbar(
                        messageBn = "অফলাইনে থাকায় ক্লাউড রিফ্রেশ করা যায়নি",
                        isError = false,
                    ),
                )
            }
            return
        }

        viewModelScope.launch {
            _transient.update { it.copy(isRefreshing = true, errorMessageBn = null) }
            try {
                val (ownedResult, sharedResult, statsResult) = coroutineScope {
                    val ownedDeferred = async { repository.refreshOwnedCalculations() }
                    val sharedDeferred = async { repository.refreshSharedWithMe() }
                    val statsDeferred = async { repository.refreshMeasurementStats() }
                    Triple(ownedDeferred.await(), sharedDeferred.await(), statsDeferred.await())
                }

                val firstError = (ownedResult as? AppResult.Error)?.error
                    ?: (sharedResult as? AppResult.Error)?.error
                    ?: (statsResult as? AppResult.Error)?.error

                val errorBn = firstError?.toBengaliMessage()
                _transient.update {
                    it.copy(
                        isRefreshing = false,
                        hasCompletedInitialLoad = true,
                        errorMessageBn = errorBn,
                    )
                }
                if (errorBn != null && !silent) {
                    _effects.trySend(
                        CalculationsEffect.ShowSnackbar(messageBn = errorBn, isError = true),
                    )
                }
            } finally {
                _transient.update {
                    it.copy(isRefreshing = false, hasCompletedInitialLoad = true)
                }
            }
        }
    }

    fun triggerManualSync() {
        if (!networkMonitor.isOnline.value) {
            _effects.trySend(
                CalculationsEffect.ShowSnackbar(
                    messageBn = "সিঙ্ক করতে ইন্টারনেট সংযোগ প্রয়োজন",
                    isError = true,
                ),
            )
            return
        }
        repository.triggerManualSync()
        _effects.trySend(
            CalculationsEffect.ShowSnackbar(
                messageBn = "অপেক্ষমাণ হিসাব সিঙ্ক শুরু হয়েছে",
                isError = false,
            ),
        )
    }

    fun openDetail(calculation: CalculationRecord) {
        detailJob?.cancel()
        _transient.update {
            it.copy(detailCalculation = calculation, isLoadingDetail = true)
        }
        detailJob = viewModelScope.launch {
            when (val result = repository.getCalculationDetail(calculation.resolvedId)) {
                is AppResult.Success -> {
                    _transient.update { state ->
                        if (state.detailCalculation?.localId == calculation.localId) {
                            state.copy(detailCalculation = result.data, isLoadingDetail = false)
                        } else {
                            state
                        }
                    }
                }

                is AppResult.Error -> {
                    _transient.update { state ->
                        if (state.detailCalculation?.localId == calculation.localId) {
                            state.copy(isLoadingDetail = false)
                        } else {
                            state
                        }
                    }
                }
            }
        }
    }

    fun dismissDetail() {
        detailJob?.cancel()
        detailJob = null
        _transient.update { it.copy(detailCalculation = null, isLoadingDetail = false) }
    }

    fun openShare(calculation: CalculationRecord) {
        if (calculation.isShared || calculation.serverId == null) {
            _effects.trySend(
                CalculationsEffect.ShowSnackbar(
                    messageBn = "শেয়ার করার আগে হিসাবটি ক্লাউডে সিঙ্ক করুন",
                    isError = true,
                ),
            )
            return
        }
        _effects.trySend(CalculationsEffect.OpenShareSheet(calculation))
    }

    fun openEdit(calculation: CalculationRecord, isPro: Boolean) {
        if (!isPro) {
            _effects.trySend(CalculationsEffect.RequirePro("হিসাব সম্পাদনা"))
            return
        }
        _transient.update {
            it.copy(
                editState = CalculationEditState(
                    calculation = calculation,
                    name = calculation.name,
                    mapName = calculation.mapName.orEmpty(),
                ),
            )
        }
    }

    fun onEditNameChange(value: String) {
        _transient.update { state ->
            val currentEdit = state.editState ?: return@update state
            state.copy(
                editState = currentEdit.copy(
                    name = value,
                    fieldErrors = currentEdit.fieldErrors - "name",
                    bannerError = null,
                ),
            )
        }
    }

    fun onEditMapNameChange(value: String) {
        _transient.update { state ->
            val currentEdit = state.editState ?: return@update state
            state.copy(
                editState = currentEdit.copy(
                    mapName = value,
                    fieldErrors = currentEdit.fieldErrors - "mapName",
                    bannerError = null,
                ),
            )
        }
    }

    fun dismissEdit() {
        if (_transient.value.editState?.isSaving == true) return
        _transient.update { it.copy(editState = null) }
    }

    fun submitEdit(isPro: Boolean) {
        if (!isPro) {
            _transient.update { it.copy(editState = null) }
            _effects.trySend(CalculationsEffect.RequirePro("হিসাব সম্পাদনা"))
            return
        }

        val edit = _transient.value.editState ?: return
        if (edit.isSaving) return

        val validation = CalculationValidator.validateMetadata(edit.name, edit.mapName)
        if (!validation.isValid) {
            _transient.update { state ->
                state.copy(
                    editState = edit.copy(
                        fieldErrors = validation.fieldErrors,
                        bannerError = null,
                    ),
                )
            }
            return
        }

        val trimmedName = edit.name.trim()
        val trimmedMapName = edit.mapName.trim()
        val input = UpdateCalculationInput(
            name = trimmedName,
            mapName = trimmedMapName.takeIf { it.isNotEmpty() },
            clearMapName = trimmedMapName.isEmpty() && !edit.calculation.mapName.isNullOrBlank(),
        )

        viewModelScope.launch {
            _transient.update { state ->
                state.copy(editState = edit.copy(isSaving = true, bannerError = null))
            }

            when (val result = repository.updateCalculation(edit.calculation.localId, input)) {
                is AppResult.Success -> {
                    _transient.update { state ->
                        val updatedDetail = if (state.detailCalculation?.localId == result.data.localId) {
                            result.data
                        } else {
                            state.detailCalculation
                        }
                        state.copy(
                            editState = null,
                            detailCalculation = updatedDetail,
                        )
                    }
                    _effects.trySend(
                        CalculationsEffect.ShowSnackbar(
                            messageBn = "হিসাব সফলভাবে আপডেট হয়েছে",
                            isError = false,
                        ),
                    )
                }

                is AppResult.Error -> {
                    when (val error = result.error) {
                        is AppError.SubscriptionInactive -> {
                            _transient.update { it.copy(editState = null) }
                            _effects.trySend(CalculationsEffect.RequirePro("হিসাব সম্পাদনা"))
                        }

                        is AppError.ValidationError -> {
                            _transient.update { state ->
                                val currentEdit = state.editState ?: return@update state
                                state.copy(
                                    editState = currentEdit.copy(
                                        isSaving = false,
                                        fieldErrors = error.fieldErrors,
                                        bannerError = error.toBengaliMessage(),
                                    ),
                                )
                            }
                        }

                        else -> {
                            _transient.update { state ->
                                val currentEdit = state.editState ?: return@update state
                                state.copy(
                                    editState = currentEdit.copy(
                                        isSaving = false,
                                        bannerError = error.toBengaliMessage(),
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    fun requestDelete(calculation: CalculationRecord) {
        _transient.update { it.copy(pendingDeleteCalculation = calculation) }
    }

    fun dismissDelete() {
        if (_transient.value.isDeleting) return
        _transient.update { it.copy(pendingDeleteCalculation = null) }
    }

    fun confirmDelete(currentUserId: String?) {
        val target = _transient.value.pendingDeleteCalculation ?: return
        if (_transient.value.isDeleting) return

        viewModelScope.launch {
            _transient.update { it.copy(isDeleting = true) }

            val result: AppResult<Unit> = if (target.isShared) {
                val serverId = target.serverId
                val userId = currentUserId?.trim().orEmpty()
                if (serverId.isNullOrBlank() || userId.isEmpty()) {
                    AppResult.Error(AppError.Unknown())
                } else {
                    repository.revokeCalculationShare(serverId, userId)
                }
            } else {
                repository.deleteCalculation(target.localId)
            }

            when (result) {
                is AppResult.Success -> {
                    _transient.update { state ->
                        val isClosingOpenDetail = state.detailCalculation?.localId == target.localId
                        if (isClosingOpenDetail) {
                            detailJob?.cancel()
                            detailJob = null
                        }
                        state.copy(
                            pendingDeleteCalculation = null,
                            isDeleting = false,
                            detailCalculation = if (isClosingOpenDetail) null else state.detailCalculation,
                            isLoadingDetail = if (isClosingOpenDetail) false else state.isLoadingDetail,
                        )
                    }
                    _effects.trySend(
                        CalculationsEffect.ShowSnackbar(
                            messageBn = if (target.isShared) {
                                "শেয়ার তালিকা থেকে সরানো হয়েছে"
                            } else {
                                "হিসাব মুছে ফেলা হয়েছে"
                            },
                            isError = false,
                        ),
                    )
                }

                is AppResult.Error -> {
                    _transient.update {
                        it.copy(pendingDeleteCalculation = null, isDeleting = false)
                    }
                    _effects.trySend(
                        CalculationsEffect.ShowSnackbar(
                            messageBn = result.error.toBengaliMessage(),
                            isError = true,
                        ),
                    )
                }
            }
        }
    }

    private fun filterAndSortShared(
        items: List<CalculationRecord>,
        filter: CalculationFilter,
    ): List<CalculationRecord> {
        val query = filter.searchTerm.trim()
        val filtered = if (query.isEmpty()) {
            items
        } else {
            items.filter { record ->
                record.name.contains(query, ignoreCase = true) ||
                    (record.mapName?.contains(query, ignoreCase = true) == true) ||
                    (record.sharedBy?.name?.contains(query, ignoreCase = true) == true)
            }
        }
        return when (filter.sortBy) {
            CalculationSortBy.NEWEST -> filtered.sortedByDescending { it.updatedAt }
            CalculationSortBy.OLDEST -> filtered.sortedBy { it.updatedAt }
            CalculationSortBy.NAME_ASC -> filtered.sortedBy { it.name.lowercase() }
            CalculationSortBy.NAME_DESC -> filtered.sortedByDescending { it.name.lowercase() }
        }
    }
}
