package com.mouzamappro.feature.subscription.data

import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.database.dao.CachedPlanDao
import com.mouzamappro.core.database.entity.CachedPlanEntity
import com.mouzamappro.core.offline.ClockAnchor
import com.mouzamappro.core.offline.Ed25519LeaseVerifier
import com.mouzamappro.core.offline.NetworkMonitor
import com.mouzamappro.core.offline.OfflineLeaseEvaluator
import com.mouzamappro.core.offline.ProAccessStatus
import com.mouzamappro.core.offline.SessionData
import com.mouzamappro.core.offline.SessionStore
import com.mouzamappro.core.offline.SignedOfflineLease
import com.mouzamappro.core.offline.SystemClockProvider
import com.mouzamappro.feature.subscription.domain.BillingCycle
import com.mouzamappro.feature.subscription.domain.MySubscriptionState
import com.mouzamappro.feature.subscription.domain.PaymentMethod
import com.mouzamappro.feature.subscription.domain.PaymentNumbers
import com.mouzamappro.feature.subscription.domain.ProAccessState
import com.mouzamappro.feature.subscription.domain.SubscriptionPlan
import com.mouzamappro.feature.subscription.domain.SubscriptionRepository
import com.mouzamappro.feature.subscription.domain.SubscriptionStatus
import com.mouzamappro.feature.subscription.domain.UserSubscription
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SubscriptionRepositoryImpl @Inject constructor(
    private val remoteDataSource: SubscriptionRemoteDataSource,
    private val cachedPlanDao: CachedPlanDao,
    private val sessionStore: SessionStore,
    private val networkMonitor: NetworkMonitor,
    private val leaseVerifier: Ed25519LeaseVerifier,
    private val leaseEvaluator: OfflineLeaseEvaluator,
    private val clockProvider: SystemClockProvider,
    private val json: Json,
) : SubscriptionRepository {

    override fun observePlans(): Flow<List<SubscriptionPlan>> =
        cachedPlanDao.observeActivePlans()
            .map { entities ->
                entities
                    .map { it.toDomain() }
                    .sortedWith(PLAN_DISPLAY_COMPARATOR)
            }

    override suspend fun refreshPlans(): AppResult<List<SubscriptionPlan>> =
        when (val result = remoteDataSource.getPlans()) {
            is AppResult.Success -> {
                val nowMs = clockProvider.wallTimeMs()
                val entities = result.data
                    .filter { it.isActive }
                    .map { it.toEntity(cachedAt = nowMs) }
                cachedPlanDao.clearAll()
                if (entities.isNotEmpty()) {
                    cachedPlanDao.upsertAll(entities)
                }
                val plans = result.data
                    .filter { it.isActive }
                    .map { it.toDomain() }
                    .sortedWith(PLAN_DISPLAY_COMPARATOR)
                AppResult.Success(plans)
            }

            is AppResult.Error -> result
        }

    override suspend fun getPaymentNumbers(): AppResult<PaymentNumbers> =
        when (val result = remoteDataSource.getPaymentNumbers()) {
            is AppResult.Success -> AppResult.Success(
                PaymentNumbers(
                    bkashNumber = result.data.bkashNumber.trim(),
                    nagadNumber = result.data.nagadNumber.trim(),
                    rocketNumber = result.data.rocketNumber.trim(),
                    instructions = result.data.instructions.trim(),
                ),
            )

            is AppResult.Error -> result
        }

    override suspend fun submitManualCheckout(
        planId: String,
        method: PaymentMethod,
        senderPhone: String,
        transactionId: String,
    ): AppResult<UserSubscription> {
        val request = ManualCheckoutRequestDto(
            planId = planId.trim(),
            paymentMethod = method.apiValue,
            senderPhone = senderPhone.trim(),
            transactionId = transactionId.trim(),
        )
        return when (val result = remoteDataSource.submitManualCheckout(request)) {
            is AppResult.Success -> AppResult.Success(result.data.toDomain())
            is AppResult.Error -> result
        }
    }

    override suspend fun refreshMySubscription(): AppResult<MySubscriptionState> =
        when (val result = remoteDataSource.getMySubscription()) {
            is AppResult.Success -> {
                val dto = result.data
                val session = sessionStore.currentSession()
                val activeSub = dto.activeSubscription?.toDomain()
                val pendingSub = dto.pendingSubscription?.toDomain()
                val isSubscribed = dto.isSubscribed && activeSub != null

                val updatedSession = session.copy(
                    isSubscribed = isSubscribed,
                    subscriptionEndDate = activeSub?.endDate,
                )
                sessionStore.saveSession(updatedSession)

                val coreLease = dto.signedOfflineLease?.toCoreModel()
                if (isSubscribed && coreLease != null &&
                    !session.userId.isNullOrBlank() &&
                    coreLease.payload.userId == session.userId &&
                    leaseVerifier.verify(coreLease)
                ) {
                    val anchor = leaseEvaluator.createInitialAnchor(coreLease)
                    sessionStore.saveOfflineLease(
                        leaseJson = json.encodeToString(coreLease),
                        anchorJson = json.encodeToString(anchor),
                        expiresAtEpochMs = coreLease.payload.leaseExpiresAt,
                    )
                } else if (!isSubscribed) {
                    sessionStore.clearOfflineLease()
                }

                AppResult.Success(
                    MySubscriptionState(
                        activeSubscription = activeSub,
                        pendingSubscription = pendingSub,
                        isSubscribed = isSubscribed,
                    ),
                )
            }

            is AppResult.Error -> result
        }

    override suspend fun evaluateOfflineProAccess(forceTouchAnchor: Boolean): ProAccessState {
        val session = sessionStore.currentSession()
        val isOnline = networkMonitor.isOnline.value
        val evaluated = evaluateSessionProAccess(session = session, isOnline = isOnline)
        if (forceTouchAnchor && evaluated.updatedAnchor != null && evaluated.updatedAnchor != evaluated.existingAnchor) {
            sessionStore.updateClockAnchor(json.encodeToString(evaluated.updatedAnchor))
        }
        return evaluated.state
    }

    override fun observeProAccess(): Flow<ProAccessState> =
        combine(
            sessionStore.sessionFlow,
            networkMonitor.isOnline,
        ) { session, isOnline ->
            evaluateSessionProAccess(session = session, isOnline = isOnline).state
        }.distinctUntilChanged()

    private fun evaluateSessionProAccess(
        session: SessionData,
        isOnline: Boolean,
    ): EvaluatedProAccess {
        if (!session.isAuthenticated) {
            return EvaluatedProAccess(
                state = ProAccessState(
                    isPro = false,
                    status = ProAccessStatus.NoLease,
                    remainingOfflineHours = null,
                ),
                existingAnchor = null,
                updatedAnchor = null,
            )
        }

        val leaseJson = session.signedOfflineLeaseJson
        val signedLease = if (leaseJson.isNullOrBlank()) {
            null
        } else {
            decodeOrNull<SignedOfflineLease>(leaseJson)
                ?: return EvaluatedProAccess(
                    state = ProAccessState(
                        isPro = false,
                        status = ProAccessStatus.InvalidSignature,
                        remainingOfflineHours = null,
                    ),
                    existingAnchor = null,
                    updatedAnchor = null,
                )
        }

        val existingAnchor = session.clockAnchorJson
            ?.takeIf { it.isNotBlank() }
            ?.let { decodeOrNull<ClockAnchor>(it) }

        val eval = leaseEvaluator.evaluate(
            signedLease = signedLease,
            currentUserId = session.userId,
            existingAnchor = existingAnchor,
        )

        val isPro = when (eval.status) {
            is ProAccessStatus.Valid -> true
            ProAccessStatus.ClockTampered,
            ProAccessStatus.InvalidSignature,
            -> false

            ProAccessStatus.NoLease,
            is ProAccessStatus.OfflineExpired,
            ProAccessStatus.OnlineRevalidationRequired,
            -> isOnline && session.isSubscribed
        }

        val remainingHours = (eval.status as? ProAccessStatus.Valid)
            ?.let { valid ->
                if (valid.remainingMs <= 0L) {
                    0
                } else {
                    ((valid.remainingMs + MILLIS_PER_HOUR - 1L) / MILLIS_PER_HOUR).toInt()
                }
            }

        return EvaluatedProAccess(
            state = ProAccessState(
                isPro = isPro,
                status = eval.status,
                remainingOfflineHours = remainingHours,
            ),
            existingAnchor = existingAnchor,
            updatedAnchor = eval.updatedAnchor,
        )
    }

    private inline fun <reified T> decodeOrNull(rawJson: String): T? =
        try {
            json.decodeFromString<T>(rawJson)
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: SerializationException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        }

    private fun PlanDto.toEntity(cachedAt: Long): CachedPlanEntity {
        val metadataJson = json.encodeToString(
            CachedPlanMetadataPayload(
                originalPrice = originalPrice,
                discountBadge = discountBadge,
                billingCycle = billingCycle,
                sortOrder = sortOrder,
                tools = tools,
                features = features,
            ),
        )
        return CachedPlanEntity(
            id = id,
            name = name,
            slug = code,
            description = description,
            priceBdt = price,
            durationDays = durationDays,
            featuresJson = metadataJson,
            isPopular = isPopular,
            isActive = isActive,
            cachedAt = cachedAt,
        )
    }

    private fun CachedPlanEntity.toDomain(): SubscriptionPlan {
        val metadata = decodePlanMetadata(featuresJson)
        return SubscriptionPlan(
            id = id,
            name = name,
            code = slug,
            description = description,
            priceBdt = priceBdt,
            originalPriceBdt = metadata.originalPrice,
            discountBadge = metadata.discountBadge,
            durationDays = durationDays,
            billingCycle = BillingCycle.fromApi(metadata.billingCycle),
            isPopular = isPopular,
            isActive = isActive,
            sortOrder = metadata.sortOrder,
            tools = metadata.tools,
            features = metadata.features,
        )
    }

    private fun decodePlanMetadata(rawJson: String): CachedPlanMetadataPayload {
        if (rawJson.isBlank()) {
            return CachedPlanMetadataPayload()
        }
        return decodeOrNull<CachedPlanMetadataPayload>(rawJson)
            ?: decodeOrNull<List<String>>(rawJson)?.let { bareFeatures ->
                CachedPlanMetadataPayload(features = bareFeatures)
            }
            ?: CachedPlanMetadataPayload()
    }

    private fun PlanDto.toDomain(): SubscriptionPlan =
        SubscriptionPlan(
            id = id,
            name = name,
            code = code,
            description = description,
            priceBdt = price,
            originalPriceBdt = originalPrice,
            discountBadge = discountBadge,
            durationDays = durationDays,
            billingCycle = BillingCycle.fromApi(billingCycle),
            isPopular = isPopular,
            isActive = isActive,
            sortOrder = sortOrder,
            tools = tools,
            features = features,
        )

    private fun SubscriptionDto.toDomain(): UserSubscription =
        UserSubscription(
            id = id,
            userId = userId,
            planId = planId,
            status = SubscriptionStatus.fromApi(status),
            startDate = startDate,
            endDate = endDate,
            paymentMethod = PaymentMethod.fromApi(paymentMethod),
            transactionId = transactionId,
            senderPhone = senderPhone,
            amountPaid = amountPaid,
            adminNote = adminNote,
            createdAt = createdAt,
            plan = plan?.toDomain(),
        )

    private data class EvaluatedProAccess(
        val state: ProAccessState,
        val existingAnchor: ClockAnchor?,
        val updatedAnchor: ClockAnchor?,
    )

    private companion object {
        const val MILLIS_PER_HOUR = 3_600_000L
        val PLAN_DISPLAY_COMPARATOR = compareBy<SubscriptionPlan>(
            { it.sortOrder },
            { it.priceBdt },
        )
    }
}
