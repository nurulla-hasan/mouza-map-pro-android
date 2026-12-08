package com.mouzamappro.feature.calculation.data

import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.network.safeApiCall
import com.mouzamappro.core.network.safeApiCallUnit
import com.mouzamappro.feature.calculation.domain.CalculationSortBy
import io.ktor.client.HttpClient
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.encodeToJsonElement
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Remote Ktor data source for `/api/v1/calculations` endpoints (`AuthMode.REQUIRED`).
 * Excludes admin-only `GET /calculations/stats/all`.
 */
@Singleton
class CalculationRemoteDataSource @Inject constructor(
    private val httpClient: HttpClient,
    private val json: Json,
) {

    suspend fun getMeasurementStats(): AppResult<MeasurementStatsDto> =
        safeApiCall(json) {
            httpClient.get("calculations/stats/me")
        }

    suspend fun incrementPlotCount(): AppResult<MeasurementStatsDto> =
        safeApiCall(json) {
            httpClient.post("calculations/stats/increment-plot")
        }

    suspend fun getCalculations(
        page: Int = 1,
        limit: Int = 50,
        searchTerm: String? = null,
        sortBy: CalculationSortBy = CalculationSortBy.NEWEST,
    ): AppResult<List<CalculationDto>> =
        safeApiCall(json) {
            httpClient.get("calculations") {
                parameter("page", page)
                parameter("limit", limit.coerceIn(1, 100))
                parameter("sortBy", sortBy.apiValue)
                searchTerm?.trim()?.takeIf { it.isNotEmpty() }?.let {
                    parameter("searchTerm", it)
                }
            }
        }

    suspend fun getSharedWithMe(
        page: Int = 1,
        limit: Int = 50,
        searchTerm: String? = null,
        sortBy: CalculationSortBy = CalculationSortBy.NEWEST,
    ): AppResult<List<CalculationDto>> =
        safeApiCall(json) {
            httpClient.get("calculations/shared-with-me") {
                parameter("page", page)
                parameter("limit", limit.coerceIn(1, 100))
                parameter("sortBy", sortBy.apiValue)
                searchTerm?.trim()?.takeIf { it.isNotEmpty() }?.let {
                    parameter("searchTerm", it)
                }
            }
        }

    suspend fun getCalculationById(id: String): AppResult<CalculationDto> =
        safeApiCall(json) {
            httpClient.get("calculations/$id")
        }

    suspend fun createCalculation(
        request: CreateCalculationRequestDto,
    ): AppResult<CalculationDto> =
        safeApiCall(json) {
            httpClient.post("calculations") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }
        }

    suspend fun updateCalculation(
        id: String,
        request: UpdateCalculationRequestDto,
    ): AppResult<CalculationDto> {
        val body = buildJsonObject {
            request.name?.let { put("name", JsonPrimitive(it)) }
            if (request.clearMapName) {
                put("mapName", JsonNull)
            } else {
                request.mapName?.let { put("mapName", JsonPrimitive(it)) }
            }
            request.scaleType?.let { put("scaleType", JsonPrimitive(it)) }
            request.scalePxPerUnit?.let { put("scalePxPerUnit", JsonPrimitive(it)) }
            request.imageWidth?.let { put("imageWidth", JsonPrimitive(it)) }
            request.imageHeight?.let { put("imageHeight", JsonPrimitive(it)) }
            request.plots?.let { put("plots", json.encodeToJsonElement(it)) }
        }
        return safeApiCall(json) {
            httpClient.patch("calculations/$id") {
                contentType(ContentType.Application.Json)
                setBody(body)
            }
        }
    }

    suspend fun deleteCalculation(id: String): AppResult<Unit> =
        safeApiCallUnit(json) {
            httpClient.delete("calculations/$id")
        }

    suspend fun recoverOfflineCalculation(
        request: OfflineRecoveryRequestDto,
    ): AppResult<CalculationDto> =
        safeApiCall(json) {
            httpClient.post("calculations/offline-recovery") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }
        }

    suspend fun searchShareRecipients(searchTerm: String): AppResult<List<ShareUserDto>> =
        safeApiCall(json) {
            httpClient.get("calculations/share/lookup") {
                parameter("searchTerm", searchTerm.trim())
            }
        }

    suspend fun getCalculationShares(calculationId: String): AppResult<List<CalculationShareDto>> =
        safeApiCall(json) {
            httpClient.get("calculations/$calculationId/shares")
        }

    suspend fun shareCalculation(
        calculationId: String,
        request: ShareCalculationRequestDto,
    ): AppResult<CalculationShareDto> =
        safeApiCall(json) {
            httpClient.post("calculations/$calculationId/shares") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }
        }

    suspend fun revokeCalculationShare(
        calculationId: String,
        recipientId: String,
    ): AppResult<Unit> =
        safeApiCallUnit(json) {
            httpClient.delete("calculations/$calculationId/shares/$recipientId")
        }
}
