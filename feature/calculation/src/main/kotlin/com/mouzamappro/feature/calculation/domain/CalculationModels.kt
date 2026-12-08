package com.mouzamappro.feature.calculation.domain

import com.mouzamappro.core.database.SyncStatus

internal const val SQ_FT_PER_SQ_LINK = 0.4356
internal const val SQ_LINK_PER_SHOTOK = 1000.0
internal const val SHOTOK_PER_KATHA = 1.65

/** 2D polygon vertex in map image pixel coordinates (or normalized canvas coordinates). */
data class PlotPoint(
    val x: Double,
    val y: Double,
)

/** Individual plot geometry and computed land area belonging to a [CalculationRecord]. */
data class PlotRecord(
    val localId: String,
    val serverId: String? = null,
    val plotNumber: String,
    val points: List<PlotPoint>,
    val areaSqLink: Double,
    val areaShotok: Double,
    val areaKatha: Double,
    val areaSqFt: Double = areaSqLink * SQ_FT_PER_SQ_LINK,
    val sortOrder: Int = 0,
)

/** Public user profile snippet returned in share lookups and share metadata. */
data class ShareUser(
    val id: String,
    val name: String,
    val email: String,
    val imageUrl: String? = null,
    val role: String? = null,
)

/** Direct read-only (`VIEW`) calculation share record. */
data class CalculationShare(
    val id: String,
    val calculationId: String,
    val ownerId: String,
    val recipientId: String,
    val permission: String = "VIEW",
    val createdAt: String,
    val recipient: ShareUser,
)

/** Domain representation of an owned or shared-with-me saved calculation. */
data class CalculationRecord(
    val localId: String,
    val serverId: String? = null,
    val name: String,
    val mapName: String? = null,
    val scaleType: String = "link",
    val scalePxPerUnit: Double? = null,
    val imageWidth: Int? = null,
    val imageHeight: Int? = null,
    val plots: List<PlotRecord> = emptyList(),
    val totalAreaSqFt: Double = 0.0,
    val totalShotok: Double = 0.0,
    val syncStatus: SyncStatus = SyncStatus.SYNCED,
    val clientMutationId: String? = null,
    val clientPayloadHash: String? = null,
    val shareCount: Int = 0,
    val isShared: Boolean = false,
    val sharePermission: String? = null,
    val sharedAt: String? = null,
    val sharedBy: ShareUser? = null,
    val createdAt: Long,
    val updatedAt: Long,
) {
    val resolvedId: String
        get() = serverId ?: localId

    val totalKatha: Double
        get() = totalShotok / SHOTOK_PER_KATHA
}

/** User measurement activity stats returned by `/calculations/stats/me`. */
data class MeasurementStats(
    val userId: String,
    val plotsCompleted: Int,
    val calculationsCount: Int,
    val lastActivityAt: String,
)

/** Sort orders matching backend `sortBy` query parameter. */
enum class CalculationSortBy(val apiValue: String) {
    NEWEST("newest"),
    OLDEST("oldest"),
    NAME_ASC("name_asc"),
    NAME_DESC("name_desc"),
}

/** Workspace tab scope (`আমার হিসাব` vs `শেয়ার করা`). */
enum class CalculationScope {
    OWNED,
    SHARED_WITH_ME,
}

/** Filter and sort parameters for observing local calculations. */
data class CalculationFilter(
    val searchTerm: String = "",
    val sortBy: CalculationSortBy = CalculationSortBy.NEWEST,
)

/** Plot payload input for creating or updating a calculation. */
data class PlotInput(
    val plotNumber: String,
    val points: List<PlotPoint>,
    val areaSqLink: Double = 0.0,
    val areaShotok: Double = 0.0,
    val areaKatha: Double = 0.0,
)

/** Input for creating a new Room-first calculation and queueing cloud sync. */
data class CreateCalculationInput(
    val name: String,
    val mapName: String? = null,
    val scaleType: String = "link",
    val scalePxPerUnit: Double? = null,
    val imageWidth: Int? = null,
    val imageHeight: Int? = null,
    val plots: List<PlotInput>,
    val clientMutationId: String? = null,
)

/** Partial update input for calculation metadata and optional plot geometry. */
data class UpdateCalculationInput(
    val name: String? = null,
    val mapName: String? = null,
    val clearMapName: Boolean = false,
    val scaleType: String? = null,
    val scalePxPerUnit: Double? = null,
    val imageWidth: Int? = null,
    val imageHeight: Int? = null,
    val plots: List<PlotInput>? = null,
)

/** Bounding-box normalized polygon with deterministic accent palette index for Compose Canvas. */
data class NormalizedPlotShape(
    val plotNumber: String,
    val points: List<PlotPoint>,
    val accentPaletteIndex: Int,
)
