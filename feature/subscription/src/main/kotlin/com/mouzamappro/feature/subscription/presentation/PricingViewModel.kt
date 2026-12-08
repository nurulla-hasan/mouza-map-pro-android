package com.mouzamappro.feature.subscription.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.common.toBengaliMessage
import com.mouzamappro.core.designsystem.common.BengaliNumberFormatter
import com.mouzamappro.core.offline.NetworkMonitor
import com.mouzamappro.core.offline.SessionData
import com.mouzamappro.core.offline.SessionStore
import com.mouzamappro.feature.subscription.domain.PaymentMethod
import com.mouzamappro.feature.subscription.domain.PaymentNumbers
import com.mouzamappro.feature.subscription.domain.ProAccessState
import com.mouzamappro.feature.subscription.domain.SubscriptionPlan
import com.mouzamappro.feature.subscription.domain.SubscriptionRepository
import com.mouzamappro.feature.subscription.domain.UserSubscription
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** UI state for the Bengali Pricing & Manual Checkout screen. */
data class PricingUiState(
    val plans: List<SubscriptionPlan> = emptyList(),
    val isLoadingPlans: Boolean = true,
    val isRefreshing: Boolean = false,
    val plansError: String? = null,
    val isAuthenticated: Boolean = false,
    val isOnline: Boolean = true,
    val proAccessState: ProAccessState = ProAccessState(),
    val activeSubscription: UserSubscription? = null,
    val pendingSubscription: UserSubscription? = null,
    val subscriptionEndDateFallback: String? = null,
    val paymentNumbers: PaymentNumbers = DEFAULT_PAYMENT_NUMBERS,
    val selectedPlan: SubscriptionPlan? = null,
    val selectedMethod: PaymentMethod = PaymentMethod.BKASH,
    val senderPhone: String = "",
    val transactionId: String = "",
    val senderPhoneError: String? = null,
    val transactionIdError: String? = null,
    val submitError: String? = null,
    val isSubmitting: Boolean = false,
) {
    fun targetMerchantNumber(): String = when (selectedMethod) {
        PaymentMethod.BKASH -> paymentNumbers.bkashNumber.ifBlank { DEFAULT_PAYMENT_NUMBERS.bkashNumber }
        PaymentMethod.NAGAD -> paymentNumbers.nagadNumber.ifBlank { DEFAULT_PAYMENT_NUMBERS.nagadNumber }
        PaymentMethod.ROCKET -> paymentNumbers.rocketNumber.ifBlank {
            paymentNumbers.bkashNumber.ifBlank { DEFAULT_PAYMENT_NUMBERS.bkashNumber }
        }
        PaymentMethod.BANK, PaymentMethod.MANUAL -> paymentNumbers.bkashNumber.ifBlank {
            DEFAULT_PAYMENT_NUMBERS.bkashNumber
        }
    }

    companion object {
        val DEFAULT_PAYMENT_NUMBERS = PaymentNumbers(
            bkashNumber = "01750-974716 (পার্সোনাল / সেন্ড মানি)",
            nagadNumber = "01750-974716 (পার্সোনাল / সেন্ড মানি)",
            rocketNumber = "",
            instructions = "উপরের নম্বরে নির্ধারিত টাকা সেন্ড মানি করে নিচে আপনার প্রেরকের মোবাইল নম্বর ও ট্রানজ্যাকশন আইডি (TrxID) জমা দিন।",
        )
    }
}

/** One-shot UI effects emitted by [PricingViewModel]. */
sealed interface PricingEffect {
    data class ShowSnackbar(val messageBn: String, val isError: Boolean = false) : PricingEffect
    data class CopyToClipboard(val label: String, val text: String) : PricingEffect
}

