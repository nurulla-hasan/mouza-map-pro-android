package com.mouzamappro.core.offline

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.google.common.truth.Truth.assertThat
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeysetHandle
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.aead.PredefinedAeadParameters
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.security.GeneralSecurityException

@OptIn(ExperimentalCoroutinesApi::class)
class SessionStoreCryptoTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun tinkAead_encryptDecryptRoundTrip_andTamperDetection() {
        val crypto = CryptoManager.createInMemory()
        val plaintext = """{"accessToken":"secret-jwt-123"}""".toByteArray(Charsets.UTF_8)
        val aad = "mmp-test-aad".toByteArray(Charsets.UTF_8)

        val ciphertext = crypto.encrypt(plaintext, aad)
        assertThat(ciphertext).isNotEqualTo(plaintext)
        assertThat(crypto.decrypt(ciphertext, aad)).isEqualTo(plaintext)

        val tampered = ciphertext.copyOf().apply {
            this[lastIndex] = (this[lastIndex].toInt() xor 0xFF).toByte()
        }
        assertThrows(GeneralSecurityException::class.java) {
            crypto.decrypt(tampered, aad)
        }
        assertThrows(GeneralSecurityException::class.java) {
            crypto.decrypt(ciphertext, "wrong-aad".toByteArray(Charsets.UTF_8))
        }
    }

    @Test
    fun androidTinkCryptoManager_resetsCorruptedKeysetGracefully() {
        AeadConfig.register()
        val freshAead = KeysetHandle.newBuilder()
            .addEntry(
                KeysetHandle.generateEntryFromParameters(PredefinedAeadParameters.AES256_GCM)
                    .withRandomId()
                    .makePrimary(),
            )
            .build()
            .getPrimitive(RegistryConfiguration.get(), Aead::class.java)

        var loadAttempts = 0
        var resetCalls = 0
        val manager = AndroidTinkCryptoManager(
            aeadLoader = {
                loadAttempts += 1
                if (loadAttempts == 1) {
                    throw GeneralSecurityException("Corrupted keystore master key")
                }
                freshAead
            },
            keysetResetter = {
                resetCalls += 1
            },
        )

        val encrypted = manager.encrypt("hello".toByteArray(Charsets.UTF_8))
        assertThat(manager.decrypt(encrypted).toString(Charsets.UTF_8)).isEqualTo("hello")
        assertThat(loadAttempts).isEqualTo(2)
        assertThat(resetCalls).isEqualTo(1)
    }

    @Test
    fun dataStoreSessionStore_encryptsPayload_andPersistsDeviceIdOnce() = runTest {
        val dataStore = createTempDataStore(this, "session_roundtrip.preferences_pb")
        val store = DataStoreSessionStore(dataStore, CryptoManager.createInMemory())

        val firstIds = (1..5).map { async { store.getOrCreateDeviceId() } }.awaitAll()
        val deviceId = firstIds.first()
        assertThat(deviceId).isNotEmpty()
        assertThat(firstIds.distinct()).hasSize(1)
        assertThat(store.getOrCreateDeviceId()).isEqualTo(deviceId)

        val saved = SessionData(
            accessToken = "access-token-abc",
            refreshToken = "refresh-token-xyz",
            userId = "user-1",
            userName = "রহিম",
            userEmail = "rahim@example.com",
            userRole = "USER",
            isSubscribed = true,
            subscriptionEndDate = "2027-01-01T00:00:00.000Z",
            themeMode = SessionData.THEME_DARK,
            deviceId = deviceId,
            offlineLeaseToken = "lease-sig-hex",
            offlineLeaseExpiresAtEpochMs = 1_800_000_000_000L,
        )
        store.saveSession(saved)

        val restored = store.currentSession()
        assertThat(restored).isEqualTo(saved)
        assertThat(restored.isAuthenticated).isTrue()

        val rawEncrypted = dataStore.data.first()[stringPreferencesKey("encrypted_session_payload_v1")]
        assertThat(rawEncrypted).isNotNull()
        assertThat(rawEncrypted).doesNotContain("access-token-abc")
        assertThat(rawEncrypted).doesNotContain("refresh-token-xyz")
        assertThat(rawEncrypted).doesNotContain("lease-sig-hex")
    }

    @Test
    fun clearAuthSession_clearsSensitiveTokens_whilePreservingDeviceIdAndThemeMode() = runTest {
        val dataStore = createTempDataStore(this, "session_clear.preferences_pb")
        val store = DataStoreSessionStore(dataStore, CryptoManager.createInMemory())

        val deviceId = store.getOrCreateDeviceId()
        store.saveSession(
            SessionData(
                accessToken = "access-1",
                refreshToken = "refresh-1",
                userId = "u-1",
                userName = "করিম",
                userEmail = "karim@example.com",
                userRole = "SURVEYOR",
                isSubscribed = true,
                subscriptionEndDate = "2027-05-01T00:00:00.000Z",
                themeMode = SessionData.THEME_LIGHT,
                deviceId = deviceId,
                offlineLeaseToken = "lease-1",
                offlineLeaseExpiresAtEpochMs = 1_900_000_000_000L,
            ),
        )

        store.saveTokens("access-2", "refresh-2")
        assertThat(store.currentSession().accessToken).isEqualTo("access-2")
        assertThat(store.currentSession().refreshToken).isEqualTo("refresh-2")

        store.updateThemeMode(SessionData.THEME_DARK)
        assertThat(store.currentSession().themeMode).isEqualTo(SessionData.THEME_DARK)

        store.clearAuthSession()
        val afterClear = store.currentSession()
        assertThat(afterClear.isAuthenticated).isFalse()
        assertThat(afterClear.accessToken).isNull()
        assertThat(afterClear.refreshToken).isNull()
        assertThat(afterClear.userId).isNull()
        assertThat(afterClear.userName).isNull()
        assertThat(afterClear.userEmail).isNull()
        assertThat(afterClear.userRole).isNull()
        assertThat(afterClear.isSubscribed).isFalse()
        assertThat(afterClear.subscriptionEndDate).isNull()
        assertThat(afterClear.offlineLeaseToken).isNull()
        assertThat(afterClear.offlineLeaseExpiresAtEpochMs).isNull()
        assertThat(afterClear.signedOfflineLeaseJson).isNull()
        assertThat(afterClear.clockAnchorJson).isNull()
        assertThat(afterClear.deviceId).isEqualTo(deviceId)
        assertThat(afterClear.themeMode).isEqualTo(SessionData.THEME_DARK)
    }

    @Test
    fun offlineLeaseHelpers_saveUpdateAndClearAtomically() = runTest {
        val dataStore = createTempDataStore(this, "session_lease_helpers.preferences_pb")
        val store = DataStoreSessionStore(dataStore, CryptoManager.createInMemory())

        store.saveSession(
            SessionData(
                accessToken = "acc-1",
                refreshToken = "ref-1",
                userId = "u-lease",
                isSubscribed = true,
            ),
        )
        store.saveOfflineLease(
            leaseJson = """{"payload":{"leaseId":"l-1"}}""",
            anchorJson = """{"leaseId":"l-1","lastEffectiveNow":1000}""",
            expiresAtEpochMs = 2_000_000L,
        )

        val withLease = store.currentSession()
        assertThat(withLease.signedOfflineLeaseJson).contains("l-1")
        assertThat(withLease.clockAnchorJson).contains("1000")
        assertThat(withLease.offlineLeaseExpiresAtEpochMs).isEqualTo(2_000_000L)
        assertThat(withLease.accessToken).isEqualTo("acc-1")

        store.updateClockAnchor("""{"leaseId":"l-1","lastEffectiveNow":5000}""")
        assertThat(store.currentSession().clockAnchorJson).contains("5000")

        store.clearOfflineLease()
        val afterLeaseClear = store.currentSession()
        assertThat(afterLeaseClear.signedOfflineLeaseJson).isNull()
        assertThat(afterLeaseClear.clockAnchorJson).isNull()
        assertThat(afterLeaseClear.offlineLeaseToken).isNull()
        assertThat(afterLeaseClear.offlineLeaseExpiresAtEpochMs).isNull()
        assertThat(afterLeaseClear.accessToken).isEqualTo("acc-1")
    }

    private fun createTempDataStore(scope: TestScope, fileName: String): DataStore<Preferences> {
        val testScope = TestScope(UnconfinedTestDispatcher(scope.testScheduler))
        return PreferenceDataStoreFactory.create(
            scope = testScope.backgroundScope,
            produceFile = { File(tempFolder.root, fileName) },
        )
    }
}
