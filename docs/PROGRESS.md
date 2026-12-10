# Mouza Map Pro Android (`app/`) — Progress & Handoff State

> **Purpose:** Single source of truth for starting a fresh **Right-Hand (Architect / Reviewer)** chat at any time without losing context, locked decisions, toolchain facts, or git state. Update this file after every approved slice.

---

## 1. Role Split & Workflow Rules

- **Right Hand (এই চ্যাট / Architect & Reviewer):**
  - Architecture, module specs (`docs/specs/SPEC-<module-id>.md`), writing slice-by-slice prompts for the coding agent (always including `JAVA_HOME`, recommended model tier, fresh-chat reminder, and a token-efficiency rule), read-only code review of coding-agent outputs, and git commit + push to `origin/main` after each approved slice.
  - **NEVER** write Kotlin/Gradle application code in the Right-Hand chat (unless user explicitly asks for a small `new/web` or `new/backend` polish fix).
- **Left Hand (বাম হাত / Coding Agent):**
  - Runs in a fresh chat per slice to write actual Kotlin/Compose/Gradle code and run `.\gradlew.bat` verification.
- **Zero Legacy Reuse (STRICT):**
  - **NEVER** read, inspect, copy, or reference anything inside `d:\PROJECTS\mouza-map-pro\old\app`.
- **Language & Style:**
  - Respond concisely in natural **Bengali**, keeping technical identifiers, file paths, and flags in English backticks with clickable `file://` links.

---

## 2. Locked Product & Architecture Decisions

- **Platform & Identity:** Native Android only (`applicationId = "com.mouzamappro.app"`, URI scheme `mouzamappro`). iOS users use `new/web`.
- **Language:** **Bengali-only UI (`bn-BD`)**; no English/i18n toggle.
- **Scope:** All user-facing features + all **11 land-surveying tools** from `new/web` + **full field-ready offline support** (72h Ed25519 Signed Offline Pro Lease, Room DB local persistence, WorkManager background sync via `/calculations/offline-recovery`, cached directory/plans/broadcasts). Admin panel and marketing/blog pages are out of scope.
- **Maps:** Free open-source **MapLibre Android Native** (`org.maplibre.gl:android-sdk`) + free OSM/satellite XYZ tiles. **NO paid Google Maps SDK.**
- **Notifications (Option A):** In-App Broadcast Inbox (`GET /api/v1/broadcasts/active` + Room cache + unread bell badge) + live foreground banner + `WorkManager` periodic (2–6h) local notifications. **NO Firebase/FCM.**
- **Session Policy (Web-Identical Single Session):** Single active session (`SESSION_REVOKED` auto-logout), NOT hard 1:1 admin-only lock. App sends `deviceId`, `deviceName`, `deviceModel` on login; 72h offline lease is wiped immediately on `SESSION_REVOKED` when back online. Admin web UI (`/admin/device-locks`) was also updated to **"Active Sessions & Devices"** supporting both Web + Mobile App sessions.
- **Edge-to-Edge & Keyboard-Safe Modals:** Strict enforcement of `AGENTS.md` + `docs/DESIGN_SYSTEM.md` Section 5 (`enableEdgeToEdge()`, `android:windowSoftInputMode="adjustResize"`, zero hardcoded system bar heights, reactive `WindowInsets`, `DialogProperties(decorFitsSystemWindows = false, usePlatformDefaultWidth = false)` in `MmpDialog`, `contentWindowInsets = { WindowInsets(0, 0, 0, 0) }` + `navigationBarsPadding().imePadding()` in `MmpBottomSheet`).
- **Shell Navigation Style (Option B — Locked):** Seamless edge-to-edge bottom navigation bar (`হোম`, `সার্ভেয়ার`, elevated center emerald `টুলস` action button, `হিসাব`, `প্রোফাইল`) with `MmpTheme.colors.card` extending continuously behind `navigationBarsPadding()`; Top Navbar uses compact `MmpLogo`, notification bell, and circular profile avatar (with web-identical rainbow border ring for PRO users, no `PRO/ফ্রি` header badge).
- **Multi-Accent & Compact UI Principle (Locked):** Avoid monotonous single-color layouts; balance semantic domain accents (`primary`, `clay`, `blueprint`, `gold`, `plum`, `chart4`) and favor compact, information-rich layouts that fit more features cleanly above the fold while preserving `48.dp+` touch targets where appropriate and Light/Dark parity.
- **Consistent shadcn Component Sizing (Locked):** All `Input`, `Button`, `Tabs`, `Select`, `Badge`, and chip components MUST follow one uniform shadcn-equivalent sizing scale from `core:designsystem/ui/*` (matching `new/web`); never mix oversized (`48.dp+` visual blocks) and undersized controls across screens.

