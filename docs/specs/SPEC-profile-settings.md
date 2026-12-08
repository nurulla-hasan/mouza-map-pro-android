# SPEC: `profile-settings` (Wave 1)

- **Module ID:** `profile-settings`
- **Wave:** 1 — Core Platform & Offline-First Backbone
- **Depends on:** `app-foundation`, `auth-session`, `subscriptions-offline`
- **Target Modules:** `:feature:profile`, `:app` (`settings.gradle.kts` include `:feature:profile`)
- **Backend Parity:**
  - `new/backend/src/modules/auth/` (`auth.routes.ts`, `auth.validation.ts`, `auth.service.ts`)
  - `new/backend/src/modules/user/` (`user.routes.ts`, `user.controller.ts`, `user.service.ts`)
- **Web Parity:** `new/web/src/app/(shell)/profile/*`, `new/web/src/app/(shell)/settings/*`

---

## 1. Objective & Scope

Provide full **Authenticated User Profile Viewing & Editing, Cloudinary Avatar Upload, Password Management, Theme Preference, and Account Controls** (`bn-BD` only, no Admin endpoints):

1. **Profile Fetch & Local Sync (`GET /auth/me`):** Fetch full authenticated user profile (`id`, `name`, `email`, `role`, `phone`, `whatsappNumber`, `district`, `upazila`, `imageUrl`, `isSubscribed`, `emailVerified`, `createdAt`, etc.) and keep `SessionStore` synchronized (`userName`, `userEmail`, `userRole`, `isSubscribed`, etc.).
2. **Profile Edit (`PATCH /auth/me`):** Allow updating `name`, `phone`, `whatsappNumber`, `district`, `upazila`, and `imageUrl` with local Bengali-digit normalization and Bangladeshi phone validation before hitting the API.
3. **Profile Image Upload (`PATCH /users/profile-image`):** Support picking a photo from Android Photo Picker (`PickVisualMedia`), reading compressed/validated bytes (`<= 5 MB`), and uploading multipart `field = "image"` to update `imageUrl` immediately.
4. **Change Password (`POST /auth/change-password`):** Validate `oldPassword` (when user has password auth), `newPassword` (`8..72` chars, not equal to `oldPassword`), and `confirmPassword` match, with clear Bengali inline errors and snackbar confirmation.
5. **Theme & Account Settings Integration:** Unify Profile Edit, Change Password, Theme Mode (`SYSTEM`/`LIGHT`/`DARK`), Pro/Offline Lease status (`OfflineLeaseStatusCard`), and Safe Logout Guard entry points from `ProfileTabContent` (`:app`).

---

## 2. Exact Backend API Contract (`/api/v1`)

All endpoints use `:core:network`'s `safeApiCall<T>` / `ApiEnvelope<T>` (`AuthMode.REQUIRED`). **Admin endpoints are excluded.**

### 2.1 Profile Fetch & Update (`/api/v1/auth`)

1. **`GET /auth/me`** (`AuthMode.REQUIRED`)
   - **Response:** `ApiEnvelope<UserProfileDto>`
   - **`UserProfileDto` fields:**
     - `id: String`
     - `name: String`
     - `email: String`
     - `role: String` (`"USER" | "SURVEYOR" | "ADMIN" | "SUPER_ADMIN"`)
     - `status: String?`
     - `phone: String?`
     - `whatsappNumber: String?`
     - `district: String?`
     - `upazila: String?`
     - `imageUrl: String?`
     - `isSubscribed: Boolean`
     - `emailVerified: Boolean`
     - `createdAt: String?`
2. **`PATCH /auth/me`** (`AuthMode.REQUIRED`)
   - **Request Body (`UpdateMeRequestDto`):**
     ```json
     {
       "name": "string (2..100, optional)",
       "phone": "string (BD regex or \"\", optional)",
       "whatsappNumber": "string (BD regex or \"\", optional)",
       "district": "string (max 100, optional)",
       "upazila": "string (max 100, optional)",
       "imageUrl": "string (http/https URL or \"\", optional)"
     }
     ```
   - **Response:** `ApiEnvelope<UserProfileDto>`
