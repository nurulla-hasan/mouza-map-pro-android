package com.mouzamappro.feature.calculation

import com.google.common.truth.Truth.assertThat
import com.mouzamappro.core.database.PendingMutationStatus
import com.mouzamappro.core.database.SyncStatus
import com.mouzamappro.core.database.entity.CalculationEntity
import com.mouzamappro.core.database.entity.PendingMutationEntity
import com.mouzamappro.core.network.DefaultNetworkJson
import com.mouzamappro.core.offline.ProOfflineLeasePayload
import com.mouzamappro.core.offline.SyncDrainResult
import com.mouzamappro.feature.calculation.data.CalculationRemoteDataSource
import com.mouzamappro.feature.calculation.data.CalculationSyncHandler
import com.mouzamappro.feature.calculation.data.CreateCalculationRequestDto
import com.mouzamappro.feature.calculation.data.DeleteMutationPayloadDto
import com.mouzamappro.feature.calculation.data.PlotInputDto
import com.mouzamappro.feature.calculation.data.PlotPointDto
import com.mouzamappro.feature.calculation.data.UpdateCalculationRequestDto
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.encodeToString
import org.junit.Test

class CalculationSyncHandlerTest {

    private fun sampleCreateRequestJson(clientMutationId: String, name: String = "টেস্ট হিসাব"): String =
        DefaultNetworkJson.encodeToString(
            CreateCalculationRequestDto(
                clientMutationId = clientMutationId,
                name = name,
                plots = listOf(
                    PlotInputDto(
                        plotNumber = "১০১",
                        points = listOf(
                            PlotPointDto(0.0, 0.0),
                            PlotPointDto(10.0, 0.0),
                            PlotPointDto(10.0, 10.0),
                        ),
                        areaSqLink = 1000.0,
                        areaShotok = 1.0,
                        areaKatha = 0.606,
                    ),
                ),
            ),
        )

    private fun sampleLeasePayloadJson(): String =
        DefaultNetworkJson.encodeToString(
            ProOfflineLeasePayload(
                version = 1,
                leaseId = "lease-1",
                userId = "user-1",
                subscriptionId = "sub-1",
                issuedAt = 1_765_000_000_000L,
                subscriptionEndDate = 1_766_000_000_000L,
                leaseExpiresAt = 1_765_259_200_000L,
                keyId = "mmp-ed25519-2026-02",
            ),
        )

    @Test
    fun `drains CREATE UPDATE DELETE strictly in FIFO order`() = runTest {
        val calcDao = FakeCalculationDao()
        val plotDao = FakePlotDao(calcDao)
        val mutationDao = FakePendingMutationDao()
        val requests = mutableListOf<String>()

        calcDao.upsert(
            CalculationEntity(
                localId = "local-1",
                serverId = null,
                name = "প্রাথমিক",
                scaleType = "link",
                syncStatus = SyncStatus.PENDING_CREATE,
                createdAt = 1000L,
                updatedAt = 1000L,
            ),
        )

        mutationDao.insert(
            PendingMutationEntity(
                clientMutationId = "mut-1",
                entityType = CalculationSyncHandler.ENTITY_TYPE_CALCULATION,
                entityLocalId = "local-1",
                operation = CalculationSyncHandler.OP_CREATE,
                payloadJson = sampleCreateRequestJson("mut-1", "প্রাথমিক"),
                payloadHash = "hash-1",
                createdAt = 1000L,
                updatedAt = 1000L,
            ),
        )
        mutationDao.insert(
            PendingMutationEntity(
                clientMutationId = "mut-2",
                entityType = CalculationSyncHandler.ENTITY_TYPE_CALCULATION,
                entityLocalId = "local-1",
                operation = CalculationSyncHandler.OP_UPDATE,
                payloadJson = DefaultNetworkJson.encodeToString(UpdateCalculationRequestDto(name = "সংশোধিত")),
                payloadHash = "hash-2",
                createdAt = 2000L,
                updatedAt = 2000L,
            ),
        )
        mutationDao.insert(
            PendingMutationEntity(
                clientMutationId = "mut-3",
                entityType = CalculationSyncHandler.ENTITY_TYPE_CALCULATION,
                entityLocalId = "local-1",
                operation = CalculationSyncHandler.OP_DELETE,
                payloadJson = DefaultNetworkJson.encodeToString(DeleteMutationPayloadDto()),
                payloadHash = "hash-3",
                createdAt = 3000L,
                updatedAt = 3000L,
            ),
        )

        val client = createMockHttpClient { request ->
            requests += "${request.method.value} ${request.url.encodedPath}"
            when {
                request.method == HttpMethod.Post && request.url.encodedPath == "/api/v1/calculations" -> {
                    respondJson(
                        """{"success":true,"statusCode":201,"data":{"id":"srv-1","name":"প্রাথমিক","scaleType":"link","plots":[],"createdAt":"2025-12-01T00:00:00Z","updatedAt":"2025-12-01T00:00:00Z"}}""",
                        HttpStatusCode.Created,
                    )
                }

                request.method == HttpMethod.Patch && request.url.encodedPath == "/api/v1/calculations/srv-1" -> {
                    respondJson(
                        """{"success":true,"statusCode":200,"data":{"id":"srv-1","name":"সংশোধিত","scaleType":"link","plots":[],"createdAt":"2025-12-01T00:00:00Z","updatedAt":"2025-12-02T00:00:00Z"}}""",
                    )
                }

                request.method == HttpMethod.Delete && request.url.encodedPath == "/api/v1/calculations/srv-1" -> {
                    respondJson("""{"success":true,"statusCode":200,"data":null}""")
                }

                else -> respondJson("""{"success":false}""", HttpStatusCode.NotFound)
            }
        }

        val handler = CalculationSyncHandler(
            remoteDataSource = CalculationRemoteDataSource(client, DefaultNetworkJson),
            calculationDao = calcDao,
            plotDao = plotDao,
            pendingMutationDao = mutationDao,
            clockProvider = FakeClockProvider(),
            json = DefaultNetworkJson,
        )

        val result = handler.drainPendingMutations()

        assertThat(result).isEqualTo(SyncDrainResult.Synced)
        assertThat(requests).containsExactly(
            "POST /api/v1/calculations",
            "PATCH /api/v1/calculations/srv-1",
            "DELETE /api/v1/calculations/srv-1",
        ).inOrder()
        assertThat(mutationDao.getPendingFifo()).isEmpty()
        assertThat(calcDao.getByLocalId("local-1")).isNull()
    }

