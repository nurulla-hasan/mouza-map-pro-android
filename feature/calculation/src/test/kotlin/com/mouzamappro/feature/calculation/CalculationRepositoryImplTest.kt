package com.mouzamappro.feature.calculation

import com.google.common.truth.Truth.assertThat
import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.database.PendingMutationStatus
import com.mouzamappro.core.database.SyncStatus
import com.mouzamappro.core.database.entity.CalculationEntity
import com.mouzamappro.core.network.DefaultNetworkJson
import com.mouzamappro.core.offline.SessionData
import com.mouzamappro.feature.calculation.data.CalculationRemoteDataSource
import com.mouzamappro.feature.calculation.data.CalculationRepositoryImpl
import com.mouzamappro.feature.calculation.data.CalculationSyncHandler
import com.mouzamappro.feature.calculation.domain.CalculationFilter
import com.mouzamappro.feature.calculation.domain.CalculationPayloadHasher
import com.mouzamappro.feature.calculation.domain.CalculationSortBy
import com.mouzamappro.feature.calculation.domain.CreateCalculationInput
import com.mouzamappro.feature.calculation.domain.PlotInput
import com.mouzamappro.feature.calculation.domain.PlotPoint
import com.mouzamappro.feature.calculation.domain.UpdateCalculationInput
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test

class CalculationRepositoryImplTest {

    private val triangle = listOf(
        PlotPoint(0.0, 0.0),
        PlotPoint(100.0, 0.0),
        PlotPoint(50.0, 80.0),
    )

    @Test
    fun `refreshOwnedCalculations upserts into Room while preserving PENDING_UPDATE local rows`() = runTest {
        val calcDao = FakeCalculationDao()
        val plotDao = FakePlotDao(calcDao)
        val mutationDao = FakePendingMutationDao()
        val clock = FakeClockProvider(wallMs = 1_765_100_000_000L)

        // Pre-existing local row with unsynced local edit that should not be overwritten
        calcDao.upsert(
            CalculationEntity(
                localId = "local-dirty",
                serverId = "srv-dirty",
                name = "স্থানীয় এডিট",
                scaleType = "link",
                syncStatus = SyncStatus.PENDING_UPDATE,
                createdAt = 1000L,
                updatedAt = 2000L,
            ),
        )

        val client = createMockHttpClient { request ->
            assertThat(request.url.encodedPath).isEqualTo("/api/v1/calculations")
            respondJson(
                """
                {
                  "success": true,
                  "statusCode": 200,
                  "message": "OK",
                  "data": [
                    {
                      "id": "srv-dirty",
                      "name": "পুরনো সার্ভার নাম",
                      "scaleType": "link",
                      "shareCount": 2,
                      "plots": [],
                      "createdAt": "2025-12-01T00:00:00Z",
                      "updatedAt": "2025-12-01T00:00:00Z"
                    },
                    {
                      "id": "srv-fresh",
                      "name": "আলফা হিসাব",
                      "mapName": "মৌজা-১",
                      "scaleType": "feet",
                      "shareCount": 1,
                      "plots": [
                        {
                          "id": "plot-1",
                          "plotNumber": "১০১",
                          "points": [{"x":0,"y":0},{"x":10,"y":0},{"x":10,"y":10}],
                          "areaSqLink": 1000,
                          "areaShotok": 1.0,
                          "areaKatha": 0.606
                        }
                      ],
                      "createdAt": "2025-12-02T00:00:00Z",
                      "updatedAt": "2025-12-02T00:00:00Z"
                    }
                  ]
                }
                """.trimIndent(),
            )
        }

        val repo = CalculationRepositoryImpl(
            remoteDataSource = CalculationRemoteDataSource(client, DefaultNetworkJson),
            calculationDao = calcDao,
            plotDao = plotDao,
            pendingMutationDao = mutationDao,
            sessionStore = FakeSessionStore(),
            networkMonitor = FakeNetworkMonitor(true),
            offlineSyncScheduler = FakeOfflineSyncScheduler(),
            clockProvider = clock,
            json = DefaultNetworkJson,
        )

        val refreshResult = repo.refreshOwnedCalculations()
        assertThat(refreshResult).isEqualTo(AppResult.Success(Unit))

        val observed = repo.observeOwnedCalculations(
            CalculationFilter(sortBy = CalculationSortBy.NAME_ASC),
        ).first()
        assertThat(observed).hasSize(2)
        val dirty = observed.first { it.serverId == "srv-dirty" }
        assertThat(dirty.name).isEqualTo("স্থানীয় এডিট")
        assertThat(dirty.syncStatus).isEqualTo(SyncStatus.PENDING_UPDATE)
        assertThat(dirty.shareCount).isEqualTo(2)

        val fresh = observed.first { it.serverId == "srv-fresh" }
        assertThat(fresh.name).isEqualTo("আলফা হিসাব")
        assertThat(fresh.plots).hasSize(1)
        assertThat(fresh.plots.first().plotNumber).isEqualTo("১০১")
    }

