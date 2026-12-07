# Module Spec: `auth-session` (Wave 1)

**Module ID:** `auth-session`  
**Gradle Module:** `:feature:auth` (registered in `settings.gradle.kts`, wired into `:app`)  
**Depends on:** `:core:common`, `:core:designsystem`, `:core:network`, `:core:database`, `:core:offline`  
**Verified Against:** [auth.routes.ts](../../../new/backend/src/modules/auth/auth.routes.ts), [auth.validation.ts](../../../new/backend/src/modules/auth/auth.validation.ts), [auth.controller.ts](../../../new/backend/src/modules/auth/auth.controller.ts)

---

## 1. Boundaries & Non-Goals

- **In Scope:**
  - Credential Login (`email`, `password` + Android `deviceId`, `deviceName`, `deviceModel`).
  - User Registration + 6-digit Email OTP Verification & Resend (`60s` cooldown timer).
  - Forgot Password → 6-digit Reset OTP Verification / Resend → Password Reset.
  - Google OAuth PKCE via Chrome Custom Tabs (`GET /api/v1/auth/google?client=mobile&codeChallenge=...`) + `mouzamappro://auth/google/callback?code=...` deep link + `POST /api/v1/auth/google/mobile-exchange`.
  - Session hydration (`GET /api/v1/auth/me`) & persistence into Tink-encrypted `SessionStore`.
  - Safe Logout Guard: checks `PendingMutationDao.countPending()`; if `> 0`, shows Bengali `MmpConfirmationDialog` offering **"সিঙ্ক করে লগআউট"** or explicit force-discard confirmation before clearing local auth session.
  - Global `SessionEvent.SessionRevoked` redirect back to Login / guest shell with Bengali banner/snackbar.
- **Out of Scope (Later Modules):**
  - Profile editing, avatar upload, password change (`profile-settings`).
  - Subscription plans, checkout, and Ed25519 offline Pro lease UI (`subscriptions-offline`).
  - Admin endpoints or English/i18n toggles.

---

## 2. Verified Backend API Contract (`/api/v1/auth`)

> **Important `:core:network` addition (`SafeApiCall.kt`):** Endpoints like `resend-otp`, `forgot-password`, `verify-reset-otp`, `resend-reset-otp`, `reset-password`, and `logout` return HTTP `200` with `success: true` and `data: null`. Add `suspend inline fun safeApiCallUnit(...) : AppResult<Unit>` in `SafeApiCall.kt` that succeeds whenever `statusCode in 200..299` and `envelope.success == true` (ignoring `envelope.data == null`).

| Flow | Method & Path (relative to `/api/v1/`) | Request Body / Query | Success Response (`ApiEnvelope<...>`) |
|---|---|---|---|
| **Login** | `POST auth/login` | `{ email, password, deviceId, deviceName, deviceModel }` | `AuthSessionResponseDto` (`user`, `accessToken`, `refreshToken`) |
| **Register** | `POST auth/register` | `{ name, email, password }` (`name`: 2..100, `password`: 8..72) | `201` (`RegisterResponseDto` / `Unit`) |
| **Verify Email OTP** | `POST auth/verify-email` | `{ email, otp }` (`otp` matches `^\d{6}$`) | `AuthSessionResponseDto` (`user`, `accessToken`, `refreshToken`) |
| **Resend Email OTP** | `POST auth/resend-otp` | `{ email }` | `Unit` (`data: null`) |
| **Forgot Password** | `POST auth/forgot-password` | `{ email }` | `Unit` (`data: null`) |
| **Verify Reset OTP** | `POST auth/verify-reset-otp` | `{ email, otp }` | `Unit` (`data: null`) |
| **Resend Reset OTP** | `POST auth/resend-reset-otp` | `{ email }` | `Unit` (`data: null`) |
| **Reset Password** | `POST auth/reset-password` | `{ email, otp, password, confirmPassword }` | `Unit` (`data: null`) |
| **Current User** | `GET auth/me` | `Authorization: Bearer <accessToken>` | `MeResponseDto` (`{ user }`) |
| **Google Exchange** | `POST auth/google/mobile-exchange` | Body `{ code, codeVerifier }` + Headers `X-Device-Id`, `X-Device-Name`, `X-Device-Model` | `AuthSessionResponseDto` (`user`, `accessToken`, `refreshToken`) |
| **Logout** | `POST auth/logout` | `{ refreshToken }` + `Authorization: Bearer <accessToken>` | `Unit` (`data: null`) |

