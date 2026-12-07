# API, Security & Offline Contract (`app` ↔ `new/backend`)

All routes below are verified directly against [new/backend/src/routes/index.ts](../../new/backend/src/routes/index.ts) and the corresponding `*.routes.ts` / `*.validation.ts` files. **Admin endpoints are explicitly excluded** from the Android app.

---

## 1. Base Response Envelope & Error Mapping

### Success Response
```json
{
  "success": true,
  "statusCode": 200,
  "message": "Operation completed successfully.",
  "data": {},
  "meta": { "page": 1, "limit": 10, "total": 42, "totalPages": 5 }
}
```

### Error Response
```json
{
  "success": false,
  "statusCode": 401,
  "message": "Your session has been revoked. Please log in again.",
  "error": {
    "code": "SESSION_REVOKED",
    "details": []
  }
}
```

### Standard `AppError` Mapping (in `core:network` / `core:common`)

| Backend Error Code / HTTP Status | App Behavior | Bengali User Message |
|---|---|---|
| `SESSION_REVOKED` (401) | Clear local tokens & session immediately; navigate to Login | `অন্য ডিভাইসে লগইন হওয়ায় বা নিরাপত্তার কারণে আপনার সেশন বন্ধ হয়েছে। অনুগ্রহ করে আবার লগইন করুন।` |
| `SUBSCRIPTION_INACTIVE` (403) | Open Pro upgrade / manual checkout prompt | `এই ফিচারটি ব্যবহার করতে সক্রিয় PRO সাবস্ক্রিপশন প্রয়োজন।` |
| `RATE_LIMIT_EXCEEDED` (429) | Disable immediate retry; show wait message | `অনেকবার চেষ্টা করা হয়েছে। অনুগ্রহ করে কিছুক্ষণ পর আবার চেষ্টা করুন।` |
| `VALIDATION_ERROR` (422) | Map field `details` to `MmpTextField` errors | `প্রদত্ত তথ্যগুলো যাচাই করুন।` |
| Network / Timeout (`IOException`) | Fallback to Room cache / queue offline mutation | `ইন্টারনেট সংযোগ নেই। অফলাইন মোডে কাজ সংরক্ষণ করা হয়েছে।` |

---

## 2. Non-Admin REST Endpoint Contract (`/api/v1`)

### Health & App Version
- `GET /health/ready` — Server & DB readiness check.
- `GET /api/v1/app-config/version` — Launch version check (`minVersion`, `latestVersion`, `forceUpdate`, `downloadUrl`, `releaseNotes`).

### Auth & Session (`/api/v1/auth`)
- `POST /auth/register` — `{ name, email, password }` (triggers 6-digit Redis OTP email).
- `POST /auth/verify-email` — `{ email, otp }`.
- `POST /auth/resend-otp` — `{ email }`.
- `POST /auth/login` — `{ email, password, deviceId?, deviceName?, deviceModel? }` (always send Android device metadata for device-lock enforcement).
- `POST /auth/refresh-token` — `{ refreshToken }` (mobile sends refresh token in body; returns rotated `{ accessToken, refreshToken }`).
- `POST /auth/logout` — Revokes active session server-side (run Safe Logout Guard locally first).
- `GET /auth/me` — Current authenticated user profile.
- `PATCH /auth/me` — `{ name?, phone?, whatsappNumber?, district?, upazila?, imageUrl? }` (`phone` / `whatsappNumber` match `^(?:\+?88)?01[3-9]\d{8}$`).
- `POST /auth/change-password` — `{ oldPassword?, newPassword, confirmPassword }`.
- `POST /auth/forgot-password` — `{ email }`.
- `POST /auth/verify-reset-otp` — `{ email, otp }`.
- `POST /auth/resend-reset-otp` — `{ email }`.
- `POST /auth/reset-password` — `{ email, otp, password, confirmPassword? }`.
- `GET /auth/google` — Starts mobile Google OAuth PKCE flow in Chrome Custom Tabs, redirecting back to `mouzamappro://...`.
- `POST /auth/google/mobile-exchange` — `{ code (UUID), codeVerifier (32..256 chars) }`.

### User Media (`/api/v1/users`)
- `PATCH /users/profile-image` — Multipart upload (`field = "image"`) to Cloudinary; updates user `imageUrl`.

