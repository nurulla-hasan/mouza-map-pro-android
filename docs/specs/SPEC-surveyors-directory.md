# SPEC: `surveyors-directory` (Wave 1)

- **Module ID:** `surveyors-directory`
- **Wave:** 1 — Core Platform & Offline-First Backbone
- **Depends on:** `app-foundation`, `auth-session`, `subscriptions-offline`, `profile-settings`
- **Target Modules:** `:feature:surveyor`, `:app` (`settings.gradle.kts` include `:feature:surveyor`)
- **Backend Parity:**
  - `new/backend/src/modules/surveyor-profile/` (`surveyor-profile.routes.ts`, `surveyor-profile.validation.ts`, `surveyor-profile.service.ts`)
  - `new/backend/src/modules/surveyor-service/` (`surveyor-service.routes.ts`, `surveyor-service.validation.ts`, `surveyor-service.service.ts`)
  - `new/backend/src/modules/review/` (`review.routes.ts`, `review.validation.ts`, `review.service.ts`)
  - `new/backend/src/modules/district/` (`district.routes.ts`, `district.service.ts`)
  - `new/backend/src/modules/service/` (`service.routes.ts`, `service.service.ts`)
- **Web Parity:**
  - `new/web/src/app/(shell)/surveyors/*`
  - `new/web/src/app/(shell)/join-as-surveyor/*`
  - `new/web/src/app/(shell)/(private)/profile/_components/surveyor-profile-panel.tsx`

---

## 1. Objective & Scope

Provide the complete **Verified Surveyor Directory, Offline Cache, Surveyor Detail & Reviews, Join as Surveyor Onboarding, and Surveyor Self-Profile Management** (`bn-BD` only; Admin endpoints `/verifications`, `/:userId/verify`, review moderation, and admin CRUD are excluded):

1. **Public Directory & Offline Lookup (`GET /surveyors`, `GET /districts`, `GET /services`):**
   - Search and filter surveyors by `searchTerm`, `district`, `service`, minimum `rating`, experience range (`experienceMin`/`experienceMax`), and `sortBy` (`rating_desc`, `experience_desc`, `newest`, `oldest`).
   - Cache directory entries, Bangladesh districts/upazilas, and surveying service categories in Room (`cached_surveyors`, `cached_districts`, `cached_services`) so field users can browse and contact saved surveyors offline.
2. **Surveyor Detail, Contact & Reviews (`GET /surveyors/:slug`, `POST /reviews`):**
   - Display full surveyor profile: verified status, PRO ring/badge parity, headline, bio, years of experience, average rating & total review count, service areas (districts & upazilas), starting service pricing (`surveyorServices`), and approved customer reviews.
   - Direct phone call (`tel:`) and WhatsApp (`https://wa.me/...`) deep-link actions.
   - Authenticated review submission (`POST /reviews`) via IME-safe bottom sheet.
3. **Join as Surveyor & Self-Profile Management:**
   - Standard `USER` can apply to become a verified surveyor (`POST /surveyor/profile`) with optional certificate upload (`POST /surveyor/certificate/upload`).
   - Verified/pending `SURVEYOR` can view (`GET /surveyor/profile`) and update (`PATCH /surveyor/profile`) headline, bio, experience years, certificate (`upload`/`delete`), service areas, and starting service prices (`surveyorServices` / `/surveyor/services`).

---

## 2. Exact Backend API Contract (`/api/v1`)

Uses `:core:network`'s `safeApiCall<T>` / `ApiEnvelope<T>`. Note that `apiRouter` mounts `surveyorProfileRouter` at both `/surveyors` and `/surveyor`.

### 2.1 Public Directory, Districts & Services (`AuthMode.NONE`)

