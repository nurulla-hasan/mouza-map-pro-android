# SPEC: `tool-bontok` (Wave 2)

- **Module ID:** `tool-bontok`
- **Wave:** 2 — Fast Utility & Sheet Tools
- **Depends on:** `app-foundation` (`:core:common`, `:core:designsystem`)
- **Gradle Module:** `:feature:tool-bontok` (namespace `com.mouzamappro.feature.tool.bontok`)
- **Access Policy:** **100% Free & Offline** — no login required, no PRO subscription gate, no network/API/Room dependency (`filesDir` JSON persistence only).
- **Web Parity Reference (Strictly `new/web` only — NEVER read `old/app`):**
  - `new/web/src/features/bontok/types.ts`
  - `new/web/src/features/bontok/constants.ts`
  - `new/web/src/features/bontok/utils.ts`
  - `new/web/src/features/bontok/utils/bontokSnapshot.ts`
  - `new/web/src/features/bontok/utils/bontokFileName.ts`
  - `new/web/src/features/bontok/utils/bontokBackup.ts`
  - `new/web/src/features/bontok/utils/bontokPagination.ts`
  - `new/web/src/features/bontok/components/*`
  - `new/web/src/features/bontok/store/useBontokStore.ts`

---

## 1. Objective & Scope (Simple Mobile UX + 100% Web Parity)

Deliver the **জমি বণ্টক ও চিঠা শিট (`Bontok & Chitha Sheet Builder`)** for Mouza Map Pro Android in 100% Bengali (`bn-BD`):

1. **Assumptions:**
   - Web version has a desktop-wide A4 split viewport; on Android mobile phones, a complex desktop canvas is replaced with a **simple, clean 2-tab mobile workflow**:
     - Tab 1: **`তথ্য ও সারি` (`Editor`)** — Quick collapsible Mouza & Surveyor metadata card + live total summary strip (`মোট পরিমাণ` & `অংশ` in শতক) + readable card-based row list (edit, duplicate, move up/down, delete) + primary CTA `+ নতুন সারি যোগ করুন`.
     - Tab 2: **`চিঠা প্রিভিউ` (`Preview & Export`)** — Clean horizontally-scrollable A4 Chitha table preview (with Mouza header, total row, blank fill rows, signatures/seal footer), **A4 প্রিন্ট / PDF (`PrintManager`)**, **রিপোর্ট কপি / শেয়ার**, and **JSON ব্যাকআপ এক্সপোর্ট / রিস্টোর** (`v2` schema 100% compatible with web `.json` backups).
   - **Auto-Save:** Every metadata, column, row, or print-option edit auto-saves locally (debounced `300 ms`) to app private storage (`filesDir/bontok_sheet_v1.json`) and restores automatically on next open.
   - **Tools Hub Wiring:** Activate `"bontok-sheet"` in `ToolsTabContent` (`isActive = true, isProOnly = false`) with the `"ফ্রি"` badge (`BadgeVariant.Free`, `BadgeSize.Xs`) and 1-line title, routed via `ToolRoute.BontokSheet`.

---

## 2. Exact Commands

```powershell
# PowerShell (set JAVA_HOME before running Gradle)
$env:JAVA_HOME='C:\Users\golap\.jdks\jbr-21.0.11'
cd d:\PROJECTS\mouza-map-pro\app

# Unit tests (engine + ViewModel)
.\gradlew.bat :feature:tool-bontok:testDebugUnitTest :app:testDebugUnitTest

# Lint checks
.\gradlew.bat :feature:tool-bontok:lintDebug :app:lintDebug

# Install on connected ADB device
.\gradlew.bat :app:installDebug
```

---

## 3. Exact Constants, Schema & Area Math (1:1 `new/web` Parity)

### 3.1 Default Columns (`DEFAULT_BONTOK_COLUMNS` — 11 columns)

