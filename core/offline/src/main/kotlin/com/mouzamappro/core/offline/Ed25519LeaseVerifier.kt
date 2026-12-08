package com.mouzamappro.core.offline

import com.google.crypto.tink.subtle.Ed25519Verify
import java.security.GeneralSecurityException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Verifies Ed25519 offline Pro leases against the canonical payload string defined in
 * `new/backend/src/modules/subscription/pro-crypto.ts`.
 * Fails closed (`false`) on any malformed key, signature, version, keyId, or cryptographic error.
 */
@Singleton
class Ed25519LeaseVerifier @Inject constructor(
    @ProOfflinePublicKey private val publicKeyHex: String,
) {

    fun serializeCanonicalLease(payload: ProOfflineLeasePayload): String =
        "$CANONICAL_PREFIX|${payload.version}|${payload.leaseId}|${payload.userId}|" +
            "${payload.subscriptionId}|${payload.issuedAt}|${payload.subscriptionEndDate}|" +
            "${payload.leaseExpiresAt}|${payload.keyId}"

    @Suppress("TooGenericExceptionCaught")
    fun verify(lease: SignedOfflineLease): Boolean {
        val payload = lease.payload
        if (payload.version != SUPPORTED_VERSION || payload.keyId != ACTIVE_LEASE_KEY_ID) {
            return false
        }

        val publicKeyBytes = decodeHexExact(publicKeyHex, EXPECTED_PUBLIC_KEY_BYTES) ?: return false
        val signatureBytes = decodeHexExact(lease.signature, EXPECTED_SIGNATURE_BYTES) ?: return false

        return try {
            val canonicalBytes = serializeCanonicalLease(payload).toByteArray(Charsets.UTF_8)
            Ed25519Verify(publicKeyBytes).verify(signatureBytes, canonicalBytes)
            true
        } catch (_: GeneralSecurityException) {
            false
        } catch (_: IllegalArgumentException) {
            false
        } catch (_: Exception) {
            false
        }
    }

    private fun decodeHexExact(rawHex: String, expectedByteLength: Int): ByteArray? {
        val trimmed = rawHex.trim()
        val expectedCharLength = expectedByteLength * 2
        if (trimmed.length != expectedCharLength) {
            return null
        }
        val out = ByteArray(expectedByteLength)
        for (i in 0 until expectedByteLength) {
            val hi = Character.digit(trimmed[i * 2], 16)
            val lo = Character.digit(trimmed[i * 2 + 1], 16)
            if (hi < 0 || lo < 0) {
                return null
            }
            out[i] = ((hi shl 4) or lo).toByte()
        }
        return out
    }

    companion object {
        const val ACTIVE_LEASE_KEY_ID = "mmp-ed25519-2026-02"
        const val SUPPORTED_VERSION = 1
        const val CANONICAL_PREFIX = "MMP_OFFLINE_LEASE_V1"
        private const val EXPECTED_PUBLIC_KEY_BYTES = 32
        private const val EXPECTED_SIGNATURE_BYTES = 64
    }
}
