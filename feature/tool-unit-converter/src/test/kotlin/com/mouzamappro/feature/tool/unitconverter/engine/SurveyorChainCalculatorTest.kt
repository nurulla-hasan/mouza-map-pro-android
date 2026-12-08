package com.mouzamappro.feature.tool.unitconverter.engine

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class SurveyorChainCalculatorTest {

    @Test
    fun `computes gunter surveyor chain area in links, feet, and haat`() {
        // 1000 x 100 sq links = 100,000 sq links = 43,560 sqft = 100 shotok = 1 acre
        val acreFromLinks = SurveyorChainCalculator.calculateSurveyorChainArea(
            SurveyorChainInput(
                length = 1000.0,
                width = 100.0,
                unitType = SurveyorChainUnitType.LINK,
            ),
        )
        assertThat(acreFromLinks.totalSqLinks).isWithin(1e-6).of(100_000.0)
        assertThat(acreFromLinks.totalSqFeet).isWithin(1e-6).of(43_560.0)
        assertThat(acreFromLinks.shotok).isWithin(1e-6).of(100.0)
        assertThat(acreFromLinks.acre).isWithin(1e-6).of(1.0)
        assertThat(acreFromLinks.katha).isWithin(1e-6).of(43_560.0 / 720.0)
        assertThat(acreFromLinks.chhatak).isWithin(1e-6).of(43_560.0 / 45.0)
        assertThat(acreFromLinks.bigha).isWithin(1e-6).of(43_560.0 / 14_400.0)

        val fromHaat = SurveyorChainCalculator.calculateSurveyorChainArea(
            SurveyorChainInput(
                length = 10.0,
                width = 20.0,
                unitType = SurveyorChainUnitType.HAAT,
            ),
        )
        assertThat(fromHaat.totalSqFeet).isWithin(1e-9).of(450.0)
        assertThat(fromHaat.chhatak).isWithin(1e-9).of(10.0)

        val fromFoot = SurveyorChainCalculator.calculateSurveyorChainArea(
            SurveyorChainInput(
                length = 30.0,
                width = 24.0,
                unitType = SurveyorChainUnitType.FOOT,
            ),
        )
        assertThat(fromFoot.totalSqFeet).isWithin(1e-9).of(720.0)
        assertThat(fromFoot.katha).isWithin(1e-9).of(1.0)
    }

    @Test
    fun `clamps negative and non-finite inputs to zero`() {
        val negative = SurveyorChainCalculator.calculateSurveyorChainArea(
            SurveyorChainInput(
                length = -5.0,
                width = 10.0,
                unitType = SurveyorChainUnitType.FOOT,
            ),
        )
        assertThat(negative.totalSqFeet).isEqualTo(0.0)
        assertThat(negative.shotok).isEqualTo(0.0)

        val nanInput = SurveyorChainCalculator.calculateSurveyorChainArea(
            SurveyorChainInput(
                length = Double.NaN,
                width = Double.POSITIVE_INFINITY,
                unitType = SurveyorChainUnitType.LINK,
            ),
        )
        assertThat(nanInput.totalSqFeet).isEqualTo(0.0)
        assertThat(nanInput.totalSqLinks).isEqualTo(0.0)
    }
}
