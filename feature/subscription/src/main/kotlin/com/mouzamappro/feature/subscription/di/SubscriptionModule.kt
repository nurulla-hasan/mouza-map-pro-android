package com.mouzamappro.feature.subscription.di

import com.mouzamappro.feature.subscription.data.SubscriptionRepositoryImpl
import com.mouzamappro.feature.subscription.domain.SubscriptionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Hilt bindings for `:feature:subscription`. */
@Module
@InstallIn(SingletonComponent::class)
abstract class SubscriptionModule {

    @Binds
    @Singleton
    abstract fun bindSubscriptionRepository(
        impl: SubscriptionRepositoryImpl,
    ): SubscriptionRepository
}
