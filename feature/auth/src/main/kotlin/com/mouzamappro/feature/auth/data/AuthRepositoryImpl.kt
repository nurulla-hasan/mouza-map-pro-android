package com.mouzamappro.feature.auth.data

import com.mouzamappro.core.common.AppError
import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.database.dao.PendingMutationDao
import com.mouzamappro.core.offline.SessionData
import com.mouzamappro.core.offline.SessionStore
import com.mouzamappro.feature.auth.domain.AuthRepository
import com.mouzamappro.feature.auth.domain.AuthUser
import com.mouzamappro.feature.auth.domain.LogoutResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val remoteDataSource: AuthRemoteDataSource,
    private val sessionStore: SessionStore,
    private val pendingMutationDao: PendingMutationDao,
    private val deviceInfoProvider: DeviceInfoProvider,
) : AuthRepository {

    override val sessionFlow: Flow<SessionData>
        get() = sessionStore.sessionFlow

    override suspend fun login(email: String, password: String): AppResult<AuthUser> {
        val deviceMeta = try {
            deviceInfoProvider.getDeviceMetadata()
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            return AppResult.Error(AppError.Unknown(t.message))
        }

        val request = LoginRequestDto(
            email = email.trim().lowercase(),
            password = password,
            deviceId = deviceMeta.deviceId.takeIf { it.isNotBlank() },
            deviceName = deviceMeta.deviceName.takeIf { it.isNotBlank() },
            deviceModel = deviceMeta.deviceModel.takeIf { it.isNotBlank() },
        )

        return persistSessionOnSuccess(
            result = remoteDataSource.login(request),
            resolvedDeviceId = deviceMeta.deviceId,
        )
    }

    override suspend fun register(
        name: String,
        email: String,
        password: String,
    ): AppResult<String> {
        val request = RegisterRequestDto(
            name = name.trim(),
            email = email.trim().lowercase(),
            password = password,
        )
        return when (val result = remoteDataSource.register(request)) {
            is AppResult.Success -> AppResult.Success(result.data.email)
            is AppResult.Error -> result
        }
    }

    override suspend fun verifyEmail(email: String, otp: String): AppResult<AuthUser> {
        val result = remoteDataSource.verifyEmail(
            VerifyEmailRequestDto(
                email = email.trim().lowercase(),
                otp = otp.trim(),
            ),
        )
        return persistSessionOnSuccess(result = result, resolvedDeviceId = null)
    }

    override suspend fun resendOtp(email: String): AppResult<Unit> =
        remoteDataSource.resendOtp(EmailOnlyRequestDto(email = email.trim().lowercase()))

    override suspend fun forgotPassword(email: String): AppResult<Unit> =
        remoteDataSource.forgotPassword(EmailOnlyRequestDto(email = email.trim().lowercase()))

    override suspend fun verifyResetOtp(email: String, otp: String): AppResult<Unit> =
        remoteDataSource.verifyResetOtp(
            VerifyResetOtpRequestDto(
                email = email.trim().lowercase(),
                otp = otp.trim(),
            ),
        )

    override suspend fun resendResetOtp(email: String): AppResult<Unit> =
        remoteDataSource.resendResetOtp(EmailOnlyRequestDto(email = email.trim().lowercase()))

    override suspend fun resetPassword(
        email: String,
        otp: String,
        password: String,
        confirmPassword: String,
    ): AppResult<Unit> =
        remoteDataSource.resetPassword(
            ResetPasswordRequestDto(
                email = email.trim().lowercase(),
                otp = otp.trim(),
                password = password,
                confirmPassword = confirmPassword,
            ),
        )

    override suspend fun refreshCurrentUser(): AppResult<AuthUser> {
        return when (val result = remoteDataSource.getMe()) {
            is AppResult.Success -> {
                val userDto = result.data.user
                try {
                    val current = sessionStore.currentSession()
                    sessionStore.saveSession(
                        current.copy(
                            userId = userDto.id,
                            userName = userDto.name,
                            userEmail = userDto.email,
                            userRole = userDto.role,
                            isSubscribed = userDto.isSubscribed,
                            subscriptionEndDate = userDto.subscriptionEndDate,
                        ),
                    )
                    AppResult.Success(userDto.toDomain())
                } catch (ce: CancellationException) {
                    throw ce
                } catch (t: Throwable) {
                    AppResult.Error(AppError.Unknown(t.message))
                }
            }

            is AppResult.Error -> result
        }
    }

    override suspend fun exchangeGoogleAuthCode(
        code: String,
        codeVerifier: String,
    ): AppResult<AuthUser> {
        val deviceMeta = try {
            deviceInfoProvider.getDeviceMetadata()
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            return AppResult.Error(AppError.Unknown(t.message))
        }

        val result = remoteDataSource.googleMobileExchange(
            request = GoogleMobileExchangeRequestDto(
                code = code.trim(),
                codeVerifier = codeVerifier.trim(),
            ),
            deviceMetadata = deviceMeta,
        )
        return persistSessionOnSuccess(
            result = result,
            resolvedDeviceId = deviceMeta.deviceId,
        )
    }

    override suspend fun getPendingMutationCount(): Int =
        pendingMutationDao.countPending()

    override suspend fun logout(force: Boolean): AppResult<LogoutResult> {
        return try {
            if (!force) {
                val pendingCount = pendingMutationDao.countPending()
                if (pendingCount > 0) {
                    return AppResult.Success(
                        LogoutResult.BlockedByPendingSync(
                            pendingCount = pendingCount,
                            messageBn = "আপনার ${pendingCount}টি অফলাইন হিসাব এখনো ক্লাউডে সিঙ্ক হয়নি। লগআউট করার আগে সিঙ্ক করুন অথবা নিশ্চিত করে এগিয়ে যান।",
                        ),
                    )
                }
            }

            val refreshToken = sessionStore.currentSession().refreshToken?.takeIf { it.isNotBlank() }
            try {
                remoteDataSource.logout(LogoutRequestDto(refreshToken = refreshToken))
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Throwable) {
                // Best-effort remote revocation; local session wipe still proceeds.
            }

            sessionStore.clearAuthSession()
            AppResult.Success(LogoutResult.LoggedOut)
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            AppResult.Error(AppError.Unknown(t.message))
        }
    }

    private suspend fun persistSessionOnSuccess(
        result: AppResult<AuthSessionResponseDto>,
        resolvedDeviceId: String?,
    ): AppResult<AuthUser> = when (result) {
        is AppResult.Success -> {
            val payload = result.data
            try {
                val current = sessionStore.currentSession()
                val effectiveDeviceId = resolvedDeviceId
                    ?.takeIf { it.isNotBlank() }
                    ?: current.deviceId
                sessionStore.saveSession(
                    current.copy(
                        accessToken = payload.accessToken,
                        refreshToken = payload.refreshToken,
                        userId = payload.user.id,
                        userName = payload.user.name,
                        userEmail = payload.user.email,
                        userRole = payload.user.role,
                        isSubscribed = payload.user.isSubscribed,
                        subscriptionEndDate = payload.user.subscriptionEndDate,
                        deviceId = effectiveDeviceId,
                    ),
                )
                AppResult.Success(payload.user.toDomain())
            } catch (ce: CancellationException) {
                throw ce
            } catch (t: Throwable) {
                AppResult.Error(AppError.Unknown(t.message))
            }
        }

        is AppResult.Error -> result
    }

    private fun AuthUserDto.toDomain(): AuthUser = AuthUser(
        id = id,
        name = name,
        email = email,
        role = role,
        status = status,
        isSubscribed = isSubscribed,
        subscriptionEndDate = subscriptionEndDate,
    )
}
