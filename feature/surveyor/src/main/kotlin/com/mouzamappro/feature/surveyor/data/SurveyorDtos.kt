package com.mouzamappro.feature.surveyor.data

import com.mouzamappro.core.database.entity.CachedDistrictEntity
import com.mouzamappro.core.database.entity.CachedServiceEntity
import com.mouzamappro.core.database.entity.CachedSurveyorEntity
import com.mouzamappro.feature.surveyor.domain.DistrictOption
import com.mouzamappro.feature.surveyor.domain.PublicSurveyor
import com.mouzamappro.feature.surveyor.domain.ReviewSubmissionInput
import com.mouzamappro.feature.surveyor.domain.ServiceCategory
import com.mouzamappro.feature.surveyor.domain.SurveyorApplication
import com.mouzamappro.feature.surveyor.domain.SurveyorProfileInput
import com.mouzamappro.feature.surveyor.domain.SurveyorReview
import com.mouzamappro.feature.surveyor.domain.SurveyorServiceArea
import com.mouzamappro.feature.surveyor.domain.SurveyorServiceItem
import com.mouzamappro.feature.surveyor.domain.SurveyorVerificationStatus
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

@Serializable
data class PublicSurveyorDto(
    val id: String,
    val userId: String = "",
    val slug: String,
    val headline: String = "",
    val bio: String? = null,
    val experienceYears: Int = 0,
    val isVerified: Boolean = false,
    val verifiedAt: String? = null,
    val rating: Double = 0.0,
    val totalReviews: Int = 0,
    val reviewCount: Int? = null,
    val createdAt: String? = null,
    val user: PublicSurveyorUserDto? = null,
    val surveyorServices: List<SurveyorServiceItemDto>? = null,
    val serviceAreas: List<SurveyorServiceAreaDto>? = null,
    val reviews: List<SurveyorReviewDto>? = null,
)

@Serializable
data class PublicSurveyorUserDto(
    val id: String = "",
    val name: String = "",
    val imageUrl: String? = null,
    val phone: String? = null,
    val whatsappNumber: String? = null,
    val district: String? = null,
    val upazila: String? = null,
    val isSubscribed: Boolean = false,
    val createdAt: String? = null,
)

@Serializable
data class NestedServiceRefDto(
    val id: String = "",
    val name: String = "",
    val slug: String = "",
    val description: String? = null,
)

@Serializable
data class SurveyorServiceItemDto(
    val id: String = "",
    val serviceId: String = "",
    val serviceName: String? = null,
    val name: String? = null,
    val slug: String? = null,
    val serviceSlug: String? = null,
    val startingPrice: Double = 0.0,
    val description: String? = null,
    val service: NestedServiceRefDto? = null,
)

@Serializable
data class SurveyorServiceAreaDto(
    val district: String = "",
    val upazilas: List<String> = emptyList(),
)

@Serializable
data class ReviewerUserDto(
    val id: String = "",
    val name: String = "",
    val imageUrl: String? = null,
)

@Serializable
data class SurveyorReviewDto(
    val id: String,
    val surveyorProfileId: String = "",
    val reviewerName: String? = null,
    val reviewerImageUrl: String? = null,
    val serviceName: String? = null,
    val rating: Int = 0,
    val comment: String = "",
    val createdAt: String? = null,
    val user: ReviewerUserDto? = null,
)

@Serializable
data class UpazilaDto(
    val id: String = "",
    val name: String = "",
    val slug: String = "",
)

@Serializable
data class DistrictDto(
    val id: String,
    val name: String = "",
    val slug: String = "",
    val value: String = "",
    val label: String = "",
    val upazilas: List<String> = emptyList(),
    val upazilaList: List<UpazilaDto> = emptyList(),
)

@Serializable
data class ServiceCategoryDto(
    val id: String,
    val name: String,
    val slug: String,
    val description: String? = null,
    val iconName: String? = null,
    val sortOrder: Int? = null,
)

@Serializable
data class CertificateUploadDto(
    val url: String,
    val publicId: String = "",
)

@Serializable
data class DeleteCertificateRequestDto(
    val publicId: String,
)

@Serializable
data class CreateReviewRequestDto(
    val surveyorProfileId: String,
    val serviceName: String? = null,
    val rating: Int,
    val comment: String,
)

@Serializable
data class SurveyorServiceAreaRequestDto(
    val district: String,
    val upazilas: List<String>,
)

@Serializable
data class SurveyorServicePricingRequestDto(
    val serviceId: String,
    val startingPrice: Double,
)

@Serializable
data class ApplySurveyorRequestDto(
    val headline: String,
    val bio: String? = null,
    val experienceYears: Int,
    val certificateUrl: String? = null,
    val serviceAreas: List<SurveyorServiceAreaRequestDto>,
    val services: List<SurveyorServicePricingRequestDto>,
)

