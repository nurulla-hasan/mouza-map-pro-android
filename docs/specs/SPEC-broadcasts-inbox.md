# SPEC: `broadcasts-inbox` (Wave 1)

- **Module ID:** `broadcasts-inbox`
- **Wave:** 1 — Core Platform & Offline-First Backbone
- **Depends on:** `app-foundation`, `auth-session`, `subscriptions-offline`
- **Target Modules:** `:feature:broadcast`, `:app` (`settings.gradle.kts` include `:feature:broadcast`)
- **Backend Parity:** `new/backend/src/modules/broadcast/` (`broadcast.routes.ts`, `broadcast.service.ts`)
- **Web Parity:** `new/web/src/types/broadcast.types.ts` (Option A replaces Web Push with In-App Broadcast Inbox + WorkManager Local Notifications; **NO Firebase / FCM**)

---

## 1. Objective & Scope

Provide **Option A: In-App Broadcast Inbox, TopBar Unread Bell Badge, Live Foreground Banner, and Periodic Background Local Notifications** (`bn-BD` only, zero FCM/Google Play Services push dependency):

1. **Active Announcements Feed (`GET /api/v1/broadcasts/active`):** Fetch active, non-expired broadcasts filtered server-side for the current viewer (`ALL`, `USERS`, `SURVEYORS`, `PRO_USERS` via `optionalAuth`).
2. **Offline-First Room Cache (`CachedBroadcastEntity` / `CachedBroadcastDao`):** Persist fetched broadcasts in Room (`cached_broadcasts` table) while **preserving local `isSeen` and `isDismissed` flags** across server refreshes, pruning expired rows via `deleteExpired(nowEpochMs)`, and pruning inactive/removed broadcasts cleanly if desired while keeping user interaction state accurate.
3. **Live TopBar Bell Badge & Inbox:** Observe unseen, non-dismissed count (`CachedBroadcastDao.observeUnseenCount()`) to power `TopBarNotificationButton` in `MmpAppShell`, opening `BroadcastInboxSheet` on tap so users can read announcements, mark individual or all items as seen, dismiss items, or open external/app `linkUrl`.
4. **Live Foreground Banner:** Surface the latest unseen active announcement (`INFO` / `WARNING` / `PROMO` / `MAINTENANCE`) via a non-intrusive Bengali `BroadcastBanner` at the top of the home feed until dismissed or tapped.
5. **Periodic Background Notification (`WorkManager`):** Schedule a 4-hour periodic `@HiltWorker` (`BroadcastPollWorker`) with `NetworkType.CONNECTED` constraint that refreshes active broadcasts, detects newly arrived unseen items, and posts a local Android notification (`mmp_broadcasts` channel) only when `POST_NOTIFICATIONS` permission is granted (Android 13+/API 33+) and notifications are enabled.

---

## 2. Exact Backend API Contract (`/api/v1`)

Uses `:core:network`'s `safeApiCall<List<BroadcastDto>>` / `ApiEnvelope<List<BroadcastDto>>` with `AuthMode.OPTIONAL` (`optionalAuth` on backend so both guest and authenticated viewers receive relevant `target` broadcasts). Admin endpoints (`/broadcasts`, `/broadcasts/:id`, `POST /broadcasts`) and browser VAPID endpoints (`/broadcasts/push/*`) are **excluded**.

### `GET /broadcasts/active` (`AuthMode.OPTIONAL`)
- **Response:** `ApiEnvelope<List<BroadcastDto>>`
- **`BroadcastDto` fields** (matching `new/backend/prisma/schema.prisma` & `broadcast.service.ts`):
  - `id: String`
  - `title: String`
  - `message: String`
  - `type: String` (`"INFO" | "WARNING" | "PROMO" | "MAINTENANCE"`)
  - `target: String` (`"ALL" | "USERS" | "SURVEYORS" | "PRO_USERS"`, default `"ALL"`)
  - `linkUrl: String? = null`
  - `linkText: String? = null`
  - `isActive: Boolean = true`
  - `isPinned: Boolean = false`
  - `expiresAt: String? = null` (ISO-8601 timestamp)
  - `lastSentAt: String? = null` (ISO-8601 timestamp)
  - `createdAt: String` (ISO-8601 timestamp)
  - `updatedAt: String` (ISO-8601 timestamp)

---

## 3. Room Mapping & State Preservation (`:core:database`)

