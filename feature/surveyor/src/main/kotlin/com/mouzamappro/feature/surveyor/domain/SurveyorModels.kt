package com.mouzamappro.feature.surveyor.domain

/** Public verified/directory surveyor entry with full detail metadata. */
data class PublicSurveyor(
    val id: String,
    val userId: String,
    val slug: String,
    val name: String,
    val headline: String,
    val bio: String? = null,
    val experienceYears: Int = 0,
    val isVerified: Boolean = false,
    val verifiedAt: String? = null,
    val rating: Double = 0.0,
    val totalReviews: Int = 0,
    val imageUrl: String? = null,
    val phone: String? = null,
    val whatsappNumber: String? = null,
    val district: String? = null,
    val upazila: String? = null,
    val isSubscribed: Boolean = false,
    val createdAt: String? = null,
    val services: List<SurveyorServiceItem> = emptyList(),
    val serviceAreas: List<SurveyorServiceArea> = emptyList(),
    val reviews: List<SurveyorReview> = emptyList(),
)

/** Service pricing item offered by a surveyor. */
data class SurveyorServiceItem(
    val id: String,
    val serviceId: String,
    val serviceName: String,
    val serviceSlug: String = "",
    val startingPrice: Double = 0.0,
    val description: String? = null,
)

/** District and upazilas covered by a surveyor. */
data class SurveyorServiceArea(
    val district: String,
    val upazilas: List<String> = emptyList(),
)

/** Approved customer review for a surveyor. */
data class SurveyorReview(
    val id: String,
    val surveyorProfileId: String,
    val reviewerName: String,
    val reviewerImageUrl: String? = null,
    val serviceName: String? = null,
    val rating: Int,
    val comment: String,
    val createdAt: String? = null,
)

/** District metadata with available upazila names. */
data class DistrictOption(
    val id: String,
    val name: String,
    val slug: String,
    val upazilas: List<String> = emptyList(),
)

/** Surveying service category metadata. */
data class ServiceCategory(
    val id: String,
    val name: String,
    val slug: String,
    val description: String? = null,
    val iconName: String? = null,
    val sortOrder: Int = 0,
)

/** Supported backend sort orders for the surveyor directory. */
enum class SurveyorSortBy(val apiValue: String) {
    RATING_DESC("rating_desc"),
    EXPERIENCE_DESC("experience_desc"),
    NEWEST("newest"),
    OLDEST("oldest"),
}

/** Query filter & sort criteria for directory lookup and offline filtering. */
data class SurveyorFilter(
    val searchTerm: String = "",
    val district: String? = null,
    val service: String? = null,
    val minRating: Double? = null,
    val experienceMin: Int? = null,
    val experienceMax: Int? = null,
    val sortBy: SurveyorSortBy = SurveyorSortBy.RATING_DESC,
    val page: Int = 1,
    val limit: Int = 20,
) {
    fun isUnfilteredFirstPage(): Boolean =
        searchTerm.isBlank() &&
            district.isNullOrBlank() &&
            service.isNullOrBlank() &&
            minRating == null &&
            experienceMin == null &&
            experienceMax == null &&
            page <= 1
}

/** Verification status of a surveyor application/profile. */
enum class SurveyorVerificationStatus {
    PENDING,
    APPROVED,
    REJECTED,
    ;

    companion object {
        fun fromApi(raw: String?): SurveyorVerificationStatus = when (raw?.trim()?.uppercase()) {
            "APPROVED", "VERIFIED" -> APPROVED
            "REJECTED" -> REJECTED
            else -> PENDING
        }
    }
}

/** Authenticated user's own surveyor application/profile state. */
data class SurveyorApplication(
    val id: String,
    val userId: String,
    val slug: String,
    val status: SurveyorVerificationStatus,
    val isVerified: Boolean = false,
    val adminNote: String? = null,
    val headline: String,
    val bio: String? = null,
    val experienceYears: Int = 0,
    val certificateUrl: String? = null,
    val serviceAreas: List<SurveyorServiceArea> = emptyList(),
    val services: List<SurveyorServiceItem> = emptyList(),
    val rating: Double = 0.0,
    val totalReviews: Int = 0,
    val createdAt: String? = null,
    val updatedAt: String? = null,
)

/** Input payload for submitting a customer review. */
data class ReviewSubmissionInput(
    val surveyorProfileId: String,
    val rating: Int,
    val comment: String,
    val serviceName: String? = null,
)

/** Service selection + starting price input for surveyor apply/update. */
data class SurveyorServicePricingInput(
    val serviceId: String,
    val startingPrice: Double,
)

/** Input payload for applying as a surveyor or updating own surveyor profile. */
data class SurveyorProfileInput(
    val headline: String,
    val bio: String? = null,
    val experienceYears: Int,
    val certificateUrl: String? = null,
    val serviceAreas: List<SurveyorServiceArea>,
    val services: List<SurveyorServicePricingInput>,
)

/** Uploaded certificate URL and Cloudinary publicId returned on upload. */
data class UploadedCertificate(
    val url: String,
    val publicId: String = "",
)
