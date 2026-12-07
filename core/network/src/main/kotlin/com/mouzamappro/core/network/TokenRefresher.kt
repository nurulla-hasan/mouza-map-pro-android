package com.mouzamappro.core.network

import com.mouzamappro.core.common.AppError
import com.mouzamappro.core.common.SessionEvent
import com.mouzamappro.core.common.SessionEventBus
import com.mouzamappro.core.common.toBengaliMessage
import com.mouzamappro.core.offline.SessionStore
import io.ktor.client.HttpClient
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class RefreshTokenRequestDto(
    val refreshToken: String,
)

@Serializable
data class RefreshTokenResponseDto(
    val accessToken: String,
    val refreshToken: String,
)

sealed interface RefreshOutcome {
    data class Refreshed(val accessToken: String) : RefreshOutcome
    data class SessionRevoked(val message: String? = null) : RefreshOutcome
    data object Failed : RefreshOutcome
}

/**
 * Single-flight 401 token refresh coordinator backed by a coroutine [Mutex].
 * Concurrent 401 responses share one `POST /api/v1/auth/refresh-token` request and reuse rotated tokens.
 */
@Singleton
class TokenRefresher @Inject constructor(
    @param:RefreshHttpClient private val refreshHttpClient: HttpClient,
    private val sessionStore: SessionStore,
    private val sessionEventBus: SessionEventBus,
    private val json: Json,
) {
    private val mutex = Mutex()

    @Suppress("TooGenericExceptionCaught")
    suspend fun refreshAccessToken(failedAccessToken: String?): RefreshOutcome = mutex.withLock {
        val currentSession = sessionStore.currentSession()
        val latestAccessToken = currentSession.accessToken
        if (!latestAccessToken.isNullOrBlank() && latestAccessToken != failedAccessToken) {
            return@withLock RefreshOutcome.Refreshed(latestAccessToken)
        }

        val refreshToken = currentSession.refreshToken?.takeIf { it.isNotBlank() }
            ?: return@withLock RefreshOutcome.Failed

        try {
            val response = refreshHttpClient.post("auth/refresh-token") {
                contentType(ContentType.Application.Json)
                setBody(RefreshTokenRequestDto(refreshToken = refreshToken))
            }
            val rawBody = response.bodyAsText()

            if (response.status.value in 200..299) {
                val envelope = decodeEnvelope<RefreshTokenResponseDto>(rawBody)
                val tokens = envelope?.data
                if (envelope?.success == true && tokens != null && tokens.accessToken.isNotBlank()) {
                    sessionStore.saveTokens(
                        accessToken = tokens.accessToken,
                        refreshToken = tokens.refreshToken,
                    )
                    return@withLock RefreshOutcome.Refreshed(tokens.accessToken)
                }
            }

            val errorEnvelope = decodeEnvelope<RefreshTokenResponseDto>(rawBody)
            val errorCode = errorEnvelope?.error?.code?.trim()?.uppercase()
            if (errorCode == "SESSION_REVOKED" || response.status == HttpStatusCode.Unauthorized) {
                val message = errorEnvelope?.error?.message ?: errorEnvelope?.message
                revokeSessionLocally()
                return@withLock RefreshOutcome.SessionRevoked(message)
            }

            RefreshOutcome.Failed
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: IOException) {
            RefreshOutcome.Failed
        } catch (_: SerializationException) {
            RefreshOutcome.Failed
        }
    }

    suspend fun revokeSessionLocally() {
        sessionStore.clearAuthSession()
        sessionEventBus.emit(
            SessionEvent.SessionRevoked(
                messageBn = AppError.SessionRevoked().toBengaliMessage(),
            ),
        )
    }

    private inline fun <reified T> decodeEnvelope(rawBody: String): ApiEnvelope<T>? {
        if (rawBody.isBlank()) return null
        return try {
            json.decodeFromString<ApiEnvelope<T>>(rawBody)
        } catch (_: SerializationException) {
            null
        }
    }
}
