# SPEC: `tool-unit-converter` (Wave 2)

- **Module ID:** `tool-unit-converter`
- **Wave:** 2 — Fast Utility & Sheet Tools
- **Depends on:** `app-foundation` (`:core:common`, `:core:designsystem`)
- **Gradle Module:** `:feature:tool-unit-converter` (namespace `com.mouzamappro.feature.tool.unitconverter`)
- **Access Policy:** **100% Free & Offline** — no login required, no PRO subscription gate, no network/API/Room dependency.
- **Web Parity Reference (Strictly `new/web` only — NEVER read `old/app`):**
  - `new/web/src/features/unit-converter/types.ts`
  - `new/web/src/features/unit-converter/constants.ts`
  - `new/web/src/features/unit-converter/utils/conversionEngine.ts`
  - `new/web/src/features/unit-converter/utils/khatianShareToLand.ts`
  - `new/web/src/features/unit-converter/utils/surveyorChainCalc.ts`
  - `new/web/src/features/unit-converter/utils/reportFormatter.ts`
  - `new/web/src/features/unit-converter/utils/__tests__/unitConverter.test.ts`
  - `new/web/src/features/unit-converter/components/*`
  - `new/web/src/app/(shell)/(private)/tools/unit-converter/_components/unit-converter-workspace.tsx`

---

## 1. Objective & Scope

Deliver the complete **জমির একক রূপান্তর ও পরিমাপ প্ল্যাটফর্ম (`Unit Converter`)** for Mouza Map Pro Android in 100% Bengali (`bn-BD`):

1. **৪টি রূপান্তর মোড (`ConverterMode`):**
   - `ALL_IN_ONE` (**এক নজরে সকল একক**) — একক ও পরিমাণ ইনপুট, ৮টি কুইক প্রিসেট বাটন, ৪টি কালার-কোডেড KPI কার্ড (`শতক`, `কাঠা`, `বিঘা`, `একর`), ১৬টি ক্ষেত্রফল এককের পূর্ণাঙ্গ রূপান্তর সারণি (যেকোনো সারিতে ট্যাপ করে সক্রিয় একক বদল + এক ক্লিকে মান কপি), এবং সম্পূর্ণ বিবরণী ক্লিপবোর্ড কপি ও অ্যান্ড্রয়েড শেয়ার শিট (`Intent.ACTION_SEND`)।
   - `PAIR` (**ডুয়াল একক রূপান্তর**) — ক্ষেত্রফল (`AREA`) ও দৈর্ঘ্য (`LENGTH`) সুইচার, দুটি এককের মধ্যে সরাসরি রূপান্তর, ওয়ান-ট্যাপ সোয়্যাপ (`Swap`), কপি বাটন, এবং `1, 2, 5, 10, 20, 50, 100` গুণিতক সারণি।
   - `KHATIAN` (**খতিয়ান হিস্যা ➔ শতক**) — দাগের মোট জমি ও একক + ৫টি ঐতিহ্যবাহী হিস্যা ফিল্ড (`আনা` `0..16`, `গণ্ডা` `0..19`, `কড়া` `0..3`, `ক্রান্তি` `0..2`, `তিল` `0..19`, মোট `76,800` তিল = ১৬ আনা), প্রাপ্য শতক/বর্গফুট/কাঠা/শতকরা হার KPI কার্ড, বাংলা হিস্যা বিবরণী ও কপি/শেয়ার।
   - `SURVEYOR` (**সার্ভেয়ার চেইন পরিমাপ**) — পরিমাপের মাধ্যম নির্বাচন (`লিংক / কড়ি`, `ফুট`, `হাত`), গড় দৈর্ঘ্য ও গড় প্রস্থ থেকে তাৎক্ষণিক `শতক`, `কাঠা`, `ছটাক`, `বিঘা`, `একর`, `বর্গ লিংক` ও `বর্গফুট` হিসাব ও কপি/শেয়ার।
