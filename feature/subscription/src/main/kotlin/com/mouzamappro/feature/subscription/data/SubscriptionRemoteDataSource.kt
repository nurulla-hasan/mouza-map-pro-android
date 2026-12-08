package com.mouzamappro.feature.subscription.data

import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.network.safeApiCall
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Remote Ktor data source for public/authenticated `/api/v1/plans` and `/api/v1/subscriptions`
 * endpoints. Excludes all admin endpoints.
 */
@Singleton
class SubscriptionRemoteDataSource @Inject constructor(
    private val httpClient: HttpClient,
    private val json: Json,
) {

    suspend fun getPlans(): AppResult<List<PlanDto>> =
        safeApiCall(json) {
            httpClient.get("plans") {
                parameter("isActive", true)
                parameter("sortBy", "sortOrder")
            }
        }

    suspend fun getPlanById(planId: String): AppResult<PlanDto> =
        safeApiCall(json) {
            httpClient.get("plans/$planId")
        }

    suspend fun getAutoProSetting(): AppResult<AutoProSettingDto> =
        safeApiCall(json) {
            httpClient.get("plans/settings/auto-pro")
        }

    suspend fun getPaymentNumbers(): AppResult<PaymentNumbersDto> =
        safeApiCall(json) {
            httpClient.get("subscriptions/payment-numbers")
        }

    suspend fun submitManualCheckout(
        request: ManualCheckoutRequestDto,
    ): AppResult<SubscriptionDto> =
        safeApiCall(json) {
            httpClient.post("subscriptions/manual-checkout") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }
        }

    suspend fun getMySubscription(): AppResult<MySubscriptionResponseDto> =
        safeApiCall(json) {
            httpClient.get("subscriptions/my-subscription")
        }
}
