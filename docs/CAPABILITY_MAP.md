# Capability Map: Mouza Map Pro Android (`app`)

This initiative bundles 18 independently testable capabilities across a 4-wave incremental build plan. Every module ID below is **stable kebab-case** and serves as the index for module-level specs (`docs/specs/SPEC-<module-id>.md`), Gradle feature modules (`:feature:<module-id>`), and incremental delivery slices.

**Scope summary:** All user-facing features and all 11 land-surveying tools from [new/web](../../new/web), upgraded with full field-ready offline support (Room + Ed25519 Offline Pro Lease + WorkManager sync) in Native Kotlin + Jetpack Compose, **Bengali-only UI**, **Android-only**, and **no Admin Panel**.

---

## Module Inventory & Dependency Table

### Wave 0 — Foundation

| Module id | Responsibility | Web Parity Reference | Depends on |
|---|---|---|---|
| `app-foundation` | AGP 9 multi-module setup, Hilt + KSP, Navigation 3 shell, `core:designsystem` (`MmpTheme`, `Noto Sans Bengali`/`Geist Mono`, UI primitives), `core:network` (Ktor 3 + single-flight refresh + `AppResult`), `core:database` (Room), `core:offline` (Tink+DataStore, network monitor, WorkManager sync base), App Version & Force Update check (`GET /app-config/version`) | `src/app/layout.tsx`, `globals.css`, `components/ui/*`, `components/common/*`, `services/api/app-config.api.ts` | `—` |

### Wave 1 — Core Platform & Offline-First Backbone

| Module id | Responsibility | Web Parity Reference | Depends on |
|---|---|---|---|
| `auth-session` | Email login (with `deviceId`, `deviceName`, `deviceModel`), Registration + 6-digit OTP verify/resend, Mobile Google OAuth PKCE (`POST /auth/google/mobile-exchange`, `mouzamappro://`), Forgot/Verify/Reset Password, Single-session `SESSION_REVOKED` handling | `app/(auth)/*`, `services/api/auth.api.ts`, `validations/auth.validation.ts` | `app-foundation` |
| `subscriptions-offline` | Pro plans catalog (`GET /plans`), bKash/Nagad/Rocket payment numbers & manual TrxID checkout (`POST /subscriptions/manual-checkout`), Active/Pending status & validity stacking display, Ed25519 Signed Offline Pro Lease verification, Reboot-resilient clock-tamper guard (`elapsedRealtime`), Pro Access Gate & Offline Pro settings | `app/(shell)/pricing`, `services/api/plan.api.ts`, `subscriber.api.ts`, `backend: pro-crypto.ts` | `auth-session` |
| `profile-settings` | Profile view & edit (`PATCH /auth/me`), Cloudinary avatar upload (`PATCH /users/profile-image`), Change Password, Light/Dark/System theme toggle, Offline sync & lease diagnostics card, Safe Logout Guard | `app/(shell)/(private)/profile`, `services/api/user.api.ts` | `auth-session`, `subscriptions-offline` |
| `broadcasts-inbox` | Active notification feed (`GET /broadcasts/active`) with Room offline cache, foreground in-app banner/toast + bell unread badge, dismiss tracking, and `WorkManager` periodic (2–6h) local Android system notifications (zero Firebase; clean plugin point for optional future FCM) | `services/api/broadcast.api.ts`, navbar notification bell inbox | `auth-session` |
| `surveyors-directory` | Public surveyor search & filter by district/upazila/service (Room offline-cached), Public surveyor detail profile, Client reviews submission (`POST /reviews`), Join-as-Surveyor & Verification application + Certificate upload (`POST /surveyor/certificate/upload`), Surveyor Services pricing manager (`/surveyor/services`) | `app/(shell)/surveyors/*`, `app/(shell)/join-as-surveyor`, `services/api/surveyor.api.ts`, `district.api.ts`, `service.api.ts`, `review.api.ts` | `auth-session` |
| `calculations-cloud` | Saved calculations list (Room single source of truth + Cloud sync), Direct calculation sharing (`share/lookup`, `GET/POST/DELETE /:id/shares`), Shared-With-Me list, Measurement stats (`/calculations/stats/me`, `increment-plot`), Offline Calculation Mutation Queue & WorkManager sync (`POST /calculations/offline-recovery`) | `app/(shell)/(private)/calculations`, `services/api/calculation.api.ts` | `auth-session`, `subscriptions-offline` |

### Wave 2 — Fast Utility & Sheet Tools (Vertical Slices)

| Module id | Responsibility | Web Parity Reference | Depends on |
|---|---|---|---|
| `tool-unit-converter` | All-in-one land unit converter, Pair converter, Quick presets, Khatian share-to-land calculator, Surveyor chain/Gunter calculator, Cheatsheet guide, Shareable Bengali text report (pure Kotlin `engine/` + unit tests) | `src/features/unit-converter/*` (`unitConverter.test.ts`) | `app-foundation` |
| `tool-inheritance` | Muslim Faraez, Hindu inheritance, Anna-Gonda-Kora-Kranti share calculator, Custom shareholder split, Rules guide, Formatted Bengali report (pure Kotlin `engine/` + unit tests) | `src/features/inheritance/*` (`inheritanceCalculation.test.ts`) | `app-foundation` |
| `tool-bontok` | Bontok (বন্টক) multi-page A4 tabular land-distribution sheet editor, dynamic columns/rows, mouza metadata, pagination engine, JSON backup/restore, Native `PdfDocument` + `PrintManager` A4 PDF/print export | `src/features/bontok/*` (`bontokPagination.test.ts`) | `app-foundation`, `subscriptions-offline` |
| `tool-demarcation-sheet` | Interactive A4 Demarcation Sheet studio from saved calculations: plot vector layer, draggable/scalable interactive labels, north arrow, surveyor stamp, mouza info, Native A4 PDF/print export | `src/features/demarcation-sheet/*` | `calculations-cloud`, `profile-settings` |

