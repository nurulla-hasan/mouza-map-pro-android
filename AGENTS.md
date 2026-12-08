<!-- BEGIN:mmp-android-agent-rules -->

# Mouza Map Pro Android (`app`) — Engineering Constitution

## ⚠️ This is NOT Legacy Android / AGP 8

This project targets **Android Gradle Plugin (AGP) 9.x**, **Kotlin 2.5.x**, **Jetpack Compose BOM 2026.12.00**, **Jetpack Navigation 3**, **Room 2.8.x**, **Hilt + KSP**, **Ktor 3**, and **DataStore + Google Tink**.

- **AGP 9 Built-in Kotlin:** NEVER apply `org.jetbrains.kotlin.android` (`kotlin("android")`) or `org.jetbrains.kotlin.kapt` (`kotlin("kapt")`) in Gradle build scripts — both collide with AGP 9's built-in Kotlin support. Strictly use **KSP** (`com.google.devtools.ksp`).
- **No Deprecated Crypto Storage:** NEVER use `EncryptedSharedPreferences` (`androidx.security:security-crypto`) or raw `SharedPreferences` for tokens, secrets, or clock anchors. Strictly use **Jetpack DataStore + Google Tink (`tink-android`)** backed by Android Keystore AEAD.
- **100% Jetpack Compose + Material 3:** NEVER add XML layouts, `Fragment`s, `ViewBinding`, or `LiveData`. Use Compose UI, `StateFlow` / `SharedFlow`, and `collectAsStateWithLifecycle()`.
- **Platform & Scope:**
  - **Android-only** (`applicationId = "com.mouzamappro.app"`, URI scheme `mouzamappro`, `minSdk = 26`, `compileSdk = 36`, `targetSdk = 36`).
  - **Bengali-only UI:** No English/i18n language switcher (`i18next` or multi-locale resource switching is out of scope). Domain-standard technical abbreviations like `PRO`, `TrxID`, `KMZ`, `KML`, `PDF`, `A4`, `GPS`, `OTP` remain natural where used in [new/web](../new/web).
  - **No Admin Panel:** Admin moderation, user/plan/subscriber management, and broadcast dispatch live exclusively in [new/web](../new/web).

<!-- END:mmp-android-agent-rules -->

---

## 📚 Documentation & Knowledge Rules

1. **Do NOT rely on outdated pre-trained Android patterns.**
2. **ALWAYS verify latest official syntax** against `developer.android.com`, `kotlinlang.org`, `ktor.io`, and `coil-kt.github.io` before adopting or upgrading any framework API.
3. **Read the project docs first:** Before touching any feature, read [docs/CAPABILITY_MAP.md](docs/CAPABILITY_MAP.md), [docs/SPEC.md](docs/SPEC.md), [docs/DESIGN_SYSTEM.md](docs/DESIGN_SYSTEM.md), and [docs/API_AND_OFFLINE_CONTRACT.md](docs/API_AND_OFFLINE_CONTRACT.md), plus the relevant module spec `docs/specs/SPEC-<module-id>.md`.
4. **Strict Source-of-Truth Rule (Zero Legacy Reuse):** NEVER read, copy, port, or reference anything from `old/app`. Every feature, design token, component convention, and math engine in `app/` MUST be modeled strictly from [new/web](../new/web) and [new/backend](../new/backend).

---

## 🎨 Design System & Compose Primitive Rules

1. **Reuse `core:designsystem` Primitives First:** Always check `core/designsystem/src/main/kotlin/.../ui/` and `.../common/` before building any UI element (`Button`, `Card`, `Badge`, `Input`, `Textarea`, `Select`, `InputOtp`, `Dialog`, `AlertDialog`, `Sheet`, `AppSnackbarHost`, `PageWrapper`, `SectionWrapper`, `ScreenScaffold`, `ToolScaffold`, `TopBar`, `FloatingDock`, `ResultsPill`, `EmptyState`, `OfflineBanner`, `SearchInput`, `FormInput`, `ConfirmationModal`, `Modal`).
2. **Never Override Primitive Appearance at Call Sites:** NEVER chain visual modifiers (`background(...)`, `border(...)`, custom `padding(...)`, font size/weight overrides, or color overrides) onto `Button`, `Card`, `Badge`, `Input`, etc. to mutate their internal look.
3. **Layout & Width Exception (`fillMaxWidth` / `weight` is allowed):**
   - Modifiers controlling container sizing and placement (`Modifier.fillMaxWidth()`, `Modifier.weight(1f)`, `Modifier.wrapContentWidth()`, `Modifier.align(...)`) are permitted on primitives.
   - For outer gaps between sibling components, prefer parent `Arrangement.spacedBy(MmpSpacing.*)` or `Spacer` over adding outer margins inside components.
