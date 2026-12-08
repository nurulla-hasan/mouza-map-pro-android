package com.mouzamappro.feature.tool.unitconverter.engine

/**
 * Pure-Kotlin calculator for converting traditional Bengali Khatian shares
 * (Anna-Gonda-Kora-Kranti-Til, 16 Anna = 76,800 Til) into land area.
 */
object KhatianShareCalculator {

    private const val TIL_PER_ANNA = 4800
    private const val TIL_PER_GONDA = 240
    private const val TIL_PER_KORA = 60
    private const val TIL_PER_KRANTI = 20

    private const val SQFT_PER_SHOTOK = 435.6
    private const val SQFT_PER_KATHA = 720.0

    /** Computes share fraction, percentage, Bengali description, and owner land area from [input]. */
    fun calculateKhatianShareToLand(input: KhatianShareInput): KhatianShareResult {
        val safeTotalLand = if (input.totalLand.isFinite()) maxOf(0.0, input.totalLand) else 0.0
        val anna = maxOf(0, input.anna)
        val gonda = maxOf(0, input.gonda)
        val kora = maxOf(0, input.kora)
        val kranti = maxOf(0, input.kranti)
        val til = maxOf(0, input.til)

        val totalTil = (anna * TIL_PER_ANNA) +
            (gonda * TIL_PER_GONDA) +
            (kora * TIL_PER_KORA) +
            (kranti * TIL_PER_KRANTI) +
            til

        val shareFraction = totalTil.toDouble() / TOTAL_TIL_IN_16_ANNA.toDouble()
        val sharePercentage = shareFraction * 100.0

        val unitDef = AREA_UNITS[input.unit] ?: AREA_UNITS.getValue(AreaUnitKey.SHOTOK)
        val totalPlotSqFt = safeTotalLand * unitDef.toSqFt
        val ownerLandInSqFt = totalPlotSqFt * shareFraction
        val ownerLandInShotok = ownerLandInSqFt / SQFT_PER_SHOTOK
        val ownerLandInKatha = ownerLandInSqFt / SQFT_PER_KATHA
        val ownerLandInSelectedUnit = if (unitDef.toSqFt == 0.0) 0.0 else ownerLandInSqFt / unitDef.toSqFt

        val parts = mutableListOf<String>()
        if (anna > 0) parts += "${UnitNumberFormatter.toBnDigits(anna)} আনা"
        if (gonda > 0) parts += "${UnitNumberFormatter.toBnDigits(gonda)} গণ্ডা"
        if (kora > 0) parts += "${UnitNumberFormatter.toBnDigits(kora)} কড়া"
        if (kranti > 0) parts += "${UnitNumberFormatter.toBnDigits(kranti)} ক্রান্তি"
        if (til > 0 || parts.isEmpty()) parts += "${UnitNumberFormatter.toBnDigits(til)} তিল"

        return KhatianShareResult(
            totalTil = totalTil,
            shareFraction = shareFraction,
            sharePercentage = sharePercentage,
            annaDescription = parts.joinToString(" "),
            ownerLandInShotok = ownerLandInShotok,
            ownerLandInSqFt = ownerLandInSqFt,
            ownerLandInKatha = ownerLandInKatha,
            ownerLandInSelectedUnit = ownerLandInSelectedUnit,
        )
    }
}
