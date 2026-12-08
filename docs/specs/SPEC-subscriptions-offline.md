# SPEC: `subscriptions-offline` (Wave 1)

- **Module ID:** `subscriptions-offline`
- **Wave:** 1 — Core Platform & Offline-First Backbone
- **Depends on:** `app-foundation`, `auth-session`
- **Target Modules:** `:core:offline`, `:feature:subscription`, `:app`
- **Backend Parity:**
  - `new/backend/src/modules/plan/` (`plan.routes.ts`, `plan.service.ts`)
  - `new/backend/src/modules/subscription/` (`subscription.routes.ts`, `subscription.validation.ts`, `subscription.service.ts`, `pro-crypto.ts`)
- **Web Parity:** `new/web/src/app/(shell)/pricing/*`

---

## 1. Objective & Scope

Provide full **Pro Subscription Management, Manual bKash/Nagad/Rocket Checkout, and Offline-Resilient Pro Access Verification** for Mouza Map Pro Android (`bn-BD` only, no Admin endpoints):

1. **Plans Catalog & Room Cache:** Fetch active subscription plans (`GET /plans`) and cache them in existing `CachedPlanEntity` / `CachedPlanDao` (`:core:database`) for offline browsing.
2. **Payment Numbers & Manual Checkout:** Fetch active bKash/Nagad/Rocket numbers and instructions (`GET /subscriptions/payment-numbers`), validate sender phone + TrxID locally, and submit manual checkout requests (`POST /subscriptions/manual-checkout`).
3. **Subscription Status & Validity Stacking:** Fetch current `activeSubscription`, `pendingSubscription`, `isSubscribed`, and `signedOfflineLease` (`GET /subscriptions/my-subscription`) and display active validity, pending approval status, and stacked end-date clarity.
4. **Ed25519 Signed Offline Pro Lease + Clock-Tamper Guard:** Verify 72-hour Ed25519 leases offline byte-for-byte with `pro-crypto.ts` using Google Tink `Ed25519Verify`, guarded by a reboot-resilient monotonic clock anchor (`SystemClock.elapsedRealtime()`).
5. **Pro Access Gate & Live `MainUiState.isPro`:** Combine online active session state (`isSubscribed`) and offline verified lease status (`ProAccessStatus.Valid`) into a reactive `ProAccessState` consumed by `MainViewModel` and downstream Pro features (`tool-bontok`, `calculations-cloud`, Wave 3 tools).

---

## 2. Exact Backend API Contract (`/api/v1`)

All endpoints use `:core:network`'s `safeApiCall<T>` / `ApiEnvelope<T>` error mapping (`AppResult<T>`). **Admin endpoints are excluded.**

### 2.1 Plans (`/api/v1/plans`)

1. **`GET /plans?isActive=true&sortBy=sortOrder`** (`AuthMode.NONE` / `OPTIONAL`)
   - **Response:** `ApiEnvelope<List<PlanDto>>`
   - **`PlanDto` fields:**
     - `id: String`
     - `name: String`
     - `code: String` (maps to `CachedPlanEntity.slug`)
     - `description: String?`
     - `price: Int` (BDT)
     - `originalPrice: Int?`
     - `discountBadge: String?`
     - `durationDays: Int` (e.g., `30`, `180`, `365`; lifetime uses `0` or high sentinel if applicable)
     - `billingCycle: String` (`"MONTHLY" | "SIX_MONTHS" | "YEARLY" | "LIFETIME" | "CUSTOM"`)
     - `isPopular: Boolean`
     - `isActive: Boolean`
     - `sortOrder: Int`
     - `tools: List<String>`
     - `features: List<String>`
2. **`GET /plans/:id`**
   - **Response:** `ApiEnvelope<PlanDto>`
3. **`GET /plans/settings/auto-pro`**
   - **Response:** `ApiEnvelope<AutoProSettingDto>` (`enabled: Boolean` / public flag as returned by backend).

### 2.2 Subscriptions (`/api/v1/subscriptions`)

1. **`GET /subscriptions/payment-numbers`** (`AuthMode.NONE` / `OPTIONAL`)
   - **Response:** `ApiEnvelope<PaymentNumbersDto>`:
     - `bkashNumber: String`
     - `nagadNumber: String`
     - `rocketNumber: String`
     - `instructions: String`
