package com.mouzamappro.feature.surveyor.data

import com.mouzamappro.core.common.AppError
import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.common.map
import com.mouzamappro.core.database.dao.CachedDistrictDao
import com.mouzamappro.core.database.dao.CachedServiceDao
import com.mouzamappro.core.database.dao.CachedSurveyorDao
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
import com.mouzamappro.feature.surveyor.domain.SurveyorValidator
import com.mouzamappro.feature.surveyor.domain.UploadedCertificate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Offline-first [SurveyorRepository] backed by Ktor remote calls and Room caches
 * (`cached_surveyors`, `cached_districts`, `cached_services`).
 */
@Singleton
class SurveyorRepositoryImpl internal constructor(
    private val remoteDataSource: SurveyorRemoteDataSource,
    private val cachedSurveyorDao: CachedSurveyorDao,
    private val cachedDistrictDao: CachedDistrictDao,
    private val cachedServiceDao: CachedServiceDao,
    private val json: Json,
    private val clock: () -> Long,
) : SurveyorRepository {

    @Inject
    constructor(
        remoteDataSource: SurveyorRemoteDataSource,
        cachedSurveyorDao: CachedSurveyorDao,
        cachedDistrictDao: CachedDistrictDao,
        cachedServiceDao: CachedServiceDao,
        json: Json,
    ) : this(
        remoteDataSource = remoteDataSource,
        cachedSurveyorDao = cachedSurveyorDao,
        cachedDistrictDao = cachedDistrictDao,
        cachedServiceDao = cachedServiceDao,
        json = json,
        clock = System::currentTimeMillis,
    )

    override fun observeDirectory(filter: SurveyorFilter): Flow<List<PublicSurveyor>> =
        cachedSurveyorDao.observeAll().map { entities ->
            entities
                .map { it.toDomain(json) }
                .filterAndSort(filter)
        }

    override suspend fun refreshDirectory(filter: SurveyorFilter): AppResult<List<PublicSurveyor>> {
        return when (val result = remoteDataSource.getSurveyors(filter)) {
            is AppResult.Success -> {
                val now = clock()
                val entities = result.data.map { it.toCachedEntity(json, now) }
                if (filter.isUnfilteredFirstPage()) {
                    cachedSurveyorDao.clearAll()
                }
                if (entities.isNotEmpty()) {
                    cachedSurveyorDao.upsertAll(entities)
                }
                AppResult.Success(result.data.map { it.toDomain() })
            }
            is AppResult.Error -> result
        }
    }

    override suspend fun getSurveyorBySlug(slug: String): AppResult<PublicSurveyor> {
        val normalizedSlug = slug.trim()
        if (normalizedSlug.isEmpty()) {
            return AppResult.Error(
                AppError.ValidationError(
                    fieldErrors = mapOf("slug" to "সার্ভেয়ারের পরিচিতি স্লাগ সঠিক নয়"),
                    serverMessage = "সার্ভেয়ারের পরিচিতি স্লাগ সঠিক নয়",
                ),
            )
        }
        return when (val result = remoteDataSource.getSurveyorBySlug(normalizedSlug)) {
            is AppResult.Success -> {
                cachedSurveyorDao.upsertAll(listOf(result.data.toCachedEntity(json, clock())))
                AppResult.Success(result.data.toDomain())
            }
            is AppResult.Error -> {
                val cached = cachedSurveyorDao.getBySlug(normalizedSlug)?.toDomain(json)
                if (cached != null) {
                    AppResult.Success(cached)
                } else {
                    result
                }
            }
        }
    }

    override fun observeDistricts(): Flow<List<DistrictOption>> =
        cachedDistrictDao.observeAll().map { entities ->
            entities.map { it.toDomain(json) }
        }

    override suspend fun refreshDistricts(): AppResult<List<DistrictOption>> =
        when (val result = remoteDataSource.getDistricts()) {
            is AppResult.Success -> {
                val now = clock()
                cachedDistrictDao.clearAll()
                if (result.data.isNotEmpty()) {
                    cachedDistrictDao.upsertAll(result.data.map { it.toCachedEntity(json, now) })
                }
                AppResult.Success(result.data.map { it.toDomain() })
            }
            is AppResult.Error -> result
        }

    override fun observeServices(): Flow<List<ServiceCategory>> =
        cachedServiceDao.observeAll().map { entities ->
            entities.map { it.toDomain() }
        }

    override suspend fun refreshServices(): AppResult<List<ServiceCategory>> =
        when (val result = remoteDataSource.getServices()) {
            is AppResult.Success -> {
                val now = clock()
                cachedServiceDao.clearAll()
                if (result.data.isNotEmpty()) {
                    cachedServiceDao.upsertAll(result.data.map { it.toCachedEntity(now) })
                }
                AppResult.Success(result.data.map { it.toDomain() })
            }
            is AppResult.Error -> result
        }

    override suspend fun submitReview(input: ReviewSubmissionInput): AppResult<SurveyorReview> {
        val fieldErrors = SurveyorValidator.validateReview(input)
        if (fieldErrors.isNotEmpty()) {
            return AppResult.Error(
                AppError.ValidationError(
                    fieldErrors = fieldErrors,
                    serverMessage = fieldErrors.values.first(),
                ),
            )
        }
        return remoteDataSource.submitReview(input.toRequestDto()).map { it.toDomain() }
    }

    override suspend fun uploadCertificate(
        bytes: ByteArray,
        mimeType: String,
        fileName: String,
    ): AppResult<String> = uploadCertificateAsset(bytes, mimeType, fileName).map { it.url }

    override suspend fun uploadCertificateAsset(
        bytes: ByteArray,
        mimeType: String,
        fileName: String,
    ): AppResult<UploadedCertificate> {
        if (bytes.isEmpty()) {
            return AppResult.Error(
                AppError.ValidationError(
                    fieldErrors = mapOf("certificate" to "অনুগ্রহ করে একটি বৈধ সার্টিফিকেট ফাইল নির্বাচন করুন"),
                    serverMessage = "অনুগ্রহ করে একটি বৈধ সার্টিফিকেট ফাইল নির্বাচন করুন",
                ),
            )
        }
        return remoteDataSource.uploadCertificate(bytes, mimeType, fileName).map { dto ->
            UploadedCertificate(url = dto.url, publicId = dto.publicId)
        }
    }

    override suspend fun deleteCertificate(publicId: String): AppResult<Unit> {
        val error = SurveyorValidator.validateCertificatePublicId(publicId)
        if (error != null) {
            return AppResult.Error(
                AppError.ValidationError(
                    fieldErrors = mapOf("publicId" to error),
                    serverMessage = error,
                ),
            )
        }
        return remoteDataSource.deleteCertificate(publicId)
    }

    override suspend fun applyAsSurveyor(input: SurveyorProfileInput): AppResult<SurveyorApplication> {
        val fieldErrors = SurveyorValidator.validateProfileInput(input, isUpdate = false)
        if (fieldErrors.isNotEmpty()) {
            return AppResult.Error(
                AppError.ValidationError(
                    fieldErrors = fieldErrors,
                    serverMessage = fieldErrors.values.first(),
                ),
            )
        }
        return remoteDataSource.applyAsSurveyor(input.toRequestDto()).map { it.toDomain() }
    }

    override suspend fun getMySurveyorProfile(): AppResult<SurveyorApplication> =
        remoteDataSource.getMySurveyorProfile().map { it.toDomain() }

    override suspend fun updateMySurveyorProfile(input: SurveyorProfileInput): AppResult<SurveyorApplication> {
        val fieldErrors = SurveyorValidator.validateProfileInput(input, isUpdate = true)
        if (fieldErrors.isNotEmpty()) {
            return AppResult.Error(
                AppError.ValidationError(
                    fieldErrors = fieldErrors,
                    serverMessage = fieldErrors.values.first(),
                ),
            )
        }
        return remoteDataSource.updateMySurveyorProfile(input.toRequestDto()).map { it.toDomain() }
    }

    private fun List<PublicSurveyor>.filterAndSort(filter: SurveyorFilter): List<PublicSurveyor> {
        val query = filter.searchTerm.trim()
        val districtFilter = filter.district?.trim()?.takeIf { it.isNotEmpty() }
        val serviceFilter = filter.service?.trim()?.takeIf { it.isNotEmpty() }

        val filtered = asSequence()
            .filter { surveyor ->
                if (query.isEmpty()) {
                    true
                } else {
                    surveyor.name.contains(query, ignoreCase = true) ||
                        surveyor.headline.contains(query, ignoreCase = true) ||
                        (surveyor.district?.contains(query, ignoreCase = true) == true) ||
                        (surveyor.upazila?.contains(query, ignoreCase = true) == true) ||
                        surveyor.serviceAreas.any { area ->
                            area.district.contains(query, ignoreCase = true) ||
                                area.upazilas.any { it.contains(query, ignoreCase = true) }
                        } ||
                        surveyor.services.any { service ->
                            service.serviceName.contains(query, ignoreCase = true) ||
                                service.serviceSlug.contains(query, ignoreCase = true)
                        }
                }
            }
            .filter { surveyor ->
                if (districtFilter == null) {
                    true
                } else {
                    surveyor.district.equals(districtFilter, ignoreCase = true) ||
                        surveyor.serviceAreas.any { it.district.equals(districtFilter, ignoreCase = true) }
                }
            }
            .filter { surveyor ->
                if (serviceFilter == null) {
                    true
                } else {
                    surveyor.services.any { item ->
                        item.serviceId.equals(serviceFilter, ignoreCase = true) ||
                            item.serviceSlug.equals(serviceFilter, ignoreCase = true) ||
                            item.serviceName.equals(serviceFilter, ignoreCase = true)
                    }
                }
            }
            .filter { surveyor ->
                filter.minRating == null || surveyor.rating >= filter.minRating
            }
            .filter { surveyor ->
                filter.experienceMin == null || surveyor.experienceYears >= filter.experienceMin
            }
            .filter { surveyor ->
                filter.experienceMax == null || surveyor.experienceYears <= filter.experienceMax
            }
            .toList()

        return when (filter.sortBy) {
            SurveyorSortBy.RATING_DESC -> filtered.sortedWith(
                compareByDescending<PublicSurveyor> { it.rating }
                    .thenByDescending { it.totalReviews },
            )
            SurveyorSortBy.EXPERIENCE_DESC -> filtered.sortedWith(
                compareByDescending<PublicSurveyor> { it.experienceYears }
                    .thenByDescending { it.rating },
            )
            SurveyorSortBy.NEWEST -> filtered.sortedWith(
                compareByDescending<PublicSurveyor> { it.createdAt.orEmpty() }
                    .thenByDescending { it.rating },
            )
            SurveyorSortBy.OLDEST -> filtered.sortedWith(
                compareBy<PublicSurveyor> { it.createdAt.orEmpty() }
                    .thenByDescending { it.rating },
            )
        }
    }
}
