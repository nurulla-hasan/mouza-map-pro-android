package com.mouzamappro.core.offline

import com.google.common.truth.Truth.assertThat
import com.google.crypto.tink.subtle.Ed25519Sign
import org.junit.Test

class OfflineLeaseEvaluatorTest {

    private val keyPair = Ed25519Sign.KeyPair.newKeyPair()
    private val verifier = Ed25519LeaseVerifier(keyPair.publicKey.toHex())
    private val issuedAt = 1_770_000_000_000L
    private val seventyTwoHoursMs = 72L * 60L * 60L * 1000L

    @Test
    fun `null lease returns NoLease`() {
        val clock = FakeClockProvider(wallMs = issuedAt, uptimeMs = 10_000L)
        val evaluator = OfflineLeaseEvaluator(verifier, clock)

        val result = evaluator.evaluate(signedLease = null, currentUserId = "user-1", existingAnchor = null)
        assertThat(result.status).isEqualTo(ProAccessStatus.NoLease)
        assertThat(result.updatedAnchor).isNull()
    }

    @Test
    fun `valid 72h lease evaluates as Valid with accurate remaining time`() {
        val clock = FakeClockProvider(wallMs = issuedAt + 10_000L, uptimeMs = 50_000L)
        val evaluator = OfflineLeaseEvaluator(verifier, clock)
        val lease = createSignedLease(
            userId = "user-1",
            subscriptionEndDate = issuedAt + 30L * 24L * 3_600_000L,
            leaseExpiresAt = issuedAt + seventyTwoHoursMs,
        )

        val initial = evaluator.evaluate(lease, currentUserId = "user-1", existingAnchor = null)
        assertThat(initial.status).isInstanceOf(ProAccessStatus.Valid::class.java)
        val validInitial = initial.status as ProAccessStatus.Valid
        assertThat(validInitial.remainingMs).isEqualTo(seventyTwoHoursMs - 10_000L)

        // Advance uptime by 2 hours while wall time advances slightly less
        clock.uptimeMs += 2L * 3_600_000L
        clock.wallMs += 2L * 3_600_000L
        val next = evaluator.evaluate(lease, currentUserId = "user-1", existingAnchor = initial.updatedAnchor)
        assertThat(next.status).isInstanceOf(ProAccessStatus.Valid::class.java)
        assertThat((next.status as ProAccessStatus.Valid).remainingMs)
            .isEqualTo(seventyTwoHoursMs - 10_000L - 2L * 3_600_000L)
    }

    @Test
    fun `device reboot resets elapsedRealtime without false ClockTampered`() {
        val clock = FakeClockProvider(wallMs = issuedAt + 60_000L, uptimeMs = 10_000_000L)
        val evaluator = OfflineLeaseEvaluator(verifier, clock)
        val lease = createSignedLease(
            userId = "user-1",
            subscriptionEndDate = issuedAt + 30L * 24L * 3_600_000L,
            leaseExpiresAt = issuedAt + seventyTwoHoursMs,
        )

        val beforeReboot = evaluator.evaluate(lease, currentUserId = "user-1", existingAnchor = null)
        assertThat(beforeReboot.status).isInstanceOf(ProAccessStatus.Valid::class.java)

        // Simulated reboot: elapsedRealtime drops from 10_000_000L to 5_000L while wall clock moved forward 10 minutes
        clock.uptimeMs = 5_000L
        clock.wallMs += 10L * 60L * 1000L

        val afterReboot = evaluator.evaluate(lease, currentUserId = "user-1", existingAnchor = beforeReboot.updatedAnchor)
        assertThat(afterReboot.status).isInstanceOf(ProAccessStatus.Valid::class.java)
        assertThat(afterReboot.updatedAnchor?.bootSessionUptimeStart).isEqualTo(5_000L)
        assertThat(afterReboot.updatedAnchor?.lastEffectiveNow).isEqualTo(clock.wallMs)
    }

    @Test
    fun `backward wall clock beyond 15m tolerance triggers ClockTampered`() {
        val clock = FakeClockProvider(wallMs = issuedAt + 3_600_000L, uptimeMs = 100_000L)
        val evaluator = OfflineLeaseEvaluator(verifier, clock)
        val lease = createSignedLease(
            userId = "user-1",
            subscriptionEndDate = issuedAt + 30L * 24L * 3_600_000L,
            leaseExpiresAt = issuedAt + seventyTwoHoursMs,
        )

        val initial = evaluator.evaluate(lease, currentUserId = "user-1", existingAnchor = null)
        assertThat(initial.status).isInstanceOf(ProAccessStatus.Valid::class.java)

        // Minor 5-minute backward NTP adjustment remains valid
        clock.wallMs -= 5L * 60L * 1000L
        val minorDrift = evaluator.evaluate(lease, currentUserId = "user-1", existingAnchor = initial.updatedAnchor)
        assertThat(minorDrift.status).isInstanceOf(ProAccessStatus.Valid::class.java)

        // Rollback > 15m from lastEffectiveNow -> ClockTampered
        clock.wallMs = initial.updatedAnchor!!.lastEffectiveNow - (OfflineLeaseEvaluator.CLOCK_TOLERANCE_MS + 1_000L)
        val tampered = evaluator.evaluate(lease, currentUserId = "user-1", existingAnchor = minorDrift.updatedAnchor)
        assertThat(tampered.status).isEqualTo(ProAccessStatus.ClockTampered)
    }

