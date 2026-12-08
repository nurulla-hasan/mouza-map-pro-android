package com.mouzamappro.feature.subscription.domain

import com.mouzamappro.core.offline.ProAccessStatus

/** Supported subscription billing cycles. */
enum class BillingCycle(val apiValue: String) {
    MONTHLY("MONTHLY"),
    SIX_MONTHS("SIX_MONTHS"),
    YEARLY("YEARLY"),
    LIFETIME("LIFETIME"),
    CUSTOM("CUSTOM");

    companion object {
        fun fromApi(raw: String?): BillingCycle =
            entries.firstOrNull { it.apiValue.equals(raw?.trim(), ignoreCase = true) } ?: CUSTOM
    }
}

/** Manual checkout payment channels supported by the backend. */
enum class PaymentMethod(val apiValue: String) {
    BKASH("BKASH"),
    NAGAD("NAGAD"),
    ROCKET("ROCKET"),
    BANK("BANK"),
    MANUAL("MANUAL");

    companion object {
        fun fromApi(raw: String?): PaymentMethod? =
            entries.firstOrNull { it.apiValue.equals(raw?.trim(), ignoreCase = true) }
    }
}

/** Subscription lifecycle statuses returned by the backend. */
enum class SubscriptionStatus(val apiValue: String) {
    PENDING("PENDING"),
    ACTIVE("ACTIVE"),
    EXPIRED("EXPIRED"),
    CANCELLED("CANCELLED");

    companion object {
        fun fromApi(raw: String?): SubscriptionStatus =
            entries.firstOrNull { it.apiValue.equals(raw?.trim(), ignoreCase = true) } ?: PENDING
    }
}

/** Domain model for an active subscription plan. */
data class SubscriptionPlan(
    val id: String,
    val name: String,
    val code: String,
    val description: String?,
    val priceBdt: Int,
    val originalPriceBdt: Int?,
    val discountBadge: String?,
    val durationDays: Int,
    val billingCycle: BillingCycle,
    val isPopular: Boolean,
    val isActive: Boolean,
    val sortOrder: Int,
    val tools: List<String>,
    val features: List<String>,
)

/** Active mobile-banking payment numbers and instructions for manual checkout. */
data class PaymentNumbers(
    val bkashNumber: String,
    val nagadNumber: String,
    val rocketNumber: String,
    val instructions: String,
)

/** Domain model representing a user's active or pending subscription record. */
data class UserSubscription(
    val id: String,
    val userId: String,
    val planId: String,
    val status: SubscriptionStatus,
    val startDate: String?,
    val endDate: String?,
    val paymentMethod: PaymentMethod?,
    val transactionId: String?,
    val senderPhone: String?,
    val amountPaid: Int,
    val adminNote: String?,
    val createdAt: String?,
    val plan: SubscriptionPlan?,
)

/** Combined subscription summary returned by `GET /subscriptions/my-subscription`. */
data class MySubscriptionState(
    val activeSubscription: UserSubscription?,
    val pendingSubscription: UserSubscription?,
    val isSubscribed: Boolean,
)

/** Effective Pro entitlement combining online subscription status and offline lease verification. */
data class ProAccessState(
    val isPro: Boolean = false,
    val status: ProAccessStatus = ProAccessStatus.NoLease,
    val remainingOfflineHours: Int? = null,
)