    @Test
    fun `403 SUBSCRIPTION_INACTIVE on CREATE falls back to offline-recovery with captured lease`() = runTest {
        val calcDao = FakeCalculationDao()
        val plotDao = FakePlotDao(calcDao)
        val mutationDao = FakePendingMutationDao()
        val calls = mutableListOf<String>()

        calcDao.upsert(
            CalculationEntity(
                localId = "local-rec",
                serverId = null,
                name = "রিকভারি হিসাব",
                scaleType = "link",
                syncStatus = SyncStatus.PENDING_CREATE,
                createdAt = 1_765_100_000_000L,
                updatedAt = 1_765_100_000_000L,
            ),
        )

        mutationDao.insert(
            PendingMutationEntity(
                clientMutationId = "mut-rec",
                entityType = CalculationSyncHandler.ENTITY_TYPE_CALCULATION,
                entityLocalId = "local-rec",
                operation = CalculationSyncHandler.OP_CREATE,
                payloadJson = sampleCreateRequestJson("mut-rec", "রিকভারি হিসাব"),
                payloadHash = "hash-rec",
                leaseJson = sampleLeasePayloadJson(),
                leaseSignature = "b".repeat(128),
                createdAt = 1_765_100_000_000L,
                updatedAt = 1_765_100_000_000L,
            ),
        )

        val client = createMockHttpClient { request ->
            calls += request.url.encodedPath
            when (request.url.encodedPath) {
                "/api/v1/calculations" -> respondJson(
                    """{"success":false,"statusCode":403,"error":{"code":"SUBSCRIPTION_INACTIVE","message":"PRO required"}}""",
                    HttpStatusCode.Forbidden,
                )

                "/api/v1/calculations/offline-recovery" -> respondJson(
                    """{"success":true,"statusCode":201,"data":{"id":"srv-rec","name":"রিকভারি হিসাব","scaleType":"link","clientMutationId":"mut-rec","clientPayloadHash":"hash-rec","plots":[],"createdAt":"2025-12-06T00:00:00Z","updatedAt":"2025-12-06T00:00:00Z"}}""",
                    HttpStatusCode.Created,
                )

                else -> respondJson("""{"success":false}""", HttpStatusCode.NotFound)
            }
        }

        val handler = CalculationSyncHandler(
            remoteDataSource = CalculationRemoteDataSource(client, DefaultNetworkJson),
            calculationDao = calcDao,
            plotDao = plotDao,
            pendingMutationDao = mutationDao,
            clockProvider = FakeClockProvider(),
            json = DefaultNetworkJson,
        )

        val result = handler.drainPendingMutations()

        assertThat(result).isEqualTo(SyncDrainResult.Synced)
        assertThat(calls).containsExactly(
            "/api/v1/calculations",
            "/api/v1/calculations/offline-recovery",
        ).inOrder()
        assertThat(mutationDao.getPendingFifo()).isEmpty()
        val synced = calcDao.getByLocalId("local-rec")
        assertThat(synced?.serverId).isEqualTo("srv-rec")
        assertThat(synced?.syncStatus).isEqualTo(SyncStatus.SYNCED)
    }