| `id` | `key` | `label` | `visible` | `widthPercent` |
|---|---|---|---|---|
| `sl` | `sl` | `ক্র. নং` | `true` | `5` |
| `deedNo` | `deedNo` | `দলিল নং` | `true` | `10` |
| `deedDate` | `deedDate` | `দলিল তাং` | `true` | `10` |
| `saKhatian` | `saKhatian` | `SA খং নং` | `true` | `8` |
| `mutationKhatian` | `mutationKhatian` | `খারিজ খং নং` | `true` | `9` |
| `dpKhatian` | `dpKhatian` | `ডিপি খং নং` | `true` | `8` |
| `formerDag` | `formerDag` | `পুরাতন দাগ` | `true` | `10` |
| `newDag` | `newDag` | `নতুন দাগ` | `true` | `10` |
| `landClass` | `landClass` | `রকম` | `true` | `8` |
| `totalArea` | `totalArea` | `মোট পরিমাণ` | `true` | `11` |
| `shareArea` | `shareArea` | `অংশ` | `true` | `11` |

### 3.2 `LAND_CLASS_CHIPS` (11 quick chips)
`["নাল", "ডাঙ্গা", "বাড়ি", "ভিটা", "ডোবা", "পুকুর", "পুকুর পাড়", "ধানী", "বাগান", "পতিত", "রাস্তা"]`

### 3.3 `BontokMetadata` & `BontokPrintOptions` Defaults
- `DEFAULT_BONTOK_METADATA`:
  - `mouza = ""`, `jlNo = ""`, `ownerName = ""`, `thana = ""`, `district = ""`, `tofshil = ""`, `surveyDate = ""` (populated with formatted `bn-BD` today date when hydrated cleanly if blank), `title = "জমি বণ্টক ও খতিয়ান-দাগ বিবরণী (চিঠা)"`, `surveyorName = ""`, `surveyorPhone = ""`.
- `DEFAULT_BONTOK_PRINT_OPTIONS`:
  - `density = BontokDensity.STANDARD`, `showSurveyorSign = true`, `showClientSign = true`, `showSealBox = false`, `showTotalRow = true`, `fillBlankRows = true`, `minRowsCount = 20` (clamped `1..60`), `pageBreakAfterRow = null` (or clamped `1..60`).
- `SAMPLE_BONTOK_METADATA` & `SAMPLE_BONTOK_ROWS` (6 rows): Exact parity with `new/web/src/features/bontok/constants.ts`.

### 3.4 Multi-Unit Area Parsing (`parseShotokValue`)
Matching `new/web/src/features/bontok/utils.ts`:
- Converts Bengali digits `০-৯` to ASCII `0-9`, strips thousands commas between digits `(\d),(?=\d)`.
- Splits by `\n` (multi-line support); for each trimmed non-empty line, extracts the **first** numeric quantity (`\d+(?:\.\d+)?`). If `> 0`, multiplies by unit factor:
  - Contains `"একর"` or `"acre"` -> `100.0`
  - Contains `"বিঘা"` or `"bigha"` -> `33.0`
  - Contains `"কাঠা"` or `"katha"` -> `1.65`
  - Contains `"অযুতাংশ"` or `"ojutangsho"` -> `0.01`
  - Default (`"শতক"` or unitless number) -> `1.0`
- Sums across lines and rounds to 3 decimal places (`round(total * 1000) / 1000.0`).
- `calculateColumnTotal(rows, key)`: sums `parseShotokValue(row.values[key])` across rows, rounded to 3 decimal places.
- `formatShotok(num)`: if `num <= 0` returns `""`, otherwise formats integer or up to 2 decimal digits trimmed of trailing zeros + `" শতক"` in Bengali digits (e.g. `273.0 -> "২৭৩ শতক"`, `10.5 -> "১০.৫ শতক"`).
- `computeColumnWidths(visibleCols)`: normalizes column weights (default weight `10.0` for custom/unset columns) so visible column percentages sum to `100%`.

### 3.5 JSON Backup Schema (`v2` + Legacy Support)
- **Export payload:**
  ```json
  {
    "version": 2,
    "appName": "Mouza Map Pro - Bontok Sheet",
    "exportedAt": "2026-12-09T...",
    "metadata": { ... },
    "columns": [ ... ],
    "rows": [ ... ],
    "printOptions": { ... },
    "isRestored": false
  }
  ```