1. **`GET /surveyors`**
   - **Query params:** `searchTerm`, `district`, `service`, `rating` (number), `experienceMin` (int), `experienceMax` (int), `sortBy` (`rating_desc | experience_desc | newest | oldest`), `page` (int), `limit` (int).
   - **Response:** `ApiEnvelope<List<PublicSurveyorDto>>` (with optional pagination `meta`).
   - **`PublicSurveyorDto`:** `id`, `userId`, `slug`, `headline`, `bio`, `experienceYears: Int`, `isVerified: Boolean`, `verifiedAt: String?`, `rating: Double`, `totalReviews: Int`, `reviewCount: Int?`, `user: PublicSurveyorUserDto` (`id`, `name`, `imageUrl`, `phone`, `whatsappNumber`, `district`, `upazila`, `isSubscribed`, `createdAt`), `surveyorServices: List<SurveyorServiceItemDto>?`, `serviceAreas: List<SurveyorServiceAreaDto>?`, `reviews: List<SurveyorReviewDto>?`.
2. **`GET /surveyors/{slug}`**
   - **Response:** `ApiEnvelope<PublicSurveyorDto>` (with full `surveyorServices`, `serviceAreas`, and approved `reviews`).
3. **`GET /districts`**
   - **Response:** `ApiEnvelope<List<DistrictDto>>` (`id`, `name`, `slug`, `value`, `label`, `upazilas: List<String>`, `upazilaList: List<UpazilaDto>`).
4. **`GET /services?limit=100`**
   - **Response:** `ApiEnvelope<List<ServiceCategoryDto>>` (`id`, `name`, `slug`, `description`, `iconName?`, `sortOrder?`).

### 2.2 Reviews (`AuthMode.REQUIRED`)

1. **`POST /reviews`** (Allowed roles: `USER`, `SURVEYOR`, `ADMIN`, `SUPER_ADMIN`)
   - **Request Body:**
     ```json
     {
       "surveyorProfileId": "string",
       "serviceName": "string? (max 150, optional)",
       "rating": 5,
       "comment": "string (3..2000)"
     }
     ```
   - **Response:** `ApiEnvelope<SurveyorReviewDto>`

### 2.3 Join as Surveyor & Surveyor Profile Management (`AuthMode.REQUIRED`)

1. **`POST /surveyor/certificate/upload`** (`USER` or `SURVEYOR`)
   - **Content-Type:** `multipart/form-data`
   - **Multipart Part:** field name `"certificate"` (image or PDF document).
   - **Response:** `ApiEnvelope<CertificateUploadDto>` (`url`, `publicId`).
2. **`DELETE /surveyor/certificate/delete`** (`USER` or `SURVEYOR`)
   - **Request Body:** `{ "publicId": "string (1..300, no ..)" }`.
3. **`POST /surveyor/profile`** (`USER` — Apply as Surveyor)
   - **Request Body:**
     ```json
     {
       "headline": "string (3..200)",
       "bio": "string? (max 2000)",
       "experienceYears": 0,
       "certificateUrl": "string? (http/https or \"\")",
       "serviceAreas": [{ "district": "string", "upazilas": ["string"] }],
       "services": [{ "serviceId": "string", "startingPrice": 0 }]
     }
     ```
   - **Response:** `ApiEnvelope<SurveyorApplicationDto>`
4. **`GET /surveyor/profile`** (`SURVEYOR`)
   - **Response:** `ApiEnvelope<SurveyorApplicationDto>` (status `PENDING | APPROVED | REJECTED`, `adminNote`, `certificateUrl`, `serviceAreas`, `surveyorServices`, etc.).
5. **`PATCH /surveyor/profile`** (`SURVEYOR`)
   - **Request Body:** partial `ApplyAsSurveyorRequest` (`headline` 2..200, `bio` max 2000, `experienceYears` 0..80, `certificateUrl`, `serviceAreas`, `services`).
   - **Response:** `ApiEnvelope<SurveyorApplicationDto>`

---

## 3. Room Offline Cache Mapping (`:core:database`)

Reuses existing Room entities & DAOs in `:core:database` **without modifying `MmpDatabase` schema version**:

