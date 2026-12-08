package com.mouzamappro.feature.surveyor.data

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.mouzamappro.core.common.AppError
import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.database.dao.CachedDistrictDao
import com.mouzamappro.core.database.dao.CachedServiceDao
import com.mouzamappro.core.database.dao.CachedSurveyorDao
import com.mouzamappro.core.database.entity.CachedDistrictEntity
import com.mouzamappro.core.database.entity.CachedServiceEntity
import com.mouzamappro.core.database.entity.CachedSurveyorEntity
import com.mouzamappro.core.network.DefaultNetworkJson
import com.mouzamappro.feature.surveyor.domain.ReviewSubmissionInput
import com.mouzamappro.feature.surveyor.domain.SurveyorFilter
import com.mouzamappro.feature.surveyor.domain.SurveyorProfileInput
import com.mouzamappro.feature.surveyor.domain.SurveyorServiceArea
import com.mouzamappro.feature.surveyor.domain.SurveyorServicePricingInput
import com.mouzamappro.feature.surveyor.domain.SurveyorSortBy
import com.mouzamappro.feature.surveyor.domain.SurveyorVerificationStatus
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.io.IOException

class SurveyorRepositoryImplTest {

    private val json = DefaultNetworkJson

    @Test
    fun `refreshDirectory caches surveyors in Room and observeDirectory filters and sorts offline`() = runTest {
        val surveyorDao = FakeCachedSurveyorDao()
        val repository = createRepository(surveyorDao = surveyorDao) { request ->
            assertThat(request.method).isEqualTo(HttpMethod.Get)
            assertThat(request.url.encodedPath).endsWith("/api/v1/surveyors")
            respondJson(
                """
                {
                  "success": true,
                  "statusCode": 200,
                  "data": [
                    {
                      "id": "sp-1",
                      "userId": "u-1",
                      "slug": "rahim-survey",
                      "headline": "অভিজ্ঞ আমিন ও ডিজিটাল সার্ভেয়ার",
                      "experienceYears": 12,
                      "isVerified": true,
                      "rating": 4.9,
                      "totalReviews": 25,
                      "createdAt": "2026-01-10T00:00:00Z",
                      "user": {
                        "id": "u-1",
                        "name": "মোঃ রহিম উদ্দিন",
                        "phone": "01711000001",
                        "whatsappNumber": "01711000001",
                        "district": "ঢাকা",
                        "upazila": "সাভার",
                        "isSubscribed": true
                      },
                      "serviceAreas": [
                        { "district": "ঢাকা", "upazilas": ["সাভার", "ধামরাই"] }
                      ],
                      "surveyorServices": [
                        { "id": "ss-1", "serviceId": "srv-1", "serviceName": "ডিজিটাল সার্ভে", "serviceSlug": "digital-survey", "startingPrice": 2500 }
                      ]
                    },
                    {
                      "id": "sp-2",
                      "userId": "u-2",
                      "slug": "karim-survey",
                      "headline": "জমি পরিমাপ ও সীমানা নির্ধারণ",
                      "experienceYears": 6,
                      "isVerified": false,
                      "rating": 4.2,
                      "totalReviews": 8,
                      "createdAt": "2026-03-15T00:00:00Z",
                      "user": {
                        "id": "u-2",
                        "name": "করিম মিয়া",
                        "phone": "01811000002",
                        "district": "গাজীপুর",
                        "upazila": "টঙ্গী",
                        "isSubscribed": false
                      },
                      "serviceAreas": [
                        { "district": "গাজীপুর", "upazilas": ["টঙ্গী"] }
                      ],
                      "surveyorServices": [
                        { "id": "ss-2", "serviceId": "srv-2", "serviceName": "সীমানা নির্ধারণ", "serviceSlug": "boundary-survey", "startingPrice": 1500 }
                      ]
                    }
                  ]
                }
                """.trimIndent(),
            )
        }

        val refreshResult = repository.refreshDirectory()
        assertThat(refreshResult).isInstanceOf(AppResult.Success::class.java)
        assertThat(surveyorDao.items.value).hasSize(2)
        assertThat(surveyorDao.items.value.first().payloadJson).contains("ডিজিটাল সার্ভে")

        repository.observeDirectory(
            SurveyorFilter(
                searchTerm = "রহিম",
                district = "ঢাকা",
                service = "digital-survey",
                minRating = 4.5,
                experienceMin = 10,
                sortBy = SurveyorSortBy.RATING_DESC,
            ),
        ).test {
            val filtered = awaitItem()
            assertThat(filtered).hasSize(1)
            assertThat(filtered.first().slug).isEqualTo("rahim-survey")
            assertThat(filtered.first().services.first().startingPrice).isEqualTo(2500.0)
            cancelAndIgnoreRemainingEvents()
        }

        repository.observeDirectory(SurveyorFilter(sortBy = SurveyorSortBy.NEWEST)).test {
            val sortedNewest = awaitItem()
            assertThat(sortedNewest.map { it.slug }).containsExactly("karim-survey", "rahim-survey").inOrder()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `getSurveyorBySlug caches full detail and falls back to Room payloadJson when offline`() = runTest {
        val surveyorDao = FakeCachedSurveyorDao()
        var failNetwork = false
        val repository = createRepository(surveyorDao = surveyorDao) { request ->
            if (failNetwork) {
                throw IOException("No network")
            }
            assertThat(request.url.encodedPath).endsWith("/api/v1/surveyors/rahim-survey")
            respondJson(
                """
                {
                  "success": true,
                  "statusCode": 200,
                  "data": {
                    "id": "sp-1",
                    "userId": "u-1",
                    "slug": "rahim-survey",
                    "headline": "অভিজ্ঞ আমিন",
                    "bio": "দক্ষতার সাথে মাপজোখ করি",
                    "experienceYears": 12,
                    "isVerified": true,
                    "rating": 4.9,
                    "totalReviews": 1,
                    "user": { "id": "u-1", "name": "মোঃ রহিম উদ্দিন", "district": "ঢাকা" },
                    "serviceAreas": [{ "district": "ঢাকা", "upazilas": ["সাভার"] }],
                    "surveyorServices": [{ "id": "ss-1", "serviceId": "srv-1", "serviceName": "মৌজা ম্যাপ পঠন", "serviceSlug": "mouza-read", "startingPrice": 1200 }],
                    "reviews": [
                      {
                        "id": "rev-1",
                        "surveyorProfileId": "sp-1",
                        "serviceName": "মৌজা ম্যাপ পঠন",
                        "rating": 5,
                        "comment": "অসাধারণ সেবা পেয়েছি",
                        "user": { "id": "u-9", "name": "সালমান" }
                      }
                    ]
                  }
                }
                """.trimIndent(),
            )
        }

        val online = repository.getSurveyorBySlug("rahim-survey")
        assertThat(online).isInstanceOf(AppResult.Success::class.java)
        val onlineDetail = (online as AppResult.Success).data
        assertThat(onlineDetail.reviews).hasSize(1)

        failNetwork = true
        val offline = repository.getSurveyorBySlug("rahim-survey")
        assertThat(offline).isInstanceOf(AppResult.Success::class.java)
        val offlineDetail = (offline as AppResult.Success).data
        assertThat(offlineDetail.bio).isEqualTo("দক্ষতার সাথে মাপজোখ করি")
        assertThat(offlineDetail.reviews.single().reviewerName).isEqualTo("সালমান")
        assertThat(offlineDetail.services.single().serviceName).isEqualTo("মৌজা ম্যাপ পঠন")

        val missing = repository.getSurveyorBySlug("unknown-slug")
        assertThat(missing).isInstanceOf(AppResult.Error::class.java)
        assertThat((missing as AppResult.Error).error).isInstanceOf(AppError.NetworkError::class.java)
    }

    @Test
    fun `refreshDistricts and refreshServices sync Room caches and observe flows`() = runTest {
        val districtDao = FakeCachedDistrictDao()
        val serviceDao = FakeCachedServiceDao()
        val repository = createRepository(
            districtDao = districtDao,
            serviceDao = serviceDao,
        ) { request ->
            when {
                request.url.encodedPath.endsWith("/api/v1/districts") -> respondJson(
                    """
                    {
                      "success": true,
                      "statusCode": 200,
                      "data": [
                        {
                          "id": "dist-1",
                          "name": "ঢাকা",
                          "slug": "dhaka",
                          "value": "dhaka",
                          "label": "ঢাকা",
                          "upazilas": ["সাভার", "ধামরাই"]
                        }
                      ]
                    }
                    """.trimIndent(),
                )
                request.url.encodedPath.endsWith("/api/v1/services") -> {
                    assertThat(request.url.parameters["limit"]).isEqualTo("100")
                    respondJson(
                        """
                        {
                          "success": true,
                          "statusCode": 200,
                          "data": [
                            {
                              "id": "srv-1",
                              "name": "ডিজিটাল সার্ভে",
                              "slug": "digital-survey",
                              "description": "আধুনিক যন্ত্রে মাপজোখ",
                              "sortOrder": 1
                            }
                          ]
                        }
                        """.trimIndent(),
                    )
                }
                else -> error("Unexpected path: ${request.url.encodedPath}")
            }
        }

        assertThat(repository.refreshDistricts()).isInstanceOf(AppResult.Success::class.java)
        assertThat(repository.refreshServices()).isInstanceOf(AppResult.Success::class.java)

        repository.observeDistricts().test {
            val districts = awaitItem()
            assertThat(districts).hasSize(1)
            assertThat(districts.single().name).isEqualTo("ঢাকা")
            assertThat(districts.single().upazilas).containsExactly("সাভার", "ধামরাই").inOrder()
            cancelAndIgnoreRemainingEvents()
        }

        repository.observeServices().test {
            val services = awaitItem()
            assertThat(services).hasSize(1)
            assertThat(services.single().slug).isEqualTo("digital-survey")
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `submitReview validates locally before sending and posts valid payload`() = runTest {
        var networkCalled = false
        val repository = createRepository { request ->
            networkCalled = true
            assertThat(request.method).isEqualTo(HttpMethod.Post)
            assertThat(request.url.encodedPath).endsWith("/api/v1/reviews")
            val bodyText = String(request.body.toByteArray())
            assertThat(bodyText).contains("\"rating\":5")
            respondJson(
                """
                {
                  "success": true,
                  "statusCode": 201,
                  "data": {
                    "id": "rev-99",
                    "surveyorProfileId": "sp-1",
                    "reviewerName": "তানভীর",
                    "serviceName": "জমি মাপজোখ",
                    "rating": 5,
                    "comment": "সময়মতো এবং নির্ভুল কাজ করেছেন।"
                  }
                }
                """.trimIndent(),
            )
        }

        val invalidResult = repository.submitReview(
            ReviewSubmissionInput(surveyorProfileId = "sp-1", rating = 0, comment = "ভাল"),
        )
        assertThat(networkCalled).isFalse()
        assertThat((invalidResult as AppResult.Error).error).isInstanceOf(AppError.ValidationError::class.java)

        val validResult = repository.submitReview(
            ReviewSubmissionInput(
                surveyorProfileId = "sp-1",
                rating = 5,
                comment = "সময়মতো এবং নির্ভুল কাজ করেছেন।",
                serviceName = "জমি মাপজোখ",
            ),
        )
        assertThat(networkCalled).isTrue()
        assertThat((validResult as AppResult.Success).data.id).isEqualTo("rev-99")
    }

    @Test
    fun `uploadCertificate sends multipart certificate field and deleteCertificate calls delete`() = runTest {
        val repository = createRepository { request ->
            when {
                request.url.encodedPath.endsWith("/api/v1/surveyor/certificate/upload") -> {
                    assertThat(request.method).isEqualTo(HttpMethod.Post)
                    val rawMultipart = String(request.body.toByteArray())
                    assertThat(rawMultipart).contains("name=\"certificate\"")
                    assertThat(rawMultipart).contains("filename=\"license.pdf\"")
                    respondJson(
                        """
                        {
                          "success": true,
                          "statusCode": 200,
                          "data": {
                            "url": "https://cdn.example.com/certs/license.pdf",
                            "publicId": "certs/license-1"
                          }
                        }
                        """.trimIndent(),
                    )
                }
                request.url.encodedPath.endsWith("/api/v1/surveyor/certificate/delete") -> {
                    assertThat(request.method).isEqualTo(HttpMethod.Delete)
                    val bodyText = String(request.body.toByteArray())
                    assertThat(bodyText).contains("certs/license-1")
                    respondJson("""{"success": true, "statusCode": 200}""")
                }
                else -> error("Unexpected path: ${request.url.encodedPath}")
            }
        }

        val uploadResult = repository.uploadCertificate(
            bytes = "%PDF-1.4".encodeToByteArray(),
            mimeType = "application/pdf",
            fileName = "license.pdf",
        )
        assertThat((uploadResult as AppResult.Success).data)
            .isEqualTo("https://cdn.example.com/certs/license.pdf")

        val deleteInvalid = repository.deleteCertificate("../bad")
        assertThat((deleteInvalid as AppResult.Error).error).isInstanceOf(AppError.ValidationError::class.java)

        val deleteResult = repository.deleteCertificate("certs/license-1")
        assertThat(deleteResult).isInstanceOf(AppResult.Success::class.java)
    }

    @Test
    fun `applyAsSurveyor, getMySurveyorProfile, and updateMySurveyorProfile work and validate`() = runTest {
        var calls = 0
        val repository = createRepository { request ->
            calls++
            when (request.method) {
                HttpMethod.Post -> {
                    assertThat(request.url.encodedPath).endsWith("/api/v1/surveyor/profile")
                    respondJson(
                        """
                        {
                          "success": true,
                          "statusCode": 201,
                          "data": {
                            "id": "sp-10",
                            "userId": "u-10",
                            "slug": "new-surveyor",
                            "status": "PENDING",
                            "isVerified": false,
                            "headline": "দক্ষ সার্ভেয়ার",
                            "experienceYears": 5,
                            "certificateUrl": "https://cdn.example.com/cert.pdf",
                            "serviceAreas": [{ "district": "ঢাকা", "upazilas": ["মিরপুর"] }],
                            "surveyorServices": [{ "id": "ss-10", "serviceId": "srv-1", "serviceName": "ডিজিটাল সার্ভে", "startingPrice": 2000 }]
                          }
                        }
                        """.trimIndent(),
                    )
                }
                HttpMethod.Get -> {
                    assertThat(request.url.encodedPath).endsWith("/api/v1/surveyor/profile")
                    respondJson(
                        """
                        {
                          "success": true,
                          "statusCode": 200,
                          "data": {
                            "id": "sp-10",
                            "userId": "u-10",
                            "slug": "new-surveyor",
                            "status": "APPROVED",
                            "isVerified": true,
                            "headline": "দক্ষ সার্ভেয়ার",
                            "experienceYears": 5
                          }
                        }
                        """.trimIndent(),
                    )
                }
                HttpMethod.Patch -> {
                    assertThat(request.url.encodedPath).endsWith("/api/v1/surveyor/profile")
                    respondJson(
                        """
                        {
                          "success": true,
                          "statusCode": 200,
                          "data": {
                            "id": "sp-10",
                            "userId": "u-10",
                            "slug": "new-surveyor",
                            "status": "APPROVED",
                            "isVerified": true,
                            "headline": "আপডেট শিরোনাম",
                            "experienceYears": 7
                          }
                        }
                        """.trimIndent(),
                    )
                }
                else -> error("Unexpected method: ${request.method}")
            }
        }

        val invalidApply = repository.applyAsSurveyor(
            SurveyorProfileInput(
                headline = "ক",
                experienceYears = 5,
                serviceAreas = emptyList(),
                services = emptyList(),
            ),
        )
        assertThat(calls).isEqualTo(0)
        assertThat((invalidApply as AppResult.Error).error).isInstanceOf(AppError.ValidationError::class.java)

        val validInput = SurveyorProfileInput(
            headline = "দক্ষ সার্ভেয়ার",
            experienceYears = 5,
            certificateUrl = "https://cdn.example.com/cert.pdf",
            serviceAreas = listOf(SurveyorServiceArea(district = "ঢাকা", upazilas = listOf("মিরপুর"))),
            services = listOf(SurveyorServicePricingInput(serviceId = "srv-1", startingPrice = 2000.0)),
        )
        val applyResult = repository.applyAsSurveyor(validInput)
        assertThat((applyResult as AppResult.Success).data.status).isEqualTo(SurveyorVerificationStatus.PENDING)

        val profileResult = repository.getMySurveyorProfile()
        assertThat((profileResult as AppResult.Success).data.status).isEqualTo(SurveyorVerificationStatus.APPROVED)
        assertThat(profileResult.data.isVerified).isTrue()

        val updateResult = repository.updateMySurveyorProfile(
            validInput.copy(headline = "আপডেট শিরোনাম", experienceYears = 7),
        )
        assertThat((updateResult as AppResult.Success).data.headline).isEqualTo("আপডেট শিরোনাম")
        assertThat(updateResult.data.experienceYears).isEqualTo(7)
    }

    private fun createRepository(
        surveyorDao: CachedSurveyorDao = FakeCachedSurveyorDao(),
        districtDao: CachedDistrictDao = FakeCachedDistrictDao(),
        serviceDao: CachedServiceDao = FakeCachedServiceDao(),
        handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData,
    ): SurveyorRepositoryImpl {
        val client = HttpClient(MockEngine) {
            install(ContentNegotiation) {
                json(json)
            }
            engine {
                addHandler(handler)
            }
        }
        val remote = SurveyorRemoteDataSource(
            httpClient = client,
            json = json,
            apiBaseUrl = "http://localhost:5000/api/v1",
        )
        return SurveyorRepositoryImpl(
            remoteDataSource = remote,
            cachedSurveyorDao = surveyorDao,
            cachedDistrictDao = districtDao,
            cachedServiceDao = serviceDao,
            json = json,
            clock = { 1_700_000_000_000L },
        )
    }

    private fun MockRequestHandleScope.respondJson(
        body: String,
        status: HttpStatusCode = HttpStatusCode.OK,
    ): HttpResponseData = respond(
        content = body,
        status = status,
        headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
    )

    private class FakeCachedSurveyorDao : CachedSurveyorDao {
        val items = MutableStateFlow<List<CachedSurveyorEntity>>(emptyList())

        override fun observeAll(): Flow<List<CachedSurveyorEntity>> = items.map { list ->
            list.sortedWith(
                compareByDescending<CachedSurveyorEntity> { it.ratingAverage }
                    .thenByDescending { it.reviewCount },
            )
        }

        override fun observeByDistrict(district: String): Flow<List<CachedSurveyorEntity>> =
            observeAll().map { list -> list.filter { it.district == district } }

        override suspend fun getBySlug(slug: String): CachedSurveyorEntity? =
            items.value.firstOrNull { it.slug == slug }

        override suspend fun upsertAll(surveyors: List<CachedSurveyorEntity>) {
            val map = items.value.associateBy { it.id }.toMutableMap()
            surveyors.forEach { map[it.id] = it }
            items.value = map.values.toList()
        }

        override suspend fun clearAll() {
            items.value = emptyList()
        }
    }

    private class FakeCachedDistrictDao : CachedDistrictDao {
        val items = MutableStateFlow<List<CachedDistrictEntity>>(emptyList())

        override fun observeAll(): Flow<List<CachedDistrictEntity>> =
            items.map { list -> list.sortedBy { it.nameBn } }

        override suspend fun getById(id: String): CachedDistrictEntity? =
            items.value.firstOrNull { it.id == id }

        override suspend fun upsertAll(districts: List<CachedDistrictEntity>) {
            val map = items.value.associateBy { it.id }.toMutableMap()
            districts.forEach { map[it.id] = it }
            items.value = map.values.toList()
        }

        override suspend fun clearAll() {
            items.value = emptyList()
        }
    }

    private class FakeCachedServiceDao : CachedServiceDao {
        val items = MutableStateFlow<List<CachedServiceEntity>>(emptyList())

        override fun observeAll(): Flow<List<CachedServiceEntity>> = items.map { list ->
            list.sortedWith(compareBy<CachedServiceEntity> { it.sortOrder }.thenBy { it.name })
        }

        override suspend fun getById(id: String): CachedServiceEntity? =
            items.value.firstOrNull { it.id == id }

        override suspend fun upsertAll(services: List<CachedServiceEntity>) {
            val map = items.value.associateBy { it.id }.toMutableMap()
            services.forEach { map[it.id] = it }
            items.value = map.values.toList()
        }

        override suspend fun clearAll() {
            items.value = emptyList()
        }
    }
}
