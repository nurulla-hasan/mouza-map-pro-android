package com.mouzamappro.app.di

import com.mouzamappro.app.BuildConfig
import com.mouzamappro.core.network.ApiBaseUrl
import com.mouzamappro.core.network.AppVersionName
import com.mouzamappro.core.offline.ProOfflinePublicKey
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** Provides app build-time network and crypto configuration values into core modules. */
@Module
@InstallIn(SingletonComponent::class)
object AppNetworkConfigModule {

    @Provides
    @ApiBaseUrl
    fun provideApiBaseUrl(): String = BuildConfig.API_BASE_URL

    @Provides
    @AppVersionName
    fun provideAppVersionName(): String = BuildConfig.VERSION_NAME

    @Provides
    @ProOfflinePublicKey
    fun provideProOfflinePublicKey(): String = BuildConfig.PRO_OFFLINE_PUB_KEY
}
