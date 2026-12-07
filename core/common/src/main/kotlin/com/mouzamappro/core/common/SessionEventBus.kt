package com.mouzamappro.core.common

import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

/** Global session lifecycle events propagated from `:core:network` to `:app`. */
sealed interface SessionEvent {
    data class SessionRevoked(
        val messageBn: String = AppError.SessionRevoked().toBengaliMessage(),
    ) : SessionEvent
}

@Singleton
class SessionEventBus @Inject constructor() {
    private val _events = MutableSharedFlow<SessionEvent>(
        replay = 0,
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    val events: SharedFlow<SessionEvent> = _events.asSharedFlow()

    fun tryEmit(event: SessionEvent): Boolean = _events.tryEmit(event)

    suspend fun emit(event: SessionEvent) {
        _events.emit(event)
    }
}
