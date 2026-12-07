package com.mouzamappro.core.network

import com.mouzamappro.core.offline.SessionStore
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.call.save
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.HttpSend
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.DEFAULT
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.plugin
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.encodedPath
import io.ktor.serialization.kotlinx.json.json
import io.ktor.util.AttributeKey
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement

val DefaultNetworkJson: Json = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
    isLenient = true
}

internal val ALREADY_RETRIED_ATTRIBUTE = AttributeKey<Boolean>("mmp_already_retried_401")
@PublishedApi
internal val SESSION_REVOKED_ATTRIBUTE = AttributeKey<Boolean>("mmp_session_revoked")

private const val CONNECT_TIMEOUT_MS = 15_000L
private const val REQUEST_TIMEOUT_MS = 30_000L

private val UNAUTHENTICATED_AUTH_PATHS = setOf(
    "/auth/login",
    "/auth/register",
    "/auth/verify-email",
    "/auth/resend-otp",
    "/auth/forgot-password",
    "/auth/verify-reset-otp",
    "/auth/resend-reset-otp",
    "/auth/reset-password",
    "/auth/refresh-token",
    "/auth/google/mobile-exchange",
)

internal fun normalizeApiBaseUrl(rawBaseUrl: String): String {
    val trimmed = rawBaseUrl.trim().trimEnd('/')
    val withPrefix = if (trimmed.endsWith("/api/v1")) {
        trimmed
    } else {
        "$trimmed/api/v1"
    }
    return "$withPrefix/"
}

private fun isUnauthenticatedAuthRoute(encodedPath: String): Boolean =
    UNAUTHENTICATED_AUTH_PATHS.any { suffix -> encodedPath.endsWith(suffix) }

private fun HttpClientConfig<*>.installSharedPlugins(
    json: Json,
    apiBaseUrl: String,
    appVersionName: String,
    enableLogging: Boolean,
) {
    install(ContentNegotiation) {
        json(json)
    }

    install(HttpTimeout) {
        connectTimeoutMillis = CONNECT_TIMEOUT_MS
        requestTimeoutMillis = REQUEST_TIMEOUT_MS
        socketTimeoutMillis = REQUEST_TIMEOUT_MS
    }

    install(DefaultRequest) {
        url(normalizeApiBaseUrl(apiBaseUrl))
        header("X-App-Version", appVersionName)
        header("X-App-Platform", "android")
    }

    if (enableLogging) {
        install(Logging) {
            logger = Logger.DEFAULT
            level = LogLevel.HEADERS
            sanitizeHeader { header ->
                header.equals(HttpHeaders.Authorization, ignoreCase = true) ||
                    header.equals(HttpHeaders.Cookie, ignoreCase = true) ||
                    header.equals(HttpHeaders.SetCookie, ignoreCase = true)
            }
        }
    }
}

/**
 * Creates the non-authenticating Ktor [HttpClient] used exclusively by [TokenRefresher].
 */
fun createRefreshHttpClient(
    engine: HttpClientEngine,
    json: Json,
    apiBaseUrl: String,
    appVersionName: String,
    enableLogging: Boolean = false,
): HttpClient = HttpClient(engine) {
    installSharedPlugins(
        json = json,
        apiBaseUrl = apiBaseUrl,
        appVersionName = appVersionName,
        enableLogging = enableLogging,
    )
}

/**
 * Creates the primary Ktor [HttpClient] with Bearer token injection and single-flight 401 retry.
 */
fun createAuthenticatedHttpClient(
    engine: HttpClientEngine,
    json: Json,
    apiBaseUrl: String,
    appVersionName: String,
    sessionStore: SessionStore,
    tokenRefresher: TokenRefresher,
    enableLogging: Boolean = false,
): HttpClient {
    val client = HttpClient(engine) {
        installSharedPlugins(
            json = json,
            apiBaseUrl = apiBaseUrl,
            appVersionName = appVersionName,
            enableLogging = enableLogging,
        )
    }

    client.plugin(HttpSend).intercept { request ->
        val path = request.url.encodedPath
        val isPublicAuthRoute = isUnauthenticatedAuthRoute(path)

        var sentAccessToken = request.headers[HttpHeaders.Authorization]
            ?.removePrefix("Bearer ")
            ?.trim()
            ?.takeIf { it.isNotBlank() }

        if (!isPublicAuthRoute && !request.headers.contains(HttpHeaders.Authorization)) {
            val storedToken = sessionStore.currentSession().accessToken?.takeIf { it.isNotBlank() }
            if (storedToken != null) {
                request.headers[HttpHeaders.Authorization] = "Bearer $storedToken"
                sentAccessToken = storedToken
            }
        }

        val retryRequest = HttpRequestBuilder().takeFrom(request)
        val originalCall = execute(request)

        val alreadyRetried = request.attributes.getOrNull(ALREADY_RETRIED_ATTRIBUTE) == true
        if (originalCall.response.status != HttpStatusCode.Unauthorized ||
            isPublicAuthRoute ||
            alreadyRetried
        ) {
            return@intercept originalCall
        }

        val savedCall = originalCall.save()
        if (hasSessionRevokedError(savedCall.response.bodyAsText(), json)) {
            tokenRefresher.revokeSessionLocally()
            savedCall.attributes.put(SESSION_REVOKED_ATTRIBUTE, true)
            return@intercept savedCall
        }

        when (val outcome = tokenRefresher.refreshAccessToken(sentAccessToken)) {
            is RefreshOutcome.Refreshed -> {
                retryRequest.attributes.put(ALREADY_RETRIED_ATTRIBUTE, true)
                retryRequest.headers[HttpHeaders.Authorization] = "Bearer ${outcome.accessToken}"
                execute(retryRequest)
            }

            is RefreshOutcome.SessionRevoked -> {
                savedCall.attributes.put(SESSION_REVOKED_ATTRIBUTE, true)
                savedCall
            }

            RefreshOutcome.Failed -> savedCall
        }
    }

    return client
}

private fun hasSessionRevokedError(rawBody: String, json: Json): Boolean {
    if (rawBody.isBlank()) return false
    return try {
        val envelope = json.decodeFromString<ApiEnvelope<JsonElement?>>(rawBody)
        envelope.error?.code?.trim()?.equals("SESSION_REVOKED", ignoreCase = true) == true
    } catch (_: SerializationException) {
        false
    }
}
