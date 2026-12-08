package com.mouzamappro.feature.calculation.di

import com.mouzamappro.core.offline.OfflineMutationSyncHandler
import com.mouzamappro.feature.calculation.data.CalculationRepositoryImpl
import com.mouzamappro.feature.calculation.data.CalculationSyncHandler
import com.mouzamappro.feature.calculation.domain.CalculationRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import javax.inject.Singleton

/** Hilt bindings for `:feature:calculation`. */
@Module
@InstallIn(SingletonComponent::class)
abstract class CalculationModule {

    @Binds
    @Singleton
    abstract fun bindCalculationRepository(
        impl: CalculationRepositoryImpl,
    ): CalculationRepository

    @Binds
    @IntoSet
    abstract fun bindCalculationSyncHandler(
        handler: CalculationSyncHandler,
    ): OfflineMutationSyncHandler
}