### Google OAuth PKCE Contract (Byte-for-Byte Parity with `auth.controller.ts`)
1. Generate `codeVerifier`: 64-character cryptographically random URL-safe / hex string (`32..256` chars required by `mobileGoogleExchangeSchema`).
2. Compute `codeChallenge = sha256HexLowercase(codeVerifier)` — **MUST be lowercase 64-char hex** matching backend `MOBILE_CODE_CHALLENGE_REGEX = /^[a-f0-9]{64}$/`.
3. Persist `pendingCodeVerifier` in `SavedStateHandle` or encrypted/in-memory store across the Chrome Custom Tabs round-trip.
4. Launch browser (`CustomTabsIntent` / `Intent.ACTION_VIEW` fallback) to:
   `{API_BASE_URL}/auth/google?client=mobile&codeChallenge={codeChallenge}` (note: `API_BASE_URL` already includes `/api/v1`, normalized without double slashes).
5. `MainActivity` (`android:launchMode="singleTop"`, handling both `onCreate` and `onNewIntent`) receives `mouzamappro://auth/google/callback?code=<uuid>` or `?error=google_auth_failed`:
   - If `error` is present, show Bengali error message (`"গুগল সাইন-ইন সম্পন্ন করা যায়নি। অনুগ্রহ করে আবার চেষ্টা করুন।"`).
   - If `code` is present with an active `pendingCodeVerifier`, call `POST auth/google/mobile-exchange` with `{ code, codeVerifier }` and device metadata headers (`X-Device-Id`, `X-Device-Name`, `X-Device-Model`).

---

## 3. UI & Design System Contract (Bengali-Only)

All screens in `:feature:auth` MUST strictly follow `AGENTS.md` and `docs/DESIGN_SYSTEM.md`:
- Use `MmpScreenScaffold`, `MmpTopBar`, `MmpLogo`, `MmpTextField`, `MmpPasswordField`, `MmpOtpInput`, `MmpButton` (`48.dp+`), `MmpCard`, `MmpConfirmationDialog`, `MmpSnackbarHost`.
- **ZERO** hardcoded `Color(...)` or magic `dp` values; full Light + Dark mode parity; `imePadding()` + scrollable forms so fields never hide behind the keyboard.

### Screen Flows
1. **Login (`LoginScreen`):**
   - Brand header (`MmpLogo`), Bengali title (`"অ্যাকাউন্টে সাইন ইন করুন"`), email `MmpTextField`, `MmpPasswordField`, `"পাসওয়ার্ড ভুলে গেছেন?"` link, primary `"সাইন ইন করুন"` `MmpButton` (loading spinner while submitting), `"অথবা"` divider, `"Google দিয়ে চালিয়ে যান"` outline `MmpButton`, and `"নতুন অ্যাকাউন্ট তৈরি করুন"` CTA.
2. **Register (`RegisterScreen`):**
   - Name (`২–১০০` chars), Email, Password (`৮+` chars) `MmpPasswordField`, primary `"নিবন্ধন করুন"` button → navigates to `VerifyOtpScreen`.
3. **Email OTP Verification (`VerifyOtpScreen`):**
   - Shows target email in Bengali, 6-digit `MmpOtpInput`, `"যাচাই করুন"` primary button, and `"পুনরায় কোড পাঠান"` button with `60s` countdown timer.
