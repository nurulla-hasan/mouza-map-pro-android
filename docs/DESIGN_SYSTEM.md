# Design System Contract: Mouza Map Pro Android

Exact visual and semantic token parity derived from [new/web/src/app/globals.css](../../new/web/src/app/globals.css) and [new/web/src/app/layout.tsx](../../new/web/src/app/layout.tsx), translated into Jetpack Compose (`core/designsystem`).

---

## 1. Color Tokens (`MmpColors.kt`)

Every token MUST exist in both `MmpLightColors` and `MmpDarkColors`. Values below are mathematically converted from the exact OKLCH definitions in `globals.css`.

### Core Surface & Brand Tokens

| Token Name | Light Mode (`MmpLightColors`) | Dark Mode (`MmpDarkColors`) | Role / Usage |
|---|---|---|---|
| `background` | `Color(0xFFFEFCF9)` | `Color(0xFF111312)` | App scaffold & screen background |
| `foreground` | `Color(0xFF14110E)` | `Color(0xFFF1F4F2)` | Primary body & heading text |
| `card` | `Color(0xFFFFFFFF)` | `Color(0xFF171817)` | Elevated card & list item surfaces |
| `cardForeground` | `Color(0xFF14110E)` | `Color(0xFFF1F4F2)` | Text & icons inside cards |
| `popover` | `Color(0xFFFFFFFF)` | `Color(0xFF0F1411)` | Menus, tooltips, floating docks |
| `popoverForeground` | `Color(0xFF14110E)` | `Color(0xFFF1F4F2)` | Content inside popovers & docks |
| `primary` | `Color(0xFF008B5D)` | `Color(0xFF29B67C)` | Primary actions, active badges, brand emerald |
| `primaryForeground` | `Color(0xFFFCFCFC)` | `Color(0xFF030C07)` | Text/icons on primary fill |
| `secondary` | `Color(0xFFF5F1EA)` | `Color(0xFF181D1A)` | Secondary surfaces & soft buttons |
| `secondaryForeground` | `Color(0xFF1E1A16)` | `Color(0xFFECEFED)` | Content on secondary fill |
| `muted` | `Color(0xFFF5F3EF)` | `Color(0xFF151917)` | Subtle containers, skeleton fills, disabled chips |
| `mutedForeground` | `Color(0xFF5C5753)` | `Color(0xFFA0A6A3)` | Captions, hints, secondary metadata |
| `accent` | `Color(0xFFF6EBDD)` | `Color(0xFF15231B)` | Highlighted hover/selected containers |
| `accentForeground` | `Color(0xFF2F2016)` | `Color(0xFFE6EDE9)` | Text/icons on accent fill |
| `destructive` | `Color(0xFFD6332E)` | `Color(0xFFEF6663)` | Errors, delete actions, tamper warnings |
| `destructiveForeground` | `Color(0xFFFCFCFC)` | `Color(0xFF150A09)` | Text/icons on destructive fill |
| `border` | `Color(0xFFE5E3DD)` | `Color(0xFF2B302D)` | Hairline borders & dividers |
| `input` | `Color(0xFFE5E3DD)` | `Color(0xFF333936)` | Input field borders |
| `ring` | `Color(0xFF006132)` | `Color(0xFF29B67C)` | Focus outlines & active selection rings |

### Domain Accent & Chart Tokens

