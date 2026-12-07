package com.mouzamappro.core.database

import androidx.room.TypeConverter

/** Synchronization state of a locally persisted calculation record. */
enum class SyncStatus {
    SYNCED,
    PENDING_CREATE,
    PENDING_UPDATE,
    PENDING_DELETE,
    FAILED_NEEDS_RECOVERY,
}

/** Queue processing state of an offline mutation entry. */
enum class PendingMutationStatus {
    PENDING,
    IN_FLIGHT,
    FAILED,
    NEEDS_RECOVERY,
}

/** Room type converters for `:core:database` enums. */
class MmpTypeConverters {

    @TypeConverter
    fun fromSyncStatus(status: SyncStatus): String = status.name

    @TypeConverter
    fun toSyncStatus(value: String): SyncStatus =
        SyncStatus.entries.firstOrNull { it.name == value } ?: SyncStatus.SYNCED

    @TypeConverter
    fun fromPendingMutationStatus(status: PendingMutationStatus): String = status.name

    @TypeConverter
    fun toPendingMutationStatus(value: String): PendingMutationStatus =
        PendingMutationStatus.entries.firstOrNull { it.name == value } ?: PendingMutationStatus.PENDING
}
