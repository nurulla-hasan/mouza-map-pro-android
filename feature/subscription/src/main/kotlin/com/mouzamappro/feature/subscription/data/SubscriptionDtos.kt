package com.mouzamappro.feature.subscription.data

import com.mouzamappro.core.offline.ProOfflineLeasePayload
import com.mouzamappro.core.offline.SignedOfflineLease
import kotlinx.serialization.Serializable

/**
 * Network DTOs matching `/api/v1/plans` and `/api/v1/subscriptions` backend contracts.
 */
@Serializable
data class PlanDto(
    val id: String,
    val name: String,
    val code: String,
    val description: String? = null,
    val price: Int,
    val originalPrice: Int? = null,
    val discountBadge: String? = null,
    val durationDays: Int = 0,
    val billingCycle: String = "MONTHLY",
    val isPopular: Boolean = false,
    val isActive: Boolean = true,
    val sortOrder: Int = 0,
    val tools: List<String> = emptyList(),
    val features: List<String> = emptyList(),
)

@Serializable
data class AutoProSettingDto(
    val enabled: Boolean = false,
)

@Serializable
data class PaymentNumbersDto(
    val bkashNumber: String = "",
    val nagadNumber: String = "",
    val rocketNumber: String = "",
    val instructions: String = "",
)

@Serializable
data class ManualCheckoutRequestDto(
    val planId: String,
    val paymentMethod: String,
    val senderPhone: String,
    val transactionId: String,
)

@Serializable
data class SubscriptionDto(
    val id: String,
    val userId: String,
    val planId: String,
    val status: String,
    val startDate: String? = null,
    val endDate: String? = null,
    val paymentMethod: String? = null,
    val transactionId: String? = null,
    val senderPhone: String? = null,
    val amountPaid: Int = 0,
    val adminNote: String? = null,
    val createdAt: String? = null,
    val plan: PlanDto? = null,
)

@Serializable
data class SignedOfflineLeaseDto(
    val payload: ProOfflineLeasePayload,
    val signature: String,
) {
    fun toCoreModel(): SignedOfflineLease = SignedOfflineLease(
        payload = payload,
        signature = signature,
    )
}

@Serializable
data class MySubscriptionResponseDto(
    val activeSubscription: SubscriptionDto? = null,
    val pendingSubscription: SubscriptionDto? = null,
    val isSubscribed: Boolean = false,
    val signedOfflineLease: SignedOfflineLeaseDto? = null,
)

/**
 * Structured payload stored in `CachedPlanEntity.featuresJson` so plan metadata
 * (`originalPrice`, `discountBadge`, `billingCycle`, `sortOrder`, `tools`, `features`)
 * survives Room caching without bumping the Room database schema version.
 */
@Serializable
internal data class CachedPlanMetadataPayload(
    val originalPrice: Int? = null,
    val discountBadge: String? = null,
    val billingCycle: String = "MONTHLY",
    val sortOrder: Int = 0,
    val tools: List<String> = emptyList(),
    val features: List<String> = emptyList(),
)
