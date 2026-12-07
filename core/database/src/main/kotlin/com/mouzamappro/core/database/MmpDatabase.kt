package com.mouzamappro.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.mouzamappro.core.database.dao.CachedBroadcastDao
import com.mouzamappro.core.database.dao.CachedDistrictDao
import com.mouzamappro.core.database.dao.CachedPlanDao
import com.mouzamappro.core.database.dao.CachedServiceDao
import com.mouzamappro.core.database.dao.CachedSurveyorDao
import com.mouzamappro.core.database.dao.CalculationDao
import com.mouzamappro.core.database.dao.LocalToolDraftDao
import com.mouzamappro.core.database.dao.PendingMutationDao
import com.mouzamappro.core.database.dao.PlotDao
import com.mouzamappro.core.database.entity.CachedBroadcastEntity
import com.mouzamappro.core.database.entity.CachedDistrictEntity
import com.mouzamappro.core.database.entity.CachedPlanEntity
import com.mouzamappro.core.database.entity.CachedServiceEntity
import com.mouzamappro.core.database.entity.CachedSurveyorEntity
import com.mouzamappro.core.database.entity.CalculationEntity
import com.mouzamappro.core.database.entity.LocalToolDraftEntity
import com.mouzamappro.core.database.entity.PendingMutationEntity
import com.mouzamappro.core.database.entity.PlotEntity

/** Room v1 offline database for Mouza Map Pro. */
@Database(
    entities = [
        CalculationEntity::class,
        PlotEntity::class,
        PendingMutationEntity::class,
        LocalToolDraftEntity::class,
        CachedSurveyorEntity::class,
        CachedDistrictEntity::class,
        CachedServiceEntity::class,
        CachedPlanEntity::class,
        CachedBroadcastEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(MmpTypeConverters::class)
abstract class MmpDatabase : RoomDatabase() {
    abstract fun calculationDao(): CalculationDao
    abstract fun plotDao(): PlotDao
    abstract fun pendingMutationDao(): PendingMutationDao
    abstract fun localToolDraftDao(): LocalToolDraftDao
    abstract fun cachedSurveyorDao(): CachedSurveyorDao
    abstract fun cachedDistrictDao(): CachedDistrictDao
    abstract fun cachedServiceDao(): CachedServiceDao
    abstract fun cachedPlanDao(): CachedPlanDao
    abstract fun cachedBroadcastDao(): CachedBroadcastDao
}
