package com.mouzamappro.core.offline

import javax.inject.Qualifier

/**
 * Raw 32-byte (64-hex-character) Ed25519 public key used to verify signed offline Pro leases.
 * Provided by `:app` from `BuildConfig.PRO_OFFLINE_PUB_KEY`.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ProOfflinePublicKey