| Token Name | Light Mode | Dark Mode | Role / Usage |
|---|---|---|---|
| `clay` | `Color(0xFFC26B49)` | `Color(0xFFE08764)` | Warm terracotta accent (`সেরা অফার`, field markers) |
| `clayForeground` | `Color(0xFFFCFCFC)` | `Color(0xFF150A07)` | Content on `clay` |
| `gold` | `Color(0xFFE1BB74)` | `Color(0xFFE8C17A)` | Premium / pending / rating highlights |
| `goldForeground` | `Color(0xFF3E290F)` | `Color(0xFF211201)` | Content on `gold` |
| `highlight` | `Color(0xFFFFCD3E)` | `Color(0xFFF8CC2F)` | Active measurement vertex & selection glow |
| `highlightForeground` | `Color(0xFF1F1306)` | `Color(0xFF110D04)` | Content on `highlight` |
| `blueprint` | `Color(0xFF0077C7)` | `Color(0xFF23B1F2)` | Free badge, calibration guides, technical overlays |
| `blueprintForeground` | `Color(0xFFFCFCFC)` | `Color(0xFF060E15)` | Content on `blueprint` |
| `plum` | `Color(0xFFAF4DA9)` | `Color(0xFFDF86D7)` | Secondary parcel/division layer accent |
| `plumForeground` | `Color(0xFFFCFCFC)` | `Color(0xFF120A11)` | Content on `plum` |
| `chart1` | `Color(0xFF006132)` | `Color(0xFF29B67C)` | Chart series 1 |
| `chart2` | `Color(0xFFC26B49)` | `Color(0xFFE08764)` | Chart series 2 |
| `chart3` | `Color(0xFFE1BB74)` | `Color(0xFFE8C17A)` | Chart series 3 |
| `chart4` | `Color(0xFF578861)` | `Color(0xFF339A83)` | Chart series 4 |
| `chart5` | `Color(0xFF5A4A34)` | `Color(0xFF608470)` | Chart series 5 |

### Print-Sheet Tokens (Fixed Print-Accurate Across Light & Dark)

Used by A4 `PdfDocument` renderers and interactive print-sheet previews (`bontok`, `demarcation-sheet`, `pantagraph`, `map-joint`, `sarjomin-maap`):

| Token Name | Value (Light & Dark) | Role |
|---|---|---|
| `sheetPaper` | `Color(0xFFFFFFFF)` | Crisp A4 white paper background |
| `sheetSurface` | `Color(0xFFF8F7F4)` | Table header / metadata box background |
| `sheetInk` | `Color(0xFF0A1016)` | Primary dark ink text & table rules |
| `sheetInkMuted` | `Color(0xFF4F565E)` | Secondary labels & footer notes |
| `sheetBorder` | `Color(0xFFB2B8BF)` | Table grid lines |
| `sheetBorderStrong` | `Color(0xFF212A33)` | Outer A4 sheet border & thick dividers |
| `sheetPlotStroke` | `Color(0xFF00326C)` | Vector plot boundary stroke |
| `sheetPlotFill` | `Color(0xFF0077BD)` | Vector plot translucent fill |
| `sheetDiagonal` | `Color(0xFFAF3D34)` | Diagonal & sub-division cut lines |
| `sheetAccent` | `Color(0xFF006035)` | Stamp / verification accent on print sheets |

---

## 2. Typography (`MmpTypography.kt`)

- **UI Font Family (`AnekBanglaFontFamily`, aliased as `NotoSansBengaliFontFamily`):** `Anek Bangla` Regular (400), Medium (500), SemiBold (600), Bold (700) loaded via `R.font.anek_bangla_*`.
- **Monospace Font Family (`GeistMonoFontFamily`):** `Geist Mono` Regular (400), Medium (500), SemiBold (600) with tabular numerals (`tnum`) for plot areas, links, feet, coordinates, and scale ratios.
- **Bengali Matra Safety:** All Bengali text styles use `CompactLineHeightStyle` (`LineHeightStyle.Alignment.Center`, `LineHeightStyle.Trim.Both`) and `PlatformTextStyle(includeFontPadding = false)` with balanced `lineHeight` values so Bengali vowel signs (আ-কার, ই-কার, উ-কার, রেফ) render cleanly across chips, headers, and inputs.