---

## 3. Verified Toolchain & Git State

- **Workspace:** `d:\PROJECTS\mouza-map-pro\app\`
- **JDK:** `JAVA_HOME=C:\Users\golap\.jdks\jbr-21.0.11`
- **ADB Preview:** `C:\Users\golap\AppData\Local\Android\Sdk\platform-tools\adb.exe` (Wi-Fi device `192.168.0.105:41311`)
- **Gradle Wrapper:** Gradle `9.6.0` (`.\gradlew.bat`; `gradle.properties` includes `ksp.incremental=false` to prevent AGP 9.5.3 + KSP 2.3.15 stale incremental cache retries)
- **Stack (`app/gradle/libs.versions.toml`):**
  - AGP `9.5.3` (built-in Kotlin `2.4.21` — NO `kotlin-android`, NO `kapt`)
  - Hilt `2.61` + KSP `2.3.15` + AndroidX Hilt `1.4.0`
  - `compileSdk = 37.2` (`release(37) { minorApiLevel = 2 }`), `minSdk = 26`, `targetSdk = 36`
  - Compose BOM `2026.12.00`, Navigation 3 `1.2.2`, Room `2.8.5`, Ktor `3.6.2`, Kotlinx Serialization `1.13.0`, Tink `1.24.0`, DataStore `1.3.0`, Work `2.12.0`, Coil `3.6.3`, MapLibre `13.8.0`.
- **Source Layout:** Kotlin sources live under `src/main/kotlin/`, unit tests under `src/test/kotlin/`.
- **Git & GitHub:**
  - `.git` initialized in `d:\PROJECTS\mouza-map-pro\app\` on branch `main`.
  - `origin` set to `https://github.com/nurulla-hasan/mouza-map-pro-android.git`.
  - Wave 0 (`app-foundation`, Slices 0.1–0.5) committed and pushed to `origin/main`.

---

## 4. Foundational Docs Index

- `d:\PROJECTS\mouza-map-pro\app\AGENTS.md` — Engineering constitution
- `d:\PROJECTS\mouza-map-pro\app\docs\CAPABILITY_MAP.md` — 18 modules across Waves 0–3
- `d:\PROJECTS\mouza-map-pro\app\docs\SPEC.md` — Master app spec & build/test commands
- `d:\PROJECTS\mouza-map-pro\app\docs\DESIGN_SYSTEM.md` — OKLCH→ARGB tokens, typography, common components, Edge-to-Edge/IME contract
- `d:\PROJECTS\mouza-map-pro\app\docs\API_AND_OFFLINE_CONTRACT.md` — Backend endpoints, Bengali errors, Tink+DataStore, single-flight refresh, Ed25519 lease, Room tables
- `d:\PROJECTS\mouza-map-pro\app\docs\specs\SPEC-app-foundation.md` — Wave 0 Slices `0.1`–`0.4`
- `d:\PROJECTS\mouza-map-pro\app\docs\specs\SPEC-auth-session.md` — Wave 1 `auth-session` Slices `1.1`–`1.2`
- `d:\PROJECTS\mouza-map-pro\app\docs\specs\SPEC-subscriptions-offline.md` — Wave 1 `subscriptions-offline` Slices `2.1`–`2.2`
- `d:\PROJECTS\mouza-map-pro\app\docs\specs\SPEC-profile-settings.md` — Wave 1 `profile-settings` Slices `3.1`–`3.2`
- `d:\PROJECTS\mouza-map-pro\app\docs\specs\SPEC-broadcasts-inbox.md` — Wave 1 `broadcasts-inbox` Slices `4.1`–`4.2`
- `d:\PROJECTS\mouza-map-pro\app\docs\specs\SPEC-surveyors-directory.md` — Wave 1 `surveyors-directory` Slices `5.1`–`5.3`
- `d:\PROJECTS\mouza-map-pro\app\docs\specs\SPEC-calculations-cloud.md` — Wave 1 `calculations-cloud` Slices `6.1`–`6.3`
- `d:\PROJECTS\mouza-map-pro\app\docs\specs\SPEC-tool-unit-converter.md` — Wave 2 `tool-unit-converter` Slices `7.1`–`7.2`
- `d:\PROJECTS\mouza-map-pro\app\docs\specs\SPEC-tool-inheritance.md` — Wave 2 `tool-inheritance` Slices `8.1`–`8.2`
- `d:\PROJECTS\mouza-map-pro\app\docs\specs\SPEC-tool-bontok.md` — Wave 2 `tool-bontok` Slices `9.1`–`9.2`
- `d:\PROJECTS\mouza-map-pro\app\docs\specs\SPEC-design-system-v2.md` — Design System v2 (`ui/` + `common/` two-layer architecture & consumer migration) Slices `A`–`C`

