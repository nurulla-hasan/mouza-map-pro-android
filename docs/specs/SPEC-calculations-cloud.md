# SPEC: `calculations-cloud` (Wave 1)

- **Module ID:** `calculations-cloud`
- **Wave:** 1 — Core Platform & Offline-First Backbone
- **Depends on:** `app-foundation`, `auth-session`, `subscriptions-offline`
- **Target Modules:**
  - `:feature:calculation` (new feature module, included in `settings.gradle.kts` and `app/build.gradle.kts`)
  - `:core:offline` (`OfflineMutationSyncHandler` + `OfflineSyncWorker` Hilt multibinding wiring)
  - `:core:database` (optional `CalculationDao` read/reconcile helper queries only — **NO** Room schema version bump)
  - `:app` (`MmpAppShell.kt`, `HomeViewModel.kt`)
- **Backend Parity:**
  - `new/backend/src/modules/calculation/calculation.routes.ts`
  - `new/backend/src/modules/calculation/calculation.validation.ts`
  - `new/backend/src/modules/calculation/calculation.controller.ts`
  - `new/backend/src/modules/calculation/calculation.service.ts`
- **Web Parity:**
  - `new/web/src/services/api/calculation.api.ts`
  - `new/web/src/app/(shell)/(private)/calculations/*`
  - `new/web/src/components/common/share-calculation-panel.tsx`

---

## 1. Objective & Scope

Deliver the complete **Offline-First Saved Calculations Workspace, Cloud Sync & Recovery Queue, Measurement Stats, and Direct Calculation Sharing** (`bn-BD` only; Admin endpoint `GET /calculations/stats/all` is explicitly excluded):

1. **Saved Calculations Workspace (`আমার হিসাব` + `শেয়ার করা`):**
   - Room-first list of user-owned saved calculations (`CalculationEntity` + `PlotEntity`) merged seamlessly with cloud sync (`GET /calculations`), plus a separate `শেয়ার করা` scope tab (`GET /calculations/shared-with-me`).
   - Bengali search (`নাম বা ম্যাপ ফাইল দিয়ে খুঁজুন`), sort (`নতুন প্রথম`, `পুরনো প্রথম`, `নাম (A-Z)`, `নাম (Z-A)`), pull-to-refresh, and unauthenticated sign-in prompt state.
2. **Measurement Stats (`/calculations/stats/me`, `/calculations/stats/increment-plot`):**
   - Display total saved calculations, total completed plots, and last activity timestamp in a compact header strip; expose `incrementPlotCount()` for Wave 2/3 tools.
3. **Offline-First Room Single Source of Truth + FIFO Queue + Ed25519 Offline Recovery (`/calculations/offline-recovery`):**
   - All local creates/updates/deletes write immediately to `CalculationEntity` + `PlotEntity` and enqueue an ordered `PendingMutationEntity` (capturing the active `SignedOfflineLease` snapshot at creation time).
   - `OfflineSyncWorker` drains queued mutations FIFO via `POST /calculations`, falling back to `POST /calculations/offline-recovery` when live PRO expired after offline work (`403 SUBSCRIPTION_INACTIVE`).
4. **Calculation Detail Preview, Metadata Edit & Delete:**
   - Detail bottom sheet (`CalculationDetailSheet`) featuring summary metadata, a **Native Compose `Canvas` Polygon Blueprint Preview**, a scrollable plots breakdown table (`দাগ নং`, `শতক`, `কাঠা`, `বর্গলিংক`, `কোণ`), and Wave 2/3 tool deep-link hooks (`ম্যাপে খুলুন` / `নকশা শিট তৈরি করুন`).
   - PRO-gated metadata editing (`CalculationEditSheet` -> `PATCH /calculations/:id` or offline queue) and `ConfirmationModal` for deleting own calculations or removing a calculation from the `শেয়ার করা` list.
5. **Direct Calculation Sharing (`share/lookup`, `GET/POST/DELETE /:id/shares`):**
   - `ShareCalculationSheet` with locked map-file warning, debounced recipient lookup (`>= 2` chars by name, email, or phone), one-tap share (`VIEW` permission), and active recipient list with revoke action.

---

## 2. Exact Backend API Contract (`/api/v1/calculations`)

All endpoints below use `:core:network`'s `safeApiCall<T>` / `safeApiCallUnit` with `AuthMode.REQUIRED`:

### 2.1 Stats & List Endpoints
1. **`GET /calculations/stats/me`**
   - **Response:** `ApiEnvelope<MeasurementStatsDto>` (`userId: String`, `plotsCompleted: Int`, `calculationsCount: Int`, `lastActivityAt: String`).