@Serializable
data class SurveyorApplicationDto(
    val id: String,
    val userId: String = "",
    val slug: String = "",
    val status: String? = null,
    val verificationStatus: String? = null,
    val isVerified: Boolean = false,
    val adminNote: String? = null,
    val headline: String = "",
    val bio: String? = null,
    val experienceYears: Int = 0,
    val certificateUrl: String? = null,
    val serviceAreas: List<SurveyorServiceAreaDto> = emptyList(),
    val surveyorServices: List<SurveyorServiceItemDto> = emptyList(),
    val rating: Double = 0.0,
    val totalReviews: Int = 0,
    val createdAt: String? = null,
    val updatedAt: String? = null,
)

internal fun PublicSurveyorDto.toDomain(): PublicSurveyor {
    val resolvedName = user?.name?.takeIf { it.isNotBlank() } ?: headline
    val resolvedDistrict = user?.district?.takeIf { it.isNotBlank() }
        ?: serviceAreas?.firstOrNull()?.district?.takeIf { it.isNotBlank() }
    val resolvedReviewCount = reviewCount ?: totalReviews

    return PublicSurveyor(
        id = id,
        userId = userId.ifBlank { user?.id.orEmpty() },
        slug = slug,
        name = resolvedName,
        headline = headline,
        bio = bio,
        experienceYears = experienceYears,
        isVerified = isVerified,
        verifiedAt = verifiedAt,
        rating = rating,
        totalReviews = resolvedReviewCount,
        imageUrl = user?.imageUrl,
        phone = user?.phone,
        whatsappNumber = user?.whatsappNumber,
        district = resolvedDistrict,
        upazila = user?.upazila,
        isSubscribed = user?.isSubscribed ?: false,
        createdAt = createdAt ?: user?.createdAt,
        services = surveyorServices.orEmpty().map { it.toDomain() },
        serviceAreas = serviceAreas.orEmpty().map { it.toDomain() },
        reviews = reviews.orEmpty().map { it.toDomain() },
    )
}

internal fun SurveyorServiceItemDto.toDomain(): SurveyorServiceItem {
    val resolvedServiceId = serviceId.ifBlank { service?.id.orEmpty() }.ifBlank { id }
    val resolvedName = serviceName?.takeIf { it.isNotBlank() }
        ?: name?.takeIf { it.isNotBlank() }
        ?: service?.name.orEmpty()
    val resolvedSlug = serviceSlug?.takeIf { it.isNotBlank() }
        ?: slug?.takeIf { it.isNotBlank() }
        ?: service?.slug.orEmpty()
    return SurveyorServiceItem(
        id = id.ifBlank { resolvedServiceId },
        serviceId = resolvedServiceId,
        serviceName = resolvedName,
        serviceSlug = resolvedSlug,
        startingPrice = startingPrice,
        description = description ?: service?.description,
    )
}

internal fun SurveyorServiceAreaDto.toDomain(): SurveyorServiceArea = SurveyorServiceArea(
    district = district,
    upazilas = upazilas,
)

internal fun SurveyorReviewDto.toDomain(): SurveyorReview = SurveyorReview(
    id = id,
    surveyorProfileId = surveyorProfileId,
    reviewerName = reviewerName?.takeIf { it.isNotBlank() }
        ?: user?.name?.takeIf { it.isNotBlank() }
        ?: "ব্যবহারকারী",
    reviewerImageUrl = reviewerImageUrl ?: user?.imageUrl,
    serviceName = serviceName,
    rating = rating,
    comment = comment,
    createdAt = createdAt,
)

internal fun PublicSurveyorDto.toCachedEntity(
    json: Json,
    cachedAt: Long,
): CachedSurveyorEntity {
    val resolvedDistrict = user?.district?.takeIf { it.isNotBlank() }
        ?: serviceAreas?.firstOrNull()?.district?.takeIf { it.isNotBlank() }
    val resolvedReviewCount = reviewCount ?: totalReviews
    return CachedSurveyorEntity(
        id = id,
        slug = slug,
        name = user?.name?.takeIf { it.isNotBlank() } ?: headline,
        headline = headline,
        district = resolvedDistrict,
        upazila = user?.upazila,
        experienceYears = experienceYears,
        ratingAverage = rating,
        reviewCount = resolvedReviewCount,
        imageUrl = user?.imageUrl,
        phone = user?.phone,
        whatsappNumber = user?.whatsappNumber,
        isVerified = isVerified,
        payloadJson = json.encodeToString(PublicSurveyorDto.serializer(), this),
        cachedAt = cachedAt,
    )
}