| Style Token | Font | Size / LineHeight | Weight | Usage |
|---|---|---|---|---|
| `displayLarge` | `AnekBangla` | `28.sp / 32.sp` | `Bold` | Auth / hero headers |
| `headlineMedium` | `AnekBangla` | `22.sp / 26.sp` | `SemiBold` | Screen titles |
| `titleLarge` | `AnekBangla` | `18.sp / 21.sp` | `SemiBold` | Card & sheet section headers |
| `titleMedium` | `AnekBangla` | `16.sp / 19.sp` | `Medium` | List item titles & button labels |
| `bodyLarge` | `AnekBangla` | `15.sp / 20.sp` | `Normal` | Primary body copy |
| `bodyMedium` | `AnekBangla` | `14.sp / 18.sp` | `Normal` | Descriptions, hints, form helper text |
| `labelLarge` | `AnekBangla` | `14.sp / 17.sp` | `SemiBold` | Buttons & tabs |
| `labelMedium` | `AnekBangla` | `12.sp / 14.sp` | `Medium` | Badges, chips, captions |
| `monoValue` | `GeistMono` | `15.sp / 20.sp` | `SemiBold` | Numeric measurements & coordinates |
| `monoSmall` | `GeistMono` | `12.sp / 16.sp` | `Medium` | Scale badges, TrxID, IDs |

---

## 3. Spacing, Radius & Touch Target Tokens

```kotlin
object MmpSpacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
}

object MmpRadius {
    val sm = 10.dp
    val md = 12.dp
    val lg = 16.dp   // Base radius matching web --radius: 1rem
    val xl = 22.dp
    val xxl = 28.dp
    val full = 999.dp
}
```

- **Minimum Touch Target:** All interactive controls (`Button`, icon buttons, dock tools, chips) enforce `defaultMinSize(minHeight = 48.dp, minWidth = 48.dp)`.

---

## 4. Two-Layer Component Catalog (`core/designsystem/ui/` & `core/designsystem/common/`)

### Layer 1: Base UI Primitives (`com.mouzamappro.core.designsystem.ui`)

| Web (`new/web/src/components/ui/`) | Android (`core.designsystem.ui`) | Variants & Notes |
|---|---|---|
| `Button` (`cva`) | `Button` | `ButtonVariant`: `Default`, `Highlight`, `Blueprint`, `Clay`, `Outline`, `Secondary`, `Ghost`, `Destructive`, `Link`. `ButtonSize`: `Xs..TwoXl`, `Icon..IconXl` (`48.dp+` touch target). Supports `loading`, `loadingText`, `leadingIcon`, `trailingIcon`. |
| `Card` | `Card`, `CardHeader`, `CardTitle`, `CardDescription`, `CardAction`, `CardContent`, `CardFooter` | `CardVariant`: `Default`, `Glass`, `Outlined`, `Muted`, `Accent`. `CardSize`: `Default`, `Sm`. Uses `MmpRadius.lg` (`16.dp`). |
| `Badge` | `Badge` | `BadgeVariant`: `Default`, `Secondary`, `Destructive`, `Outline`, `Ghost`, `Success`, `Info`, `Warning`, `Pending`, `Primary`, `Clay`, `Blueprint`, `Plum`, `Highlight`, `Pro`, `Free`, `BestOffer`. `BadgeSize`: `Sm`, `Default`, `Lg`, `Xl`. |
| `Input` / `Textarea` | `Input`, `Textarea` | `TextFieldState` & `String` overloads, `InputSize` (`Default`, `Lg`, `Xl`), `startIcon`, `endIcon`, `suffix`, `isError`, `MmpRadius.md`. |
| `Label` / `Field` | `Label`, `Field`, `FieldLabel`, `FieldContent`, `FieldDescription`, `FieldError`, `FieldGroup`, `FieldSet`, `FieldLegend`, `FieldSeparator` | `FieldOrientation` (`Vertical`, `Horizontal`), live-region accessible error display. |
| `Select` | `Select`, `SelectOption<T>` | Trigger + searchable bottom-sheet option picker. |
| `Switch` / `Checkbox` / `Slider` / `Progress` / `Separator` | `Switch`, `Checkbox`, `Slider`, `Progress`, `Separator` | Token-styled basic controls and horizontal/vertical dividers. |
| `Skeleton` / `Spinner` | `Skeleton`, `SkeletonCircle`, `SkeletonText`, `Spinner` | Shimmering placeholders (`muted`) and `SpinnerSize` (`Sm`, `Default`, `Lg`). |
| `Avatar` | `Avatar`, `AvatarImage`, `AvatarFallback`, `DefaultAvatar`, `AvatarBadge`, `AvatarGroup` | `AvatarSize` (`Sm..TwoXl`), optional rainbow sweep-gradient ring when `isPro = true`. |
| `Tabs` / `Accordion` / `Collapsible` | `Tabs`, `TabsList`, `TabsTrigger`, `TabsContent`, `Accordion`, `AccordionItem`, `Collapsible` | `TabsListVariant` (`Default`, `Line`) and `TabsTone` accents. |
| `Dialog` / `AlertDialog` / `Sheet` / `Popover` / `DropdownMenu` / `Tooltip` | `Dialog`, `AlertDialog`, `Sheet`, `Popover`, `DropdownMenu`, `Tooltip` | Edge-to-edge & IME-safe overlays (`decorFitsSystemWindows = false`, `safeDrawingPadding().imePadding()`). |
| `InputOTP` / `Calendar` / `Sonner` | `InputOtp`, `Calendar`, `AppSnackbarHost`, `SnackbarTone`, `showAppSnackbar` | 6-digit OTP input, Bengali month/year calendar grid, and tone-aware toast/snackbar host. |

