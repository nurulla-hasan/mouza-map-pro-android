package com.mouzamappro.feature.auth.data

import com.google.common.truth.Truth.assertThat
import com.mouzamappro.core.common.AppError
import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.common.toBengaliMessage
import com.mouzamappro.core.database.PendingMutationStatus
import com.mouzamappro.core.database.dao.PendingMutationDao
import com.mouzamappro.core.database.entity.PendingMutationEntity
import com.mouzamappro.core.network.DefaultNetworkJson
import com.mouzamappro.core.offline.SessionData
import com.mouzamappro.core.offline.SessionStore
import com.mouzamappro.feature.auth.domain.LogoutResult
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestData
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.TextContent
import io.ktor.http.encodedPath
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import org.junit.Test

class AuthRepositoryImplTest {

    @Test
    fun `login sends device metadata and persists tokens and user into SessionStore`() = runTest {
        val requests = mutableListOf<HttpRequestData>()
        val store = FakeSessionStore(
            SessionData(
                themeMode = SessionData.THEME_DARK,
                deviceId = "dev-001",
                offlineLeaseToken = "existing-lease",
            ),
        )
        val repo = createRepository(
            store = store,
            deviceMetadata = DeviceMetadata(
                deviceId = "dev-001",
                deviceName = "Google Pixel 9",
                deviceModel = "Pixel 9",
            ),
        ) { request ->
            requests += request
            assertThat(request.url.encodedPath).isEqualTo("/api/v1/auth/login")
            val bodyText = (request.body as TextContent).text
            val payload = DefaultNetworkJson.decodeFromString<LoginRequestDto>(bodyText)
            assertThat(payload.email).isEqualTo("surveyor@example.com")
            assertThat(payload.password).isEqualTo("Secret123!")
            assertThat(payload.deviceId).isEqualTo("dev-001")
            assertThat(payload.deviceName).isEqualTo("Google Pixel 9")
            assertThat(payload.deviceModel).isEqualTo("Pixel 9")

            respondSessionSuccess(
                accessToken = "access-login",
                refreshToken = "refresh-login",
                userJson = userJson(id = "u-1", name = "Karim", email = "surveyor@example.com", isSubscribed = true),
            )
        }

        val result = repo.login("  SURVEYOR@EXAMPLE.COM ", "Secret123!")

        assertThat(result).isInstanceOf(AppResult.Success::class.java)
        val user = (result as AppResult.Success).data
        assertThat(user.id).isEqualTo("u-1")
        assertThat(user.isSubscribed).isTrue()

        val saved = store.currentSession()
        assertThat(saved.accessToken).isEqualTo("access-login")
        assertThat(saved.refreshToken).isEqualTo("refresh-login")
        assertThat(saved.userId).isEqualTo("u-1")
        assertThat(saved.userName).isEqualTo("Karim")
        assertThat(saved.userEmail).isEqualTo("surveyor@example.com")
        assertThat(saved.isSubscribed).isTrue()
        assertThat(saved.themeMode).isEqualTo(SessionData.THEME_DARK)
        assertThat(saved.offlineLeaseToken).isEqualTo("existing-lease")
        assertThat(requests).hasSize(1)
    }

    @Test
    fun `register and verifyEmail persist session on verification`() = runTest {
        val store = FakeSessionStore()
        val repo = createRepository(store = store) { request ->
            when (request.url.encodedPath) {
                "/api/v1/auth/register" -> {
                    val body = DefaultNetworkJson.decodeFromString<RegisterRequestDto>((request.body as TextContent).text)
                    assertThat(body.name).isEqualTo("Rahim")
                    assertThat(body.email).isEqualTo("rahim@example.com")
                    respondJson(
                        """
                        {
                          "success": true,
                          "statusCode": 201,
                          "message": "Verification code sent",
                          "data": { "email": "rahim@example.com" }
                        }
                        """.trimIndent(),
                        HttpStatusCode.Created,
                    )
                }

                "/api/v1/auth/verify-email" -> {
                    val body = DefaultNetworkJson.decodeFromString<VerifyEmailRequestDto>((request.body as TextContent).text)
                    assertThat(body.email).isEqualTo("rahim@example.com")
                    assertThat(body.otp).isEqualTo("123456")
                    respondSessionSuccess(
                        accessToken = "access-verified",
                        refreshToken = "refresh-verified",
                        userJson = userJson(id = "u-2", name = "Rahim", email = "rahim@example.com", isSubscribed = false),
                    )
                }

                else -> error("Unexpected path: ${request.url.encodedPath}")
            }
        }

        val registerResult = repo.register(" Rahim ", "RAHIM@example.com", "Password123!")
        assertThat(registerResult).isEqualTo(AppResult.Success("rahim@example.com"))

        val verifyResult = repo.verifyEmail("rahim@example.com", "123456")
        assertThat(verifyResult).isInstanceOf(AppResult.Success::class.java)
        assertThat(store.currentSession().accessToken).isEqualTo("access-verified")
        assertThat(store.currentSession().userId).isEqualTo("u-2")
    }

