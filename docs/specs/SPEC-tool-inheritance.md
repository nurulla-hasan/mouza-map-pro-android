# SPEC: `tool-inheritance` (Wave 2)

- **Module ID:** `tool-inheritance`
- **Wave:** 2 — Fast Utility & Sheet Tools
- **Depends on:** `app-foundation` (`:core:common`, `:core:designsystem`)
- **Gradle Module:** `:feature:tool-inheritance` (namespace `com.mouzamappro.feature.tool.inheritance`)
- **Access Policy:** **100% Free & Offline** — no login required, no PRO subscription gate, no network/API/Room dependency.
- **Web Parity Reference (Strictly `new/web` only — NEVER read `old/app`):**
  - `new/web/src/features/inheritance/types.ts`
  - `new/web/src/features/inheritance/constants.ts`
  - `new/web/src/features/inheritance/utils/faraezCalculation.ts`
  - `new/web/src/features/inheritance/utils/hinduCalculation.ts`
  - `new/web/src/features/inheritance/utils/annaCalculation.ts`
  - `new/web/src/features/inheritance/utils/customCalculation.ts`
  - `new/web/src/features/inheritance/utils/reportFormatter.ts`
  - `new/web/src/features/inheritance/utils/__tests__/inheritanceCalculation.test.ts`
  - `new/web/src/features/inheritance/components/*`
  - `new/web/src/app/(shell)/(private)/tools/inheritance-calculator/_components/inheritance-workspace.tsx`

---

## 1. Objective & Scope

Deliver the complete **উত্তরাধিকার ও জমি বণ্টন ক্যালকুলেটর (`Inheritance & Faraez Calculator`)** for Mouza Map Pro Android in 100% Bengali (`bn-BD`):

1. **৪টি বণ্টন মোড (`InheritanceMode`):**
   - `FARAEZ` (**ইসলামিক ফারায়েজ**) — মৃত ব্যক্তির লিঙ্গ (`পুরুষ`/`নারী`), জীবিত স্ত্রী (`0..4`) বা স্বামী, পিতা, মাতা, পুত্র (`0..25`), কন্যা (`0..25`), ভাই (`0..20`), বোন (`0..20`); কোরআনিক ফুরুজ, আসাবা (২:১), উমারিয়াতান (Umariyyatan), আউল (Aul), এবং রদ্দ (Radd) নীতি।
   - `HINDU` (**হিন্দু উত্তরাধিকার**) — বাংলাদেশে প্রচলিত দায়ভাগ মতবাদ ও হিন্দু উইমেন্স রাইটস টু প্রপার্টি অ্যাক্ট, ১৯৩৭ অনুযায়ী ৭-স্তরের উত্তরাধিকার ক্রম (বিধবা স্ত্রী `0..4`, জীবিত পুত্র `0..20`, মৃত পুত্রের শাখা `0..10`, কুমারী কন্যা `0..15`, পুত্রবতী বিবাহিতা কন্যা `0..15`, দৌহিত্র `0..15`, পিতা, মাতা, সহোদর ভাই `0..20`)।
   - `ANNA` (**১৬ আনা খতিয়ান**) — একাধিক অংশীদারের জন্য `আনা` (`0..16`), `গণ্ডা` (`0..19`), `কড়া` (`0..3`), `ক্রান্তি` (`0..2`), `তিল` (`0..19`) এন্ট্রি (`১৬ আনা = ৭৬,৮০০ তিল`), লাইভ মোট আনা ব্যাজ (`পূর্ণ` / `অবশিষ্ট আছে` / `বেশি`), সমবণ্টন প্রিসেট (`২ জন`, `৪ জন`), এবং অপূর্ণ/অতিরিক্ত হিস্যা সতর্কতা।
   - `CUSTOM` (**অনুপাতিক বণ্টন**) — যেকোনো সংখ্যক অংশীদার ও নিজস্ব অনুপাত (`ratio`) অনুযায়ী বণ্টন + সমবণ্টন প্রিসেট (`২`, `৩`, `৪ জন সমান`)।