### Wave 3 — Native High-Performance Canvas & Geo Tools

| Module id | Responsibility | Web Parity Reference | Depends on |
|---|---|---|---|
| `tool-land-measurement` | Core Mouza Map Measurement Studio: Native `PdfRenderer` multi-page PDF picker + high-res tiled bitmap viewport, 60/120fps Compose Canvas pan/zoom/crosshair, auto-scale & calibration dialog, polygon plot area (Shotok/Katha/SqLink/SqFt), manual/auto plot division, draft recovery, offline/cloud save & shared calculation viewer | `src/features/land-measurement/*` | `calculations-cloud` |
| `tool-sarjomin-maap` | Field (সরেজমিন) Measurement Studio: Irregular/preset/circle/offset survey calculators, interactive Compose vector diagram, inline edge/diagonal bar, auto & manual parcel/shareholder splitting, area breakdown, Demarcation print report | `src/features/sarjomin-maap/*` | `calculations-cloud` |
| `tool-tracer` | High-precision Map Tracer Studio: PDF/image underlay, snapping & routing kernel, layer inspector, floating dock, native A4 print & image/PDF export | `src/features/tracer/*` (`tracer-kernel.test.ts`) | `app-foundation`, `subscriptions-offline` |
| `tool-pantagraph` | Pantagraph scale conversion & print studio: dual-viewport/crop, image enhancement, scale math, A4 portrait/landscape native print & export | `src/features/pantagraph/*` | `app-foundation`, `subscriptions-offline` |
| `tool-map-joint` | Multi-sheet Map Joint studio: align/rotate/blend adjacent mouza sheets, sheet eraser with undo/redo history, fine-tune bar, A4 print & merged export | `src/features/map-joint/*` | `app-foundation`, `subscriptions-offline` |
| `tool-mouza-geo` | Mouza Geo-referencing Studio: Dual source-map + free **MapLibre Android Native** world-map (OSM/satellite XYZ) control point pinning (loupe magnifier, GPS location & fine-tune bar), affine/projective geo-math, opacity overlay, GeoTIFF/KMZ/KML export | `src/features/mouza-geo/*` | `app-foundation`, `subscriptions-offline` |
| `tool-kmz-viewer` | Offline-capable KMZ/KML archive parser & viewer: zip extraction, KML geometry/overlay rendering on free **MapLibre Android Native** canvas, layer visibility & opacity sheet, inspector card | `src/features/kmz-viewer/*` (`kmzUtils.test.ts`) | `app-foundation`, `subscriptions-offline` |

---

## Dependency Graph & Build Order (Acyclic)

```mermaid
flowchart TD
    foundation["app-foundation"]
    auth["auth-session"]
    subs["subscriptions-offline"]
    profile["profile-settings"]
    broadcast["broadcasts-inbox"]
    surveyors["surveyors-directory"]
    calcs["calculations-cloud"]

    unit["tool-unit-converter"]
    inherit["tool-inheritance"]
    bontok["tool-bontok"]
    demarc["tool-demarcation-sheet"]

    land["tool-land-measurement"]
    sarjomin["tool-sarjomin-maap"]
    tracer["tool-tracer"]
    panta["tool-pantagraph"]
    joint["tool-map-joint"]
    geo["tool-mouza-geo"]
    kmz["tool-kmz-viewer"]

    foundation --> auth
    foundation --> unit
    foundation --> inherit

    auth --> subs
    auth --> broadcast
    auth --> surveyors

    auth --> profile
    subs --> profile

    auth --> calcs
    subs --> calcs

    subs --> bontok
    calcs --> demarc
    profile --> demarc

    calcs --> land
    calcs --> sarjomin

    subs --> tracer
    subs --> panta
    subs --> joint
    subs --> geo
    subs --> kmz
```

**Recommended Build Order:**
1. **Wave 0:** `app-foundation`
2. **Wave 1:** `auth-session` → `subscriptions-offline` → `profile-settings`, `broadcasts-inbox`, `surveyors-directory`, `calculations-cloud`
3. **Wave 2:** `tool-unit-converter` → `tool-inheritance` → `tool-bontok` → `tool-demarcation-sheet`
4. **Wave 3:** `tool-land-measurement` → `tool-sarjomin-maap` → `tool-tracer` → `tool-pantagraph` → `tool-map-joint` → `tool-mouza-geo` → `tool-kmz-viewer`

---

## Per-Module Execution Protocol

Before writing implementation code for **any** module ID above:
1. Create `docs/specs/SPEC-<module-id>.md` scoped to that module's objective, contracts, edge cases, and acceptance criteria.
2. Break the spec into thin vertical slices (`Engine + Unit Tests → Data/Room/API → ViewModel → Compose UI`).
3. Implement and verify (`./gradlew testDebugUnitTest`, `./gradlew lintDebug`, and device/emulator verification) before moving to the next module.