- **Import guard (`MAX_BACKUP_BYTES = 2 * 1024 * 1024`):** Rejects files `> 2 MB` with `"ব্যাকআপ ফাইলের আকার ২ মেগাবাইটের বেশি হতে পারবে না।"`, invalid JSON with `"ফাইলের তথ্য পড়া যায়নি"` / clear Bengali message, and supports `state`-wrapped payloads or legacy `BontokBackupPayload` normalization (`normalizeSnapshot`).
- **Filename (`buildBontokFileName`):** `[ownerName]_[mouza]_[jlNo][_restore]_YYYY-MM-DD` (fallback `"চিঠা_বণ্টক"` if owner/mouza/jlNo are all blank, sanitizing filesystem-unsafe characters).

---

## 4. Module & Package Structure (`:feature:tool-bontok`)

```text
feature/tool-bontok/
├── build.gradle.kts
└── src/
    ├── main/kotlin/com/mouzamappro/feature/tool/bontok/
    │   ├── engine/                        # Pure Kotlin — ZERO Android/Compose imports
    │   │   ├── BontokModels.kt
    │   │   ├── BontokConstants.kt
    │   │   ├── BontokAreaCalculator.kt
    │   │   ├── BontokBackupCodec.kt
    │   │   └── BontokReportFormatter.kt
    │   ├── data/
    │   │   └── BontokLocalStorage.kt      # Context.filesDir JSON persistence (kotlinx-serialization)
    │   └── presentation/
    │       ├── BontokViewModel.kt         # HiltViewModel + debounced auto-save + UDF effects
    │       ├── BontokScreen.kt            # ScreenScaffold + TopBar + 2-tab switch + sheets/dialogs
    │       ├── BontokEditorSection.kt     # Collapsible metadata card, KPI totals, row cards, empty state
    │       ├── BontokRowSheet.kt          # ModalBottomSheet to add/edit row + Save & Next + Land class chips
    │       ├── BontokPreviewSection.kt    # Chitha A4 preview table + Print/PDF, Copy/Share, JSON backup/restore
    │       └── BontokSettingsSheet.kt     # Column visibility/add/rename/delete/reset + Print/Signature options + Clear confirm
    └── test/kotlin/com/mouzamappro/feature/tool/bontok/
        ├── engine/
        │   ├── BontokAreaCalculatorTest.kt
        │   ├── BontokBackupCodecTest.kt
        │   └── BontokReportFormatterTest.kt
        └── presentation/
            └── BontokViewModelTest.kt
```

### Engine API Contract (`engine/`)
- **`BontokModels.kt`:** `@Serializable` data classes & enums (`BontokDensity`, `BontokColumn`, `BontokRow`, `BontokMetadata`, `BontokPrintOptions`, `BontokSheetSnapshot`, `BontokBackupEnvelope`).
- **`BontokConstants.kt`:** `DEFAULT_BONTOK_COLUMNS`, `LAND_CLASS_CHIPS`, `DEFAULT_BONTOK_METADATA`, `DEFAULT_BONTOK_PRINT_OPTIONS`, `SAMPLE_BONTOK_METADATA`, `SAMPLE_BONTOK_ROWS`, `COLUMN_PLACEHOLDERS`.
- **`BontokAreaCalculator.kt`:** Pure Kotlin `object` with `parseShotokValue`, `calculateColumnTotal`, `formatShotok`, `computeColumnWidths`, and `formatBengaliDigits`/`toAsciiDigits` helpers using exact parity rules above.
- **`BontokBackupCodec.kt`:** Pure Kotlin JSON codec using `kotlinx.serialization.json.Json { ignoreUnknownKeys = true; encodeDefaults = true; prettyPrint = true }` supporting:
  - `encodeBackupJson(snapshot, exportedAtIso)` -> `v2` JSON string
  - `decodeBackupJson(rawJson, fallbackDate)` -> `Result<BontokSheetSnapshot>` (normalizing wrapped `state`, `v1`/`v2` payloads, clamping `minRowsCount`/`pageBreakAfterRow`, normalizing numeric/string cell values, guaranteeing valid fallback columns)
  - `buildBontokFileName(metadata, isRestored, dateStr)`
