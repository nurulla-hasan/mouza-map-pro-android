package com.mouzamappro.feature.auth.data

import java.security.MessageDigest
import java.security.SecureRandom

data class GooglePkceChallenge(
    val codeVerifier: String,
    val codeChallenge: String,
)

/**
 * Pure Kotlin PKCE generator & URL builder matching `new/backend/src/modules/auth/auth.controller.ts`
 * (`MOBILE_CODE_CHALLENGE_REGEX = /^[a-f0-9]{64}$/` and `mobileGoogleExchangeSchema` 32..256 char verifier).
 */
object GooglePkceHelper {

    const val DEFAULT_VERIFIER_LENGTH = 64
    private const val MIN_VERIFIER_LENGTH = 32
    private const val MAX_VERIFIER_LENGTH = 256

    private const val VERIFIER_ALPHABET =
        "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_"

    private val CODE_CHALLENGE_REGEX = Regex("^[a-f0-9]{64}$")

    fun generateCodeVerifier(
        length: Int = DEFAULT_VERIFIER_LENGTH,
        random: SecureRandom = SecureRandom(),
    ): String {
        require(length in MIN_VERIFIER_LENGTH..MAX_VERIFIER_LENGTH) {
            "codeVerifier length must be between $MIN_VERIFIER_LENGTH and $MAX_VERIFIER_LENGTH"
        }
        return buildString(length) {
            repeat(length) {
                append(VERIFIER_ALPHABET[random.nextInt(VERIFIER_ALPHABET.length)])
            }
        }
    }

    fun sha256HexLowercase(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(input.toByteArray(Charsets.UTF_8))
        val hex = StringBuilder(digest.size * 2)
        for (byte in digest) {
            val unsigned = byte.toInt() and 0xFF
            if (unsigned < 0x10) {
                hex.append('0')
            }
            hex.append(unsigned.toString(16))
        }
        return hex.toString()
    }

    fun generatePkceChallenge(random: SecureRandom = SecureRandom()): GooglePkceChallenge {
        val verifier = generateCodeVerifier(DEFAULT_VERIFIER_LENGTH, random)
        val challenge = sha256HexLowercase(verifier)
        return GooglePkceChallenge(
            codeVerifier = verifier,
            codeChallenge = challenge,
        )
    }

    fun buildGoogleAuthUrl(apiBaseUrl: String, codeChallenge: String): String {
        val normalizedChallenge = codeChallenge.trim().lowercase()
        require(CODE_CHALLENGE_REGEX.matches(normalizedChallenge)) {
            "codeChallenge must be a 64-character lowercase hexadecimal SHA-256 digest"
        }

        val normalizedBase = normalizeBaseUrl(apiBaseUrl)
        return "$normalizedBase/auth/google?client=mobile&codeChallenge=$normalizedChallenge"
    }

    private fun normalizeBaseUrl(rawBaseUrl: String): String {
        val trimmed = rawBaseUrl.trim()
        require(trimmed.isNotEmpty()) { "apiBaseUrl must not be blank" }

        val schemeSplitIndex = trimmed.indexOf("://")
        val cleaned = if (schemeSplitIndex >= 0) {
            val schemeAndPrefix = trimmed.substring(0, schemeSplitIndex + 3)
            val rest = trimmed.substring(schemeSplitIndex + 3)
                .replace(Regex("/+"), "/")
                .trimEnd('/')
            "$schemeAndPrefix$rest"
        } else {
            trimmed.replace(Regex("/+"), "/").trimEnd('/')
        }

        return if (cleaned.endsWith("/api/v1")) {
            cleaned
        } else {
            "$cleaned/api/v1"
        }
    }
}
