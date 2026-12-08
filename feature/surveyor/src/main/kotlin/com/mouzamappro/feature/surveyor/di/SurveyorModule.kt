package com.mouzamappro.feature.surveyor.di

import com.mouzamappro.feature.surveyor.data.SurveyorRepositoryImpl
import com.mouzamappro.feature.surveyor.domain.SurveyorRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Hilt DI bindings for `:feature:surveyor`. */
@Module
@InstallIn(SingletonComponent::class)
abstract class SurveyorModule {

    @Binds
    @Singleton
    abstract fun bindSurveyorRepository(
        impl: SurveyorRepositoryImpl,
    ): SurveyorRepository
}
