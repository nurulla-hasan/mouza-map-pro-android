package com.mouzamappro.feature.auth.data

import com.google.common.truth.Truth.assertThat
import org.junit.Assert.fail
import org.junit.Test

class GooglePkceHelperTest {

    @Test
    fun `generateCodeVerifier returns 64-char URL-safe string within 32 to 256 chars`() {
        val first = GooglePkceHelper.generateCodeVerifier()
        val second = GooglePkceHelper.generateCodeVerifier()

        assertThat(first.length).isEqualTo(GooglePkceHelper.DEFAULT_VERIFIER_LENGTH)
        assertThat(first.length).isAtLeast(32)
        assertThat(first.length).isAtMost(256)
        assertThat(first).matches("^[A-Za-z0-9\\-_]{32,256}$")
        assertThat(first).isNotEqualTo(second)
    }

    @Test
    fun `sha256HexLowercase matches known NIST SHA-256 test vector`() {
        val digest = GooglePkceHelper.sha256HexLowercase("abc")

        assertThat(digest).isEqualTo(
            "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
        )
    }

    @Test
    fun `generatePkceChallenge produces matching lowercase 64-hex SHA-256 challenge`() {
        val pkce = GooglePkceHelper.generatePkceChallenge()

        assertThat(pkce.codeVerifier.length).isIn(32..256)
        assertThat(pkce.codeChallenge).matches("^[a-f0-9]{64}$")
        assertThat(pkce.codeChallenge).isEqualTo(
            GooglePkceHelper.sha256HexLowercase(pkce.codeVerifier),
        )
    }

    @Test
    fun `buildGoogleAuthUrl normalizes base URL with or without trailing slashes and api prefix`() {
        val challenge = GooglePkceHelper.sha256HexLowercase("verifier-sample-12345678901234567890")
        val expected = "https://api.mouzamappro.com/api/v1/auth/google?client=mobile&codeChallenge=$challenge"

        assertThat(
            GooglePkceHelper.buildGoogleAuthUrl("https://api.mouzamappro.com/api/v1", challenge),
        ).isEqualTo(expected)
        assertThat(
            GooglePkceHelper.buildGoogleAuthUrl("https://api.mouzamappro.com/api/v1///", challenge),
        ).isEqualTo(expected)
        assertThat(
            GooglePkceHelper.buildGoogleAuthUrl("https://api.mouzamappro.com/", challenge),
        ).isEqualTo(expected)
        assertThat(
            GooglePkceHelper.buildGoogleAuthUrl("https://api.mouzamappro.com", challenge),
        ).isEqualTo(expected)
    }

    @Test
    fun `buildGoogleAuthUrl rejects invalid challenge`() {
        try {
            GooglePkceHelper.buildGoogleAuthUrl("https://api.mouzamappro.com/api/v1", "not-hex")
            fail("Expected IllegalArgumentException for invalid challenge")
        } catch (_: IllegalArgumentException) {
            // Expected
        }
    }
}