    @Test
    fun `otp and password reset endpoints succeed with null data envelopes`() = runTest {
        val visitedPaths = mutableListOf<String>()
        val repo = createRepository { request ->
            visitedPaths += request.url.encodedPath
            respondJson(
                """
                {
                  "success": true,
                  "statusCode": 200,
                  "message": "OK",
                  "data": null
                }
                """.trimIndent(),
            )
        }

        assertThat(repo.resendOtp("user@example.com")).isEqualTo(AppResult.Success(Unit))
        assertThat(repo.forgotPassword("user@example.com")).isEqualTo(AppResult.Success(Unit))
        assertThat(repo.verifyResetOtp("user@example.com", "654321")).isEqualTo(AppResult.Success(Unit))
        assertThat(repo.resendResetOtp("user@example.com")).isEqualTo(AppResult.Success(Unit))
        assertThat(
            repo.resetPassword("user@example.com", "654321", "NewPass123!", "NewPass123!"),
        ).isEqualTo(AppResult.Success(Unit))

        assertThat(visitedPaths).containsExactly(
            "/api/v1/auth/resend-otp",
            "/api/v1/auth/forgot-password",
            "/api/v1/auth/verify-reset-otp",
            "/api/v1/auth/resend-reset-otp",
            "/api/v1/auth/reset-password",
        ).inOrder()
    }

    @Test
    fun `refreshCurrentUser updates stored user profile while preserving tokens`() = runTest {
        val store = FakeSessionStore(
            SessionData(
                accessToken = "keep-access",
                refreshToken = "keep-refresh",
                userId = "u-3",
                userName = "Old Name",
                userEmail = "old@example.com",
                isSubscribed = false,
                deviceId = "dev-keep",
            ),
        )
        val repo = createRepository(store = store) { request ->
            assertThat(request.url.encodedPath).isEqualTo("/api/v1/auth/me")
            respondJson(
                """
                {
                  "success": true,
                  "statusCode": 200,
                  "message": "Current user retrieved",
                  "data": {
                    "user": ${userJson(id = "u-3", name = "Updated Name", email = "old@example.com", isSubscribed = true)}
                  }
                }
                """.trimIndent(),
            )
        }

        val result = repo.refreshCurrentUser()

        assertThat(result).isInstanceOf(AppResult.Success::class.java)
        val session = store.currentSession()
        assertThat(session.accessToken).isEqualTo("keep-access")
        assertThat(session.refreshToken).isEqualTo("keep-refresh")
        assertThat(session.userName).isEqualTo("Updated Name")
        assertThat(session.isSubscribed).isTrue()
    }

    @Test
    fun `googleMobileExchange sends device headers and PKCE body and persists session`() = runTest {
        val store = FakeSessionStore()
        val repo = createRepository(
            store = store,
            deviceMetadata = DeviceMetadata(
                deviceId = "dev-google-1",
                deviceName = "Samsung Galaxy A55",
                deviceModel = "SM-A556E",
            ),
        ) { request ->
            assertThat(request.url.encodedPath).isEqualTo("/api/v1/auth/google/mobile-exchange")
            assertThat(request.headers["X-Device-Id"]).isEqualTo("dev-google-1")
            assertThat(request.headers["X-Device-Name"]).isEqualTo("Samsung Galaxy A55")
            assertThat(request.headers["X-Device-Model"]).isEqualTo("SM-A556E")

            val payload = DefaultNetworkJson.decodeFromString<GoogleMobileExchangeRequestDto>(
                (request.body as TextContent).text,
            )
            assertThat(payload.code).isEqualTo("11111111-2222-3333-4444-555555555555")
            assertThat(payload.codeVerifier).isEqualTo("verifier-value-1234567890123456789012")

            respondSessionSuccess(
                accessToken = "google-access",
                refreshToken = "google-refresh",
                userJson = userJson(id = "u-g1", name = "Google User", email = "g@example.com", isSubscribed = true),
            )
        }

        val result = repo.exchangeGoogleAuthCode(
            code = "11111111-2222-3333-4444-555555555555",
            codeVerifier = "verifier-value-1234567890123456789012",
        )

        assertThat(result).isInstanceOf(AppResult.Success::class.java)
        assertThat(store.currentSession().accessToken).isEqualTo("google-access")
        assertThat(store.currentSession().refreshToken).isEqualTo("google-refresh")
        assertThat(store.currentSession().deviceId).isEqualTo("dev-google-1")
    }

