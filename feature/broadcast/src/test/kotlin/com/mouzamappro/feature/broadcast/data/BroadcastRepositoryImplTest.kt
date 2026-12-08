package com.mouzamappro.feature.broadcast.data

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.mouzamappro.core.common.AppError
import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.database.dao.CachedBroadcastDao
import com.mouzamappro.core.database.entity.CachedBroadcastEntity
import com.mouzamappro.core.network.DefaultNetworkJson
import com.mouzamappro.core.offline.SystemClockProvider
import com.mouzamappro.feature.broadcast.domain.BroadcastType
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.io.IOException
import java.time.Instant

class BroadcastRepositoryImplTest {

    @Test
    fun `refreshBroadcasts fetches active broadcasts, parses ISO timestamps, and returns unseen delta`() =
        runTest {
            var recordedMethod: HttpMethod? = null
            var recordedPath: String? = null
            val nowEpochMs = Instant.parse("2026-12-08T03:00:00Z").toEpochMilli()
            val dao = FakeCachedBroadcastDao()
            val clock = FakeClockProvider(wallMs = nowEpochMs)

            val engine = MockEngine { request ->
                recordedMethod = request.method
                recordedPath = request.url.encodedPath
                respond(
                    content = """
                        {
                          "success": true,
                          "statusCode": 200,
                          "message": "OK",
                          "data": [
                            {
                              "id": "b1",
                              "title": "নতুন সার্ভে ফিচার",
                              "message": "মৌজা ম্যাপে নতুন টুল যোগ করা হয়েছে।",
                              "type": "INFO",
                              "target": "ALL",
                              "linkUrl": "https://mouzamap.pro/updates",
                              "linkText": "বিস্তারিত",
                              "isActive": true,
                              "isPinned": false,
                              "expiresAt": "2026-12-10T00:00:00Z",
                              "lastSentAt": "2026-12-08T02:00:00Z",
                              "createdAt": "2026-12-07T10:00:00Z",
                              "updatedAt": "2026-12-08T02:00:00Z"
                            },
                            {
                              "id": "b2",
                              "title": "বিশেষ প্রো ছাড়",
                              "message": "বার্ষিক প্ল্যানে ২০% ছাড় চলছে।",
                              "type": "PROMO",
                              "target": "USERS",
                              "linkUrl": null,
                              "isActive": true,
                              "expiresAt": null,
                              "lastSentAt": null,
                              "createdAt": "2026-12-08T01:00:00+06:00",
                              "updatedAt": "2026-12-08T01:00:00+06:00"
                            },
                            {
                              "id": "b3",
                              "title": "সার্ভার রক্ষণাবেক্ষণ",
                              "message": "রাত ২টা থেকে কাজ চলবে।",
                              "type": "UNKNOWN_FUTURE_TYPE",
                              "isActive": true,
                              "createdAt": "2026-12-06T00:00:00Z",
                              "updatedAt": "2026-12-06T00:00:00Z"
                            }
                          ]
                        }
                    """.trimIndent(),
                    status = HttpStatusCode.OK,
                    headers = headersOf(
                        HttpHeaders.ContentType,
                        ContentType.Application.Json.toString(),
                    ),
                )
            }

            val repository = createRepository(engine = engine, dao = dao, clock = clock)
            val result = repository.refreshBroadcasts()

            assertThat(recordedMethod).isEqualTo(HttpMethod.Get)
            assertThat(recordedPath).isEqualTo("/api/v1/broadcasts/active")
            assertThat(dao.deleteExpiredCalls).containsExactly(nowEpochMs)
            assertThat(result).isInstanceOf(AppResult.Success::class.java)

            val delta = (result as AppResult.Success).data
            assertThat(delta).hasSize(3)
            assertThat(delta.map { it.id }).containsExactly("b1", "b2", "b3").inOrder()

            val first = delta[0]
            assertThat(first.type).isEqualTo(BroadcastType.INFO)
            assertThat(first.actionUrl).isEqualTo("https://mouzamap.pro/updates")
            assertThat(first.publishedAtEpochMs)
                .isEqualTo(Instant.parse("2026-12-08T02:00:00Z").toEpochMilli())
            assertThat(first.expiresAtEpochMs)
                .isEqualTo(Instant.parse("2026-12-10T00:00:00Z").toEpochMilli())
            assertThat(first.isSeen).isFalse()
            assertThat(first.isDismissed).isFalse()

            assertThat(delta[1].type).isEqualTo(BroadcastType.PROMO)
            assertThat(delta[1].publishedAtEpochMs)
                .isEqualTo(Instant.parse("2026-12-07T19:00:00Z").toEpochMilli())
            assertThat(delta[2].type).isEqualTo(BroadcastType.INFO)

            repository.observeUnseenCount().test {
                assertThat(awaitItem()).isEqualTo(3)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `resync preserves existing isSeen and isDismissed flags and returns only newly arrived unseen items`() =
        runTest {
            val nowEpochMs = Instant.parse("2026-12-08T05:00:00Z").toEpochMilli()
            val dao = FakeCachedBroadcastDao(
                initial = listOf(
                    CachedBroadcastEntity(
                        id = "b1",
                        title = "পুরানো শিরোনাম",
                        message = "পুরানো বার্তা",
                        type = "WARNING",
                        isSeen = true,
                        isDismissed = false,
                        startsAt = nowEpochMs - 10_000L,
                        cachedAt = nowEpochMs - 10_000L,
                    ),
                    CachedBroadcastEntity(
                        id = "b2",
                        title = "বাতিল করা ঘোষণা",
                        message = "এটি আগে থেকেই বন্ধ করা আছে",
                        type = "MAINTENANCE",
                        isSeen = true,
                        isDismissed = true,
                        startsAt = nowEpochMs - 20_000L,
                        cachedAt = nowEpochMs - 20_000L,
                    ),
                ),
            )
            val clock = FakeClockProvider(wallMs = nowEpochMs)

            val engine = MockEngine {
                respond(
                    content = """
                        {
                          "success": true,
                          "statusCode": 200,
                          "data": [
                            {
                              "id": "b1",
                              "title": "আপডেট হওয়া সতর্কতা",
                              "message": "সংশোধিত বার্তা",
                              "type": "WARNING",
                              "createdAt": "2026-12-08T04:00:00Z",
                              "updatedAt": "2026-12-08T04:30:00Z"
                            },
                            {
                              "id": "b2",
                              "title": "বাতিল করা ঘোষণা",
                              "message": "এটি আগে থেকেই বন্ধ করা আছে",
                              "type": "MAINTENANCE",
                              "createdAt": "2026-12-08T03:00:00Z",
                              "updatedAt": "2026-12-08T03:00:00Z"
                            },
                            {
                              "id": "b3",
                              "title": "নতুন ঘোষণা",
                              "message": "মাত্র প্রকাশিত হয়েছে",
                              "type": "INFO",
                              "createdAt": "2026-12-08T05:00:00Z",
                              "updatedAt": "2026-12-08T05:00:00Z"
                            }
                          ]
                        }
                    """.trimIndent(),
                    status = HttpStatusCode.OK,
                    headers = headersOf(
                        HttpHeaders.ContentType,
                        ContentType.Application.Json.toString(),
                    ),
                )
            }

            val repository = createRepository(engine = engine, dao = dao, clock = clock)
            val result = repository.refreshBroadcasts()

            assertThat(result).isInstanceOf(AppResult.Success::class.java)
            val delta = (result as AppResult.Success).data
            assertThat(delta.map { it.id }).containsExactly("b3")

            val storedB1 = dao.getById("b1")!!
            assertThat(storedB1.title).isEqualTo("আপডেট হওয়া সতর্কতা")
            assertThat(storedB1.isSeen).isTrue()
            assertThat(storedB1.isDismissed).isFalse()

            val storedB2 = dao.getById("b2")!!
            assertThat(storedB2.isSeen).isTrue()
            assertThat(storedB2.isDismissed).isTrue()

            repository.observeActiveBroadcasts().test {
                val active = awaitItem()
                assertThat(active.map { it.id }).containsExactly("b3", "b1").inOrder()
                cancelAndIgnoreRemainingEvents()
            }

            repository.observeUnseenCount().test {
                assertThat(awaitItem()).isEqualTo(1)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `refreshBroadcasts prunes expired rows and skips inactive or already-expired remote items`() =
        runTest {
            val nowEpochMs = Instant.parse("2026-12-08T12:00:00Z").toEpochMilli()
            val dao = FakeCachedBroadcastDao(
                initial = listOf(
                    CachedBroadcastEntity(
                        id = "expired-local",
                        title = "মেয়াদোত্তীর্ণ",
                        message = "মুছে যাওয়ার কথা",
                        type = "INFO",
                        expiresAt = nowEpochMs - 1_000L,
                        cachedAt = nowEpochMs - 50_000L,
                    ),
                ),
            )
            val clock = FakeClockProvider(wallMs = nowEpochMs)

            val engine = MockEngine {
                respond(
                    content = """
                        {
                          "success": true,
                          "statusCode": 200,
                          "data": [
                            {
                              "id": "expired-remote",
                              "title": "মেয়াদ শেষ",
                              "message": "পুরানো",
                              "type": "INFO",
                              "isActive": true,
                              "expiresAt": "2026-12-08T11:59:59Z",
                              "createdAt": "2026-12-08T01:00:00Z"
                            },
                            {
                              "id": "inactive-remote",
                              "title": "নিষ্ক্রিয়",
                              "message": "বন্ধ",
                              "type": "WARNING",
                              "isActive": false,
                              "createdAt": "2026-12-08T02:00:00Z"
                            },
                            {
                              "id": "valid-remote",
                              "title": "সক্রিয় ঘোষণা",
                              "message": "এখনও বৈধ",
                              "type": "MAINTENANCE",
                              "isActive": true,
                              "expiresAt": "2026-12-09T00:00:00Z",
                              "createdAt": "2026-12-08T10:00:00Z"
                            }
                          ]
                        }
                    """.trimIndent(),
                    status = HttpStatusCode.OK,
                    headers = headersOf(
                        HttpHeaders.ContentType,
                        ContentType.Application.Json.toString(),
                    ),
                )
            }

            val repository = createRepository(engine = engine, dao = dao, clock = clock)
            val result = repository.refreshBroadcasts()

            assertThat(result).isInstanceOf(AppResult.Success::class.java)
            val delta = (result as AppResult.Success).data
            assertThat(delta.map { it.id }).containsExactly("valid-remote")
            assertThat(dao.getById("expired-local")).isNull()
            assertThat(dao.getById("expired-remote")).isNull()
            assertThat(dao.getById("inactive-remote")).isNull()
            assertThat(dao.getById("valid-remote")).isNotNull()
        }

    @Test
    fun `markSeen, markAllSeen, and dismiss update active broadcasts and unseen count`() = runTest {
        val dao = FakeCachedBroadcastDao(
            initial = listOf(
                CachedBroadcastEntity(
                    id = "b1",
                    title = "এক",
                    message = "প্রথম",
                    type = "INFO",
                    startsAt = 100L,
                    cachedAt = 100L,
                ),
                CachedBroadcastEntity(
                    id = "b2",
                    title = "দুই",
                    message = "দ্বিতীয়",
                    type = "PROMO",
                    startsAt = 200L,
                    cachedAt = 200L,
                ),
                CachedBroadcastEntity(
                    id = "b3",
                    title = "তিন",
                    message = "তৃতীয়",
                    type = "WARNING",
                    startsAt = 300L,
                    cachedAt = 300L,
                ),
            ),
        )
        val repository = createRepository(
            engine = MockEngine { error("Network should not be called") },
            dao = dao,
            clock = FakeClockProvider(wallMs = 1_000L),
        )

        repository.observeUnseenCount().test {
            assertThat(awaitItem()).isEqualTo(3)

            repository.markSeen("b1")
            assertThat(awaitItem()).isEqualTo(2)

            repository.dismiss("b2")
            assertThat(awaitItem()).isEqualTo(1)

            repository.markAllSeen()
            assertThat(awaitItem()).isEqualTo(0)

            cancelAndIgnoreRemainingEvents()
        }

        repository.observeActiveBroadcasts().test {
            val active = awaitItem()
            assertThat(active.map { it.id }).containsExactly("b3", "b1").inOrder()
            assertThat(active.all { it.isSeen }).isTrue()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `network error and server error preserve existing cache untouched`() = runTest {
        val cachedItem = CachedBroadcastEntity(
            id = "cached-1",
            title = "সংরক্ষিত ঘোষণা",
            message = "অফলাইন অবস্থাতেও এটি থাকবে",
            type = "INFO",
            startsAt = 500L,
            cachedAt = 500L,
        )
        val dao = FakeCachedBroadcastDao(initial = listOf(cachedItem))
        val clock = FakeClockProvider(wallMs = 2_000L)

        val offlineRepo = createRepository(
            engine = MockEngine { throw IOException("No internet") },
            dao = dao,
            clock = clock,
        )
        val offlineResult = offlineRepo.refreshBroadcasts()
        assertThat(offlineResult).isInstanceOf(AppResult.Error::class.java)
        assertThat((offlineResult as AppResult.Error).error)
            .isInstanceOf(AppError.NetworkError::class.java)
        assertThat(dao.deleteExpiredCalls).isEmpty()
        assertThat(dao.getById("cached-1")).isEqualTo(cachedItem)

        val serverErrorRepo = createRepository(
            engine = MockEngine {
                respond(
                    content = """
                        {
                          "success": false,
                          "statusCode": 500,
                          "error": {
                            "code": "INTERNAL_SERVER_ERROR",
                            "message": "Server down"
                          }
                        }
                    """.trimIndent(),
                    status = HttpStatusCode.InternalServerError,
                    headers = headersOf(
                        HttpHeaders.ContentType,
                        ContentType.Application.Json.toString(),
                    ),
                )
            },
            dao = dao,
            clock = clock,
        )
        val serverResult = serverErrorRepo.refreshBroadcasts()
        assertThat(serverResult).isInstanceOf(AppResult.Error::class.java)
        assertThat((serverResult as AppResult.Error).error)
            .isInstanceOf(AppError.ServerError::class.java)
        assertThat(dao.deleteExpiredCalls).isEmpty()
        assertThat(dao.getById("cached-1")).isEqualTo(cachedItem)
    }

    private fun createRepository(
        engine: MockEngine,
        dao: CachedBroadcastDao,
        clock: SystemClockProvider,
    ): BroadcastRepositoryImpl {
        val client = HttpClient(engine) {
            install(ContentNegotiation) {
                json(DefaultNetworkJson)
            }
            install(DefaultRequest) {
                url("https://api.mouzamappro.test/api/v1/")
            }
        }
        val remoteDataSource = BroadcastRemoteDataSource(
            httpClient = client,
            json = DefaultNetworkJson,
        )
        return BroadcastRepositoryImpl(
            remoteDataSource = remoteDataSource,
            cachedBroadcastDao = dao,
            clockProvider = clock,
        )
    }

    private class FakeClockProvider(
        var wallMs: Long,
        var elapsedMs: Long = 0L,
    ) : SystemClockProvider {
        override fun wallTimeMs(): Long = wallMs
        override fun elapsedRealtimeMs(): Long = elapsedMs
    }

    private class FakeCachedBroadcastDao(
        initial: List<CachedBroadcastEntity> = emptyList(),
    ) : CachedBroadcastDao {
        private val state = MutableStateFlow(initial.associateBy { it.id })
        val deleteExpiredCalls = mutableListOf<Long>()

        override fun observeActiveNotDismissed(): Flow<List<CachedBroadcastEntity>> =
            state.map { map ->
                map.values
                    .filter { !it.isDismissed }
                    .sortedByDescending { it.cachedAt }
            }

        override fun observeUnseenCount(): Flow<Int> =
            state.map { map ->
                map.values.count { !it.isSeen && !it.isDismissed }
            }

        override suspend fun getById(id: String): CachedBroadcastEntity? = state.value[id]

        override suspend fun upsertAll(broadcasts: List<CachedBroadcastEntity>) {
            state.update { current ->
                val mutable = current.toMutableMap()
                broadcasts.forEach { entity ->
                    mutable[entity.id] = entity
                }
                mutable.toMap()
            }
        }

        override suspend fun markSeen(id: String) {
            state.update { current ->
                val existing = current[id] ?: return@update current
                current + (id to existing.copy(isSeen = true))
            }
        }

        override suspend fun markDismissed(id: String) {
            state.update { current ->
                val existing = current[id] ?: return@update current
                current + (id to existing.copy(isDismissed = true, isSeen = true))
            }
        }

        override suspend fun deleteExpired(nowEpochMs: Long) {
            deleteExpiredCalls += nowEpochMs
            state.update { current ->
                current.filterValues { entity ->
                    val expiresAt = entity.expiresAt
                    expiresAt == null || expiresAt >= nowEpochMs
                }
            }
        }
    }
}
