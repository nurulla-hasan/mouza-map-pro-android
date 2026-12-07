package com.mouzamappro.core.network

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.mouzamappro.core.common.AppError
import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.common.SessionEvent
import com.mouzamappro.core.common.SessionEventBus
import com.mouzamappro.core.offline.SessionData
import com.mouzamappro.core.offline.SessionStore
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.client.request.get
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.TextContent
import io.ktor.http.encodedPath
import io.ktor.http.headersOf
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.io.IOException
import java.util.UUID
import java.util.concurrent.atomic.AtomicInteger

class SingleFlightTokenRefreshTest {

    @Test
    fun concurrent401Requests_triggerExactlyOneRefresh_andBothSucceedOnRetry() = runTest {
        val store = InMemorySessionStore(
            SessionData(
                accessToken = "expired-access-token",
                refreshToken = "valid-refresh-token",
                deviceId = "device-123",
                themeMode = SessionData.THEME_DARK,
            ),
        )

        val refreshCount = AtomicInteger(0)
        val firstRefreshStarted = CompletableDeferred<Unit>()
        val releaseRefresh = CompletableDeferred<Unit>()
        val seenProtectedHeaders = mutableListOf<Pair<String?, String?>>()

        val mockEngine = MockEngine { request ->
            val path = request.url.encodedPath
            when {
                path == "/api/v1/auth/refresh-token" && request.method == HttpMethod.Post -> {
                    val count = refreshCount.incrementAndGet()
                    assertThat(request.headers[HttpHeaders.Authorization]).isNull()
                    val bodyText = (request.body as TextContent).text
                    assertThat(bodyText).contains("valid-refresh-token")
                    if (count == 1) {
                        firstRefreshStarted.complete(Unit)
                        releaseRefresh.await()
                    }
                    respond(
                        content = """
                            {
                              "success": true,
                              "statusCode": 200,
                              "message": "Tokens refreshed successfully",
                              "data": {
                                "accessToken": "fresh-access-token",
                                "refreshToken": "fresh-refresh-token"
                              }
                            }
                        """.trimIndent(),
                        status = HttpStatusCode.OK,
                        headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
                    )
                }

                path == "/api/v1/calculations" -> {
                    seenProtectedHeaders += request.headers["X-App-Platform"] to request.headers["X-App-Version"]
                    val auth = request.headers[HttpHeaders.Authorization]
                    if (auth == "Bearer fresh-access-token") {
                        respond(
                            content = """
                                {
                                  "success": true,
                                  "statusCode": 200,
                                  "message": "OK",
                                  "data": "ok-${request.url.parameters["id"]}"
                                }
                            """.trimIndent(),
                            status = HttpStatusCode.OK,
                            headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
                        )
                    } else {
                        respond(
                            content = """
                                {
                                  "success": false,
                                  "statusCode": 401,
                                  "message": "Access token has expired",
                                  "error": { "code": "APP_ERROR", "message": "Access token has expired" }
                                }
                            """.trimIndent(),
                            status = HttpStatusCode.Unauthorized,
                            headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
                        )
                    }
                }

                else -> respondError(HttpStatusCode.NotFound)
            }
        }

        val eventBus = SessionEventBus()
        val refreshClient = createRefreshHttpClient(
            engine = mockEngine,
            json = DefaultNetworkJson,
            apiBaseUrl = "https://api.example.com/api/v1",
            appVersionName = "2.0.0",
        )
        val refresher = TokenRefresher(
            refreshHttpClient = refreshClient,
            sessionStore = store,
            sessionEventBus = eventBus,
            json = DefaultNetworkJson,
        )
        val client = createAuthenticatedHttpClient(
            engine = mockEngine,
            json = DefaultNetworkJson,
            apiBaseUrl = "https://api.example.com/api/v1",
            appVersionName = "2.0.0",
            sessionStore = store,
            tokenRefresher = refresher,
        )

        val firstCall = async {
            safeApiCall<String>(DefaultNetworkJson) {
                client.get("calculations?id=1")
            }
        }
        firstRefreshStarted.await()
        val secondCall = async {
            safeApiCall<String>(DefaultNetworkJson) {
                client.get("calculations?id=2")
            }
        }
        releaseRefresh.complete(Unit)

        val results = awaitAll(firstCall, secondCall)
        assertThat(results[0]).isEqualTo(AppResult.Success("ok-1"))
        assertThat(results[1]).isEqualTo(AppResult.Success("ok-2"))
        assertThat(refreshCount.get()).isEqualTo(1)
        assertThat(seenProtectedHeaders).containsExactly(
            "android" to "2.0.0",
            "android" to "2.0.0",
            "android" to "2.0.0",
            "android" to "2.0.0",
        )

        val updatedSession = store.currentSession()
        assertThat(updatedSession.accessToken).isEqualTo("fresh-access-token")
        assertThat(updatedSession.refreshToken).isEqualTo("fresh-refresh-token")
    }

