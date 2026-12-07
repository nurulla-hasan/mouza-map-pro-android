package com.mouzamappro.feature.auth.data

import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.network.safeApiCall
import com.mouzamappro.core.network.safeApiCallUnit
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Remote Ktor data source for `/api/v1/auth` endpoints.
 * All relative paths omit a leading `/` so Ktor resolves under the configured `/api/v1/` base URL.
 */
@Singleton
class AuthRemoteDataSource @Inject constructor(
    private val httpClient: HttpClient,
    private val json: Json,
) {

    suspend fun login(request: LoginRequestDto): AppResult<AuthSessionResponseDto> =
        safeApiCall(json) {
            httpClient.post("auth/login") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }
        }

    suspend fun register(request: RegisterRequestDto): AppResult<RegisterResponseDto> =
        safeApiCall(json) {
            httpClient.post("auth/register") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }
        }

    suspend fun verifyEmail(request: VerifyEmailRequestDto): AppResult<AuthSessionResponseDto> =
        safeApiCall(json) {
            httpClient.post("auth/verify-email") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }
        }

    suspend fun resendOtp(request: EmailOnlyRequestDto): AppResult<Unit> =
        safeApiCallUnit(json) {
            httpClient.post("auth/resend-otp") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }
        }

    suspend fun forgotPassword(request: EmailOnlyRequestDto): AppResult<Unit> =
        safeApiCallUnit(json) {
            httpClient.post("auth/forgot-password") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }
        }

    suspend fun verifyResetOtp(request: VerifyResetOtpRequestDto): AppResult<Unit> =
        safeApiCallUnit(json) {
            httpClient.post("auth/verify-reset-otp") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }
        }

    suspend fun resendResetOtp(request: EmailOnlyRequestDto): AppResult<Unit> =
        safeApiCallUnit(json) {
            httpClient.post("auth/resend-reset-otp") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }
        }

    suspend fun resetPassword(request: ResetPasswordRequestDto): AppResult<Unit> =
        safeApiCallUnit(json) {
            httpClient.post("auth/reset-password") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }
        }

    suspend fun getMe(): AppResult<MeResponseDto> =
        safeApiCall(json) {
            httpClient.get("auth/me")
        }

    suspend fun googleMobileExchange(
        request: GoogleMobileExchangeRequestDto,
        deviceMetadata: DeviceMetadata,
    ): AppResult<AuthSessionResponseDto> =
        safeApiCall(json) {
            httpClient.post("auth/google/mobile-exchange") {
                contentType(ContentType.Application.Json)
                if (deviceMetadata.deviceId.isNotBlank()) {
                    header("X-Device-Id", deviceMetadata.deviceId)
                }
                if (deviceMetadata.deviceName.isNotBlank()) {
                    header("X-Device-Name", deviceMetadata.deviceName)
                }
                if (deviceMetadata.deviceModel.isNotBlank()) {
                    header("X-Device-Model", deviceMetadata.deviceModel)
                }
                setBody(request)
            }
        }

    suspend fun logout(request: LogoutRequestDto): AppResult<Unit> =
        safeApiCallUnit(json) {
            httpClient.post("auth/logout") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }
        }
}
