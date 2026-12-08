package com.mouzamappro.feature.surveyor.presentation

import com.mouzamappro.core.common.AppError
import com.mouzamappro.core.common.AppResult
import com.mouzamappro.feature.surveyor.domain.DistrictOption
import com.mouzamappro.feature.surveyor.domain.PublicSurveyor
import com.mouzamappro.feature.surveyor.domain.ReviewSubmissionInput
import com.mouzamappro.feature.surveyor.domain.ServiceCategory
import com.mouzamappro.feature.surveyor.domain.SurveyorApplication
import com.mouzamappro.feature.surveyor.domain.SurveyorFilter
import com.mouzamappro.feature.surveyor.domain.SurveyorProfileInput
import com.mouzamappro.feature.surveyor.domain.SurveyorRepository
import com.mouzamappro.feature.surveyor.domain.SurveyorReview
import com.mouzamappro.feature.surveyor.domain.SurveyorSortBy
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

internal class FakeSurveyorRepository : SurveyorRepository {

    val directoryFlow = MutableStateFlow<List<PublicSurveyor>>(emptyList())
    val districtsFlow = MutableStateFlow<List<DistrictOption>>(emptyList())
    val servicesFlow = MutableStateFlow<List<ServiceCategory>>(emptyList())

    var refreshDirectoryResult: AppResult<List<PublicSurveyor>> = AppResult.Success(emptyList())
    var refreshDistrictsResult: AppResult<List<DistrictOption>> = AppResult.Success(emptyList())
    var refreshServicesResult: AppResult<List<ServiceCategory>> = AppResult.Success(emptyList())

    var detailResultsBySlug: MutableMap<String, AppResult<PublicSurveyor>> = mutableMapOf()
    var submitReviewResult: AppResult<SurveyorReview> = AppResult.Error(AppError.Unknown())

    val observedFilters = mutableListOf<SurveyorFilter>()
    val refreshedFilters = mutableListOf<SurveyorFilter>()
    val requestedDetailSlugs = mutableListOf<String>()
    val submittedReviews = mutableListOf<ReviewSubmissionInput>()

    override fun observeDirectory(filter: SurveyorFilter): Flow<List<PublicSurveyor>> {
        observedFilters += filter
        return directoryFlow.map { items ->
            val query = filter.searchTerm.trim().lowercase()
            val districtFilter = filter.district?.trim()?.lowercase()
            val serviceFilter = filter.service?.trim()?.lowercase()
            val minRating = filter.minRating

            val filtered = items.filter { surveyor ->
                val matchesQuery = query.isEmpty() ||
                    surveyor.name.lowercase().contains(query) ||
                    surveyor.headline.lowercase().contains(query) ||
                    (surveyor.district?.lowercase()?.contains(query) == true) ||
                    surveyor.services.any { it.serviceName.lowercase().contains(query) }

                val matchesDistrict = districtFilter.isNullOrEmpty() ||
                    surveyor.district?.lowercase() == districtFilter ||
                    surveyor.serviceAreas.any { it.district.lowercase() == districtFilter }

                val matchesService = serviceFilter.isNullOrEmpty() ||
                    surveyor.services.any {
                        it.serviceName.lowercase() == serviceFilter ||
                            it.serviceSlug.lowercase() == serviceFilter
                    }

                val matchesRating = minRating == null || surveyor.rating >= minRating

                matchesQuery && matchesDistrict && matchesService && matchesRating
            }

            when (filter.sortBy) {
                SurveyorSortBy.RATING_DESC -> filtered.sortedByDescending { it.rating }
                SurveyorSortBy.EXPERIENCE_DESC -> filtered.sortedByDescending { it.experienceYears }
                SurveyorSortBy.NEWEST -> filtered.sortedByDescending { it.createdAt.orEmpty() }
                SurveyorSortBy.OLDEST -> filtered.sortedBy { it.createdAt.orEmpty() }
            }
        }
    }

    override suspend fun refreshDirectory(filter: SurveyorFilter): AppResult<List<PublicSurveyor>> {
        refreshedFilters += filter
        val result = refreshDirectoryResult
        if (result is AppResult.Success && result.data.isNotEmpty()) {
            directoryFlow.value = result.data
        }
        return result
    }

    override suspend fun getSurveyorBySlug(slug: String): AppResult<PublicSurveyor> {
        requestedDetailSlugs += slug
        return detailResultsBySlug[slug]
            ?: AppResult.Error(AppError.NotFound("পাওয়া যায়নি"))
    }

    override fun observeDistricts(): Flow<List<DistrictOption>> = districtsFlow

    override suspend fun refreshDistricts(): AppResult<List<DistrictOption>> {
        val result = refreshDistrictsResult
        if (result is AppResult.Success) {
            districtsFlow.value = result.data
        }
        return result
    }

    override fun observeServices(): Flow<List<ServiceCategory>> = servicesFlow

    override suspend fun refreshServices(): AppResult<List<ServiceCategory>> {
        val result = refreshServicesResult
        if (result is AppResult.Success) {
            servicesFlow.value = result.data
        }
        return result
    }

    override suspend fun submitReview(input: ReviewSubmissionInput): AppResult<SurveyorReview> {
        submittedReviews += input
        return submitReviewResult
    }

    override suspend fun uploadCertificate(
        bytes: ByteArray,
        mimeType: String,
        fileName: String,
    ): AppResult<String> = AppResult.Error(AppError.Unknown())

    override suspend fun deleteCertificate(publicId: String): AppResult<Unit> =
        AppResult.Error(AppError.Unknown())

    override suspend fun applyAsSurveyor(input: SurveyorProfileInput): AppResult<SurveyorApplication> =
        AppResult.Error(AppError.Unknown())

    override suspend fun getMySurveyorProfile(): AppResult<SurveyorApplication> =
        AppResult.Error(AppError.Unknown())

    override suspend fun updateMySurveyorProfile(input: SurveyorProfileInput): AppResult<SurveyorApplication> =
        AppResult.Error(AppError.Unknown())
}
