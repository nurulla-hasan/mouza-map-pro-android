package com.mouzamappro.core.network

import javax.inject.Qualifier

/** Base API URL ending in `/api/v1`, provided by `:app` from `BuildConfig.API_BASE_URL`. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApiBaseUrl

/** App version name (e.g. `2.0.0`), provided by `:app` from `BuildConfig.VERSION_NAME`. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AppVersionName

/** Dedicated Ktor [io.ktor.client.HttpClient] without auth retry interception for token refresh calls. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
internal annotation class RefreshHttpClient