3. **`POST /auth/change-password`** (`AuthMode.REQUIRED`)
   - **Request Body (`ChangePasswordRequestDto`):**
     ```json
     {
       "oldPassword": "string? (optional for Google-only users without password)",
       "newPassword": "string (8..72 chars)",
       "confirmPassword": "string (8..72 chars, matches newPassword)"
     }
     ```
   - **Response:** `ApiEnvelope<Unit?>` (uses `message` for confirmation; `400` mapped to field/banner error if current password does not match or matches new password).

### 2.2 Profile Image Upload (`/api/v1/users`)

1. **`PATCH /users/profile-image`** (`AuthMode.REQUIRED`)
   - **Content-Type:** `multipart/form-data`
   - **Multipart Part:** field name `"image"`, filename (e.g. `"avatar.jpg"`), `Content-Type` (`image/jpeg`, `image/png`, or `image/webp`).
   - **Response:** `ApiEnvelope<UserProfileDto>` (or updated profile containing refreshed `imageUrl`).

---

## 3. Pure-Kotlin Validation Rules (`ProfileValidator`)

Must normalize Bengali digits (`০-৯` → `0-9`) cleanly before validation:

1. **Name (`validateName`):**
   - Trimmed length must be `2..100`.
   - Errors (Bengali): `"নাম লিখুন (কমপক্ষে ২ অক্ষর)"` / `"নাম সর্বোচ্চ ১০০ অক্ষরের হতে পারে"`.
2. **Phone & WhatsApp (`normalizeAndValidateBdPhone`):**
   - Empty/blank input is allowed (`""` clears the number).
   - Strip spaces and hyphens, convert `০-৯` → `0-9`, and match `^(?:\+?88)?01[3-9]\d{8}$`.
   - Error (Bengali): `"সঠিক বাংলাদেশি মোবাইল নম্বর লিখুন (যেমন: 017XXXXXXXX)"`.
3. **District / Upazila (`validateLocationField`):**
   - Trimmed max `100` chars.
4. **Password Change (`validateChangePassword`):**
   - `newPassword`: `8..72` chars (`"নতুন পাসওয়ার্ড কমপক্ষে ৮ অক্ষরের হতে হবে"` / `"সর্বোচ্চ ৭২ অক্ষরের হতে হবে"`).
   - `confirmPassword == newPassword` (`"পাসওয়ার্ড দুটি মিলছে না"`).
   - If `oldPassword` is provided and `oldPassword == newPassword`: `"নতুন পাসওয়ার্ড বর্তমান পাসওয়ার্ডের মতো হতে পারবে না"`.

---

## 4. Architecture & Thin Vertical Slices

### Slice 3.1 — `:feature:profile` Data, Validation, Repository & JVM Tests
- **Gradle Setup:**
  - Include `":feature:profile"` in `settings.gradle.kts` and add `implementation(project(":feature:profile"))` to `:app/build.gradle.kts`.
  - `feature/profile/build.gradle.kts`: mirror `:feature:subscription/build.gradle.kts` (AGP library, Compose, Kotlin Serialization, KSP, Hilt, `coil-compose` + `coil-network-okhttp` or save Compose deps cleanly).
- **Domain Models & Validator (`com.mouzamappro.feature.profile.domain`):**
  - `UserProfile` immutable domain model (`id`, `name`, `email`, `role`, `phone`, `whatsappNumber`, `district`, `upazila`, `imageUrl`, `isSubscribed`, `emailVerified`, `createdAt`).
  - `UpdateProfileInput`, `ChangePasswordInput`, `ProfileValidationError` / `ProfileValidator`.
  - `ProfileRepository` interface:
    - `fun observeSessionProfile(): Flow<UserProfile?>` (derived from `SessionStore.sessionFlow` + in-memory/last-fetched profile cache)
    - `suspend fun getProfile(): AppResult<UserProfile>`
    - `suspend fun updateProfile(input: UpdateProfileInput): AppResult<UserProfile>`
    - `suspend fun uploadProfileImage(bytes: ByteArray, mimeType: String, fileName: String): AppResult<UserProfile>`
    - `suspend fun changePassword(input: ChangePasswordInput): AppResult<String>`