    @Test
    fun `createCalculation writes Room and queues mutation with lease snapshot and schedules sync`() = runTest {
        val calcDao = FakeCalculationDao()
        val plotDao = FakePlotDao(calcDao)
        val mutationDao = FakePendingMutationDao()
        val scheduler = FakeOfflineSyncScheduler()
        val leaseJson = sampleSignedLeaseJson(userId = "user-9")
        val sessionStore = FakeSessionStore(SessionData(signedOfflineLeaseJson = leaseJson))
        val client = createMockHttpClient { error("createCalculation must not call network directly") }

        val repo = CalculationRepositoryImpl(
            remoteDataSource = CalculationRemoteDataSource(client, DefaultNetworkJson),
            calculationDao = calcDao,
            plotDao = plotDao,
            pendingMutationDao = mutationDao,
            sessionStore = sessionStore,
            networkMonitor = FakeNetworkMonitor(false),
            offlineSyncScheduler = scheduler,
            clockProvider = FakeClockProvider(wallMs = 1_765_100_000_000L),
            json = DefaultNetworkJson,
        )

        val input = CreateCalculationInput(
            name = "অফলাইন হিসাব",
            mapName = "sheet.png",
            plots = listOf(
                PlotInput(
                    plotNumber = "২০২",
                    points = triangle,
                    areaSqLink = 2000.0,
                    areaShotok = 2.0,
                    areaKatha = 1.212,
                ),
            ),
        )

        val result = repo.createCalculation(input)
        assertThat(result).isInstanceOf(AppResult.Success::class.java)
        val created = (result as AppResult.Success).data
        assertThat(created.syncStatus).isEqualTo(SyncStatus.PENDING_CREATE)
        assertThat(created.clientPayloadHash).isEqualTo(CalculationPayloadHasher.hash(input))
        assertThat(scheduler.immediateSyncCalls).isEqualTo(1)

        val queued = mutationDao.getPendingFifo()
        assertThat(queued).hasSize(1)
        val mutation = queued.first()
        assertThat(mutation.entityType).isEqualTo(CalculationSyncHandler.ENTITY_TYPE_CALCULATION)
        assertThat(mutation.operation).isEqualTo(CalculationSyncHandler.OP_CREATE)
        assertThat(mutation.status).isEqualTo(PendingMutationStatus.PENDING)
        assertThat(mutation.leaseJson).contains("\"leaseId\":\"lease-1\"")
        assertThat(mutation.leaseSignature).isEqualTo("a".repeat(128))
    }

