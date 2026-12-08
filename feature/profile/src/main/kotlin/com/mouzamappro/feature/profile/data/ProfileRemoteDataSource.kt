package com.mouzamappro.feature.profile.data

import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.common.map
import com.mouzamappro.core.network.ApiBaseUrl
import com.mouzamappro.core.network.safeApiCall
import com.mouzamappro.core.network.safeApiCallUnit
import io.ktor.client.HttpClient
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.get
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Remote Ktor data source for authenticated `/api/v1/auth` profile/password endpoints
 * and `/api/v1/users/profile-image`.
 */
@Singleton
class ProfileRemoteDataSource @Inject constructor(
    private val httpClient: HttpClient,
    private val json: Json,
    @param:ApiBaseUrl private val apiBaseUrl: String,
) {

    private fun endpoint(path: String): String =
        "${apiBaseUrl.trimEnd('/')}/${path.trimStart('/')}"

    suspend fun getProfile(): AppResult<UserProfileDto> =
        safeApiCall<UserProfileResponseDto>(json) {
            httpClient.get(endpoint("auth/me"))
        }.map { it.user }

    suspend fun updateProfile(request: UpdateMeRequestDto): AppResult<UserProfileDto> =
        safeApiCall<UserProfileResponseDto>(json) {
            httpClient.patch(endpoint("auth/me")) {
                contentType(ContentType.Application.Json)
                setBody(request)
            }
        }.map { it.user }

    suspend fun uploadProfileImage(
        bytes: ByteArray,
        mimeType: String,
        fileName: String,
    ): AppResult<UserProfileDto> {
        val safeFileName = fileName.trim().ifBlank { "avatar.jpg" }.replace("\"", "_")
        return safeApiCall(json) {
            httpClient.patch(endpoint("users/profile-image")) {
                setBody(
                    MultiPartFormDataContent(
                        formData {
                            append(
                                key = "image",
                                value = bytes,
                                headers = Headers.build {
                                    append(HttpHeaders.ContentType, mimeType)
                                    append(
                                        HttpHeaders.ContentDisposition,
                                        "filename=\"$safeFileName\"",
                                    )
                                },
                            )
                        },
                    ),
                )
            }
        }
    }

    suspend fun changePassword(request: ChangePasswordRequestDto): AppResult<Unit> =
        safeApiCallUnit(json) {
            httpClient.post(endpoint("auth/change-password")) {
                contentType(ContentType.Application.Json)
                setBody(request)
            }
        }
}
