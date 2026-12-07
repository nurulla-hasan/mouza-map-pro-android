package com.mouzamappro.feature.auth.domain

data class AuthUser(
    val id: String,
    val name: String,
    val email: String,
    val role: String,
    val status: String,
    val isSubscribed: Boolean,
    val subscriptionEndDate: String? = null,
)

sealed interface LogoutResult {
    data object LoggedOut : LogoutResult
    data class BlockedByPendingSync(
        val pendingCount: Int,
        val messageBn: String,
    ) : LogoutResult
}
