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
| `border` | `Color(0xFFE5E3DD)` | `Color(0x1AFFFFFF)` | Hairline borders & dividers |
| `input` | `Color(0xFFE5E3DD)` | `Color(0x24FFFFFF)` | Input field borders |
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

- **UI Font Family (`NotoSansBengaliFontFamily`):** `Noto Sans Bengali` Regular (400), Medium (500), SemiBold (600), Bold (700) loaded via `R.font.noto_sans_bengali_*`.
- **Monospace Font Family (`GeistMonoFontFamily`):** `Geist Mono` Regular (400), Medium (500), SemiBold (600) with tabular numerals (`tnum`) for plot areas, links, feet, coordinates, and scale ratios.
- **Bengali Matra Safety:** All Bengali text styles set `lineHeight` at `1.35x–1.45x` of `fontSize` and `PlatformTextStyle(includeFontPadding = true)` where needed so Bengali vowel signs (আ-কার, ই-কার, উ-কার, রেফ) never clip inside compact chips or inputs.

| Style Token | Font | Size / LineHeight | Weight | Usage |
|---|---|---|---|---|
| `displayLarge` | `NotoSansBengali` | `28.sp / 38.sp` | `Bold` | Auth / hero headers |
| `headlineMedium` | `NotoSansBengali` | `22.sp / 31.sp` | `SemiBold` | Screen titles |
| `titleLarge` | `NotoSansBengali` | `18.sp / 26.sp` | `SemiBold` | Card & sheet section headers |
| `titleMedium` | `NotoSansBengali` | `16.sp / 23.sp` | `Medium` | List item titles & button labels |
| `bodyLarge` | `NotoSansBengali` | `15.sp / 23.sp` | `Normal` | Primary body copy |
| `bodyMedium` | `NotoSansBengali` | `14.sp / 21.sp` | `Normal` | Descriptions, hints, form helper text |
| `labelLarge` | `NotoSansBengali` | `14.sp / 20.sp` | `SemiBold` | Buttons & tabs |
| `labelMedium` | `NotoSansBengali` | `12.sp / 17.sp` | `Medium` | Badges, chips, captions |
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

- **Minimum Touch Target:** All interactive controls (`MmpButton`, icon buttons, dock tools, chips) enforce `defaultMinSize(minHeight = 48.dp, minWidth = 48.dp)`.

---

## 4. Component Primitive Catalog (`core/designsystem/component/`)

| Web (`new/web`) Primitive | Android (`core:designsystem`) Primitive | Variants & Notes |
|---|---|---|
| `Button` (`cva`) | `MmpButton` | Variants: `Primary`, `Secondary`, `Outline`, `Ghost`, `Destructive`, `Clay`, `Blueprint`. Sizes: `Default (48.dp)`, `Large (52.dp)`, `ExtraLarge (56.dp)`, `Icon (48.dp)`. Supports `isLoading`, leading/trailing icon. |
| `Card` | `MmpCard` | Variants: `Elevated`, `Outlined`, `Muted`, `Accent`. Uses `MmpRadius.lg` (`16.dp`). |
| `Badge` | `MmpBadge` | Variants: `Pro` (`primary`), `Free` (`blueprint`), `BestOffer` (`clay`), `Pending` (`gold`), `Neutral` (`muted`), `Destructive` (`destructive`). |
| `Input` / `Textarea` | `MmpTextField` | Outlined rounded `MmpRadius.md`, Bengali label, helper & inline error message (`destructive`), leading/trailing icons. |
| `InputOTP` | `MmpOtpInput` | 6-digit OTP box row with paste support & auto-focus advance. |
| `Modal` / `Dialog` | `MmpDialog` | Self-contained or state-driven centered modal with `MmpRadius.xl`. |
| `ConfirmationModal` | `MmpConfirmationDialog` | Destructive or standard two-action confirmation dialog with Bengali defaults. |
| `Sheet` / `Drawer` | `MmpBottomSheet` | ModalBottomSheet styled with `MmpTheme.colors.popover` & drag handle for tool inspectors & filters. |
| `PageWrapper` | `MmpScreenScaffold` | Standard scrollable/non-scrollable screen wrapper with `MmpTopBar`, edge-to-edge insets, offline status banner slot, and tablet max-width centering (`840.dp`). |
| Fullscreen Tool Layout | `MmpToolScaffold` | Edge-to-edge full canvas container + `MmpTopBar` + `MmpResultsPill` + `MmpFloatingDock` + inspector sheet. |
| `Skeleton` | `MmpSkeleton` | Shimmering placeholder respecting `MmpTheme.colors.muted`. |
| Empty state | `MmpEmptyState` | Centered illustration/icon, Bengali title/subtitle, optional `MmpButton` CTA. |
| `sonner` toast | `MmpSnackbarHost` | Semantic success (`primary`), error (`destructive`), warning (`gold`) snackbar host. |
| Offline Pro Banner | `MmpOfflineBanner` | Persistent subtle top pill showing offline mode / remaining lease validity / pending sync count. |
| `BengaliNumericInput` | `MmpBengaliNumericField` | Converts/normalizes Bengali digits (`০-৯`) and decimal inputs seamlessly into `Double`/formatted Bengali display (`GeistMono`). |
| `PasswordInput` | `MmpPasswordField` | Password field with accessible visibility toggle (`48.dp` icon target) and strength/validation hint slot. |
| `SearchInput` | `MmpSearchField` | Debounced search bar with clear button (`48.dp` target) for surveyors, calculations & districts. |
| `BrandLoader` | `MmpBrandLoader` | Branded emerald mouza-plot pulse/orbit loading indicator mirroring `new/web`'s `.mouza-spinner-orbit` & `.mouza-plot-*`. |
| `StarRating` | `MmpStarRating` | Interactive 1–5 star selector & read-only display (`gold` fill) for surveyor profiles and reviews. |
| `OverlayBlendControls` | `MmpOverlayBlendControls` | Opacity slider & blend toggle dock for `mouza-geo`, `kmz-viewer`, `map-joint`, and `pantagraph`. |
| `ImageCropDialog` | `MmpImageCropDialog` | Native Compose cropper modal for profile avatars (`1:1`), certificates, and pantagraph sheet cropping. |
| `ThemeToggle` | `MmpThemeToggle` | Light / Dark / System mode segmented selector persisted via DataStore. |
| `Logo` | `MmpLogo` | Brand mark + Bengali wordmark (`মৌজা ম্যাপ প্রো`) with compact/full/monochrome variants for top bar, splash, and drawer. |
| `SectionHeading` | `MmpSectionHeading` | Consistent section header with optional leading icon, Bengali title/subtitle, and trailing action slot. |
| `FilterSelect` / `MultiSelect` | `MmpSelectField` / `MmpMultiSelectField` | Searchable dropdown / bottom-sheet single- and multi-select fields for districts, divisions, services, and tags. |
| `FaqAccordion` | `MmpAccordion` | Expandable/collapsible animated card row for FAQs, help sections, and subscription details. |
| `RelativeTime` | `MmpRelativeTime` | Bengali relative time formatter (e.g., `৫ মিনিট আগে`, `গতকাল`) rendered safely from ISO timestamps. |
| `ProAccessGate` | `MmpProGate` | Reusable Pro-feature/tool gate overlay & inline banner showing remaining offline lease or upgrade CTA (`MmpBadge` + `MmpButton`). |

