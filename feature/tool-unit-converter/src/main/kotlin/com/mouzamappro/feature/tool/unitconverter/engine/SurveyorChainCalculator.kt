package com.mouzamappro.feature.tool.unitconverter.engine

/**
 * Pure-Kotlin Gunter surveyor chain area calculator supporting Link, Foot, and Haat inputs.
 */
object SurveyorChainCalculator {

    private const val SQFT_PER_SQLINK = 0.4356
    private const val SQFT_PER_SQHAAT = 2.25
    private const val SQFT_PER_SHOTOK = 435.6
    private const val SQFT_PER_KATHA = 720.0
    private const val SQFT_PER_CHHATAK = 45.0
    private const val SQFT_PER_BIGHA = 14400.0
    private const val SQFT_PER_ACRE = 43560.0

    /** Computes rectangular land area across standard Bangladesh units from [input]. */
    fun calculateSurveyorChainArea(input: SurveyorChainInput): SurveyorChainResult {
        val validLength = if (input.length.isFinite()) maxOf(0.0, input.length) else 0.0
        val validWidth = if (input.width.isFinite()) maxOf(0.0, input.width) else 0.0

        val totalSqFeet: Double
        val totalSqLinks: Double
        when (input.unitType) {
            SurveyorChainUnitType.LINK -> {
                totalSqLinks = validLength * validWidth
                totalSqFeet = totalSqLinks * SQFT_PER_SQLINK
            }
            SurveyorChainUnitType.FOOT -> {
                totalSqFeet = validLength * validWidth
                totalSqLinks = totalSqFeet / SQFT_PER_SQLINK
            }
            SurveyorChainUnitType.HAAT -> {
                totalSqFeet = validLength * validWidth * SQFT_PER_SQHAAT
                totalSqLinks = totalSqFeet / SQFT_PER_SQLINK
            }
        }

        return SurveyorChainResult(
            totalSqFeet = totalSqFeet,
            totalSqLinks = totalSqLinks,
            shotok = totalSqFeet / SQFT_PER_SHOTOK,
            katha = totalSqFeet / SQFT_PER_KATHA,
            chhatak = totalSqFeet / SQFT_PER_CHHATAK,
            bigha = totalSqFeet / SQFT_PER_BIGHA,
            acre = totalSqFeet / SQFT_PER_ACRE,
        )
    }
}