2. **অভিন্ন মোট জমি ও একক নিয়ন্ত্রণ:**
   - ডিফল্ট `৩৩ শতক` (`33.0`, `SHOTOK`), ৬টি একক (`শতক`, `কাঠা`, `বিঘা`, `একর`, `বর্গফুট`, `বর্গমিটার`) ও ৪টি দ্রুত প্রিসেট (`১০ শতক`, `১ বিঘা (৩৩.০৬ শতক)`, `৫০ শতক`, `১০০ শতক (১ একর)`)।
3. **ফলাফল সারসংক্ষেপ ও শেয়ারেবল বাংলা রিপোর্ট:**
   - ৪টি কালার-কোডেড KPI কার্ড (`মোট জমি`, `বণ্টিত জমি`, `মোট শতাংশ`, `অবশিষ্ট জমি`), বিশেষ আইনি সতর্কতা/মাসয়ালা কার্ড (আউল / রদ্দ / ১৯৩৭ আইন / খতিয়ান অপূর্ণ-অতিরিক্ত), ওয়ারিশ/অংশীদার তালিকা (জনপ্রতি হিসাবসহ), আইনি পর্যবেক্ষণ, ক্লিপবোর্ডে রিপোর্ট কপি (`ClipboardManager`), এবং অ্যান্ড্রয়েড শেয়ার শিট (`Intent.ACTION_SEND`)।
4. **উত্তরাধিকার আইন ও হিসাবের মূল নির্দেশিকা (`InheritanceRulesGuideSection`):**
   - ৩ সেকশনের কল্যাপ্সিবল অ্যাকর্ডিয়ন গাইড (১. ইসলামিক ফারায়েজ নীতি, ২. হিন্দু দায়ভাগ ও ১৯৩৭ আইন, ৩. ১৬ আনা খতিয়ান হিস্যা ও তিল সারণি)।
5. **`:app` নেভিগেশন ৩ ও `টুলস` হাব ওয়্যারিং:**
   - `ToolRoute.InheritanceCalculator` যুক্ত করা এবং `ToolsTabContent` এ `"উত্তরাধিকার ও ফারায়েজ ক্যালকুলেটর"` সক্রিয় (`isActive = true`, `showOfflineBadge = true`) করা।

---

## 2. Exact Units, Constants & Initial Defaults

### 2.1 Land Units (`InheritanceLandUnitKey` — ৬টি একক, বেস = বর্গফুট `toSqFt`)

| `key` | `labelBn` | `toSqFt` |
|---|---|---|
| `SHOTOK` | `শতক (Decimal)` | `435.6` |
| `KATHA` | `কাঠা` | `720.0` |
| `BIGHA` | `বিঘা` | `14400.0` |
| `ACRE` | `একর` | `43560.0` |
| `SQFT` | `বর্গফুট` | `1.0` |
| `SQM` | `বর্গমিটার` | `10.7639` |

### 2.2 Constants & Quick Presets
- `TOTAL_TIL_IN_16_ANNA = 76_800` (`1 anna = 4800`, `1 gonda = 240`, `1 kora = 60`, `1 kranti = 20`, `1 til = 1`)
- `DEFAULT_TOTAL_LAND = 33.0`
- `DEFAULT_UNIT = InheritanceLandUnitKey.SHOTOK`
- `QUICK_LAND_PRESETS` (৪টি):
  1. `"১০ শতক"` -> `10.0`, `SHOTOK`
  2. `"১ বিঘা (৩৩.০৬ শতক)"` -> `1.0`, `BIGHA`
  3. `"৫০ শতক"` -> `50.0`, `SHOTOK`
  4. `"১০০ শতক (১ একর)"` -> `100.0`, `SHOTOK`