2. **`POST /calculations/stats/increment-plot`**
   - **Response:** `ApiEnvelope<MeasurementStatsDto>`.
3. **`GET /calculations`**
   - **Query params:** `page` (int, default `1`), `limit` (int, `1..100`, default `10`), `searchTerm?`, `sortBy` (`newest | oldest | name_asc | name_desc`).
   - **Response:** `ApiEnvelope<List<CalculationDto>>` + pagination `meta` (`page`, `limit`, `total`, `totalPages`). Each item includes `shareCount: Int` and ordered `plots: List<PlotDto>`.
4. **`GET /calculations/shared-with-me`**
   - **Query params:** `page`, `limit` (`1..100`), `searchTerm?`, `sortBy` (`newest | oldest | name_asc | name_desc`).
   - **Response:** `ApiEnvelope<List<CalculationDto>>` + `meta`. Each item includes `isShared = true`, `sharePermission = "VIEW"`, `sharedAt: String?`, `sharedBy: ShareUserDto?`.
5. **`GET /calculations/{id}`**
   - **Response:** `ApiEnvelope<CalculationDto>` (with `plots`, `isShared`, `sharePermission`, `sharedAt`, `sharedBy`).

### 2.2 Mutations & Offline Recovery Endpoints
1. **`POST /calculations`** (requires live PRO; returns `403 SUBSCRIPTION_INACTIVE` otherwise)
   - **Request Body (`CreateCalculationRequest`):**
     ```json
     {
       "clientMutationId": "string? (max 128)",
       "name": "string (1..200)",
       "mapName": "string? (max 200)",
       "scaleType": "link",
       "scalePxPerUnit": 1.0,
       "imageWidth": 1000,
       "imageHeight": 800,
       "plots": [
         {
           "plotNumber": "string (1..100)",
           "points": [{ "x": 0.0, "y": 0.0 }],
           "areaSqLink": 0.0,
           "areaShotok": 0.0,
           "areaKatha": 0.0
         }
       ]
     }
     ```
     - Constraints: `plots` size `1..500`, each `points` array size `3..2000`.
   - **Response:** `201 ApiEnvelope<CalculationDto>`.
2. **`PATCH /calculations/{id}`** (requires live PRO; returns `403 SUBSCRIPTION_INACTIVE` otherwise)
   - **Request Body (`UpdateCalculationRequest`):** partial `name?` (`1..200`), `mapName?` (nullable, max `200`), `scaleType?` (max `50`), `scalePxPerUnit?`, `imageWidth?`, `imageHeight?`, `plots?` (`max 500`).
   - **Response:** `ApiEnvelope<CalculationDto>`.
3. **`DELETE /calculations/{id}`**
   - **Response:** `ApiEnvelope<Unit?>`.
4. **`POST /calculations/offline-recovery`** (`Auth` only — verifies Ed25519 lease even if live PRO expired before reconnect)
   - **Request Body (`OfflineRecoveryRequest`):**
     ```json
     {
       "clientMutationId": "uuid-v4",
       "clientCreatedAt": 1765000000000,
       "leasePayload": {
         "version": 1,
         "leaseId": "string",
         "userId": "string",
         "subscriptionId": "string",
         "issuedAt": 1765000000000,
         "subscriptionEndDate": 1765500000000,
         "leaseExpiresAt": 1765259200000,
         "keyId": "mmp-ed25519-2026-02"
       },
       "leaseSignature": "hex-128-chars",
       "calculationData": { "...": "CreateCalculationRequest" }
     }
     ```
   - **Response:** `201 ApiEnvelope<CalculationDto>`.

### 2.3 Direct Sharing Endpoints
1. **`GET /calculations/share/lookup?searchTerm=...`**
   - **Query params:** `searchTerm` (`2..120` chars).
   - **Response:** `ApiEnvelope<List<ShareUserDto>>` (`id`, `name`, `email`, `imageUrl`, `role`, max 8 active matching users excluding requester).
2. **`GET /calculations/{id}/shares`**
   - **Response:** `ApiEnvelope<List<CalculationShareDto>>` (`id`, `calculationId`, `ownerId`, `recipientId`, `permission`, `createdAt`, `recipient: ShareUserDto`).
3. **`POST /calculations/{id}/shares`**
   - **Request Body:** `{ "recipientId": "uuid?", "identifier": "string (3..120)?" }` (at least one required).
   - **Response:** `201 ApiEnvelope<CalculationShareDto>`.
   - **Error codes:** `USER_NOT_FOUND` (404), `SELF_SHARE_NOT_ALLOWED` (400), `ALREADY_SHARED` (409).
