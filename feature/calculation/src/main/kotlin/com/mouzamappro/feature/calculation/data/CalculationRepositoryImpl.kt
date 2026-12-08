package com.mouzamappro.feature.calculation.data

import com.mouzamappro.core.common.AppError
import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.database.PendingMutationStatus
import com.mouzamappro.core.database.SyncStatus
import com.mouzamappro.core.database.dao.CalculationDao
import com.mouzamappro.core.database.dao.PendingMutationDao
import com.mouzamappro.core.database.dao.PlotDao
import com.mouzamappro.core.database.entity.CalculationEntity
import com.mouzamappro.core.database.entity.PendingMutationEntity
import com.mouzamappro.core.database.entity.PlotEntity
import com.mouzamappro.core.offline.NetworkMonitor
import com.mouzamappro.core.offline.OfflineSyncScheduler
import com.mouzamappro.core.offline.ProOfflineLeasePayload
import com.mouzamappro.core.offline.SessionStore
import com.mouzamappro.core.offline.SignedOfflineLease
import com.mouzamappro.core.offline.SystemClockProvider
import com.mouzamappro.feature.calculation.domain.CalculationFilter
import com.mouzamappro.feature.calculation.domain.CalculationPayloadHasher
import com.mouzamappro.feature.calculation.domain.CalculationRecord
import com.mouzamappro.feature.calculation.domain.CalculationRepository
import com.mouzamappro.feature.calculation.domain.CalculationShare
import com.mouzamappro.feature.calculation.domain.CalculationSortBy
import com.mouzamappro.feature.calculation.domain.CalculationValidator
import com.mouzamappro.feature.calculation.domain.CreateCalculationInput
import com.mouzamappro.feature.calculation.domain.MeasurementStats
import com.mouzamappro.feature.calculation.domain.SQ_FT_PER_SQ_LINK
import com.mouzamappro.feature.calculation.domain.ShareUser
import com.mouzamappro.feature.calculation.domain.UpdateCalculationInput
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CalculationRepositoryImpl @Inject constructor(
    private val remoteDataSource: CalculationRemoteDataSource,
    private val calculationDao: CalculationDao,
    private val plotDao: PlotDao,
    private val pendingMutationDao: PendingMutationDao,
    private val sessionStore: SessionStore,
    private val networkMonitor: NetworkMonitor,
    private val offlineSyncScheduler: OfflineSyncScheduler,
    private val clockProvider: SystemClockProvider,
    private val json: Json,
) : CalculationRepository {

    private val sharedWithMeFlow = MutableStateFlow<List<CalculationRecord>>(emptyList())
    private val measurementStatsFlow = MutableStateFlow<MeasurementStats?>(null)
    private val shareCountsByServerIdFlow = MutableStateFlow<Map<String, Int>>(emptyMap())

    override fun observeOwnedCalculations(filter: CalculationFilter): Flow<List<CalculationRecord>> =
        combine(
            calculationDao.observeAll(),
            plotDao.observeAll(),
            shareCountsByServerIdFlow,
        ) { calculations, allPlots, shareCounts ->
            val plotsByCalcId = allPlots.groupBy { it.calculationLocalId }
            val trimmedSearch = filter.searchTerm.trim()

            val mapped = calculations.map { entity ->
                entity.toDomain(
                    plotEntities = plotsByCalcId[entity.localId].orEmpty(),
                    shareCount = entity.serverId?.let { shareCounts[it] } ?: 0,
                    json = json,
                )
            }

            val filtered = if (trimmedSearch.isEmpty()) {
                mapped
            } else {
                mapped.filter { record ->
                    record.name.contains(trimmedSearch, ignoreCase = true) ||
                        (record.mapName?.contains(trimmedSearch, ignoreCase = true) == true)
                }
            }

            when (filter.sortBy) {
                CalculationSortBy.NEWEST -> filtered.sortedByDescending { it.updatedAt }
                CalculationSortBy.OLDEST -> filtered.sortedBy { it.updatedAt }
                CalculationSortBy.NAME_ASC -> filtered.sortedBy { it.name.lowercase() }
                CalculationSortBy.NAME_DESC -> filtered.sortedByDescending { it.name.lowercase() }
            }
        }

    override fun observeSharedWithMe(): Flow<List<CalculationRecord>> = sharedWithMeFlow.asStateFlow()

    override fun observeMeasurementStats(): Flow<MeasurementStats?> = measurementStatsFlow.asStateFlow()

    override suspend fun refreshOwnedCalculations(
        page: Int,
        limit: Int,
        searchTerm: String?,
        sortBy: CalculationSortBy,
    ): AppResult<Unit> =
        when (val result = remoteDataSource.getCalculations(page, limit, searchTerm, sortBy)) {
            is AppResult.Success -> {
                val nowMs = clockProvider.wallTimeMs()
                val remoteIds = HashSet<String>(result.data.size)
                val updatedShareCounts = shareCountsByServerIdFlow.value.toMutableMap()

                for (dto in result.data) {
                    remoteIds += dto.id
                    updatedShareCounts[dto.id] = dto.shareCount
                    reconcileRemoteCalculation(dto = dto, fallbackNowMs = nowMs)
                }

                if (page == 1 && searchTerm.isNullOrBlank() && result.data.size < limit) {
                    val syncedLocal = calculationDao.getSynced()
                    for (local in syncedLocal) {
                        val serverId = local.serverId
                        if (serverId != null && serverId !in remoteIds) {
                            calculationDao.deleteByLocalId(local.localId)
                            updatedShareCounts.remove(serverId)
                        }
                    }
                }

                shareCountsByServerIdFlow.value = updatedShareCounts
                AppResult.Success(Unit)
            }

            is AppResult.Error -> result
        }

    override suspend fun refreshSharedWithMe(
        page: Int,
        limit: Int,
        searchTerm: String?,
        sortBy: CalculationSortBy,
    ): AppResult<Unit> =
        when (val result = remoteDataSource.getSharedWithMe(page, limit, searchTerm, sortBy)) {
            is AppResult.Success -> {
                val nowMs = clockProvider.wallTimeMs()
                sharedWithMeFlow.value = result.data.map { it.toDomain(nowMs) }
                AppResult.Success(Unit)
            }

            is AppResult.Error -> result
        }

    override suspend fun refreshMeasurementStats(): AppResult<MeasurementStats> =
        when (val result = remoteDataSource.getMeasurementStats()) {
            is AppResult.Success -> {
                val domain = result.data.toDomain()
                measurementStatsFlow.value = domain
                AppResult.Success(domain)
            }

            is AppResult.Error -> result
        }

    override suspend fun incrementPlotCount(): AppResult<MeasurementStats> =
        when (val result = remoteDataSource.incrementPlotCount()) {
            is AppResult.Success -> {
                val domain = result.data.toDomain()
                measurementStatsFlow.value = domain
                AppResult.Success(domain)
            }

            is AppResult.Error -> result
        }

    override suspend fun getCalculationDetail(localOrServerId: String): AppResult<CalculationRecord> {
        val local = calculationDao.getByLocalId(localOrServerId)
            ?: calculationDao.getByServerId(localOrServerId)

        if (local == null) {
            val sharedMatch = sharedWithMeFlow.value.firstOrNull {
                it.localId == localOrServerId || it.serverId == localOrServerId
            }
            if (!networkMonitor.isOnline.value) {
                return if (sharedMatch != null) {
                    AppResult.Success(sharedMatch)
                } else {
                    AppResult.Error(AppError.NotFound())
                }
            }
            return when (val remote = remoteDataSource.getCalculationById(localOrServerId)) {
                is AppResult.Success -> {
                    val nowMs = clockProvider.wallTimeMs()
                    val dto = remote.data
                    if (!dto.isShared) {
                        reconcileRemoteCalculation(dto, nowMs)
                        shareCountsByServerIdFlow.update { it + (dto.id to dto.shareCount) }
                    }
                    AppResult.Success(dto.toDomain(nowMs))
                }

                is AppResult.Error -> {
                    if (sharedMatch != null && remote.error.isTransientFailure()) {
                        AppResult.Success(sharedMatch)
                    } else {
                        remote
                    }
                }
            }
        }

        val serverId = local.serverId
        if (networkMonitor.isOnline.value && serverId != null && local.syncStatus == SyncStatus.SYNCED) {
            when (val remote = remoteDataSource.getCalculationById(serverId)) {
                is AppResult.Success -> {
                    val nowMs = clockProvider.wallTimeMs()
                    reconcileRemoteCalculation(remote.data, nowMs)
                    shareCountsByServerIdFlow.update { it + (remote.data.id to remote.data.shareCount) }
                }

                is AppResult.Error -> {
                    if (!remote.error.isTransientFailure()) {
                        return remote
                    }
                }
            }
        }

        val refreshedLocal = calculationDao.getByLocalId(local.localId) ?: local
        val plots = plotDao.getByCalculation(refreshedLocal.localId)
        val shareCount = refreshedLocal.serverId?.let { shareCountsByServerIdFlow.value[it] } ?: 0
        return AppResult.Success(refreshedLocal.toDomain(plots, shareCount, json))
    }

    override suspend fun createCalculation(input: CreateCalculationInput): AppResult<CalculationRecord> {
        val normalizedInput = input.copy(
            name = input.name.trim(),
            mapName = input.mapName?.trim()?.takeIf { it.isNotEmpty() },
            scaleType = input.scaleType.trim().ifEmpty { "link" },
            plots = input.plots.map { plot ->
                plot.copy(plotNumber = plot.plotNumber.trim())
            },
        )

        val validation = CalculationValidator.validateCreateInput(normalizedInput)
        if (!validation.isValid) {
            return AppResult.Error(
                AppError.ValidationError(
                    fieldErrors = validation.fieldErrors,
                    serverMessage = validation.message,
                ),
            )
        }

        val nowMs = clockProvider.wallTimeMs()
        val localId = UUID.randomUUID().toString()
        val clientMutationId = normalizedInput.clientMutationId
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: UUID.randomUUID().toString()
        val payloadHash = CalculationPayloadHasher.hash(normalizedInput)

        val entity = CalculationEntity(
            localId = localId,
            serverId = null,
            name = normalizedInput.name,
            mapName = normalizedInput.mapName,
            scaleType = normalizedInput.scaleType,
            scalePxPerUnit = normalizedInput.scalePxPerUnit,
            imageWidth = normalizedInput.imageWidth,
            imageHeight = normalizedInput.imageHeight,
            totalAreaSqFt = normalizedInput.plots.sumOf { it.areaSqLink * SQ_FT_PER_SQ_LINK },
            totalShotok = normalizedInput.plots.sumOf { it.areaShotok },
            syncStatus = SyncStatus.PENDING_CREATE,
            clientMutationId = clientMutationId,
            clientPayloadHash = payloadHash,
            createdAt = nowMs,
            updatedAt = nowMs,
        )

        val plotEntities = normalizedInput.plots.mapIndexed { index, plot ->
            PlotEntity(
                localId = UUID.randomUUID().toString(),
                calculationLocalId = localId,
                serverId = null,
                label = plot.plotNumber,
                pointsJson = json.encodeToString(plot.points.map { it.toDto() }),
                areaSqFt = plot.areaSqLink * SQ_FT_PER_SQ_LINK,
                shotok = plot.areaShotok,
                sortOrder = index,
                updatedAt = nowMs,
            )
        }

        val requestDto = CreateCalculationRequestDto(
            clientMutationId = clientMutationId,
            name = normalizedInput.name,
            mapName = normalizedInput.mapName,
            scaleType = normalizedInput.scaleType,
            scalePxPerUnit = normalizedInput.scalePxPerUnit,
            imageWidth = normalizedInput.imageWidth,
            imageHeight = normalizedInput.imageHeight,
            plots = normalizedInput.plots.map { it.toDto() },
        )

        val (leasePayloadJson, leaseSignature) = captureActiveLeaseSnapshot()

        calculationDao.upsert(entity)
        plotDao.upsertAll(plotEntities)
        pendingMutationDao.insert(
            PendingMutationEntity(
                clientMutationId = clientMutationId,
                entityType = CalculationSyncHandler.ENTITY_TYPE_CALCULATION,
                entityLocalId = localId,
                operation = CalculationSyncHandler.OP_CREATE,
                payloadJson = json.encodeToString(requestDto),
                payloadHash = payloadHash,
                leaseJson = leasePayloadJson,
                leaseSignature = leaseSignature,
                status = PendingMutationStatus.PENDING,
                retryCount = 0,
                lastError = null,
                createdAt = nowMs,
                updatedAt = nowMs,
            ),
        )

        offlineSyncScheduler.enqueueImmediateSync()
        return AppResult.Success(entity.toDomain(plotEntities, shareCount = 0, json = json))
    }

    override suspend fun updateCalculation(
        localId: String,
        input: UpdateCalculationInput,
    ): AppResult<CalculationRecord> {
        val existing = calculationDao.getByLocalId(localId)
            ?: calculationDao.getByServerId(localId)
            ?: return AppResult.Error(AppError.NotFound())

        val nextName = input.name?.trim() ?: existing.name
        val nextMapName = when {
            input.clearMapName -> null
            input.mapName != null -> input.mapName.trim().takeIf { it.isNotEmpty() }
            else -> existing.mapName
        }

        val validation = CalculationValidator.validateMetadata(nextName, nextMapName)
        if (!validation.isValid) {
            return AppResult.Error(
                AppError.ValidationError(
                    fieldErrors = validation.fieldErrors,
                    serverMessage = validation.message,
                ),
            )
        }

        val existingPlots = plotDao.getByCalculation(existing.localId)
        val nowMs = clockProvider.wallTimeMs()
        val updatedPlotEntities = input.plots?.mapIndexed { index, plot ->
            PlotEntity(
                localId = UUID.randomUUID().toString(),
                calculationLocalId = existing.localId,
                serverId = null,
                label = plot.plotNumber.trim(),
                pointsJson = json.encodeToString(plot.points.map { it.toDto() }),
                areaSqFt = plot.areaSqLink * SQ_FT_PER_SQ_LINK,
                shotok = plot.areaShotok,
                sortOrder = index,
                updatedAt = nowMs,
            )
        }

        val effectivePlots = updatedPlotEntities ?: existingPlots
        val nextTotalSqFt = updatedPlotEntities?.sumOf { it.areaSqFt } ?: existing.totalAreaSqFt
        val nextTotalShotok = updatedPlotEntities?.sumOf { it.shotok } ?: existing.totalShotok

        val pendingEntity = existing.copy(
            name = nextName,
            mapName = nextMapName,
            scaleType = input.scaleType?.trim()?.ifEmpty { existing.scaleType } ?: existing.scaleType,
            scalePxPerUnit = input.scalePxPerUnit ?: existing.scalePxPerUnit,
            imageWidth = input.imageWidth ?: existing.imageWidth,
            imageHeight = input.imageHeight ?: existing.imageHeight,
            totalAreaSqFt = nextTotalSqFt,
            totalShotok = nextTotalShotok,
            syncStatus = if (existing.serverId == null) SyncStatus.PENDING_CREATE else SyncStatus.PENDING_UPDATE,
            updatedAt = nowMs,
        )

        calculationDao.upsert(pendingEntity)
        if (updatedPlotEntities != null) {
            plotDao.deleteByCalculation(existing.localId)
            plotDao.upsertAll(updatedPlotEntities)
        }

        val requestDto = input.toRequestDto()
        val serverId = existing.serverId
        if (networkMonitor.isOnline.value && serverId != null) {
            return when (val remote = remoteDataSource.updateCalculation(serverId, requestDto)) {
                is AppResult.Success -> {
                    val synced = remote.data.toEntity(
                        localId = existing.localId,
                        syncStatus = SyncStatus.SYNCED,
                        fallbackNowMs = nowMs,
                    )
                    val syncedPlots = remote.data.toPlotEntities(
                        calculationLocalId = existing.localId,
                        fallbackNowMs = nowMs,
                        json = json,
                    )
                    calculationDao.upsert(synced)
                    plotDao.deleteByCalculation(existing.localId)
                    if (syncedPlots.isNotEmpty()) {
                        plotDao.upsertAll(syncedPlots)
                    }
                    shareCountsByServerIdFlow.update { it + (remote.data.id to remote.data.shareCount) }
                    AppResult.Success(synced.toDomain(syncedPlots, remote.data.shareCount, json))
                }

                is AppResult.Error -> {
                    if (remote.error.isTransientFailure()) {
                        enqueueUpdateMutation(existing.localId, requestDto, nowMs)
                        val shareCount = shareCountsByServerIdFlow.value[serverId] ?: 0
                        AppResult.Success(pendingEntity.toDomain(effectivePlots, shareCount, json))
                    } else {
                        calculationDao.upsert(existing)
                        if (updatedPlotEntities != null) {
                            plotDao.deleteByCalculation(existing.localId)
                            plotDao.upsertAll(existingPlots)
                        }
                        remote
                    }
                }
            }
        }

        enqueueUpdateMutation(existing.localId, requestDto, nowMs)
        val shareCount = serverId?.let { shareCountsByServerIdFlow.value[it] } ?: 0
        return AppResult.Success(pendingEntity.toDomain(effectivePlots, shareCount, json))
    }

    override suspend fun deleteCalculation(localId: String): AppResult<Unit> {
        val existing = calculationDao.getByLocalId(localId)
            ?: calculationDao.getByServerId(localId)
            ?: return AppResult.Error(AppError.NotFound())

        val serverId = existing.serverId
        if (serverId == null) {
            removePendingMutationsForCalculation(existing.localId)
            plotDao.deleteByCalculation(existing.localId)
            calculationDao.deleteByLocalId(existing.localId)
            return AppResult.Success(Unit)
        }

        val nowMs = clockProvider.wallTimeMs()
        calculationDao.updateSyncStatus(
            localId = existing.localId,
            syncStatus = SyncStatus.PENDING_DELETE,
            serverId = serverId,
            updatedAt = nowMs,
        )

        if (networkMonitor.isOnline.value) {
            return when (val remote = remoteDataSource.deleteCalculation(serverId)) {
                is AppResult.Success -> {
                    removePendingMutationsForCalculation(existing.localId)
                    calculationDao.deleteByLocalId(existing.localId)
                    shareCountsByServerIdFlow.update { it - serverId }
                    AppResult.Success(Unit)
                }

                is AppResult.Error -> when {
                    remote.error is AppError.NotFound -> {
                        removePendingMutationsForCalculation(existing.localId)
                        calculationDao.deleteByLocalId(existing.localId)
                        shareCountsByServerIdFlow.update { it - serverId }
                        AppResult.Success(Unit)
                    }

                    remote.error.isTransientFailure() -> {
                        enqueueDeleteMutation(existing.localId, serverId, nowMs)
                        AppResult.Success(Unit)
                    }

                    else -> {
                        calculationDao.updateSyncStatus(
                            localId = existing.localId,
                            syncStatus = existing.syncStatus,
                            serverId = serverId,
                            updatedAt = existing.updatedAt,
                        )
                        remote
                    }
                }
            }
        }

        enqueueDeleteMutation(existing.localId, serverId, nowMs)
        return AppResult.Success(Unit)
    }

    override suspend fun searchShareRecipients(query: String): AppResult<List<ShareUser>> {
        val validation = CalculationValidator.validateShareSearch(query)
        if (!validation.isValid) {
            return AppResult.Error(
                AppError.ValidationError(
                    fieldErrors = validation.fieldErrors,
                    serverMessage = validation.message,
                ),
            )
        }
        return when (val result = remoteDataSource.searchShareRecipients(query)) {
            is AppResult.Success -> AppResult.Success(result.data.map { it.toDomain() })
            is AppResult.Error -> result
        }
    }

    override suspend fun getCalculationShares(serverId: String): AppResult<List<CalculationShare>> =
        when (val result = remoteDataSource.getCalculationShares(serverId)) {
            is AppResult.Success -> AppResult.Success(result.data.map { it.toDomain() })
            is AppResult.Error -> result
        }

    override suspend fun shareCalculation(
        serverId: String,
        recipientId: String,
    ): AppResult<CalculationShare> {
        val request = ShareCalculationRequestDto(recipientId = recipientId.trim())
        return when (val result = remoteDataSource.shareCalculation(serverId, request)) {
            is AppResult.Success -> {
                shareCountsByServerIdFlow.update { current ->
                    current + (serverId to ((current[serverId] ?: 0) + 1))
                }
                AppResult.Success(result.data.toDomain())
            }

            is AppResult.Error -> result
        }
    }

    override suspend fun revokeCalculationShare(
        serverId: String,
        recipientId: String,
    ): AppResult<Unit> =
        when (val result = remoteDataSource.revokeCalculationShare(serverId, recipientId)) {
            is AppResult.Success -> {
                sharedWithMeFlow.update { items ->
                    items.filterNot { it.serverId == serverId || it.localId == serverId }
                }
                shareCountsByServerIdFlow.update { current ->
                    val existingCount = current[serverId]
                    if (existingCount != null && existingCount > 0) {
                        current + (serverId to (existingCount - 1))
                    } else {
                        current
                    }
                }
                AppResult.Success(Unit)
            }

            is AppResult.Error -> result
        }

    override fun triggerManualSync() {
        offlineSyncScheduler.enqueueImmediateSync()
    }

    private suspend fun reconcileRemoteCalculation(dto: CalculationDto, fallbackNowMs: Long) {
        val existing = calculationDao.getByServerId(dto.id)
            ?: dto.clientMutationId?.let { mutationId ->
                calculationDao.getByLocalId(mutationId)
            }

        if (existing != null && existing.syncStatus != SyncStatus.SYNCED) {
            return
        }

        val targetLocalId = existing?.localId ?: dto.id
        val entity = dto.toEntity(
            localId = targetLocalId,
            syncStatus = SyncStatus.SYNCED,
            fallbackNowMs = fallbackNowMs,
        )
        val plots = dto.toPlotEntities(
            calculationLocalId = targetLocalId,
            fallbackNowMs = fallbackNowMs,
            json = json,
        )
        calculationDao.upsert(entity)
        plotDao.deleteByCalculation(targetLocalId)
        if (plots.isNotEmpty()) {
            plotDao.upsertAll(plots)
        }
    }

    private suspend fun enqueueUpdateMutation(
        entityLocalId: String,
        requestDto: UpdateCalculationRequestDto,
        nowMs: Long,
    ) {
        val payloadJson = json.encodeToString(requestDto)
        pendingMutationDao.insert(
            PendingMutationEntity(
                clientMutationId = UUID.randomUUID().toString(),
                entityType = CalculationSyncHandler.ENTITY_TYPE_CALCULATION,
                entityLocalId = entityLocalId,
                operation = CalculationSyncHandler.OP_UPDATE,
                payloadJson = payloadJson,
                payloadHash = payloadJson.hashCode().toString(),
                leaseJson = null,
                leaseSignature = null,
                status = PendingMutationStatus.PENDING,
                retryCount = 0,
                lastError = null,
                createdAt = nowMs,
                updatedAt = nowMs,
            ),
        )
        offlineSyncScheduler.enqueueImmediateSync()
    }

    private suspend fun enqueueDeleteMutation(
        entityLocalId: String,
        serverId: String,
        nowMs: Long,
    ) {
        val payloadJson = json.encodeToString(DeleteMutationPayloadDto(serverId = serverId))
        pendingMutationDao.insert(
            PendingMutationEntity(
                clientMutationId = UUID.randomUUID().toString(),
                entityType = CalculationSyncHandler.ENTITY_TYPE_CALCULATION,
                entityLocalId = entityLocalId,
                operation = CalculationSyncHandler.OP_DELETE,
                payloadJson = payloadJson,
                payloadHash = serverId,
                leaseJson = null,
                leaseSignature = null,
                status = PendingMutationStatus.PENDING,
                retryCount = 0,
                lastError = null,
                createdAt = nowMs,
                updatedAt = nowMs,
            ),
        )
        offlineSyncScheduler.enqueueImmediateSync()
    }

    private suspend fun removePendingMutationsForCalculation(entityLocalId: String) {
        val pending = pendingMutationDao.getPendingFifo()
        for (mutation in pending) {
            if (
                mutation.entityType == CalculationSyncHandler.ENTITY_TYPE_CALCULATION &&
                mutation.entityLocalId == entityLocalId
            ) {
                pendingMutationDao.deleteById(mutation.id)
            }
        }
    }

    private suspend fun captureActiveLeaseSnapshot(): Pair<String?, String?> {
        val rawSignedLease = sessionStore.currentSession().signedOfflineLeaseJson
            ?.takeIf { it.isNotBlank() }
            ?: return null to null

        val signedLease = runCatching {
            json.decodeFromString<SignedOfflineLease>(rawSignedLease)
        }.getOrNull() ?: return null to null

        val payloadJson = json.encodeToString(ProOfflineLeasePayload.serializer(), signedLease.payload)
        return payloadJson to signedLease.signature
    }
}

internal fun AppError.isTransientFailure(): Boolean = when (this) {
    is AppError.NetworkError,
    is AppError.Timeout,
    is AppError.ServerError,
    is AppError.RateLimitExceeded,
    is AppError.Unauthorized,
    is AppError.SessionRevoked,
    -> true

    is AppError.SubscriptionInactive,
    is AppError.ValidationError,
    is AppError.Forbidden,
    is AppError.NotFound,
    is AppError.Conflict,
    is AppError.Unknown,
    -> false
}
