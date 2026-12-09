package com.mouzamappro.feature.tool.inheritance.engine

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class HinduInheritanceCalculatorTest {

    private val asciiDigitsRegex = Regex("[0-9]")

    @Test
    fun `calculates Dayabhaga Tier 1 including 1937 Widow share and predeceased son branch`() {
        val res = HinduInheritanceCalculator.calculateHinduInheritance(
            HinduInput(
                totalLand = 120.0,
                unit = InheritanceLandUnitKey.SHOTOK,
                widowsCount = 2,
                sonsCount = 2,
                predeceasedSonsCount = 1,
                unmarriedDaughtersCount = 1,
                marriedDaughtersWithSonCount = 0,
                daughterSonsCount = 0,
                father = false,
                mother = false,
                fullBrothersCount = 0,
            ),
        )

        // 2 living sons + 1 predeceased son branch + 1 collective widow unit = 4 units (30 shotok/unit)
        val widow = res.heirs.first { it.id == "widow" }
        val son = res.heirs.first { it.id == "son" }
        val predBranch = res.heirs.first { it.id == "predeceased_son_branch" }

        assertThat(res.isSpecialApplied).isTrue()
        assertThat(widow.relationBn).isEqualTo("বিধবা স্ত্রী")
        assertThat(widow.landAmount).isWithin(1e-6).of(30.0)
        assertThat(widow.individualLandAmount).isWithin(1e-6).of(15.0)
        assertThat(son.relationBn).isEqualTo("পুত্র")
        assertThat(son.landAmount).isWithin(1e-6).of(60.0)
        assertThat(son.individualLandAmount).isWithin(1e-6).of(30.0)
        assertThat(predBranch.relationBn).isEqualTo("মৃত পুত্রের পরিবার")
        assertThat(predBranch.landAmount).isWithin(1e-6).of(30.0)
        assertThat(res.heirs.none { it.id == "unmarried_daughter" }).isTrue()
        assertThat(asciiDigitsRegex.containsMatchIn(widow.shareFractionBn)).isFalse()
        assertThat(asciiDigitsRegex.containsMatchIn(son.shareFractionBn)).isFalse()
    }

    @Test
    fun `gives widow 100 percent in Tier 2 when no male issue exists`() {
        val res = HinduInheritanceCalculator.calculateHinduInheritance(
            HinduInput(
                totalLand = 50.0,
                unit = InheritanceLandUnitKey.SHOTOK,
                widowsCount = 2,
                sonsCount = 0,
                predeceasedSonsCount = 0,
                unmarriedDaughtersCount = 2,
            ),
        )

        assertThat(res.isSpecialApplied).isTrue()
        assertThat(res.heirs).hasSize(1)
        val widow = res.heirs.first()
        assertThat(widow.id).isEqualTo("widow")
        assertThat(widow.landAmount).isWithin(1e-6).of(50.0)
        assertThat(widow.individualLandAmount).isWithin(1e-6).of(25.0)
        assertThat(asciiDigitsRegex.containsMatchIn(widow.shareFractionBn)).isFalse()
    }

    @Test
    fun `unmarried daughters exclude married daughters in Tier 3A`() {
        val res = HinduInheritanceCalculator.calculateHinduInheritance(
            HinduInput(
                totalLand = 60.0,
                unit = InheritanceLandUnitKey.SHOTOK,
                widowsCount = 0,
                sonsCount = 0,
                predeceasedSonsCount = 0,
                unmarriedDaughtersCount = 2,
                marriedDaughtersWithSonCount = 3,
                daughterSonsCount = 1,
            ),
        )

        assertThat(res.heirs).hasSize(1)
        val unmarried = res.heirs.first()
        assertThat(unmarried.id).isEqualTo("unmarried_daughter")
        assertThat(unmarried.relationBn).isEqualTo("কুমারী কন্যা")
        assertThat(unmarried.landAmount).isWithin(1e-6).of(60.0)
        assertThat(unmarried.individualLandAmount).isWithin(1e-6).of(30.0)
        assertThat(asciiDigitsRegex.containsMatchIn(unmarried.shareFractionBn)).isFalse()
    }

    @Test
    fun `follows Tiers 3B through 7 priority ladder strictly`() {
        // Tier 3B: Married daughters with son
        val tier3b = HinduInheritanceCalculator.calculateHinduInheritance(
            HinduInput(
                totalLand = 40.0,
                widowsCount = 0,
                sonsCount = 0,
                marriedDaughtersWithSonCount = 2,
                daughterSonsCount = 1,
            ),
        )
        assertThat(tier3b.heirs.map { it.id }).containsExactly("married_daughter_with_son")
        assertThat(tier3b.heirs.first().individualLandAmount).isWithin(1e-6).of(20.0)

        // Tier 4: Daughter's sons
        val tier4 = HinduInheritanceCalculator.calculateHinduInheritance(
            HinduInput(
                totalLand = 40.0,
                widowsCount = 0,
                sonsCount = 0,
                daughterSonsCount = 4,
                father = true,
            ),
        )
        assertThat(tier4.heirs.map { it.id }).containsExactly("daughter_son")
        assertThat(tier4.heirs.first().individualLandAmount).isWithin(1e-6).of(10.0)

        // Tier 5: Father
        val tier5 = HinduInheritanceCalculator.calculateHinduInheritance(
            HinduInput(
                totalLand = 40.0,
                widowsCount = 0,
                sonsCount = 0,
                father = true,
                mother = true,
            ),
        )
        assertThat(tier5.heirs.map { it.id }).containsExactly("father")
        assertThat(tier5.heirs.first().landAmount).isWithin(1e-6).of(40.0)

        // Tier 6: Mother
        val tier6 = HinduInheritanceCalculator.calculateHinduInheritance(
            HinduInput(
                totalLand = 40.0,
                widowsCount = 0,
                sonsCount = 0,
                mother = true,
                fullBrothersCount = 2,
            ),
        )
        assertThat(tier6.heirs.map { it.id }).containsExactly("mother")
        assertThat(tier6.heirs.first().landAmount).isWithin(1e-6).of(40.0)

        // Tier 7: Full brothers
        val tier7 = HinduInheritanceCalculator.calculateHinduInheritance(
            HinduInput(
                totalLand = 40.0,
                widowsCount = 0,
                sonsCount = 0,
                fullBrothersCount = 2,
            ),
        )
        assertThat(tier7.heirs.map { it.id }).containsExactly("full_brother")
        assertThat(tier7.heirs.first().relationBn).isEqualTo("সহোদর ভাই")
        assertThat(tier7.heirs.first().individualLandAmount).isWithin(1e-6).of(20.0)
    }

    @Test
    fun `sanitizes negative or non-finite totalLand and negative counts`() {
        val res = HinduInheritanceCalculator.calculateHinduInheritance(
            HinduInput(
                totalLand = Double.NaN,
                widowsCount = -2,
                sonsCount = -1,
                fullBrothersCount = 2,
            ),
        )

        assertThat(res.totalLand).isEqualTo(0.0)
        assertThat(res.totalSqFeet).isEqualTo(0.0)
        assertThat(res.totalDistributedLand).isEqualTo(0.0)
        assertThat(res.heirs.first().id).isEqualTo("full_brother")
    }
}