internal fun CachedSurveyorEntity.toDomain(json: Json): PublicSurveyor {
    val decoded = try {
        if (payloadJson.isNotBlank()) {
            json.decodeFromString(PublicSurveyorDto.serializer(), payloadJson).toDomain()
        } else {
            null
        }
    } catch (_: SerializationException) {
        null
    }
    return decoded ?: PublicSurveyor(
        id = id,
        userId = "",
        slug = slug,
        name = name,
        headline = headline.orEmpty(),
        experienceYears = experienceYears,
        isVerified = isVerified,
        rating = ratingAverage,
        totalReviews = reviewCount,
        imageUrl = imageUrl,
        phone = phone,
        whatsappNumber = whatsappNumber,
        district = district,
        upazila = upazila,
    )
}

internal fun DistrictDto.toDomain(): DistrictOption {
    val resolvedName = name.ifBlank { label }.ifBlank { value }
    val resolvedSlug = slug.ifBlank { value }.ifBlank { id }
    val resolvedUpazilas = if (upazilas.isNotEmpty()) {
        upazilas
    } else {
        upazilaList.mapNotNull { it.name.takeIf(String::isNotBlank) }
    }
    return DistrictOption(
        id = id,
        name = resolvedName,
        slug = resolvedSlug,
        upazilas = resolvedUpazilas,
    )
}

internal fun DistrictDto.toCachedEntity(
    json: Json,
    cachedAt: Long,
): CachedDistrictEntity {
    val domain = toDomain()
    return CachedDistrictEntity(
        id = domain.id,
        nameEn = domain.slug,
        nameBn = domain.name,
        divisionEn = "",
        divisionBn = "",
        upazilasJson = json.encodeToString(domain.upazilas),
        cachedAt = cachedAt,
    )
}

internal fun CachedDistrictEntity.toDomain(json: Json): DistrictOption {
    val upazilas = try {
        if (upazilasJson.isNotBlank()) {
            json.decodeFromString<List<String>>(upazilasJson)
        } else {
            emptyList()
        }
    } catch (_: SerializationException) {
        emptyList()
    }
    return DistrictOption(
        id = id,
        name = nameBn,
        slug = nameEn,
        upazilas = upazilas,
    )
}

internal fun ServiceCategoryDto.toDomain(): ServiceCategory = ServiceCategory(
    id = id,
    name = name,
    slug = slug,
    description = description,
    iconName = iconName,
    sortOrder = sortOrder ?: 0,
)

internal fun ServiceCategoryDto.toCachedEntity(cachedAt: Long): CachedServiceEntity =
    CachedServiceEntity(
        id = id,
        name = name,
        slug = slug,
        description = description,
        iconName = iconName,
        sortOrder = sortOrder ?: 0,
        cachedAt = cachedAt,
    )

internal fun CachedServiceEntity.toDomain(): ServiceCategory = ServiceCategory(
    id = id,
    name = name,
    slug = slug,
    description = description,
    iconName = iconName,
    sortOrder = sortOrder,
)

internal fun SurveyorApplicationDto.toDomain(): SurveyorApplication {
    val resolvedStatus = SurveyorVerificationStatus.fromApi(status ?: verificationStatus)
    return SurveyorApplication(
        id = id,
        userId = userId,
        slug = slug,
        status = resolvedStatus,
        isVerified = isVerified || resolvedStatus == SurveyorVerificationStatus.APPROVED,
        adminNote = adminNote,
        headline = headline,
        bio = bio,
        experienceYears = experienceYears,
        certificateUrl = certificateUrl,
        serviceAreas = serviceAreas.map { it.toDomain() },
        services = surveyorServices.map { it.toDomain() },
        rating = rating,
        totalReviews = totalReviews,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
}

internal fun ReviewSubmissionInput.toRequestDto(): CreateReviewRequestDto =
    CreateReviewRequestDto(
        surveyorProfileId = surveyorProfileId.trim(),
        serviceName = serviceName?.trim()?.takeIf { it.isNotEmpty() },
        rating = rating,
        comment = comment.trim(),
    )

internal fun SurveyorProfileInput.toRequestDto(): ApplySurveyorRequestDto =
    ApplySurveyorRequestDto(
        headline = headline.trim(),
        bio = bio?.trim()?.takeIf { it.isNotEmpty() },
        experienceYears = experienceYears,
        certificateUrl = certificateUrl?.trim()?.takeIf { it.isNotEmpty() } ?: "",
        serviceAreas = serviceAreas.map { area ->
            SurveyorServiceAreaRequestDto(
                district = area.district.trim(),
                upazilas = area.upazilas.map { it.trim() }.filter { it.isNotEmpty() },
            )
        },
        services = services.map { service ->
            SurveyorServicePricingRequestDto(
                serviceId = service.serviceId.trim(),
                startingPrice = service.startingPrice,
            )
        },
    )