1. **`CachedSurveyorEntity` / `CachedSurveyorDao` (`cached_surveyors`):**
   - `id`, `slug`, `name` (`user.name`), `headline`, `district` (`user.district ?: serviceAreas.firstOrNull()?.district`), `upazila` (`user.upazila`), `experienceYears`, `ratingAverage` (`rating`), `reviewCount` (`reviewCount ?: totalReviews`), `imageUrl` (`user.imageUrl`), `phone` (`user.phone`), `whatsappNumber` (`user.whatsappNumber`), `isVerified`, `payloadJson` (full serialized `PublicSurveyorDto` for complete offline detail view including `serviceAreas`, `surveyorServices`, `reviews`), `cachedAt`.
2. **`CachedDistrictEntity` / `CachedDistrictDao` (`cached_districts`):**
   - `id`, `nameEn` (`slug`), `nameBn` (`name`), `divisionEn` (`""`), `divisionBn` (`""`), `upazilasJson` (JSON-serialized `List<String>` of upazilas), `cachedAt`.
3. **`CachedServiceEntity` / `CachedServiceDao` (`cached_services`):**
   - `id`, `name`, `slug`, `description`, `iconName`, `sortOrder`, `cachedAt`.

Offline read policy:
- `observeSurveyors(filter)` reads from `CachedSurveyorDao` and applies in-memory Bengali-safe search/filter/sort when offline or while refreshing from `GET /surveyors`.
- On `GET /surveyors/:slug` failure when offline, `getSurveyorDetail(slug)` seamlessly falls back to `CachedSurveyorDao.getBySlug(slug)` and decodes `payloadJson`.

---

## 4. Pure-Kotlin Validation Rules (`SurveyorValidator`)

Normalize Bengali digits (`০-৯` → `0-9`) before numeric parsing:
1. **Review Validation (`validateReview`):**
   - `rating`: integer `1..5` (`"১ থেকে ৫ এর মধ্যে রেটিং দিন"`).
   - `comment`: trimmed `3..2000` chars (`"মন্তব্য কমপক্ষে ৩ অক্ষরের হতে হবে"`).
   - `serviceName`: optional, max `150` chars.
2. **Surveyor Application / Update Validation (`validateProfileInput`):**
   - `headline`: trimmed `3..200` chars on apply (`2..200` on update) (`"পেশাগত শিরোনাম লিখুন (কমপক্ষে ৩ অক্ষর)"`).
   - `bio`: optional, max `2000` chars.
   - `experienceYears`: parsed integer `0..80` (`"অভিজ্ঞতা ০ থেকে ৮০ বছরের মধ্যে হতে হবে"`).
   - `certificateUrl`: blank or valid `http`/`https` URL.
   - `serviceAreas`: at least 1 district on application (`"কমপক্ষে একটি সেবার জেলা নির্বাচন করুন"`).
   - `services`: at least 1 service with `startingPrice >= 0` (`"কমপক্ষে একটি সেবা ও সঠিক ফি নির্ধারণ করুন"`).

---

## 5. Architecture & Thin Vertical Slices

### Slice 5.1 — `:feature:surveyor` Gradle Setup, Domain, Validation, Data/Room Cache, Hilt DI & JVM Tests
- **Gradle Setup:** Include `":feature:surveyor"` in `settings.gradle.kts` and add `implementation(project(":feature:surveyor"))` to `app/build.gradle.kts`.
- **Domain (`com.mouzamappro.feature.surveyor.domain`):**
  - Models: `PublicSurveyor`, `SurveyorServiceItem`, `SurveyorServiceArea`, `SurveyorReview`, `DistrictOption`, `ServiceCategory`, `SurveyorFilter`, `SurveyorSortBy`, `SurveyorApplication`, `ReviewSubmissionInput`, `SurveyorProfileInput`.
  - `SurveyorValidator` (pure Kotlin + Bengali digit normalization).
  - `SurveyorRepository` interface covering directory observation/refresh, detail by slug (network + Room fallback), district & service metadata caching, review submission, certificate upload/delete, and apply/get/update surveyor profile.
- **Data & DI (`com.mouzamappro.feature.surveyor.data`, `...di`):**
  - `SurveyorDtos.kt`, `SurveyorRemoteDataSource.kt`, `SurveyorRepositoryImpl.kt` (backed by `CachedSurveyorDao`, `CachedDistrictDao`, `CachedServiceDao`), `SurveyorModule.kt`.