4. **Forgot & Reset Password (`ForgotPasswordScreen`):**
   - Step 1: Email input → `"রিসেট কোড পাঠান"`.
   - Step 2: 6-digit `MmpOtpInput` + resend timer → `"কোড যাচাই করুন"`.
   - Step 3: New password + confirm password → `"পাসওয়ার্ড পরিবর্তন করুন"` → returns to `LoginScreen` with success snackbar.
5. **Profile Auth Entry & Safe Logout Guard (`:app` integration):**
   - When logged out, `ProfileTab` shows an inline CTA card to open `LoginScreen` / `RegisterScreen` (plus `MmpThemeToggle` & version badge).
   - When logged in, `ProfileTab` shows user name, email, role/subscription badge, and `"লগআউট করুন"` button.
   - Clicking `"লগআউট করুন"` runs the **Safe Logout Guard**:
     - If `pendingMutationDao.countPending() == 0`: calls `POST auth/logout` (best-effort) + clears local auth session via `SessionStore.clearAuthSession()`.
     - If `pendingMutationDao.countPending() > 0`: opens Bengali `MmpConfirmationDialog` showing pending count (`"আপনার Xটি অফলাইন হিসাব এখনো ক্লাউডে সিঙ্ক হয়নি"`) with **"সিঙ্ক করে লগআউট"** (`OfflineSyncScheduler.enqueueImmediateSync()`) or **"সিঙ্ক ছাড়াই লগআউট"** (explicit force-clear confirmation).

---

## 4. Incremental Vertical Slices

### Slice 1.1 — `:core:network` `safeApiCallUnit`, `:feature:auth` Data/Domain/PKCE & Unit Tests
- Add `safeApiCallUnit` to `core/network/.../SafeApiCall.kt` + unit test.
- Scaffold `:feature:auth` module (`settings.gradle.kts`, `feature/auth/build.gradle.kts`, `AndroidManifest.xml`), depending on `:core:common`, `:core:designsystem`, `:core:network`, `:core:database`, `:core:offline`.
- Implement `AuthDtos.kt`, `AuthRemoteDataSource.kt`, `GooglePkceHelper.kt` (pure Kotlin SHA-256 lowercase 64-hex challenge + verifier generator), `DeviceInfoProvider.kt`, `AuthRepository.kt` / `AuthRepositoryImpl.kt`, and `AuthModule.kt`.
- Write JVM unit tests verifying:
  - `GooglePkceHelper` generates valid `32..256` char verifier and exact lowercase 64-hex SHA-256 challenge.
  - `AuthRemoteDataSource` + `AuthRepositoryImpl` (`MockEngine`): login sends `deviceId`/`deviceName`/`deviceModel` and persists tokens+user to `SessionStore`; `register`, `verifyEmail`, `resendOtp`, `forgotPassword`, `verifyResetOtp`, `resetPassword`, and `googleMobileExchange` map envelopes & Bengali `AppError`s properly.
  - Safe Logout Guard reports pending mutation count and blocks silent wipe unless forced.

### Slice 1.2 — `:feature:auth` Compose Screens, Deep Link & `:app` Navigation 3 Wiring
- Implement `AuthViewModel` / screen ViewModels (`LoginViewModel`, `RegisterViewModel`, `VerifyOtpViewModel`, `ForgotPasswordViewModel`) following `<Feature>UiState`, `<Feature>Action`, `<Feature>Effect`.
- Implement `LoginScreen`, `RegisterScreen`, `VerifyOtpScreen`, `ForgotPasswordScreen`, and `SafeLogoutDialog` using strictly `:core:designsystem` primitives.
- Add `<intent-filter>` for `mouzamappro://auth/google/callback` and `android:launchMode="singleTop"` on `MainActivity` in `app/src/main/AndroidManifest.xml`, plus Chrome Custom Tabs launcher (`androidx.browser:browser` or `CustomTabsIntent` with `ACTION_VIEW` fallback).
- Wire auth Navigation 3 `NavKey` destinations and `ProfileTab` login/logout/session-revoked flows in `MmpAppShell.kt` and `MainViewModel.kt`.
- Verify full `:feature:auth` + `:app` unit tests, `lintDebug`, and `assembleDebug`.
