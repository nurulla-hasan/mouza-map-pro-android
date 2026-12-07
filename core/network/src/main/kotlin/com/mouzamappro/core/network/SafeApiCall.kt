package com.mouzamappro.core.network

import com.mouzamappro.core.common.AppError
import com.mouzamappro.core.common.AppResult
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import java.io.IOException
import java.net.SocketTimeoutException

/**
 * Executes a Ktor call returning [ApiEnvelope]<[T]> and converts HTTP, envelope, and transport
 * failures into [AppResult.Error] while always propagating [CancellationException].
 */
@Suppress("TooGenericExceptionCaught")
suspend inline fun <reified T> safeApiCall(
    json: Json = DefaultNetworkJson,
    crossinline block: suspend () -> HttpResponse,
): AppResult<T> {
    return try {
        val response = block()
        val statusCode = response.status.value

        if (response.call.attributes.getOrNull(SESSION_REVOKED_ATTRIBUTE) == true) {
            return AppResult.Error(AppError.SessionRevoked())
        }

        val rawBody = response.bodyAsText()
        if (statusCode in 200..299) {
            val envelope = json.decodeFromString<ApiEnvelope<T>>(rawBody)
            if (envelope.success && envelope.data != null) {
                AppResult.Success(envelope.data)
            } else {
                AppResult.Error(mapEnvelopeError(statusCode, envelope))
            }
        } else {
            val errorEnvelope = decodeErrorEnvelope(rawBody, json)
            AppResult.Error(mapEnvelopeError(statusCode, errorEnvelope))
        }
    } catch (ce: CancellationException) {
        throw ce
    } catch (timeout: HttpRequestTimeoutException) {
        AppResult.Error(AppError.Timeout(timeout.message))
    } catch (timeout: ConnectTimeoutException) {
        AppResult.Error(AppError.Timeout(timeout.message))
    } catch (timeout: SocketTimeoutException) {
        AppResult.Error(AppError.Timeout(timeout.message))
    } catch (io: IOException) {
        AppResult.Error(AppError.NetworkError(io.message))
    } catch (serialization: SerializationException) {
        AppResult.Error(AppError.Unknown(serialization.message))
    } catch (t: Throwable) {
        AppResult.Error(AppError.Unknown(t.message))
    }
}

/**
 * Executes a Ktor call returning [ApiEnvelope] where `data` may be `null` (e.g. OTP/reset/logout)
 * and succeeds whenever `statusCode in 200..299` and `envelope.success == true`.
 */
@Suppress("TooGenericExceptionCaught")
suspend inline fun safeApiCallUnit(
    json: Json = DefaultNetworkJson,
    crossinline block: suspend () -> HttpResponse,
): AppResult<Unit> {
    return try {
        val response = block()
        val statusCode = response.status.value

        if (response.call.attributes.getOrNull(SESSION_REVOKED_ATTRIBUTE) == true) {
            return AppResult.Error(AppError.SessionRevoked())
        }

        val rawBody = response.bodyAsText()
        if (statusCode in 200..299) {
            if (rawBody.isBlank()) {
                return AppResult.Success(Unit)
            }
            val envelope = json.decodeFromString<ApiEnvelope<JsonElement?>>(rawBody)
            if (envelope.success) {
                AppResult.Success(Unit)
            } else {
                AppResult.Error(mapEnvelopeError(statusCode, envelope))
            }
        } else {
            val errorEnvelope = decodeErrorEnvelope(rawBody, json)
            AppResult.Error(mapEnvelopeError(statusCode, errorEnvelope))
        }
    } catch (ce: CancellationException) {
        throw ce
    } catch (timeout: HttpRequestTimeoutException) {
        AppResult.Error(AppError.Timeout(timeout.message))
    } catch (timeout: ConnectTimeoutException) {
        AppResult.Error(AppError.Timeout(timeout.message))
    } catch (timeout: SocketTimeoutException) {
        AppResult.Error(AppError.Timeout(timeout.message))
    } catch (io: IOException) {
        AppResult.Error(AppError.NetworkError(io.message))
    } catch (serialization: SerializationException) {
        AppResult.Error(AppError.Unknown(serialization.message))
    } catch (t: Throwable) {
        AppResult.Error(AppError.Unknown(t.message))
    }
}

@PublishedApi
internal fun decodeErrorEnvelope(rawBody: String, json: Json): ApiEnvelope<JsonElement?>? {
    if (rawBody.isBlank()) return null
    return try {
        json.decodeFromString<ApiEnvelope<JsonElement?>>(rawBody)
    } catch (_: SerializationException) {
        null
    }
}

@PublishedApi
internal fun <T> mapEnvelopeError(
    statusCode: Int,
    envelope: ApiEnvelope<T>?,
): AppError {
    val fieldErrors = envelope?.error?.details
        ?.mapNotNull { detail ->
            val key = detail.resolvedFieldName().trim()
            val message = detail.message.trim()
            if (key.isNotEmpty() && message.isNotEmpty()) key to message else null
        }
        ?.toMap()
        .orEmpty()

    return AppError.fromBackendResponse(
        statusCode = statusCode,
        errorCode = envelope?.error?.code,
        message = envelope?.error?.message ?: envelope?.message?.takeIf { it.isNotBlank() },
        fieldErrors = fieldErrors,
    )
}
