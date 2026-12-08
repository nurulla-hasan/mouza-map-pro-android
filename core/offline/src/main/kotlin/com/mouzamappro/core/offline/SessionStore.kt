package com.mouzamappro.core.offline

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.IOException
import java.security.GeneralSecurityException
import java.util.Base64
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/** Encrypted session, preference, and device-identity store. */
interface SessionStore {
    val sessionFlow: Flow<SessionData>

    suspend fun currentSession(): SessionData

    suspend fun getOrCreateDeviceId(): String

    suspend fun saveTokens(accessToken: String, refreshToken: String)

    suspend fun saveSession(session: SessionData)

    suspend fun updateThemeMode(themeMode: String)

    suspend fun saveOfflineLease(
        leaseJson: String,
        anchorJson: String,
        expiresAtEpochMs: Long,
    ) {
        val current = currentSession()
        saveSession(
            current.copy(
                offlineLeaseToken = leaseJson,
                offlineLeaseExpiresAtEpochMs = expiresAtEpochMs,
                signedOfflineLeaseJson = leaseJson,
                clockAnchorJson = anchorJson,
            ),
        )
    }

    suspend fun updateClockAnchor(anchorJson: String) {
        val current = currentSession()
        saveSession(current.copy(clockAnchorJson = anchorJson))
    }

    suspend fun clearOfflineLease() {
        val current = currentSession()
        saveSession(
            current.copy(
                offlineLeaseToken = null,
                offlineLeaseExpiresAtEpochMs = null,
                signedOfflineLeaseJson = null,
                clockAnchorJson = null,
            ),
        )
    }

    suspend fun clearAuthSession()
}

