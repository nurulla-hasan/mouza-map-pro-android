package com.mouzamappro.feature.auth.di

import com.mouzamappro.feature.auth.data.AndroidDeviceInfoProvider
import com.mouzamappro.feature.auth.data.AuthRepositoryImpl
import com.mouzamappro.feature.auth.data.DeviceInfoProvider
import com.mouzamappro.feature.auth.domain.AuthRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AuthModule {

    @Binds
    @Singleton
    abstract fun bindDeviceInfoProvider(impl: AndroidDeviceInfoProvider): DeviceInfoProvider

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository
}
