package com.mouzamappro.feature.broadcast.di

import com.mouzamappro.feature.broadcast.data.BroadcastRepositoryImpl
import com.mouzamappro.feature.broadcast.domain.BroadcastPollScheduler
import com.mouzamappro.feature.broadcast.domain.BroadcastRepository
import com.mouzamappro.feature.broadcast.worker.WorkManagerBroadcastPollScheduler
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Hilt DI bindings for `:feature:broadcast`. */
@Module
@InstallIn(SingletonComponent::class)
abstract class BroadcastModule {

    @Binds
    @Singleton
    abstract fun bindBroadcastRepository(
        impl: BroadcastRepositoryImpl,
    ): BroadcastRepository

    @Binds
    @Singleton
    abstract fun bindBroadcastPollScheduler(
        impl: WorkManagerBroadcastPollScheduler,
    ): BroadcastPollScheduler
}