2. **ভূমি পরিমাপ ও রূপান্তর নির্দেশিকা (`UnitCheatsheetGuide`):**
   - ৪ সেকশনের কল্যাপ্সিবল অ্যাকর্ডিয়ন গাইড (জাতীয় প্রমিত ক্ষেত্রফল, আমিন/গুন্টার চেইন-লিংক সূত্র, আঞ্চলিক কানি-কেদার-পাখী, এবং খতিয়ান আনা-গণ্ডা-কড়া-ক্রান্তি-তিল স্কেল)।
3. **`টুলস` ট্যাব হাব ও হোম শর্টকাট ওয়্যারিং:**
   - `:app` এর `MmpAppShell` থেকে প্লেসহোল্ডার `TabPlaceholderContent` সরিয়ে কমপ্যাক্ট ১১-টুলের হাব (`ToolsTabContent`) যুক্ত করা, যেখানে `একক রূপান্তর` (`টুলস` হাব ও `হোম` কুইক অ্যাকশন উভয় জায়গা থেকে) সরাসরি `ToolRoute.UnitConverter` স্ক্রিনে ওপেন হবে (অন্য ১০টি টুল স্পষ্টভাবে Wave 2/3 রোডম্যাপ অনুযায়ী স্কেলযোগ্য)।

---

## 2. Exact Conversion Tables & Math Constants

### 2.1 Area Units (`AreaUnitKey` — ১৬টি একক, বেস = বর্গফুট `toSqFt`)

| `key` | `labelBn` | `labelEn` | `toSqFt` | `category` | `descriptionBn` |
|---|---|---|---|---|---|
| `SHOTOK` | `শতক (Decimal)` | `Decimal / Shotok` | `435.6` | `STANDARD` | `১ শতক = ৪৩৫.৬ বর্গফুট = ১০০ অজুতাংশ` |
| `KATHA` | `কাঠা` | `Katha` | `720.0` | `STANDARD` | `১ কাঠা = ৭২০ বর্গফুট = ১.৬৫২৮ শতক` |
| `BIGHA` | `বিঘা (প্রমিত)` | `Bigha (Standard)` | `14400.0` | `STANDARD` | `১ বিঘা = ২০ কাঠা = ১৪,৪০০ বর্গফুট = ৩৩.০৬ শতক` |
| `ACRE` | `একর` | `Acre` | `43560.0` | `STANDARD` | `১ একর = ১০০ শতক = ৩ বিঘা ৮ ছটাক` |
| `SQFT` | `বর্গফুট` | `Square Feet` | `1.0` | `STANDARD` | `আন্তর্জাতিক বর্গফুট` |
| `SQM` | `বর্গমিটার` | `Square Meter` | `10.7639` | `STANDARD` | `১ বর্গমিটার = ১০.৭৬৩৯ বর্গফুট` |
| `SQYARD` | `বর্গগজ` | `Square Yard` | `9.0` | `STANDARD` | `১ বর্গগজ = ৯ বর্গফুট` |
| `HECTARE` | `হেক্টর` | `Hectare` | `107639.1` | `STANDARD` | `১ হেক্টর = ২.৪৭ একর = ২৪৭.১ শতক` |
| `CHHATAK` | `ছটাক` | `Chhatak` | `45.0` | `CADASTRAL` | `১ ছটাক = ৪৫ বর্গফুট (১৬ ছটাক = ১ কাঠা)` |
| `GONDA_AREA` | `গণ্ডা (জমি)` | `Gonda (Land)` | `871.2` | `CADASTRAL` | `১ গণ্ডা জমি = ২ শতক = ৮৭১.২ বর্গফুট` |
| `OJUTANGSHO` | `অজুতাংশ` | `Ojutangsho` | `4.356` | `CADASTRAL` | `১ শতক = ১০০ অজুতাংশ (৪.৩৫৬ বর্গফুট)` |
| `SQLINK` | `বর্গ লিংক (কড়ি)` | `Square Link` | `0.4356` | `SURVEYOR` | `১,০০০ বর্গ লিংক = ১ শতক` |
| `SQCHAIN` | `বর্গ চেইন (শিকল)` | `Square Chain` | `4356.0` | `SURVEYOR` | `১ বর্গ চেইন = ১০ শতক` |
| `KANI_STD` | `কানি (চট্টগ্রাম/নোয়াখালী)` | `Kani (40 Shotok)` | `17424.0` | `REGIONAL` | `১ প্রমিত কানি = ২০ গণ্ডা = ৪০ শতক` |
| `KEDAR` | `কেদার (সিলেট)` | `Kedar (Sylhet 33 Shotok)` | `14374.8` | `REGIONAL` | `১ কেদার = ৩৩ শতক (১ কানি = ১২ কেদার)` |
| `PAKHI` | `পাখী (ময়মনসিংহ/টাঙ্গাইল)` | `Pakhi (30 Shotok)` | `13068.0` | `REGIONAL` | `১ পাখী = ৩০ শতক (কাঁচা বিঘা)` |