---

## 5. Module & Slice Progress

### Wave 0 — `app-foundation`
- [x] **Slice 0.1** — Gradle Multi-Module Skeleton (`:app`, `:core:common`, `:core:designsystem`, `:core:network`, `:core:database`, `:core:offline`) — **Done & Approved**
- [x] **Slice 0.2** — Design System (`:core:designsystem`, bundled `Noto Sans Bengali` + `Geist Mono`, Light/Dark/`sheet*` tokens, 25+ primitives, WindowInsets/IME-safe scaffolds/dialogs/sheets, previews, JVM tests) — **Done & Approved**
- [x] **Slice 0.3** — Core Common, Tink Encrypted Store & Ktor Network (`:core:common`, `:core:offline`, `:core:network`) — **Done & Approved**
- [x] **Slice 0.4** — Room Database (`MmpDatabase` v1 + 9 entities/DAOs + exported schema), WorkManager `HiltWorker` sync base, Navigation 3 5-tab Bengali shell (`হোম`, `টুলস`, `সার্ভেয়ার`, `হিসাব`, `প্রোফাইল`), startup `/app-config/version` check, persisted theme wiring, `StrictMode` — **Done & Approved**
- [x] **Slice 0.5** — UI Shell Polish (Approved Option B Bottom Navigation Bar with elevated center `টুলস` action + seamless system nav bar surface, polished Top Navbar, and Bengali Home Dashboard shell) — **Done & Approved**

### Wave 1 — `auth-session` (`docs/specs/SPEC-auth-session.md`)
- [x] **Slice 1.1** — `:core:network` `safeApiCallUnit`, `:feature:auth` Data/Domain (`AuthRemoteDataSource`, `GooglePkceHelper`, `DeviceInfoProvider`, `AuthRepository`, Safe Logout Guard) & JVM Unit Tests — **Done & Approved**
- [x] **Slice 1.2** — `:feature:auth` Bengali Compose UI (`Login`, `Register`, `VerifyOtp`, `ForgotPassword`), `mouzamappro://` Chrome Custom Tabs Deep Link & `:app` Navigation 3 Wiring — **Done & Approved**

### Wave 1 — `subscriptions-offline` (`docs/specs/SPEC-subscriptions-offline.md`)
- [x] **Slice 2.1** — `:core:offline` Ed25519 Signed Offline Lease Verifier (`Ed25519LeaseVerifier`), Reboot-Resilient Clock-Tamper Guard (`OfflineLeaseEvaluator`, `SystemClockProvider`), `SessionStore` lease/anchor persistence, `:feature:subscription` module scaffold + data/domain/Room cache, `MainViewModel` live `isPro` & reconnect sync, and JVM Unit Tests — **Done & Approved**
- [x] **Slice 2.2** — `:feature:subscription` Bengali Pricing (`PricingScreen`, `PricingViewModel`), Manual bKash/Nagad/Rocket Checkout Sheet (`ManualCheckoutSheet`), Offline Lease Status Card (`OfflineLeaseStatusCard`), Pro Access Gate Dialog (`ProGateDialog`), `:app` Navigation 3 wiring, and `PricingViewModelTest` — **Done & Approved**

