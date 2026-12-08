package com.mouzamappro.feature.subscription.data

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.google.crypto.tink.subtle.Ed25519Sign
import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.database.dao.CachedPlanDao
import com.mouzamappro.core.database.entity.CachedPlanEntity
import com.mouzamappro.core.network.DefaultNetworkJson
import com.mouzamappro.core.offline.Ed25519LeaseVerifier
import com.mouzamappro.core.offline.NetworkMonitor
import com.mouzamappro.core.offline.OfflineLeaseEvaluator
import com.mouzamappro.core.offline.ProAccessStatus
import com.mouzamappro.core.offline.ProOfflineLeasePayload
import com.mouzamappro.core.offline.SessionData
import com.mouzamappro.core.offline.SessionStore
import com.mouzamappro.core.offline.SystemClockProvider
import com.mouzamappro.feature.subscription.domain.BillingCycle
import com.mouzamappro.feature.subscription.domain.PaymentMethod
import com.mouzamappro.feature.subscription.domain.SubscriptionStatus
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.TextContent
import io.ktor.http.encodedPath
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import org.junit.Test

class SubscriptionRepositoryImplTest {

    private val keyPair = Ed25519Sign.KeyPair.newKeyPair()
    private val verifier = Ed25519LeaseVerifier(keyPair.publicKey.toHex())
    private val baseTimeMs = 1_770_000_000_000L

