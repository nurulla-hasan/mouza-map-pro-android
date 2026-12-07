package com.mouzamappro.core.network

import com.mouzamappro.core.common.AppResult
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Response payload from `GET /api/v1/app-config/version`.
 */
@Serializable
data class AppVersionConfigDto(
    val latestVersion: String = "1.0.0",
    val minRequiredVersion: String? = null,
    val minVersion: String? = null,
    val forceUpdate: Boolean = false,
    val downloadUrl: String = "",
    val releaseNotes: String? = null,
) {
    fun effectiveMinVersion(): String =
        minRequiredVersion?.takeIf { it.isNotBlank() }
            ?: minVersion?.takeIf { it.isNotBlank() }
            ?: latestVersion
}

/** Remote data source for launch-time app version checking. */
@Singleton
class AppConfigRemoteDataSource @Inject constructor(
    private val httpClient: HttpClient,
    private val json: Json = DefaultNetworkJson,
) {
    suspend fun getVersionConfig(platform: String = "android"): AppResult<AppVersionConfigDto> =
        safeApiCall(json = json) {
            httpClient.get("app-config/version") {
                parameter("platform", platform)
            }
        }
}