4. **Extend Variants in Primitive Source Files:** If a new visual variant or size is genuinely needed, extend the component's `enum` (`ButtonVariant`, `ButtonSize`, `BadgeVariant`, `CardVariant`) inside `core/designsystem/ui/**` so every screen gets the same design contract.
5. **Minimum Touch Target Rule (No Tiny Buttons):** NEVER create interactive buttons smaller than `48.dp` minimum touch height (`ButtonSize.Default = 48.dp`, `Lg = 52.dp`, `Xl = 56.dp`, `Icon = 48.dp`). This mirrors `new/web`'s ban on `size="sm"` / `size="xs"` buttons.
6. **Exemption for Design System Source Files:** Files inside `core/designsystem/**` and print-sheet / map-canvas renderers consuming `MmpTheme.colors.sheet*` are where concrete recipes live and are exempt from consumption-side rules.

✅ **Allowed** — layout width stretching to parent container:

```kotlin
Button(
    text = "সাইন ইন করুন",
    onClick = { onAction(LoginAction.Submit) },
    size = ButtonSize.Lg,
    modifier = Modifier.fillMaxWidth(),
)
```

✅ **Correct** — extend appearance via primitive enum inside `core:designsystem`:

```kotlin
// Button.kt (inside core/designsystem/ui)
enum class ButtonVariant { Default, Highlight, Blueprint, Clay, Outline, Secondary, Ghost, Destructive, Link }

// Usage in feature screen
Button(
    text = "রিপোর্ট প্রিন্ট করুন",
    variant = ButtonVariant.Blueprint,
    onClick = onPrint,
)
```

❌ **Wrong** — ad-hoc visual overrides on a primitive at call site:

```kotlin
androidx.compose.material3.Button(
    onClick = onPrint,
    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0077C7)),
    modifier = Modifier.height(36.dp).padding(horizontal = 20.dp),
) {
    Text("প্রিন্ট", color = Color.White)
}
```

---

## 🎨 Semantic Color System Rules

1. **NEVER hardcode color values** (`Color(0xFF...)`, `Color.White`, `Color.Black`, `Color.Red`, `Color.Gray`, `Color.Blue`, `Color.Green`) inside any feature screen, component, or dialog.
2. **ALWAYS use `MmpTheme.colors.*` semantic tokens:** `background`, `foreground`, `card`, `cardForeground`, `popover`, `popoverForeground`, `primary`, `primaryForeground`, `secondary`, `secondaryForeground`, `muted`, `mutedForeground`, `accent`, `accentForeground`, `clay`, `clayForeground`, `gold`, `goldForeground`, `highlight`, `highlightForeground`, `blueprint`, `blueprintForeground`, `plum`, `plumForeground`, `destructive`, `destructiveForeground`, `border`, `input`, `ring`, `chart1..5`, and print-sheet tokens `sheetPaper`, `sheetSurface`, `sheetInk`, `sheetInkMuted`, `sheetBorder`, `sheetBorderStrong`, `sheetPlotStroke`, `sheetPlotFill`, `sheetDiagonal`, `sheetAccent`.
3. **Both Light & Dark Modes Required:** Every color token in `MmpColors.kt` MUST exist in BOTH `MmpLightColors` and `MmpDarkColors` (derived from [new/web/src/app/globals.css](../new/web/src/app/globals.css) — see [docs/DESIGN_SYSTEM.md](docs/DESIGN_SYSTEM.md)). Never add a token to one theme without adding its counterpart to the other.
4. **Opacity via `.copy(alpha = ...)` only:** Use `MmpTheme.colors.primary.copy(alpha = 0.10f)` or `MmpTheme.colors.border.copy(alpha = 0.50f)` rather than defining separate opacity colors.
5. **Exemption:** `core/designsystem/theme/MmpColors.kt`, `core/designsystem/ui/**`, `core/designsystem/common/**`, and `PdfDocument`/print renderers using `MmpTheme.colors.sheet*` (or `MmpSheetPalette` in non-Composable print renderers).