    @Test
    fun `72h lease expiry returns OfflineExpired`() {
        val clock = FakeClockProvider(wallMs = issuedAt, uptimeMs = 1_000L)
        val evaluator = OfflineLeaseEvaluator(verifier, clock)
        val leaseExpiresAt = issuedAt + seventyTwoHoursMs
        val lease = createSignedLease(
            userId = "user-1",
            subscriptionEndDate = issuedAt + 30L * 24L * 3_600_000L,
            leaseExpiresAt = leaseExpiresAt,
        )

        val initial = evaluator.evaluate(lease, currentUserId = "user-1", existingAnchor = null)
        assertThat(initial.status).isInstanceOf(ProAccessStatus.Valid::class.java)

        clock.wallMs = leaseExpiresAt
        clock.uptimeMs += seventyTwoHoursMs
        val expired = evaluator.evaluate(lease, currentUserId = "user-1", existingAnchor = initial.updatedAnchor)
        assertThat(expired.status).isEqualTo(ProAccessStatus.OfflineExpired(leaseExpiresAt))
    }

    @Test
    fun `subscription end clamp returns OnlineRevalidationRequired`() {
        val clock = FakeClockProvider(wallMs = issuedAt, uptimeMs = 1_000L)
        val evaluator = OfflineLeaseEvaluator(verifier, clock)
        val subEnd = issuedAt + 6L * 3_600_000L
        val lease = createSignedLease(
            userId = "user-1",
            subscriptionEndDate = subEnd,
            leaseExpiresAt = subEnd,
        )

        val initial = evaluator.evaluate(lease, currentUserId = "user-1", existingAnchor = null)
        assertThat(initial.status).isInstanceOf(ProAccessStatus.Valid::class.java)

        clock.wallMs = subEnd + 1_000L
        val ended = evaluator.evaluate(lease, currentUserId = "user-1", existingAnchor = initial.updatedAnchor)
        assertThat(ended.status).isEqualTo(ProAccessStatus.OnlineRevalidationRequired)
    }

    @Test
    fun `wrong userId returns InvalidSignature`() {
        val clock = FakeClockProvider(wallMs = issuedAt, uptimeMs = 1_000L)
        val evaluator = OfflineLeaseEvaluator(verifier, clock)
        val lease = createSignedLease(
            userId = "user-1",
            subscriptionEndDate = issuedAt + 30L * 24L * 3_600_000L,
            leaseExpiresAt = issuedAt + seventyTwoHoursMs,
        )

        val wrongUser = evaluator.evaluate(lease, currentUserId = "other-user", existingAnchor = null)
        assertThat(wrongUser.status).isEqualTo(ProAccessStatus.InvalidSignature)

        val blankUser = evaluator.evaluate(lease, currentUserId = "", existingAnchor = null)
        assertThat(blankUser.status).isEqualTo(ProAccessStatus.InvalidSignature)
    }

    private fun createSignedLease(
        userId: String,
        subscriptionEndDate: Long,
        leaseExpiresAt: Long,
    ): SignedOfflineLease {
        val payload = ProOfflineLeasePayload(
            version = 1,
            leaseId = "lease-1",
            userId = userId,
            subscriptionId = "sub-1",
            issuedAt = issuedAt,
            subscriptionEndDate = subscriptionEndDate,
            leaseExpiresAt = leaseExpiresAt,
            keyId = Ed25519LeaseVerifier.ACTIVE_LEASE_KEY_ID,
        )
        val signer = Ed25519Sign(keyPair.privateKey)
        val canonical = verifier.serializeCanonicalLease(payload).toByteArray(Charsets.UTF_8)
        return SignedOfflineLease(
            payload = payload,
            signature = signer.sign(canonical).toHex(),
        )
    }

    private class FakeClockProvider(
        var wallMs: Long,
        var uptimeMs: Long,
    ) : SystemClockProvider {
        override fun wallTimeMs(): Long = wallMs
        override fun elapsedRealtimeMs(): Long = uptimeMs
    }

    private fun ByteArray.toHex(): String = joinToString(separator = "") { "%02x".format(it) }
}
