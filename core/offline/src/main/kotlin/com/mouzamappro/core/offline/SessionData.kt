package com.mouzamappro.core.offline

import kotlinx.serialization.Serializable

/**
 * Encrypted local session and user preference model persisted in DataStore via Tink AEAD.
 */
@Serializable
data class SessionData(
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val userId: String? = null,
    val userName: String? = null,
    val userEmail: String? = null,
    val userRole: String? = null,
    val isSubscribed: Boolean = false,
    val subscriptionEndDate: String? = null,
    val themeMode: String = THEME_SYSTEM,
    val deviceId: String = "",
    val offlineLeaseToken: String? = null,
    val offlineLeaseExpiresAtEpochMs: Long? = null,
    val signedOfflineLeaseJson: String? = null,
    val clockAnchorJson: String? = null,
) {
    val isAuthenticated: Boolean
        get() = !accessToken.isNullOrBlank() || !refreshToken.isNullOrBlank()

    companion object {
        const val THEME_SYSTEM = "SYSTEM"
        const val THEME_LIGHT = "LIGHT"
        const val THEME_DARK = "DARK"

        val VALID_THEME_MODES: Set<String> = setOf(THEME_SYSTEM, THEME_LIGHT, THEME_DARK)
    }
}
