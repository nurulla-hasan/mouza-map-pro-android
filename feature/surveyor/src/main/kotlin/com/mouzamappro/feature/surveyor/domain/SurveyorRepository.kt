package com.mouzamappro.feature.surveyor.domain

import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.common.map
import kotlinx.coroutines.flow.Flow

/**
 * Offline-first repository contract for the verified surveyor directory, metadata caches,
 * customer reviews, and surveyor onboarding/self-profile management.
 */
interface SurveyorRepository {

    fun observeDirectory(filter: SurveyorFilter = SurveyorFilter()): Flow<List<PublicSurveyor>>

    suspend fun refreshDirectory(filter: SurveyorFilter = SurveyorFilter()): AppResult<List<PublicSurveyor>>

    suspend fun getSurveyorBySlug(slug: String): AppResult<PublicSurveyor>

    fun observeDistricts(): Flow<List<DistrictOption>>

    suspend fun refreshDistricts(): AppResult<List<DistrictOption>>

    fun observeServices(): Flow<List<ServiceCategory>>

    suspend fun refreshServices(): AppResult<List<ServiceCategory>>

    suspend fun submitReview(input: ReviewSubmissionInput): AppResult<SurveyorReview>

    suspend fun uploadCertificate(
        bytes: ByteArray,
        mimeType: String,
        fileName: String,
    ): AppResult<String>

    suspend fun uploadCertificateAsset(
        bytes: ByteArray,
        mimeType: String,
        fileName: String,
    ): AppResult<UploadedCertificate> = uploadCertificate(bytes, mimeType, fileName).map { url ->
        UploadedCertificate(url = url, publicId = "")
    }

    suspend fun deleteCertificate(publicId: String): AppResult<Unit>

    suspend fun applyAsSurveyor(input: SurveyorProfileInput): AppResult<SurveyorApplication>

    suspend fun getMySurveyorProfile(): AppResult<SurveyorApplication>

    suspend fun updateMySurveyorProfile(input: SurveyorProfileInput): AppResult<SurveyorApplication>
}
