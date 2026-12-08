package com.mouzamappro.feature.surveyor.data

import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.network.ApiBaseUrl
import com.mouzamappro.core.network.safeApiCall
import com.mouzamappro.core.network.safeApiCallUnit
import com.mouzamappro.feature.surveyor.domain.SurveyorFilter
import io.ktor.client.HttpClient
import io.ktor.client.request.delete
import io.ktor.client.request.forms.formData
import io.ktor.client.request.forms.submitFormWithBinaryData
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Ktor remote data source for public surveyor directory, districts/services metadata,
 * review submission, certificate upload/delete, and surveyor application/self-profile endpoints.
 */
@Singleton
class SurveyorRemoteDataSource @Inject constructor(
    private val httpClient: HttpClient,
    private val json: Json,
    @param:ApiBaseUrl private val apiBaseUrl: String,
) {

    suspend fun getSurveyors(filter: SurveyorFilter): AppResult<List<PublicSurveyorDto>> =
        safeApiCall(json) {
            httpClient.get(endpoint("surveyors")) {
                filter.searchTerm.trim().takeIf { it.isNotEmpty() }?.let {
                    parameter("searchTerm", it)
                }
                filter.district?.trim()?.takeIf { it.isNotEmpty() }?.let {
                    parameter("district", it)
                }
                filter.service?.trim()?.takeIf { it.isNotEmpty() }?.let {
                    parameter("service", it)
                }
                filter.minRating?.let {
                    parameter("rating", it)
                }
                filter.experienceMin?.let {
                    parameter("experienceMin", it)
                }
                filter.experienceMax?.let {
                    parameter("experienceMax", it)
                }
                parameter("sortBy", filter.sortBy.apiValue)
                parameter("page", filter.page)
                parameter("limit", filter.limit)
            }
        }

    suspend fun getSurveyorBySlug(slug: String): AppResult<PublicSurveyorDto> =
        safeApiCall(json) {
            httpClient.get(endpoint("surveyors/${slug.trim()}"))
        }

    suspend fun getDistricts(): AppResult<List<DistrictDto>> =
        safeApiCall(json) {
            httpClient.get(endpoint("districts"))
        }

    suspend fun getServices(limit: Int = DEFAULT_SERVICES_LIMIT): AppResult<List<ServiceCategoryDto>> =
        safeApiCall(json) {
            httpClient.get(endpoint("services")) {
                parameter("limit", limit)
            }
        }

    suspend fun submitReview(request: CreateReviewRequestDto): AppResult<SurveyorReviewDto> =
        safeApiCall(json) {
            httpClient.post(endpoint("reviews")) {
                contentType(ContentType.Application.Json)
                setBody(request)
            }
        }

    suspend fun uploadCertificate(
        bytes: ByteArray,
        mimeType: String,
        fileName: String,
    ): AppResult<CertificateUploadDto> = safeApiCall(json) {
        val safeMimeType = mimeType.trim().ifEmpty { "application/octet-stream" }
        val safeFileName = fileName.trim().ifEmpty { "certificate" }
            .replace("\"", "")
        httpClient.submitFormWithBinaryData(
            url = endpoint("surveyor/certificate/upload"),
            formData = formData {
                append(
                    key = "certificate",
                    value = bytes,
                    headers = Headers.build {
                        append(HttpHeaders.ContentType, safeMimeType)
                        append(
                            HttpHeaders.ContentDisposition,
                            "form-data; name=\"certificate\"; filename=\"$safeFileName\"",
                        )
                    },
                )
            },
        )
    }

    suspend fun deleteCertificate(publicId: String): AppResult<Unit> =
        safeApiCallUnit(json) {
            httpClient.delete(endpoint("surveyor/certificate/delete")) {
                contentType(ContentType.Application.Json)
                setBody(DeleteCertificateRequestDto(publicId = publicId.trim()))
            }
        }

    suspend fun applyAsSurveyor(request: ApplySurveyorRequestDto): AppResult<SurveyorApplicationDto> =
        safeApiCall(json) {
            httpClient.post(endpoint("surveyor/profile")) {
                contentType(ContentType.Application.Json)
                setBody(request)
            }
        }

    suspend fun getMySurveyorProfile(): AppResult<SurveyorApplicationDto> =
        safeApiCall(json) {
            httpClient.get(endpoint("surveyor/profile"))
        }

    suspend fun updateMySurveyorProfile(request: ApplySurveyorRequestDto): AppResult<SurveyorApplicationDto> =
        safeApiCall(json) {
            httpClient.patch(endpoint("surveyor/profile")) {
                contentType(ContentType.Application.Json)
                setBody(request)
            }
        }

    private fun endpoint(path: String): String {
        val trimmedBase = apiBaseUrl.trim().trimEnd('/')
        val normalizedBase = if (trimmedBase.endsWith("/api/v1")) {
            trimmedBase
        } else {
            "$trimmedBase/api/v1"
        }
        return "$normalizedBase/${path.trimStart('/')}"
    }

    private companion object {
        const val DEFAULT_SERVICES_LIMIT = 100
    }
}
