package com.mouzamappro.feature.broadcast.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.common.toBengaliMessage
import com.mouzamappro.feature.broadcast.domain.BroadcastAnnouncement
import com.mouzamappro.feature.broadcast.domain.BroadcastRepository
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

/** Validates that a broadcast action URL is a non-blank HTTP/HTTPS link. */
fun String?.toSafeBroadcastUrlOrNull(): String? {
    val trimmed = this?.trim() ?: return null
    val isHttpOrHttps = trimmed.startsWith("https://", ignoreCase = true) ||
        trimmed.startsWith("http://", ignoreCase = true)
    if (!isHttpOrHttps) return null
    return trimmed.takeIf { it.substringAfter("://").isNotBlank() }
}

/** UI state for the in-app broadcast announcement inbox sheet. */
data class BroadcastInboxUiState(
    val broadcasts: List<BroadcastAnnouncement> = emptyList(),
    val unseenCount: Int = 0,
    val isRefreshing: Boolean = false,
    val errorMessageBn: String? = null,
)

/** One-shot UI effects emitted by [BroadcastViewModel]. */
sealed interface BroadcastEffect {
    data class ShowSnackbar(val messageBn: String, val isError: Boolean = false) : BroadcastEffect
    data class OpenExternalUrl(val url: String) : BroadcastEffect
}

@HiltViewModel
class BroadcastViewModel @Inject constructor(
    private val broadcastRepository: BroadcastRepository,
) : ViewModel() {

    private val _isRefreshing = MutableStateFlow(false)
    private val _errorMessageBn = MutableStateFlow<String?>(null)

    private val _effects = Channel<BroadcastEffect>(Channel.BUFFERED)
    val effects: Flow<BroadcastEffect> = _effects.receiveAsFlow()

    val uiState: StateFlow<BroadcastInboxUiState> = combine(
        broadcastRepository.observeActiveBroadcasts(),
        broadcastRepository.observeUnseenCount(),
        _isRefreshing,
        _errorMessageBn,
    ) { broadcasts, unseenCount, isRefreshing, errorMessageBn ->
        BroadcastInboxUiState(
            broadcasts = broadcasts,
            unseenCount = unseenCount,
            isRefreshing = isRefreshing,
            errorMessageBn = errorMessageBn,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000L),
        initialValue = BroadcastInboxUiState(),
    )

    fun refresh() {
        if (_isRefreshing.value) return
        viewModelScope.launch {
            _isRefreshing.value = true
            _errorMessageBn.value = null
            when (val result = broadcastRepository.refreshBroadcasts()) {
                is AppResult.Success -> {
                    _isRefreshing.value = false
                }

                is AppResult.Error -> {
                    _isRefreshing.value = false
                    val msg = result.error.toBengaliMessage()
                    _errorMessageBn.value = msg
                    _effects.send(
                        BroadcastEffect.ShowSnackbar(
                            messageBn = msg,
                            isError = true,
                        ),
                    )
                }
            }
        }
    }

    fun markSeen(id: String) {
        viewModelScope.launch {
            broadcastRepository.markSeen(id)
        }
    }

    fun markAllSeen() {
        viewModelScope.launch {
            broadcastRepository.markAllSeen()
        }
    }

    fun dismiss(id: String) {
        viewModelScope.launch {
            broadcastRepository.dismiss(id)
        }
    }

    fun openActionUrl(announcement: BroadcastAnnouncement) {
        viewModelScope.launch {
            broadcastRepository.markSeen(announcement.id)
            val safeUrl = announcement.actionUrl.toSafeBroadcastUrlOrNull()
            if (safeUrl != null) {
                _effects.send(BroadcastEffect.OpenExternalUrl(safeUrl))
            }
        }
    }
}
