package com.mouzamappro.feature.tool.unitconverter.engine

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class KhatianShareCalculatorTest {

    @Test
    fun `computes full 16 anna share accurately`() {
        val full = KhatianShareCalculator.calculateKhatianShareToLand(
            KhatianShareInput(
                totalLand = 100.0,
                unit = AreaUnitKey.SHOTOK,
                anna = 16,
                gonda = 0,
                kora = 0,
                kranti = 0,
                til = 0,
            ),
        )
        assertThat(full.totalTil).isEqualTo(76_800)
        assertThat(full.shareFraction).isWithin(1e-9).of(1.0)
        assertThat(full.sharePercentage).isWithin(1e-9).of(100.0)
        assertThat(full.ownerLandInShotok).isWithin(1e-9).of(100.0)
        assertThat(full.annaDescription).isEqualTo("১৬ আনা")
    }

    @Test
    fun `computes half share 8 anna accurately`() {
        val half = KhatianShareCalculator.calculateKhatianShareToLand(
            KhatianShareInput(
                totalLand = 720.0,
                unit = AreaUnitKey.SQFT,
                anna = 8,
                gonda = 0,
                kora = 0,
                kranti = 0,
                til = 0,
            ),
        )
        assertThat(half.totalTil).isEqualTo(38_400)
        assertThat(half.sharePercentage).isWithin(1e-9).of(50.0)
        assertThat(half.ownerLandInKatha).isWithin(1e-9).of(0.5)
        assertThat(half.ownerLandInSelectedUnit).isWithin(1e-9).of(360.0)
        assertThat(half.annaDescription).isEqualTo("৮ আনা")
    }

    @Test
    fun `falls back to zero til description when all share parts are zero`() {
        val zero = KhatianShareCalculator.calculateKhatianShareToLand(
            KhatianShareInput(
                totalLand = 10.0,
                unit = AreaUnitKey.SHOTOK,
                anna = 0,
                gonda = 0,
                kora = 0,
                kranti = 0,
                til = 0,
            ),
        )
        assertThat(zero.totalTil).isEqualTo(0)
        assertThat(zero.ownerLandInShotok).isEqualTo(0.0)
        assertThat(zero.annaDescription).isEqualTo("০ তিল")
    }

    @Test
    fun `computes mixed anna gonda kora kranti til shares and clamps negatives`() {
        val mixed = KhatianShareCalculator.calculateKhatianShareToLand(
            KhatianShareInput(
                totalLand = 160.0,
                unit = AreaUnitKey.SHOTOK,
                anna = 2,
                gonda = 10,
                kora = 2,
                kranti = 1,
                til = 10,
            ),
        )
        // 2*4800 + 10*240 + 2*60 + 1*20 + 10 = 9600 + 2400 + 120 + 20 + 10 = 12150
        assertThat(mixed.totalTil).isEqualTo(12_150)
        assertThat(mixed.annaDescription).isEqualTo("২ আনা ১০ গণ্ডা ২ কড়া ১ ক্রান্তি ১০ তিল")
        assertThat(mixed.ownerLandInShotok).isWithin(1e-9).of(160.0 * (12_150.0 / 76_800.0))

        val clamped = KhatianShareCalculator.calculateKhatianShareToLand(
            KhatianShareInput(
                totalLand = -50.0,
                unit = AreaUnitKey.SHOTOK,
                anna = -2,
                gonda = -1,
                kora = -1,
                kranti = -1,
                til = -5,
            ),
        )
        assertThat(clamped.totalTil).isEqualTo(0)
        assertThat(clamped.ownerLandInSqFt).isEqualTo(0.0)
        assertThat(clamped.annaDescription).isEqualTo("০ তিল")
    }
}