    @Test
    fun `maps backend error envelopes to Bengali AppError messages`() = runTest {
        val repo = createRepository { request ->
            when (request.url.encodedPath) {
                "/api/v1/auth/login" -> respondJson(
                    """
                    {
                      "success": false,
                      "statusCode": 401,
                      "message": "Invalid credentials",
                      "error": { "code": "UNAUTHORIZED", "message": "Invalid credentials" }
                    }
                    """.trimIndent(),
                    HttpStatusCode.Unauthorized,
                )

                "/api/v1/auth/register" -> respondJson(
                    """
                    {
                      "success": false,
                      "statusCode": 409,
                      "message": "This email already exists",
                      "error": { "code": "CONFLICT", "message": "This email already exists" }
                    }
                    """.trimIndent(),
                    HttpStatusCode.Conflict,
                )

                "/api/v1/auth/verify-email" -> respondJson(
                    """
                    {
                      "success": false,
                      "statusCode": 422,
                      "message": "Validation failed",
                      "error": {
                        "code": "VALIDATION_ERROR",
                        "message": "Validation failed",
                        "details": [
                          { "path": "otp", "message": "OTP must be 6 digits" }
                        ]
                      }
                    }
                    """.trimIndent(),
                    HttpStatusCode.UnprocessableEntity,
                )

                else -> respondJson(
                    """
                    {
                      "success": false,
                      "statusCode": 429,
                      "message": "Too many requests",
                      "error": { "code": "RATE_LIMIT_EXCEEDED", "message": "Too many requests" }
                    }
                    """.trimIndent(),
                    HttpStatusCode.TooManyRequests,
                )
            }
        }

        val loginError = (repo.login("a@b.com", "wrong") as AppResult.Error).error
        assertThat(loginError).isInstanceOf(AppError.Unauthorized::class.java)
        assertThat(loginError.toBengaliMessage()).contains("লগইন")

        val registerError = (repo.register("Ab", "a@b.com", "12345678") as AppResult.Error).error
        assertThat(registerError).isInstanceOf(AppError.Conflict::class.java)
        assertThat(registerError.toBengaliMessage()).contains("ব্যবহৃত")

        val verifyError = (repo.verifyEmail("a@b.com", "12") as AppResult.Error).error
        assertThat(verifyError).isInstanceOf(AppError.ValidationError::class.java)
        assertThat((verifyError as AppError.ValidationError).fieldErrors).containsEntry("otp", "OTP must be 6 digits")
        assertThat(verifyError.toBengaliMessage()).contains("যাচাই")

        val rateLimitError = (repo.resendOtp("a@b.com") as AppResult.Error).error
        assertThat(rateLimitError).isInstanceOf(AppError.RateLimitExceeded::class.java)
        assertThat(rateLimitError.toBengaliMessage()).contains("কিছুক্ষণ পর")
    }

    @Test
    fun `safe logout guard blocks when pending mutations exist unless forced`() = runTest {
        var logoutCallCount = 0
        val store = FakeSessionStore(
            SessionData(
                accessToken = "active-access",
                refreshToken = "active-refresh",
                userId = "u-9",
                themeMode = SessionData.THEME_LIGHT,
                deviceId = "dev-9",
            ),
        )
        val pendingDao = FakePendingMutationDao(pendingCount = 3)
        val repo = createRepository(
            store = store,
            pendingMutationDao = pendingDao,
        ) { request ->
            if (request.url.encodedPath == "/api/v1/auth/logout") {
                logoutCallCount++
            }
            respondJson(
                """
                {
                  "success": true,
                  "statusCode": 200,
                  "message": "Logout successful",
                  "data": null
                }
                """.trimIndent(),
            )
        }

        val blocked = repo.logout(force = false)
        assertThat(blocked).isInstanceOf(AppResult.Success::class.java)
        val blockedPayload = (blocked as AppResult.Success).data
        assertThat(blockedPayload).isInstanceOf(LogoutResult.BlockedByPendingSync::class.java)
        assertThat((blockedPayload as LogoutResult.BlockedByPendingSync).pendingCount).isEqualTo(3)
        assertThat(blockedPayload.messageBn).contains("অফলাইন হিসাব")
        assertThat(logoutCallCount).isEqualTo(0)
        assertThat(store.currentSession().isAuthenticated).isTrue()

        val forced = repo.logout(force = true)
        assertThat(forced).isEqualTo(AppResult.Success(LogoutResult.LoggedOut))
        assertThat(logoutCallCount).isEqualTo(1)
        assertThat(store.currentSession().isAuthenticated).isFalse()
        assertThat(store.currentSession().themeMode).isEqualTo(SessionData.THEME_LIGHT)
        assertThat(store.currentSession().deviceId).isEqualTo("dev-9")
    }