    @Test
    fun `DELETE 404 is treated as idempotent success`() = runTest {
        val calcDao = FakeCalculationDao()
        val mutationDao = FakePendingMutationDao()

        calcDao.upsert(
            CalculationEntity(
                localId = "local-del",
                serverId = "srv-gone",
                name = "মুছে ফেলা",
                scaleType = "link",
                syncStatus = SyncStatus.PENDING_DELETE,
                createdAt = 1000L,
                updatedAt = 1000L,
            ),
        )
        mutationDao.insert(
            PendingMutationEntity(
                clientMutationId = "mut-del",
                entityType = CalculationSyncHandler.ENTITY_TYPE_CALCULATION,
                entityLocalId = "local-del",
                operation = CalculationSyncHandler.OP_DELETE,
                payloadJson = DefaultNetworkJson.encodeToString(DeleteMutationPayloadDto("srv-gone")),
                payloadHash = "srv-gone",
                createdAt = 1000L,
                updatedAt = 1000L,
            ),
        )

        val client = createMockHttpClient {
            respondJson(
                """{"success":false,"statusCode":404,"error":{"code":"NOT_FOUND","message":"Missing"}}""",
                HttpStatusCode.NotFound,
            )
        }

        val handler = CalculationSyncHandler(
            remoteDataSource = CalculationRemoteDataSource(client, DefaultNetworkJson),
            calculationDao = calcDao,
            plotDao = FakePlotDao(calcDao),
            pendingMutationDao = mutationDao,
            clockProvider = FakeClockProvider(),
            json = DefaultNetworkJson,
        )

        val result = handler.drainPendingMutations()

        assertThat(result).isEqualTo(SyncDrainResult.Synced)
        assertThat(mutationDao.getPendingFifo()).isEmpty()
        assertThat(calcDao.getByLocalId("local-del")).isNull()
    }

