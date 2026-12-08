package com.mouzamappro.feature.calculation.data

import com.mouzamappro.core.database.SyncStatus
import com.mouzamappro.core.database.entity.CalculationEntity
import com.mouzamappro.core.database.entity.PlotEntity
import com.mouzamappro.core.offline.ProOfflineLeasePayload
import com.mouzamappro.feature.calculation.domain.CalculationRecord
import com.mouzamappro.feature.calculation.domain.MeasurementStats
import com.mouzamappro.feature.calculation.domain.PlotInput
import com.mouzamappro.feature.calculation.domain.PlotPoint
import com.mouzamappro.feature.calculation.domain.PlotRecord
import com.mouzamappro.feature.calculation.domain.CalculationShare
import com.mouzamappro.feature.calculation.domain.SHOTOK_PER_KATHA
import com.mouzamappro.feature.calculation.domain.SQ_FT_PER_SQ_LINK
import com.mouzamappro.feature.calculation.domain.SQ_LINK_PER_SHOTOK
import com.mouzamappro.feature.calculation.domain.ShareUser
import com.mouzamappro.feature.calculation.domain.UpdateCalculationInput
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.Instant
import java.util.UUID

@Serializable
data class PlotPointDto(
    val x: Double,
    val y: Double,
)

@Serializable
data class PlotDto(
    val id: String? = null,
    val plotNumber: String,
    val points: List<PlotPointDto> = emptyList(),
    val areaSqLink: Double = 0.0,
    val areaShotok: Double = 0.0,
    val areaKatha: Double = 0.0,
)

@Serializable
data class ShareUserDto(
    val id: String,
    val name: String = "",
    val email: String = "",
    val imageUrl: String? = null,
    val role: String? = null,
)

@Serializable
data class CalculationShareDto(
    val id: String,
    val calculationId: String,
    val ownerId: String,
    val recipientId: String,
    val permission: String = "VIEW",
    val createdAt: String = "",
    val recipient: ShareUserDto,
)

@Serializable
data class CalculationDto(
    val id: String,
    val userId: String = "",
    val name: String,
    val mapName: String? = null,
    val scaleType: String = "link",
    val scalePxPerUnit: Double? = null,
    val imageWidth: Int? = null,
    val imageHeight: Int? = null,
    val plots: List<PlotDto> = emptyList(),
    val shareCount: Int = 0,
    val isShared: Boolean = false,
    val sharePermission: String? = null,
    val sharedAt: String? = null,
    val sharedBy: ShareUserDto? = null,
    val clientMutationId: String? = null,
    val clientPayloadHash: String? = null,
    val createdAt: String = "",
    val updatedAt: String = "",
)

@Serializable
data class MeasurementStatsDto(
    val userId: String,
    val plotsCompleted: Int = 0,
    val calculationsCount: Int = 0,
    val lastActivityAt: String = "",
)

@Serializable
data class PlotInputDto(
    val plotNumber: String,
    val points: List<PlotPointDto>,
    val areaSqLink: Double = 0.0,
    val areaShotok: Double = 0.0,
    val areaKatha: Double = 0.0,
)

@Serializable
data class CreateCalculationRequestDto(
    val clientMutationId: String? = null,
    val name: String,
    val mapName: String? = null,
    val scaleType: String = "link",
    val scalePxPerUnit: Double? = null,
    val imageWidth: Int? = null,
    val imageHeight: Int? = null,
    val plots: List<PlotInputDto>,
)

@Serializable
data class UpdateCalculationRequestDto(
    val name: String? = null,
    val mapName: String? = null,
    val clearMapName: Boolean = false,
    val scaleType: String? = null,
    val scalePxPerUnit: Double? = null,
    val imageWidth: Int? = null,
    val imageHeight: Int? = null,
    val plots: List<PlotInputDto>? = null,
)

@Serializable
data class DeleteMutationPayloadDto(
    val serverId: String? = null,
)

@Serializable
data class OfflineRecoveryRequestDto(
    val clientMutationId: String,
    val clientCreatedAt: Long,
    val leasePayload: ProOfflineLeasePayload,
    val leaseSignature: String,
    val calculationData: CreateCalculationRequestDto,
)

@Serializable
data class ShareCalculationRequestDto(
    val recipientId: String? = null,
    val identifier: String? = null,
)

internal fun parseIsoTimestampOrFallback(raw: String?, fallbackMs: Long): Long {
    if (raw.isNullOrBlank()) return fallbackMs
    return runCatching { Instant.parse(raw.trim()).toEpochMilli() }.getOrDefault(fallbackMs)
}

internal fun PlotPointDto.toDomain(): PlotPoint = PlotPoint(x = x, y = y)

internal fun PlotPoint.toDto(): PlotPointDto = PlotPointDto(x = x, y = y)

internal fun PlotInput.toDto(): PlotInputDto = PlotInputDto(
    plotNumber = plotNumber.trim(),
    points = points.map { it.toDto() },
    areaSqLink = areaSqLink,
    areaShotok = areaShotok,
    areaKatha = areaKatha,
)

internal fun ShareUserDto.toDomain(): ShareUser = ShareUser(
    id = id,
    name = name,
    email = email,
    imageUrl = imageUrl,
    role = role,
)

internal fun CalculationShareDto.toDomain(): CalculationShare = CalculationShare(
    id = id,
    calculationId = calculationId,
    ownerId = ownerId,
    recipientId = recipientId,
    permission = permission,
    createdAt = createdAt,
    recipient = recipient.toDomain(),
)

internal fun MeasurementStatsDto.toDomain(): MeasurementStats = MeasurementStats(
    userId = userId,
    plotsCompleted = plotsCompleted,
    calculationsCount = calculationsCount,
    lastActivityAt = lastActivityAt,
)

