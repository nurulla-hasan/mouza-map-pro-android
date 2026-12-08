package com.mouzamappro.feature.calculation

import com.mouzamappro.core.database.PendingMutationStatus
import com.mouzamappro.core.database.SyncStatus
import com.mouzamappro.core.database.dao.CalculationDao
import com.mouzamappro.core.database.dao.PendingMutationDao
import com.mouzamappro.core.database.dao.PlotDao
import com.mouzamappro.core.database.entity.CalculationEntity
import com.mouzamappro.core.database.entity.PendingMutationEntity
import com.mouzamappro.core.database.entity.PlotEntity
import com.mouzamappro.core.network.DefaultNetworkJson
import com.mouzamappro.core.offline.NetworkMonitor
import com.mouzamappro.core.offline.OfflineSyncScheduler
import com.mouzamappro.core.offline.ProOfflineLeasePayload
import com.mouzamappro.core.offline.SessionData
import com.mouzamappro.core.offline.SessionStore
import com.mouzamappro.core.offline.SignedOfflineLease
import com.mouzamappro.core.offline.SystemClockProvider
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString

internal class FakeCalculationDao : CalculationDao {
    private val items = MutableStateFlow<List<CalculationEntity>>(emptyList())

    fun snapshot(): List<CalculationEntity> = items.value

    override fun observeAll(): Flow<List<CalculationEntity>> =
        items.map { list ->
            list.filter { it.syncStatus != SyncStatus.PENDING_DELETE }
                .sortedByDescending { it.updatedAt }
        }

    override fun observeByLocalId(localId: String): Flow<CalculationEntity?> =
        items.map { list -> list.firstOrNull { it.localId == localId } }

    override suspend fun getSynced(): List<CalculationEntity> =
        items.value.filter { it.syncStatus == SyncStatus.SYNCED }

    override suspend fun getByLocalId(localId: String): CalculationEntity? =
        items.value.firstOrNull { it.localId == localId }

    override suspend fun getByServerId(serverId: String): CalculationEntity? =
        items.value.firstOrNull { it.serverId == serverId }

    override suspend fun upsert(calculation: CalculationEntity) {
        items.value = items.value.filterNot { it.localId == calculation.localId } + calculation
    }

    override suspend fun upsertAll(calculations: List<CalculationEntity>) {
        for (calc in calculations) {
            upsert(calc)
        }
    }

    override suspend fun updateSyncStatus(
        localId: String,
        syncStatus: SyncStatus,
        serverId: String?,
        updatedAt: Long,
    ) {
        items.value = items.value.map { entity ->
            if (entity.localId == localId) {
                entity.copy(
                    syncStatus = syncStatus,
                    serverId = serverId ?: entity.serverId,
                    updatedAt = updatedAt,
                )
            } else {
                entity
            }
        }
    }

    override suspend fun deleteByLocalId(localId: String) {
        items.value = items.value.filterNot { it.localId == localId }
    }
}

internal class FakePlotDao(
    private val calculationDao: FakeCalculationDao? = null,
) : PlotDao {
    private val items = MutableStateFlow<List<PlotEntity>>(emptyList())

    override fun observeAll(): Flow<List<PlotEntity>> =
        items.map { list -> list.sortedBy { it.sortOrder } }

    override fun observeByCalculation(calculationLocalId: String): Flow<List<PlotEntity>> =
        items.map { list ->
            list.filter { it.calculationLocalId == calculationLocalId }
                .sortedBy { it.sortOrder }
        }

    override suspend fun getByCalculation(calculationLocalId: String): List<PlotEntity> =
        items.value.filter { it.calculationLocalId == calculationLocalId }.sortedBy { it.sortOrder }

    override suspend fun upsertAll(plots: List<PlotEntity>) {
        val ids = plots.map { it.localId }.toSet()
        items.value = items.value.filterNot { it.localId in ids } + plots
    }

    override suspend fun deleteByCalculation(calculationLocalId: String) {
        items.value = items.value.filterNot { it.calculationLocalId == calculationLocalId }
    }
}

internal class FakePendingMutationDao : PendingMutationDao {
    private val items = MutableStateFlow<List<PendingMutationEntity>>(emptyList())
    private var nextId = 1L

    fun snapshot(): List<PendingMutationEntity> =
        items.value.sortedWith(compareBy<PendingMutationEntity> { it.createdAt }.thenBy { it.id })

    override suspend fun getPendingFifo(): List<PendingMutationEntity> = snapshot()

    override suspend fun countPending(): Int = items.value.size

