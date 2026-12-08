package com.mouzamappro.core.offline

import javax.inject.Inject
import javax.inject.Singleton

/**
 * Evaluates a signed offline Pro lease using an Ed25519 signature check and a reboot-resilient
 * monotonic clock anchor backed by [SystemClockProvider].
 */
@Singleton
class OfflineLeaseEvaluator @Inject constructor(
    private val verifier: Ed25519LeaseVerifier,
    private val clockProvider: SystemClockProvider,
) {

    fun createInitialAnchor(lease: SignedOfflineLease): ClockAnchor {
        val wallMs = clockProvider.wallTimeMs()
        val uptimeMs = clockProvider.elapsedRealtimeMs()
        val effectiveNow = maxOf(wallMs, lease.payload.issuedAt)
        return ClockAnchor(
            leaseId = lease.payload.leaseId,
            deviceWallAtIssue = wallMs,
            bootSessionUptimeStart = uptimeMs,
            bootSessionEffectiveNow = effectiveNow,
            lastUptime = uptimeMs,
            lastEffectiveNow = effectiveNow,
        )
    }

    fun evaluate(
        signedLease: SignedOfflineLease?,
        currentUserId: String?,
        existingAnchor: ClockAnchor?,
    ): LeaseEvaluationResult {
        if (signedLease == null) {
            return LeaseEvaluationResult(status = ProAccessStatus.NoLease, updatedAnchor = null)
        }

        val payload = signedLease.payload
        if (currentUserId.isNullOrBlank() || payload.userId != currentUserId) {
            return LeaseEvaluationResult(
                status = ProAccessStatus.InvalidSignature,
                updatedAnchor = existingAnchor,
            )
        }

        if (!verifier.verify(signedLease)) {
            return LeaseEvaluationResult(
                status = ProAccessStatus.InvalidSignature,
                updatedAnchor = existingAnchor,
            )
        }

        val wallMs = clockProvider.wallTimeMs()
        val uptimeMs = clockProvider.elapsedRealtimeMs()

        val baseAnchor = when {
            existingAnchor == null || existingAnchor.leaseId != payload.leaseId -> {
                val effectiveStart = maxOf(wallMs, payload.issuedAt)
                ClockAnchor(
                    leaseId = payload.leaseId,
                    deviceWallAtIssue = wallMs,
                    bootSessionUptimeStart = uptimeMs,
                    bootSessionEffectiveNow = effectiveStart,
                    lastUptime = uptimeMs,
                    lastEffectiveNow = effectiveStart,
                )
            }

            uptimeMs + CLOCK_TOLERANCE_MS < existingAnchor.lastUptime -> {
                // Device reboot reset elapsedRealtime(); preserve monotonic effectiveNow across boots.
                existingAnchor.copy(
                    bootSessionUptimeStart = uptimeMs,
                    bootSessionEffectiveNow = maxOf(existingAnchor.lastEffectiveNow, wallMs),
                )
            }

            else -> existingAnchor
        }

        if (wallMs + CLOCK_TOLERANCE_MS < payload.issuedAt ||
            wallMs + CLOCK_TOLERANCE_MS < baseAnchor.lastEffectiveNow
        ) {
            return LeaseEvaluationResult(
                status = ProAccessStatus.ClockTampered,
                updatedAnchor = existingAnchor,
            )
        }

        val elapsedSinceBootAnchor = maxOf(0L, uptimeMs - baseAnchor.bootSessionUptimeStart)
        val effectiveNow = maxOf(
            baseAnchor.lastEffectiveNow,
            baseAnchor.bootSessionEffectiveNow + elapsedSinceBootAnchor,
            wallMs,
        )
        val updatedAnchor = baseAnchor.copy(
            lastUptime = uptimeMs,
            lastEffectiveNow = effectiveNow,
        )

        val status = when {
            effectiveNow >= payload.subscriptionEndDate -> ProAccessStatus.OnlineRevalidationRequired
            effectiveNow >= payload.leaseExpiresAt -> ProAccessStatus.OfflineExpired(
                leaseExpiresAt = payload.leaseExpiresAt,
            )
            else -> ProAccessStatus.Valid(
                lease = signedLease,
                remainingMs = payload.leaseExpiresAt - effectiveNow,
            )
        }

        return LeaseEvaluationResult(
            status = status,
            updatedAnchor = updatedAnchor,
        )
    }

    companion object {
        const val CLOCK_TOLERANCE_MS: Long = 15L * 60L * 1000L
    }
}
