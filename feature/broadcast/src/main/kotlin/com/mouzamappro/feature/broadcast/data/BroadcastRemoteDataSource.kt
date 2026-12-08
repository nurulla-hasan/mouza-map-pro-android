package com.mouzamappro.feature.broadcast.data

import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.network.DefaultNetworkJson
import com.mouzamappro.core.network.safeApiCall
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

/** Remote data source fetching active viewer-targeted broadcasts via `AuthMode.OPTIONAL`. */
@Singleton
class BroadcastRemoteDataSource @Inject constructor(
    private val httpClient: HttpClient,
    private val json: Json = DefaultNetworkJson,
) {
    suspend fun getActiveBroadcasts(): AppResult<List<BroadcastDto>> =
        safeApiCall(json = json) {
            httpClient.get("broadcasts/active")
        }
}
