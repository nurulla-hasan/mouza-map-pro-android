# Spec: Mouza Map Pro Android (`app`)

## Explicit Assumptions Surfaced

1. **Platform:** Native Android only (`minSdk = 26`, `compileSdk = 36`, `targetSdk = 36`, `applicationId = "com.mouzamappro.app"`, URI scheme `mouzamappro`). iOS users use [new/web](../../new/web).
2. **Language:** Bengali-only UI (`bn-BD`), matching the primary language of [new/web](../../new/web), with standard technical abbreviations (`PRO`, `TrxID`, `PDF`, `KMZ`, `A4`, `GPS`, `OTP`) kept natural.
3. **Scope Exclusion:** No Admin Panel in the Android app (admin moderation and broadcasts dispatch stay on [new/web](../../new/web)). Public SEO/marketing blog pages are also excluded from mobile.
4. **Build System:** AGP `9.x` built-in Kotlin + KSP (`ksp(...)`). Zero `org.jetbrains.kotlin.android`, zero `kapt`, zero XML layouts.
5. **Security & Offline Storage:** Jetpack DataStore + Google Tink AEAD (backed by Android Keystore) replaces deprecated `EncryptedSharedPreferences`. Room DB serves as the offline-first local source of truth paired with WorkManager background sync.
6. **Backend Compatibility:** The app consumes [new/backend](../../new/backend) (`/api/v1`) as-is for Waves 0–3, with optional backwards-compatible extensions (such as native FCM push token registration) only when explicitly needed and approved.

---

## 1. Objective

Build a production-grade **Native Android (Kotlin + Jetpack Compose)** application in `app/` that brings **all user-facing features and all 11 land-surveying tools** of [new/web](../../new/web) to Bangladeshi surveyors (আমিন) and landowners, while adding **full field-ready offline capabilities**:
- Smooth **60/120fps** native map canvas & `PdfRenderer` workflows for large mouza maps and multi-page PDFs (designed natively for smooth hardware-accelerated rendering without JS-bridge or WebView bottlenecks).
- **Offline Pro Verification:** Ed25519 cryptographically signed 72-hour rolling Pro leases with reboot-resilient monotonic clock-tamper protection.
- **Offline Calculation Persistence & Cloud Sync:** Instant local Room saves on the field, queued idempotent mutations, and automatic background sync via `WorkManager` (`POST /api/v1/calculations/offline-recovery`) once connectivity returns.
- **Design & Engineering Parity:** Exact visual token parity (Light & Dark mode, `Noto Sans Bengali` + `Geist Mono`) and strict engineering discipline matching [new/web/AGENTS.md](../../new/web/AGENTS.md).

---

## 2. Verified Tech Stack (Stable 2026 Versions & Sources)

All stack choices below were verified against official documentation (`developer.android.com`, `kotlinlang.org`, `ktor.io`, `coil-kt.github.io`) before locking this spec:

| Layer | Technology | Version | Official Source |
|---|---|---|---|
| **Build & Toolchain** | Android Gradle Plugin (Built-in Kotlin) | `9.6.0` | `developer.android.com` |
| **Language** | Kotlin (via AGP 9 built-in toolchain) | `2.5.0` | `kotlinlang.org` |
| **Annotation Processing** | KSP (`com.google.devtools.ksp`) | Matched to Kotlin `2.5.0` | `developer.android.com` |
| **UI Toolkit** | Jetpack Compose BOM + Material 3 + Icons Extended | `2026.12.00` | `developer.android.com` |
| **Navigation** | Jetpack Navigation 3 (`navigation3-runtime`, `navigation3-ui`) | `1.2.2` | `developer.android.com` |
| **Dependency Injection** | Hilt (`hilt-android`) + AndroidX Hilt (`hilt-navigation-compose`, `hilt-work`) | `2.59.2` / `1.4.0` | `developer.android.com` |
| **Networking** | Ktor Client (`core`, `okhttp`, `content-negotiation`, `kotlinx-json`, `auth`, `logging`) | `3.6.2` | `ktor.io` |
| **Serialization** | Kotlinx Serialization JSON | `1.13.0` | `kotlinlang.org` |
| **Local Database** | Room (`room-runtime`, `room-ktx`, `room-compiler`) | `2.8.5` | `developer.android.com` |
| **Encrypted Prefs & Crypto** | Jetpack DataStore + Google Tink (`tink-android`) + Android Keystore | Tink `1.24.0` | `developer.android.com` |
| **Background Sync** | WorkManager (`work-runtime-ktx`) | Latest Jetpack stable | `developer.android.com` |
| **Images** | Coil 3 (`coil-compose`, `coil-network-okhttp`) | `3.6.3` | `coil-kt.github.io` |
| **Native PDF & Print** | `android.graphics.pdf.PdfRenderer`, `PdfDocument`, `PrintManager` | Android SDK 26–36 | `developer.android.com` |
| **Location & Sensors** | Play Services Location (`FusedLocationProviderClient`) + `SensorManager` | Latest stable | `developer.android.com` |
| **Maps (Free / Offline-Friendly)** | MapLibre Android Native (`org.maplibre.gl:android-sdk`) + Free OSM / Satellite XYZ tiles | Latest stable | `maplibre.org` |
| **Testing** | JUnit 5, `kotlinx-coroutines-test`, Turbine, Truth, MockK, Compose UI Test, Room Testing | Latest stable | `developer.android.com` |

