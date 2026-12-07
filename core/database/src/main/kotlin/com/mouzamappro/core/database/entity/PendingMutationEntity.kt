package com.mouzamappro.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.mouzamappro.core.database.PendingMutationStatus

/** FIFO offline mutation queue entry capturing payload snapshot and optional signed Pro lease. */
@Entity(
    tableName = "pending_mutations",
    indices = [
        Index(value = ["clientMutationId"], unique = true),
        Index(value = ["status"]),
        Index(value = ["createdAt"]),
    ],
)
data class PendingMutationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val clientMutationId: String,
    val entityType: String,
    val entityLocalId: String,
    val operation: String,
    val payloadJson: String,
    val payloadHash: String,
    val leaseJson: String? = null,
    val leaseSignature: String? = null,
    val status: PendingMutationStatus = PendingMutationStatus.PENDING,
    val retryCount: Int = 0,
    val lastError: String? = null,
    val createdAt: Long,
    val updatedAt: Long,
)