4. **`DELETE /calculations/{id}/shares/{recipientId}`**
   - **Response:** `ApiEnvelope<Unit?>` (owner revokes recipient access, OR recipient removes the shared calculation from their own `শেয়ার করা` list).

---

## 3. Room Single Source of Truth, Canonical Hash & WorkManager Sync State Machine

### 3.1 Room Schema Reuse (`MmpDatabase` `version = 1` — Zero Migration)
Reuse the existing Room entities and DAOs in `:core:database` without bumping `MmpDatabase` schema version (`CalculationDao` may add read/reconcile helper queries such as `observeByLocalId` or `deleteSyncedNotIn` if needed):

1. **`CalculationEntity` (`calculations`):**
   - `localId` (UUID for local-first creates, or `serverId` when synced from cloud if no matching `serverId` exists locally), `serverId`, `name`, `mapName`, `scaleType`, `scalePxPerUnit`, `imageWidth`, `imageHeight`, `totalAreaSqFt`, `totalShotok`, `syncStatus` (`SYNCED`, `PENDING_CREATE`, `PENDING_UPDATE`, `PENDING_DELETE`, `FAILED_NEEDS_RECOVERY`), `clientMutationId`, `clientPayloadHash`, `createdAt`, `updatedAt`.
2. **`PlotEntity` (`plots`):**
   - Field mapping:
     - `PlotEntity.label` ↔ `plotNumber`
     - `PlotEntity.pointsJson` ↔ JSON-serialized `List<PlotPoint>` (`[{ "x": ..., "y": ... }]`)
     - `PlotEntity.shotok` ↔ `areaShotok`
     - `PlotEntity.areaSqFt` ↔ `areaSqLink * 0.4356` (since `1 sqLink = 0.4356 sqFt`; fallback read helpers derive `areaSqLink = areaShotok * 1000.0`, `areaKatha = areaShotok / 1.65` when reading plain Room rows, while full exact `CreateCalculationRequest` / `UpdateCalculationRequest` DTOs are preserved inside `PendingMutationEntity.payloadJson` so zero precision is lost during sync).
3. **`PendingMutationEntity` (`pending_mutations`):**
   - `clientMutationId` (unique UUID), `entityType` (`"CALCULATION"`), `entityLocalId`, `operation` (`"CREATE"`, `"UPDATE"`, `"DELETE"`), `payloadJson`, `payloadHash`, `leaseJson` (serialized `SignedOfflineLease` payload snapshot captured at creation time), `leaseSignature`, `status` (`PENDING`, `IN_FLIGHT`, `FAILED`, `NEEDS_RECOVERY`), `retryCount`, `lastError`, `createdAt`, `updatedAt`.
4. **Shared-With-Me & Share Count Runtime Cache:**
   - `শেয়ার করা` items (`GET /calculations/shared-with-me`) and `shareCount` metadata are user-scoped read views (kept in repository in-memory `StateFlow` / Room-backed view without polluting `calculations` owned-project sync queue).

### 3.2 Canonical SHA-256 `clientPayloadHash`
Must match `calculation.service.ts::getCalculationPayloadHash` cleanly and deterministically across retries:
- Canonical JSON object key order: `name`, `mapName`, `scaleType`, `scalePxPerUnit`, `imageWidth`, `imageHeight`, `plots` (`plotNumber`, `points` `[{x, y}]`, `areaSqLink`, `areaShotok`, `areaKatha`), hashed with `SHA-256` lowercase hex.

### 3.3 Decoupled Hilt Multibinding in `:core:offline`
To keep `:core:offline` independent of `:feature:calculation`:
- Define `OfflineMutationSyncHandler` in `com.mouzamappro.core.offline`:
  - `suspend fun drainPendingMutations(): SyncDrainResult` (`Synced`, `RetryLater`, `CompletedWithFailures`).
- Bind `Set<OfflineMutationSyncHandler>` via `@Multibinds` in `OfflineModule`.
- Inject `Set<@JvmSuppressWildcards OfflineMutationSyncHandler>` into `OfflineSyncWorker`, invoking all registered handlers when `REASON_MUTATION_QUEUE` runs (or unconditionally when online), returning `Result.retry()` if any handler reports `RetryLater`.

### 3.4 FIFO Sync State Machine (`CalculationSyncHandler`)
Process `PendingMutationDao.getPendingFifo()` strictly in `(createdAt ASC, id ASC)` order:
1. **`CREATE`:**
   - Try `POST /calculations` with `clientMutationId` + serialized `CreateCalculationRequest`.
   - On **`403 SUBSCRIPTION_INACTIVE`**: if `leaseJson != null && leaseSignature != null`, immediately replay via `POST /calculations/offline-recovery` using the captured `clientCreatedAt` + lease snapshot.
   - On success: update `CalculationEntity` (`serverId`, `syncStatus = SYNCED`, `clientPayloadHash`) and `PlotEntity` rows, then delete the `PendingMutationEntity`.