### 2.2 Length Units (`LengthUnitKey` — ১১টি একক, বেস = ফুট `toFeet`)

| `key` | `labelBn` | `labelEn` | `toFeet` | `category` | `descriptionBn` |
|---|---|---|---|---|---|
| `INCH` | `ইঞ্চি` | `Inch` | `1.0 / 12.0` | `STANDARD` | `১ ফুট = ১২ ইঞ্চি` |
| `FOOT` | `ফুট` | `Foot` | `1.0` | `STANDARD` | `১ ফুট = ১২ ইঞ্চি` |
| `GAJ` | `গজ (Yard)` | `Yard` | `3.0` | `STANDARD` | `১ গজ = ৩ ফুট = ৩৬ ইঞ্চি` |
| `METER` | `মিটার` | `Meter` | `3.28084` | `STANDARD` | `১ মিটার = ৩.২৮০৮৪ ফুট` |
| `HAAT` | `হাত` | `Haat` | `1.5` | `CADASTRAL` | `১ হাত = ১৮ ইঞ্চি = ১.৫ ফুট` |
| `GIRA` | `গিরা` | `Gira` | `0.1875` | `CADASTRAL` | `১ গিরা = ২.২৫ ইঞ্চি (১ গজ = ১৬ গিরা)` |
| `LINK` | `লিংক (কড়ি)` | `Gunter Link` | `0.66` | `CADASTRAL` | `১ লিংক = ৭.৯২ ইঞ্চি = ০.৬৬ ফুট` |
| `CHAIN` | `চেইন (শিকল)` | `Gunter Chain` | `66.0` | `CADASTRAL` | `১ শিকল = ১০০ লিংক = ৬৬ ফুট = ২২ গজ = ৪৪ হাত` |
| `RASHI` | `রশি` | `Rashi` | `132.0` | `CADASTRAL` | `১ রশি = ২ শিকল = ১৩২ ফুট = ৮৮ হাত` |
| `KILOMETER` | `কিলোমিটার` | `Kilometer` | `3280.84` | `STANDARD` | `১ কিলোমিটার = ১,০০০ মিটার` |
| `MILE` | `মাইল` | `Mile` | `5280.0` | `STANDARD` | `১ মাইল = ৫,২৮০ ফুট = ৮০ শিকল = ১,৭৬০ গজ` |

### 2.3 Quick Presets (`QUICK_PRESETS`) & Multiplier Steps
- `QUICK_PRESETS` (৮টি):
  1. `"১ শতক"` -> `1.0`, `SHOTOK`
  2. `"৫ শতক"` -> `5.0`, `SHOTOK`
  3. `"১০ শতক"` -> `10.0`, `SHOTOK`
  4. `"১ কাঠা"` -> `1.0`, `KATHA`
  5. `"৫ কাঠা"` -> `5.0`, `KATHA`
  6. `"১ বিঘা (৩৩.০৬ শতক)"` -> `1.0`, `BIGHA`
  7. `"১০০ শতক (১ একর)"` -> `100.0`, `SHOTOK`
  8. `"৪০ শতক (১ কানি)"` -> `40.0`, `SHOTOK`
