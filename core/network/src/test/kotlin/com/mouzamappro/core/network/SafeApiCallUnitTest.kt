package com.mouzamappro.core.network

import com.google.common.truth.Truth.assertThat
import com.mouzamappro.core.common.AppError
import com.mouzamappro.core.common.AppResult
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.post
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.fail
import org.junit.Test

class SafeApiCallUnitTest {

    @Test
    fun `returns Success Unit when status is 200, success is true, and data is null`() = runTest {
        val client = createMockClient {
            respond(
                content = """
                    {
                      "success": true,
                      "statusCode": 200,
                      "message": "A new OTP has been sent",
                      "data": null
                    }
                """.trimIndent(),
                status = HttpStatusCode.OK,
                headers = jsonHeaders(),
            )
        }

        val result = safeApiCallUnit { client.post("https://example.com/api/v1/auth/resend-otp") }

        assertThat(result).isEqualTo(AppResult.Success(Unit))
        client.close()
    }

    @Test
    fun `returns Success Unit when status is 201, success is true, and data is non-null`() = runTest {
        val client = createMockClient {
            respond(
                content = """
                    {
                      "success": true,
                      "statusCode": 201,
                      "message": "Created",
                      "data": { "email": "user@example.com" }
                    }
                """.trimIndent(),
                status = HttpStatusCode.Created,
                headers = jsonHeaders(),
            )
        }

        val result = safeApiCallUnit { client.post("https://example.com/api/v1/auth/register") }

        assertThat(result).isEqualTo(AppResult.Success(Unit))
        client.close()
    }

    @Test
    fun `returns Error when status is 200 but envelope success is false`() = runTest {
        val client = createMockClient {
            respond(
                content = """
                    {
                      "success": false,
                      "statusCode": 200,
                      "message": "Operation failed",
                      "data": null,
                      "error": {
                        "code": "CONFLICT",
                        "message": "Already exists"
                      }
                    }
                """.trimIndent(),
                status = HttpStatusCode.OK,
                headers = jsonHeaders(),
            )
        }

        val result = safeApiCallUnit { client.post("https://example.com/api/v1/auth/logout") }

        assertThat(result).isInstanceOf(AppResult.Error::class.java)
        val error = (result as AppResult.Error).error
        assertThat(error).isEqualTo(AppError.Conflict("Already exists"))
        client.close()
    }

    @Test
    fun `maps 422 validation envelope details into ValidationError`() = runTest {
        val client = createMockClient {
            respond(
                content = """
                    {
                      "success": false,
                      "statusCode": 422,
                      "message": "Validation failed",
                      "error": {
                        "code": "VALIDATION_ERROR",
                        "message": "Invalid fields",
                        "details": [
                          { "path": "otp", "message": "OTP must be 6 digits" }
                        ]
                      }
                    }
                """.trimIndent(),
                status = HttpStatusCode.UnprocessableEntity,
                headers = jsonHeaders(),
            )
        }

        val result = safeApiCallUnit { client.post("https://example.com/api/v1/auth/verify-reset-otp") }

        assertThat(result).isEqualTo(
            AppResult.Error(
                AppError.ValidationError(
                    fieldErrors = mapOf("otp" to "OTP must be 6 digits"),
                    serverMessage = "Invalid fields",
                ),
            ),
        )
        client.close()
    }

    @Test
    fun `maps 401 SESSION_REVOKED envelope to SessionRevoked`() = runTest {
        val client = createMockClient {
            respond(
                content = """
                    {
                      "success": false,
                      "statusCode": 401,
                      "message": "Session revoked",
                      "error": {
                        "code": "SESSION_REVOKED",
                        "message": "Signed in elsewhere"
                      }
                    }
                """.trimIndent(),
                status = HttpStatusCode.Unauthorized,
                headers = jsonHeaders(),
            )
        }

        val result = safeApiCallUnit { client.post("https://example.com/api/v1/auth/logout") }

        assertThat(result).isEqualTo(
            AppResult.Error(AppError.SessionRevoked("Signed in elsewhere")),
        )
        client.close()
    }

    @Test
    fun `rethrows CancellationException without wrapping in AppResult Error`() = runTest {
        try {
            safeApiCallUnit {
                throw CancellationException("cancelled")
            }
            fail("Expected CancellationException to be rethrown")
        } catch (_: CancellationException) {
            // Expected
        }
    }

    private fun createMockClient(handler: suspend io.ktor.client.engine.mock.MockRequestHandleScope.(io.ktor.client.request.HttpRequestData) -> io.ktor.client.request.HttpResponseData): HttpClient {
        return HttpClient(MockEngine(handler))
    }

    private fun jsonHeaders() = headersOf(
        HttpHeaders.ContentType,
        ContentType.Application.Json.toString(),
    )
}
