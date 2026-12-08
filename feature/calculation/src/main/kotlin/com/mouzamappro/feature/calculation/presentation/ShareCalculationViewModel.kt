package com.mouzamappro.feature.calculation.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.common.toBengaliMessage
import com.mouzamappro.core.offline.NetworkMonitor
import com.mouzamappro.feature.calculation.domain.CalculationRecord
import com.mouzamappro.feature.calculation.domain.CalculationRepository
import com.mouzamappro.feature.calculation.domain.CalculationShare
import com.mouzamappro.feature.calculation.domain.CalculationValidator
import com.mouzamappro.feature.calculation.domain.ShareUser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Reactive UI state for [ShareCalculationSheet]. */
data class ShareCalculationUiState(
    val calculation: CalculationRecord? = null,
    val searchQuery: String = "",
    val debouncedQuery: String = "",
    val isOnline: Boolean = true,
    val isLoadingShares: Boolean = false,
    val sharesErrorBn: String? = null,
    val shares: List<CalculationShare> = emptyList(),
    val isSearching: Boolean = false,
    val searchErrorBn: String? = null,
    val candidates: List<ShareUser> = emptyList(),
    val sharingUserId: String? = null,
    val revokingRecipientId: String? = null,
) {
    val trimmedQuery: String
        get() = searchQuery.trim()

    val sharedRecipientIds: Set<String>
        get() = shares.mapTo(HashSet(shares.size)) { it.recipient.id }

    val showShortQueryHint: Boolean
        get() = trimmedQuery.length == 1

    val isSearchActive: Boolean
        get() = debouncedQuery.length >= CalculationValidator.MIN_SHARE_QUERY_LENGTH
}

/** One-shot events emitted by [ShareCalculationViewModel]. */
sealed interface ShareCalculationEffect {
    data class ShowSnackbar(val messageBn: String, val isError: Boolean = false) : ShareCalculationEffect
    data class ShareCountChanged(val serverId: String, val count: Int) : ShareCalculationEffect
}

private data class ShareSheetMutableState(
    val calculation: CalculationRecord? = null,
    val searchQuery: String = "",
    val debouncedQuery: String = "",
    val isLoadingShares: Boolean = false,
    val sharesErrorBn: String? = null,
    val shares: List<CalculationShare> = emptyList(),
    val isSearching: Boolean = false,
    val searchErrorBn: String? = null,
    val candidates: List<ShareUser> = emptyList(),
    val sharingUserId: String? = null,
    val revokingRecipientId: String? = null,
)

/**
 * Coordinates direct read-only (`VIEW`) calculation sharing: loading active recipients,
 * debounced (300ms) recipient search (`>= 2` chars), sharing, revoking, and offline gating.
 */