- `PAIR_MULTIPLIER_STEPS = listOf(1, 2, 5, 10, 20, 50, 100)`
- `TOTAL_TIL_IN_16_ANNA = 76_800`

---

## 3. Pure-Kotlin Engine API (`com.mouzamappro.feature.tool.unitconverter.engine`)

All math & formatting classes live strictly in pure Kotlin (`java.*` / Kotlin stdlib only, zero Android framework / Compose imports) so they run deterministically in JVM unit tests and can be reused by Wave 2/3 tools later if needed.

### 3.1 `UnitConverterModels.kt`
- `enum class ConverterMode(val labelBn: String)` -> `ALL_IN_ONE`, `PAIR`, `KHATIAN`, `SURVEYOR`
- `enum class UnitCategory(val labelBn: String)` -> `AREA`, `LENGTH`
- `enum class AreaUnitCategory(val badgeLabelBn: String)` -> `STANDARD` (`"জাতীয় প্রমিত"`), `SURVEYOR` (`"সার্ভেয়ার চেইন"`), `CADASTRAL` (`"ক্যাডাস্ট্রাল"`), `REGIONAL` (`"আঞ্চলিক মান"`)
- `enum class LengthUnitCategory(val badgeLabelBn: String)` -> `STANDARD`, `CADASTRAL`
- `enum class AreaUnitKey` (16 keys above)
- `enum class LengthUnitKey` (11 keys above)
- `data class AreaUnitDef(val key: AreaUnitKey, val labelBn: String, val labelEn: String, val toSqFt: Double, val category: AreaUnitCategory, val descriptionBn: String)`
- `data class LengthUnitDef(val key: LengthUnitKey, val labelBn: String, val labelEn: String, val toFeet: Double, val category: LengthUnitCategory, val descriptionBn: String)`
- `data class ConvertedAreaResult(val unit: AreaUnitDef, val value: Double, val formattedBn: String, val formattedEn: String)`
- `data class ConvertedLengthResult(val unit: LengthUnitDef, val value: Double, val formattedBn: String, val formattedEn: String)`
- `data class QuickPreset(val labelBn: String, val amount: Double, val unit: AreaUnitKey)`
- `data class KhatianShareInput(val totalLand: Double = 100.0, val unit: AreaUnitKey = AreaUnitKey.SHOTOK, val anna: Int = 8, val gonda: Int = 0, val kora: Int = 0, val kranti: Int = 0, val til: Int = 0)`
- `data class KhatianShareResult(val totalTil: Int, val shareFraction: Double, val sharePercentage: Double, val annaDescription: String, val ownerLandInShotok: Double, val ownerLandInSqFt: Double, val ownerLandInKatha: Double, val ownerLandInSelectedUnit: Double)`
- `enum class SurveyorChainUnitType(val buttonLabelBn: String, val unitLabelBn: String)` -> `LINK("লিংক / কড়ি (Chain Link)", "লিংক (কড়ি)")`, `FOOT("ফুট (Feet)", "ফুট")`, `HAAT("হাত (Haat)", "হাত")`
- `data class SurveyorChainInput(val length: Double = 100.0, val width: Double = 50.0, val unitType: SurveyorChainUnitType = SurveyorChainUnitType.LINK)`
- `data class SurveyorChainResult(val totalSqFeet: Double, val totalSqLinks: Double, val shotok: Double, val katha: Double, val chhatak: Double, val bigha: Double, val acre: Double)`
- `data class MultiplierStepResult(val multiple: Int, val convertedValue: Double, val formattedBn: String)`