2. **`POST /subscriptions/manual-checkout`** (`AuthMode.REQUIRED`)
   - **Request Body (`ManualCheckoutRequestDto`):**
     ```json
     {
       "planId": "string (non-empty)",
       "paymentMethod": "BKASH | NAGAD | ROCKET | BANK | MANUAL",
       "senderPhone": "string (min 6 chars)",
       "transactionId": "string (min 4 chars)"
     }
     ```
   - **Response:** `ApiEnvelope<SubscriptionDto>` (`id`, `userId`, `planId`, `status` (`"PENDING"`), `startDate`, `endDate?`, `paymentMethod`, `transactionId`, `senderPhone`, `amountPaid`, `adminNote?`, `createdAt`, `plan: PlanDto?`).
3. **`GET /subscriptions/my-subscription`** (`AuthMode.REQUIRED`)
   - **Response:** `ApiEnvelope<MySubscriptionResponseDto>`:
     - `activeSubscription: SubscriptionDto?`
     - `pendingSubscription: SubscriptionDto?`
     - `isSubscribed: Boolean`
     - `signedOfflineLease: SignedOfflineLeaseDto?`
       - `payload: ProOfflineLeasePayload`
       - `signature: String` (128-char hex Ed25519 signature)

---

## 3. Ed25519 Signed Offline Pro Lease & Clock-Tamper Contract

Matches `new/backend/src/modules/subscription/pro-crypto.ts` and `subscription.service.ts` **byte-for-byte**.

### 3.1 Canonical Lease Format & Signature Verification

- **Active Key ID:** `ACTIVE_LEASE_KEY_ID = "mmp-ed25519-2026-02"`
- **`ProOfflineLeasePayload`:**
  ```kotlin
  @Serializable
  data class ProOfflineLeasePayload(
      val version: Int = 1,
      val leaseId: String,
      val userId: String,
      val subscriptionId: String,
      val issuedAt: Long,
      val subscriptionEndDate: Long,
      val leaseExpiresAt: Long,
      val keyId: String,
  )
  ```
- **Canonical String (UTF-8):**
  ```text
  MMP_OFFLINE_LEASE_V1|${version}|${leaseId}|${userId}|${subscriptionId}|${issuedAt}|${subscriptionEndDate}|${leaseExpiresAt}|${keyId}
  ```
- **Key Binding:** `BuildConfig.PRO_OFFLINE_PUB_KEY` (already exposed in `:app/build.gradle.kts`) is provided via `@ProOfflinePublicKey` qualifier in `AppNetworkConfigModule` to `:core:offline`.
- **Verification (`Ed25519LeaseVerifier` in `:core:offline`):**
  - Checks `payload.version == 1`, `payload.keyId == ACTIVE_LEASE_KEY_ID`.
  - Decodes 64-hex-char public key (32 raw bytes) and 128-hex-char signature (64 raw bytes). Malformed/blank keys or signatures fail closed (`false`), never throwing uncaught exceptions.
  - Verifies signature over `canonicalString.toByteArray(Charsets.UTF_8)` using Google Tink `Ed25519Verify(publicKeyBytes).verify(signatureBytes, canonicalBytes)`.

### 3.2 Reboot-Resilient Clock-Tamper Guard

- **Constants:**
  - `CLOCK_TOLERANCE_MS = 15 * 60 * 1000L` (15 minutes for cellular NTP drift).
- **`SystemClockProvider` (in `:core:offline`):**
  ```kotlin
  interface SystemClockProvider {
      fun wallTimeMs(): Long
      fun elapsedRealtimeMs(): Long
  }
  ```
  Backed by `System.currentTimeMillis()` and `android.os.SystemClock.elapsedRealtime()` in production, injectable with fakes in JVM unit tests.
- **`ClockAnchor` (persisted encrypted inside `SessionData`):**
  ```kotlin
  @Serializable
  data class ClockAnchor(
      val leaseId: String,
      val deviceWallAtIssue: Long,
      val bootSessionUptimeStart: Long,
      val bootSessionEffectiveNow: Long,
      val lastUptime: Long,
      val lastEffectiveNow: Long,
  )
  ```
