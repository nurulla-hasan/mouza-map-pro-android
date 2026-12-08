package com.mouzamappro.core.offline

import kotlinx.serialization.Serializable

/** Payload signed by the backend (`pro-crypto.ts`) for 72-hour offline Pro access verification. */
@Serializable
data class ProOfflineLeasePayload(
    val version: Int = 1,
    val leaseId: String,
    val userId: String,
    val subscriptionId: String,
    val issuedAt: Long,
    val subscriptionEndDate: Long,
    val leaseExpiresAt: Long,
    val keyId: String,
)

/** Signed offline Pro lease issued by `GET /subscriptions/my-subscription`. */
@Serializable
data class SignedOfflineLease(
    val payload: ProOfflineLeasePayload,
    val signature: String,
)

/** Reboot-resilient monotonic clock anchor persisted encrypted inside [SessionData]. */
@Serializable
data class ClockAnchor(
    val leaseId: String,
    val deviceWallAtIssue: Long,
    val bootSessionUptimeStart: Long,
    val bootSessionEffectiveNow: Long,
    val lastUptime: Long,
    val lastEffectiveNow: Long,
)

/** Verification and expiry state of the locally persisted offline Pro lease. */
sealed interface ProAccessStatus {
    data class Valid(
        val lease: SignedOfflineLease,
        val remainingMs: Long,
    ) : ProAccessStatus

    data class OfflineExpired(val leaseExpiresAt: Long) : ProAccessStatus

    data object ClockTampered : ProAccessStatus

    data object OnlineRevalidationRequired : ProAccessStatus

    data object InvalidSignature : ProAccessStatus

    data object NoLease : ProAccessStatus
}

/** Combined result of evaluating a [SignedOfflineLease] against [ClockAnchor] and device clocks. */
data class LeaseEvaluationResult(
    val status: ProAccessStatus,
    val updatedAnchor: ClockAnchor?,
)
