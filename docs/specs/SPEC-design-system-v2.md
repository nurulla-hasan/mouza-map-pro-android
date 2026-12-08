# Module Spec: `design-system-v2` (Two-Layer `ui/` + `common/` Refactor)

**Module ID:** `design-system-v2`  
**Depends on:** `app-foundation` (`:core:designsystem` theme tokens)  
**Target Directory:** `d:\PROJECTS\mouza-map-pro\app\core\designsystem\` (plus call-site migration in `:app` & `:feature:*`)  
**Goal:** Align Android `:core:designsystem` with `new/web`'s exact two-layer component architecture (`ui/` base shadcn-style primitives → `common/` composite app components), remove the `Mmp` prefix from all component names, and close all missing component & layout-wrapper gaps (`PageWrapper`, `SectionWrapper`, `MultiSelect`, `FilterSelect`, `FormInput`, `ImageCropDialog`, `ProfileAvatarUpload`, `Calendar`, etc.).

---

## 1. Architecture & Naming Rules

1. **Theme Tokens (`theme/`):** Keep `MmpTheme`, `MmpColors`, `MmpTypography` (Anek Bangla + Geist Mono), `MmpSpacing`, `MmpRadius` (`base = 12.dp`), `MmpThemeMode`, and `MmpIcons` (`icon/`). Zero hardcoded hex colors in `ui/`, `common/`, `:app`, or `:feature:*` — use `MmpTheme.colors.*` exclusively.
2. **NO `Mmp` Prefix on Components:** Every component in `ui/` and `common/` uses clean, shadcn-matching names (`Button`, `Card`, `Badge`, `Input`, `PageWrapper`, `SectionWrapper`, `EmptyState`, etc.). Inside `core:designsystem/ui/*` implementation files, alias Material 3 symbols when wrapping (e.g., `import androidx.compose.material3.Button as MaterialButton`).
3. **Strict Two-Layer Dependency:**
   - **Layer 1 — `com.mouzamappro.core.designsystem.ui` (`ui/`):** Base UI primitives modeled directly on `new/web/src/components/ui/*`. Only depends on Compose Foundation/Material3 + `theme/` tokens. Never contains business/domain copy or feature logic.
   - **Layer 2 — `com.mouzamappro.core.designsystem.common` (`common/`):** App-specific composite components modeled directly on `new/web/src/components/common/*` + mobile layout scaffolds (`ScreenScaffold`, `ToolScaffold`, `TopBar`, `OfflineBanner`, `ProGate`). Built strictly on top of `ui/` primitives + `theme/` tokens.
4. **Bengali-Only & Touch Targets:** All default labels/placeholders/accessibility descriptions are 100% `bn-BD`. All interactive controls maintain `48.dp` minimum touch targets (`defaultMinSize` or `minimumInteractiveComponentSize`).
5. **Edge-to-Edge & IME Safety:** `Dialog`, `AlertDialog`, `Sheet`, `ScreenScaffold`, and `ToolScaffold` strictly preserve `AGENTS.md` & `docs/DESIGN_SYSTEM.md` Section 5 (reactive `WindowInsets`, `decorFitsSystemWindows = false`, `contentWindowInsets = { WindowInsets(0, 0, 0, 0) }`, `navigationBarsPadding().imePadding()`).

---

## 2. Incremental Vertical Slices (Build Order)

Execute **strictly one slice at a time**. Slices A & B are additive so existing `:app` and `:feature:*` modules stay green until Slice C migrates call sites and removes legacy `component/Mmp*.kt`.

---

### Slice A — Base UI Primitives Layer (`core/designsystem/ui/`)

Create package `com.mouzamappro.core.designsystem.ui` matching `new/web/src/components/ui/*`:

1. **`Button.kt`**
   - `ButtonVariant`: `Default`, `Highlight`, `Blueprint`, `Clay`, `Outline`, `Secondary`, `Ghost`, `Destructive`, `Link`.
   - `ButtonSize`: `Xs`, `Sm`, `Default`, `Lg`, `Xl`, `TwoXl`, `Icon`, `IconXs`, `IconSm`, `IconLg`, `IconXl` (enforcing `48.dp` accessible touch target).
   - `Button(...)` with `loading`, `loadingText`, `leadingIcon`, `trailingIcon`, plus icon-only `Button(icon, contentDescription, ...)` overload.
2. **`Card.kt`**
   - `CardVariant`: `Default`, `Glass`, `Outlined`, `Muted`, `Accent`.
   - `CardSize`: `Default`, `Sm`.
   - Composable slots matching shadcn: `Card`, `CardHeader`, `CardTitle`, `CardDescription`, `CardAction`, `CardContent`, `CardFooter` + convenience clickable `Card(onClick = ...)`.
3. **`Badge.kt`**
   - `BadgeVariant`: `Default`, `Secondary`, `Destructive`, `Outline`, `Ghost`, `Success`, `Info`, `Warning`, `Pending`, `Primary`, `Clay`, `Blueprint`, `Plum`, `Highlight`, `Pro`, `Free`, `BestOffer`.
   - `BadgeSize`: `Sm`, `Default`, `Lg`, `Xl`.
4. **`Input.kt` & `Textarea.kt`**
   - `InputSize`: `Default`, `Lg`, `Xl`.
   - `Input` backed by Compose `TextFieldState` (`rememberTextFieldState`), `startIcon`, `endIcon`, `suffix`, `isError`, `inputTransformation`, `outputTransformation`, `keyboardOptions`, `onKeyboardAction`.
   - `Textarea` multi-line field with `minLines`/`maxLines` & `isError`.
5. **`Label.kt` & `Field.kt`**
   - `Label`, `FieldOrientation` (`Vertical`, `Horizontal`), `Field`, `FieldLabel`, `FieldContent`, `FieldDescription`, `FieldError`, `FieldGroup`, `FieldSet`, `FieldLegend`, `FieldSeparator`.
6. **`Select.kt`**
   - `SelectOption<T>(value, label, subtitle = null)` + `Select<T>(...)` trigger + searchable bottom-sheet / popover option picker.
7. **`Switch.kt`, `Checkbox.kt`, `Slider.kt`, `Progress.kt`, `Separator.kt`**
   - `Switch`, `Checkbox`, `Slider` (styled with `MmpTheme.colors.primary` & `muted`), `Progress` (linear), `Separator` (`Horizontal` / `Vertical`).
8. **`Skeleton.kt` & `Spinner.kt`**
   - `Skeleton`, `SkeletonCircle`, `SkeletonText`, `Spinner` (`SpinnerSize`: `Sm`, `Default`, `Lg`).
9. **`Avatar.kt`**
   - `AvatarSize`: `Sm` (`24.dp`), `Default` (`32.dp`), `Lg` (`40.dp`), `Xl` (`80.dp`), `TwoXl` (`96.dp`).
   - `Avatar(..., isPro = false)` with web-identical rainbow conic-gradient border ring (`#FF2E93 → #FF8A00 → #FFDD00 → #00E676 → #00B0FF → #9C27B0`) when `isPro = true`.
   - `AvatarImage`, `AvatarFallback` (with `DefaultAvatar` vector silhouette or initials), `AvatarBadge`, `AvatarGroup`.
10. **`Tabs.kt`, `Accordion.kt`, `Collapsible.kt`**
    - `Tabs`, `TabsList` (`TabsListVariant`: `Default`, `Line`; `fullWidth`), `TabsTrigger` (`TabsTone`: `Default`, `Primary`, `Blueprint`, `Clay`, `Plum`, `Highlight`), `TabsContent`.
    - `Accordion`, `AccordionItem`, `Collapsible`.
11. **`Dialog.kt`, `AlertDialog.kt`, `Sheet.kt`, `Popover.kt`, `DropdownMenu.kt`, `Tooltip.kt`**
    - `Dialog` (keyboard-safe `decorFitsSystemWindows = false`, `usePlatformDefaultWidth = false`, `safeDrawingPadding().imePadding().widthIn(max = 520.dp)`), `DialogHeader`, `DialogFooter`.
    - `AlertDialog` built on `Dialog` for destructive/confirmation alerts.
    - `Sheet` (`ModalBottomSheet` wrapper with `contentWindowInsets = { WindowInsets(0, 0, 0, 0) }`, `navigationBarsPadding().imePadding()`).
    - `Popover`, `DropdownMenu`, `DropdownMenuItem`, `Tooltip`.
12. **`InputOtp.kt`, `Calendar.kt`, `Sonner.kt`**
    - `InputOtp` (6-digit OTP boxes with paste & auto-advance).
    - `Calendar` (month grid + year/month collapsible view modeled on `custom-calender.tsx` with Bengali month/digit formatting).
    - `Sonner` (`AppSnackbarHost`, `SnackbarTone`, `showAppSnackbar`).

- **Acceptance & Verification (Slice A):**
  - `.\gradlew.bat :core:designsystem:testDebugUnitTest :core:designsystem:lintDebug :app:assembleDebug` passes cleanly.
  - Zero `Mmp*` prefixes in `core/designsystem/ui/*`; zero hardcoded hex colors outside `theme/MmpColors.kt` (except the rainbow conic ring stops in `Avatar.kt` matching `new/web`).

---

### Slice B — Common App Components Layer (`core/designsystem/common/`)

Create package `com.mouzamappro.core.designsystem.common` built on `ui/*` + `theme/*`, closing every `new/web/src/components/common/*` gap:

1. **Layout & Section System (Critical Alignment Fix):**
   - **`PageWrapper.kt`**: `PagePadding` (`Default`, `Compact`, `Spacious`, `None`), standard horizontal gutter (`MmpSpacing.lg`), uniform section vertical gap (`spacedBy(MmpSpacing.lg)`), `maxContentWidth = 840.dp`, optional `scrollable` & `bottomSlot` (for pagination/sticky footer).
   - **`SectionWrapper.kt`**: `SectionBg` (`None`, `White`, `Muted`, `Primary`, `Warm`, `Blueprint`), `SectionPadding` (`None`, `Xs`, `Sm`, `Md`, `Lg`, `Xl`), dark-mode top hairline border (`colors.border.copy(alpha = 0.4f)`), optional constrained container (`maxContentWidth = 840.dp`).
   - **`SectionHeading.kt`**: Supports `eyebrow` (with `clay` dot indicator), `badge`, `title`, `description`, `leadingIcon`, `alignment` (`Left`, `Center`), and trailing `action` slot.
   - **`ScreenScaffold.kt`**, **`TopBar.kt`**, **`ToolScaffold.kt`** (`ToolScaffold`, `FloatingDock`, `ResultsPill`).
2. **Forms & Pickers:**
   - **`FormInput.kt`**: Unified `Field`-wrapped inputs for `Text`, `Password`, `Textarea`, `Select`, `MultiSelect`, `Date`, `BengaliNumeric`.
   - **`PasswordInput.kt`**: Built on `Input` with accessible `48.dp` visibility toggle.
   - **`SearchInput.kt`**: Built on `Input` with `300ms` debounce + clear (`X`) action.
   - **`BengaliNumericInput.kt`** + **`BengaliNumberFormatter.kt`**: `০-৯` normalization, focus-draft vs blur-zero-hiding behavior matching `bengali-numeric-input.tsx`, and `GeistMono` formatting.
   - **`MultiSelect.kt`**: Searchable `Sheet` / `Popover` with selected `Badge` chips (with remove `X`), persistent `labelMap` cache across searches/pagination, and optional `onLoadMore`.
   - **`FilterSelect.kt`**: Compact filter `Select` supporting `"all"` reset option.
3. **Modals, Media & Avatar:**
   - **`Modal.kt`** & **`ConfirmationModal.kt`**: Built on `ui.Dialog` / `ui.AlertDialog` with fixed header border, scrollable body, and async loading CTA.
   - **`ImageCropDialog.kt`**: Native Compose circular/square pinch-drag-zoom cropper (`1:1` avatar or custom aspect) with zoom slider (`1.0x–3.0x`) + JPEG byte output callback (runs compression on `Dispatchers.Default`).
   - **`ProfileAvatarUpload.kt`**: `Avatar(isPro = ...)` + floating `48.dp` camera button + loading overlay + `ImageCropDialog` integration.
4. **Domain, Brand & Feedback:**
   - **`Logo.kt`**: `BrandMark`, `BrandMarkCanvas`, `Logo` (`LogoVariant`: `Full`, `Compact`, `Monochrome`; `LogoSize`: `Small`, `Medium`, `Large`; `showTagline`).
   - **`BrandLoader.kt`**: Animated mouza-plot pulse + gold radar ripple built with `BrandMarkCanvas`.
   - **`EmptyState.kt`**: Dashed-border `Card`-style container (`colors.card.copy(alpha = 0.5f)` + `PathEffect.dashPathEffect`) with `colors.primary.copy(alpha = 0.10f)` icon badge, title, description, and optional `Button` CTA.
   - **`StarRating.kt`**: `gold` stars with interactive `48.dp` targets AND tap-same-star-to-reset-to-0 parity (`star-rating.tsx`).
   - **`RelativeTime.kt`**: Bengali relative time text.
   - **`ThemeToggle.kt`**: Light / Dark / System segmented selector using `MmpThemeMode`.
   - **`FaqAccordion.kt`**: `SectionWrapper` + `SectionHeading` + `Card` + `Accordion` FAQ block.
   - **`OfflineBanner.kt`**, **`ProGate.kt`**, **`OtpInput.kt`** (or re-exported from `ui.InputOtp`).
5. **Previews & Unit Tests:**
   - `DesignSystemPreviews.kt` covering `ui/` + `common/` in Light & Dark.
   - Update/keep `BengaliNumberFormatterTest` verifying `০-৯` parsing and formatting.

- **Acceptance & Verification (Slice B):**
  - `.\gradlew.bat :core:designsystem:testDebugUnitTest :core:designsystem:lintDebug :app:assembleDebug` passes cleanly.

---

### Slice C — Call-Site Migration, PageWrapper Adoption & Legacy Cleanup

1. **Migrate all 27 consumer files** in `:app` and `:feature:auth`, `:feature:broadcast`, `:feature:profile`, `:feature:subscription`, `:feature:surveyor` from `core.designsystem.component.Mmp*` to `core.designsystem.ui.*` and `core.designsystem.common.*`:
   - `MmpAppShell.kt`, `HomeTabContent.kt`, `ProfileTabContent.kt`, `HomeHeroSlider.kt`
   - `AuthCommonComponents.kt`, `AuthValidation.kt`, `LoginScreen.kt`, `RegisterScreen.kt`, `ForgotPasswordScreen.kt`, `VerifyOtpScreen.kt`, `SafeLogoutDialog.kt`
   - `BroadcastInboxSheet.kt`
   - `ProfileEditScreen.kt`, `ChangePasswordSheet.kt` (adopt `ProfileAvatarUpload` / `ImageCropDialog` where applicable)
   - `PricingScreen.kt`, `ManualCheckoutSheet.kt`, `OfflineLeaseStatusCard.kt`, `ProGateDialog.kt`, `PricingViewModel.kt`, `SubscriptionFormatters.kt`
   - `SurveyorDirectoryScreen.kt` (replace raw `MmpTextField` search with `common.SearchInput`), `SurveyorDetailScreen.kt`, `SurveyorFilterSheet.kt`, `JoinAsSurveyorScreen.kt`, `ManageSurveyorProfileScreen.kt`, `SurveyorOnboardingFormComponents.kt`, `SurveyorUiComponents.kt`
2. **Adopt `PageWrapper` consistently** across main tabs (`HomeTabContent`, `SurveyorDirectoryScreen`, `ProfileTabContent`, `ToolsTab` placeholder) and detail/form screens so horizontal gutters, vertical padding, and section gaps match `new/web` uniformly.
3. **Delete legacy `core/designsystem/component/Mmp*.kt` files** (including `MmpDesignSystemPreviews.kt` once `DesignSystemPreviews.kt` is verified) so there is a single clean source of truth.
4. **Update `docs/DESIGN_SYSTEM.md` & `AGENTS.md`** component references if needed.

- **Acceptance & Verification (Slice C):**
  - Full project `.\gradlew.bat :app:assembleDebug`, `.\gradlew.bat testDebugUnitTest`, and `.\gradlew.bat lintDebug` pass with zero errors.
  - Zero remaining references to `com.mouzamappro.core.designsystem.component.Mmp*` across the entire repo.