    @Test
    fun `terminal INVALID_OFFLINE_LEASE marks NEEDS_RECOVERY and does not stall later valid items`() = runTest {
        val calcDao = FakeCalculationDao()
        val mutationDao = FakePendingMutationDao()

        calcDao.upsert(
            CalculationEntity(
                localId = "local-bad",
                serverId = null,
                name = "ত্রুটিপূর্ণ লিজ",
                scaleType = "link",
                syncStatus = SyncStatus.PENDING_CREATE,
                createdAt = 1_765_100_000_000L,
                updatedAt = 1_765_100_000_000L,
            ),
        )
        calcDao.upsert(
            CalculationEntity(
                localId = "local-good",
                serverId = null,
                name = "সঠিক হিসাব",
                scaleType = "link",
                syncStatus = SyncStatus.PENDING_CREATE,
                createdAt = 1_765_100_001_000L,
                updatedAt = 1_765_100_001_000L,
            ),
        )

        mutationDao.insert(
            PendingMutationEntity(
                clientMutationId = "mut-bad",
                entityType = CalculationSyncHandler.ENTITY_TYPE_CALCULATION,
                entityLocalId = "local-bad",
                operation = CalculationSyncHandler.OP_CREATE,
                payloadJson = sampleCreateRequestJson("mut-bad", "ত্রুটিপূর্ণ লিজ"),
                payloadHash = "hash-bad",
                leaseJson = sampleLeasePayloadJson(),
                leaseSignature = "bad-sig",
                createdAt = 1_765_100_000_000L,
                updatedAt = 1_765_100_000_000L,
            ),
        )
        mutationDao.insert(
            PendingMutationEntity(
                clientMutationId = "mut-good",
                entityType = CalculationSyncHandler.ENTITY_TYPE_CALCULATION,
                entityLocalId = "local-good",
                operation = CalculationSyncHandler.OP_CREATE,
                payloadJson = sampleCreateRequestJson("mut-good", "সঠিক হিসাব"),
                payloadHash = "hash-good",
                createdAt = 1_765_100_001_000L,
                updatedAt = 1_765_100_001_000L,
            ),
        )

        val client = createMockHttpClient { request ->
            val bodyText = request.body.toString()
            when {
                request.url.encodedPath == "/api/v1/calculations/offline-recovery" -> respondJson(
                    """{"success":false,"statusCode":403,"error":{"code":"INVALID_OFFLINE_LEASE","message":"Invalid offline lease signature."}}""",
                    HttpStatusCode.Forbidden,
                )

                request.url.encodedPath == "/api/v1/calculations" && bodyText.contains("mut-bad") -> respondJson(
                    """{"success":false,"statusCode":403,"error":{"code":"SUBSCRIPTION_INACTIVE","message":"PRO expired"}}""",
                    HttpStatusCode.Forbidden,
                )

                request.url.encodedPath == "/api/v1/calculations" -> respondJson(
                    """{"success":true,"statusCode":201,"data":{"id":"srv-good","name":"সঠিক হিসাব","scaleType":"link","plots":[],"createdAt":"2025-12-06T00:00:00Z","updatedAt":"2025-12-06T00:00:00Z"}}""",
                    HttpStatusCode.Created,
                )

                else -> respondJson("""{"success":false}""", HttpStatusCode.NotFound)
            }
        }

        val handler = CalculationSyncHandler(
            remoteDataSource = CalculationRemoteDataSource(client, DefaultNetworkJson),
            calculationDao = calcDao,
            plotDao = FakePlotDao(calcDao),
            pendingMutationDao = mutationDao,
            clockProvider = FakeClockProvider(),
            json = DefaultNetworkJson,
        )

        val result = handler.drainPendingMutations()

        assertThat(result).isEqualTo(SyncDrainResult.CompletedWithFailures)
        val remaining = mutationDao.getPendingFifo()
        assertThat(remaining).hasSize(1)
        assertThat(remaining.single().clientMutationId).isEqualTo("mut-bad")
        assertThat(remaining.single().status).isEqualTo(PendingMutationStatus.NEEDS_RECOVERY)
        assertThat(calcDao.getByLocalId("local-bad")?.syncStatus).isEqualTo(SyncStatus.FAILED_NEEDS_RECOVERY)
        assertThat(calcDao.getByLocalId("local-good")?.syncStatus).isEqualTo(SyncStatus.SYNCED)
    }

    @Test
    fun `transient 500 marks FAILED increments retryCount and returns RetryLater`() = runTest {
        val calcDao = FakeCalculationDao()
        val mutationDao = FakePendingMutationDao()

        calcDao.upsert(
            CalculationEntity(
                localId = "local-1",
                serverId = null,
                name = "সার্ভার ত্রুটি",
                scaleType = "link",
                syncStatus = SyncStatus.PENDING_CREATE,
                createdAt = 1000L,
                updatedAt = 1000L,
            ),
        )
        mutationDao.insert(
            PendingMutationEntity(
                clientMutationId = "mut-1",
                entityType = CalculationSyncHandler.ENTITY_TYPE_CALCULATION,
                entityLocalId = "local-1",
                operation = CalculationSyncHandler.OP_CREATE,
                payloadJson = sampleCreateRequestJson("mut-1"),
                payloadHash = "hash-1",
                createdAt = 1000L,
                updatedAt = 1000L,
            ),
        )

        val client = createMockHttpClient {
            respondJson(
                """{"success":false,"statusCode":500,"error":{"code":"INTERNAL_SERVER_ERROR","message":"DB down"}}""",
                HttpStatusCode.InternalServerError,
            )
        }

        val handler = CalculationSyncHandler(
            remoteDataSource = CalculationRemoteDataSource(client, DefaultNetworkJson),
            calculationDao = calcDao,
            plotDao = FakePlotDao(calcDao),
            pendingMutationDao = mutationDao,
            clockProvider = FakeClockProvider(),
            json = DefaultNetworkJson,
        )

        val result = handler.drainPendingMutations()

        assertThat(result).isEqualTo(SyncDrainResult.RetryLater)
        val queued = mutationDao.getPendingFifo().single()
        assertThat(queued.status).isEqualTo(PendingMutationStatus.FAILED)
        assertThat(queued.retryCount).isEqualTo(1)
        assertThat(queued.lastError).isEqualTo("DB down")
    }
}