@Singleton
class DataStoreSessionStore @Inject constructor(
    private val dataStore: DataStore<Preferences>,
    private val cryptoManager: CryptoManager,
) : SessionStore {

    private val editMutex = Mutex()
    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        encodeDefaults = true
    }

    override val sessionFlow: Flow<SessionData> = flow {
        getOrCreateDeviceId()
        emitAll(
            dataStore.data
                .catch { throwable ->
                    if (throwable is IOException) {
                        emit(emptyPreferences())
                    } else {
                        throw throwable
                    }
                }
                .map(::decodeSession)
                .distinctUntilChanged(),
        )
    }

    override suspend fun currentSession(): SessionData = sessionFlow.first()

    override suspend fun getOrCreateDeviceId(): String {
        val existing = dataStore.data
            .catch { throwable ->
                if (throwable is IOException) emit(emptyPreferences()) else throw throwable
            }
            .first()[KEY_DEVICE_ID]
            ?.takeIf { it.isNotBlank() }

        if (existing != null) {
            return existing
        }

        return editMutex.withLock {
            var resolved = ""
            dataStore.edit { prefs ->
                val current = prefs[KEY_DEVICE_ID]?.takeIf { it.isNotBlank() }
                if (current != null) {
                    resolved = current
                } else {
                    val generated = UUID.randomUUID().toString()
                    prefs[KEY_DEVICE_ID] = generated
                    val existingSession = decodeSession(prefs).copy(deviceId = generated)
                    writeEncryptedPayload(prefs, existingSession)
                    resolved = generated
                }
            }
            resolved
        }
    }

    override suspend fun saveTokens(accessToken: String, refreshToken: String) {
        editMutex.withLock {
            dataStore.edit { prefs ->
                val deviceId = ensureDeviceId(prefs)
                val current = decodeSession(prefs).copy(deviceId = deviceId)
                val updated = current.copy(
                    accessToken = accessToken,
                    refreshToken = refreshToken,
                )
                writeEncryptedPayload(prefs, updated)
            }
        }
    }

    override suspend fun saveSession(session: SessionData) {
        editMutex.withLock {
            dataStore.edit { prefs ->
                val deviceId = session.deviceId.takeIf { it.isNotBlank() } ?: ensureDeviceId(prefs)
                val themeMode = normalizeThemeMode(session.themeMode)
                val normalized = session.copy(
                    deviceId = deviceId,
                    themeMode = themeMode,
                )
                prefs[KEY_DEVICE_ID] = deviceId
                prefs[KEY_THEME_MODE] = themeMode
                writeEncryptedPayload(prefs, normalized)
            }
        }
    }

    override suspend fun updateThemeMode(themeMode: String) {
        val normalizedTheme = normalizeThemeMode(themeMode)
        editMutex.withLock {
            dataStore.edit { prefs ->
                val deviceId = ensureDeviceId(prefs)
                val current = decodeSession(prefs).copy(
                    deviceId = deviceId,
                    themeMode = normalizedTheme,
                )
                prefs[KEY_THEME_MODE] = normalizedTheme
                writeEncryptedPayload(prefs, current)
            }
        }
    }

    override suspend fun saveOfflineLease(
        leaseJson: String,
        anchorJson: String,
        expiresAtEpochMs: Long,
    ) {
        editMutex.withLock {
            dataStore.edit { prefs ->
                val deviceId = ensureDeviceId(prefs)
                val current = decodeSession(prefs).copy(deviceId = deviceId)
                val updated = current.copy(
                    offlineLeaseToken = leaseJson,
                    offlineLeaseExpiresAtEpochMs = expiresAtEpochMs,
                    signedOfflineLeaseJson = leaseJson,
                    clockAnchorJson = anchorJson,
                )
                writeEncryptedPayload(prefs, updated)
            }
        }
    }

    override suspend fun updateClockAnchor(anchorJson: String) {
        editMutex.withLock {
            dataStore.edit { prefs ->
                val deviceId = ensureDeviceId(prefs)
                val current = decodeSession(prefs).copy(deviceId = deviceId)
                val updated = current.copy(clockAnchorJson = anchorJson)
                writeEncryptedPayload(prefs, updated)
            }
        }
    }

    override suspend fun clearOfflineLease() {
        editMutex.withLock {
            dataStore.edit { prefs ->
                val deviceId = ensureDeviceId(prefs)
                val current = decodeSession(prefs).copy(deviceId = deviceId)
                val updated = current.copy(
                    offlineLeaseToken = null,
                    offlineLeaseExpiresAtEpochMs = null,
                    signedOfflineLeaseJson = null,
                    clockAnchorJson = null,
                )
                writeEncryptedPayload(prefs, updated)
            }
        }
    }

    override suspend fun clearAuthSession() {
        editMutex.withLock {
            dataStore.edit { prefs ->
                val deviceId = ensureDeviceId(prefs)
                val current = decodeSession(prefs)
                val themeMode = normalizeThemeMode(
                    prefs[KEY_THEME_MODE] ?: current.themeMode,
                )
                val cleared = SessionData(
                    themeMode = themeMode,
                    deviceId = deviceId,
                )
                prefs[KEY_DEVICE_ID] = deviceId
                prefs[KEY_THEME_MODE] = themeMode
                writeEncryptedPayload(prefs, cleared)
            }
        }
    }

    private fun ensureDeviceId(prefs: MutablePreferences): String {
        val existing = prefs[KEY_DEVICE_ID]?.takeIf { it.isNotBlank() }
        if (existing != null) {
            return existing
        }
        val generated = UUID.randomUUID().toString()
        prefs[KEY_DEVICE_ID] = generated
        return generated
    }

    private fun writeEncryptedPayload(prefs: MutablePreferences, session: SessionData) {
        val plaintext = json.encodeToString(session).toByteArray(Charsets.UTF_8)
        val ciphertext = cryptoManager.encrypt(plaintext, PAYLOAD_ASSOCIATED_DATA)
        prefs[KEY_ENCRYPTED_PAYLOAD] = Base64.getEncoder().encodeToString(ciphertext)
    }

    private fun decodeSession(prefs: Preferences): SessionData {
        val persistedDeviceId = prefs[KEY_DEVICE_ID].orEmpty()
        val persistedTheme = normalizeThemeMode(prefs[KEY_THEME_MODE])
        val encoded = prefs[KEY_ENCRYPTED_PAYLOAD] ?: return SessionData(
            themeMode = persistedTheme,
            deviceId = persistedDeviceId,
        )

        return try {
            val cipherBytes = Base64.getDecoder().decode(encoded)
            val plainBytes = cryptoManager.decrypt(cipherBytes, PAYLOAD_ASSOCIATED_DATA)
            val decoded = json.decodeFromString<SessionData>(plainBytes.toString(Charsets.UTF_8))
            decoded.copy(
                deviceId = persistedDeviceId.ifBlank { decoded.deviceId },
                themeMode = normalizeThemeMode(prefs[KEY_THEME_MODE] ?: decoded.themeMode),
            )
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: GeneralSecurityException) {
            SessionData(themeMode = persistedTheme, deviceId = persistedDeviceId)
        } catch (_: IllegalArgumentException) {
            SessionData(themeMode = persistedTheme, deviceId = persistedDeviceId)
        } catch (_: SerializationException) {
            SessionData(themeMode = persistedTheme, deviceId = persistedDeviceId)
        }
    }

    private fun normalizeThemeMode(raw: String?): String =
        if (raw != null && raw in SessionData.VALID_THEME_MODES) {
            raw
        } else {
            SessionData.THEME_SYSTEM
        }

    private companion object {
        val KEY_ENCRYPTED_PAYLOAD = stringPreferencesKey("encrypted_session_payload_v1")
        val KEY_DEVICE_ID = stringPreferencesKey("device_id")
        val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        val PAYLOAD_ASSOCIATED_DATA: ByteArray = "mmp-session-payload-v1".toByteArray(Charsets.UTF_8)
    }
}