---

## 3. Commands

All Gradle commands run from `d:\PROJECTS\mouza-map-pro\app`:

```powershell
# Build debug APK
.\gradlew.bat assembleDebug

# Build release APK & Play Store App Bundle (with R8 minification)
.\gradlew.bat assembleRelease bundleRelease

# Run all JVM unit tests (math engines, crypto, viewmodels, repositories)
.\gradlew.bat testDebugUnitTest

# Run instrumented Android tests (Room migrations, Tink DataStore, Compose UI)
.\gradlew.bat connectedDebugAndroidTest

# Run Android Lint checks
.\gradlew.bat lintDebug

# Install debug APK to connected device / emulator
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

### Local Workstation Toolchain Prerequisite (Observed)
- **Android SDK found:** `C:\Users\golap\AppData\Local\Android\Sdk` with `android-35`, `android-37.0`, `build-tools 34.0.0`, `build-tools 36.0.0`, and `adb 37.0.1`.
- **Missing on PATH:** `java` / `JAVA_HOME` is currently not set on PATH (`java -version` failed during discovery). Before Wave 0 Gradle scaffolding runs, **JDK 17 or JDK 21** (e.g., Eclipse Temurin JDK 21 or Android Studio JBR) must be installed and `JAVA_HOME` configured.

---

## 4. Project Structure

```text
app/
├── AGENTS.md                           # Engineering constitution (mirrors new/web/AGENTS.md)
├── docs/
│   ├── CAPABILITY_MAP.md               # Phase 0 stable module IDs & dependency DAG
│   ├── SPEC.md                         # Master project specification
│   ├── DESIGN_SYSTEM.md                # Exact OKLCH->ARGB tokens, typography & UI catalog
│   ├── API_AND_OFFLINE_CONTRACT.md     # Backend REST, Ed25519 lease & Room sync contract
│   └── specs/                          # Per-module specs: SPEC-<module-id>.md
├── gradle/
│   └── libs.versions.toml              # Centralized version catalog
├── build.gradle.kts                    # Root Gradle config (AGP 9, KSP, Hilt, Serialization)
├── settings.gradle.kts                 # Module registry
├── app/                                # :app — Application shell, Nav3 graph, Hilt DI root, WorkManager init
├── core/
│   ├── common/                         # :core:common — AppResult, AppError, dispatchers, Bengali formatters
│   ├── designsystem/                   # :core:designsystem — MmpTheme, colors, Noto Sans Bengali/Geist Mono, primitives
│   ├── network/                        # :core:network — Ktor 3 client, single-flight token refresh, DTOs
│   ├── database/                       # :core:database — Room DB, Entities, DAOs, migrations
│   └── offline/                        # :core:offline — Tink+DataStore, Ed25519 lease & clock guard, sync workers
└── feature/
    ├── auth/                           # :feature:auth-session
    ├── subscription/                   # :feature:subscriptions-offline
    ├── profile/                        # :feature:profile-settings
    ├── broadcasts/                     # :feature:broadcasts-inbox
    ├── surveyors/                      # :feature:surveyors-directory
    ├── calculations/                   # :feature:calculations-cloud
    └── tools/                          # Feature modules per tool in CAPABILITY_MAP.md
        ├── unitconverter/
        ├── inheritance/
        ├── bontok/
        ├── demarcationsheet/
        ├── landmeasurement/
        ├── sarjominmaap/
        ├── tracer/
        ├── pantagraph/
        ├── mapjoint/
        ├── mouzageo/
        └── kmzviewer/
```

---

## 5. Code Style

### Pure Kotlin Engine (Zero `android.*` Imports)

```kotlin
package com.mouzamappro.feature.unitconverter.engine

import kotlin.math.abs

object LandUnitEngine {
    const val SQ_FT_PER_SHOTOK = 435.6
    const val SQ_LINK_PER_SHOTOK = 1000.0

    fun sqFtToShotok(sqFt: Double): Double {
        require(sqFt >= 0.0) { "ক্ষেত্রফল ঋণাত্মক হতে পারবে না" }
        return sqFt / SQ_FT_PER_SHOTOK
    }