### Wave 1 — `profile-settings` (`docs/specs/SPEC-profile-settings.md`)
- [x] **Slice 3.1** — `:feature:profile` Gradle setup, Domain Models (`UserProfile`, `UpdateProfileInput`, `ChangePasswordInput`), Pure-Kotlin `ProfileValidator` (`bn-BD` + Bengali digit normalization), `ProfileRemoteDataSource` (`GET /auth/me`, `PATCH /auth/me`, `POST /auth/change-password`, multipart `PATCH /users/profile-image`), `ProfileRepositoryImpl` + `SessionStore` sync, Hilt `ProfileModule`, and JVM Unit Tests (`ProfileValidatorTest`, `ProfileRepositoryImplTest`) — **Done & Approved**
- [x] **Slice 3.2** — `:feature:profile` Bengali Compose UI (`ProfileViewModel`, `ProfileEditScreen` with Photo Picker + Coil 3 + <= 5 MB compression, `ChangePasswordSheet`), `ProfileTabContent`, unified dynamic TopBar (`ShellTopBarGreeting` across all 5 tabs) + `:app` Navigation 3 wiring (`ProfileRoute.EditProfile`), and `ProfileViewModelTest` — **Done & Approved**

### Wave 1 — `broadcasts-inbox` (`docs/specs/SPEC-broadcasts-inbox.md`)
- [x] **Slice 4.1** — `:feature:broadcast` Gradle setup, Domain Models, `BroadcastRemoteDataSource` (`GET /broadcasts/active`), `BroadcastRepositoryImpl` (Room `CachedBroadcastDao` flag preservation & expiry pruning), `BroadcastPollWorker` (`@HiltWorker` + 4h schedule + `mmp_broadcasts` local notification), Hilt `BroadcastModule`, and `BroadcastRepositoryImplTest` — **Done & Approved**
- [x] **Slice 4.2** — `:feature:broadcast` Bengali Compose UI (`BroadcastViewModel`, `BroadcastInboxSheet`, `BroadcastBanner`), `:app` `MainViewModel` + `MmpAppShell` + `HomeTabContent` live bell badge & inbox wiring, and `BroadcastViewModelTest` — **Done & Approved**

### Wave 1 — `surveyors-directory` (`docs/specs/SPEC-surveyors-directory.md`)
- [x] **Slice 5.1** — `:feature:surveyor` Gradle setup, Domain Models, Pure-Kotlin `SurveyorValidator`, DTOs, `SurveyorRemoteDataSource`, `SurveyorRepositoryImpl` (Room `CachedSurveyorDao` / `CachedDistrictDao` / `CachedServiceDao`), Hilt `SurveyorModule`, and JVM Unit Tests (`SurveyorValidatorTest`, `SurveyorRepositoryImplTest`) — **Done & Approved**
- [x] **Slice 5.2** — `:feature:surveyor` Public Directory (`SurveyorDirectoryScreen` + `SurveyorFilterSheet` replacing placeholder `সার্ভেয়ার` tab), Detail (`SurveyorDetailScreen` + Call/WhatsApp + `WriteReviewSheet`), `:app` Nav3 wiring (`SurveyorRoute.Detail`), and ViewModel Tests — **Done & Approved**
- [x] **Slice 5.3** — `:feature:surveyor` Join as Surveyor (`JoinAsSurveyorScreen` + certificate upload) & Surveyor Profile Management (`ManageSurveyorProfileScreen`), `ProfileTabContent` entry points, and `SurveyorOnboardingViewModelTest` — **Done & Approved**

### Wave 1 — `calculations-cloud` (`docs/specs/SPEC-calculations-cloud.md`)
- [x] **Slice 6.1** — `:core:offline` `OfflineMutationSyncHandler` multibinding & `OfflineSyncWorker` wiring, `:feature:calculation` Gradle setup, Domain Models, `CalculationValidator`, `CalculationPayloadHasher`, `CalculationGeometryHelper`, `CalculationRemoteDataSource`, Room-first `CalculationRepositoryImpl`, FIFO `CalculationSyncHandler` (`/offline-recovery` fallback), Hilt DI & 43 JVM unit tests — **Done & Approved**
- [x] **Slice 6.2** — Calculations Workspace UI (`CalculationsScreen`, Stats Strip, Scope Tabs, Compact Cards, Canvas Polygon Blueprint Detail Sheet, PRO Edit Sheet, Delete/Revoke Confirm) & `:app` Wiring (`MmpAppShell`, `HomeViewModel`, 39 JVM unit tests) — **Done & Approved**
- [x] **Slice 6.3** — Direct Calculation Sharing Sheet (`ShareCalculationSheet`, `ShareCalculationViewModel`, wired into `CalculationsScreen` + 7 JVM unit tests) — **Done & Approved**

