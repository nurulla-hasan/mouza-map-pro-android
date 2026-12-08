package com.mouzamappro.feature.auth.presentation

import androidx.lifecycle.SavedStateHandle
import com.mouzamappro.feature.auth.data.GoogleAuthCallbackCoordinator
import com.mouzamappro.feature.auth.data.GoogleAuthCallbackResult
import com.mouzamappro.feature.auth.data.GooglePkceHelper
import java.util.UUID

/**
 * Coordinates a single ViewModel's ownership of a Google PKCE OAuth flow against the shared
 * [GoogleAuthCallbackCoordinator] singleton using a persisted per-flow nonce.
 */
internal class GooglePkceSession(
    private val coordinator: GoogleAuthCallbackCoordinator,
    private val savedStateHandle: SavedStateHandle,
) {
    private var isAwaitingCallback: Boolean = hasPersistedFlow()

    val hasRestoredPendingFlow: Boolean
        get() = isAwaitingCallback

    fun beginFlow(apiBaseUrl: String): String {
        val pkce = GooglePkceHelper.generatePkceChallenge()
        val authUrl = GooglePkceHelper.buildGoogleAuthUrl(
            apiBaseUrl = apiBaseUrl,
            codeChallenge = pkce.codeChallenge,
        )
        val flowNonce = UUID.randomUUID().toString()
        savedStateHandle[KEY_CODE_VERIFIER] = pkce.codeVerifier
        savedStateHandle[KEY_FLOW_NONCE] = flowNonce
        isAwaitingCallback = true
        coordinator.storePendingCodeVerifier(pkce.codeVerifier, flowNonce)
        return authUrl
    }

    fun tryConsumeCallback(isGoogleLoading: Boolean): Pair<GoogleAuthCallbackResult, String>? {
        if (!isGoogleLoading) return null
        val flowNonce = savedStateHandle.get<String>(KEY_FLOW_NONCE) ?: return null
        val callback = coordinator.tryConsumeCallback(expectedFlowNonce = flowNonce) ?: return null
        isAwaitingCallback = false
        return callback to flowNonce
    }

    fun consumePendingVerifier(flowNonce: String): String? {
        val fromSavedState = savedStateHandle.remove<String>(KEY_CODE_VERIFIER)
        savedStateHandle.remove<String>(KEY_FLOW_NONCE)
        isAwaitingCallback = false
        val fromCoordinator = coordinator.consumePendingCodeVerifier(expectedFlowNonce = flowNonce)
        return fromSavedState?.takeIf { it.isNotBlank() } ?: fromCoordinator
    }

    fun clearPendingFlow(flowNonce: String? = savedStateHandle.get<String>(KEY_FLOW_NONCE)) {
        savedStateHandle.remove<String>(KEY_CODE_VERIFIER)
        savedStateHandle.remove<String>(KEY_FLOW_NONCE)
        isAwaitingCallback = false
        if (flowNonce != null) {
            coordinator.clearPendingCodeVerifier(expectedFlowNonce = flowNonce)
        }
    }

    fun isPendingWithoutCallback(isGoogleLoading: Boolean): Boolean =
        isAwaitingCallback && isGoogleLoading && coordinator.pendingCallback.value == null

    fun cancelIfResumedWithoutCallback(isGoogleLoading: Boolean): Boolean {
        if (!isPendingWithoutCallback(isGoogleLoading)) return false
        clearPendingFlow()
        return true
    }

    private fun hasPersistedFlow(): Boolean =
        !savedStateHandle.get<String>(KEY_CODE_VERIFIER).isNullOrBlank() &&
            !savedStateHandle.get<String>(KEY_FLOW_NONCE).isNullOrBlank()

    private companion object {
        const val KEY_CODE_VERIFIER = "google_pkce_code_verifier"
        const val KEY_FLOW_NONCE = "google_pkce_flow_nonce"
    }
}
