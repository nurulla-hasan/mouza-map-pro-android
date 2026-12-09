package com.mouzamappro.feature.tool.inheritance.engine

/**
 * Shared constants, unit definitions, initial mode defaults, and unit conversion helpers
 * for the inheritance calculator engine.
 */
object InheritanceConstants {
    const val TOTAL_TIL_IN_16_ANNA: Int = 76_800
    const val TIL_PER_ANNA: Int = 4_800
    const val TIL_PER_GONDA: Int = 240
    const val TIL_PER_KORA: Int = 60
    const val TIL_PER_KRANTI: Int = 20

    const val DEFAULT_TOTAL_LAND: Double = 33.0
    val DEFAULT_UNIT: InheritanceLandUnitKey = InheritanceLandUnitKey.SHOTOK

    /** Ordered list of supported inheritance land units (base: square feet). */
    val INHERITANCE_LAND_UNIT_LIST: List<InheritanceUnitDef> = listOf(
        InheritanceUnitDef(
            key = InheritanceLandUnitKey.SHOTOK,
            labelBn = "শতক (Decimal)",
            toSqFt = 435.6,
        ),
        InheritanceUnitDef(
            key = InheritanceLandUnitKey.KATHA,
            labelBn = "কাঠা",
            toSqFt = 720.0,
        ),
        InheritanceUnitDef(
            key = InheritanceLandUnitKey.BIGHA,
            labelBn = "বিঘা",
            toSqFt = 14400.0,
        ),
        InheritanceUnitDef(
            key = InheritanceLandUnitKey.ACRE,
            labelBn = "একর",
            toSqFt = 43560.0,
        ),
        InheritanceUnitDef(
            key = InheritanceLandUnitKey.SQFT,
            labelBn = "বর্গফুট",
            toSqFt = 1.0,
        ),
        InheritanceUnitDef(
            key = InheritanceLandUnitKey.SQM,
            labelBn = "বর্গমিটার",
            toSqFt = 10.7639,
        ),
    )

    /** Map lookup of land unit definitions keyed by [InheritanceLandUnitKey]. */
    val INHERITANCE_LAND_UNITS: Map<InheritanceLandUnitKey, InheritanceUnitDef> =
        INHERITANCE_LAND_UNIT_LIST.associateBy { it.key }

    /** Quick-fill land presets matching web `inheritance-workspace.tsx`. */
    val QUICK_LAND_PRESETS: List<QuickLandPreset> = listOf(
        QuickLandPreset(labelBn = "১০ শতক", value = 10.0, unit = InheritanceLandUnitKey.SHOTOK),
        QuickLandPreset(labelBn = "১ বিঘা (৩৩.০৬ শতক)", value = 1.0, unit = InheritanceLandUnitKey.BIGHA),
        QuickLandPreset(labelBn = "৫০ শতক", value = 50.0, unit = InheritanceLandUnitKey.SHOTOK),
        QuickLandPreset(labelBn = "১০০ শতক (১ একর)", value = 100.0, unit = InheritanceLandUnitKey.SHOTOK),
    )

    val INITIAL_FARAEZ: FaraezInput = FaraezInput(
        totalLand = DEFAULT_TOTAL_LAND,
        unit = DEFAULT_UNIT,
        deceasedGender = DeceasedGender.MALE,
        wivesCount = 1,
        husband = false,
        father = false,
        mother = false,
        sonsCount = 2,
        daughtersCount = 1,
        brothersCount = 0,
        sistersCount = 0,
    )

    val INITIAL_HINDU: HinduInput = HinduInput(
        totalLand = DEFAULT_TOTAL_LAND,
        unit = DEFAULT_UNIT,
        widowsCount = 1,
        sonsCount = 2,
        predeceasedSonsCount = 0,
        unmarriedDaughtersCount = 0,
        marriedDaughtersWithSonCount = 0,
        daughterSonsCount = 0,
        father = false,
        mother = false,
        fullBrothersCount = 0,
    )

    val INITIAL_ANNA: AnnaInput = AnnaInput(
        totalLand = DEFAULT_TOTAL_LAND,
        unit = DEFAULT_UNIT,
        partners = listOf(
            AnnaPartner(id = "p1", name = "অংশীদার ১", anna = 8),
            AnnaPartner(id = "p2", name = "অংশীদার ২", anna = 8),
        ),
    )

    val INITIAL_CUSTOM: CustomInput = CustomInput(
        totalLand = DEFAULT_TOTAL_LAND,
        unit = DEFAULT_UNIT,
        partners = listOf(
            CustomPartner(id = "cp1", name = "অংশীদার ১", ratio = 2.0),
            CustomPartner(id = "cp2", name = "অংশীদার ২", ratio = 1.0),
            CustomPartner(id = "cp3", name = "অংশীদার ৩", ratio = 1.0),
        ),
    )

    /** Clamps non-finite or negative floating-point amounts to `0.0`. */
    fun sanitizeNonNegative(value: Double): Double =
        if (value.isFinite() && value > 0.0) value else 0.0

    /** Converts [amount] in [unit] to square feet, sanitizing non-finite or negative values to `0.0`. */
    fun convertToSqFeet(amount: Double, unit: InheritanceLandUnitKey): Double {
        val safeAmount = sanitizeNonNegative(amount)
        val unitDef = INHERITANCE_LAND_UNITS[unit]
            ?: INHERITANCE_LAND_UNITS.getValue(InheritanceLandUnitKey.SHOTOK)
        return safeAmount * unitDef.toSqFt
    }

    /** Converts [sqFeet] into [unit], sanitizing non-finite, negative, or zero-divisor inputs to `0.0`. */
    fun convertFromSqFeet(sqFeet: Double, unit: InheritanceLandUnitKey): Double {
        val safeSqFeet = sanitizeNonNegative(sqFeet)
        val unitDef = INHERITANCE_LAND_UNITS[unit]
            ?: INHERITANCE_LAND_UNITS.getValue(InheritanceLandUnitKey.SHOTOK)
        if (!unitDef.toSqFt.isFinite() || unitDef.toSqFt <= 0.0) return 0.0
        return safeSqFeet / unitDef.toSqFt
    }
}