---

## 📏 Spacing, Radius, Typography & Layout Rules

1. **Never use arbitrary magic `dp` numbers** for page padding, card padding, gaps, or corner radii in feature screens.
2. **ALWAYS use design-system tokens:**
   - `MmpSpacing`: `xs = 4.dp`, `sm = 8.dp`, `md = 12.dp`, `lg = 16.dp`, `xl = 24.dp`, `xxl = 32.dp`.
   - `MmpRadius`: `sm = 10.dp`, `md = 12.dp`, `lg = 16.dp`, `xl = 22.dp`, `xxl = 28.dp`, `full = 999.dp`.
3. **Typography Standard:**
   - Primary UI font: **`Anek Bangla`** (`400`, `500`, `600`, `700`) bundled in `core/designsystem/src/main/res/font/`.
   - Numeric / coordinate / scale / area readout font: **`Geist Mono`** (`400`, `500`, `600`) with `fontFeatureSettings = "tnum"`.
   - Use `MmpTheme.typography.*` styles; never construct raw `TextStyle(fontSize = ...)` inline in screens.
4. **Layout Scaffolds:**
   - **Normal content screens** MUST use `ScreenScaffold` + `PageWrapper` (`core.designsystem.common`) for uniform top bar, adaptive width (`maxWidth = 840.dp` on tablets/foldables), edge-to-edge system bar insets, and consistent `MmpSpacing.lg` horizontal gutters.
   - **Full-screen studio / map tools** MUST use `ToolScaffold` (edge-to-edge full canvas + `TopBar` + `ResultsPill` + `FloatingDock` + `Sheet` inspector).
5. **Edge-to-Edge, System Navigation Bar & Keyboard-Safe Modals:**
   - **Zero hardcoded system bar heights:** Never hardcode `24.dp`/`48.dp`/`56.dp` for status or navigation bars; always use reactive Compose `WindowInsets` (`statusBarsPadding()`, `navigationBarsPadding()`, `displayCutoutPadding()`, `imePadding()`, `safeDrawing`) so both 3-button and gesture navigation adapt dynamically.
   - **Manifest & Insets:** `MainActivity` calls `enableEdgeToEdge()`, `AndroidManifest.xml` sets `android:windowSoftInputMode="adjustResize"`, and `ScreenScaffold` applies `consumeWindowInsets(innerPadding)` before nested `imePadding()`.
   - **Keyboard-safe Modals & Sheets:** `Dialog`/`AlertDialog`/`Modal`/`ConfirmationModal` MUST use `DialogProperties(decorFitsSystemWindows = false, usePlatformDefaultWidth = false)` with `safeDrawingPadding().imePadding().widthIn(max = 520.dp)` and scrollable content; `Sheet` MUST set `contentWindowInsets = { WindowInsets(0, 0, 0, 0) }` with internal `navigationBarsPadding().imePadding()` and scrollable body (see [docs/DESIGN_SYSTEM.md](docs/DESIGN_SYSTEM.md)).

---

## 🚫 Common AI Anti-Patterns (Strictly Forbidden)

1. **NO Legacy Android Stack:** No `kotlin-android` plugin, no `kapt`, no XML layouts, no `Fragment`s, no `LiveData`, no `AsyncTask`, no `GlobalScope`.
2. **NO Deprecated Crypto / Raw Storage:** No `EncryptedSharedPreferences`, no `MasterKeys`, no storing auth tokens or offline leases in `Room` plaintext or raw `SharedPreferences`.
3. **NO Direct Network/DB Calls in UI:** Composables and ViewModels MUST NEVER touch Ktor `HttpClient` or Room `Dao` directly. Strict layer flow:
   ```text
   Composable Screen → ViewModel (StateFlow / Channel Effect) → UseCase / Repository → RemoteDataSource (Ktor) & LocalDataSource (Room / Tink DataStore)
   ```
4. **NO Silent Error Swallowing & NO Swallowing `CancellationException`:**
   - NEVER write `catch (_: Exception) {}`.
   - Inside `suspend` functions, ALWAYS rethrow `kotlinx.coroutines.CancellationException` before mapping failures into `AppResult.Error(AppError)` and `toBengaliMessage()`.