internal fun PlotDto.toDomain(sortOrder: Int): PlotRecord = PlotRecord(
    localId = id ?: UUID.randomUUID().toString(),
    serverId = id,
    plotNumber = plotNumber,
    points = points.map { it.toDomain() },
    areaSqLink = areaSqLink,
    areaShotok = areaShotok,
    areaKatha = areaKatha,
    areaSqFt = areaSqLink * SQ_FT_PER_SQ_LINK,
    sortOrder = sortOrder,
)

internal fun CalculationDto.toDomain(fallbackNowMs: Long): CalculationRecord {
    val domainPlots = plots.mapIndexed { index, plot -> plot.toDomain(index) }
    return CalculationRecord(
        localId = id,
        serverId = id,
        name = name,
        mapName = mapName,
        scaleType = scaleType,
        scalePxPerUnit = scalePxPerUnit,
        imageWidth = imageWidth,
        imageHeight = imageHeight,
        plots = domainPlots,
        totalAreaSqFt = domainPlots.sumOf { it.areaSqFt },
        totalShotok = domainPlots.sumOf { it.areaShotok },
        syncStatus = SyncStatus.SYNCED,
        clientMutationId = clientMutationId,
        clientPayloadHash = clientPayloadHash,
        shareCount = shareCount,
        isShared = isShared,
        sharePermission = sharePermission,
        sharedAt = sharedAt,
        sharedBy = sharedBy?.toDomain(),
        createdAt = parseIsoTimestampOrFallback(createdAt, fallbackNowMs),
        updatedAt = parseIsoTimestampOrFallback(updatedAt, fallbackNowMs),
    )
}

internal fun CalculationDto.toEntity(
    localId: String,
    syncStatus: SyncStatus,
    fallbackNowMs: Long,
): CalculationEntity {
    val createdMs = parseIsoTimestampOrFallback(createdAt, fallbackNowMs)
    val updatedMs = parseIsoTimestampOrFallback(updatedAt, fallbackNowMs)
    val totalSqFt = plots.sumOf { it.areaSqLink * SQ_FT_PER_SQ_LINK }
    val totalShotok = plots.sumOf { it.areaShotok }
    return CalculationEntity(
        localId = localId,
        serverId = id,
        name = name,
        mapName = mapName,
        scaleType = scaleType,
        scalePxPerUnit = scalePxPerUnit,
        imageWidth = imageWidth,
        imageHeight = imageHeight,
        totalAreaSqFt = totalSqFt,
        totalShotok = totalShotok,
        syncStatus = syncStatus,
        clientMutationId = clientMutationId,
        clientPayloadHash = clientPayloadHash,
        createdAt = createdMs,
        updatedAt = updatedMs,
    )
}

internal fun CalculationDto.toPlotEntities(
    calculationLocalId: String,
    fallbackNowMs: Long,
    json: Json,
): List<PlotEntity> {
    val updatedMs = parseIsoTimestampOrFallback(updatedAt, fallbackNowMs)
    return plots.mapIndexed { index, dto ->
        PlotEntity(
            localId = dto.id ?: "${calculationLocalId}_plot_$index",
            calculationLocalId = calculationLocalId,
            serverId = dto.id,
            label = dto.plotNumber,
            pointsJson = json.encodeToString(dto.points),
            areaSqFt = dto.areaSqLink * SQ_FT_PER_SQ_LINK,
            shotok = dto.areaShotok,
            sortOrder = index,
            updatedAt = updatedMs,
        )
    }
}

internal fun CalculationEntity.toDomain(
    plotEntities: List<PlotEntity>,
    shareCount: Int,
    json: Json,
): CalculationRecord {
    val domainPlots = plotEntities
        .sortedBy { it.sortOrder }
        .map { it.toDomain(json) }
    return CalculationRecord(
        localId = localId,
        serverId = serverId,
        name = name,
        mapName = mapName,
        scaleType = scaleType,
        scalePxPerUnit = scalePxPerUnit,
        imageWidth = imageWidth,
        imageHeight = imageHeight,
        plots = domainPlots,
        totalAreaSqFt = totalAreaSqFt,
        totalShotok = totalShotok,
        syncStatus = syncStatus,
        clientMutationId = clientMutationId,
        clientPayloadHash = clientPayloadHash,
        shareCount = shareCount,
        isShared = false,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
}

internal fun PlotEntity.toDomain(json: Json): PlotRecord {
    val decodedPoints = runCatching {
        json.decodeFromString<List<PlotPointDto>>(pointsJson).map { it.toDomain() }
    }.getOrDefault(emptyList())
    val derivedSqLink = if (areaSqFt > 0.0) {
        areaSqFt / SQ_FT_PER_SQ_LINK
    } else {
        shotok * SQ_LINK_PER_SHOTOK
    }
    return PlotRecord(
        localId = localId,
        serverId = serverId,
        plotNumber = label,
        points = decodedPoints,
        areaSqLink = derivedSqLink,
        areaShotok = shotok,
        areaKatha = shotok / SHOTOK_PER_KATHA,
        areaSqFt = areaSqFt,
        sortOrder = sortOrder,
    )
}

internal fun UpdateCalculationInput.toRequestDto(): UpdateCalculationRequestDto =
    UpdateCalculationRequestDto(
        name = name?.trim(),
        mapName = if (clearMapName) null else mapName?.trim()?.takeIf { it.isNotEmpty() },
        clearMapName = clearMapName,
        scaleType = scaleType,
        scalePxPerUnit = scalePxPerUnit,
        imageWidth = imageWidth,
        imageHeight = imageHeight,
        plots = plots?.map { it.toDto() },
    )