- **Unit Tests (`feature/surveyor/src/test/...`):**
  - `SurveyorValidatorTest` (Bengali digits, review bounds, application/update rules).
  - `SurveyorRepositoryImplTest` (Ktor `MockEngine` + fake Room DAOs verifying caching, offline slug fallback from `payloadJson`, filtering/sorting, review submission, multipart certificate upload, and profile apply/update).

### Slice 5.2 — Public Directory, Surveyor Detail & Review Compose UI + `:app` Nav3 Wiring
- **Presentation (`com.mouzamappro.feature.surveyor.presentation`):**
  - `SurveyorDirectoryViewModel` + `SurveyorDetailViewModel`.
  - `SurveyorDirectoryScreen`: Replaces placeholder `SurveyorTabContent` (`সার্ভেয়ার` tab) with live search bar, active district/service filter chips, sort chips, compact multi-accent `SurveyorCard` list (verified badge, rating chip, starting fee, district/upazila, quick Call/WhatsApp/Detail CTA, featured highlight pill using `MmpTheme.colors.highlight`), offline cache status banner, and `SurveyorFilterSheet` (`MmpBottomSheet`).
  - `SurveyorDetailScreen`: Borderless `MmpTopBar`, verified hero header (`ProfileAvatar` + verified badge + experience), Call (`tel:`) & WhatsApp (`https://wa.me/`) CTAs (`colors.highlight` / `colors.primary`), service areas chips, starting prices card, approved reviews list, and `WriteReviewSheet` (`MmpBottomSheet`, IME-safe, star selector 1..5).
- **`:app` Integration:**
  - Add `SurveyorRoute.Detail(slug: String)` in `AppTabRoute.kt` (`isSubRoute`) and wire in `MmpAppShell.kt` + `SurveyorTabContent`.
- **Unit Tests:** `SurveyorDirectoryViewModelTest`, `SurveyorDetailViewModelTest`.

### Slice 5.3 — Join as Surveyor & Surveyor Profile Management UI + Profile Entry Points
- **Presentation (`com.mouzamappro.feature.surveyor.presentation`):**
  - `JoinSurveyorViewModel` + `ManageSurveyorViewModel` (or unified `SurveyorOnboardingViewModel`).
  - `JoinAsSurveyorScreen` (for `USER` applying as verified surveyor: district + multi-upazila picker, service + starting price builder, certificate file picker + multipart upload, Bengali validation & confirmation) and `ManageSurveyorProfileScreen` (for `SURVEYOR` viewing verification status `PENDING/APPROVED/REJECTED` & editing profile/areas/services).
- **`:app` Integration:**
  - Add `SurveyorRoute.JoinAsSurveyor` and `SurveyorRoute.ManageProfile` in `AppTabRoute.kt` and `MmpAppShell.kt`, plus entry cards in `ProfileTabContent.kt` and a contextual CTA in `SurveyorDirectoryScreen`.
- **Unit Tests:** `SurveyorOnboardingViewModelTest`.

---

## 6. Acceptance Criteria & Constraints

1. **Zero Hardcoded Hex Colors:** 100% `:core:designsystem` tokens (`MmpTheme.colors`, including `colors.highlight` / `colors.highlightForeground` for prominent CTAs/verified highlights).
2. **100% Bengali (`bn-BD`) UI Copy:** Every filter label, sort option, badge, error, review prompt, and empty state in natural Bengali.
3. **Edge-to-Edge & Keyboard Safety:** All filter/review sheets use `MmpBottomSheet` (`imePadding()` + `navigationBarsPadding()`).
4. **No Legacy Reuse:** Strictly zero references to `old/app`.
5. **Clean Gradle Verification:**
   - `:feature:surveyor:testDebugUnitTest`, `:app:testDebugUnitTest`
   - `:feature:surveyor:lintDebug`, `:app:lintDebug`, `:app:assembleDebug`
