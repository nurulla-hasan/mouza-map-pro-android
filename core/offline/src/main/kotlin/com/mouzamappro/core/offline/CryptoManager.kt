package com.mouzamappro.core.offline

import android.content.Context
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.KeysetHandle
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.aead.PredefinedAeadParameters
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import java.security.GeneralSecurityException
import java.security.KeyStore
import javax.inject.Inject
import javax.inject.Singleton

/** AEAD encryption/decryption contract for protecting sensitive local payloads. */
interface CryptoManager {
    fun encrypt(
        plaintext: ByteArray,
        associatedData: ByteArray = DEFAULT_ASSOCIATED_DATA,
    ): ByteArray

    fun decrypt(
        ciphertext: ByteArray,
        associatedData: ByteArray = DEFAULT_ASSOCIATED_DATA,
    ): ByteArray

    companion object {
        const val MASTER_KEY_ALIAS = "mmp_session_master_key"
        const val MASTER_KEY_URI = "android-keystore://$MASTER_KEY_ALIAS"
        const val KEYSET_NAME = "mmp_session_aead_keyset"
        const val KEYSET_PREF_FILE = "mmp_tink_keyset_prefs"
        val DEFAULT_ASSOCIATED_DATA: ByteArray = "mmp-session-v1".toByteArray(Charsets.UTF_8)

        /** Pure Tink in-memory AES-256-GCM instance for JVM unit tests. */
        fun createInMemory(): CryptoManager {
            AeadConfig.register()
            val handle = KeysetHandle.newBuilder()
                .addEntry(
                    KeysetHandle.generateEntryFromParameters(PredefinedAeadParameters.AES256_GCM)
                        .withRandomId()
                        .makePrimary(),
                )
                .build()
            val aead = handle.getPrimitive(RegistryConfiguration.get(), Aead::class.java)
            return object : CryptoManager {
                override fun encrypt(plaintext: ByteArray, associatedData: ByteArray): ByteArray =
                    aead.encrypt(plaintext, associatedData)

                override fun decrypt(ciphertext: ByteArray, associatedData: ByteArray): ByteArray =
                    aead.decrypt(ciphertext, associatedData)
            }
        }
    }
}

/**
 * Google Tink AEAD implementation backed by Android Keystore (`AES256_GCM`).
 * Automatically resets a corrupted or invalidated keyset once instead of crashing the app.
 */
@Singleton
class AndroidTinkCryptoManager internal constructor(
    private val aeadLoader: () -> Aead,
    private val keysetResetter: () -> Unit,
) : CryptoManager {

    @Inject
    constructor(@ApplicationContext context: Context) : this(
        aeadLoader = { buildAndroidKeysetAead(context.applicationContext) },
        keysetResetter = { resetCorruptedKeyset(context.applicationContext) },
    )

    private val lock = Any()

    @Volatile
    private var cachedAead: Aead? = null

    override fun encrypt(plaintext: ByteArray, associatedData: ByteArray): ByteArray =
        getOrInitAead().encrypt(plaintext, associatedData)

    override fun decrypt(ciphertext: ByteArray, associatedData: ByteArray): ByteArray =
        getOrInitAead().decrypt(ciphertext, associatedData)

    private fun getOrInitAead(): Aead {
        cachedAead?.let { return it }
        synchronized(lock) {
            cachedAead?.let { return it }
            val aead = loadWithRecovery()
            cachedAead = aead
            return aead
        }
    }

    @Suppress("TooGenericExceptionCaught")
    private fun loadWithRecovery(): Aead = try {
        aeadLoader()
    } catch (_: GeneralSecurityException) {
        resetAndReload()
    } catch (_: IOException) {
        resetAndReload()
    } catch (_: RuntimeException) {
        resetAndReload()
    }

    private fun resetAndReload(): Aead {
        keysetResetter()
        return aeadLoader()
    }

    private companion object {
        fun buildAndroidKeysetAead(context: Context): Aead {
            AeadConfig.register()
            val keysetHandle = AndroidKeysetManager.Builder()
                .withSharedPref(
                    context,
                    CryptoManager.KEYSET_NAME,
                    CryptoManager.KEYSET_PREF_FILE,
                )
                .withKeyTemplate(KeyTemplates.get("AES256_GCM"))
                .withMasterKeyUri(CryptoManager.MASTER_KEY_URI)
                .build()
                .keysetHandle
            return keysetHandle.getPrimitive(RegistryConfiguration.get(), Aead::class.java)
        }

        @Suppress("TooGenericExceptionCaught")
        fun resetCorruptedKeyset(context: Context) {
            context.deleteSharedPreferences(CryptoManager.KEYSET_PREF_FILE)
            try {
                val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
                if (keyStore.containsAlias(CryptoManager.MASTER_KEY_ALIAS)) {
                    keyStore.deleteEntry(CryptoManager.MASTER_KEY_ALIAS)
                }
            } catch (_: GeneralSecurityException) {
                // Best-effort cleanup; AndroidKeysetManager will regenerate if needed.
            } catch (_: IOException) {
                // Best-effort cleanup.
            } catch (_: RuntimeException) {
                // Best-effort cleanup.
            }
        }
    }
}