Uses existing `CachedBroadcastEntity` and `CachedBroadcastDao` in `:core:database` (do **not** alter the Room schema version unless needed):
- **Field Mapping (`BroadcastDto` -> `CachedBroadcastEntity`):**
  - `id` -> `id`
  - `title` -> `title`
  - `message` -> `message`
  - `type` -> `type`
  - `linkUrl` -> `actionUrl` (encode `linkText` if needed or resolve sensible Bengali CTA default such as `"বিস্তারিত দেখুন"`; do not break Room schema)
  - `lastSentAt ?: createdAt` (parsed epoch ms) -> `startsAt`
  - `expiresAt` (parsed epoch ms, nullable) -> `expiresAt`
  - `isSeen` -> preserve existing DB row's `isSeen` value if `cachedBroadcastDao.getById(id)` exists; otherwise `false`
  - `isDismissed` -> preserve existing DB row's `isDismissed` value if `cachedBroadcastDao.getById(id)` exists; otherwise `false`
  - `nowEpochMs` -> `cachedAt`
- **Refresh Sequence in `BroadcastRepositoryImpl.refreshBroadcasts()`:**
  1. Call `remoteDataSource.getActiveBroadcasts()`. On failure, return `AppResult.Error` without wiping cached broadcasts.
  2. Call `dao.deleteExpired(nowEpochMs)` to clear expired rows.
  3. For each active item returned, read existing `dao.getById(dto.id)` so existing `isSeen` and `isDismissed` flags are preserved across syncs, then call `dao.upsertAll(entities)`.
  4. Return the list of **newly discovered** unseen & undismissed `BroadcastAnnouncement` items (useful for `BroadcastPollWorker` local notifications).

---

## 4. Architecture & Thin Vertical Slices

### Slice 4.1 — `:feature:broadcast` Data, Repository, WorkManager Poll Worker & JVM Unit Tests
- **Gradle & Manifest Setup:**
  - Include `":feature:broadcast"` in `settings.gradle.kts` and add `implementation(project(":feature:broadcast"))` to `app/build.gradle.kts`.
  - Create `feature/broadcast/build.gradle.kts` mirroring `:feature:profile/build.gradle.kts` (`android-library`, `kotlin-compose`, `kotlin-serialization`, `ksp`, `hilt`, deps: `:core:common`, `:core:designsystem`, `:core:network`, `:core:database`, `:core:offline`, `androidx.work.runtime.ktx`, `androidx.hilt.work` + `androidx.hilt.compiler` KSP, plus JVM test deps).
  - Add `<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />` in `app/src/main/AndroidManifest.xml`.
- **Domain (`com.mouzamappro.feature.broadcast.domain`):**
  - `BroadcastType` enum: `INFO`, `WARNING`, `PROMO`, `MAINTENANCE` (with safe parser `fromApi(String?)` defaulting to `INFO`).
  - `BroadcastAnnouncement` immutable domain model: `id`, `title`, `message`, `type: BroadcastType`, `actionUrl: String?`, `publishedAtEpochMs: Long?`, `expiresAtEpochMs: Long?`, `isSeen: Boolean`, `isDismissed: Boolean`.
  - `BroadcastRepository` interface:
    - `fun observeActiveBroadcasts(): Flow<List<BroadcastAnnouncement>>`
    - `fun observeUnseenCount(): Flow<Int>`
    - `suspend fun refreshBroadcasts(): AppResult<List<BroadcastAnnouncement>>` (returns newly arrived unseen announcements)
    - `suspend fun markSeen(id: String)`
    - `suspend fun markAllSeen()`
    - `suspend fun dismiss(id: String)`
  - `BroadcastPollScheduler` interface (`schedulePeriodicPolling()`, `triggerImmediateCheck()`, `cancelPolling()`).
- **Data, Worker & DI (`com.mouzamappro.feature.broadcast.data`, `...worker`, `...di`):**
  - `BroadcastDto.kt`: `@Serializable` DTO + ISO-8601 timestamp parsing helper (UTC / offset ISO-8601 via `java.time.Instant.parse` fallback safe null) + domain/entity mappers.
  - `BroadcastRemoteDataSource.kt`: Ktor `HttpClient` + `@ApiBaseUrl` + `safeApiCall<List<BroadcastDto>>` (`GET broadcasts/active`).
  - `BroadcastRepositoryImpl.kt`: Coordinates `BroadcastRemoteDataSource` + `CachedBroadcastDao` + `TimeProvider` (or injected `nowMs: () -> Long`) preserving `isSeen`/`isDismissed` flags on upsert and exposing `refreshBroadcasts()` delta for notifications.
  - `BroadcastNotificationHelper.kt`: Creates notification channel `mmp_broadcasts` (`IMPORTANCE_DEFAULT`, Bengali name `"ঘোষণা ও আপডেট"`) on API 26+, checks `POST_NOTIFICATIONS` runtime permission cleanly on API 33+ without crashing or bypassing OS checks, builds a clickable `PendingIntent` opening `MainActivity` (or action link safely), and posts local notifications for newly discovered unseen broadcasts.
  - `BroadcastPollWorker.kt` (`@HiltWorker`): `CoroutineWorker` with `NetworkType.CONNECTED`, calls `broadcastRepository.refreshBroadcasts()`, notifies for newly discovered unseen items when permitted, handles `CancellationException` cleanly, and retries on transient network failure.
  - `WorkManagerBroadcastPollScheduler.kt`: Schedules `PeriodicWorkRequestBuilder<BroadcastPollWorker>(4, TimeUnit.HOURS)` with `ExistingPeriodicWorkPolicy.KEEP` and `NetworkType.CONNECTED`.
  - `BroadcastModule.kt`: Hilt `@Binds` for `BroadcastRepository` and `BroadcastPollScheduler`.