### Layer 2: Composite App Components (`com.mouzamappro.core.designsystem.common`)

| Web (`new/web/src/components/common/`) | Android (`core.designsystem.common`) | Notes |
|---|---|---|
| `PageWrapper` | `PageWrapper`, `PagePadding` | Aligns horizontal gutters (`MmpSpacing.lg`), vertical section rhythm (`spacedBy(MmpSpacing.lg)`), `maxContentWidth = 840.dp`, optional `scrollable` & `bottomSlot`. |
| `SectionWrapper` | `SectionWrapper`, `SectionBg`, `SectionPadding` | Full-width alternating surface with dark-mode top hairline divider and optional `840.dp` container. |
| `SectionHeading` | `SectionHeading`, `HeadingAlignment` | Consistent section header with `eyebrow` (`clay` dot), `badge`, `leadingIcon`, `title`, `description`, and `action`. |
| Screen & Tool Scaffolds | `ScreenScaffold`, `TopBar`, `TopBarVariant`, `ToolScaffold`, `FloatingDock`, `ResultsPill` | WindowInsets-safe page and fullscreen map/studio scaffolds (`840.dp` content width). |
| `FormInput` / `PasswordInput` / `SearchInput` | `FormInput`, `FormTextType`, `PasswordInput`, `SearchInput` | `Field`-wrapped inputs, `48.dp` visibility toggle, `300ms` debounced search with clear (`X`) action. |
| `BengaliNumericInput` | `BengaliNumericInput`, `BengaliNumberFormatter` | `০-৯` normalization, focus-draft vs blur-zero-hiding behavior, and `GeistMono` formatting. |
| `MultiSelect` / `FilterSelect` | `MultiSelect`, `MultiSelectOption`, `FilterSelect`, `FilterOption` | Searchable `Sheet` picker with removable `Badge` chips & persistent `labelMap`, and `"all"` reset filter. |
| `Modal` / `ConfirmationModal` | `Modal`, `ModalSize`, `ConfirmationModal` | Built on `ui.Dialog` / `ui.AlertDialog` with fixed header border and async loading CTA. |
| `ImageCropDialog` / `ProfileAvatarUpload` | `ImageCropDialog`, `CropShape`, `ProfileAvatarUpload` | Circular/square pinch-drag-zoom cropper (`Dispatchers.Default` JPEG output) & avatar upload button. |
| `Logo` / `BrandLoader` | `Logo`, `BrandMark`, `BrandMarkCanvas`, `BrandLoader` | Brand mark, Bengali wordmark, and animated mouza-plot pulse + gold radar ripple loader. |
| `EmptyState` / `StarRating` / `RelativeTime` / `ThemeToggle` / `FaqAccordion` | `EmptyState`, `StarRating`, `RelativeTime`, `RelativeTimeFormatter`, `ThemeToggle`, `FaqAccordion` | Dashed empty state, `gold` tap-to-reset stars, Bengali relative time, theme switcher, FAQ block. |
| `OfflineBanner` / `ProAccessGate` / `OtpInput` | `OfflineBanner`, `ProGate`, `ProGateMode`, `OtpInput` | Connectivity/lease banner, Pro feature gate (`Inline`/`Overlay`), and `Field`-wrapped OTP input. |