### 2.3 Initial Mode Defaults (1:1 `inheritance-workspace.tsx`)
- `INITIAL_FARAEZ`: `totalLand = 33.0`, `unit = SHOTOK`, `deceasedGender = DeceasedGender.MALE`, `wivesCount = 1`, `husband = false`, `father = false`, `mother = false`, `sonsCount = 2`, `daughtersCount = 1`, `brothersCount = 0`, `sistersCount = 0`.
- `INITIAL_HINDU`: `totalLand = 33.0`, `unit = SHOTOK`, `widowsCount = 1`, `sonsCount = 2`, `predeceasedSonsCount = 0`, `unmarriedDaughtersCount = 0`, `marriedDaughtersWithSonCount = 0`, `daughterSonsCount = 0`, `father = false`, `mother = false`, `fullBrothersCount = 0`.
- `INITIAL_ANNA`: `totalLand = 33.0`, `unit = SHOTOK`, partners = `[AnnaPartner(id = "p1", name = "অংশীদার ১", anna = 8), AnnaPartner(id = "p2", name = "অংশীদার ২", anna = 8)]`.
- `INITIAL_CUSTOM`: `totalLand = 33.0`, `unit = SHOTOK`, partners = `[CustomPartner(id = "cp1", name = "অংশীদার ১", ratio = 2.0), CustomPartner(id = "cp2", name = "অংশীদার ২", ratio = 1.0), CustomPartner(id = "cp3", name = "অংশীদার ৩", ratio = 1.0)]`.

---

## 3. Pure-Kotlin Engine API (`com.mouzamappro.feature.tool.inheritance.engine`)

All math, domain models, constants, and report formatting classes live strictly in pure Kotlin (`java.*` / Kotlin stdlib only, zero Android framework / Compose imports) so they run deterministically in JVM unit tests.

### 3.1 `InheritanceModels.kt`
- `enum class InheritanceMode(val labelBn: String)` ->
  - `FARAEZ("ইসলামিক ফারায়েজ")`
  - `HINDU("হিন্দু উত্তরাধিকার")`
  - `ANNA("১৬ আনা খতিয়ান")`
  - `CUSTOM("অনুপাতিক বণ্টন")`
- `enum class InheritanceLandUnitKey` -> `SHOTOK`, `KATHA`, `BIGHA`, `ACRE`, `SQFT`, `SQM`
- `enum class DeceasedGender` -> `MALE`, `FEMALE`
- `enum class HeirBadgeTone` -> `PRIMARY`, `SECONDARY`, `OUTLINE`, `DESTRUCTIVE`
- `data class InheritanceUnitDef(val key: InheritanceLandUnitKey, val labelBn: String, val toSqFt: Double)`
- `data class QuickLandPreset(val labelBn: String, val value: Double, val unit: InheritanceLandUnitKey)`
- `data class HeirShare(...)`:
  - `val id: String`
  - `val relationBn: String`
  - `val relationEn: String? = null`
  - `val name: String? = null`
  - `val count: Int`
  - `val shareFractionBn: String`
  - `val percentage: Double`
  - `val individualPercentage: Double`
  - `val landAmount: Double`
  - `val individualLandAmount: Double`
  - `val sqFeet: Double`
  - `val individualSqFeet: Double`
  - `val legalNoteBn: String? = null`
  - `val badgeTone: HeirBadgeTone = HeirBadgeTone.PRIMARY`
  - **Web-bug fix:** Keep `relationBn` clean (e.g., `"স্ত্রী"`, `"পুত্র"`, `"কন্যা"`, `"বিধবা স্ত্রী"`, `"মৃত পুত্রের পরিবার"`) without duplicating `"(২ জন)"` inside `relationBn`, because UI renders the count badge (`BadgeSize.Xs`) separately and `InheritanceReportFormatter` appends `" (${toBnDigits(count)} জন)"` once when `count > 1`.
- `data class CalculationSummary(...)`:
  - `val mode: InheritanceMode`
  - `val totalLand: Double`
  - `val unit: InheritanceLandUnitKey`
  - `val totalSqFeet: Double`
  - `val totalDistributedLand: Double`
  - `val totalDistributedPercentage: Double`
  - `val remainingLand: Double`
  - `val heirs: List<HeirShare>`
  - `val notesBn: List<String>`
  - `val isSpecialApplied: Boolean = false`
  - `val isSpecialWarning: Boolean = false` *(true when Anna total exceeds ১৬ আনা so UI can style the banner with `colors.destructive` vs `colors.primary`/`colors.clay`)*
  - `val specialNoteTitleBn: String? = null`
  - `val specialNoteDescriptionBn: String? = null`