- **Unit Tests:**
  - `BroadcastRepositoryImplTest`: Using Ktor `MockEngine` + fake in-memory `CachedBroadcastDao`: verifies `GET broadcasts/active` deserialization, `isSeen`/`isDismissed` preservation on re-sync, expired item pruning via `deleteExpired`, newly arrived unseen delta calculation, `markAllSeen()`, and offline error keeping existing cache intact.

### Slice 4.2 — Presentation (`BroadcastViewModel`, Bengali Inbox Sheet, Foreground Banner) & `:app` Wiring
- **UI & ViewModels (`com.mouzamappro.feature.broadcast.presentation`):**
  - `BroadcastViewModel` (`@HiltViewModel`) exposing active non-dismissed broadcasts, unseen count, loading/refresh state, and actions (`refresh()`, `markSeen(id)`, `markAllSeen()`, `dismiss(id)`).
  - `BroadcastInboxSheet`: IME-safe `MmpBottomSheet` listing active broadcasts with type-based semantic badges (`INFO` -> `colors.blueprint`, `WARNING` -> `colors.clay`, `PROMO` -> `colors.highlight` / `colors.highlightForeground`, `MAINTENANCE` -> `colors.destructive`), unread indicator dot, Bengali relative/formatted date, `"সব দেখা হয়েছে"` action, per-item `"বন্ধ করুন"` dismiss action, `"বিস্তারিত দেখুন"` link button (when `actionUrl != null`), and friendly Bengali empty state.
  - `BroadcastBanner`: Compact dismissible foreground announcement banner for the top of `HomeTabContent` showing the latest unseen broadcast with quick tap-to-open and dismiss button.
- **`:app` Integration:**
  - `MainViewModel`: Inject `BroadcastRepository` & `BroadcastPollScheduler`, observe `unreadBroadcastCount: Int` and `latestBannerBroadcast: BroadcastAnnouncement?` in `MainUiState`, trigger silent `refreshBroadcasts()` on startup/online transition, and schedule periodic polling (`schedulePeriodicPolling()`).
  - `MmpAppShell.kt` & `HomeTabContent.kt`: Wire live `uiState.unreadBroadcastCount` into `TopBarNotificationButton` badge, open `BroadcastInboxSheet` on bell tap (removing `"এখন কোনো নতুন ঘোষণা নেই"` placeholder), render `BroadcastBanner` on Home when an unseen foreground announcement exists, and request `POST_NOTIFICATIONS` gracefully on Android 13+ on first interactive bell/banner interaction or authenticated entry.
- **Unit Tests:**
  - `BroadcastViewModelTest`: Verifies state emission from `observeActiveBroadcasts()`, `markSeen`, `markAllSeen`, `dismiss`, and offline error message handling.

---

## 5. Acceptance Criteria & Constraints

1. **Zero Hardcoded Hex Colors:** 100% `:core:designsystem` tokens (`MmpTheme.colors`, `MmpTypography`, `MmpSpacing`, `MmpRadius`, `MmpIcons`), including `colors.highlight` / `colors.highlightForeground` for `PROMO` badges/actions.
2. **100% Bengali (`bn-BD`) UI Copy:** Notification channel name, sheet headers, badges, empty state, and error messages strictly in natural Bengali.
3. **No Legacy Reuse & No FCM:** Nothing referenced from `old/app`, and zero Firebase dependencies.
4. **Clean Gradle Verification:**
   - `:feature:broadcast:testDebugUnitTest`, `:app:testDebugUnitTest`
   - `:feature:broadcast:lintDebug`, `:app:lintDebug`, `:app:assembleDebug`