### 3.2 `UnitNumberFormatter.kt`
- `toBnDigits(raw: String): String`, `toBnDigits(number: Number): String` (delegates to or stays consistent with `BengaliNumberFormatter.toBengaliDigits`)
- `normalizeBnDigits(raw: String): String` (`০-৯` -> `0-9`)
- `parseBnEnNumber(raw: String, integer: Boolean = false): Double` (delegates to `BengaliNumberFormatter.parseBnEnNumber` — strips non-numeric chars, returns `0.0` on empty/NaN/negative)
- `formatEnValue(value: Double, maxDecimals: Int = 4): String`:
  - If `!value.isFinite()`: return `"0"`
  - Normalize `-0.0` -> `0.0`
  - If `abs(value) >= 1_000_000_000.0`: format scientific with 4 fraction digits matching JS `toExponential(4)` (`"%.4e"` formatted cleanly, lowercase `e+` normalized)
  - Otherwise format with `Locale.US` grouping commas (`###,##0` with up to `maxDecimals` fractional digits, no trailing fractional zeros).
- `formatBnValue(value: Double, maxDecimals: Int = 4): String`:
  - Calls `formatEnValue(value, maxDecimals)` and converts digits `0-9` -> `০-৯`.

### 3.3 `ConversionEngine.kt`
- `convertAreaToAll(amount: Double, fromKey: AreaUnitKey): List<ConvertedAreaResult>`
  - `validAmount = if (!amount.isFinite()) 0.0 else amount`
  - `baseSqFt = validAmount * fromDef.toSqFt`
  - Maps `AREA_UNIT_LIST` -> `baseSqFt / targetUnit.toSqFt`
- `convertAreaPair(amount: Double, fromKey: AreaUnitKey, toKey: AreaUnitKey): Double`
  - `(validAmount * fromDef.toSqFt) / toDef.toSqFt`
- `convertLengthPair(amount: Double, fromKey: LengthUnitKey, toKey: LengthUnitKey): Double`
  - `(validAmount * fromDef.toFeet) / toDef.toFeet`
- `convertLengthToAll(amount: Double, fromKey: LengthUnitKey): List<ConvertedLengthResult>`
- `buildAreaMultiplierTable(fromKey: AreaUnitKey, toKey: AreaUnitKey, steps: List<Int> = PAIR_MULTIPLIER_STEPS): List<MultiplierStepResult>`
- `buildLengthMultiplierTable(fromKey: LengthUnitKey, toKey: LengthUnitKey, steps: List<Int> = PAIR_MULTIPLIER_STEPS): List<MultiplierStepResult>`

### 3.4 `KhatianShareCalculator.kt`
- `calculateKhatianShareToLand(input: KhatianShareInput): KhatianShareResult`:
  - Sanitize inputs: non-finite `totalLand` -> `0.0`, negative values clamped to `0` (`max(0, ...)`).
  - `totalTil = anna * 4800 + gonda * 240 + kora * 60 + kranti * 20 + til`
  - `shareFraction = totalTil.toDouble() / TOTAL_TIL_IN_16_ANNA`
  - `sharePercentage = shareFraction * 100.0`
  - `totalPlotSqFt = safeTotalLand * unitDef.toSqFt`
  - `ownerLandInSqFt = totalPlotSqFt * shareFraction`
  - `ownerLandInShotok = ownerLandInSqFt / 435.6`
  - `ownerLandInKatha = ownerLandInSqFt / 720.0`
  - `ownerLandInSelectedUnit = ownerLandInSqFt / unitDef.toSqFt`
  - `annaDescription`: join non-zero `"${toBnDigits(anna)} আনা"`, `"${toBnDigits(gonda)} গণ্ডা"`, `"${toBnDigits(kora)} কড়া"`, `"${toBnDigits(kranti)} ক্রান্তি"`, and `"${toBnDigits(til)} তিল"` (include `তিল` whenever `til > 0 || parts.isEmpty()`).