- **Evaluation Rules (`OfflineLeaseEvaluator`):**
  1. If `signedLease == null` -> `ProAccessStatus.NoLease`.
  2. If `currentUserId.isNullOrBlank() || lease.payload.userId != currentUserId` -> `ProAccessStatus.InvalidSignature` (lease must belong to signed-in user).
  3. If `!ed25519Verifier.verify(lease)` -> `ProAccessStatus.InvalidSignature`.
  4. Anchor lookup:
     - If no anchor or `anchor.leaseId != lease.payload.leaseId`, initialize anchor with `effectiveNow = maxOf(wallMs, lease.payload.issuedAt)`.
     - **Reboot Detection:** If `uptimeMs + CLOCK_TOLERANCE_MS < anchor.lastUptime`, a device reboot occurred (normal Android behavior). Re-anchor the new boot session starting from `bootSessionEffectiveNow = maxOf(anchor.lastEffectiveNow, wallMs)` and `bootSessionUptimeStart = uptimeMs`.
     - **Monotonic Time & Tamper Detection:**
       - If `wallMs + CLOCK_TOLERANCE_MS < lease.payload.issuedAt` -> return `ProAccessStatus.ClockTampered`.
       - If `wallMs + CLOCK_TOLERANCE_MS < anchor.lastEffectiveNow` -> return `ProAccessStatus.ClockTampered`.
       - Advance `effectiveNow = maxOf(anchor.lastEffectiveNow, anchor.bootSessionEffectiveNow + maxOf(0L, uptimeMs - anchor.bootSessionUptimeStart), wallMs)`.
  5. **Expiry Checks against `effectiveNow`:**
     - If `effectiveNow >= lease.payload.subscriptionEndDate` -> `ProAccessStatus.OnlineRevalidationRequired` (or `OfflineExpired` when online sub also ended).
     - If `effectiveNow >= lease.payload.leaseExpiresAt` -> `ProAccessStatus.OfflineExpired(leaseExpiresAt = lease.payload.leaseExpiresAt)`.
  6. Otherwise -> `ProAccessStatus.Valid(lease = lease, remainingMs = lease.payload.leaseExpiresAt - effectiveNow)`.

- **Statuses Sealed Hierarchy (`ProAccessStatus`):**
  - `data class Valid(val lease: SignedOfflineLease, val remainingMs: Long) : ProAccessStatus`
  - `data class OfflineExpired(val leaseExpiresAt: Long) : ProAccessStatus`
  - `data object ClockTampered : ProAccessStatus`
  - `data object OnlineRevalidationRequired : ProAccessStatus`
  - `data object InvalidSignature : ProAccessStatus`
  - `data object NoLease : ProAccessStatus`

---

## 4. Local Cache & Encrypted Session Rules

1. **Reuse `:core:database` `CachedPlanEntity` / `CachedPlanDao` (NO Room schema version bump):**
   - Map `PlanDto.code` -> `CachedPlanEntity.slug`, `PlanDto.price` -> `priceBdt`.
   - Store structured plan metadata (`originalPrice`, `discountBadge`, `billingCycle`, `sortOrder`, `tools`, `features`) as serialized JSON inside `CachedPlanEntity.featuresJson` (and when decoding, fall back gracefully if an older row has a bare `List<String>`).
2. **Extend `:core:offline` `SessionData` & `SessionStore` backwards-compatibly:**
   - Keep existing fields untouched and add nullable defaults (`signedOfflineLeaseJson: String? = null`, `clockAnchorJson: String? = null`) so older Tink-encrypted payloads deserialize without migration failure.
   - Add helper methods on `SessionStore`:
     - `suspend fun saveOfflineLease(leaseJson: String, anchorJson: String)` (also updates existing `offlineLeaseToken` / `offlineLeaseExpiresAtEpochMs` or mirrors expiry cleanly, preserving auth tokens)
     - `suspend fun updateClockAnchor(anchorJson: String)`
     - `suspend fun clearOfflineLease()`
   - Update `clearAuthSession()` to clear `signedOfflineLeaseJson` and `clockAnchorJson` as well.

---

## 5. Module Structure & Vertical Slices

### Slice 2.1 — Data, Ed25519 Crypto Engine, Clock-Tamper Guard & Live `isPro` Wiring

1. **`:core:offline` additions:**
   - `ProOfflinePublicKey` qualifier + `SystemClockProvider` (+ Android default binding in `OfflineModule`).
   - `SignedOfflineLease`, `ProOfflineLeasePayload`, `ClockAnchor`, `ProAccessStatus`.
   - `Ed25519LeaseVerifier` (canonical serialization + Tink `Ed25519Verify`).
   - `OfflineLeaseEvaluator` (reboot-resilient anchor advancement & tamper/expiry status evaluation).
   - `SessionData` & `SessionStore` backwards-compatible lease/anchor persistence helpers.
   - Unit tests: `Ed25519LeaseVerifierTest` (valid Tink-signed Ed25519 keypair + tampered field + wrong `keyId` + malformed hex) and `OfflineLeaseEvaluatorTest` (valid 72h lease, reboot reset of `elapsedRealtime`, backward wall-clock tamper, 72h lease expiry, subscription end clamp, wrong `userId`).