5. **NO Geometry / Calculation Logic in UI or Android-Coupled Classes:**
   - Every tool's math, geometry, polygon splitting, Faraez/Hindu inheritance math, unit conversions, pagination, and KMZ/KML parsing MUST live in pure Kotlin (`engine/` package with **zero `android.*` imports**) and MUST have JVM unit tests verified against [new/web](../new/web)'s `__tests__` test vectors.
6. **NO Exposed Mutable State:** `MutableStateFlow` MUST stay `private` inside the `ViewModel`; expose `val uiState: StateFlow<FeatureUiState> = _uiState.asStateFlow()`.
7. **NO Global Modal State Pollution:** Keep simple confirmation dialogs and modal triggers self-contained in the screen/component state unless shared across navigation entries.
8. **NO Heavy Bitmap / PDF Decoding on Main Thread:** All `PdfRenderer` page rendering, tiled bitmap decoding, image manipulation, and `PdfDocument` A4 export MUST run on `Dispatchers.Default` / `Dispatchers.IO` with bounded `LruCache` memory limits and StrictMode clean in debug builds.
9. **NO Admin UI or Multi-Language Switcher:** Do not scaffold admin moderation routes or `i18n` English/Bengali toggle machinery.
10. **NO Legacy `old/app` Reuse:** Never read, inspect, copy, or reference code or patterns from `old/app`. Build 100% fresh from `new/web` architecture and `new/backend` APIs.
11. **NO Paid Map SDKs or Unapproved Firebase Bloat:** Use free open-source **MapLibre Android Native** for `tool-mouza-geo` and `tool-kmz-viewer` (NEVER add paid Google Maps SDK). Use **Option A** (In-App Broadcast Inbox + live in-app banner + `WorkManager` periodic system notification check) for `broadcasts-inbox` — do NOT add Firebase/FCM dependencies unless explicitly approved later.

---

## 🔐 Offline-First & Security Architecture Rules

1. **Single-Flight Token Refresh:** Auth interceptor uses a Kotlin `Mutex` so concurrent `401` responses share one `POST /api/v1/auth/refresh-token` call and retry once; on `SESSION_REVOKED`, clear local session and emit forced logout navigation.
2. **Device Lock Metadata:** Credential login (`POST /api/v1/auth/login`) MUST attach `deviceId`, `deviceName`, and `deviceModel` matching backend `loginSchema`.
3. **Ed25519 Signed Offline Pro Lease:**
   - Verify server-issued leases using `ACTIVE_LEASE_KEY_ID = "mmp-ed25519-2026-02"` and canonical string `MMP_OFFLINE_LEASE_V1|version|leaseId|userId|subscriptionId|issuedAt|subscriptionEndDate|leaseExpiresAt|keyId` (verified against [pro-crypto.ts](../new/backend/src/modules/subscription/pro-crypto.ts)).
   - Never hardcode or commit private keys; inject the Ed25519 public key via `BuildConfig` (`local.properties` / CI secret).
   - Track reboot-resilient monotonic time via `SystemClock.elapsedRealtime()` stored in Tink-encrypted DataStore with `15 * 60 * 1000L` ms NTP drift tolerance.
4. **Offline Calculation Queue & Recovery:**
   - Save locally into Room immediately (`SYNCED`, `PENDING_CREATE`, `PENDING_UPDATE`, `PENDING_DELETE`, `FAILED_NEEDS_RECOVERY`).
   - Enqueue `WorkManager` (`NetworkType.CONNECTED`) with exponential backoff.
   - Use deterministic UUIDv4 `clientMutationId` and SHA-256 `clientPayloadHash` against `POST /api/v1/calculations` or `POST /api/v1/calculations/offline-recovery` (when offline with a valid signed lease).
5. **Safe Logout Guard:** Before clearing session tokens, check `PendingMutationDao` for unsynced offline calculations; if pending items exist, block silent wipe and show a Bengali confirmation dialog offering "সিঙ্ক করে লগআউট" or explicit force-discard warning.

---

## 💡 Naming & Gradle Module Conventions

1. **Incremental Modularity:** Follow [docs/CAPABILITY_MAP.md](docs/CAPABILITY_MAP.md) build order strictly:
   - Wave 0 core modules: `:app`, `:core:common`, `:core:designsystem`, `:core:network`, `:core:database`, `:core:offline`.
   - Feature modules: `:feature:<module-id>` added one vertical slice at a time after its `docs/specs/SPEC-<module-id>.md` is approved.
