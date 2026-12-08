package com.mouzamappro.feature.calculation.data

import com.mouzamappro.core.common.AppError
import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.database.PendingMutationStatus
import com.mouzamappro.core.database.SyncStatus
import com.mouzamappro.core.database.dao.CalculationDao
import com.mouzamappro.core.database.dao.PendingMutationDao
import com.mouzamappro.core.database.dao.PlotDao
import com.mouzamappro.core.database.entity.PendingMutationEntity
import com.mouzamappro.core.offline.OfflineMutationSyncHandler
import com.mouzamappro.core.offline.ProOfflineLeasePayload
import com.mouzamappro.core.offline.SignedOfflineLease
import com.mouzamappro.core.offline.SyncDrainResult
import com.mouzamappro.core.offline.SystemClockProvider
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Drains [PendingMutationEntity] items of type [ENTITY_TYPE_CALCULATION] strictly FIFO,
 * automatically recovering `403 SUBSCRIPTION_INACTIVE` creates via `/calculations/offline-recovery`
 * when a captured Ed25519 offline lease snapshot is attached.
 */
@Singleton
class CalculationSyncHandler @Inject constructor(
    private val remoteDataSource: CalculationRemoteDataSource,
    private val calculationDao: CalculationDao,
    private val plotDao: PlotDao,
    private val pendingMutationDao: PendingMutationDao,
    private val clockProvider: SystemClockProvider,
    private val json: Json,
) : OfflineMutationSyncHandler {

    override suspend fun drainPendingMutations(): SyncDrainResult {
        val queue = pendingMutationDao.getPendingFifo().filter {
            it.entityType == ENTITY_TYPE_CALCULATION &&
                it.status != PendingMutationStatus.NEEDS_RECOVERY
        }

        if (queue.isEmpty()) {
            return SyncDrainResult.Synced
        }

        var hadTransientFailure = false
        var hadTerminalFailure = false

        for (mutation in queue) {
            val nowMs = clockProvider.wallTimeMs()
            pendingMutationDao.updateStatusAndRetry(
                id = mutation.id,
                status = PendingMutationStatus.IN_FLIGHT,
                retryCount = mutation.retryCount,
                lastError = mutation.lastError,
                updatedAt = nowMs,
            )

            when (val outcome = processMutation(mutation, nowMs)) {
                MutationOutcome.Success -> Unit
                MutationOutcome.TransientFailure -> {
                    hadTransientFailure = true
                    // Preserve strict FIFO ordering once a transient transport/server error occurs.
                    break
                }

                MutationOutcome.TerminalFailure -> {
                    hadTerminalFailure = true
                }
            }
        }

        return when {
            hadTransientFailure -> SyncDrainResult.RetryLater
            hadTerminalFailure -> SyncDrainResult.CompletedWithFailures
            else -> SyncDrainResult.Synced
        }
    }

    private suspend fun processMutation(
        mutation: PendingMutationEntity,
        nowMs: Long,
    ): MutationOutcome = when (mutation.operation) {
        OP_CREATE -> handleCreate(mutation, nowMs)
        OP_UPDATE -> handleUpdate(mutation, nowMs)
        OP_DELETE -> handleDelete(mutation, nowMs)
        else -> markTerminalFailure(
            mutation = mutation,
            errorMessage = "Unknown operation: ${mutation.operation}",
            nowMs = nowMs,
        )
    }

    private suspend fun handleCreate(
        mutation: PendingMutationEntity,
        nowMs: Long,
    ): MutationOutcome {
        val baseRequest = runCatching {
            json.decodeFromString<CreateCalculationRequestDto>(mutation.payloadJson)
        }.getOrElse { ex ->
            return markTerminalFailure(mutation, ex.message ?: "Invalid create payload", nowMs)
        }.copy(clientMutationId = mutation.clientMutationId)

        val primaryResult = remoteDataSource.createCalculation(baseRequest)
        val finalResult = if (
            primaryResult is AppResult.Error &&
            primaryResult.error is AppError.SubscriptionInactive
        ) {
            val leasePayload = decodeLeasePayload(mutation.leaseJson)
            val leaseSignature = mutation.leaseSignature?.takeIf { it.isNotBlank() }
            if (leasePayload != null && leaseSignature != null) {
                remoteDataSource.recoverOfflineCalculation(
                    OfflineRecoveryRequestDto(
                        clientMutationId = mutation.clientMutationId,
                        clientCreatedAt = mutation.createdAt,
                        leasePayload = leasePayload,
                        leaseSignature = leaseSignature,
                        calculationData = baseRequest,
                    ),
                )
            } else {
                primaryResult
            }
        } else {
            primaryResult
        }

        return when (finalResult) {
            is AppResult.Success -> {
                val dto = finalResult.data
                val existingLocal = calculationDao.getByLocalId(mutation.entityLocalId)
                val targetLocalId = existingLocal?.localId ?: mutation.entityLocalId
                val syncedEntity = dto.toEntity(
                    localId = targetLocalId,
                    syncStatus = SyncStatus.SYNCED,
                    fallbackNowMs = nowMs,
                ).copy(
                    clientMutationId = mutation.clientMutationId,
                    clientPayloadHash = dto.clientPayloadHash ?: mutation.payloadHash,
                )
                val syncedPlots = dto.toPlotEntities(
                    calculationLocalId = targetLocalId,
                    fallbackNowMs = nowMs,
                    json = json,
                )
                calculationDao.upsert(syncedEntity)
                plotDao.deleteByCalculation(targetLocalId)
                if (syncedPlots.isNotEmpty()) {
                    plotDao.upsertAll(syncedPlots)
                }
                pendingMutationDao.deleteById(mutation.id)
                MutationOutcome.Success
            }

            is AppResult.Error -> handleErrorOutcome(mutation, finalResult.error, nowMs)
        }
    }

    private suspend fun handleUpdate(
        mutation: PendingMutationEntity,
        nowMs: Long,
    ): MutationOutcome {
        val local = calculationDao.getByLocalId(mutation.entityLocalId)
        if (local == null) {
            pendingMutationDao.deleteById(mutation.id)
            return MutationOutcome.Success
        }

        val serverId = local.serverId
        if (serverId == null) {
            return if (local.syncStatus == SyncStatus.FAILED_NEEDS_RECOVERY) {
                markTerminalFailure(mutation, "Parent calculation requires recovery", nowMs)
            } else {
                markTransientFailure(mutation, "Waiting for serverId from create mutation", nowMs)
            }
        }

        val request = runCatching {
            json.decodeFromString<UpdateCalculationRequestDto>(mutation.payloadJson)
        }.getOrElse { ex ->
            return markTerminalFailure(mutation, ex.message ?: "Invalid update payload", nowMs)
        }

        return when (val result = remoteDataSource.updateCalculation(serverId, request)) {
            is AppResult.Success -> {
                val dto = result.data
                val syncedEntity = dto.toEntity(
                    localId = local.localId,
                    syncStatus = SyncStatus.SYNCED,
                    fallbackNowMs = nowMs,
                )
                val syncedPlots = dto.toPlotEntities(
                    calculationLocalId = local.localId,
                    fallbackNowMs = nowMs,
                    json = json,
                )
                calculationDao.upsert(syncedEntity)
                plotDao.deleteByCalculation(local.localId)
                if (syncedPlots.isNotEmpty()) {
                    plotDao.upsertAll(syncedPlots)
                }
                pendingMutationDao.deleteById(mutation.id)
                MutationOutcome.Success
            }

            is AppResult.Error -> handleErrorOutcome(mutation, result.error, nowMs)
        }
    }

    private suspend fun handleDelete(
        mutation: PendingMutationEntity,
        nowMs: Long,
    ): MutationOutcome {
        val local = calculationDao.getByLocalId(mutation.entityLocalId)
        val serverId = local?.serverId ?: decodeDeleteServerId(mutation.payloadJson)

        if (serverId == null) {
            if (local != null) {
                calculationDao.deleteByLocalId(local.localId)
            }
            pendingMutationDao.deleteById(mutation.id)
            return MutationOutcome.Success
        }

        return when (val result = remoteDataSource.deleteCalculation(serverId)) {
            is AppResult.Success -> {
                if (local != null) {
                    calculationDao.deleteByLocalId(local.localId)
                }
                pendingMutationDao.deleteById(mutation.id)
                MutationOutcome.Success
            }

            is AppResult.Error -> {
                if (result.error is AppError.NotFound) {
                    if (local != null) {
                        calculationDao.deleteByLocalId(local.localId)
                    }
                    pendingMutationDao.deleteById(mutation.id)
                    MutationOutcome.Success
                } else {
                    handleErrorOutcome(mutation, result.error, nowMs)
                }
            }
        }
    }

    private suspend fun handleErrorOutcome(
        mutation: PendingMutationEntity,
        error: AppError,
        nowMs: Long,
    ): MutationOutcome {
        val errorSummary = error.summaryMessage()
        return if (error.isTransientFailure()) {
            markTransientFailure(mutation, errorSummary, nowMs)
        } else {
            markTerminalFailure(mutation, errorSummary, nowMs)
        }
    }

    private suspend fun markTransientFailure(
        mutation: PendingMutationEntity,
        errorMessage: String,
        nowMs: Long,
    ): MutationOutcome {
        pendingMutationDao.updateStatusAndRetry(
            id = mutation.id,
            status = PendingMutationStatus.FAILED,
            retryCount = mutation.retryCount + 1,
            lastError = errorMessage,
            updatedAt = nowMs,
        )
        return MutationOutcome.TransientFailure
    }

    private suspend fun markTerminalFailure(
        mutation: PendingMutationEntity,
        errorMessage: String,
        nowMs: Long,
    ): MutationOutcome {
        pendingMutationDao.updateStatusAndRetry(
            id = mutation.id,
            status = PendingMutationStatus.NEEDS_RECOVERY,
            retryCount = mutation.retryCount + 1,
            lastError = errorMessage,
            updatedAt = nowMs,
        )
        calculationDao.updateSyncStatus(
            localId = mutation.entityLocalId,
            syncStatus = SyncStatus.FAILED_NEEDS_RECOVERY,
            updatedAt = nowMs,
        )
        return MutationOutcome.TerminalFailure
    }

    private fun decodeLeasePayload(rawLeaseJson: String?): ProOfflineLeasePayload? {
        if (rawLeaseJson.isNullOrBlank()) return null
        return runCatching {
            json.decodeFromString<ProOfflineLeasePayload>(rawLeaseJson)
        }.getOrNull() ?: runCatching {
            json.decodeFromString<SignedOfflineLease>(rawLeaseJson).payload
        }.getOrNull()
    }

    private fun decodeDeleteServerId(payloadJson: String): String? =
        runCatching {
            json.decodeFromString<DeleteMutationPayloadDto>(payloadJson).serverId
        }.getOrNull()?.takeIf { it.isNotBlank() }

    private fun AppError.summaryMessage(): String = when (this) {
        is AppError.SessionRevoked -> serverMessage ?: "SESSION_REVOKED"
        is AppError.SubscriptionInactive -> serverMessage ?: "SUBSCRIPTION_INACTIVE"
        is AppError.RateLimitExceeded -> serverMessage ?: "RATE_LIMIT_EXCEEDED"
        is AppError.ValidationError -> serverMessage ?: "VALIDATION_ERROR"
        is AppError.Unauthorized -> serverMessage ?: "UNAUTHORIZED"
        is AppError.Forbidden -> serverMessage ?: "FORBIDDEN"
        is AppError.NotFound -> serverMessage ?: "NOT_FOUND"
        is AppError.Conflict -> serverMessage ?: "CONFLICT"
        is AppError.NetworkError -> causeMessage ?: "NETWORK_ERROR"
        is AppError.Timeout -> causeMessage ?: "TIMEOUT"
        is AppError.ServerError -> serverMessage ?: "SERVER_ERROR_$statusCode"
        is AppError.Unknown -> serverMessage ?: "UNKNOWN_ERROR"
    }

    private enum class MutationOutcome {
        Success,
        TransientFailure,
        TerminalFailure,
    }

    companion object {
        const val ENTITY_TYPE_CALCULATION = "CALCULATION"
        const val OP_CREATE = "CREATE"
        const val OP_UPDATE = "UPDATE"
        const val OP_DELETE = "DELETE"
    }
}