2. **`UPDATE`:**
   - Resolve `serverId` from `CalculationDao.getByLocalId(entityLocalId)`. If `serverId == null` (never synced yet), treat or merge cleanly with pending create.
   - Send `PATCH /calculations/{serverId}`. On success, mark `SYNCED` and delete mutation.
3. **`DELETE`:**
   - If `serverId == null`, delete local `CalculationEntity` and remove mutation immediately without network call.
   - Otherwise call `DELETE /calculations/{serverId}` (`404` counts as already deleted); remove local `CalculationEntity` and delete mutation.
4. **Error Classification:**
   - Transient (`IOException`, `5xx`, `RATE_LIMIT_EXCEEDED`): mark mutation `FAILED`, increment `retryCount`, return `RetryLater` for WorkManager exponential backoff.
   - Terminal (`IDEMPOTENCY_CONFLICT`, `INVALID_OFFLINE_LEASE`, `OFFLINE_RECOVERY_WINDOW_INVALID`, `VALIDATION_ERROR`, `RESOURCE_FORBIDDEN`): mark `PendingMutationStatus.NEEDS_RECOVERY` + `CalculationEntity.syncStatus = SyncStatus.FAILED_NEEDS_RECOVERY` so FIFO queue does not stall forever on a poisoned item.

---

## 4. Pure-Kotlin Validation & Helper Rules (`CalculationValidator` & `CalculationGeometryHelper`)

1. **Metadata Edit Validation (`validateMetadata`):**
   - `name`: trimmed `1..200` chars (blank -> `"হিসাবের নাম লিখুন"`, > 200 -> `"হিসাবের নাম ২০০ অক্ষরের মধ্যে রাখুন"`).
   - `mapName`: optional; if non-blank, trimmed max `200` chars (`"ম্যাপের নাম ২০০ অক্ষরের মধ্যে রাখুন"`).
2. **Create/Save Validation (`validateCreateInput`):**
   - `name`: trimmed `1..200` chars.
   - `plots`: `1..500` items (`"কমপক্ষে একটি দাগ যোগ করুন"`).
   - Each plot: `plotNumber` `1..100` chars, `points` size `3..2000`.
3. **Share Lookup Validation (`validateShareSearch`):**
   - Trimmed length `>= 2` and `<= 120` chars (`"খুঁজতে অন্তত ২টি অক্ষর লিখুন"`).
4. **Scale & Area Formatting Helpers (`CalculationGeometryHelper`):**
   - Scale labels: `"link"` -> `"গুণিয়া / লিংক"`, `"feet"` / `"ft"` -> `"ফুট স্কেল"`, `"meter"` / `"m"` -> `"মিটার স্কেল"`, plus optional `(${ftPerPx} ft/px)` using `BengaliNumberFormatter`.
   - Polygon bounding-box normalizer (`buildNormalizedPolygons(plots, width, height, padding)`) returning normalized point lists + deterministic domain accent palette indices (`primary`, `blueprint`, `clay`, `plum`) for Compose `Canvas`.

---

## 5. Architecture & Thin Vertical Slices

### Slice 6.1 — `:core:offline` Multibinding + `:feature:calculation` Data, Domain, Sync Handler, Hilt DI & JVM Tests
- **`:core:offline`:** Add `OfflineMutationSyncHandler` + `SyncDrainResult`, declare `@Multibinds` in `OfflineModule.kt`, and update `OfflineSyncWorker.kt` to invoke registered handlers.
- **Gradle Setup:** Include `":feature:calculation"` in `settings.gradle.kts` and add `implementation(project(":feature:calculation"))` in `app/build.gradle.kts`.
- **Domain (`com.mouzamappro.feature.calculation.domain`):**
  - Models: `CalculationRecord`, `PlotRecord`, `PlotPoint`, `MeasurementStats`, `CalculationSortBy`, `CalculationScope`, `CalculationFilter`, `ShareUser`, `CalculationShare`, `CreateCalculationInput`, `UpdateCalculationInput`.
  - Pure Kotlin helpers: `CalculationValidator`, `CalculationPayloadHasher`, `CalculationGeometryHelper`.
  - `CalculationRepository` interface covering owned Room-first observation, cloud list & stats refresh, shared-with-me fetch, get-by-id (Room + network), create/update/delete (online-or-offline queue + WorkManager trigger), manual sync trigger, and share lookup/list/create/revoke.