    @Test
    fun `updateCalculation patches online or queues offline and deleteCalculation handles synced vs unsynced`() = runTest {
        val calcDao = FakeCalculationDao()
        val plotDao = FakePlotDao(calcDao)
        val mutationDao = FakePendingMutationDao()
        val scheduler = FakeOfflineSyncScheduler()
        val networkMonitor = FakeNetworkMonitor(true)

        val calledEndpoints = mutableListOf<String>()
        val client = createMockHttpClient { request ->
            calledEndpoints += "${request.method.value} ${request.url.encodedPath}"
            when {
                request.method == HttpMethod.Patch && request.url.encodedPath == "/api/v1/calculations/srv-1" -> {
                    respondJson(
                        """
                        {
                          "success": true,
                          "statusCode": 200,
                          "data": {
                            "id": "srv-1",
                            "name": "আপডেট নাম",
                            "mapName": null,
                            "scaleType": "link",
                            "plots": [],
                            "createdAt": "2025-12-01T00:00:00Z",
                            "updatedAt": "2025-12-03T00:00:00Z"
                          }
                        }
                        """.trimIndent(),
                    )
                }

                request.method == HttpMethod.Delete && request.url.encodedPath == "/api/v1/calculations/srv-1" -> {
                    respondJson("""{"success":true,"statusCode":200,"data":null}""")
                }

                else -> respondJson("""{"success":false}""", HttpStatusCode.NotFound)
            }
        }

        val repo = CalculationRepositoryImpl(
            remoteDataSource = CalculationRemoteDataSource(client, DefaultNetworkJson),
            calculationDao = calcDao,
            plotDao = plotDao,
            pendingMutationDao = mutationDao,
            sessionStore = FakeSessionStore(),
            networkMonitor = networkMonitor,
            offlineSyncScheduler = scheduler,
            clockProvider = FakeClockProvider(),
            json = DefaultNetworkJson,
        )

        // 1. Unsynced local item deletes locally without network call
        calcDao.upsert(
            CalculationEntity(
                localId = "local-only",
                serverId = null,
                name = "খসড়া",
                scaleType = "link",
                syncStatus = SyncStatus.PENDING_CREATE,
                createdAt = 100L,
                updatedAt = 100L,
            ),
        )
        assertThat(repo.deleteCalculation("local-only")).isEqualTo(AppResult.Success(Unit))
        assertThat(calcDao.getByLocalId("local-only")).isNull()
        assertThat(calledEndpoints).isEmpty()

        // 2. Synced item updates online via PATCH, then deletes online via DELETE
        calcDao.upsert(
            CalculationEntity(
                localId = "local-1",
                serverId = "srv-1",
                name = "পুরনো নাম",
                mapName = "old.png",
                scaleType = "link",
                syncStatus = SyncStatus.SYNCED,
                createdAt = 100L,
                updatedAt = 100L,
            ),
        )

        val updateOnline = repo.updateCalculation(
            localId = "local-1",
            input = UpdateCalculationInput(name = "আপডেট নাম", clearMapName = true),
        )
        assertThat(updateOnline).isInstanceOf(AppResult.Success::class.java)
        assertThat((updateOnline as AppResult.Success).data.syncStatus).isEqualTo(SyncStatus.SYNCED)
        assertThat((updateOnline).data.mapName).isNull()

        // 3. Offline update queues OP_UPDATE
        networkMonitor.setOnline(false)
        val updateOffline = repo.updateCalculation(
            localId = "local-1",
            input = UpdateCalculationInput(name = "অফলাইন এডিট"),
        )
        assertThat(updateOffline).isInstanceOf(AppResult.Success::class.java)
        assertThat((updateOffline as AppResult.Success).data.syncStatus).isEqualTo(SyncStatus.PENDING_UPDATE)
        assertThat(mutationDao.getPendingFifo().map { it.operation }).containsExactly(CalculationSyncHandler.OP_UPDATE)

        // 4. Online delete deletes remote and local
        networkMonitor.setOnline(true)
        assertThat(repo.deleteCalculation("local-1")).isEqualTo(AppResult.Success(Unit))
        assertThat(calcDao.getByLocalId("local-1")).isNull()
        assertThat(calledEndpoints).containsExactly(
            "PATCH /api/v1/calculations/srv-1",
            "DELETE /api/v1/calculations/srv-1",
        ).inOrder()
    }

