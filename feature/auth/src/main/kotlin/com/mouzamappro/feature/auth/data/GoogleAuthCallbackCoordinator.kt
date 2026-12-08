package com.mouzamappro.feature.auth.data

import android.net.Uri
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/** Outcome parsed from `mouzamappro://auth/google/callback`. */
sealed interface GoogleAuthCallbackResult {
    data class Success(val code: String) : GoogleAuthCallbackResult
    data class Failure(val errorCode: String?) : GoogleAuthCallbackResult
}

/**
 * Shared singleton bridge carrying Google PKCE `codeVerifier` and deep-link callback
 * (`mouzamappro://auth/google/callback?code=...` or `?error=...`) across `MainActivity` and auth ViewModels.
 */
@Singleton
class GoogleAuthCallbackCoordinator @Inject constructor() {

    private val lock = Any()
    private val _pendingCallback = MutableStateFlow<GoogleAuthCallbackResult?>(null)
    val pendingCallback: StateFlow<GoogleAuthCallbackResult?> = _pendingCallback.asStateFlow()

    @Volatile
    private var pendingCodeVerifier: String? = null

    @Volatile
    private var activeFlowNonce: String? = null

    fun storePendingCodeVerifier(verifier: String, flowNonce: String? = null) {
        synchronized(lock) {
            _pendingCallback.value = null
            pendingCodeVerifier = verifier
            activeFlowNonce = flowNonce
        }
    }

    fun consumePendingCodeVerifier(expectedFlowNonce: String? = null): String? {
        synchronized(lock) {
            val active = activeFlowNonce
            if (expectedFlowNonce != null && active != null && active != expectedFlowNonce) {
                return null
            }
            val current = pendingCodeVerifier
            pendingCodeVerifier = null
            activeFlowNonce = null
            return current
        }
    }

    fun clearPendingCodeVerifier(expectedFlowNonce: String? = null) {
        synchronized(lock) {
            val active = activeFlowNonce
            if (expectedFlowNonce != null && active != null && active != expectedFlowNonce) {
                return
            }
            pendingCodeVerifier = null
            activeFlowNonce = null
        }
    }

    fun handleUri(uri: Uri?): Boolean {
        if (uri == null) return false
        val isExpectedScheme = uri.scheme.equals(CALLBACK_SCHEME, ignoreCase = true)
        val isExpectedHost = uri.host.equals(CALLBACK_HOST, ignoreCase = true)
        val normalizedPath = uri.path?.trimEnd('/') ?: ""
        val isExpectedPath = normalizedPath == CALLBACK_PATH
        if (!isExpectedScheme || !isExpectedHost || !isExpectedPath) {
            return false
        }

        val code = uri.getQueryParameter("code")
        val error = uri.getQueryParameter("error")
        dispatchCallback(code = code, error = error)
        return true
    }

    fun dispatchCallback(code: String?, error: String?) {
        synchronized(lock) {
            _pendingCallback.value = when {
                !error.isNullOrBlank() -> GoogleAuthCallbackResult.Failure(error.trim())
                !code.isNullOrBlank() -> GoogleAuthCallbackResult.Success(code.trim())
                else -> GoogleAuthCallbackResult.Failure("missing_code")
            }
        }
    }

    fun tryConsumeCallback(expectedFlowNonce: String? = null): GoogleAuthCallbackResult? {
        synchronized(lock) {
            val current = _pendingCallback.value ?: return null
            val active = activeFlowNonce
            if (expectedFlowNonce != null && active != null && active != expectedFlowNonce) {
                return null
            }
            _pendingCallback.value = null
            return current
        }
    }

    fun consumeCallback() {
        synchronized(lock) {
            _pendingCallback.value = null
        }
    }

    private companion object {
        const val CALLBACK_SCHEME = "mouzamappro"
        const val CALLBACK_HOST = "auth"
        const val CALLBACK_PATH = "/google/callback"
    }
}