### Plans & Subscriptions (`/api/v1/plans`, `/api/v1/subscriptions`)
- `GET /plans` — Active subscription plans catalog (Room-cached for offline viewing).
- `GET /plans/:id` — Plan details.
- `GET /plans/settings/auto-pro` — Public auto-pro registration setting.
- `GET /subscriptions/payment-numbers` — Active bKash / Nagad / Rocket numbers & payment instructions.
- `POST /subscriptions/manual-checkout` — `{ planId, paymentMethod: "BKASH"|"NAGAD"|"ROCKET"|"BANK"|"MANUAL", senderPhone, transactionId }`.
- `GET /subscriptions/my-subscription` — Returns `{ activeSubscription, pendingSubscription, isSubscribed, signedOfflineLease }`.

### Broadcasts (`/api/v1/broadcasts`) — Option A (Locked)
- `GET /broadcasts/active` (`optionalAuth`) — Active user/role-targeted announcements (cached in Room; tracks seen/dismissed IDs locally).
- **Foreground behavior:** Refreshed on app launch/resume; unseen broadcasts trigger an instant in-app banner/toast ("টুশ করে") and increment the notification bell unread badge.
- **Background behavior:** `WorkManager` periodic worker (every 2–6 hours, `NetworkType.CONNECTED`) fetches `/broadcasts/active` and posts native Android system notifications for any newly seen active broadcast, requiring zero Firebase/FCM setup.

### Catalog (`/api/v1/districts`, `/api/v1/services`)
- `GET /districts` — Bangladesh divisions, districts & upazilas metadata (cached in Room).
- `GET /services` & `GET /services/:id` — Surveying service categories (cached in Room).

### Surveyors & Reviews (`/api/v1/surveyors`, `/api/v1/surveyor`, `/api/v1/reviews`)
- `GET /surveyors` — Paginated & filtered public surveyor directory (cached in Room for offline lookup).
- `GET /surveyors/:slug` — Public surveyor profile, services, service areas & approved reviews.
- `POST /surveyor/profile` (`USER`) — Apply to become a surveyor (`headline`, `bio?`, `experienceYears`, `certificateUrl?`, `serviceAreas`, `services`).
- `GET /surveyor/profile` & `PATCH /surveyor/profile` (`SURVEYOR`) — View & update surveyor profile.
- `POST /surveyor/certificate/upload` — Multipart upload (`field = "certificate"`).
- `DELETE /surveyor/certificate/delete` — `{ publicId }`.
- `GET/POST/PATCH/DELETE /surveyor/services` (`SURVEYOR`) — Manage offered services & starting prices.
- `GET /reviews/testimonials` — Public featured testimonials.
- `POST /reviews` (`USER`, `SURVEYOR`) — `{ surveyorProfileId, serviceName?, rating (1..5), comment }`.

### Calculations & Offline Recovery (`/api/v1/calculations`)
- `GET /calculations` — Query: `page`, `limit`, `searchTerm?`, `sortBy`.
- `GET /calculations/:id` — Single calculation with plots.
- `POST /calculations` (`auth + requirePro`) — `{ clientMutationId?, name, mapName?, scaleType, scalePxPerUnit?, imageWidth?, imageHeight?, plots[] }`.
- `PATCH /calculations/:id` (`auth + requirePro`) — Partial update.
- `DELETE /calculations/:id` — Delete calculation.
- `POST /calculations/offline-recovery` (`auth`, verifies Ed25519 lease even if user reconnects after offline work):
  ```json
  {
    "clientMutationId": "uuid-v4",
    "clientCreatedAt": 1765000000000,
    "leasePayload": { "version": 1, "leaseId": "...", "userId": "...", "subscriptionId": "...", "issuedAt": 0, "subscriptionEndDate": 0, "leaseExpiresAt": 0, "keyId": "mmp-ed25519-2026-02" },
    "leaseSignature": "hex-128-chars",
    "calculationData": { "name": "...", "plots": [...] }
  }
  ```
- `GET /calculations/stats/me` & `POST /calculations/stats/increment-plot` — User measurement statistics.
- `GET /calculations/share/lookup` (`searchTerm` / `q` / `identifier`), `GET /calculations/shared-with-me`, `GET/POST/DELETE /calculations/:id/shares` — Direct calculation sharing.

---

## 3. Auth, Tink DataStore & Single-Flight Refresh

1. **Storage:** Access token, refresh token, cached user identity, signed offline lease JSON, and monotonic clock anchor live inside **Jetpack DataStore** encrypted via **Google Tink Android Keystore AEAD** (`AesGcmKeyTemplates.AES256_GCM` + `AndroidKeysetManager`).
2. **Header Injection:** Every request with `AuthMode.REQUIRED` or `AuthMode.OPTIONAL` attaches `Authorization: Bearer <accessToken>` (backend checks `cookies?.accessToken ?? Authorization: Bearer`).
3. **Single-Flight 401 Refresh:** Ktor `Auth` / interceptor acquires a `kotlinx.coroutines.sync.Mutex`. Concurrent `401` responses wait on the first refresh call to `POST /api/v1/auth/refresh-token`. If refresh returns `SESSION_REVOKED` or fails with `401`, tokens are cleared and a global `SessionExpired` effect fires.