### Design System v2 & Home UI Redesign (`docs/specs/SPEC-design-system-v2.md`)
- [x] **Slice A** — `:core:designsystem` `ui/` package (28 shadcn-equivalent base primitives with no `Mmp` prefix, WindowInsets/IME-safe dialogs & sheets) — **Done & Approved**
- [x] **Slice B** — `:core:designsystem` `common/` package (28 app-specific composites built strictly on `ui/` + `MmpTheme` tokens, `PageWrapper`, `SectionWrapper`, `SectionHeading`, `ScreenScaffold`, `TopBar`, `ImageCropDialog`, `BengaliNumberFormatter`, JVM unit tests) — **Done & Approved**
- [x] **Slice C + Home Redesign** — Migrated all 27 consumer files across `:app` & `:feature:*` to `ui.*` and `common.*`, deleted legacy `core/designsystem/component/Mmp*.kt`, updated `DESIGN_SYSTEM.md` & `AGENTS.md`, and polished Home dashboard (`HomeTabContent.kt`, `HomeHeroSlider.kt`, `PageWrapper.kt` `sectionSpacing = MmpSpacing.xl`) with compact horizontal tool tiles, dashed unauthenticated projects callout, multicolor surveyor cards, and tight section rhythm — **Done & Approved**
- [x] **Home Live Wiring, Surveyor Redesign & Compact Density Polish** — Wired live Home dashboard (`HomeViewModel`, `HomeTabContent`, `MmpAppShell`, `HomeViewModelTest`), redesigned Surveyor directory/filter sheet & onboarding chips (`SurveyorDirectoryScreen`, `SurveyorFilterSheet`, `SurveyorOnboardingFormComponents`), and applied global compact mobile density polish across `:core:designsystem` (`MmpTypography`, `Button`, `Card`, `Input`, `Select`, `Sheet`, `Switch`, `SearchInput`, `ProfileAvatarUpload`) + `ProfileTabContent` / `ProfileEditScreen` — **Done & Verified**
- [x] **Pre-Wave-2 UI Polish & Skeleton Parity Pass** — Updated TopBar defaults (`TopBar.kt`), switched center `টুলস` FAB to `colors.highlight` (`MmpAppShell.kt`), removed duplicate bottom review button & added `SurveyorDetailSkeleton` (`SurveyorDetailScreen.kt`) and `ManageSurveyorProfileSkeleton` (`ManageSurveyorProfileScreen.kt`), compacted Calculations top filters into inline stats + single-row search/sort (`CalculationsScreen.kt`), and tightened Pricing screen density (`PricingScreen.kt`) — **Done & Verified**

### Wave 2 — `tool-unit-converter` (`docs/specs/SPEC-tool-unit-converter.md`)
- [x] **Slice 7.1** — `:feature:tool-unit-converter` Gradle setup, Pure-Kotlin Engine (`UnitConverterModels`, `UnitConverterConstants`, `UnitNumberFormatter`, `ConversionEngine`, `KhatianShareCalculator`, `SurveyorChainCalculator`, `UnitReportFormatter`) & JVM Unit Tests (20/20 passed) — **Done & Approved**
- [x] **Slice 7.2** — `:feature:tool-unit-converter` `UnitConverterViewModel`, compact Bengali Compose UI (4 modes + Quick Presets + 4 KPI cards + 16-unit table + Cheatsheet Accordion + Clipboard/Share Sheet), 1:1 `new/web` 12-tool 2-column `ToolsTabContent` hub (multi-color card tint, neutral `colors.foreground` 1-line titles, top "সারা দেশের মৌজা ম্যাপ" Google Drive link card), green `colors.primary` center `টুলস` FAB (`MmpAppShell.kt`), uniform `MmpIcons.Ruler` icon for saved calculations (`HomeTabContent.kt`), `slide.accent` hero eyebrow pill (`HomeHeroSlider.kt`), `ToolRoute.UnitConverter`, and `UnitConverterViewModelTest` — **Done & Approved**
- [x] **App-Wide Page Audit & UI Consistency Pass** — Resolved all Critical & Required findings across `:app`, `:core:designsystem`, `:feature:auth`, `:feature:subscription`, `:feature:profile`, `:feature:broadcast`, `:feature:surveyor`, `:feature:calculation`, and `:feature:tool-unit-converter` (fixed `MmpAppShell` `movableContentOf` state capture, Google PKCE flow-nonce + resume grace window, `<queries>` download URL intent, `SurveyorCertificateHelper` OOM cap, `BengaliIntegerTextField` stale closure, `HomeViewModel` `CalculationRepository` migration, `CalculationsViewModel` job cancellation, slim `BadgeSize.Xs`, `MmpTypography` `monoTitle`/`monoHeadline`, clean 1-line `ToolsTabContent` hub, uniform compact shadcn component sizing, and split 1,000+ line files; verified 184/184 tests & 0 lint errors) — **Done & Approved**