- `data class FaraezInput(...)` (all fields from `INITIAL_FARAEZ`)
- `data class HinduInput(...)` (all fields from `INITIAL_HINDU`)
- `data class AnnaPartner(val id: String, val name: String, val anna: Int = 0, val gonda: Int = 0, val kora: Int = 0, val kranti: Int = 0, val til: Int = 0)`
- `data class AnnaInput(val totalLand: Double, val unit: InheritanceLandUnitKey, val partners: List<AnnaPartner>)`
- `data class AnnaParts(val anna: Int, val gonda: Int, val kora: Int, val kranti: Int, val til: Int)`
- `data class CustomPartner(val id: String, val name: String, val ratio: Double = 1.0)`
- `data class CustomInput(val totalLand: Double, val unit: InheritanceLandUnitKey, val partners: List<CustomPartner>)`

### 3.2 `InheritanceConstants.kt` & `InheritanceNumberFormatter.kt`
- `InheritanceConstants`:
  - `TOTAL_TIL_IN_16_ANNA = 76_800`
  - `DEFAULT_TOTAL_LAND = 33.0`
  - `DEFAULT_UNIT = InheritanceLandUnitKey.SHOTOK`
  - `INHERITANCE_LAND_UNITS: Map<InheritanceLandUnitKey, InheritanceUnitDef>` & `INHERITANCE_LAND_UNIT_LIST: List<InheritanceUnitDef>`
  - `QUICK_LAND_PRESETS: List<QuickLandPreset>`
  - `INITIAL_FARAEZ`, `INITIAL_HINDU`, `INITIAL_ANNA`, `INITIAL_CUSTOM`
  - `convertToSqFeet(amount: Double, unit: InheritanceLandUnitKey): Double` (sanitizes non-finite/negative to `0.0`)
  - `convertFromSqFeet(sqFeet: Double, unit: InheritanceLandUnitKey): Double` (sanitizes non-finite/negative/zero divisor to `0.0`)
- `InheritanceNumberFormatter`:
  - `toBnDigits(raw: String): String`, `toBnDigits(value: Int): String`, `toBnDigits(value: Long): String`
  - `formatBnNumber(value: Double, minDecimals: Int = 2, maxDecimals: Int = 4): String` (handles non-finite -> `"০"`, normalizes `-0.0` -> `0.0`, `Locale.US` grouping commas + min/max decimals, converts digits to Bengali)
  - `formatBnPercent(value: Double): String` (handles non-finite -> `"০%"`, `-0.0` -> `0.0`, exact 2 decimals + `"%"` in Bengali digits)
  - All user-visible Bengali labels, fractions, percentages, and notes across all 4 engines MUST use Bengali digits (`toBnDigits` / `formatBnPercent`).

### 3.3 `FaraezCalculator.kt`
Exact parity with `faraezCalculation.ts`:
- Input sanitization: `safeTotalLand = if (totalLand.isFinite()) maxOf(0.0, totalLand) else 0.0`; all counts clamped with `maxOf(0, ...)`.
- Fixed Quranic shares:
  - Spouse: Male + `wivesCount > 0` (`1/8` with children, `1/4` without); Female + `husband` (`1/4` with children, `1/2` without).
  - Mother: `1/6` if `hasChildren || (brothersCount + sistersCount >= 2)`, else `1/3`.
  - Father fixed: `1/6` if `father && hasChildren`.
  - Daughters fixed (when `sonsCount == 0 && daughtersCount > 0`): `1/2` for 1 daughter, `2/3` for 2+ daughters.
