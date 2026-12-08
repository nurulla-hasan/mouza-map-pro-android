package com.mouzamappro.feature.subscription.presentation

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.mouzamappro.core.common.AppError
import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.offline.NetworkMonitor
import com.mouzamappro.core.offline.ProAccessStatus
import com.mouzamappro.core.offline.ProOfflineLeasePayload
import com.mouzamappro.core.offline.SessionData
import com.mouzamappro.core.offline.SessionStore
import com.mouzamappro.core.offline.SignedOfflineLease
import com.mouzamappro.feature.subscription.domain.BillingCycle
import com.mouzamappro.feature.subscription.domain.MySubscriptionState
import com.mouzamappro.feature.subscription.domain.PaymentMethod
import com.mouzamappro.feature.subscription.domain.PaymentNumbers
import com.mouzamappro.feature.subscription.domain.ProAccessState
import com.mouzamappro.feature.subscription.domain.SubscriptionPlan
import com.mouzamappro.feature.subscription.domain.SubscriptionRepository
import com.mouzamappro.feature.subscription.domain.SubscriptionStatus
import com.mouzamappro.feature.subscription.domain.UserSubscription
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PricingViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial load fetches plans, my subscription, and payment numbers when authenticated and online`() =
        runTest(testDispatcher) {
            val plan = samplePlan()
            val activeSub = sampleSubscription(status = SubscriptionStatus.ACTIVE, plan = plan)
            val repo = FakeSubscriptionRepository().apply {
                refreshPlansResult = AppResult.Success(listOf(plan))
                paymentNumbersResult = AppResult.Success(
                    PaymentNumbers(
                        bkashNumber = "01711-000111 (Personal)",
                        nagadNumber = "01811-222333 (Personal)",
                        rocketNumber = "01911-444555",
                        instructions = "সঠিক নম্বরে সেন্ড মানি করুন।",
                    ),
                )
                mySubscriptionResult = AppResult.Success(
                    MySubscriptionState(
                        activeSubscription = activeSub,
                        pendingSubscription = null,
                        isSubscribed = true,
                    ),
                )
                plansFlow.value = listOf(plan)
            }
            val sessionStore = FakeSessionStore(
                SessionData(accessToken = "token-1", userId = "user-1", isSubscribed = true),
            )
            val networkMonitor = FakeNetworkMonitor(initialOnline = true)

            val viewModel = PricingViewModel(
                subscriptionRepository = repo,
                sessionStore = sessionStore,
                networkMonitor = networkMonitor,
            )

            val job = backgroundScope.launch { viewModel.uiState.collect() }
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertThat(state.isLoadingPlans).isFalse()
            assertThat(state.plans).containsExactly(plan)
            assertThat(state.activeSubscription).isEqualTo(activeSub)
            assertThat(state.paymentNumbers.bkashNumber).isEqualTo("01711-000111 (Personal)")
            assertThat(state.paymentNumbers.rocketNumber).isEqualTo("01911-444555")
            assertThat(repo.refreshPlansCalls).isEqualTo(1)
            assertThat(repo.getPaymentNumbersCalls).isEqualTo(1)
            assertThat(repo.refreshMySubscriptionCalls).isEqualTo(1)

            job.cancel()
        }

    @Test
    fun `offline mode falls back to cached plans cleanly without error`() =
        runTest(testDispatcher) {
            val cachedPlan = samplePlan(id = "plan-cached", name = "মাসিক প্রো (ক্যাশ)")
            val repo = FakeSubscriptionRepository().apply {
                plansFlow.value = listOf(cachedPlan)
                refreshPlansResult = AppResult.Error(AppError.NetworkError())
            }
            val sessionStore = FakeSessionStore(SessionData())
            val networkMonitor = FakeNetworkMonitor(initialOnline = false)

            val viewModel = PricingViewModel(
                subscriptionRepository = repo,
                sessionStore = sessionStore,
                networkMonitor = networkMonitor,
            )

            val job = backgroundScope.launch { viewModel.uiState.collect() }
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertThat(state.isOnline).isFalse()
            assertThat(state.isLoadingPlans).isFalse()
            assertThat(state.plansError).isNull()
            assertThat(state.plans).containsExactly(cachedPlan)
            assertThat(repo.refreshPlansCalls).isEqualTo(0)

            job.cancel()
        }

    @Test
    fun `manual checkout validation rejects invalid phone and trxId with Bengali errors without remote call`() =
        runTest(testDispatcher) {
            val plan = samplePlan()
            val repo = FakeSubscriptionRepository().apply {
                plansFlow.value = listOf(plan)
            }
            val sessionStore = FakeSessionStore(SessionData(accessToken = "token-1", userId = "user-1"))
            val networkMonitor = FakeNetworkMonitor(initialOnline = true)

            val viewModel = PricingViewModel(
                subscriptionRepository = repo,
                sessionStore = sessionStore,
                networkMonitor = networkMonitor,
            )

            val job = backgroundScope.launch { viewModel.uiState.collect() }
            advanceUntilIdle()

            viewModel.onSelectPlan(plan)
            viewModel.onSenderPhoneChanged("01712")
            viewModel.onTransactionIdChanged("AB")
            viewModel.onSubmitManualCheckout()
            advanceUntilIdle()

            val stateAfterInvalid = viewModel.uiState.value
            assertThat(stateAfterInvalid.senderPhoneError).isNotNull()
            assertThat(stateAfterInvalid.senderPhoneError).contains("সঠিক")
            assertThat(stateAfterInvalid.transactionIdError).contains("কমপক্ষে ৪ অক্ষর")
            assertThat(repo.submitManualCheckoutCalls).isEqualTo(0)
            assertThat(stateAfterInvalid.selectedPlan).isEqualTo(plan)

            // Also test empty fields
            viewModel.onSenderPhoneChanged("")
            viewModel.onTransactionIdChanged("")
            viewModel.onSubmitManualCheckout()
            advanceUntilIdle()

            val stateAfterBlank = viewModel.uiState.value
            assertThat(stateAfterBlank.senderPhoneError).isEqualTo("সেন্ডার মোবাইল নম্বর দিন।")
            assertThat(stateAfterBlank.transactionIdError).isEqualTo("ট্রানজ্যাকশন আইডি (TrxID) দিন।")
            assertThat(repo.submitManualCheckoutCalls).isEqualTo(0)

            job.cancel()
        }

    @Test
    fun `valid manual checkout submits request, updates pendingSubscription, and closes sheet`() =
        runTest(testDispatcher) {
            val plan = samplePlan()
            val pending = sampleSubscription(
                status = SubscriptionStatus.PENDING,
                plan = plan,
                transactionId = "BL92XK8291",
                senderPhone = "01750974716",
            )
            val repo = FakeSubscriptionRepository().apply {
                plansFlow.value = listOf(plan)
                submitCheckoutResult = AppResult.Success(pending)
            }
            val sessionStore = FakeSessionStore(SessionData(accessToken = "token-1", userId = "user-1"))
            val networkMonitor = FakeNetworkMonitor(initialOnline = true)

            val viewModel = PricingViewModel(
                subscriptionRepository = repo,
                sessionStore = sessionStore,
                networkMonitor = networkMonitor,
            )

            val job = backgroundScope.launch { viewModel.uiState.collect() }
            advanceUntilIdle()

            viewModel.effects.test {
                viewModel.onSelectPlan(plan)
                viewModel.onSelectPaymentMethod(PaymentMethod.NAGAD)
                viewModel.onSenderPhoneChanged("০১৭৫০-৯৭৪৭১৬")
                viewModel.onTransactionIdChanged("bl92xk8291")
                viewModel.onSubmitManualCheckout()
                advanceUntilIdle()

                val effect = awaitItem()
                assertThat(effect).isInstanceOf(PricingEffect.ShowSnackbar::class.java)
                val snackbar = effect as PricingEffect.ShowSnackbar
                assertThat(snackbar.isError).isFalse()
                assertThat(snackbar.messageBn).contains("সফলভাবে জমা হয়েছে")
                cancelAndIgnoreRemainingEvents()
            }

            val state = viewModel.uiState.value
            assertThat(repo.submitManualCheckoutCalls).isEqualTo(1)
            assertThat(repo.lastSubmitPlanId).isEqualTo(plan.id)
            assertThat(repo.lastSubmitMethod).isEqualTo(PaymentMethod.NAGAD)
            assertThat(repo.lastSubmitSenderPhone).isEqualTo("01750974716")
            assertThat(repo.lastSubmitTransactionId).isEqualTo("BL92XK8291")
            assertThat(state.pendingSubscription).isEqualTo(pending)
            assertThat(state.selectedPlan).isNull()
            assertThat(state.senderPhone).isEmpty()
            assertThat(state.transactionId).isEmpty()

            job.cancel()
        }

    @Test
    fun `ProAccessState updates reflect Valid remaining hours and ClockTampered state`() =
        runTest(testDispatcher) {
            val repo = FakeSubscriptionRepository()
            val sessionStore = FakeSessionStore(SessionData(accessToken = "token-1", userId = "user-1"))
            val networkMonitor = FakeNetworkMonitor(initialOnline = false)

            val viewModel = PricingViewModel(
                subscriptionRepository = repo,
                sessionStore = sessionStore,
                networkMonitor = networkMonitor,
            )

            val job = backgroundScope.launch { viewModel.uiState.collect() }
            advanceUntilIdle()

            val validLease = SignedOfflineLease(
                payload = ProOfflineLeasePayload(
                    version = 1,
                    leaseId = "lease-1",
                    userId = "user-1",
                    subscriptionId = "sub-1",
                    issuedAt = 1_000L,
                    subscriptionEndDate = 1_000_000L,
                    leaseExpiresAt = 500_000L,
                    keyId = "mmp-ed25519-2026-02",
                ),
                signature = "ab".repeat(64),
            )
            repo.proAccessFlow.value = ProAccessState(
                isPro = true,
                status = ProAccessStatus.Valid(lease = validLease, remainingMs = 48 * 3_600_000L),
                remainingOfflineHours = 48,
            )
            advanceUntilIdle()

            assertThat(viewModel.uiState.value.proAccessState.isPro).isTrue()
            assertThat(viewModel.uiState.value.proAccessState.remainingOfflineHours).isEqualTo(48)

            repo.proAccessFlow.value = ProAccessState(
                isPro = false,
                status = ProAccessStatus.ClockTampered,
                remainingOfflineHours = null,
            )
            advanceUntilIdle()

            assertThat(viewModel.uiState.value.proAccessState.isPro).isFalse()
            assertThat(viewModel.uiState.value.proAccessState.status).isEqualTo(ProAccessStatus.ClockTampered)
            assertThat(viewModel.uiState.value.proAccessState.remainingOfflineHours).isNull()

            job.cancel()
        }

    @Test
    fun `copy merchant number emits CopyToClipboard with normalized digits and Bengali snackbar`() =
        runTest(testDispatcher) {
            val repo = FakeSubscriptionRepository().apply {
                paymentNumbersResult = AppResult.Success(
                    PaymentNumbers(
                        bkashNumber = "01750-974716 (পার্সোনাল)",
                        nagadNumber = "01811-000000",
                        rocketNumber = "",
                        instructions = "নির্দেশনা",
                    ),
                )
            }
            val sessionStore = FakeSessionStore(SessionData())
            val networkMonitor = FakeNetworkMonitor(initialOnline = true)

            val viewModel = PricingViewModel(
                subscriptionRepository = repo,
                sessionStore = sessionStore,
                networkMonitor = networkMonitor,
            )

            val job = backgroundScope.launch { viewModel.uiState.collect() }
            advanceUntilIdle()

            viewModel.effects.test {
                viewModel.onCopyMerchantNumber()
                advanceUntilIdle()

                val copyEffect = awaitItem() as PricingEffect.CopyToClipboard
                assertThat(copyEffect.text).isEqualTo("01750974716")

                val snackbarEffect = awaitItem() as PricingEffect.ShowSnackbar
                assertThat(snackbarEffect.isError).isFalse()
                assertThat(snackbarEffect.messageBn).isEqualTo("নম্বর কপি করা হয়েছে!")
                cancelAndIgnoreRemainingEvents()
            }

            job.cancel()
        }

    @Test
    fun `dismiss and payment method change are blocked while manual checkout is submitting`() =
        runTest(testDispatcher) {
            val plan = samplePlan()
            val submitGate = CompletableDeferred<Unit>()
            val pending = sampleSubscription(status = SubscriptionStatus.PENDING, plan = plan)
            val repo = FakeSubscriptionRepository().apply {
                plansFlow.value = listOf(plan)
            }
            val sessionStore = FakeSessionStore(SessionData(accessToken = "token-1", userId = "user-1"))
            val networkMonitor = FakeNetworkMonitor(initialOnline = true)

            val viewModel = PricingViewModel(
                subscriptionRepository = object : SubscriptionRepository by repo {
                    override suspend fun submitManualCheckout(
                        planId: String,
                        method: PaymentMethod,
                        senderPhone: String,
                        transactionId: String,
                    ): AppResult<UserSubscription> {
                        submitGate.await()
                        return AppResult.Success(pending)
                    }
                },
                sessionStore = sessionStore,
                networkMonitor = networkMonitor,
            )

            val job = backgroundScope.launch { viewModel.uiState.collect() }
            advanceUntilIdle()

            viewModel.onSelectPlan(plan)
            viewModel.onSelectPaymentMethod(PaymentMethod.BKASH)
            viewModel.onSenderPhoneChanged("01750974716")
            viewModel.onTransactionIdChanged("BL92XK8291")
            viewModel.onSubmitManualCheckout()
            runCurrent()

            assertThat(viewModel.uiState.value.isSubmitting).isTrue()

            viewModel.onDismissCheckoutSheet()
            viewModel.onSelectPaymentMethod(PaymentMethod.NAGAD)

            assertThat(viewModel.uiState.value.selectedPlan).isEqualTo(plan)
            assertThat(viewModel.uiState.value.selectedMethod).isEqualTo(PaymentMethod.BKASH)

            submitGate.complete(Unit)
            advanceUntilIdle()
            assertThat(viewModel.uiState.value.isSubmitting).isFalse()
            assertThat(viewModel.uiState.value.selectedPlan).isNull()

            job.cancel()
        }

    private fun samplePlan(
        id: String = "plan-6m",
        name: String = "৬ মাস প্রো প্যাকেজ",
    ) = SubscriptionPlan(
        id = id,
        name = name,
        code = "six-months-pro",
        description = "সকল প্রো টুল আনলকড",
        priceBdt = 999,
        originalPriceBdt = 1499,
        discountBadge = "৩৩% সাশ্রয়",
        durationDays = 180,
        billingCycle = BillingCycle.SIX_MONTHS,
        isPopular = true,
        isActive = true,
        sortOrder = 2,
        tools = listOf("জমি পরিমাপ", "বণ্টক"),
        features = listOf("ডিজিটাল দাগ পরিমাপ", "৭২ ঘণ্টা অফলাইন অ্যাক্সেস"),
    )

    private fun sampleSubscription(
        status: SubscriptionStatus,
        plan: SubscriptionPlan,
        transactionId: String? = "TRX9988",
        senderPhone: String? = "01750974716",
    ) = UserSubscription(
        id = "sub-1",
        userId = "user-1",
        planId = plan.id,
        status = status,
        startDate = "2026-12-01T00:00:00.000Z",
        endDate = "2027-06-01T00:00:00.000Z",
        paymentMethod = PaymentMethod.BKASH,
        transactionId = transactionId,
        senderPhone = senderPhone,
        amountPaid = plan.priceBdt,
        adminNote = null,
        createdAt = "2026-12-01T00:00:00.000Z",
        plan = plan,
    )

    private class FakeSubscriptionRepository : SubscriptionRepository {
        val plansFlow = MutableStateFlow<List<SubscriptionPlan>>(emptyList())
        val proAccessFlow = MutableStateFlow(ProAccessState())

        var refreshPlansResult: AppResult<List<SubscriptionPlan>> = AppResult.Success(emptyList())
        var paymentNumbersResult: AppResult<PaymentNumbers> = AppResult.Success(
            PaymentNumbers(
                bkashNumber = "01750-974716",
                nagadNumber = "01750-974716",
                rocketNumber = "",
                instructions = "সেন্ড মানি করুন",
            ),
        )
        var submitCheckoutResult: AppResult<UserSubscription> =
            AppResult.Error(AppError.Unknown())
        var mySubscriptionResult: AppResult<MySubscriptionState> = AppResult.Success(
            MySubscriptionState(
                activeSubscription = null,
                pendingSubscription = null,
                isSubscribed = false,
            ),
        )

        var refreshPlansCalls = 0
        var getPaymentNumbersCalls = 0
        var submitManualCheckoutCalls = 0
        var refreshMySubscriptionCalls = 0

        var lastSubmitPlanId: String? = null
        var lastSubmitMethod: PaymentMethod? = null
        var lastSubmitSenderPhone: String? = null
        var lastSubmitTransactionId: String? = null

        override fun observePlans(): Flow<List<SubscriptionPlan>> = plansFlow

        override suspend fun refreshPlans(): AppResult<List<SubscriptionPlan>> {
            refreshPlansCalls++
            return refreshPlansResult
        }

        override suspend fun getPaymentNumbers(): AppResult<PaymentNumbers> {
            getPaymentNumbersCalls++
            return paymentNumbersResult
        }

        override suspend fun submitManualCheckout(
            planId: String,
            method: PaymentMethod,
            senderPhone: String,
            transactionId: String,
        ): AppResult<UserSubscription> {
            submitManualCheckoutCalls++
            lastSubmitPlanId = planId
            lastSubmitMethod = method
            lastSubmitSenderPhone = senderPhone
            lastSubmitTransactionId = transactionId
            return submitCheckoutResult
        }

        override suspend fun refreshMySubscription(): AppResult<MySubscriptionState> {
            refreshMySubscriptionCalls++
            return mySubscriptionResult
        }

        override suspend fun evaluateOfflineProAccess(forceTouchAnchor: Boolean): ProAccessState =
            proAccessFlow.value

        override fun observeProAccess(): Flow<ProAccessState> = proAccessFlow
    }

    private class FakeSessionStore(initial: SessionData) : SessionStore {
        private val flow = MutableStateFlow(initial)
        override val sessionFlow: Flow<SessionData> = flow

        override suspend fun currentSession(): SessionData = flow.value

        override suspend fun getOrCreateDeviceId(): String = flow.value.deviceId.ifBlank { "device-1" }

        override suspend fun saveTokens(accessToken: String, refreshToken: String) {
            flow.value = flow.value.copy(accessToken = accessToken, refreshToken = refreshToken)
        }

        override suspend fun saveSession(session: SessionData) {
            flow.value = session
        }

        override suspend fun updateThemeMode(themeMode: String) {
            flow.value = flow.value.copy(themeMode = themeMode)
        }

        override suspend fun clearAuthSession() {
            flow.value = SessionData(themeMode = flow.value.themeMode, deviceId = flow.value.deviceId)
        }
    }

    private class FakeNetworkMonitor(initialOnline: Boolean) : NetworkMonitor {
        private val state = MutableStateFlow(initialOnline)
        override val isOnline: StateFlow<Boolean> = state
    }
}