- **Data & DI (`com.mouzamappro.feature.calculation.data`, `...di`):**
  - `CalculationDtos.kt`, `CalculationRemoteDataSource.kt`, `CalculationRepositoryImpl.kt`, `CalculationSyncHandler.kt`, `CalculationModule.kt` (`@Binds @IntoSet` for `CalculationSyncHandler`).
- **Unit Tests (`feature/calculation/src/test/...`, `core/offline/src/test/...`):**
  - `CalculationValidatorTest`, `CalculationPayloadHasherTest`, `CalculationGeometryHelperTest`, `CalculationRepositoryImplTest` (Ktor `MockEngine` + fake Room DAOs), `CalculationSyncHandlerTest` (FIFO ordering, PRO `403` -> `/offline-recovery` fallback, `DELETE` idempotency, terminal `NEEDS_RECOVERY`).

### Slice 6.2 — Calculations Workspace, Detail Blueprint Canvas, Metadata Edit & `:app` Wiring
- **Presentation (`com.mouzamappro.feature.calculation.presentation`):**
  - `CalculationsViewModel` + `CalculationsScreen` (compact mobile density following Design System v2: `PageWrapper` with `PagePadding.None` + `LazyColumn` `contentPadding`, unauthenticated sign-in prompt card, compact stats strip, `আমার হিসাব` / `শেয়ার করা` scope tabs, `SearchInput` + `shapeSm` sort/filter chips, multi-accent calculation cards with sync status chip `সিঙ্ক সম্পন্ন / অপেক্ষমাণ / ত্রুটি`, pull-to-refresh + manual sync trigger).
  - `CalculationDetailSheet` (`Sheet` modal with summary rows, native Compose `Canvas` polygon blueprint preview, scrollable plots breakdown table, and Wave 2/3 tool action hooks `ম্যাপে খুলুন` / `নকশা শিট তৈরি করুন`).
  - `CalculationEditSheet` (PRO-gated, IME-safe `Sheet` modal for editing `name` & `mapName`).
  - `ConfirmationModal` for Delete (`মুছে ফেলুন`) or Remove from Shared-With-Me (`তালিকা থেকে সরান`).
- **`:app` Integration:**
  - Wire `CalculationsScreen` into `AppTabRoute.CalculationsTab` inside `MmpAppShell.kt` (replacing `TabPlaceholderContent`, passing `isAuthenticated`, `isPro`, `isOnline`, `onRequireLogin`, `onRequirePro`, and snackbar/tool placeholders).
  - Enhance `HomeViewModel.kt` to trigger silent cloud calculations refresh when authenticated & online so Home's recent calculations strip stays synced automatically.
- **Unit Tests:** `CalculationsViewModelTest`.

### Slice 6.3 — Direct Calculation Sharing Sheet & ViewModel
- **Presentation (`com.mouzamappro.feature.calculation.presentation`):**
  - `ShareCalculationViewModel` + `ShareCalculationSheet` (IME-safe `Sheet` modal: locked map-file reminder banner, debounced 300ms recipient lookup for `>= 2` chars, candidate list with `শেয়ার করুন` / `শেয়ার করা আছে` state, active shares list with `বাতিল` revoke button, offline guard message when `!isOnline`).
  - Wire `ShareCalculationSheet` trigger into both `CalculationsScreen` item actions and `CalculationDetailSheet` footer (for owned calculations when synced to server).
- **Unit Tests:** `ShareCalculationViewModelTest`.

---

## 6. Acceptance Criteria & Constraints

1. **Zero Hardcoded Hex Colors:** 100% `:core:designsystem` tokens (`MmpTheme.colors.*`, `MmpSpacing.*`, `MmpRadius.*`, `ui.*`, `common.*`).
2. **100% Bengali (`bn-BD`) UI Copy & Compact Density:** All titles, tabs, sort chips (`shapeSm`), sync badges, empty states, error messages, and modals in natural Bengali with `SemiBold` subtle titles and non-bloated mobile density.
3. **Edge-to-Edge & Keyboard Safety:** All edit/detail/share modals use Design System v2 `Sheet` / `ConfirmationModal` (`imePadding()` + `navigationBarsPadding()`).
4. **No Legacy Reuse:** Strictly zero references to `old/app`.
5. **Clean Gradle Verification:**
   - `:core:offline:testDebugUnitTest`, `:feature:calculation:testDebugUnitTest`, `:app:testDebugUnitTest`
   - `:feature:calculation:lintDebug`, `:app:lintDebug`, `:app:assembleDebug`