- **Case 1 — Aul (`fixedTotal > 1.0`):** `factor = 1.0 / fixedTotal`, `isSpecialApplied = true`, `specialNoteTitleBn = "আউল (Aul) কার্যকর হয়েছে"`, scales all fixed shares proportionally so total = `100%`.
- **Case 2 — Normal / Umariyyatan / Asaba / Radd (`fixedTotal <= 1.0`):**
  - **Umariyyatan:** When `mother && !hasChildren && !hasMultipleSiblings && father && spouseShare > 0.0`, `actualMotherShare = (1.0 - spouseShare) / 3.0` and adds Umariyyatan note; Father takes remaining `2/3` of post-spouse estate as Asaba.
  - **Sons present (`sonsCount > 0`):** Father (if alive) gets `1/6`; Sons & Daughters split `remainder` in `2:1` ratio as Asaba.
  - **Daughters only (`daughtersCount > 0 && sonsCount == 0`):**
    - Father alive: Daughters get fixed share; Father gets `1/6 + remainder`.
    - Siblings present (`brothersCount > 0 || sistersCount > 0`): Daughters get fixed share; Siblings split `remainder` in `2:1` as Asaba.
    - Otherwise (**Radd**): If `remainder > 0.0001`, `isSpecialApplied = true`, `specialNoteTitleBn = "রদ্দ (Radd) কার্যকর হয়েছে"`, redistribute `remainder` proportionally among Mother (if alive) and Daughters only (excluding Spouse).
  - **No children:** Father takes `remainder` as Asaba; else Siblings take `remainder` in `2:1` as Asaba.
- Summary totals: `totalDistributedLand`, `totalDistributedPercentage`, `remainingLand = maxOf(0.0, safeTotalLand - totalDistributedLand)`.

### 3.4 `HinduInheritanceCalculator.kt`
Exact 7-tier Dayabhaga + 1937 Act priority ladder from `hinduCalculation.ts`:
- Sanitize `totalLand` and clamp counts `>= 0`.
- **Tier 1 (`sonsCount > 0 || predeceasedSonsCount > 0`):** Widows collectively = 1 unit (`isSpecialApplied = true` when `widowsCount > 0`, 1937 Act Section 3(1) limited estate); Living Sons = `sonsCount` units (Absolute Estate); Predeceased Son Branches = `predeceasedSonsCount` units (Doctrine of Representation).
- **Tier 2 (`widowsCount > 0`):** Widows share `100%` equally (`isSpecialApplied = true`, Limited Estate).
- **Tier 3A (`unmarriedDaughtersCount > 0`):** Unmarried daughters exclude married daughters, share `100%` equally (Limited Estate).
- **Tier 3B (`marriedDaughtersWithSonCount > 0`):** Married daughters with son share `100%` equally (Limited Estate).
- **Tier 4 (`daughterSonsCount > 0`):** Daughter's sons share `100%` equally (Absolute Estate).
- **Tier 5 (`father`):** Father takes `100%` (Absolute Estate).
- **Tier 6 (`mother`):** Mother takes `100%` (Limited Estate).
- **Tier 7 (`fullBrothersCount > 0`):** Full brothers share `100%` equally (Absolute Estate).

### 3.5 `AnnaShareCalculator.kt`
- `convertAnnaPartsToTil(anna: Int, gonda: Int, kora: Int, kranti: Int, til: Int): Int` (clamps negative inputs to `0`).
- `convertTilToAnnaParts(totalTil: Int): AnnaParts` (clamps negative to `0`).
- `formatAnnaSummaryString(totalTil: Int): String` (joins non-zero Bengali units; always includes `"০ তিল"` if all zero).
- `calculateAnnaInheritance(input: AnnaInput): CalculationSummary`:
  - Computes each partner's share against `TOTAL_TIL_IN_16_ANNA = 76_800`.
  - Computes `tilDiff = 76_800 - grandTotalTil`:
    - `tilDiff > 0` -> `isSpecialApplied = true`, `isSpecialWarning = false`, `specialNoteTitleBn = "খতিয়ানের হিস্যা অপূর্ণ (১৬ আনার কম)"`.
    - `tilDiff < 0` -> `isSpecialApplied = true`, `isSpecialWarning = true`, `specialNoteTitleBn = "সতর্কতা: মোট হিস্যা ১৬ আনা অতিক্রম করেছে!"`.
    - `tilDiff == 0` -> `isSpecialApplied = false`, `isSpecialWarning = false`, exact 16 anna note.

