package com.mouzamappro.feature.profile.data

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.mouzamappro.core.common.AppError
import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.common.toBengaliMessage
import com.mouzamappro.core.network.DefaultNetworkJson
import com.mouzamappro.core.offline.SessionData
import com.mouzamappro.core.offline.SessionStore
import com.mouzamappro.feature.profile.domain.ChangePasswordInput
import com.mouzamappro.feature.profile.domain.UpdateProfileInput
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.TextContent
import io.ktor.http.encodedPath
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import io.ktor.utils.io.ByteChannel
import io.ktor.utils.io.readAvailable
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.io.ByteArrayOutputStream

class ProfileRepositoryImplTest {

    @Test
    fun `getProfile fetches auth me, syncs SessionStore preserving tokens, and updates observeSessionProfile`() =
        runTest {
            val store = FakeSessionStore(
                SessionData(
                    accessToken = "keep-access",
                    refreshToken = "keep-refresh",
                    userId = "u-1",
                    userName = "Old Name",
                    userEmail = "old@example.com",
                    userRole = "USER",
                    isSubscribed = false,
                    themeMode = SessionData.THEME_DARK,
                    deviceId = "dev-1",
                    offlineLeaseToken = "lease-1",
                ),
            )
            val repo = createRepository(store = store) { request ->
                assertThat(request.method).isEqualTo(HttpMethod.Get)
                assertThat(request.url.encodedPath).isEqualTo("/api/v1/auth/me")
                respondJson(
                    """
                    {
                      "success": true,
                      "statusCode": 200,
                      "message": "Current user retrieved",
                      "data": {
                        "user": {
                          "id": "u-1",
                          "name": "Md. Rahim",
                          "email": "rahim@example.com",
                          "role": "SURVEYOR",
                          "status": "ACTIVE",
                          "phone": "01712345678",
                          "whatsappNumber": "01812345678",
                          "district": "Dhaka",
                          "upazila": "Savar",
                          "imageUrl": "https://cdn.example.com/u1.jpg",
                          "isSubscribed": true,
                          "emailVerified": true,
                          "createdAt": "2026-01-10T08:00:00.000Z"
                        }
                      }
                    }
                    """.trimIndent(),
                )
            }

            repo.observeSessionProfile().test {
                val initial = awaitItem()
                assertThat(initial?.id).isEqualTo("u-1")
                assertThat(initial?.name).isEqualTo("Old Name")
                assertThat(initial?.isSubscribed).isFalse()

                val result = repo.getProfile()
                assertThat(result).isInstanceOf(AppResult.Success::class.java)
                val profile = (result as AppResult.Success).data
                assertThat(profile.name).isEqualTo("Md. Rahim")
                assertThat(profile.role).isEqualTo("SURVEYOR")
                assertThat(profile.phone).isEqualTo("01712345678")
                assertThat(profile.district).isEqualTo("Dhaka")
                assertThat(profile.isSubscribed).isTrue()

                var updated = awaitItem()
                if (updated?.name == "Old Name") {
                    updated = awaitItem()
                }
                assertThat(updated?.name).isEqualTo("Md. Rahim")
                assertThat(updated?.phone).isEqualTo("01712345678")
                assertThat(updated?.imageUrl).isEqualTo("https://cdn.example.com/u1.jpg")
                assertThat(updated?.isSubscribed).isTrue()

                val saved = store.currentSession()
                assertThat(saved.accessToken).isEqualTo("keep-access")
                assertThat(saved.refreshToken).isEqualTo("keep-refresh")
                assertThat(saved.themeMode).isEqualTo(SessionData.THEME_DARK)
                assertThat(saved.deviceId).isEqualTo("dev-1")
                assertThat(saved.offlineLeaseToken).isEqualTo("lease-1")
                assertThat(saved.userName).isEqualTo("Md. Rahim")
                assertThat(saved.userEmail).isEqualTo("rahim@example.com")
                assertThat(saved.userRole).isEqualTo("SURVEYOR")
                assertThat(saved.isSubscribed).isTrue()

                store.clearAuthSession()
                assertThat(awaitItem()).isNull()
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `updateProfile normalizes Bengali digits, allows clearing phone, and skips invalid local input`() =
        runTest {
            var networkCalls = 0
            val store = FakeSessionStore(
                SessionData(
                    accessToken = "acc",
                    refreshToken = "ref",
                    userId = "u-2",
                    userName = "Before",
                    userEmail = "u2@example.com",
                ),
            )
            val repo = createRepository(store = store) { request ->
                networkCalls++
                assertThat(request.method).isEqualTo(HttpMethod.Patch)
                assertThat(request.url.encodedPath).isEqualTo("/api/v1/auth/me")
                val rawJson = (request.body as TextContent).text
                assertThat(rawJson).contains("\"phone\":\"01712345678\"")
                assertThat(rawJson).contains("\"whatsappNumber\":\"\"")
                assertThat(rawJson).doesNotContain("\"imageUrl\"")

                val payload = DefaultNetworkJson.decodeFromString<UpdateMeRequestDto>(rawJson)
                assertThat(payload.name).isEqualTo("করিম")
                assertThat(payload.phone).isEqualTo("01712345678")
                assertThat(payload.whatsappNumber).isEmpty()
                assertThat(payload.district).isEqualTo("গাজীপুর")
                assertThat(payload.upazila).isNull()

                respondJson(
                    """
                    {
                      "success": true,
                      "statusCode": 200,
                      "message": "Profile updated successfully",
                      "data": {
                        "user": {
                          "id": "u-2",
                          "name": "করিম",
                          "email": "u2@example.com",
                          "role": "USER",
                          "phone": "01712345678",
                          "whatsappNumber": null,
                          "district": "গাজীপুর",
                          "isSubscribed": false,
                          "emailVerified": true
                        }
                      }
                    }
                    """.trimIndent(),
                )
            }

            val invalidResult = repo.updateProfile(
                UpdateProfileInput(name = "ক", phone = "01100000000"),
            )
            assertThat(invalidResult).isInstanceOf(AppResult.Error::class.java)
            val validationError = (invalidResult as AppResult.Error).error as AppError.ValidationError
            assertThat(validationError.fieldErrors).containsKey("name")
            assertThat(validationError.fieldErrors).containsKey("phone")
            assertThat(networkCalls).isEqualTo(0)

            val successResult = repo.updateProfile(
                UpdateProfileInput(
                    name = "  করিম ",
                    phone = "০১৭১২-৩৪৫৬৭৮",
                    whatsappNumber = "",
                    district = " গাজীপুর ",
                    upazila = null,
                ),
            )
            assertThat(successResult).isInstanceOf(AppResult.Success::class.java)
            assertThat(networkCalls).isEqualTo(1)
            assertThat(store.currentSession().userName).isEqualTo("করিম")
        }

    @Test
    fun `uploadProfileImage sends PATCH multipart image field and updates cached profile and SessionStore`() =
        runTest {
            var networkCalls = 0
            val store = FakeSessionStore(
                SessionData(
                    accessToken = "acc",
                    refreshToken = "ref",
                    userId = "u-3",
                    userName = "User 3",
                    userEmail = "u3@example.com",
                ),
            )
            val repo = createRepository(store = store) { request ->
                networkCalls++
                assertThat(request.method).isEqualTo(HttpMethod.Patch)
                assertThat(request.url.encodedPath).isEqualTo("/api/v1/users/profile-image")

                val multipart = request.body as MultiPartFormDataContent
                val bodyText = readMultipartText(multipart)
                assertThat(bodyText).contains("name=\"image\"")
                assertThat(bodyText).contains("filename=\"avatar.png\"")
                assertThat(bodyText).contains("Content-Type: image/png")

                respondJson(
                    """
                    {
                      "success": true,
                      "statusCode": 200,
                      "message": "Profile image updated successfully",
                      "data": {
                        "id": "u-3",
                        "name": "User 3 Updated",
                        "email": "u3@example.com",
                        "role": "SURVEYOR",
                        "status": "ACTIVE",
                        "imageUrl": "https://res.cloudinary.com/demo/avatar.png",
                        "isSubscribed": true,
                        "phone": "01712345678"
                      }
                    }
                    """.trimIndent(),
                )
            }

            val oversized = repo.uploadProfileImage(
                bytes = ByteArray(5 * 1024 * 1024 + 1),
                mimeType = "image/jpeg",
                fileName = "big.jpg",
            )
            assertThat(oversized).isInstanceOf(AppResult.Error::class.java)
            assertThat(((oversized as AppResult.Error).error as AppError.ValidationError).fieldErrors)
                .containsEntry("image", "ছবির আকার সর্বোচ্চ ৫ মেগাবাইট হতে পারবে")
            assertThat(networkCalls).isEqualTo(0)

            val badMime = repo.uploadProfileImage(
                bytes = byteArrayOf(1, 2, 3),
                mimeType = "application/pdf",
                fileName = "doc.pdf",
            )
            assertThat(badMime).isInstanceOf(AppResult.Error::class.java)
            assertThat(networkCalls).isEqualTo(0)

            val validUpload = repo.uploadProfileImage(
                bytes = byteArrayOf(1, 2, 3, 4),
                mimeType = "image/png",
                fileName = "avatar.png",
            )
            assertThat(validUpload).isInstanceOf(AppResult.Success::class.java)
            val uploadedProfile = (validUpload as AppResult.Success).data
            assertThat(uploadedProfile.imageUrl).isEqualTo("https://res.cloudinary.com/demo/avatar.png")
            assertThat(uploadedProfile.emailVerified).isTrue()
            assertThat(store.currentSession().userName).isEqualTo("User 3 Updated")
            assertThat(store.currentSession().isSubscribed).isTrue()
            assertThat(networkCalls).isEqualTo(1)
        }

    @Test
    fun `changePassword validates locally and sends POST auth change-password`() = runTest {
        var networkCalls = 0
        val repo = createRepository { request ->
            networkCalls++
            assertThat(request.method).isEqualTo(HttpMethod.Post)
            assertThat(request.url.encodedPath).isEqualTo("/api/v1/auth/change-password")
            val body = DefaultNetworkJson.decodeFromString<ChangePasswordRequestDto>(
                (request.body as TextContent).text,
            )
            assertThat(body.oldPassword).isNull()
            assertThat(body.newPassword).isEqualTo("NewSecret123")
            assertThat(body.confirmPassword).isEqualTo("NewSecret123")

            respondJson(
                """
                {
                  "success": true,
                  "statusCode": 200,
                  "message": "Password changed successfully",
                  "data": null
                }
                """.trimIndent(),
            )
        }

        val mismatch = repo.changePassword(
            ChangePasswordInput(
                oldPassword = "OldPassword1",
                newPassword = "NewSecret123",
                confirmPassword = "Different123",
            ),
        )
        assertThat(mismatch).isInstanceOf(AppResult.Error::class.java)
        assertThat(networkCalls).isEqualTo(0)

        val valid = repo.changePassword(
            ChangePasswordInput(
                oldPassword = "  ",
                newPassword = "NewSecret123",
                confirmPassword = "NewSecret123",
            ),
        )
        assertThat(valid).isEqualTo(AppResult.Success("পাসওয়ার্ড সফলভাবে পরিবর্তন হয়েছে"))
        assertThat(networkCalls).isEqualTo(1)
    }

    @Test
    fun `maps API errors for profile and password endpoints to AppError and Bengali messages`() =
        runTest {
            val repo = createRepository { request ->
                when (request.url.encodedPath) {
                    "/api/v1/auth/me" -> respondJson(
                        """
                        {
                          "success": false,
                          "statusCode": 422,
                          "message": "Validation failed",
                          "error": {
                            "code": "VALIDATION_ERROR",
                            "message": "Validation failed",
                            "details": [
                              { "path": "phone", "message": "Invalid phone number." }
                            ]
                          }
                        }
                        """.trimIndent(),
                        HttpStatusCode.UnprocessableEntity,
                    )

                    "/api/v1/auth/change-password" -> respondJson(
                        """
                        {
                          "success": false,
                          "statusCode": 401,
                          "message": "Current password is incorrect",
                          "error": { "code": "UNAUTHORIZED", "message": "Current password is incorrect" }
                        }
                        """.trimIndent(),
                        HttpStatusCode.Unauthorized,
                    )

                    else -> respondJson(
                        """
                        {
                          "success": false,
                          "statusCode": 500,
                          "message": "Server error",
                          "error": { "code": "INTERNAL_SERVER_ERROR", "message": "Server error" }
                        }
                        """.trimIndent(),
                        HttpStatusCode.InternalServerError,
                    )
                }
            }

            val updateError = (repo.updateProfile(UpdateProfileInput(name = "রহিম")) as AppResult.Error).error
            assertThat(updateError).isInstanceOf(AppError.ValidationError::class.java)
            assertThat((updateError as AppError.ValidationError).fieldErrors)
                .containsEntry("phone", "Invalid phone number.")
            assertThat(updateError.toBengaliMessage()).contains("যাচাই")

            val passwordError = (
                repo.changePassword(
                    ChangePasswordInput(
                        oldPassword = "WrongOld1",
                        newPassword = "NewPassword1",
                        confirmPassword = "NewPassword1",
                    ),
                ) as AppResult.Error
                ).error
            assertThat(passwordError).isInstanceOf(AppError.Unauthorized::class.java)
            assertThat(passwordError.toBengaliMessage()).contains("লগইন")

            val uploadError = (
                repo.uploadProfileImage(
                    bytes = byteArrayOf(1, 2, 3),
                    mimeType = "image/jpeg",
                    fileName = "a.jpg",
                ) as AppResult.Error
                ).error
            assertThat(uploadError).isInstanceOf(AppError.ServerError::class.java)
            assertThat(uploadError.toBengaliMessage()).contains("সার্ভারে")
        }

    private fun createRepository(
        store: FakeSessionStore = FakeSessionStore(),
        handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData,
    ): ProfileRepositoryImpl {
        val client = HttpClient(MockEngine(handler)) {
            install(ContentNegotiation) {
                json(DefaultNetworkJson)
            }
        }
        val remoteDataSource = ProfileRemoteDataSource(
            httpClient = client,
            json = DefaultNetworkJson,
            apiBaseUrl = "https://api.example.com/api/v1",
        )
        return ProfileRepositoryImpl(
            remoteDataSource = remoteDataSource,
            sessionStore = store,
        )
    }

    private suspend fun readMultipartText(content: MultiPartFormDataContent): String = coroutineScope {
        val channel = ByteChannel(autoFlush = true)
        val writer = launch {
            content.writeTo(channel)
            channel.close()
        }
        val buffer = ByteArray(4096)
        val output = ByteArrayOutputStream()
        while (!channel.isClosedForRead) {
            val read = channel.readAvailable(buffer, 0, buffer.size)
            if (read > 0) {
                output.write(buffer, 0, read)
            }
        }
        writer.join()
        output.toByteArray().decodeToString()
    }

    private fun MockRequestHandleScope.respondJson(
        content: String,
        status: HttpStatusCode = HttpStatusCode.OK,
    ): HttpResponseData = respond(
        content = content,
        status = status,
        headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
    )
}

private class FakeSessionStore(
    initial: SessionData = SessionData(deviceId = "dev-init"),
) : SessionStore {
    private val state = MutableStateFlow(initial)
    override val sessionFlow: Flow<SessionData> = state.asStateFlow()

    override suspend fun currentSession(): SessionData = state.value

    override suspend fun getOrCreateDeviceId(): String = state.value.deviceId.ifBlank { "dev-generated" }

    override suspend fun saveTokens(accessToken: String, refreshToken: String) {
        state.update { it.copy(accessToken = accessToken, refreshToken = refreshToken) }
    }

    override suspend fun saveSession(session: SessionData) {
        state.value = session
    }

    override suspend fun updateThemeMode(themeMode: String) {
        state.update { it.copy(themeMode = themeMode) }
    }

    override suspend fun clearAuthSession() {
        state.update { current ->
            SessionData(
                themeMode = current.themeMode,
                deviceId = current.deviceId,
            )
        }
    }
}