    override fun observePendingCount(): Flow<Int> = items.map { it.size }

    override suspend fun insert(mutation: PendingMutationEntity): Long {
        val assignedId = if (mutation.id > 0L) mutation.id else nextId++
        val stored = mutation.copy(id = assignedId)
        items.value = items.value.filterNot {
            it.clientMutationId == stored.clientMutationId || it.id == assignedId
        } + stored
        return assignedId
    }

    override suspend fun updateStatusAndRetry(
        id: Long,
        status: PendingMutationStatus,
        retryCount: Int,
        lastError: String?,
        updatedAt: Long,
    ) {
        items.value = items.value.map { entity ->
            if (entity.id == id) {
                entity.copy(
                    status = status,
                    retryCount = retryCount,
                    lastError = lastError,
                    updatedAt = updatedAt,
                )
            } else {
                entity
            }
        }
    }

    override suspend fun deleteById(id: Long) {
        items.value = items.value.filterNot { it.id == id }
    }

    override suspend fun deleteByClientMutationId(clientMutationId: String) {
        items.value = items.value.filterNot { it.clientMutationId == clientMutationId }
    }

    override suspend fun clearAll() {
        items.value = emptyList()
    }
}

internal class FakeSessionStore(initial: SessionData = SessionData()) : SessionStore {
    private val state = MutableStateFlow(initial)
    override val sessionFlow: Flow<SessionData> = state.asStateFlow()

    override suspend fun currentSession(): SessionData = state.value

    override suspend fun getOrCreateDeviceId(): String = state.value.deviceId.ifBlank { "test-device" }

    override suspend fun saveTokens(accessToken: String, refreshToken: String) {
        state.value = state.value.copy(accessToken = accessToken, refreshToken = refreshToken)
    }

    override suspend fun saveSession(session: SessionData) {
        state.value = session
    }

    override suspend fun updateThemeMode(themeMode: String) {
        state.value = state.value.copy(themeMode = themeMode)
    }

    override suspend fun clearAuthSession() {
        state.value = SessionData(themeMode = state.value.themeMode, deviceId = state.value.deviceId)
    }
}

internal class FakeNetworkMonitor(initialOnline: Boolean = true) : NetworkMonitor {
    private val onlineState = MutableStateFlow(initialOnline)
    override val isOnline: StateFlow<Boolean> = onlineState.asStateFlow()

    fun setOnline(online: Boolean) {
        onlineState.value = online
    }
}

internal class FakeOfflineSyncScheduler : OfflineSyncScheduler {
    var immediateSyncCalls: Int = 0
    var broadcastScheduleCalls: Int = 0
    var cancelCalls: Int = 0

    override fun enqueueImmediateSync() {
        immediateSyncCalls++
    }

    override fun schedulePeriodicBroadcastCheck() {
        broadcastScheduleCalls++
    }

    override fun cancelAllSyncWork() {
        cancelCalls++
    }
}

internal class FakeClockProvider(
    var wallMs: Long = 1_765_100_000_000L,
    var uptimeMs: Long = 50_000L,
) : SystemClockProvider {
    override fun wallTimeMs(): Long = wallMs
    override fun elapsedRealtimeMs(): Long = uptimeMs
}

internal fun createMockHttpClient(
    handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData,
): HttpClient = HttpClient(MockEngine) {
    engine {
        addHandler(handler)
    }
    install(ContentNegotiation) {
        json(DefaultNetworkJson)
    }
    install(DefaultRequest) {
        url("https://api.example.com/api/v1/")
    }
}

internal fun MockRequestHandleScope.respondJson(
    body: String,
    status: HttpStatusCode = HttpStatusCode.OK,
): HttpResponseData = respond(
    content = body,
    status = status,
    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
)

internal fun sampleSignedLeaseJson(
    userId: String = "user-1",
    leaseId: String = "lease-1",
    issuedAt: Long = 1_765_000_000_000L,
    subscriptionEndDate: Long = 1_766_000_000_000L,
    leaseExpiresAt: Long = 1_765_259_200_000L,
    signature: String = "a".repeat(128),
): String = DefaultNetworkJson.encodeToString(
    SignedOfflineLease(
        payload = ProOfflineLeasePayload(
            version = 1,
            leaseId = leaseId,
            userId = userId,
            subscriptionId = "sub-1",
            issuedAt = issuedAt,
            subscriptionEndDate = subscriptionEndDate,
            leaseExpiresAt = leaseExpiresAt,
            keyId = "mmp-ed25519-2026-02",
        ),
        signature = signature,
    ),
)