    @Test
    fun `logout succeeds immediately when pending mutation count is zero`() = runTest {
        var capturedRefreshToken: String? = null
        val store = FakeSessionStore(
            SessionData(
                accessToken = "active-access",
                refreshToken = "refresh-to-revoke",
                userId = "u-10",
                deviceId = "dev-10",
            ),
        )
        val repo = createRepository(
            store = store,
            pendingMutationDao = FakePendingMutationDao(pendingCount = 0),
        ) { request ->
            assertThat(request.url.encodedPath).isEqualTo("/api/v1/auth/logout")
            val body = DefaultNetworkJson.decodeFromString<LogoutRequestDto>((request.body as TextContent).text)
            capturedRefreshToken = body.refreshToken
            respondJson(
                """
                {
                  "success": true,
                  "statusCode": 200,
                  "message": "Logout successful",
                  "data": null
                }
                """.trimIndent(),
            )
        }

        val result = repo.logout(force = false)

        assertThat(result).isEqualTo(AppResult.Success(LogoutResult.LoggedOut))
        assertThat(capturedRefreshToken).isEqualTo("refresh-to-revoke")
        assertThat(store.currentSession().isAuthenticated).isFalse()
    }

    private fun createRepository(
        store: FakeSessionStore = FakeSessionStore(),
        pendingMutationDao: FakePendingMutationDao = FakePendingMutationDao(),
        deviceMetadata: DeviceMetadata = DeviceMetadata("dev-default", "Pixel", "Pixel"),
        handler: suspend io.ktor.client.engine.mock.MockRequestHandleScope.(HttpRequestData) -> io.ktor.client.request.HttpResponseData,
    ): AuthRepositoryImpl {
        val client = HttpClient(MockEngine(handler)) {
            install(ContentNegotiation) {
                json(DefaultNetworkJson)
            }
            install(DefaultRequest) {
                url("https://api.example.com/api/v1/")
            }
        }
        val remoteDataSource = AuthRemoteDataSource(client, DefaultNetworkJson)
        val deviceInfoProvider = object : DeviceInfoProvider {
            override suspend fun getDeviceMetadata(): DeviceMetadata = deviceMetadata
        }
        return AuthRepositoryImpl(
            remoteDataSource = remoteDataSource,
            sessionStore = store,
            pendingMutationDao = pendingMutationDao,
            deviceInfoProvider = deviceInfoProvider,
        )
    }

    private fun io.ktor.client.engine.mock.MockRequestHandleScope.respondSessionSuccess(
        accessToken: String,
        refreshToken: String,
        userJson: String,
    ) = respondJson(
        """
        {
          "success": true,
          "statusCode": 200,
          "message": "OK",
          "data": {
            "user": $userJson,
            "accessToken": "$accessToken",
            "refreshToken": "$refreshToken"
          }
        }
        """.trimIndent(),
    )

    private fun io.ktor.client.engine.mock.MockRequestHandleScope.respondJson(
        content: String,
        status: HttpStatusCode = HttpStatusCode.OK,
    ) = respond(
        content = content,
        status = status,
        headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
    )

    private fun userJson(
        id: String,
        name: String,
        email: String,
        isSubscribed: Boolean,
    ): String = """
        {
          "id": "$id",
          "name": "$name",
          "email": "$email",
          "role": "USER",
          "status": "ACTIVE",
          "isSubscribed": $isSubscribed
        }
    """.trimIndent()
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

private class FakePendingMutationDao(
    private val pendingCount: Int = 0,
) : PendingMutationDao {
    private val countFlow = MutableStateFlow(pendingCount)

    override suspend fun getPendingFifo(): List<PendingMutationEntity> = emptyList()

    override suspend fun countPending(): Int = pendingCount

    override fun observePendingCount(): Flow<Int> = countFlow.asStateFlow()

    override suspend fun insert(mutation: PendingMutationEntity): Long = 1L

    override suspend fun updateStatusAndRetry(
        id: Long,
        status: PendingMutationStatus,
        retryCount: Int,
        lastError: String?,
        updatedAt: Long,
    ) = Unit

    override suspend fun deleteById(id: Long) = Unit

    override suspend fun deleteByClientMutationId(clientMutationId: String) = Unit

    override suspend fun clearAll() = Unit
}