    fun isApproximatelyEqual(a: Double, b: Double, epsilon: Double = 1e-6): Boolean =
        abs(a - b) <= epsilon
}
```

### ViewModel StateFlow + Channel Effect

```kotlin
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _effects = Channel<LoginEffect>(Channel.BUFFERED)
    val effects: Flow<LoginEffect> = _effects.receiveAsFlow()

    fun onAction(action: LoginAction) {
        when (action) {
            is LoginAction.EmailChanged -> _uiState.update { it.copy(email = action.value, emailError = null) }
            is LoginAction.PasswordChanged -> _uiState.update { it.copy(password = action.value, passwordError = null) }
            LoginAction.Submit -> submitLogin()
        }
    }

    private fun submitLogin() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, formError = null) }
            when (val result = authRepository.login(uiState.value.email, uiState.value.password)) {
                is AppResult.Success -> _effects.send(LoginEffect.NavigateHome)
                is AppResult.Error -> _uiState.update {
                    it.copy(isSubmitting = false, formError = result.error.toBengaliMessage())
                }
            }
        }
    }
}
```

### Composable Consuming Semantic Tokens & Primitives Only

```kotlin
@Composable
fun LoginActionsSection(
    isSubmitting: Boolean,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
    ) {
        MmpButton(
            text = "লগইন করুন",
            onClick = onSubmit,
            isLoading = isSubmitting,
            size = MmpButtonSize.Large,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
```

---

## 6. Testing Strategy

| Level | Scope | Framework / Location | Expectation |
|---|---|---|---|
| **JVM Unit Tests — Math Engines** | All 11 tools' pure math, polygon splitting, Faraez/Hindu shares, unit math, Bontok pagination, KMZ/tracer kernels | `feature/*/src/test/kotlin/.../engine/*Test.kt` | Exact numerical parity (`epsilon <= 1e-6`) with `new/web/src/features/**/__tests__` |
| **JVM Unit Tests — Crypto & Lease** | Ed25519 signature verification, canonical payload, clock rollback, reboot-resilient anchor | `core/offline/src/test/kotlin/...` | 100% pass across all 6 `ProAccessStatus` edge cases |
| **JVM Unit Tests — ViewModels & Repos** | Auth token refresh Mutex, Safe Logout Guard, offline queue state transitions | `src/test/kotlin/...` (Coroutines Test + Turbine + MockK) | Zero `CancellationException` leaks, deterministic state transitions |
| **Instrumented Tests** | Room schema/migrations, Tink+DataStore encryption round-trip, Compose UI smoke tests | `src/androidTest/kotlin/...` | Runs cleanly on API 26–36 emulator/device |
| **Static Analysis & Lint** | Android Lint (`lintDebug`), R8 release build verification | Gradle `lintDebug` + `bundleRelease` | Zero errors, zero hardcoded color violations |

---

## 7. Boundaries

- **Always do:** Follow `AGENTS.md`, read/write `docs/specs/SPEC-<module-id>.md` before each module, run tests after every slice, verify StrictMode cleanliness on debug builds.
- **Ask first:** Modifying `new/backend`, adding major dependencies to `libs.versions.toml`, altering Room schema once shipped, or changing Ed25519 key IDs.
- **Never do:** Commit secrets or private keys, apply `kotlin-android` or `kapt`, use `EncryptedSharedPreferences`, build Admin UI, or ship multi-language i18n toggles.

---

## 8. Success Criteria

1. **Native Performance:** 4000×4000px mouza maps and multi-page PDFs pan/zoom/annotate at 60fps+ with zero main-thread blocking (`PdfRenderer` + tiled bitmaps on `Dispatchers.Default`).
2. **Mathematical Parity:** All 11 tools pass unit tests calibrated against `new/web` `__tests__` vectors within `1e-6`.
3. **Field-Ready Offline Workflow:** Verified Ed25519 Pro lease operates offline across app restarts and device reboots; offline calculations save immediately to Room and sync idempotently via `/calculations/offline-recovery` on reconnect.
4. **Visual & Code Quality Parity:** Zero hardcoded colors or magic `dp` sizing in feature modules; full Light & Dark mode matching `new/web` tokens; `48.dp+` touch targets everywhere.
5. **Release Readiness:** `./gradlew testDebugUnitTest`, `./gradlew lintDebug`, and R8-minified `./gradlew assembleRelease` succeed cleanly.

---

## 9. Locked Architectural Decisions & Prerequisites

1. **Map Tile Engine (Locked):** **MapLibre Android Native** (`org.maplibre.gl:android-sdk`) — 100% free, open-source, offline tile caching, satellite/OSM XYZ layers, zero Google Cloud billing required.
2. **Notifications (Locked — Option A):** In-App Broadcast Inbox (`GET /api/v1/broadcasts/active` + Room offline cache + bell unread badge) + live foreground in-app notification banner/toast + `WorkManager` periodic (2–6h, `NetworkType.CONNECTED`) background check posting native Android system notifications for newly arrived broadcasts. Zero Firebase/FCM dependency; architecture exposes a clean `BroadcastNotificationSource` interface so FCM can plug in later if sub-second lock-screen push is ever desired.
3. **Local Workstation Prerequisite:** JDK 21 is not yet installed on this PC (`java` / `JAVA_HOME` is not on PATH, while the Android SDK is already present at `C:\Users\golap\AppData\Local\Android\Sdk`). Install/configure **JDK 21** before running Gradle builds in Wave 0.
