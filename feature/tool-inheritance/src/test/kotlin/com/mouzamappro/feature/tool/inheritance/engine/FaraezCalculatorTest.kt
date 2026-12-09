package com.mouzamappro.feature.tool.inheritance.engine

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class FaraezCalculatorTest {

    private val asciiDigitsRegex = Regex("[0-9]")

    @Test
    fun `distributes Islamic Faraez shares accurately for wife, son, and two daughters`() {
        val res = FaraezCalculator.calculateFaraez(
            FaraezInput(
                totalLand = 100.0,
                unit = InheritanceLandUnitKey.SHOTOK,
                deceasedGender = DeceasedGender.MALE,
                wivesCount = 1,
                husband = false,
                father = false,
                mother = false,
                sonsCount = 1,
                daughtersCount = 2,
                brothersCount = 0,
                sistersCount = 0,
            ),
        )

        val wife = res.heirs.find { it.id == "wife" }
        val son = res.heirs.find { it.id == "son" }
        val daughter = res.heirs.find { it.id == "daughter" }
        assertThat(wife).isNotNull()
        assertThat(son).isNotNull()
        assertThat(daughter).isNotNull()

        assertThat(wife!!.percentage).isWithin(1e-6).of(12.5)
        assertThat(son!!.percentage).isWithin(1e-6).of(43.75)
        assertThat(daughter!!.percentage).isWithin(1e-6).of(43.75)
        assertThat(daughter.individualPercentage).isWithin(1e-6).of(21.875)
        assertThat(res.totalDistributedPercentage).isWithin(1e-6).of(100.0)
        assertThat(res.remainingLand).isWithin(1e-6).of(0.0)

        // Clean relationBn without "(২ জন)" suffix
        assertThat(daughter.relationBn).isEqualTo("কন্যা")
        assertThat(asciiDigitsRegex.containsMatchIn(daughter.shareFractionBn)).isFalse()
    }

    @Test
    fun `applies Aul when Quranic fixed shares exceed 100 percent`() {
        // Husband (1/4) + 2 Daughters (2/3) + Mother (1/6) + Father (1/6) = 15/12 = 125%
        val res = FaraezCalculator.calculateFaraez(
            FaraezInput(
                totalLand = 150.0,
                unit = InheritanceLandUnitKey.SHOTOK,
                deceasedGender = DeceasedGender.FEMALE,
                wivesCount = 0,
                husband = true,
                father = true,
                mother = true,
                sonsCount = 0,
                daughtersCount = 2,
                brothersCount = 0,
                sistersCount = 0,
            ),
        )

        assertThat(res.isSpecialApplied).isTrue()
        assertThat(res.specialNoteTitleBn).contains("আউল")
        assertThat(res.specialNoteDescriptionBn).contains("১২৫.০%")
        assertThat(asciiDigitsRegex.containsMatchIn(res.specialNoteDescriptionBn.orEmpty())).isFalse()
        assertThat(res.totalDistributedPercentage).isWithin(1e-6).of(100.0)
        assertThat(res.totalDistributedLand).isWithin(1e-6).of(150.0)

        val husband = res.heirs.first { it.id == "husband" }
        val daughters = res.heirs.first { it.id == "daughter" }
        assertThat(husband.percentage).isWithin(1e-6).of(20.0)
        assertThat(daughters.percentage).isWithin(1e-6).of((2.0 / 3.0) * (12.0 / 15.0) * 100.0)
        assertThat(daughters.relationBn).isEqualTo("কন্যা")
    }

    @Test
    fun `applies Umariyyatan when husband, mother, and father inherit with no children`() {
        val res = FaraezCalculator.calculateFaraez(
            FaraezInput(
                totalLand = 120.0,
                unit = InheritanceLandUnitKey.SHOTOK,
                deceasedGender = DeceasedGender.FEMALE,
                wivesCount = 0,
                husband = true,
                father = true,
                mother = true,
                sonsCount = 0,
                daughtersCount = 0,
                brothersCount = 0,
                sistersCount = 0,
            ),
        )

        val husband = res.heirs.first { it.id == "husband" }
        val mother = res.heirs.first { it.id == "mother" }
        val father = res.heirs.first { it.id == "father" }
        assertThat(husband.percentage).isWithin(1e-6).of(50.0)
        assertThat(mother.percentage).isWithin(1e-6).of(50.0 / 3.0)
        assertThat(father.percentage).isWithin(1e-6).of(100.0 / 3.0)
        assertThat(res.notesBn.any { it.contains("উমারিয়াতান") }).isTrue()
    }

    @Test
    fun `applies Radd when daughters and mother inherit without Asaba`() {
        val res = FaraezCalculator.calculateFaraez(
            FaraezInput(
                totalLand = 100.0,
                unit = InheritanceLandUnitKey.SHOTOK,
                deceasedGender = DeceasedGender.MALE,
                wivesCount = 0,
                husband = false,
                father = false,
                mother = true,
                sonsCount = 0,
                daughtersCount = 1,
                brothersCount = 0,
                sistersCount = 0,
            ),
        )

        assertThat(res.isSpecialApplied).isTrue()
        assertThat(res.specialNoteTitleBn).contains("রদ্দ")
        val mother = res.heirs.first { it.id == "mother" }
        val daughter = res.heirs.first { it.id == "daughter" }
        assertThat(mother.percentage).isWithin(1e-6).of(25.0)
        assertThat(daughter.percentage).isWithin(1e-6).of(75.0)
        assertThat(asciiDigitsRegex.containsMatchIn(mother.shareFractionBn)).isFalse()
        assertThat(asciiDigitsRegex.containsMatchIn(daughter.shareFractionBn)).isFalse()
    }

    @Test
    fun `handles multiple wives splitting spouse share equally`() {
        val res = FaraezCalculator.calculateFaraez(
            FaraezInput(
                totalLand = 80.0,
                unit = InheritanceLandUnitKey.SHOTOK,
                deceasedGender = DeceasedGender.MALE,
                wivesCount = 2,
                husband = false,
                father = false,
                mother = false,
                sonsCount = 1,
                daughtersCount = 0,
                brothersCount = 0,
                sistersCount = 0,
            ),
        )

        val wife = res.heirs.first { it.id == "wife" }
        assertThat(wife.count).isEqualTo(2)
        assertThat(wife.relationBn).isEqualTo("স্ত্রী")
        assertThat(wife.landAmount).isWithin(1e-6).of(10.0)
        assertThat(wife.individualLandAmount).isWithin(1e-6).of(5.0)
        assertThat(wife.legalNoteBn).contains("২ জন")
        assertThat(asciiDigitsRegex.containsMatchIn(wife.legalNoteBn.orEmpty())).isFalse()
    }

    @Test
    fun `gives father fixed 1-6 plus remainder as Asaba when only daughters exist`() {
        val res = FaraezCalculator.calculateFaraez(
            FaraezInput(
                totalLand = 60.0,
                unit = InheritanceLandUnitKey.SHOTOK,
                deceasedGender = DeceasedGender.MALE,
                wivesCount = 0,
                husband = false,
                father = true,
                mother = false,
                sonsCount = 0,
                daughtersCount = 1,
                brothersCount = 0,
                sistersCount = 0,
            ),
        )

        val daughter = res.heirs.first { it.id == "daughter" }
        val father = res.heirs.first { it.id == "father" }
        assertThat(daughter.percentage).isWithin(1e-6).of(50.0)
        assertThat(father.percentage).isWithin(1e-6).of(50.0)
        assertThat(res.isSpecialApplied).isFalse()
        assertThat(asciiDigitsRegex.containsMatchIn(father.shareFractionBn)).isFalse()
    }

    @Test
    fun `gives siblings remainder in 2-1 ratio as Asaba when no father or sons exist`() {
        // Daughter gets 1/2 (50%), remaining 50% split 2:1 between 1 brother and 1 sister (33.333% and 16.667%)
        val res = FaraezCalculator.calculateFaraez(
            FaraezInput(
                totalLand = 90.0,
                unit = InheritanceLandUnitKey.SHOTOK,
                deceasedGender = DeceasedGender.MALE,
                wivesCount = 0,
                husband = false,
                father = false,
                mother = false,
                sonsCount = 0,
                daughtersCount = 1,
                brothersCount = 1,
                sistersCount = 1,
            ),
        )

        val brother = res.heirs.first { it.id == "brother" }
        val sister = res.heirs.first { it.id == "sister" }
        assertThat(brother.landAmount).isWithin(1e-6).of(30.0)
        assertThat(sister.landAmount).isWithin(1e-6).of(15.0)
        assertThat(asciiDigitsRegex.containsMatchIn(brother.shareFractionBn)).isFalse()
        assertThat(asciiDigitsRegex.containsMatchIn(sister.shareFractionBn)).isFalse()
    }

    @Test
    fun `sanitizes zero, negative, NaN, and Infinity totalLand and negative counts`() {
        listOf(0.0, -25.0, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY).forEach { invalidLand ->
            val res = FaraezCalculator.calculateFaraez(
                FaraezInput(
                    totalLand = invalidLand,
                    unit = InheritanceLandUnitKey.SHOTOK,
                    deceasedGender = DeceasedGender.MALE,
                    wivesCount = -1,
                    sonsCount = -3,
                    daughtersCount = 1,
                ),
            )

            assertThat(res.totalLand).isEqualTo(0.0)
            assertThat(res.totalSqFeet).isEqualTo(0.0)
            assertThat(res.totalDistributedLand).isEqualTo(0.0)
            assertThat(res.remainingLand).isEqualTo(0.0)
            assertThat(res.heirs.all { it.landAmount == 0.0 && it.sqFeet == 0.0 }).isTrue()
        }
    }
}