### 3.5 `SurveyorChainCalculator.kt`
- `calculateSurveyorChainArea(input: SurveyorChainInput): SurveyorChainResult`:
  - `validLength = if (input.length.isFinite()) maxOf(0.0, input.length) else 0.0`
  - `validWidth = if (input.width.isFinite()) maxOf(0.0, input.width) else 0.0`
  - `LINK`: `totalSqLinks = validLength * validWidth`, `totalSqFeet = totalSqLinks * 0.4356`
  - `FOOT`: `totalSqFeet = validLength * validWidth`, `totalSqLinks = totalSqFeet / 0.4356`
  - `HAAT`: `totalSqFeet = validLength * validWidth * 2.25`, `totalSqLinks = totalSqFeet / 0.4356`
  - `shotok = totalSqFeet / 435.6`, `katha = totalSqFeet / 720.0`, `chhatak = totalSqFeet / 45.0`, `bigha = totalSqFeet / 14400.0`, `acre = totalSqFeet / 43560.0`

### 3.6 `UnitReportFormatter.kt`
- `generateAllInOneReport(inputValue: Double, inputUnitLabelBn: String, results: List<ConvertedAreaResult>, dateLabelBn: String): String` (matches `reportFormatter.ts` header, numbered 16 units, key formulas, footer link `https://mouzamappro.com/tools/unit-converter`)
- `generatePairReport(amount: Double, fromLabelBn: String, result: Double, toLabelBn: String): String`
- `generateKhatianReport(input: KhatianShareInput, unitLabelBn: String, result: KhatianShareResult): String`
- `generateSurveyorChainReport(input: SurveyorChainInput, unitLabelBn: String, result: SurveyorChainResult): String`

---

## 4. UI & Navigation Architecture (Slice 7.2)

- **ViewModel (`UnitConverterViewModel`):**
  - Pure reactive `StateFlow<UnitConverterUiState>` managing active `ConverterMode`, per-tab inputs/units, live derived outputs (`allResults`, `pairResult`, `pairSteps`, `khatianResult`, `surveyorResult`), active-tab reset (`onResetCurrentTab()`), and one-shot `Channel` effects for Snackbar feedback & Android Share Sheet launch.
  - Because `unit-converter` is 100% deterministic offline math, it does not need network/Room injections; `@HiltViewModel` can still be used (zero-arg constructor or `@Inject constructor()`) so `hiltViewModel()` works uniformly with the rest of the app.
- **UI Layout (`UnitConverterScreen.kt` + focused tab composables under `presentation/`):**
  - Built strictly with Design System v2 (`TopBar`, `PageWrapper` / `LazyColumn` non-sticky scrolling, `Card`, `Field` + `FieldLabel`, `BengaliNumericInput`, `Select`, `Button`, `Badge`, `Accordion`, `MmpTheme.colors.*`, `MmpSpacing.*`, `MmpRadius.*`, zero hardcoded hex colors).
  - Top bar with back button, `"একক রূপান্তর"` title, and `"রিসেট"` action button.
  - Compact scrollable mode selector tabs (`এক নজরে সকল একক`, `ডুয়াল রূপান্তর`, `খতিয়ান হিস্যা`, `সার্ভেয়ার চেইন`) using semantic accents (`primary`, `blueprint`, `clay`, `plum`).
  - `ALL_IN_ONE` uses a compact 2×2 grid for the 4 KPI cards, horizontally scrollable `UnitQuickPresets` pills, and mobile-friendly clickable rows in the 16-unit table (unit Bengali/English label + category `Badge` + tabular `monoValue` result + compact copy `IconButton`).
  - Both **কপি** (Android `ClipboardManager` via `LocalClipboardManager`) and **শেয়ার** (`Intent.ACTION_SEND`) supported cleanly for reports.
  - Cheatsheet guide at bottom using `ui.Accordion`.
