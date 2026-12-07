package com.mouzamappro.core.network

import com.mouzamappro.core.offline.SessionStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp
import kotlinx.serialization.json.Json
import javax.inject.Singleton

/** Hilt providers for `:core:network`. */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideNetworkJson(): Json = DefaultNetworkJson

    @Provides
    @Singleton
    fun provideHttpClientEngine(): HttpClientEngine = OkHttp.create()

    @Provides
    @Singleton
    @RefreshHttpClient
    fun provideRefreshHttpClient(
        engine: HttpClientEngine,
        json: Json,
        @ApiBaseUrl apiBaseUrl: String,
        @AppVersionName appVersionName: String,
    ): HttpClient = createRefreshHttpClient(
        engine = engine,
        json = json,
        apiBaseUrl = apiBaseUrl,
        appVersionName = appVersionName,
        enableLogging = BuildConfig.DEBUG,
    )

    @Provides
    @Singleton
    fun provideAuthenticatedHttpClient(
        engine: HttpClientEngine,
        json: Json,
        @ApiBaseUrl apiBaseUrl: String,
        @AppVersionName appVersionName: String,
        sessionStore: SessionStore,
        tokenRefresher: TokenRefresher,
    ): HttpClient = createAuthenticatedHttpClient(
        engine = engine,
        json = json,
        apiBaseUrl = apiBaseUrl,
        appVersionName = appVersionName,
        sessionStore = sessionStore,
        tokenRefresher = tokenRefresher,
        enableLogging = BuildConfig.DEBUG,
    )
}
