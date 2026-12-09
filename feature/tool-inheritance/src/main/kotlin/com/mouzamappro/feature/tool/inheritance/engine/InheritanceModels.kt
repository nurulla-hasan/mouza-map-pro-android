package com.mouzamappro.feature.tool.inheritance.engine

/** Supported inheritance and land distribution calculation modes. */
enum class InheritanceMode(val labelBn: String) {
    FARAEZ("ইসলামিক ফারায়েজ"),
    HINDU("হিন্দু উত্তরাধিকার"),
    ANNA("১৬ আনা খতিয়ান"),
    CUSTOM("অনুপাতিক বণ্টন"),
}

/** Supported land measurement units for inheritance distribution (base: square feet). */
enum class InheritanceLandUnitKey {
    SHOTOK,
    KATHA,
    BIGHA,
    ACRE,
    SQFT,
    SQM,
}

/** Deceased person's gender for Islamic Faraez spouse share determination. */
enum class DeceasedGender {
    MALE,
    FEMALE,
}

/** Semantic tone hint for an heir share badge in presentation. */
enum class HeirBadgeTone {
    PRIMARY,
    SECONDARY,
    OUTLINE,
    DESTRUCTIVE,
}

/** Definition of a land area unit with its Bengali label and square-foot multiplier. */
data class InheritanceUnitDef(
    val key: InheritanceLandUnitKey,
    val labelBn: String,
    val toSqFt: Double,
)

/** Quick-fill land amount preset chip definition. */
data class QuickLandPreset(
    val labelBn: String,
    val value: Double,
    val unit: InheritanceLandUnitKey,
)

/** Calculated share breakdown for a single heir group or partner. */
data class HeirShare(
    val id: String,
    val relationBn: String,
    val relationEn: String? = null,
    val name: String? = null,
    val count: Int,
    val shareFractionBn: String,
    val percentage: Double,
    val individualPercentage: Double,
    val landAmount: Double,
    val individualLandAmount: Double,
    val sqFeet: Double,
    val individualSqFeet: Double,
    val legalNoteBn: String? = null,
    val badgeTone: HeirBadgeTone = HeirBadgeTone.PRIMARY,
)

/** Complete calculation output returned by every inheritance calculator engine. */
data class CalculationSummary(
    val mode: InheritanceMode,
    val totalLand: Double,
    val unit: InheritanceLandUnitKey,
    val totalSqFeet: Double,
    val totalDistributedLand: Double,
    val totalDistributedPercentage: Double,
    val remainingLand: Double,
    val heirs: List<HeirShare>,
    val notesBn: List<String>,
    val isSpecialApplied: Boolean = false,
    val isSpecialWarning: Boolean = false,
    val specialNoteTitleBn: String? = null,
    val specialNoteDescriptionBn: String? = null,
)

/** Input parameters for Islamic Faraez calculation. */
data class FaraezInput(
    val totalLand: Double = 33.0,
    val unit: InheritanceLandUnitKey = InheritanceLandUnitKey.SHOTOK,
    val deceasedGender: DeceasedGender = DeceasedGender.MALE,
    val wivesCount: Int = 1,
    val husband: Boolean = false,
    val father: Boolean = false,
    val mother: Boolean = false,
    val sonsCount: Int = 2,
    val daughtersCount: Int = 1,
    val brothersCount: Int = 0,
    val sistersCount: Int = 0,
)

/** Input parameters for Hindu Dayabhaga + 1937 Act calculation. */
data class HinduInput(
    val totalLand: Double = 33.0,
    val unit: InheritanceLandUnitKey = InheritanceLandUnitKey.SHOTOK,
    val widowsCount: Int = 1,
    val sonsCount: Int = 2,
    val predeceasedSonsCount: Int = 0,
    val unmarriedDaughtersCount: Int = 0,
    val marriedDaughtersWithSonCount: Int = 0,
    val daughterSonsCount: Int = 0,
    val father: Boolean = false,
    val mother: Boolean = false,
    val fullBrothersCount: Int = 0,
)

/** Partner share expressed in traditional 16-anna Khatian sub-units. */
data class AnnaPartner(
    val id: String,
    val name: String,
    val anna: Int = 0,
    val gonda: Int = 0,
    val kora: Int = 0,
    val kranti: Int = 0,
    val til: Int = 0,
)

/** Input parameters for 16-anna Khatian share distribution. */
data class AnnaInput(
    val totalLand: Double = 33.0,
    val unit: InheritanceLandUnitKey = InheritanceLandUnitKey.SHOTOK,
    val partners: List<AnnaPartner> = emptyList(),
)

/** Decomposed 16-anna Khatian components from a til count. */
data class AnnaParts(
    val anna: Int,
    val gonda: Int,
    val kora: Int,
    val kranti: Int,
    val til: Int,
)

/** Partner entry with a custom numeric ratio weight. */
data class CustomPartner(
    val id: String,
    val name: String,
    val ratio: Double = 1.0,
)

/** Input parameters for custom proportional land distribution. */
data class CustomInput(
    val totalLand: Double = 33.0,
    val unit: InheritanceLandUnitKey = InheritanceLandUnitKey.SHOTOK,
    val partners: List<CustomPartner> = emptyList(),
)
