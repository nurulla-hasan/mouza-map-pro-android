package com.mouzamappro.core.offline

import com.google.common.truth.Truth.assertThat
import com.google.crypto.tink.subtle.Ed25519Sign
import org.junit.Test

class Ed25519LeaseVerifierTest {

    @Test
    fun `canonical serialization matches pro-crypto ts format byte for byte`() {
        val verifier = Ed25519LeaseVerifier("00".repeat(32))
        val payload = samplePayload()

        assertThat(verifier.serializeCanonicalLease(payload)).isEqualTo(
            "MMP_OFFLINE_LEASE_V1|1|lease-101|user-202|sub-303|1770000000000|1775000000000|1770259200000|mmp-ed25519-2026-02",
        )
    }

    @Test
    fun `valid Tink Ed25519 signature verifies cleanly`() {
        val keyPair = Ed25519Sign.KeyPair.newKeyPair()
        val verifier = Ed25519LeaseVerifier(keyPair.publicKey.toHex())
        val payload = samplePayload()
        val lease = signPayload(keyPair, payload, verifier)

        assertThat(verifier.verify(lease)).isTrue()
    }

    @Test
    fun `tampered payload field fails verification`() {
        val keyPair = Ed25519Sign.KeyPair.newKeyPair()
        val verifier = Ed25519LeaseVerifier(keyPair.publicKey.toHex())
        val payload = samplePayload()
        val lease = signPayload(keyPair, payload, verifier)

        val tamperedLease = lease.copy(
            payload = payload.copy(leaseExpiresAt = payload.leaseExpiresAt + 1_000L),
        )
        assertThat(verifier.verify(tamperedLease)).isFalse()
    }

    @Test
    fun `wrong keyId or unsupported version fails closed`() {
        val keyPair = Ed25519Sign.KeyPair.newKeyPair()
        val verifier = Ed25519LeaseVerifier(keyPair.publicKey.toHex())

        val wrongKeyIdLease = signPayload(
            keyPair,
            samplePayload(keyId = "legacy-key-id"),
            verifier,
        )
        assertThat(verifier.verify(wrongKeyIdLease)).isFalse()

        val wrongVersionLease = signPayload(
            keyPair,
            samplePayload(version = 2),
            verifier,
        )
        assertThat(verifier.verify(wrongVersionLease)).isFalse()
    }

    @Test
    fun `malformed or blank hex public key or signature fails closed without throwing`() {
        val keyPair = Ed25519Sign.KeyPair.newKeyPair()
        val validVerifier = Ed25519LeaseVerifier(keyPair.publicKey.toHex())
        val validLease = signPayload(keyPair, samplePayload(), validVerifier)

        assertThat(Ed25519LeaseVerifier("").verify(validLease)).isFalse()
        assertThat(Ed25519LeaseVerifier("not-hex!").verify(validLease)).isFalse()
        assertThat(Ed25519LeaseVerifier("ab".repeat(16)).verify(validLease)).isFalse()

        assertThat(validVerifier.verify(validLease.copy(signature = ""))).isFalse()
        assertThat(validVerifier.verify(validLease.copy(signature = "zz".repeat(64)))).isFalse()
        assertThat(validVerifier.verify(validLease.copy(signature = "aa".repeat(32)))).isFalse()
    }

    private fun samplePayload(
        version: Int = 1,
        keyId: String = Ed25519LeaseVerifier.ACTIVE_LEASE_KEY_ID,
    ) = ProOfflineLeasePayload(
        version = version,
        leaseId = "lease-101",
        userId = "user-202",
        subscriptionId = "sub-303",
        issuedAt = 1_770_000_000_000L,
        subscriptionEndDate = 1_775_000_000_000L,
        leaseExpiresAt = 1_770_259_200_000L,
        keyId = keyId,
    )

    private fun signPayload(
        keyPair: Ed25519Sign.KeyPair,
        payload: ProOfflineLeasePayload,
        verifier: Ed25519LeaseVerifier,
    ): SignedOfflineLease {
        val signer = Ed25519Sign(keyPair.privateKey)
        val canonical = verifier.serializeCanonicalLease(payload).toByteArray(Charsets.UTF_8)
        val signatureHex = signer.sign(canonical).toHex()
        return SignedOfflineLease(payload = payload, signature = signatureHex)
    }

    private fun ByteArray.toHex(): String = joinToString(separator = "") { "%02x".format(it) }
}
