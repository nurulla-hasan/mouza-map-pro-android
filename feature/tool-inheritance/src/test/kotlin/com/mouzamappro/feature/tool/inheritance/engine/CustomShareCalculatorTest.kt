package com.mouzamappro.feature.tool.inheritance.engine

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class CustomShareCalculatorTest {

    private val asciiDigitsRegex = Regex("[0-9]")

    @Test
    fun `distributes custom partner ratios proportionally with clean Bengali labels`() {
        val res = CustomShareCalculator.calculateCustomInheritance(
            CustomInput(
                totalLand = 100.0,
                unit = InheritanceLandUnitKey.SHOTOK,
                partners = listOf(
                    CustomPartner(id = "1", name = "ক", ratio = 1.0),
                    CustomPartner(id = "2", name = "খ", ratio = 3.0),
                ),
            ),
        )

        assertThat(res.heirs).hasSize(2)
        assertThat(res.heirs[0].landAmount).isWithin(1e-6).of(25.0)
        assertThat(res.heirs[1].landAmount).isWithin(1e-6).of(75.0)
        assertThat(res.heirs[0].shareFractionBn).isEqualTo("১ / ৪ অংশ")
        assertThat(res.heirs[1].legalNoteBn).isEqualTo("নির্ধারিত অনুপাত: ৩")
        assertThat(res.notesBn.first()).contains("৪")
        assertThat(asciiDigitsRegex.containsMatchIn(res.notesBn.first())).isFalse()
    }

    @Test
    fun `handles fractional ratios and zero-ratio safe guard`() {
        val zeroRes = CustomShareCalculator.calculateCustomInheritance(
            CustomInput(
                totalLand = 50.0,
                unit = InheritanceLandUnitKey.SHOTOK,
                partners = listOf(
                    CustomPartner(id = "1", name = "ক", ratio = 0.0),
                    CustomPartner(id = "2", name = "খ", ratio = -2.0),
                    CustomPartner(id = "3", name = "গ", ratio = Double.NaN),
                ),
            ),
        )

        assertThat(zeroRes.heirs).isEmpty()
        assertThat(zeroRes.totalDistributedLand).isEqualTo(0.0)
        assertThat(zeroRes.remainingLand).isWithin(1e-6).of(50.0)

        val fractional = CustomShareCalculator.calculateCustomInheritance(
            CustomInput(
                totalLand = 30.0,
                unit = InheritanceLandUnitKey.SHOTOK,
                partners = listOf(
                    CustomPartner(id = "1", name = "", ratio = 1.5),
                    CustomPartner(id = "2", name = "খ", ratio = 1.5),
                ),
            ),
        )
        assertThat(fractional.heirs[0].name).isEqualTo("অংশীদার ১")
        assertThat(fractional.heirs[0].shareFractionBn).isEqualTo("১.৫ / ৩ অংশ")
        assertThat(fractional.heirs[0].landAmount).isWithin(1e-6).of(15.0)
    }
}