private data class PricingLocalState(
    val isLoadingPlans: Boolean = true,
    val isRefreshing: Boolean = false,
    val plansError: String? = null,
    val activeSubscription: UserSubscription? = null,
    val pendingSubscription: UserSubscription? = null,
    val paymentNumbers: PaymentNumbers = PricingUiState.DEFAULT_PAYMENT_NUMBERS,
    val selectedPlan: SubscriptionPlan? = null,
    val selectedMethod: PaymentMethod = PaymentMethod.BKASH,
    val senderPhone: String = "",
    val transactionId: String = "",
    val senderPhoneError: String? = null,
    val transactionIdError: String? = null,
    val submitError: String? = null,
    val isSubmitting: Boolean = false,
)

@HiltViewModel
class PricingViewModel @Inject constructor(
    private val subscriptionRepository: SubscriptionRepository,
    private val sessionStore: SessionStore,
    private val networkMonitor: NetworkMonitor,
) : ViewModel() {

    private val _localState = MutableStateFlow(PricingLocalState())

    private val _effects = Channel<PricingEffect>(Channel.BUFFERED)
    val effects: Flow<PricingEffect> = _effects.receiveAsFlow()

    val uiState: StateFlow<PricingUiState> = combine(
        subscriptionRepository.observePlans(),
        subscriptionRepository.observeProAccess(),
        sessionStore.sessionFlow,
        networkMonitor.isOnline,
        _localState,
    ) { plans, proAccess, session, isOnline, local ->
        val activePlans = plans.filter { it.isActive }
        PricingUiState(
            plans = activePlans,
            isLoadingPlans = local.isLoadingPlans && activePlans.isEmpty(),
            isRefreshing = local.isRefreshing,
            plansError = if (activePlans.isEmpty()) local.plansError else null,
            isAuthenticated = session.isAuthenticated,
            isOnline = isOnline,
            proAccessState = proAccess,
            activeSubscription = local.activeSubscription,
            pendingSubscription = local.pendingSubscription,
            subscriptionEndDateFallback = session.subscriptionEndDate,
            paymentNumbers = local.paymentNumbers,
            selectedPlan = local.selectedPlan,
            selectedMethod = local.selectedMethod,
            senderPhone = local.senderPhone,
            transactionId = local.transactionId,
            senderPhoneError = local.senderPhoneError,
            transactionIdError = local.transactionIdError,
            submitError = local.submitError,
            isSubmitting = local.isSubmitting,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000L),
        initialValue = PricingUiState(),
    )

    init {
        viewModelScope.launch {
            refreshPlansInternal(showErrorIfEmpty = true)
        }
        viewModelScope.launch {
            loadPaymentNumbersInternal()
        }
        observeAuthAndOnlineSubscriptionSync()
    }

    fun onRefresh() {
        if (_localState.value.isRefreshing) return
        viewModelScope.launch {
            _localState.update { it.copy(isRefreshing = true, plansError = null) }
            val plansDeferred = async { refreshPlansInternal(showErrorIfEmpty = true) }
            val paymentDeferred = async { loadPaymentNumbersInternal() }
            val mySubDeferred = async {
                if (sessionStore.currentSession().isAuthenticated && networkMonitor.isOnline.value) {
                    refreshMySubscriptionInternal()
                }
            }
            plansDeferred.await()
            paymentDeferred.await()
            mySubDeferred.await()
            _localState.update { it.copy(isRefreshing = false) }
        }
    }

    fun onSelectPlan(plan: SubscriptionPlan) {
        val currentNumbers = _localState.value.paymentNumbers
        _localState.update { state ->
            val sanitizedMethod = if (
                state.selectedMethod == PaymentMethod.ROCKET &&
                currentNumbers.rocketNumber.isBlank()
            ) {
                PaymentMethod.BKASH
            } else {
                state.selectedMethod
            }
            state.copy(
                selectedPlan = plan,
                selectedMethod = sanitizedMethod,
                senderPhoneError = null,
                transactionIdError = null,
                submitError = null,
            )
        }
    }

    fun onDismissCheckoutSheet() {
        if (_localState.value.isSubmitting) return
        _localState.update {
            it.copy(
                selectedPlan = null,
                senderPhoneError = null,
                transactionIdError = null,
                submitError = null,
            )
        }
    }

    fun onSelectPaymentMethod(method: PaymentMethod) {
        if (_localState.value.isSubmitting) return
        _localState.update { it.copy(selectedMethod = method, submitError = null) }
    }

    fun onSenderPhoneChanged(value: String) {
        _localState.update {
            it.copy(
                senderPhone = value,
                senderPhoneError = null,
                submitError = null,
            )
        }
    }

    fun onTransactionIdChanged(value: String) {
        _localState.update {
            it.copy(
                transactionId = value,
                transactionIdError = null,
                submitError = null,
            )
        }
    }

    fun onCopyMerchantNumber() {
        val targetRaw = uiState.value.targetMerchantNumber()
        val normalized = extractCopyableNumber(targetRaw)
        if (normalized.isBlank()) return
        viewModelScope.launch {
            _effects.send(PricingEffect.CopyToClipboard(label = "পেমেন্ট নম্বর", text = normalized))
            _effects.send(PricingEffect.ShowSnackbar(messageBn = "নম্বর কপি করা হয়েছে!", isError = false))
        }
    }

    fun onSubmitManualCheckout() {
        val state = _localState.value
        val plan = state.selectedPlan ?: return
        if (state.isSubmitting) return

        val phoneResult = validateSenderPhone(state.senderPhone)
        val trxResult = validateTransactionId(state.transactionId)

        if (phoneResult.error != null || trxResult.error != null) {
            _localState.update {
                it.copy(
                    senderPhoneError = phoneResult.error,
                    transactionIdError = trxResult.error,
                    submitError = null,
                )
            }
            return
        }

        if (!networkMonitor.isOnline.value) {
            _localState.update {
                it.copy(submitError = "পেমেন্ট জমা দিতে ইন্টারনেট সংযোগ প্রয়োজন।")
            }
            return
        }

        viewModelScope.launch {
            _localState.update { it.copy(isSubmitting = true, submitError = null) }
            when (
                val result = subscriptionRepository.submitManualCheckout(
                    planId = plan.id,
                    method = state.selectedMethod,
                    senderPhone = phoneResult.normalized,
                    transactionId = trxResult.normalized,
                )
            ) {
                is AppResult.Success -> {
                    _localState.update {
                        it.copy(
                            isSubmitting = false,
                            pendingSubscription = result.data,
                            selectedPlan = null,
                            senderPhone = "",
                            transactionId = "",
                            senderPhoneError = null,
                            transactionIdError = null,
                            submitError = null,
                        )
                    }
                    _effects.send(
                        PricingEffect.ShowSnackbar(
                            messageBn = "পেমেন্ট তথ্য সফলভাবে জমা হয়েছে! অ্যাডমিন যাচাইয়ের পর প্ল্যান সক্রিয় হবে।",
                            isError = false,
                        ),
                    )
                }

                is AppResult.Error -> {
                    val message = result.error.toBengaliMessage()
                    _localState.update {
                        it.copy(
                            isSubmitting = false,
                            submitError = message,
                        )
                    }
                    _effects.send(PricingEffect.ShowSnackbar(messageBn = message, isError = true))
                }
            }
        }
    }

    private fun observeAuthAndOnlineSubscriptionSync() {
        viewModelScope.launch {
            combine(
                sessionStore.sessionFlow.map { it.isAuthenticated }.distinctUntilChanged(),
                networkMonitor.isOnline,
            ) { isAuthenticated, isOnline ->
                isAuthenticated to isOnline
            }
                .distinctUntilChanged()
                .collect { (isAuthenticated, isOnline) ->
                    if (!isAuthenticated) {
                        _localState.update {
                            it.copy(activeSubscription = null, pendingSubscription = null)
                        }
                    } else if (isOnline) {
                        refreshMySubscriptionInternal()
                    }
                }
        }
    }

    private suspend fun refreshPlansInternal(showErrorIfEmpty: Boolean) {
        if (!networkMonitor.isOnline.value) {
            _localState.update { it.copy(isLoadingPlans = false) }
            return
        }
        when (val result = subscriptionRepository.refreshPlans()) {
            is AppResult.Success -> {
                _localState.update { it.copy(isLoadingPlans = false, plansError = null) }
            }

            is AppResult.Error -> {
                _localState.update {
                    it.copy(
                        isLoadingPlans = false,
                        plansError = if (showErrorIfEmpty) result.error.toBengaliMessage() else null,
                    )
                }
            }
        }
    }

    private suspend fun loadPaymentNumbersInternal() {
        if (!networkMonitor.isOnline.value) return
        when (val result = subscriptionRepository.getPaymentNumbers()) {
            is AppResult.Success -> {
                val numbers = result.data
                _localState.update {
                    it.copy(
                        paymentNumbers = PaymentNumbers(
                            bkashNumber = numbers.bkashNumber.ifBlank { PricingUiState.DEFAULT_PAYMENT_NUMBERS.bkashNumber },
                            nagadNumber = numbers.nagadNumber.ifBlank { PricingUiState.DEFAULT_PAYMENT_NUMBERS.nagadNumber },
                            rocketNumber = numbers.rocketNumber,
                            instructions = numbers.instructions.ifBlank { PricingUiState.DEFAULT_PAYMENT_NUMBERS.instructions },
                        ),
                    )
                }
            }

            is AppResult.Error -> {
                // Keep default fallback payment numbers silently when remote fetch fails.
            }
        }
    }

    private suspend fun refreshMySubscriptionInternal() {
        when (val result = subscriptionRepository.refreshMySubscription()) {
            is AppResult.Success -> {
                _localState.update {
                    it.copy(
                        activeSubscription = result.data.activeSubscription,
                        pendingSubscription = result.data.pendingSubscription,
                    )
                }
            }

            is AppResult.Error -> {
                // Keep offline cached state silently.
            }
        }
    }

    private fun validateSenderPhone(raw: String): ValidationResult {
        val ascii = BengaliNumberFormatter.bengaliToAsciiDigits(raw.trim())
        val cleaned = ascii.replace(" ", "").replace("-", "")
        if (cleaned.isEmpty()) {
            return ValidationResult(normalized = "", error = "সেন্ডার মোবাইল নম্বর দিন।")
        }
        val validChars = cleaned.all { it.isDigit() || it == '+' }
        val digits = cleaned.filter { it.isDigit() }
        if (!validChars || digits.length < 6) {
            return ValidationResult(
                normalized = cleaned,
                error = "সঠিক মোবাইল নম্বর দিন (কমপক্ষে ৬ অঙ্ক)।",
            )
        }
        if (digits.startsWith("01") && digits.length != 11) {
            return ValidationResult(
                normalized = cleaned,
                error = "সঠিক ১১ অঙ্কের মোবাইল নম্বর দিন।",
            )
        }
        return ValidationResult(normalized = cleaned, error = null)
    }

    private fun validateTransactionId(raw: String): ValidationResult {
        val normalized = BengaliNumberFormatter.bengaliToAsciiDigits(raw.trim()).uppercase()
        if (normalized.isEmpty()) {
            return ValidationResult(normalized = "", error = "ট্রানজ্যাকশন আইডি (TrxID) দিন।")
        }
        if (normalized.length < 4) {
            return ValidationResult(
                normalized = normalized,
                error = "ট্রানজ্যাকশন আইডি কমপক্ষে ৪ অক্ষরের হতে হবে।",
            )
        }
        return ValidationResult(normalized = normalized, error = null)
    }

    private data class ValidationResult(
        val normalized: String,
        val error: String?,
    )
}
