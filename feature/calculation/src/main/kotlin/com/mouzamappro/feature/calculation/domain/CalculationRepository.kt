package com.mouzamappro.feature.calculation.domain

import com.mouzamappro.core.common.AppResult
import kotlinx.coroutines.flow.Flow

/**
 * Offline-first repository managing saved land calculations, cloud sync/recovery,
 * measurement activity stats, and direct read-only calculation sharing.
 */
interface CalculationRepository {

    fun observeOwnedCalculations(filter: CalculationFilter = CalculationFilter()): Flow<List<CalculationRecord>>

    fun observeSharedWithMe(): Flow<List<CalculationRecord>>

    fun observeMeasurementStats(): Flow<MeasurementStats?>

    suspend fun refreshOwnedCalculations(
        page: Int = 1,
        limit: Int = 50,
        searchTerm: String? = null,
        sortBy: CalculationSortBy = CalculationSortBy.NEWEST,
    ): AppResult<Unit>

    suspend fun refreshSharedWithMe(
        page: Int = 1,
        limit: Int = 50,
        searchTerm: String? = null,
        sortBy: CalculationSortBy = CalculationSortBy.NEWEST,
    ): AppResult<Unit>

    suspend fun refreshMeasurementStats(): AppResult<MeasurementStats>

    suspend fun incrementPlotCount(): AppResult<MeasurementStats>

    suspend fun getCalculationDetail(localOrServerId: String): AppResult<CalculationRecord>

    suspend fun createCalculation(input: CreateCalculationInput): AppResult<CalculationRecord>

    suspend fun updateCalculation(localId: String, input: UpdateCalculationInput): AppResult<CalculationRecord>

    suspend fun deleteCalculation(localId: String): AppResult<Unit>

    suspend fun searchShareRecipients(query: String): AppResult<List<ShareUser>>

    suspend fun getCalculationShares(serverId: String): AppResult<List<CalculationShare>>

    suspend fun shareCalculation(serverId: String, recipientId: String): AppResult<CalculationShare>

    suspend fun revokeCalculationShare(serverId: String, recipientId: String): AppResult<Unit>

    fun triggerManualSync()
}
