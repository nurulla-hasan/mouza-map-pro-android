package com.mouzamappro.feature.auth.domain

import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.offline.SessionData
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val sessionFlow: Flow<SessionData>

    suspend fun login(email: String, password: String): AppResult<AuthUser>

    suspend fun register(name: String, email: String, password: String): AppResult<String>

    suspend fun verifyEmail(email: String, otp: String): AppResult<AuthUser>

    suspend fun resendOtp(email: String): AppResult<Unit>

    suspend fun forgotPassword(email: String): AppResult<Unit>

    suspend fun verifyResetOtp(email: String, otp: String): AppResult<Unit>

    suspend fun resendResetOtp(email: String): AppResult<Unit>

    suspend fun resetPassword(
        email: String,
        otp: String,
        password: String,
        confirmPassword: String,
    ): AppResult<Unit>

    suspend fun refreshCurrentUser(): AppResult<AuthUser>

    suspend fun exchangeGoogleAuthCode(code: String, codeVerifier: String): AppResult<AuthUser>

    suspend fun getPendingMutationCount(): Int

    suspend fun logout(force: Boolean = false): AppResult<LogoutResult>
}