    @Test
    fun `refreshPlans caches structured metadata in Room and observePlans supports bare List fallback`() =
        runTest {
            val planDao = FakeCachedPlanDao()
            val repo = createRepository(planDao = planDao) { request ->
                assertThat(request.url.encodedPath).isEqualTo("/api/v1/plans")
                assertThat(request.url.parameters["isActive"]).isEqualTo("true")
                assertThat(request.url.parameters["sortBy"]).isEqualTo("sortOrder")

                respondJson(
                    """
                    {
                      "success": true,
                      "statusCode": 200,
                      "message": "OK",
                      "data": [
                        {
                          "id": "plan-yearly",
                          "name": "বার্ষিক প্রো",
                          "code": "yearly-pro",
                          "description": "পুরো বছরের সম্পূর্ণ সুবিধা",
                          "price": 1200,
                          "originalPrice": 1800,
                          "discountBadge": "৩৩% ছাড়",
                          "durationDays": 365,
                          "billingCycle": "YEARLY",
                          "isPopular": true,
                          "isActive": true,
                          "sortOrder": 2,
                          "tools": ["bontok", "khatian"],
                          "features": ["অফলাইন লিজ", "সীমাহীন হিসাব"]
                        },
                        {
                          "id": "plan-monthly",
                          "name": "মাসিক প্রো",
                          "code": "monthly-pro",
                          "price": 150,
                          "durationDays": 30,
                          "billingCycle": "MONTHLY",
                          "isPopular": false,
                          "isActive": true,
                          "sortOrder": 1,
                          "tools": ["bontok"],
                          "features": ["প্রো টুলস"]
                        }
                      ]
                    }
                    """.trimIndent(),
                )
            }

            val refreshResult = repo.refreshPlans()
            assertThat(refreshResult).isInstanceOf(AppResult.Success::class.java)
            val plans = (refreshResult as AppResult.Success).data
            assertThat(plans.map { it.id }).containsExactly("plan-monthly", "plan-yearly").inOrder()
            assertThat(plans[1].originalPriceBdt).isEqualTo(1800)
            assertThat(plans[1].discountBadge).isEqualTo("৩৩% ছাড়")
            assertThat(plans[1].billingCycle).isEqualTo(BillingCycle.YEARLY)
            assertThat(plans[1].tools).containsExactly("bontok", "khatian")

            repo.observePlans().test {
                val cached = awaitItem()
                assertThat(cached.map { it.id }).containsExactly("plan-monthly", "plan-yearly").inOrder()

                // Legacy bare List<String> row should decode gracefully without crashing
                planDao.upsertAll(
                    listOf(
                        CachedPlanEntity(
                            id = "plan-legacy",
                            name = "লিগ্যাসি প্যাক",
                            slug = "legacy-pack",
                            description = null,
                            priceBdt = 99,
                            durationDays = 15,
                            featuresJson = """["বেসিক ফিচার","অফলাইন সাপোর্ট"]""",
                            isPopular = false,
                            isActive = true,
                            cachedAt = baseTimeMs,
                        ),
                    ),
                )
                val withLegacy = awaitItem()
                val legacy = withLegacy.first { it.id == "plan-legacy" }
                assertThat(legacy.features).containsExactly("বেসিক ফিচার", "অফলাইন সাপোর্ট")
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `submitManualCheckout sends exact ManualCheckoutRequestDto and maps pending subscription`() =
        runTest {
            val repo = createRepository { request ->
                assertThat(request.method).isEqualTo(HttpMethod.Post)
                assertThat(request.url.encodedPath).isEqualTo("/api/v1/subscriptions/manual-checkout")
                val body = DefaultNetworkJson.decodeFromString<ManualCheckoutRequestDto>(
                    (request.body as TextContent).text,
                )
                assertThat(body.planId).isEqualTo("plan-yearly")
                assertThat(body.paymentMethod).isEqualTo("BKASH")
                assertThat(body.senderPhone).isEqualTo("01712345678")
                assertThat(body.transactionId).isEqualTo("TRX998877")

                respondJson(
                    """
                    {
                      "success": true,
                      "statusCode": 201,
                      "message": "Submitted",
                      "data": {
                        "id": "sub-pending-1",
                        "userId": "user-1",
                        "planId": "plan-yearly",
                        "status": "PENDING",
                        "paymentMethod": "BKASH",
                        "transactionId": "TRX998877",
                        "senderPhone": "01712345678",
                        "amountPaid": 1200
                      }
                    }
                    """.trimIndent(),
                    HttpStatusCode.Created,
                )
            }

            val result = repo.submitManualCheckout(
                planId = " plan-yearly ",
                method = PaymentMethod.BKASH,
                senderPhone = " 01712345678 ",
                transactionId = " TRX998877 ",
            )

            assertThat(result).isInstanceOf(AppResult.Success::class.java)
            val sub = (result as AppResult.Success).data
            assertThat(sub.id).isEqualTo("sub-pending-1")
            assertThat(sub.status).isEqualTo(SubscriptionStatus.PENDING)
            assertThat(sub.paymentMethod).isEqualTo(PaymentMethod.BKASH)
            assertThat(sub.amountPaid).isEqualTo(1200)
        }

    @Test
    fun `refreshMySubscription persists valid Tink-signed lease and clears stale lease when unsubscribed`() =
        runTest {
            val sessionStore = FakeSessionStore(
                SessionData(
                    accessToken = "acc-1",
                    refreshToken = "ref-1",
                    userId = "user-1",
                    isSubscribed = false,
                ),
            )
            val clock = FakeClockProvider(wallMs = baseTimeMs + 1_000L, uptimeMs = 50_000L)
            val networkMonitor = FakeNetworkMonitor(initialOnline = true)

            val subEndMs = baseTimeMs + 30L * 24L * 3_600_000L
            val leaseExpMs = baseTimeMs + 72L * 3_600_000L
            val payload = ProOfflineLeasePayload(
                version = 1,
                leaseId = "lease-valid-1",
                userId = "user-1",
                subscriptionId = "sub-active-1",
                issuedAt = baseTimeMs,
                subscriptionEndDate = subEndMs,
                leaseExpiresAt = leaseExpMs,
                keyId = Ed25519LeaseVerifier.ACTIVE_LEASE_KEY_ID,
            )
            val signature = signPayload(payload)

            var subscribedResponse = true
            val repo = createRepository(
                sessionStore = sessionStore,
                networkMonitor = networkMonitor,
                clockProvider = clock,
            ) { request ->
                assertThat(request.url.encodedPath).isEqualTo("/api/v1/subscriptions/my-subscription")
                if (subscribedResponse) {
                    respondJson(
                        """
                        {
                          "success": true,
                          "statusCode": 200,
                          "message": "OK",
                          "data": {
                            "activeSubscription": {
                              "id": "sub-active-1",
                              "userId": "user-1",
                              "planId": "plan-yearly",
                              "status": "ACTIVE",
                              "startDate": "2026-02-01T00:00:00.000Z",
                              "endDate": "2027-02-01T00:00:00.000Z",
                              "amountPaid": 1200
                            },
                            "pendingSubscription": null,
                            "isSubscribed": true,
                            "signedOfflineLease": {
                              "payload": {
                                "version": 1,
                                "leaseId": "lease-valid-1",
                                "userId": "user-1",
                                "subscriptionId": "sub-active-1",
                                "issuedAt": $baseTimeMs,
                                "subscriptionEndDate": $subEndMs,
                                "leaseExpiresAt": $leaseExpMs,
                                "keyId": "${Ed25519LeaseVerifier.ACTIVE_LEASE_KEY_ID}"
                              },
                              "signature": "$signature"
                            }
                          }
                        }
                        """.trimIndent(),
                    )
                } else {
                    respondJson(
                        """
                        {
                          "success": true,
                          "statusCode": 200,
                          "message": "OK",
                          "data": {
                            "activeSubscription": null,
                            "pendingSubscription": null,
                            "isSubscribed": false,
                            "signedOfflineLease": null
                          }
                        }
                        """.trimIndent(),
                    )
                }
            }

            // 1. Subscribed response persists verified lease & initial anchor
            val activeResult = repo.refreshMySubscription()
            assertThat(activeResult).isInstanceOf(AppResult.Success::class.java)
            assertThat((activeResult as AppResult.Success).data.isSubscribed).isTrue()

            val stored = sessionStore.currentSession()
            assertThat(stored.isSubscribed).isTrue()
            assertThat(stored.subscriptionEndDate).isEqualTo("2027-02-01T00:00:00.000Z")
            assertThat(stored.signedOfflineLeaseJson).contains("lease-valid-1")
            assertThat(stored.clockAnchorJson).contains("lease-valid-1")
            assertThat(stored.offlineLeaseExpiresAtEpochMs).isEqualTo(leaseExpMs)

            // 2. Offline access evaluates as Valid even when network disconnects
            networkMonitor.setOnline(false)
            val offlineAccess = repo.evaluateOfflineProAccess(forceTouchAnchor = true)
            assertThat(offlineAccess.isPro).isTrue()
            assertThat(offlineAccess.status).isInstanceOf(ProAccessStatus.Valid::class.java)
            assertThat(offlineAccess.remainingOfflineHours).isEqualTo(72)

            // 3. Wall-clock rollback >15m forces isPro = false and ClockTampered
            clock.wallMs = baseTimeMs - (OfflineLeaseEvaluator.CLOCK_TOLERANCE_MS + 5_000L)
            val tamperedAccess = repo.evaluateOfflineProAccess()
            assertThat(tamperedAccess.isPro).isFalse()
            assertThat(tamperedAccess.status).isEqualTo(ProAccessStatus.ClockTampered)

            // 4. Unsubscribed sync clears stale offline lease & anchor
            clock.wallMs = baseTimeMs + 2_000L
            subscribedResponse = false
            networkMonitor.setOnline(true)
            val unsubResult = repo.refreshMySubscription()
            assertThat(unsubResult).isInstanceOf(AppResult.Success::class.java)
            assertThat((unsubResult as AppResult.Success).data.isSubscribed).isFalse()

            val cleared = sessionStore.currentSession()
            assertThat(cleared.isSubscribed).isFalse()
            assertThat(cleared.signedOfflineLeaseJson).isNull()
            assertThat(cleared.clockAnchorJson).isNull()
            assertThat(cleared.offlineLeaseExpiresAtEpochMs).isNull()
        }

    private fun createRepository(
        planDao: FakeCachedPlanDao = FakeCachedPlanDao(),
        sessionStore: FakeSessionStore = FakeSessionStore(),
        networkMonitor: FakeNetworkMonitor = FakeNetworkMonitor(true),
        clockProvider: FakeClockProvider = FakeClockProvider(baseTimeMs, 10_000L),
        handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData,
    ): SubscriptionRepositoryImpl {
        val client = HttpClient(MockEngine(handler)) {
            install(ContentNegotiation) {
                json(DefaultNetworkJson)
            }
            install(DefaultRequest) {
                url("https://api.example.com/api/v1/")
            }
        }
        val remoteDataSource = SubscriptionRemoteDataSource(client, DefaultNetworkJson)
        val evaluator = OfflineLeaseEvaluator(verifier, clockProvider)
        return SubscriptionRepositoryImpl(
            remoteDataSource = remoteDataSource,
            cachedPlanDao = planDao,
            sessionStore = sessionStore,
            networkMonitor = networkMonitor,
            leaseVerifier = verifier,
            leaseEvaluator = evaluator,
            clockProvider = clockProvider,
            json = DefaultNetworkJson,
        )
    }

    private fun signPayload(payload: ProOfflineLeasePayload): String {
        val signer = Ed25519Sign(keyPair.privateKey)
        val canonical = verifier.serializeCanonicalLease(payload).toByteArray(Charsets.UTF_8)
        return signer.sign(canonical).toHex()
    }

    private fun MockRequestHandleScope.respondJson(
        content: String,
        status: HttpStatusCode = HttpStatusCode.OK,
    ): HttpResponseData = respond(
        content = content,
        status = status,
        headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
    )

    private fun ByteArray.toHex(): String = joinToString(separator = "") { "%02x".format(it) }
}

private class FakeClockProvider(
    var wallMs: Long,
    var uptimeMs: Long,
) : SystemClockProvider {
    override fun wallTimeMs(): Long = wallMs
    override fun elapsedRealtimeMs(): Long = uptimeMs
}

private class FakeNetworkMonitor(initialOnline: Boolean) : NetworkMonitor {
    private val state = MutableStateFlow(initialOnline)
    override val isOnline: StateFlow<Boolean> = state.asStateFlow()

    fun setOnline(online: Boolean) {
        state.value = online
    }
}

private class FakeCachedPlanDao : CachedPlanDao {
    private val plans = MutableStateFlow<List<CachedPlanEntity>>(emptyList())

    override fun observeActivePlans(): Flow<List<CachedPlanEntity>> =
        plans.map { list -> list.filter { it.isActive }.sortedBy { it.priceBdt } }

    override suspend fun getById(id: String): CachedPlanEntity? =
        plans.value.firstOrNull { it.id == id }

    override suspend fun upsertAll(plans: List<CachedPlanEntity>) {
        this.plans.update { existing ->
            val byId = existing.associateBy { it.id }.toMutableMap()
            plans.forEach { byId[it.id] = it }
            byId.values.toList()
        }
    }

    override suspend fun clearAll() {
        plans.value = emptyList()
    }
}

private class FakeSessionStore(
    initial: SessionData = SessionData(deviceId = "dev-sub-test"),
) : SessionStore {
    private val state = MutableStateFlow(initial)
    override val sessionFlow: Flow<SessionData> = state.asStateFlow()

    override suspend fun currentSession(): SessionData = state.value

    override suspend fun getOrCreateDeviceId(): String = state.value.deviceId

    override suspend fun saveTokens(accessToken: String, refreshToken: String) {
        state.update { it.copy(accessToken = accessToken, refreshToken = refreshToken) }
    }

    override suspend fun saveSession(session: SessionData) {
        state.value = session
    }

    override suspend fun updateThemeMode(themeMode: String) {
        state.update { it.copy(themeMode = themeMode) }
    }

    override suspend fun clearAuthSession() {
        state.update { current ->
            SessionData(
                themeMode = current.themeMode,
                deviceId = current.deviceId,
            )
        }
    }
}
