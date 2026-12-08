# Module Spec: `app-foundation` (Wave 0)

**Module ID:** `app-foundation`  
**Depends on:** `—` (Root foundation module)  
**Target Directory:** `d:\PROJECTS\mouza-map-pro\app\`  
**Goal:** Establish a clean, scalable, AGP 9 + Jetpack Compose multi-module Android foundation with exact design-system parity with `new/web`, encrypted Tink+DataStore storage, single-flight Ktor 3 networking, Room offline database, WorkManager sync infrastructure, Navigation 3 bottom-bar shell, and startup version checking.

---

## 1. Boundaries & Non-Goals

- **In Scope:**
  - Gradle multi-module setup (`:app`, `:core:common`, `:core:designsystem`, `:core:network`, `:core:database`, `:core:offline`).
  - Complete `core:designsystem` theme, typography (`Noto Sans Bengali` + `Geist Mono`), and UI primitives.
  - Core error/result handling, Tink+DataStore secure store, Ktor 3 client with single-flight 401 refresh, Room v1 schema + DAOs, WorkManager `HiltWorker` base, Navigation 3 shell, App Version check (`GET /api/v1/app-config/version`).
- **Out of Scope (Later Waves):**
  - Auth login/register screens (`auth-session`), subscription checkout/Ed25519 UI (`subscriptions-offline`), surveyor/calculation screens, and any of the 11 tools.
  - Zero `old/app` code/assets, zero `kotlin-android`/`kapt`, zero `EncryptedSharedPreferences`, zero Admin UI, zero English/i18n switcher.

---

## 2. Incremental Vertical Slices (Build Order)

Execute **strictly one slice at a time**, verifying build + tests + lint after each slice before moving to the next.

### Slice 0.1 — Gradle Multi-Module Skeleton & Version Catalog
- **Scope:**
  - Root `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `gradle/libs.versions.toml`, `.gitignore`, `local.properties.example`, and Gradle Wrapper (`gradlew`, `gradlew.bat`, `gradle/wrapper/*`).
  - Stack configured per `docs/SPEC.md`:
    - AGP `9.6.0` (built-in Kotlin `2.5.0` — NEVER apply `org.jetbrains.kotlin.android` or `org.jetbrains.kotlin.kapt`), KSP (`com.google.devtools.ksp`), Hilt `2.59.2` + AndroidX Hilt `1.4.0`, Compose BOM `2026.12.00`, Navigation 3 `1.2.2`, Room `2.8.5`, Ktor `3.6.2`, Kotlinx Serialization `1.13.0`, Google Tink `1.24.0`, DataStore, WorkManager, Coil `3.6.3`, MapLibre Android Native.
  - Register & configure 6 compiling modules: `:app`, `:core:common`, `:core:designsystem`, `:core:network`, `:core:database`, `:core:offline`.
  - `:app` config: `applicationId = "com.mouzamappro.app"`, `minSdk = 26`, `compileSdk = 36`, `targetSdk = 36`, `versionCode = 1`, `versionName = "2.0.0"`, `BuildConfig` fields `API_BASE_URL` and `PRO_OFFLINE_PUB_KEY` read safely from `local.properties` / Gradle properties with non-secret debug defaults.
  - Minimal `@HiltAndroidApp class MmpApplication : Application()` + edge-to-edge `MainActivity` rendering a clean Bengali placeholder screen ("মৌজা ম্যাপ প্রো") in Jetpack Compose Material 3.
  - One JVM unit test in `:core:common` proving test runner works.
- **Acceptance & Verification:**
  - `.\gradlew.bat assembleDebug`, `.\gradlew.bat testDebugUnitTest`, and `.\gradlew.bat lintDebug` all pass with zero errors.

---