- **Data & DI (`com.mouzamappro.feature.profile.data`, `...di`):**
  - `ProfileDtos.kt` (`@Serializable` DTOs + domain mapper).
  - `ProfileRemoteDataSource` using Ktor `HttpClient` + `safeApiCall` (`GET /auth/me`, `PATCH /auth/me`, `POST /auth/change-password`, `PATCH /users/profile-image` via `submitFormWithBinaryData` / `MultiPartFormDataContent`).
  - `ProfileRepositoryImpl`: syncs `userName`, `userEmail`, `userRole`, `isSubscribed` back into `SessionStore.saveSession(...)` whenever `getProfile()`, `updateProfile()`, or `uploadProfileImage()` succeeds.
  - `ProfileModule` (`@Binds` `ProfileRepository`).
- **Unit Tests:**
  - `ProfileValidatorTest`: Bengali-digit normalization, BD phone/WhatsApp valid/invalid cases, blank clearing, password validation rules.
  - `ProfileRepositoryImplTest` (using Ktor `MockEngine` + fake `SessionStore`): verifies `GET /auth/me`, `PATCH /auth/me`, multipart `PATCH /users/profile-image`, `POST /auth/change-password`, `SessionStore` update, and error mapping.

### Slice 3.2 — Presentation, Compose UI & `:app` Navigation 3 Wiring
- **UI & ViewModels (`com.mouzamappro.feature.profile.presentation`):**
  - `ProfileViewModel` (`@HiltViewModel`) managing profile state, edit form fields, inline validation, Photo Picker image compression/byte read trigger, change-password sheet state, snackbar effects, and refresh.
  - `ProfileEditScreen`: full Bengali screen using `MmpScreenScaffold` + borderless `MmpTopBar(showBottomDivider = false)` + `MmpTextField` + Photo Picker avatar section (`AsyncImage` via Coil 3 with fallback initial) + `MmpButton` save CTA.
  - `ChangePasswordSheet` (or `MmpBottomSheet` / sub-screen): IME-safe password change form with `MmpPasswordField`, inline validation, and loading state.
- **`:app` Integration:**
  - Register `ProfileRoute.EditProfile` in `AppTabRoute.kt` (`isSubRoute`) and `MmpAppShell.kt` (`entryProvider`).
  - Enhance `ProfileTabContent.kt` with clickable Avatar/Edit Profile CTA ("প্রোফাইল এডিট করুন"), Change Password row ("পাসওয়ার্ড পরিবর্তন করুন"), and live `UserProfile` details (phone, district/upazila, email verified badge).
  - Trigger background `getProfile()` refresh on authenticated session start / Profile tab open without blocking cached display.
- **Unit Tests:**
  - `ProfileViewModelTest`: verifies loading, validation preventing API calls on invalid phone/name/password mismatch, save success effect, and offline/error snackbar handling.

---

## 5. Acceptance Criteria & Constraints

1. **Zero Hardcoded Hex Colors:** 100% `:core:designsystem` tokens (`MmpTheme.colors`, `MmpTypography`, `MmpSpacing`, `MmpRadius`, `MmpIcons`).
2. **100% Bengali (`bn-BD`) UI Copy:** Every label, button, placeholder, validation error, and snackbar message in natural Bengali.
3. **No Legacy Reuse:** Nothing referenced or copied from `old/app`.
4. **Clean Gradle Verification:**
   - `:feature:profile:testDebugUnitTest`, `:app:testDebugUnitTest`
   - `:feature:profile:lintDebug`, `:app:lintDebug`, `:app:assembleDebug`