---

## 5. Edge-to-Edge, System Navigation Bar & Keyboard-Safe Modal Contract

Every screen, modal, bottom sheet, and fullscreen tool MUST handle dynamic system bars (3-button navigation bar vs. gesture navigation pill) and the soft keyboard (IME) cleanly:

1. **Activity & Manifest Baseline:**
   - `MainActivity` MUST call `enableEdgeToEdge()` before `setContent { ... }`.
   - `AndroidManifest.xml` MUST declare `android:windowSoftInputMode="adjustResize"` on `MainActivity`.
2. **Zero Hardcoded System Bar Heights:**
   - **NEVER** hardcode `24.dp`, `48.dp`, `56.dp`, or fixed bottom padding to clear status bars or navigation bars.
   - **ALWAYS** read reactive Compose `WindowInsets` (`statusBarsPadding()`, `navigationBarsPadding()`, `displayCutoutPadding()`, `imePadding()`, `safeDrawing`) so switching between 3-button navigation and gesture navigation dynamically adapts in real time with zero overlap, clipping, or dead gaps.
3. **Proper Inset Consumption (`MmpScreenScaffold`):**
   - Pass Scaffold `innerPadding` cleanly to content and apply `Modifier.consumeWindowInsets(innerPadding)` before any nested `imePadding()` so scrollable forms and lists never double-pad.
   - Bottom navigation bars / sticky CTAs apply `navigationBarsPadding()` (not fixed `dp`).
4. **Keyboard-Safe `MmpDialog` & `MmpConfirmationDialog`:**
   - Must configure `DialogProperties(decorFitsSystemWindows = false, usePlatformDefaultWidth = false)`.
   - Must wrap dialog surface content with `Modifier.safeDrawingPadding().imePadding().widthIn(max = 520.dp)` and an internal `verticalScroll(rememberScrollState())` body so text fields and action buttons remain visible and reachable when the soft keyboard opens on small screens.
5. **Keyboard-Safe `MmpBottomSheet`:**
   - Must wrap Material 3 `ModalBottomSheet` with `contentWindowInsets = { WindowInsets(0, 0, 0, 0) }` (or explicit `WindowInsets.navigationBars`) paired with internal `Modifier.navigationBarsPadding().imePadding()` and a scrollable body, preventing inputs from hiding behind the keyboard or CTAs from colliding with 3-button / gesture navigation bars.
6. **Fullscreen `MmpToolScaffold`:**
   - Interactive canvas / MapLibre view draws edge-to-edge behind system bars.
   - `MmpTopBar` applies `statusBarsPadding()` + `displayCutoutPadding()`.
   - `MmpFloatingDock` and `MmpResultsPill` apply `navigationBarsPadding()` + `imePadding()` so overlays clear both gesture pills and 3-button bars.