- **`:app` Navigation 3 Integration:**
  - `AppTabRoute.kt`: add `@Serializable sealed interface ToolRoute : NavKey` with `@Serializable data object UnitConverter : ToolRoute` and update `isSubRoute()`.
  - `ToolsTabContent.kt`: compact, multi-accent Wave 2/3 Tools Directory replacing `TabPlaceholderContent` inside `AppTabRoute.ToolsTab`, highlighting available tools (`একক রূপান্তর` — **ফ্রি / অফলাইন**) and upcoming tools (`বণ্টক`, `নকশা শিট`, `জমি পরিমাপ`, `সরজমিন মাপ`, etc. with clean badges).
  - `HomeTabContent.kt` & `MmpAppShell.kt`: add/wire `একক রূপান্তর` entry from both `হোম` and `টুলস` tabs directly to `ToolRoute.UnitConverter`.

---

## 5. Slice Breakdown & Acceptance Criteria

### Slice 7.1 — Gradle Module, Pure-Kotlin Engine & JVM Unit Tests
- **Files:**
  - `settings.gradle.kts` (include `:feature:tool-unit-converter`)
  - `feature/tool-unit-converter/build.gradle.kts` (library + compose + hilt + ksp matching `:feature:calculation`, depending only on `:core:common`, `:core:designsystem`)
  - `feature/tool-unit-converter/src/main/kotlin/com/mouzamappro/feature/tool/unitconverter/engine/`:
    - `UnitConverterModels.kt`
    - `UnitConverterConstants.kt`
    - `UnitNumberFormatter.kt`
    - `ConversionEngine.kt`
    - `KhatianShareCalculator.kt`
    - `SurveyorChainCalculator.kt`
    - `UnitReportFormatter.kt`
  - `feature/tool-unit-converter/src/test/kotlin/com/mouzamappro/feature/tool/unitconverter/engine/`:
    - `UnitNumberFormatterTest.kt`
    - `ConversionEngineTest.kt`
    - `KhatianShareCalculatorTest.kt`
    - `SurveyorChainCalculatorTest.kt`
    - `UnitReportFormatterTest.kt`
- **Verification:**
  - `.\gradlew.bat :feature:tool-unit-converter:testDebugUnitTest :feature:tool-unit-converter:lintDebug`
  - All tests from `new/web/.../unitConverter.test.ts` plus edge cases (`NaN`, `Infinity`, negative values, regional units `kani_std`/`kedar`/`pakhi`, all 11 length units, `toBnDigits`/`normalizeBnDigits`/`parseBnEnNumber`, large scientific threshold `>= 1e9`, and report formatter checks) pass 100%.

### Slice 7.2 — `UnitConverterViewModel`, Bengali Compose UI, `:app` Nav3 Hub Wiring & Unit Tests
- **Files:**
  - `:feature:tool-unit-converter` `presentation/` (`UnitConverterViewModel.kt`, `UnitConverterScreen.kt`, `UnitAllInOneSection.kt`, `UnitPairConverterSection.kt`, `UnitKhatianShareSection.kt`, `UnitSurveyorChainSection.kt`, `UnitCheatsheetSection.kt`)
  - `feature/tool-unit-converter/src/test/kotlin/com/mouzamappro/feature/tool/unitconverter/presentation/UnitConverterViewModelTest.kt`
  - `:app/build.gradle.kts` (add `implementation(project(":feature:tool-unit-converter"))`)
  - `:app` navigation (`AppTabRoute.kt`, `ToolsTabContent.kt`, `HomeTabContent.kt`, `MmpAppShell.kt`)
- **Verification:**
  - `.\gradlew.bat :feature:tool-unit-converter:testDebugUnitTest :feature:tool-unit-converter:lintDebug :app:testDebugUnitTest :app:lintDebug :app:assembleDebug`
  - Live ADB preview on device across Light & Dark themes, all 4 modes, Bengali numeral input, preset pills, swap, khatian share edge bounds, cheatsheet accordion, clipboard copy, and Android share sheet.
