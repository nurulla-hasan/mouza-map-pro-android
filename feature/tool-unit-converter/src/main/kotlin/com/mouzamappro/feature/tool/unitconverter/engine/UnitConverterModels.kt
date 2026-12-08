package com.mouzamappro.feature.tool.unitconverter.engine

/** Supported tabs/modes in the Unit Converter tool. */
enum class ConverterMode(val labelBn: String) {
    ALL_IN_ONE("এক নজরে সকল একক"),
    PAIR("ডুয়াল রূপান্তর"),
    KHATIAN("খতিয়ান হিস্যা"),
    SURVEYOR("সার্ভেয়ার চেইন"),
}

/** Top-level unit category for pair conversion. */
enum class UnitCategory(val labelBn: String) {
    AREA("ক্ষেত্রফল"),
    LENGTH("দৈর্ঘ্য"),
}

/** Classification badge for area units. */
enum class AreaUnitCategory(val badgeLabelBn: String) {
    STANDARD("জাতীয় প্রমিত"),
    SURVEYOR("সার্ভেয়ার চেইন"),
    CADASTRAL("ক্যাডাস্ট্রাল"),
    REGIONAL("আঞ্চলিক মান"),
}

/** Classification badge for length units. */
enum class LengthUnitCategory(val badgeLabelBn: String) {
    STANDARD("জাতীয় প্রমিত"),
    CADASTRAL("ক্যাডাস্ট্রাল"),
}

/** Sixteen supported Bangladesh land area units (base: square feet). */
enum class AreaUnitKey {
    SHOTOK,
    KATHA,
    BIGHA,
    ACRE,
    SQFT,
    SQM,
    SQYARD,
    HECTARE,
    CHHATAK,
    GONDA_AREA,
    OJUTANGSHO,
    SQLINK,
    SQCHAIN,
    KANI_STD,
    KEDAR,
    PAKHI,
}

/** Eleven supported length units (base: feet). */
enum class LengthUnitKey {
    INCH,
    FOOT,
    GAJ,
    METER,
    HAAT,
    GIRA,
    LINK,
    CHAIN,
    RASHI,
    KILOMETER,
    MILE,
}

/** Definition of a single land area unit. */
data class AreaUnitDef(
    val key: AreaUnitKey,
    val labelBn: String,
    val labelEn: String,
    val toSqFt: Double,
    val category: AreaUnitCategory,
    val descriptionBn: String,
)

/** Definition of a single length unit. */
data class LengthUnitDef(
    val key: LengthUnitKey,
    val labelBn: String,
    val labelEn: String,
    val toFeet: Double,
    val category: LengthUnitCategory,
    val descriptionBn: String,
)

/** Converted value and formatted representations for a target area unit. */
data class ConvertedAreaResult(
    val unit: AreaUnitDef,
    val value: Double,
    val formattedBn: String,
    val formattedEn: String,
)

/** Converted value and formatted representations for a target length unit. */
data class ConvertedLengthResult(
    val unit: LengthUnitDef,
    val value: Double,
    val formattedBn: String,
    val formattedEn: String,
)

/** Quick-fill preset pill for the all-in-one area converter. */
data class QuickPreset(
    val labelBn: String,
    val amount: Double,
    val unit: AreaUnitKey,
)

/** Traditional Bengali Khatian share input (16 Anna = 76,800 Til). */
data class KhatianShareInput(
    val totalLand: Double = 100.0,
    val unit: AreaUnitKey = AreaUnitKey.SHOTOK,
    val anna: Int = 8,
    val gonda: Int = 0,
    val kora: Int = 0,
    val kranti: Int = 0,
    val til: Int = 0,
)

/** Output of a Khatian share-to-land calculation. */
data class KhatianShareResult(
    val totalTil: Int,
    val shareFraction: Double,
    val sharePercentage: Double,
    val annaDescription: String,
    val ownerLandInShotok: Double,
    val ownerLandInSqFt: Double,
    val ownerLandInKatha: Double,
    val ownerLandInSelectedUnit: Double,
)

/** Measurement medium used in surveyor chain area calculation. */
enum class SurveyorChainUnitType(
    val buttonLabelBn: String,
    val unitLabelBn: String,
) {
    LINK("লিংক / কড়ি (Chain Link)", "লিংক (কড়ি)"),
    FOOT("ফুট (Feet)", "ফুট"),
    HAAT("হাত (Haat)", "হাত"),
}

/** Rectangular average length and width input for surveyor chain calculation. */
data class SurveyorChainInput(
    val length: Double = 100.0,
    val width: Double = 50.0,
    val unitType: SurveyorChainUnitType = SurveyorChainUnitType.LINK,
)

/** Output of a surveyor chain rectangular area calculation. */
data class SurveyorChainResult(
    val totalSqFeet: Double,
    val totalSqLinks: Double,
    val shotok: Double,
    val katha: Double,
    val chhatak: Double,
    val bigha: Double,
    val acre: Double,
)

/** Single row in the pair-converter multiplier reference table. */
data class MultiplierStepResult(
    val multiple: Int,
    val convertedValue: Double,
    val formattedBn: String,
)
