package com.mouzamappro.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Individual plot geometry and computed area linked to a [CalculationEntity]. */
@Entity(
    tableName = "plots",
    foreignKeys = [
        ForeignKey(
            entity = CalculationEntity::class,
            parentColumns = ["localId"],
            childColumns = ["calculationLocalId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["calculationLocalId"]),
    ],
)
data class PlotEntity(
    @PrimaryKey
    val localId: String,
    val calculationLocalId: String,
    val serverId: String? = null,
    val label: String,
    val pointsJson: String,
    val areaSqFt: Double = 0.0,
    val shotok: Double = 0.0,
    val sortOrder: Int = 0,
    val updatedAt: Long,
)