2. **Kotlin Naming:**
   - Files & types: `PascalCase` (`LoginScreen.kt`, `LandMeasurementViewModel.kt`).
   - Functions, properties, helpers: `camelCase` (`formatShotok`, `calculatePolygonArea`).
   - State contract per screen: `<Feature>UiState`, `<Feature>Action`, `<Feature>Effect`, `<Feature>ViewModel`.
   - Data layer: `<Domain>Repository`, `<Domain>RepositoryImpl`, `<Domain>RemoteDataSource`, `<Entity>Entity`, `<Entity>Dao`.
   - Navigation 3 keys: `@Serializable data object ... : NavKey` or `@Serializable data class ...(...) : NavKey`.

---

## 🛡️ Three-Tier Boundaries

- **Always do:**
  - Read `docs/SPEC.md` and the active `docs/specs/SPEC-<module-id>.md` before writing code.
  - Run `./gradlew testDebugUnitTest` and `./gradlew lintDebug` (or targeted module tests) after each vertical slice and verify real output.
  - Keep pure math engines in `engine/` with unit tests matching `new/web` test vectors.
  - Use `MmpTheme.colors.*`, `MmpSpacing.*`, `MmpRadius.*`, and `core:designsystem` primitives.
- **Ask first:**
  - Any change to [new/backend](../new/backend) (must be backwards-compatible and approved first).
  - Adding a new Gradle dependency or changing `libs.versions.toml` major versions.
  - Changing Room database schema versions / migrations once persisted data exists.
  - Changing Ed25519 lease key IDs or security storage architecture.
- **Never do:**
  - Commit signing keystores, `local.properties` secrets, API keys, or `PRO_OFFLINE_PRIV_KEY`.
  - Disable ProGuard/R8 rules silently, skip or delete failing tests, or suppress lint warnings without documented justification.
  - Build Admin features or multi-language English UI toggles inside `app/`.
  - Read, copy, or import any code, assets, or patterns from `old/app`.

---

# 🧠 Agent Skills Execution Matrix

> **Mandatory Skill-First Rule:** For **every** task (spec writing, UI, networking, offline storage, debugging, refactoring, security), you **MUST** read the relevant skill's `SKILL.md` file **before** writing code or making changes.

| Development Phase / Scenario | Skill to Invoke | Mandatory Workflow / Action |
|---|---|---|
| **Requirement Gathering & Clarity** | `interview-me` / `spec-driven-development` | Confirm intent, capability boundaries, and acceptance criteria before coding. |
| **Breaking Down Tasks** | `planning-and-task-breakdown` | Decompose module specs into atomic vertical slices (`Engine + Tests → Data/Room/API → ViewModel → Compose UI`). |
| **Grounding in Official Docs** | `source-driven-development` | Verify AGP 9, Compose BOM, Navigation 3, Room, Hilt, Ktor 3, Tink, DataStore APIs against official docs. |
| **Android Build, Emulator & UI Verification** | `android-cli` / `android-device-hub` / `compose-preview` | Build, install, inspect layout/screen, and verify Jetpack Compose previews and device behavior. |
| **UI & Component Architecture** | `frontend-ui-engineering` | Mobile-first Bengali typography, strict `MmpTheme.colors.*`, zero hardcoded colors, `48.dp+` touch targets, Light+Dark parity. |
| **API, Schema & Offline Contract** | `api-and-interface-design` | Typed Ktor DTOs, `AppResult<T>`, Room entities/DAOs, WorkManager idempotent sync contracts. |
| **Executing Code Changes** | `incremental-implementation` | One thin vertical slice at a time; write tests and verify Gradle build/tests after each slice. |
| **Tests & Math Parity** | `test-driven-development` | Red-green-refactor loop for all 11 tool math engines, Ed25519 lease verification, and ViewModel flows. |
| **Handling Bugs & Build Failures** | `debugging-and-error-recovery` | Stop-the-line root-cause fix; never suppress errors or bypass failing assertions. |
| **Auth, Crypto & Sensitive Storage** | `security-and-hardening` | Tink+DataStore AEAD, Ed25519 verification, `SESSION_REVOKED` handling, safe logout guard. |
| **Pre-Merge & Quality Gate** | `code-review-and-quality` | Multi-axis review for hardcoded colors/sizes, main-thread I/O, leaks, and rule compliance. |
| **Refactoring & Cleanups** | `code-simplification` | Shallow nesting, shared helpers, dead code removal without changing behavior. |