2. **`:feature:subscription` module scaffold (`settings.gradle.kts`, `feature/subscription/build.gradle.kts`, `:app/build.gradle.kts` dependency):**
   - `SubscriptionModels.kt` (Domain models: `SubscriptionPlan`, `BillingCycle`, `PaymentNumbers`, `PaymentMethod`, `UserSubscription`, `SubscriptionStatus`, `MySubscriptionState`, `ProAccessState`, plus `SubscriptionDtos.kt`).
   - `SubscriptionRemoteDataSource.kt` (`GET /plans`, `GET /subscriptions/payment-numbers`, `POST /subscriptions/manual-checkout`, `GET /subscriptions/my-subscription`).
   - `SubscriptionRepository.kt` & `SubscriptionRepositoryImpl.kt`:
     - `observePlans()`, `refreshPlans()` (Room cache + network SWR).
     - `getPaymentNumbers()` (with Bengali fallback constants matching web `DEFAULT_PAYMENT_NUMBERS` if offline/unavailable? Wait: prefer live API, surface network error or optional last-known fallback clearly labeled).
     - `submitManualCheckout(planId, method, senderPhone, transactionId)`.
     - `refreshMySubscription()` (syncs `SessionData.isSubscribed`, `subscriptionEndDate`, and verifies/stores newly issued `signedOfflineLease` + initial `ClockAnchor`; clears stale lease if `activeSubscription == null`).
     - `evaluateOfflineProAccess(forceTouchAnchor: Boolean)` -> `ProAccessState` (`isPro`, `status: ProAccessStatus`, `remainingOfflineHours`).
   - `SubscriptionModule.kt` (Hilt bindings).
   - `AppNetworkConfigModule.kt`: `@ProOfflinePublicKey` binding from `BuildConfig.PRO_OFFLINE_PUB_KEY`.
   - `MainViewModel.kt`: Replace `session.isSubscribed`-only check with combined online/verified-offline `ProAccessState`, trigger silent `refreshMySubscription()` on authenticated app start / online reconnect without blocking UI.
   - Unit tests: `SubscriptionRepositoryImplTest` (plans Room caching + fallback, manual checkout request mapping, `refreshMySubscription` lease verification & `SessionStore` update, `clear` when unsubscribed).

### Slice 2.2 — Bengali Pricing, Manual Checkout & Pro Access Gate UI

1. `PricingViewModel.kt` + `PricingScreen.kt`:
   - Active Subscription Banner (with validity end date & remaining offline lease hours badge) + Pending Approval Banner (`pendingSubscription`).
   - Multi-Accent plan tier cards (`blueprint`, `highlight`, `plum` accents matching web `TIER_STYLES`, compact spacing, Bengali digits/labels).
   - Free vs Pro Comparison summary & transparent manual approval policy card.
2. `ManualCheckoutSheet.kt` (`ModalBottomSheet`):
   - Payment method selector (`BKASH`, `NAGAD`, `ROCKET`), merchant number copy-to-clipboard pill, instructions card, sender phone + TrxID validation & submit, pending confirmation state.
3. `OfflineLeaseStatusCard.kt` & `ProGateDialog.kt`:
   - Reusable Pro upgrade / revalidation dialog (distinguishes `NoLease`, `OfflineExpired`, `ClockTampered` with clear Bengali guidance and CTA to Pricing or Refresh).
4. Navigation integration in `AppTabRoute`, `MmpAppShell`, `HomeTabContent`, and `ProfileTabContent`.

---

## 6. Verification & Acceptance Criteria

- **Slice 2.1 Verification Command:**
  ```powershell
  $env:JAVA_HOME="C:\Users\golap\.jdks\jbr-21.0.11"
  .\gradlew.bat :core:offline:testDebugUnitTest :feature:subscription:testDebugUnitTest :app:testDebugUnitTest :feature:subscription:lintDebug :app:lintDebug :app:assembleDebug
  ```
- **Must Hold:**
  1. `serializeCanonicalLease` output matches `pro-crypto.ts` byte-for-byte.
  2. Real Ed25519 signature generated by Tink `Ed25519Sign` verifies cleanly via `Ed25519LeaseVerifier`, and tampering with any payload field fails verification.
  3. Simulated device reboot (`elapsedRealtime` dropping from e.g. `10_000_000L` to `5_000L` with monotonic wall time) remains `ProAccessStatus.Valid` (zero false tamper positives).
  4. Simulated wall-clock rollback beyond `15 min` triggers `ProAccessStatus.ClockTampered`.
  5. `MainUiState.isPro` stays `false` when `ClockTampered` or `InvalidSignature`, and `true` when `isSubscribed` (online) or verified `ProAccessStatus.Valid` (offline).
  6. All text in app/feature resources or UI helpers is 100% Bengali (`bn-BD`), zero hardcoded hex colors or admin endpoints.
