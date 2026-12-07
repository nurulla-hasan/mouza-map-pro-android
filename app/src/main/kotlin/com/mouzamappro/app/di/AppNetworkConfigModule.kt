package com.mouzamappro.app.di

import com.mouzamappro.app.BuildConfig
import com.mouzamappro.core.network.ApiBaseUrl
import com.mouzamappro.core.network.AppVersionName
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** Provides app build-time network configuration values into `:core:network`. */
@Module
@InstallIn(SingletonComponent::class)
object AppNetworkConfigModule {

    @Provides
    @ApiBaseUrl
    fun provideApiBaseUrl(): String = BuildConfig.API_BASE_URL

    @Provides
    @AppVersionName
    fun provideAppVersionName(): String = BuildConfig.VERSION_NAME
}