- **`BontokReportFormatter.kt`:**
  - `formatPlainTextReport(snapshot)`: Clean Bengali plain-text summary (মৌজা তথ্য, সকল সারি ক্রমিকসহ, মোট পরিমাণ ও অংশ) for `ClipboardManager` & `Intent.ACTION_SEND`.
  - `buildPrintableHtml(snapshot)`: Clean A4 portrait HTML/CSS document with Bengali typography, table headers, visible columns normalized via `computeColumnWidths`, optional total row (`showTotalRow`), blank row padding (`fillBlankRows` up to `minRowsCount`), page breaks (`pageBreakAfterRow`), and signature/seal footer (`showSurveyorSign`, `showClientSign`, `showSealBox`) for Android `PrintManager` + `WebView` A4 print/PDF export!

---

## 5. Locked UI/UX & Design System Rules

1. **Simple 2-Tab Mobile Flow (`BontokScreen.kt`):**
   - `ScreenScaffold` with `TopBar` (`"জমি বণ্টক ও চিঠা"`, subtitle `"খতিয়ান-দাগ চিঠা ও প্রিন্ট"`, back arrow, and compact trailing actions: **Settings** icon button -> `BontokSettingsSheet` + **Load Sample** / **More** when needed).
   - Single compact 2-tab pill toggle at the top (`তথ্য ও সারি` | `চিঠা প্রিভিউ`) styled cleanly with `colors.secondary` track + `colors.card` active thumb (`CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified)`).
2. **Easy Editor UX (`BontokEditorSection.kt` + `BontokRowSheet.kt`):**
   - **Collapsible Metadata Card:** Shows compact summary line when collapsed (e.g., `"মৌজা: দাড়াইল · মালিক: জামান · জে.এল: ১৭৪"` or `"মৌজা ও মালিকের তথ্য যোগ করুন"`); expands inline for Mouza, JL No, Thana, District, Owner/Sharik, Tofshil, Date, Title, Surveyor Name & Phone using `core:designsystem` `Input`.
   - **Live Summary Strip:** Compact 2-column KPI bar (`সারি / দাগ: Nটি`, `মোট জমি: X শতক`, `অংশ: Y শতক`).
   - **Clean Row List:**
     - Empty state: Friendly Bengali `Card` with `"নমুনা ডাটা লোড করুন"` and `"+ প্রথম সারি যোগ করুন"` buttons.
     - Populated rows: Compact outlined cards showing Serial pill (`ক্র. ১`), `নতুন দাগ` / `পুরাতন দাগ`, `দলিল নং` / `খতিয়ান`, `রকম` badge, `মোট` & `অংশ` values, plus compact icon actions (Edit, Up, Down, Duplicate, Delete) + warning pill if `shareArea > totalArea`!
   - **Bottom Sheet Row Editor (`BontokRowSheet.kt`):**
     - Uses `ModalBottomSheet` (`WindowInsets` & `imePadding()` safe).
     - Live warning banner if `shareArea > totalArea` (`"অংশের পরিমাণ মোট পরিমাণের চেয়ে বেশি হতে পারবে না"` — soft warning matching web).
     - Interactive `রকম` quick chips (`LAND_CLASS_CHIPS`) above the `রকম` input for 1-tap fill.
     - Action bar: `সংরক্ষণ করুন` (Primary) + `সংরক্ষণ ও পরের সারি` (Outline — adds/advances cleanly like web!).
3. **Preview, Print & Backup (`BontokPreviewSection.kt`):**
   - Clean paper-styled (`colors.sheetPaper`, `colors.sheetBorder`, `colors.sheetInk`) Chitha card inside `horizontalScroll(rememberScrollState())` so narrow phones never squash table columns, showing Mouza header block, table with total row + blank rows, and signature/seal footer.
   - Quick action buttons:
     - `A4 প্রিন্ট / PDF` (`WebView` offscreen -> `PrintManager.print(...)`)
     - `কপি` & `শেয়ার`
     - `ব্যাকআপ (JSON)` (`ActivityResultContracts.CreateDocument("application/json")`) & `রিস্টোর` (`ActivityResultContracts.OpenDocument()`)