@HiltViewModel
class ShareCalculationViewModel @Inject constructor(
    private val repository: CalculationRepository,
    private val networkMonitor: NetworkMonitor,
) : ViewModel() {

    private val _state = MutableStateFlow(ShareSheetMutableState())
    private val _effects = Channel<ShareCalculationEffect>(Channel.BUFFERED)
    val effects: Flow<ShareCalculationEffect> = _effects.receiveAsFlow()

    private var searchJob: Job? = null
    private var loadSharesJob: Job? = null
    private var shareActionJob: Job? = null
    private var revokeActionJob: Job? = null

    val uiState: StateFlow<ShareCalculationUiState> = combine(
        _state,
        networkMonitor.isOnline,
    ) { state, online ->
        ShareCalculationUiState(
            calculation = state.calculation,
            searchQuery = state.searchQuery,
            debouncedQuery = state.debouncedQuery,
            isOnline = online,
            isLoadingShares = state.isLoadingShares,
            sharesErrorBn = state.sharesErrorBn,
            shares = state.shares,
            isSearching = state.isSearching,
            searchErrorBn = state.searchErrorBn,
            candidates = state.candidates,
            sharingUserId = state.sharingUserId,
            revokingRecipientId = state.revokingRecipientId,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000L),
        initialValue = ShareCalculationUiState(isOnline = networkMonitor.isOnline.value),
    )

    init {
        viewModelScope.launch {
            networkMonitor.isOnline
                .drop(1)
                .collect { online ->
                    val current = _state.value
                    if (online && current.calculation != null && current.shares.isEmpty() && !current.isLoadingShares) {
                        loadShares()
                    }
                }
        }
    }

    fun openForCalculation(record: CalculationRecord) {
        searchJob?.cancel()
        loadSharesJob?.cancel()
        shareActionJob?.cancel()
        revokeActionJob?.cancel()
        _state.value = ShareSheetMutableState(calculation = record)
        loadShares()
    }

    fun dismiss() {
        searchJob?.cancel()
        loadSharesJob?.cancel()
        shareActionJob?.cancel()
        revokeActionJob?.cancel()
        _state.value = ShareSheetMutableState()
    }

    fun retryLoadShares() {
        loadShares()
    }

    fun onSearchQueryChange(query: String) {
        searchJob?.cancel()
        val trimmed = query.trim()
        _state.update {
            it.copy(
                searchQuery = query,
                searchErrorBn = null,
            )
        }

        if (trimmed.length < CalculationValidator.MIN_SHARE_QUERY_LENGTH) {
            _state.update {
                it.copy(
                    debouncedQuery = "",
                    candidates = emptyList(),
                    isSearching = false,
                    searchErrorBn = null,
                )
            }
            return
        }

        if (trimmed.length > CalculationValidator.MAX_SHARE_QUERY_LENGTH) {
            _state.update {
                it.copy(
                    debouncedQuery = "",
                    candidates = emptyList(),
                    isSearching = false,
                    searchErrorBn = CalculationValidator.ERROR_SHARE_QUERY_TOO_LONG,
                )
            }
            return
        }

        if (!networkMonitor.isOnline.value) {
            _state.update {
                it.copy(
                    debouncedQuery = "",
                    candidates = emptyList(),
                    isSearching = false,
                )
            }
            return
        }

        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            if (!networkMonitor.isOnline.value) {
                _state.update { it.copy(isSearching = false) }
                return@launch
            }

            _state.update {
                it.copy(
                    debouncedQuery = trimmed,
                    isSearching = true,
                    searchErrorBn = null,
                )
            }

            val result = repository.searchShareRecipients(trimmed)
            if (_state.value.searchQuery.trim() != trimmed) return@launch

            when (result) {
                is AppResult.Success -> {
                    _state.update {
                        it.copy(
                            isSearching = false,
                            candidates = result.data,
                            searchErrorBn = null,
                        )
                    }
                }

                is AppResult.Error -> {
                    _state.update {
                        it.copy(
                            isSearching = false,
                            candidates = emptyList(),
                            searchErrorBn = result.error.toBengaliMessage(),
                        )
                    }
                }
            }
        }
    }

    fun shareWith(recipient: ShareUser) {
        val serverId = _state.value.calculation?.serverId ?: return
        val current = _state.value
        if (current.sharingUserId != null) return
        if (current.shares.any { it.recipient.id == recipient.id }) return

        if (!networkMonitor.isOnline.value) {
            _effects.trySend(
                ShareCalculationEffect.ShowSnackbar(
                    messageBn = OFFLINE_NOTICE_BN,
                    isError = true,
                ),
            )
            return
        }

        shareActionJob?.cancel()
        shareActionJob = viewModelScope.launch {
            _state.update { it.copy(sharingUserId = recipient.id) }
            when (val result = repository.shareCalculation(serverId, recipient.id)) {
                is AppResult.Success -> {
                    var updatedCount = 0
                    var matchesCalculation = false
                    _state.update { state ->
                        if (state.calculation?.serverId != serverId) {
                            return@update state
                        }
                        matchesCalculation = true
                        val updatedShares = listOf(result.data) + state.shares.filterNot {
                            it.recipient.id == result.data.recipient.id
                        }
                        updatedCount = updatedShares.size
                        state.copy(
                            shares = updatedShares,
                            sharingUserId = null,
                        )
                    }
                    if (!matchesCalculation) return@launch
                    _effects.trySend(ShareCalculationEffect.ShareCountChanged(serverId, updatedCount))
                    _effects.trySend(
                        ShareCalculationEffect.ShowSnackbar(
                            messageBn = "${recipient.name}-এর সাথে প্রজেক্টটি শেয়ার করা হয়েছে।",
                            isError = false,
                        ),
                    )
                }

                is AppResult.Error -> {
                    var matchesCalculation = false
                    _state.update { state ->
                        if (state.calculation?.serverId != serverId) {
                            return@update state
                        }
                        matchesCalculation = true
                        state.copy(sharingUserId = null)
                    }
                    if (!matchesCalculation) return@launch
                    _effects.trySend(
                        ShareCalculationEffect.ShowSnackbar(
                            messageBn = result.error.toBengaliMessage(),
                            isError = true,
                        ),
                    )
                }
            }
        }
    }

    fun revokeShare(share: CalculationShare) {
        val serverId = _state.value.calculation?.serverId ?: return
        if (_state.value.revokingRecipientId != null) return

        if (!networkMonitor.isOnline.value) {
            _effects.trySend(
                ShareCalculationEffect.ShowSnackbar(
                    messageBn = OFFLINE_NOTICE_BN,
                    isError = true,
                ),
            )
            return
        }

        revokeActionJob?.cancel()
        revokeActionJob = viewModelScope.launch {
            _state.update { it.copy(revokingRecipientId = share.recipient.id) }
            when (val result = repository.revokeCalculationShare(serverId, share.recipient.id)) {
                is AppResult.Success -> {
                    var updatedCount = 0
                    var matchesCalculation = false
                    _state.update { state ->
                        if (state.calculation?.serverId != serverId) {
                            return@update state
                        }
                        matchesCalculation = true
                        val updatedShares = state.shares.filterNot {
                            it.recipient.id == share.recipient.id
                        }
                        updatedCount = updatedShares.size
                        state.copy(
                            shares = updatedShares,
                            revokingRecipientId = null,
                        )
                    }
                    if (!matchesCalculation) return@launch
                    _effects.trySend(ShareCalculationEffect.ShareCountChanged(serverId, updatedCount))
                    _effects.trySend(
                        ShareCalculationEffect.ShowSnackbar(
                            messageBn = "${share.recipient.name}-এর অ্যাক্সেস বাতিল করা হয়েছে।",
                            isError = false,
                        ),
                    )
                }

                is AppResult.Error -> {
                    var matchesCalculation = false
                    _state.update { state ->
                        if (state.calculation?.serverId != serverId) {
                            return@update state
                        }
                        matchesCalculation = true
                        state.copy(revokingRecipientId = null)
                    }
                    if (!matchesCalculation) return@launch
                    _effects.trySend(
                        ShareCalculationEffect.ShowSnackbar(
                            messageBn = result.error.toBengaliMessage(),
                            isError = true,
                        ),
                    )
                }
            }
        }
    }

    private fun loadShares() {
        val serverId = _state.value.calculation?.serverId ?: return
        if (!networkMonitor.isOnline.value) {
            _state.update {
                it.copy(
                    isLoadingShares = false,
                    sharesErrorBn = null,
                )
            }
            return
        }

        loadSharesJob?.cancel()
        loadSharesJob = viewModelScope.launch {
            _state.update { it.copy(isLoadingShares = true, sharesErrorBn = null) }
            val result = repository.getCalculationShares(serverId)
            if (_state.value.calculation?.serverId != serverId) return@launch

            when (result) {
                is AppResult.Success -> {
                    _state.update {
                        it.copy(
                            isLoadingShares = false,
                            shares = result.data,
                            sharesErrorBn = null,
                        )
                    }
                }

                is AppResult.Error -> {
                    _state.update {
                        it.copy(
                            isLoadingShares = false,
                            sharesErrorBn = result.error.toBengaliMessage(),
                        )
                    }
                }
            }
        }
    }

    companion object {
        const val SEARCH_DEBOUNCE_MS = 300L
        const val OFFLINE_NOTICE_BN =
            "ইন্টারনেট সংযোগ নেই। শেয়ার করতে বা রিসিভার খুঁজতে অনলাইন হোন।"
    }
}
