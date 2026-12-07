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
 * (`mouzamappro://auth/google/callback?code=...` or `?error=...`) across `MainActivity` and `LoginViewModel`.
 */
@Singleton
class GoogleAuthCallbackCoordinator @Inject constructor() {

    private val _pendingCallback = MutableStateFlow<GoogleAuthCallbackResult?>(null)
    val pendingCallback: StateFlow<GoogleAuthCallbackResult?> = _pendingCallback.asStateFlow()

    @Volatile
    private var pendingCodeVerifier: String? = null

    fun storePendingCodeVerifier(verifier: String) {
        pendingCodeVerifier = verifier
    }

    fun consumePendingCodeVerifier(): String? {
        val current = pendingCodeVerifier
        pendingCodeVerifier = null
        return current
    }

    fun clearPendingCodeVerifier() {
        pendingCodeVerifier = null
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
        _pendingCallback.value = when {
            !error.isNullOrBlank() -> GoogleAuthCallbackResult.Failure(error.trim())
            !code.isNullOrBlank() -> GoogleAuthCallbackResult.Success(code.trim())
            else -> GoogleAuthCallbackResult.Failure("missing_code")
        }
    }

    fun consumeCallback() {
        _pendingCallback.value = null
    }

    private companion object {
        const val CALLBACK_SCHEME = "mouzamappro"
        const val CALLBACK_HOST = "auth"
        const val CALLBACK_PATH = "/google/callback"
    }
}