---

## 4. Ed25519 Signed Offline Pro Lease Contract

Matches [new/backend/src/modules/subscription/pro-crypto.ts](../../new/backend/src/modules/subscription/pro-crypto.ts) and [new/backend/src/modules/subscription/subscription.service.ts](../../new/backend/src/modules/subscription/subscription.service.ts) byte-for-byte:

- **Active Key ID:** `ACTIVE_LEASE_KEY_ID = "mmp-ed25519-2026-02"`
- **Canonical String (UTF-8):**
  ```text
  MMP_OFFLINE_LEASE_V1|{version}|{leaseId}|{userId}|{subscriptionId}|{issuedAt}|{subscriptionEndDate}|{leaseExpiresAt}|{keyId}
  ```
- **Signature Verification:** Verified offline using Google Tink `Ed25519Verify` with the 32-byte (64-hex-char) Ed25519 public key configured via `BuildConfig.PRO_OFFLINE_PUB_KEY`.
- **Lease Window:** Server issues 72-hour rolling leases clamped to `subscriptionEndDate`. App silently refreshes the lease whenever `/subscriptions/my-subscription` is fetched online.
- **Reboot-Resilient Clock-Tamper Guard:**
  - `CLOCK_TOLERANCE_MS = 15 * 60 * 1000L` (15 minutes for cellular NTP drift).
  - Anchor stores `deviceWallAtIssue`, `bootSessionUptimeStart` (`SystemClock.elapsedRealtime()`), `bootSessionEffectiveNow`, `lastUptime`, `lastEffectiveNow`.
  - If `currentUptime + CLOCK_TOLERANCE_MS < anchor.lastUptime`, a **device reboot** occurred (normal behavior) — start a new boot session anchored at `anchor.lastEffectiveNow`.
  - If wall clock rolls back behind `issuedAt` or behind `lastEffectiveNow - CLOCK_TOLERANCE_MS`, return `ProAccessStatus.ClockTampered` and require online revalidation.
  - Possible statuses: `Valid`, `OfflineExpired`, `ClockTampered`, `OnlineRevalidationRequired`, `InvalidSignature`, `NoLease`.

---

## 5. Room Database & WorkManager Sync State Machine

### Core Room Entities (`:core:database`)
1. `CalculationEntity` + `PlotEntity` — Local single source of truth with `syncStatus` (`SYNCED`, `PENDING_CREATE`, `PENDING_UPDATE`, `PENDING_DELETE`, `FAILED_NEEDS_RECOVERY`), `clientMutationId`, `clientPayloadHash` (SHA-256), `serverId`, `updatedAt`.
2. `PendingMutationEntity` — Ordered FIFO offline mutation queue (captures snapshot + optional `SignedOfflineLease` at creation time so offline Pro work remains recoverable even if the lease later expires before connectivity returns).
3. `CachedSurveyorEntity`, `CachedDistrictEntity`, `CachedServiceEntity`, `CachedPlanEntity`, `CachedBroadcastEntity` — Stale-while-revalidate offline read caches.
4. `LocalToolDraftEntity` — Auto-saved work-in-progress state for canvas tools (`land-measurement`, `sarjomin-maap`, `bontok`, `demarcation-sheet`, `tracer`, `pantagraph`, `map-joint`, `mouza-geo`).

### WorkManager Sync Policy
- Triggered on any local write + periodic/connectivity constraint (`Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()`).
- Unique work policy `ExistingWorkPolicy.APPEND_OR_REPLACE` with exponential backoff.
- **Safe Logout Guard:** Logout UI queries `PendingMutationDao.countPending()`; if `> 0`, prompts the user to sync first or explicitly confirm local unsynced data loss.

---

## 6. Optional Future Backwards-Compatible Backend Extensions

**Option A requires zero backend changes** and zero Firebase setup. If sub-second lock-screen push notifications are ever desired in a post-release phase:
- Add optional `POST /api/v1/broadcasts/push/fcm-register` & `DELETE /api/v1/broadcasts/push/fcm-unregister` alongside the existing `/push/subscribe` VAPID Web Push endpoints so [new/web](../../new/web) remains completely unaffected.