### Slice 0.2 — Design System (`:core:designsystem`)
- **Scope:**
  - Bundle `Noto Sans Bengali` (`400`, `500`, `600`, `700`) and `Geist Mono` (`400`, `500`, `600`) in `core/designsystem/src/main/res/font/`.
  - `MmpColors.kt`: All Light, Dark, and fixed `sheet*` tokens matching `docs/DESIGN_SYSTEM.md` byte-for-byte.
  - `MmpTypography.kt`, `MmpSpacing.kt`, `MmpRadius.kt`, `MmpTheme.kt` (`CompositionLocalProvider` + Material 3 mapping).
  - Core primitives in `core/designsystem/component/`:
    - `MmpButton` (variants + `48.dp+` sizes, `isLoading`), `MmpCard`, `MmpBadge`, `MmpTextField`, `MmpBengaliNumericField`, `MmpPasswordField`, `MmpSearchField`, `MmpOtpInput`, `MmpTopBar`, `MmpScreenScaffold`, `MmpToolScaffold`, `MmpDialog`, `MmpConfirmationDialog`, `MmpBottomSheet`, `MmpEmptyState`, `MmpSkeleton`, `MmpBrandLoader`, `MmpSnackbarHost`, `MmpThemeToggle`, `MmpOfflineBanner`.
  - `@Preview` functions (Light + Dark) for primitives and a Bengali numeric parser/formatter unit test (`০-৯` normalization).
- **Acceptance & Verification:**
  - `.\gradlew.bat :core:designsystem:testDebugUnitTest :core:designsystem:lintDebug assembleDebug` passes cleanly; zero hardcoded colors outside `MmpColors.kt` and `component/**`.

---

### Slice 0.3 — Core Common, Tink Encrypted Store & Ktor Network (`:core:common`, `:core:network`, `:core:offline`)
- **Scope:**
  - `:core:common`: `AppResult<T>`, `AppError` (mapping `SESSION_REVOKED`, `SUBSCRIPTION_INACTIVE`, `RATE_LIMIT_EXCEEDED`, `VALIDATION_ERROR`, `NetworkError`, `UnknownError`), `AppError.toBengaliMessage()`, `DispatcherProvider`, safe `runCatchingCancellable` (never swallows `CancellationException`).
  - `:core:offline`: Google Tink (`AndroidKeysetManager` + `AesGcmKeyTemplates.AES256_GCM`) + Jetpack DataStore `SessionStore` (tokens, cached user summary, theme preference, device ID), `NetworkMonitor` (`ConnectivityManager` `Flow<Boolean>`).
  - `:core:network`: Ktor 3 `HttpClient` (OkHttp engine, Kotlinx JSON, logging in debug only), `ApiEnvelope<T>` & `PaginationMeta` DTOs, `Authorization: Bearer` header injection, single-flight `Mutex` 401 refresh via `POST /api/v1/auth/refresh-token`, `SessionEvents` (`SharedFlow` emitting `SessionRevoked`), `AppConfigRemoteDataSource` (`GET /api/v1/app-config/version`).
- **Acceptance & Verification:**
  - Unit tests covering `AppResult`/`AppError` Bengali mappings, `CancellationException` propagation, and single-flight 401 token refresh (`MockEngine`).

---

### Slice 0.4 — Room Database, Sync Base & Navigation 3 Shell (`:core:database`, `:app`)
- **Scope:**
  - `:core:database`: `MmpDatabase` (`version = 1`, `exportSchema = true`) with core entities & DAOs (`CalculationEntity`, `PlotEntity`, `PendingMutationEntity`, `LocalToolDraftEntity`, `CachedSurveyorEntity`, `CachedDistrictEntity`, `CachedServiceEntity`, `CachedPlanEntity`, `CachedBroadcastEntity`) matching `docs/API_AND_OFFLINE_CONTRACT.md`.
  - `:core:offline`: `WorkManager` + `HiltWorker` base (`OfflineSyncScheduler` with `NetworkType.CONNECTED` constraints + exponential backoff).
  - `:app`: Type-safe **Jetpack Navigation 3** (`navigation3-runtime`, `navigation3-ui`) root graph with 5-tab Bengali bottom navigation shell (**হোম**, **টুলস**, **সার্ভেয়ার**, **হিসাব**, **প্রোফাইল**), startup `GET /api/v1/app-config/version` force/optional update dialog, persisted Light/Dark/System theme wiring, and `StrictMode` enabled in debug builds.
- **Acceptance & Verification:**
  - Full project `.\gradlew.bat testDebugUnitTest lintDebug assembleDebug` passes with zero errors and Room schema JSON exported cleanly.
