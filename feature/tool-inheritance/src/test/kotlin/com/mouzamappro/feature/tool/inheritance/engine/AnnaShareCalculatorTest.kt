package com.mouzamappro.feature.tool.inheritance.engine

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class AnnaShareCalculatorTest {

    private val asciiDigitsRegex = Regex("[0-9]")

    @Test
    fun `converts Anna-Gonda-Kora-Kranti-Til round-trip accurately`() {
        val til = AnnaShareCalculator.convertAnnaPartsToTil(anna = 4, gonda = 5, kora = 2, kranti = 1, til = 10)
        val parts = AnnaShareCalculator.convertTilToAnnaParts(til)

        assertThat(parts).isEqualTo(AnnaParts(anna = 4, gonda = 5, kora = 2, kranti = 1, til = 10))
        assertThat(AnnaShareCalculator.convertAnnaPartsToTil(-1, -2, -3, -4, -5)).isEqualTo(0)
        assertThat(AnnaShareCalculator.convertTilToAnnaParts(-100)).isEqualTo(AnnaParts(0, 0, 0, 0, 0))
    }

    @Test
    fun `formats zero and composite til strings in Bengali`() {
        assertThat(AnnaShareCalculator.formatAnnaSummaryString(0)).isEqualTo("০ তিল")
        assertThat(AnnaShareCalculator.formatAnnaSummaryString(4_800)).isEqualTo("১ আনা")
        assertThat(
            AnnaShareCalculator.formatAnnaSummaryString(
                AnnaShareCalculator.convertAnnaPartsToTil(4, 5, 2, 1, 10),
            ),
        ).isEqualTo("৪ আনা ৫ গণ্ডা ২ কড়া ১ ক্রান্তি ১০ তিল")
    }

    @Test
    fun `handles exact 16 anna distribution without special banner`() {
        val res = AnnaShareCalculator.calculateAnnaInheritance(
            AnnaInput(
                totalLand = 100.0,
                unit = InheritanceLandUnitKey.SHOTOK,
                partners = listOf(
                    AnnaPartner(id = "p1", name = "ক", anna = 8),
                    AnnaPartner(id = "p2", name = "খ", anna = 8),
                ),
            ),
        )

        assertThat(res.isSpecialApplied).isFalse()
        assertThat(res.isSpecialWarning).isFalse()
        assertThat(res.totalDistributedLand).isWithin(1e-6).of(100.0)
        assertThat(res.remainingLand).isWithin(1e-6).of(0.0)
        assertThat(res.notesBn.first()).contains("১৬ আনা")
    }

    @Test
    fun `flags under-16 anna share as special non-warning and tracks remaining land`() {
        val res = AnnaShareCalculator.calculateAnnaInheritance(
            AnnaInput(
                totalLand = 80.0,
                unit = InheritanceLandUnitKey.SHOTOK,
                partners = listOf(
                    AnnaPartner(id = "1", name = "ক", anna = 8),
                    AnnaPartner(id = "2", name = "খ", anna = 4),
                ),
            ),
        )

        assertThat(res.totalDistributedLand).isWithin(1e-6).of(60.0)
        assertThat(res.remainingLand).isWithin(1e-6).of(20.0)
        assertThat(res.isSpecialApplied).isTrue()
        assertThat(res.isSpecialWarning).isFalse()
        assertThat(res.specialNoteTitleBn).isEqualTo("খতিয়ানের হিস্যা অপূর্ণ (১৬ আনার কম)")
        assertThat(asciiDigitsRegex.containsMatchIn(res.specialNoteDescriptionBn.orEmpty())).isFalse()
    }

    @Test
    fun `flags over-16 anna share with isSpecialWarning true`() {
        val res = AnnaShareCalculator.calculateAnnaInheritance(
            AnnaInput(
                totalLand = 80.0,
                unit = InheritanceLandUnitKey.SHOTOK,
                partners = listOf(
                    AnnaPartner(id = "1", name = "ক", anna = 10),
                    AnnaPartner(id = "2", name = "খ", anna = 8),
                ),
            ),
        )

        assertThat(res.isSpecialApplied).isTrue()
        assertThat(res.isSpecialWarning).isTrue()
        assertThat(res.specialNoteTitleBn).isEqualTo("সতর্কতা: মোট হিস্যা ১৬ আনা অতিক্রম করেছে!")
        assertThat(res.remainingLand).isEqualTo(0.0)
        assertThat(asciiDigitsRegex.containsMatchIn(res.specialNoteDescriptionBn.orEmpty())).isFalse()
    }
}