### 3.6 `CustomShareCalculator.kt`
- Sanitize `totalLand` (`>= 0`, finite) and partner ratios (`if (ratio.isFinite()) maxOf(0.0, ratio) else 0.0`).
- Sum positive ratios -> `totalRatio`.
- When `totalRatio > 0.0`, distributes proportionally (`ratioVal / totalRatio`).
- When `totalRatio == 0.0`, returns empty `heirs` and `remainingLand = safeTotalLand` (safe zero-division guard).
- Appends Bengali summary note with `toBnDigits(totalRatio)`.

### 3.7 `InheritanceReportFormatter.kt`
- `generateInheritanceReport(summary: CalculationSummary, dateLabelBn: String): String` (pure Kotlin taking explicit `dateLabelBn` for deterministic JVM tests; ViewModel formats current date in Bengali at runtime).
- Matches `reportFormatter.ts` structure: title banner, date, mode label, total land (+ sqFt), numbered heir breakdown (`জনপ্রতি প্রাপ্য` line when `count > 1`, single non-duplicated count label), totals, remaining land (when `> 0.001`), legal notes, and footer `https://mouzamappro.com/tools/inheritance-calculator`.

---

## 4. UI & Navigation Architecture (Slice 8.2)

- **ViewModel (`InheritanceViewModel`, `@HiltViewModel` with `@Inject constructor()`):**
  - `StateFlow<InheritanceUiState>` holding `mode`, `totalLand`, `unit`, `faraezInput`, `hinduInput`, `annaInput`, `customInput`, plus derived `summary: CalculationSummary` and `annaTotalTil: Int`.
  - One-shot `Channel<InheritanceEffect>` for `CopyToClipboard(text, snackbarMessageBn)` and `ShareText(text, chooserTitleBn)`.
  - `onResetCurrentMode()` resets `totalLand = 33.0`, `unit = SHOTOK`, and active mode inputs to its `INITIAL_*` default.
  - Faraez gender switch handler: `MALE` sets `husband = false` and `wivesCount = if (wivesCount > 0) wivesCount else 1`; `FEMALE` sets `wivesCount = 0` and `husband = true`.
  - Partner list helpers for `Anna` & `Custom`: monotonic counter ID generator for deterministic tests (never `System.currentTimeMillis()`), add partner, guarded remove partner (`size > 1`), field updates, and equal presets (`2`/`4` for Anna; `2`/`3`/`4` for Custom).
- **UI & Locked shadcn Component Consistency Rules:**
  - Built strictly with Design System v2 (`ScreenScaffold`, `PageWrapper`, `TopBar`, `Card`, `Field`, `FieldLabel`, `Input`, `BengaliNumericInput`, `Select`, `Button`, `Badge`, `Separator`, `Accordion`, `MmpTheme.colors.*`, `MmpTypography.monoTitle`/`monoValue`, `MmpSpacing.*`, `MmpRadius.*`, zero hardcoded hex colors).
  - **CRITICAL sizing lock:** Enforce uniform compact shadcn sizing across all controls — **NEVER** chain `.defaultMinSize(minHeight = 48.dp)` onto `Button(...)`, `Badge`, or compact chips; wrap any custom clickable pill/stepper `Surface` in `CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified)` so Material 3 does not bloat them to `48.dp` blocks. Use `BadgeSize.Xs` for inline count/tier pills and `ButtonSize.Default` / `ButtonSize.Sm` / `ButtonSize.IconSm` consistently.
  - Split presentation into focused files (no monoliths):
    - `InheritanceViewModel.kt`
    - `InheritanceCalculatorScreen.kt`
    - `InheritanceControls.kt` (`HeirCounterField`, `HeirBinaryChoiceField`, `CompactModePill`, `CompactPresetChip`)
    - `InheritanceFaraezSection.kt`
    - `InheritanceHinduSection.kt`
    - `InheritanceAnnaSection.kt`
    - `InheritanceCustomSection.kt`
    - `InheritanceResultsSection.kt`
    - `InheritanceRulesGuideSection.kt`
