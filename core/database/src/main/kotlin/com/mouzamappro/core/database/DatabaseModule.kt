package com.mouzamappro.core.database

import android.content.Context
import androidx.room.Room
import com.mouzamappro.core.database.dao.CachedBroadcastDao
import com.mouzamappro.core.database.dao.CachedDistrictDao
import com.mouzamappro.core.database.dao.CachedPlanDao
import com.mouzamappro.core.database.dao.CachedServiceDao
import com.mouzamappro.core.database.dao.CachedSurveyorDao
import com.mouzamappro.core.database.dao.CalculationDao
import com.mouzamappro.core.database.dao.LocalToolDraftDao
import com.mouzamappro.core.database.dao.PendingMutationDao
import com.mouzamappro.core.database.dao.PlotDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Hilt module providing [MmpDatabase] and all Room DAOs. */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): MmpDatabase =
        Room.databaseBuilder(
            context,
            MmpDatabase::class.java,
            "mmp_database.db",
        ).build()

    @Provides
    @Singleton
    fun provideCalculationDao(db: MmpDatabase): CalculationDao = db.calculationDao()

    @Provides
    @Singleton
    fun providePlotDao(db: MmpDatabase): PlotDao = db.plotDao()

    @Provides
    @Singleton
    fun providePendingMutationDao(db: MmpDatabase): PendingMutationDao = db.pendingMutationDao()

    @Provides
    @Singleton
    fun provideLocalToolDraftDao(db: MmpDatabase): LocalToolDraftDao = db.localToolDraftDao()

    @Provides
    @Singleton
    fun provideCachedSurveyorDao(db: MmpDatabase): CachedSurveyorDao = db.cachedSurveyorDao()

    @Provides
    @Singleton
    fun provideCachedDistrictDao(db: MmpDatabase): CachedDistrictDao = db.cachedDistrictDao()

    @Provides
    @Singleton
    fun provideCachedServiceDao(db: MmpDatabase): CachedServiceDao = db.cachedServiceDao()

    @Provides
    @Singleton
    fun provideCachedPlanDao(db: MmpDatabase): CachedPlanDao = db.cachedPlanDao()

    @Provides
    @Singleton
    fun provideCachedBroadcastDao(db: MmpDatabase): CachedBroadcastDao = db.cachedBroadcastDao()
}