### Wave 2 — `tool-inheritance` (`docs/specs/SPEC-tool-inheritance.md`)
- [x] **Slice 8.1** — `:feature:tool-inheritance` Gradle setup, Pure-Kotlin Engine (`InheritanceModels`, `InheritanceConstants`, `InheritanceNumberFormatter`, `FaraezCalculator`, `HinduInheritanceCalculator`, `AnnaShareCalculator`, `CustomShareCalculator`, `InheritanceReportFormatter`) & JVM Unit Tests (`24/24` passed, `lintDebug` 0 issues) — **Done & Verified**
- [x] **Slice 8.2** — `:feature:tool-inheritance` `InheritanceViewModel`, compact Bengali Compose UI (4 modes + KPI summary + heir breakdown + rules accordion + copy/share), `:app` `ToolRoute.InheritanceCalculator` + `ToolsTabContent` active wiring, and `InheritanceViewModelTest` (`32/32` `:feature:tool-inheritance` + `12/12` `:app` passed, ADB installed on `M2101K6G`) — **Done & Verified**

### Wave 2 — `tool-bontok` (`docs/specs/SPEC-tool-bontok.md`)
- [x] **Slice 9.1** — `:feature:tool-bontok` Gradle setup, Pure-Kotlin Engine (`BontokModels`, `BontokConstants`, `BontokAreaCalculator`, `BontokBackupCodec`, `BontokReportFormatter`) & JVM Unit Tests (`14/14` passed, `lintDebug` 0 issues) — **Done & Verified**
- [x] **Slice 9.2** — `:feature:tool-bontok` `BontokLocalStorage` (`NonCancellable` flush), `BontokViewModel`, simple 2-tab Compose UI (`তথ্য ও সারি` + `চিঠা প্রিভিউ` + A4 `PrintManager` + SAF JSON backup/restore + column/print settings sheet), `:app` `ToolRoute.BontokSheet` + `ToolsTabContent` `"ফ্রি"` wiring + Home shortcut, and `BontokViewModelTest` (`24/24` `:feature:tool-bontok` + `12/12` `:app` passed, ADB installed on `192.168.0.101:37245`) — **Done & Verified**

### Upcoming Waves (per `docs/CAPABILITY_MAP.md`)
- **Wave 2 (Standard Tools):** `tool-unit-converter` → `tool-inheritance` → `tool-bontok` → `tool-demarcation-sheet`
- **Wave 3 (GIS / Drawing Tools):** `tool-land-measurement` → `tool-sarjomin-maap` → `tool-tracer` → `tool-pantagraph` → `tool-map-joint` → `tool-mouza-geo` → `tool-kmz-viewer`

*(Before issuing slices for any Wave 1–3 module, first write `d:\PROJECTS\mouza-map-pro\app\docs\specs\SPEC-<module-id>.md` matching `new/web` & `new/backend` parity.)*

---

## 6. Immediate Next Actions (For Fresh Right-Hand Chat)

1. Wave 2 `tool-inheritance` is pushed to `origin/main` (`98328f0`).
2. Wave 2 `tool-bontok` (Slices `9.1`–`9.2`) is complete, verified (`24/24` tool tests + `12/12` app tests + `0` lint errors), and installed on ADB `192.168.0.101:37245` (working tree uncommitted, pending user confirmation to commit & push before starting `tool-demarcation-sheet`).