- **`:app` Navigation 3 & Hub Wiring:**
  - `app/build.gradle.kts`: `implementation(project(":feature:tool-inheritance"))`
  - `AppTabRoute.kt`: add `@Serializable data object InheritanceCalculator : ToolRoute`
  - `ToolsTabContent.kt`: add `onOpenInheritanceCalculator: () -> Unit`, set `"inheritance-calculator"` to `isActive = true, showOfflineBadge = true`, wire click to `onOpenInheritanceCalculator()`.
  - `MmpAppShell.kt`: add `navigateToInheritanceCalculator`, pass to `ToolsTabContent`, register `entry<ToolRoute.InheritanceCalculator> { InheritanceCalculatorScreen(...) }`.

---

## 5. Slice Breakdown & Acceptance Criteria

### Slice 8.1 — Gradle Module, Pure-Kotlin Engine & JVM Unit Tests
- **Files:**
  - `settings.gradle.kts` (include `:feature:tool-inheritance`)
  - `feature/tool-inheritance/build.gradle.kts` (library + compose + hilt + ksp matching `:feature:tool-unit-converter`, depending only on `:core:common`, `:core:designsystem`)
  - `feature/tool-inheritance/src/main/kotlin/com/mouzamappro/feature/tool/inheritance/engine/`:
    - `InheritanceModels.kt`
    - `InheritanceConstants.kt`
    - `InheritanceNumberFormatter.kt`
    - `FaraezCalculator.kt`
    - `HinduInheritanceCalculator.kt`
    - `AnnaShareCalculator.kt`
    - `CustomShareCalculator.kt`
    - `InheritanceReportFormatter.kt`
  - `feature/tool-inheritance/src/test/kotlin/com/mouzamappro/feature/tool/inheritance/engine/`:
    - `FaraezCalculatorTest.kt`
    - `HinduInheritanceCalculatorTest.kt`
    - `AnnaShareCalculatorTest.kt`
    - `CustomShareCalculatorTest.kt`
    - `InheritanceReportFormatterTest.kt`
- **Verification:**
  - `.\gradlew.bat :feature:tool-inheritance:testDebugUnitTest :feature:tool-inheritance:lintDebug`
  - All 6 test suites from `new/web/.../inheritanceCalculation.test.ts` plus edge cases (zero/negative/`NaN`/`Infinity` totalLand, multiple wives/daughters, father+daughters Asaba, siblings Asaba, Hindu Tiers 1–7 including predeceased son branch and unmarried vs married daughter exclusion, Anna exact 16 / under 16 / over 16 / zero til, Custom zero-ratio guard, and Bengali report formatting with zero duplicate count labels) pass 100%.

### Slice 8.2 — `InheritanceViewModel`, Bengali Compose UI, `:app` Nav3/ToolsHub Wiring & Unit Tests
- **Files:**
  - `feature/tool-inheritance/src/main/kotlin/com/mouzamappro/feature/tool/inheritance/presentation/` (`InheritanceViewModel.kt`, `InheritanceCalculatorScreen.kt`, `InheritanceControls.kt`, `InheritanceFaraezSection.kt`, `InheritanceHinduSection.kt`, `InheritanceAnnaSection.kt`, `InheritanceCustomSection.kt`, `InheritanceResultsSection.kt`, `InheritanceRulesGuideSection.kt`)
  - `feature/tool-inheritance/src/test/kotlin/com/mouzamappro/feature/tool/inheritance/presentation/InheritanceViewModelTest.kt`
  - `:app/build.gradle.kts`, `AppTabRoute.kt`, `ToolsTabContent.kt`, `MmpAppShell.kt`
- **Verification:**
  - `.\gradlew.bat :feature:tool-inheritance:testDebugUnitTest :feature:tool-inheritance:lintDebug :app:testDebugUnitTest :app:lintDebug :app:assembleDebug`
  - Live ADB verification on device across Light & Dark themes, all 4 modes, uniform compact shadcn sizing on buttons/inputs/pills/steppers, Bengali numeral inputs, clipboard copy, and Android share sheet.
