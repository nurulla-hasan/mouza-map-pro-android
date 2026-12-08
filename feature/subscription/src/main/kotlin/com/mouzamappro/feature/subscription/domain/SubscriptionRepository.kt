package com.mouzamappro.feature.subscription.domain

import com.mouzamappro.core.common.AppResult
import kotlinx.coroutines.flow.Flow

/** Subscription catalog, manual checkout, status sync, and offline Pro access verification. */
interface SubscriptionRepository {

    fun observePlans(): Flow<List<SubscriptionPlan>>

    suspend fun refreshPlans(): AppResult<List<SubscriptionPlan>>

    suspend fun getPaymentNumbers(): AppResult<PaymentNumbers>

    suspend fun submitManualCheckout(
        planId: String,
        method: PaymentMethod,
        senderPhone: String,
        transactionId: String,
    ): AppResult<UserSubscription>

    suspend fun refreshMySubscription(): AppResult<MySubscriptionState>

    suspend fun evaluateOfflineProAccess(forceTouchAnchor: Boolean = false): ProAccessState

    fun observeProAccess(): Flow<ProAccessState>
}