---

## 5. Edge-to-Edge, System Navigation Bar & Keyboard-Safe Modal Contract

Every screen, modal, bottom sheet, and fullscreen tool MUST handle dynamic system bars (3-button navigation bar vs. gesture navigation pill) and the soft keyboard (IME) cleanly:

1. **Activity & Manifest Baseline:**
   - `MainActivity` MUST call `enableEdgeToEdge()` before `setContent { ... }`.
   - `AndroidManifest.xml` MUST declare `android:windowSoftInputMode="adjustResize"` on `MainActivity`.
2. **Zero Hardcoded System Bar Heights:**
   - **NEVER** hardcode `24.dp`, `48.dp`, `56.dp`, or fixed bottom padding to clear status bars or navigation bars.
   - **ALWAYS** read reactive Compose `WindowInsets` (`statusBarsPadding()`, `navigationBarsPadding()`, `displayCutoutPadding()`, `imePadding()`, `safeDrawing`) so switching between 3-button navigation and gesture navigation dynamically adapts in real time with zero overlap, clipping, or dead gaps.
3. **Proper Inset Consumption (`ScreenScaffold`):**
   - Pass Scaffold `innerPadding` cleanly to content and apply `Modifier.consumeWindowInsets(innerPadding)` before any nested `imePadding()` so scrollable forms and lists never double-pad.
   - Bottom navigation bars / sticky CTAs apply `navigationBarsPadding()` (not fixed `dp`).
   - When hosting `PageWrapper` inside `ScreenScaffold` (such as `MmpAppShell`), pass `contentPadding = PaddingValues(0.dp)` to `ScreenScaffold` so `PageWrapper`'s `horizontalGutter = MmpSpacing.lg` does not double-pad.
4. **Keyboard-Safe `Dialog`, `AlertDialog`, `Modal`, & `ConfirmationModal`:**
   - Must configure `DialogProperties(decorFitsSystemWindows = false, usePlatformDefaultWidth = false)`.
   - Must wrap dialog surface content with `Modifier.safeDrawingPadding().imePadding().widthIn(max = 520.dp)` and an internal `verticalScroll(rememberScrollState())` body so text fields and action buttons remain visible and reachable when the soft keyboard opens on small screens.
5. **Keyboard-Safe `Sheet`:**
   - Must wrap Material 3 `ModalBottomSheet` with `contentWindowInsets = { WindowInsets(0, 0, 0, 0) }` paired with internal `Modifier.navigationBarsPadding().imePadding()` and a scrollable body, preventing inputs from hiding behind the keyboard or CTAs from colliding with 3-button / gesture navigation bars.
6. **Fullscreen `ToolScaffold`:**
   - Interactive canvas / MapLibre view draws edge-to-edge behind system bars.
   - `TopBar` applies `statusBarsPadding()` + `displayCutoutPadding()`.
   - `FloatingDock` and `ResultsPill` apply `navigationBarsPadding()` + `imePadding()` so overlays clear both gesture pills and 3-button bars.