    @Test
    fun `share endpoints and measurement stats decode cleanly and validate lookup query`() = runTest {
        val client = createMockHttpClient { request ->
            when {
                request.method == HttpMethod.Get && request.url.encodedPath == "/api/v1/calculations/stats/me" -> {
                    respondJson(
                        """{"success":true,"statusCode":200,"data":{"userId":"u1","plotsCompleted":12,"calculationsCount":4,"lastActivityAt":"2025-12-05T10:00:00Z"}}""",
                    )
                }

                request.method == HttpMethod.Post && request.url.encodedPath == "/api/v1/calculations/stats/increment-plot" -> {
                    respondJson(
                        """{"success":true,"statusCode":200,"data":{"userId":"u1","plotsCompleted":13,"calculationsCount":4,"lastActivityAt":"2025-12-05T10:05:00Z"}}""",
                    )
                }

                request.method == HttpMethod.Get && request.url.encodedPath == "/api/v1/calculations/share/lookup" -> {
                    respondJson(
                        """{"success":true,"statusCode":200,"data":[{"id":"u2","name":"করিম","email":"karim@example.com"}]}""",
                    )
                }

                request.method == HttpMethod.Post && request.url.encodedPath == "/api/v1/calculations/srv-1/shares" -> {
                    respondJson(
                        """{"success":true,"statusCode":201,"data":{"id":"sh-1","calculationId":"srv-1","ownerId":"u1","recipientId":"u2","permission":"VIEW","createdAt":"2025-12-05T10:00:00Z","recipient":{"id":"u2","name":"করিম","email":"karim@example.com"}}}""",
                        HttpStatusCode.Created,
                    )
                }

                request.method == HttpMethod.Get && request.url.encodedPath == "/api/v1/calculations/srv-1/shares" -> {
                    respondJson(
                        """{"success":true,"statusCode":200,"data":[{"id":"sh-1","calculationId":"srv-1","ownerId":"u1","recipientId":"u2","permission":"VIEW","createdAt":"2025-12-05T10:00:00Z","recipient":{"id":"u2","name":"করিম","email":"karim@example.com"}}]}""",
                    )
                }

                request.method == HttpMethod.Delete && request.url.encodedPath == "/api/v1/calculations/srv-1/shares/u2" -> {
                    respondJson("""{"success":true,"statusCode":200,"data":null}""")
                }

                else -> respondJson("""{"success":false}""", HttpStatusCode.NotFound)
            }
        }

        val repo = CalculationRepositoryImpl(
            remoteDataSource = CalculationRemoteDataSource(client, DefaultNetworkJson),
            calculationDao = FakeCalculationDao(),
            plotDao = FakePlotDao(),
            pendingMutationDao = FakePendingMutationDao(),
            sessionStore = FakeSessionStore(),
            networkMonitor = FakeNetworkMonitor(true),
            offlineSyncScheduler = FakeOfflineSyncScheduler(),
            clockProvider = FakeClockProvider(),
            json = DefaultNetworkJson,
        )

        val stats = (repo.refreshMeasurementStats() as AppResult.Success).data
        assertThat(stats.plotsCompleted).isEqualTo(12)
        val incremented = (repo.incrementPlotCount() as AppResult.Success).data
        assertThat(incremented.plotsCompleted).isEqualTo(13)
        assertThat(repo.observeMeasurementStats().first()?.plotsCompleted).isEqualTo(13)

        assertThat(repo.searchShareRecipients("a")).isInstanceOf(AppResult.Error::class.java)
        val users = (repo.searchShareRecipients("করিম") as AppResult.Success).data
        assertThat(users.single().id).isEqualTo("u2")

        val share = (repo.shareCalculation("srv-1", "u2") as AppResult.Success).data
        assertThat(share.permission).isEqualTo("VIEW")
        assertThat((repo.getCalculationShares("srv-1") as AppResult.Success).data).hasSize(1)
        assertThat(repo.revokeCalculationShare("srv-1", "u2")).isEqualTo(AppResult.Success(Unit))
    }
}
