package com.mouzamappro.feature.tool.unitconverter.engine

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ConversionEngineTest {

    @Test
    fun `converts area pairs symmetrically between shotok, sqft, katha, and acre`() {
        assertThat(ConversionEngine.convertAreaPair(1.0, AreaUnitKey.SHOTOK, AreaUnitKey.SQFT))
            .isWithin(1e-9).of(435.6)
        assertThat(ConversionEngine.convertAreaPair(100.0, AreaUnitKey.SHOTOK, AreaUnitKey.ACRE))
            .isWithin(1e-9).of(1.0)
        assertThat(ConversionEngine.convertAreaPair(720.0, AreaUnitKey.SQFT, AreaUnitKey.KATHA))
            .isWithin(1e-9).of(1.0)
        assertThat(ConversionEngine.convertAreaPair(Double.NaN, AreaUnitKey.SHOTOK, AreaUnitKey.SQFT))
            .isEqualTo(0.0)
        assertThat(ConversionEngine.convertAreaPair(Double.POSITIVE_INFINITY, AreaUnitKey.SHOTOK, AreaUnitKey.SQFT))
            .isEqualTo(0.0)
    }

    @Test
    fun `converts regional area units KANI_STD, KEDAR, and PAKHI accurately`() {
        assertThat(ConversionEngine.convertAreaPair(1.0, AreaUnitKey.KANI_STD, AreaUnitKey.SHOTOK))
            .isWithin(1e-9).of(40.0)
        assertThat(ConversionEngine.convertAreaPair(1.0, AreaUnitKey.KEDAR, AreaUnitKey.SHOTOK))
            .isWithin(1e-9).of(33.0)
        assertThat(ConversionEngine.convertAreaPair(1.0, AreaUnitKey.PAKHI, AreaUnitKey.SHOTOK))
            .isWithin(1e-9).of(30.0)
    }

    @Test
    fun `convertAreaToAll returns all 16 area units consistently from base amount`() {
        val results = ConversionEngine.convertAreaToAll(1.0, AreaUnitKey.ACRE)
        assertThat(results).hasSize(16)

        val byKey = results.associateBy { it.unit.key }
        assertThat(byKey.getValue(AreaUnitKey.ACRE).value).isWithin(1e-9).of(1.0)
        assertThat(byKey.getValue(AreaUnitKey.SHOTOK).value).isWithin(1e-9).of(100.0)
        assertThat(byKey.getValue(AreaUnitKey.SQFT).value).isWithin(1e-9).of(43560.0)
        assertThat(byKey.getValue(AreaUnitKey.SQFT).formattedBn).isEqualTo("৪৩,৫৬০")
        assertThat(byKey.getValue(AreaUnitKey.SQFT).formattedEn).isEqualTo("43,560")

        val nanResults = ConversionEngine.convertAreaToAll(Double.NaN, AreaUnitKey.SHOTOK)
        assertThat(nanResults.all { it.value == 0.0 && it.formattedBn == "০" }).isTrue()
    }

    @Test
    fun `converts all 11 length units accurately`() {
        assertThat(ConversionEngine.convertLengthPair(1.0, LengthUnitKey.CHAIN, LengthUnitKey.FOOT))
            .isWithin(1e-9).of(66.0)
        assertThat(ConversionEngine.convertLengthPair(1.0, LengthUnitKey.CHAIN, LengthUnitKey.LINK))
            .isWithin(1e-9).of(100.0)
        assertThat(ConversionEngine.convertLengthPair(10.0, LengthUnitKey.HAAT, LengthUnitKey.FOOT))
            .isWithin(1e-9).of(15.0)
        assertThat(ConversionEngine.convertLengthPair(12.0, LengthUnitKey.INCH, LengthUnitKey.FOOT))
            .isWithin(1e-9).of(1.0)
        assertThat(ConversionEngine.convertLengthPair(1.0, LengthUnitKey.GAJ, LengthUnitKey.FOOT))
            .isWithin(1e-9).of(3.0)
        assertThat(ConversionEngine.convertLengthPair(1.0, LengthUnitKey.GAJ, LengthUnitKey.GIRA))
            .isWithin(1e-9).of(16.0)
        assertThat(ConversionEngine.convertLengthPair(1.0, LengthUnitKey.RASHI, LengthUnitKey.CHAIN))
            .isWithin(1e-9).of(2.0)
        assertThat(ConversionEngine.convertLengthPair(1.0, LengthUnitKey.KILOMETER, LengthUnitKey.METER))
            .isWithin(1e-9).of(1000.0)
        assertThat(ConversionEngine.convertLengthPair(1.0, LengthUnitKey.MILE, LengthUnitKey.CHAIN))
            .isWithin(1e-9).of(80.0)

        val allLengths = ConversionEngine.convertLengthToAll(1.0, LengthUnitKey.CHAIN)
        assertThat(allLengths).hasSize(11)
        val byKey = allLengths.associateBy { it.unit.key }
        assertThat(byKey.getValue(LengthUnitKey.FOOT).value).isWithin(1e-9).of(66.0)
        assertThat(byKey.getValue(LengthUnitKey.LINK).value).isWithin(1e-9).of(100.0)

        assertThat(ConversionEngine.convertLengthPair(Double.NaN, LengthUnitKey.FOOT, LengthUnitKey.METER))
            .isEqualTo(0.0)
    }

    @Test
    fun `builds area and length multiplier tables across standard steps`() {
        val areaTable = ConversionEngine.buildAreaMultiplierTable(AreaUnitKey.SHOTOK, AreaUnitKey.SQFT)
        assertThat(areaTable).hasSize(7)
        assertThat(areaTable.map { it.multiple }).containsExactly(1, 2, 5, 10, 20, 50, 100).inOrder()
        assertThat(areaTable.first().convertedValue).isWithin(1e-9).of(435.6)
        assertThat(areaTable.first().formattedBn).isEqualTo("৪৩৫.৬")
        assertThat(areaTable.last().convertedValue).isWithin(1e-9).of(43560.0)
        assertThat(areaTable.last().formattedBn).isEqualTo("৪৩,৫৬০")

        val lengthTable = ConversionEngine.buildLengthMultiplierTable(LengthUnitKey.CHAIN, LengthUnitKey.FOOT)
        assertThat(lengthTable).hasSize(7)
        assertThat(lengthTable[2].multiple).isEqualTo(5)
        assertThat(lengthTable[2].convertedValue).isWithin(1e-9).of(330.0)
        assertThat(lengthTable[2].formattedBn).isEqualTo("৩৩০")
    }
}
