package com.mouzamappro.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.mouzamappro.core.database.SyncStatus

/** Local source-of-truth calculation record with offline sync metadata. */
@Entity(
    tableName = "calculations",
    indices = [
        Index(value = ["serverId"]),
        Index(value = ["syncStatus"]),
        Index(value = ["updatedAt"]),
    ],
)
data class CalculationEntity(
    @PrimaryKey
    val localId: String,
    val serverId: String? = null,
    val name: String,
    val mapName: String? = null,
    val scaleType: String,
    val scalePxPerUnit: Double? = null,
    val imageWidth: Int? = null,
    val imageHeight: Int? = null,
    val totalAreaSqFt: Double = 0.0,
    val totalShotok: Double = 0.0,
    val syncStatus: SyncStatus = SyncStatus.SYNCED,
    val clientMutationId: String? = null,
    val clientPayloadHash: String? = null,
    val createdAt: Long,
    val updatedAt: Long,
)