4. **Consistent Compact shadcn Sizing (STRICT):**
   - Use `:core:designsystem` `ui.*` & `common.*` (`Button`, `Input`, `Card`, `Badge`, `Switch`, `ConfirmationModal`, `TopBar`).
   - Wrap compact custom pills/chips in `CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified)`. Never chain `.defaultMinSize(minHeight = 48.dp)` onto compact controls.
   - Single-line labels with `maxLines = 1, overflow = TextOverflow.Ellipsis` on buttons, badges, tabs, and tool titles.

---

## 6. Swarm Slice Breakdown

### Slice 9.1 — Pure-Kotlin `:feature:tool-bontok` Engine + Unit Tests (`@bontok-engine`)
- Add `:feature:tool-bontok` to `d:\PROJECTS\mouza-map-pro\app\settings.gradle.kts` (`include(":feature:tool-bontok")`).
- Create `d:\PROJECTS\mouza-map-pro\app\feature\tool-bontok\build.gradle.kts` (`alias(libs.plugins.mmp.android.feature)` + `kotlinx-serialization-json` + `:core:common` + `:core:designsystem` + test libs).
- Implement all 5 pure-Kotlin files in `engine/`: `BontokModels.kt`, `BontokConstants.kt`, `BontokAreaCalculator.kt`, `BontokBackupCodec.kt`, `BontokReportFormatter.kt`.
- Write comprehensive JVM unit tests: `BontokAreaCalculatorTest.kt`, `BontokBackupCodecTest.kt`, `BontokReportFormatterTest.kt`.
- Verify: `.\gradlew.bat :feature:tool-bontok:testDebugUnitTest :feature:tool-bontok:lintDebug`.

### Slice 9.2 — Storage, ViewModel, Compose UI & `:app` Wiring (`@bontok-ui`)
- Implement `data/BontokLocalStorage.kt` (`filesDir/bontok_sheet_v1.json` read/write).
- Implement `presentation/BontokViewModel.kt` + `BontokViewModelTest.kt`.
- Implement Compose UI (`BontokScreen.kt`, `BontokEditorSection.kt`, `BontokRowSheet.kt`, `BontokPreviewSection.kt`, `BontokSettingsSheet.kt`) strictly obeying Light/Dark theme tokens & compact shadcn sizing + native Android Print/PDF + SAF JSON export/import (`<= 2 MB` check).
- Wire into `:app`:
  - `app/build.gradle.kts`: `implementation(projects.feature.toolBontok)`
  - `AppTabRoute.kt`: `ToolRoute.BontokSheet`
  - `ToolsTabContent.kt`: `"bontok-sheet"` -> `isActive = true, isProOnly = false` (displays `"ফ্রি"` `BadgeSize.Xs` badge & 1-line title)
  - `MmpAppShell.kt`: register `ToolRoute.BontokSheet` composable entry + wire Home `টুলস` shortcut `"বণ্টক ও চিঠা"` (`HomeTabContent.kt` if mapped)
- Verify: `.\gradlew.bat :feature:tool-bontok:testDebugUnitTest :feature:tool-bontok:lintDebug :app:testDebugUnitTest :app:lintDebug :app:assembleDebug`.

---

## 7. Boundaries

- **Always do:** Keep `engine/` 100% pure Kotlin; run `:feature:tool-bontok:testDebugUnitTest :feature:tool-bontok:lintDebug :app:testDebugUnitTest :app:lintDebug` before completion; preserve Light/Dark + `sheet*` token parity; keep Bengali labels accurate.
- **Ask first:** Changing backup JSON schema version away from `v2`, adding third-party PDF libraries (use built-in Android `PrintManager` + `WebView` instead), or committing/pushing to Git.
- **Never do:** Read or reference `d:\PROJECTS\mouza-map-pro\old\app`, add Room/network dependencies to `:feature:tool-bontok`, commit `app/local.properties`, or inflate `Button`/`Badge` padding to `48.dp`.
