package com.mouzamappro.feature.auth.presentation

import com.mouzamappro.core.common.AppError
import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.offline.SessionData
import com.mouzamappro.feature.auth.domain.AuthRepository
import com.mouzamappro.feature.auth.domain.AuthUser
import com.mouzamappro.feature.auth.domain.LogoutResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeAuthRepository : AuthRepository {

    private val _sessionFlow = MutableStateFlow(SessionData())
    override val sessionFlow: Flow<SessionData> = _sessionFlow.asStateFlow()

    var loginHandler: suspend (email: String, password: String) -> AppResult<AuthUser> = { email, _ ->
        AppResult.Success(sampleUser(email = email))
    }

    var registerHandler: suspend (name: String, email: String, password: String) -> AppResult<String> =
        { _, email, _ -> AppResult.Success(email) }

    var verifyEmailHandler: suspend (email: String, otp: String) -> AppResult<AuthUser> =
        { email, _ -> AppResult.Success(sampleUser(email = email)) }

    var resendOtpHandler: suspend (email: String) -> AppResult<Unit> = { AppResult.Success(Unit) }

    var forgotPasswordHandler: suspend (email: String) -> AppResult<Unit> =
        { AppResult.Success(Unit) }

    var verifyResetOtpHandler: suspend (email: String, otp: String) -> AppResult<Unit> =
        { _, _ -> AppResult.Success(Unit) }

    var resendResetOtpHandler: suspend (email: String) -> AppResult<Unit> =
        { AppResult.Success(Unit) }

    var resetPasswordHandler: suspend (
        email: String,
        otp: String,
        password: String,
        confirmPassword: String,
    ) -> AppResult<Unit> = { _, _, _, _ -> AppResult.Success(Unit) }

    var googleExchangeHandler: suspend (code: String, codeVerifier: String) -> AppResult<AuthUser> =
        { _, _ -> AppResult.Success(sampleUser(email = "google@mouza.bd")) }

    var pendingCount: Int = 0
    var logoutHandler: suspend (force: Boolean) -> AppResult<LogoutResult> = {
        AppResult.Success(LogoutResult.LoggedOut)
    }

    override suspend fun login(email: String, password: String): AppResult<AuthUser> =
        loginHandler(email, password)

    override suspend fun register(name: String, email: String, password: String): AppResult<String> =
        registerHandler(name, email, password)

    override suspend fun verifyEmail(email: String, otp: String): AppResult<AuthUser> =
        verifyEmailHandler(email, otp)

    override suspend fun resendOtp(email: String): AppResult<Unit> =
        resendOtpHandler(email)

    override suspend fun forgotPassword(email: String): AppResult<Unit> =
        forgotPasswordHandler(email)

    override suspend fun verifyResetOtp(email: String, otp: String): AppResult<Unit> =
        verifyResetOtpHandler(email, otp)

    override suspend fun resendResetOtp(email: String): AppResult<Unit> =
        resendResetOtpHandler(email)

    override suspend fun resetPassword(
        email: String,
        otp: String,
        password: String,
        confirmPassword: String,
    ): AppResult<Unit> = resetPasswordHandler(email, otp, password, confirmPassword)

    override suspend fun refreshCurrentUser(): AppResult<AuthUser> =
        AppResult.Error(AppError.Unknown("not mocked"))

    override suspend fun exchangeGoogleAuthCode(
        code: String,
        codeVerifier: String,
    ): AppResult<AuthUser> = googleExchangeHandler(code, codeVerifier)

    override suspend fun getPendingMutationCount(): Int = pendingCount

    override suspend fun logout(force: Boolean): AppResult<LogoutResult> = logoutHandler(force)

    companion object {
        fun sampleUser(
            id: String = "user-1",
            name: String = "করিম উদ্দিন",
            email: String = "karim@mouza.bd",
            isSubscribed: Boolean = true,
        ) = AuthUser(
            id = id,
            name = name,
            email = email,
            role = "USER",
            status = "ACTIVE",
            isSubscribed = isSubscribed,
        )
    }
}