    @Test
    fun sessionRevokedDuringRefresh_clearsAuthSession_andEmitsSessionRevokedEvent() = runTest {
        val store = InMemorySessionStore(
            SessionData(
                accessToken = "stale-access",
                refreshToken = "revoked-refresh",
                userId = "user-42",
                themeMode = SessionData.THEME_LIGHT,
                deviceId = "device-keep-me",
            ),
        )

        val mockEngine = MockEngine { request ->
            when (request.url.encodedPath) {
                "/api/v1/auth/refresh-token" -> respond(
                    content = """
                        {
                          "success": false,
                          "statusCode": 401,
                          "message": "Your session has been revoked. Please log in again.",
                          "error": {
                            "code": "SESSION_REVOKED",
                            "message": "Your session has been revoked. Please log in again."
                          }
                        }
                    """.trimIndent(),
                    status = HttpStatusCode.Unauthorized,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
                )

                else -> respond(
                    content = """
                        {
                          "success": false,
                          "statusCode": 401,
                          "message": "Access token has expired"
                        }
                    """.trimIndent(),
                    status = HttpStatusCode.Unauthorized,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
                )
            }
        }

        val eventBus = SessionEventBus()
        val refreshClient = createRefreshHttpClient(
            engine = mockEngine,
            json = DefaultNetworkJson,
            apiBaseUrl = "https://api.example.com",
            appVersionName = "2.0.0",
        )
        val refresher = TokenRefresher(refreshClient, store, eventBus, DefaultNetworkJson)
        val client = createAuthenticatedHttpClient(
            engine = mockEngine,
            json = DefaultNetworkJson,
            apiBaseUrl = "https://api.example.com",
            appVersionName = "2.0.0",
            sessionStore = store,
            tokenRefresher = refresher,
        )

        eventBus.events.test {
            val result = safeApiCall<String>(DefaultNetworkJson) {
                client.get("auth/me")
            }

            assertThat(result).isInstanceOf(AppResult.Error::class.java)
            val error = (result as AppResult.Error).error
            assertThat(error).isInstanceOf(AppError.SessionRevoked::class.java)

            val event = awaitItem()
            assertThat(event).isInstanceOf(SessionEvent.SessionRevoked::class.java)

            val cleared = store.currentSession()
            assertThat(cleared.isAuthenticated).isFalse()
            assertThat(cleared.userId).isNull()
            assertThat(cleared.deviceId).isEqualTo("device-keep-me")
            assertThat(cleared.themeMode).isEqualTo(SessionData.THEME_LIGHT)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun appConfigRemoteDataSource_parsesVersionConfigEnvelopeCleanly() = runTest {
        val mockEngine = MockEngine { request ->
            assertThat(request.url.encodedPath).isEqualTo("/api/v1/app-config/version")
            assertThat(request.url.parameters["platform"]).isEqualTo("android")
            respond(
                content = """
                    {
                      "success": true,
                      "statusCode": 200,
                      "message": "App version configuration retrieved successfully.",
                      "data": {
                        "latestVersion": "2.1.0",
                        "minRequiredVersion": "2.0.0",
                        "forceUpdate": true,
                        "downloadUrl": "https://example.com/mmp.apk"
                      }
                    }
                """.trimIndent(),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
            )
        }

        val store = InMemorySessionStore()
        val eventBus = SessionEventBus()
        val refreshClient = createRefreshHttpClient(
            engine = mockEngine,
            json = DefaultNetworkJson,
            apiBaseUrl = "https://api.example.com/api/v1",
            appVersionName = "2.0.0",
        )
        val refresher = TokenRefresher(refreshClient, store, eventBus, DefaultNetworkJson)
        val client = createAuthenticatedHttpClient(
            engine = mockEngine,
            json = DefaultNetworkJson,
            apiBaseUrl = "https://api.example.com/api/v1",
            appVersionName = "2.0.0",
            sessionStore = store,
            tokenRefresher = refresher,
        )

        val remote = AppConfigRemoteDataSource(client, DefaultNetworkJson)
        val result = remote.getVersionConfig()

        assertThat(result).isEqualTo(
            AppResult.Success(
                AppVersionConfigDto(
                    latestVersion = "2.1.0",
                    minRequiredVersion = "2.0.0",
                    forceUpdate = true,
                    downloadUrl = "https://example.com/mmp.apk",
                ),
            ),
        )
        assertThat((result as AppResult.Success).data.effectiveMinVersion()).isEqualTo("2.0.0")
    }

    @Test
    fun safeApiCall_mapsBackendErrorsAndIOException_andRethrowsCancellationException() = runTest {
        val mockEngine = MockEngine { request ->
            when (request.url.encodedPath) {
                "/api/v1/pro" -> respond(
                    content = """
                        {
                          "success": false,
                          "statusCode": 403,
                          "message": "PRO subscription required",
                          "error": { "code": "SUBSCRIPTION_INACTIVE" }
                        }
                    """.trimIndent(),
                    status = HttpStatusCode.Forbidden,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
                )

                "/api/v1/validate" -> respond(
                    content = """
                        {
                          "success": false,
                          "statusCode": 422,
                          "message": "Request validation failed",
                          "error": {
                            "code": "VALIDATION_ERROR",
                            "details": [{ "path": "email", "message": "Invalid email" }]
                          }
                        }
                    """.trimIndent(),
                    status = HttpStatusCode.UnprocessableEntity,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
                )

                "/api/v1/io-fail" -> throw IOException("Network unreachable")
                else -> throw CancellationException("Cancelled in test")
            }
        }

        val client = createRefreshHttpClient(
            engine = mockEngine,
            json = DefaultNetworkJson,
            apiBaseUrl = "https://api.example.com/api/v1",
            appVersionName = "2.0.0",
        )

        val proResult = safeApiCall<Unit>(DefaultNetworkJson) { client.get("pro") }
        assertThat(proResult).isEqualTo(
            AppResult.Error(AppError.SubscriptionInactive("PRO subscription required")),
        )

        val validationResult = safeApiCall<Unit>(DefaultNetworkJson) { client.get("validate") }
        assertThat(validationResult).isEqualTo(
            AppResult.Error(
                AppError.ValidationError(
                    fieldErrors = mapOf("email" to "Invalid email"),
                    serverMessage = "Request validation failed",
                ),
            ),
        )

        val networkResult = safeApiCall<Unit>(DefaultNetworkJson) { client.get("io-fail") }
        assertThat(networkResult).isEqualTo(
            AppResult.Error(AppError.NetworkError("Network unreachable")),
        )

        var caughtCancellation = false
        try {
            safeApiCall<Unit>(DefaultNetworkJson) { client.get("cancel") }
        } catch (_: CancellationException) {
            caughtCancellation = true
        }
        assertThat(caughtCancellation).isTrue()
    }

    private class InMemorySessionStore(
        initial: SessionData = SessionData(deviceId = UUID.randomUUID().toString()),
    ) : SessionStore {
        private val mutex = Mutex()
        private val state = MutableStateFlow(initial)

        override val sessionFlow: Flow<SessionData> = state.asStateFlow()

        override suspend fun currentSession(): SessionData = state.value

        override suspend fun getOrCreateDeviceId(): String = mutex.withLock {
            val current = state.value.deviceId
            if (current.isNotBlank()) return@withLock current
            val generated = UUID.randomUUID().toString()
            state.update { it.copy(deviceId = generated) }
            generated
        }

        override suspend fun saveTokens(accessToken: String, refreshToken: String) {
            mutex.withLock {
                state.update { it.copy(accessToken = accessToken, refreshToken = refreshToken) }
            }
        }

        override suspend fun saveSession(session: SessionData) {
            mutex.withLock {
                state.value = session
            }
        }

        override suspend fun updateThemeMode(themeMode: String) {
            mutex.withLock {
                state.update { it.copy(themeMode = themeMode) }
            }
        }

        override suspend fun clearAuthSession() {
            mutex.withLock {
                state.update { current ->
                    SessionData(
                        themeMode = current.themeMode,
                        deviceId = current.deviceId,
                    )
                }
            }
        }
    }
}
