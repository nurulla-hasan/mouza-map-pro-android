package com.mouzamappro.feature.tool.inheritance.engine

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class InheritanceReportFormatterTest {

    @Test
    fun `generates Faraez report with single count label and individual shares`() {
        val summary = FaraezCalculator.calculateFaraez(
            FaraezInput(
                totalLand = 33.0,
                unit = InheritanceLandUnitKey.SHOTOK,
                deceasedGender = DeceasedGender.MALE,
                wivesCount = 1,
                sonsCount = 2,
                daughtersCount = 1,
            ),
        )

        val report = InheritanceReportFormatter.generateInheritanceReport(
            summary = summary,
            dateLabelBn = "৯ ডিসেম্বর, ২০২৬",
        )

        assertThat(report).contains("📋 জমি বণ্টন ও উত্তরাধিকার হিসাব বিবরণী")
        assertThat(report).contains("তারিখ: ৯ ডিসেম্বর, ২০২৬")
        assertThat(report).contains("পদ্ধতি: ইসলামিক ফারায়েজ (মুসলিম উত্তরাধিকার আইন)")
        assertThat(report).contains("মোট জমি: ৩৩.০০ শতক (Decimal)")
        // Single non-duplicated count suffix for sons (count = 2)
        assertThat(report).contains("২. পুত্র (২ জন)")
        assertThat(report).doesNotContain("(২ জন) (২ জন)")
        assertThat(report).contains("জনপ্রতি প্রাপ্য:")
        // Wife has count = 1, so no count suffix
        assertThat(report).contains("১. স্ত্রী\n")
        assertThat(report).doesNotContain("অবশিষ্ট জমি:")
        assertThat(report).contains("https://mouzamappro.com/tools/inheritance-calculator")
    }

    @Test
    fun `includes remaining land and legal notes in under-16 Anna report`() {
        val summary = AnnaShareCalculator.calculateAnnaInheritance(
            AnnaInput(
                totalLand = 80.0,
                unit = InheritanceLandUnitKey.SHOTOK,
                partners = listOf(
                    AnnaPartner(id = "p1", name = "অংশীদার ১", anna = 8),
                    AnnaPartner(id = "p2", name = "অংশীদার ২", anna = 4),
                ),
            ),
        )

        val report = InheritanceReportFormatter.generateInheritanceReport(
            summary = summary,
            dateLabelBn = "৯ ডিসেম্বর, ২০২৬",
        )

        assertThat(report).contains("পদ্ধতি: ১৬ আনা খতিয়ান হিস্যা বণ্টন")
        assertThat(report).contains("মোট বণ্টিত জমি: ৬০.০০ শতক (Decimal)")
        assertThat(report).contains("মোট শতাংশ: ৭৫.০০%")
        assertThat(report).contains("অবশিষ্ট জমি: ২০.০০ শতক (Decimal)")
        assertThat(report).contains("আইনি ও প্রযুক্তিগত পর্যবেক্ষণ:")
        assertThat(report).contains("• মোট হিস্যা ১৬ আনা পূর্ণ হয়নি।")
        assertThat(report).doesNotContain("জনপ্রতি প্রাপ্য:")
    }

    @Test
    fun `generates Hindu report with clean predeceased son count suffix`() {
        val summary = HinduInheritanceCalculator.calculateHinduInheritance(
            HinduInput(
                totalLand = 90.0,
                unit = InheritanceLandUnitKey.SHOTOK,
                widowsCount = 2,
                sonsCount = 1,
                predeceasedSonsCount = 2,
            ),
        )

        val report = InheritanceReportFormatter.generateInheritanceReport(
            summary = summary,
            dateLabelBn = "৯ ডিসেম্বর, ২০২৬",
        )

        assertThat(report).contains("পদ্ধতি: হিন্দু উত্তরাধিকার আইন (দায়ভাগ মতবাদ ও ১৯৩৭ আইন)")
        assertThat(report).contains("১. বিধবা স্ত্রী (২ জন)")
        assertThat(report).contains("৩. মৃত পুত্রের পরিবার (২ জন)")
        assertThat(report).doesNotContain("(২ জন) (২ জন)")
    }

    @Test
    fun `formats Bengali numbers, percentages, and unit conversions safely on edge inputs`() {
        assertThat(InheritanceNumberFormatter.formatBnNumber(Double.NaN)).isEqualTo("০")
        assertThat(InheritanceNumberFormatter.formatBnNumber(-0.0)).isEqualTo("০.০০")
        assertThat(InheritanceNumberFormatter.formatBnNumber(43560.0)).isEqualTo("৪৩,৫৬০.০০")
        assertThat(InheritanceNumberFormatter.formatBnPercent(Double.POSITIVE_INFINITY)).isEqualTo("০%")
        assertThat(InheritanceNumberFormatter.formatBnPercent(-0.0)).isEqualTo("০.০০%")
        assertThat(InheritanceNumberFormatter.formatBnPercent(12.5)).isEqualTo("১২.৫০%")

        assertThat(InheritanceConstants.convertToSqFeet(-5.0, InheritanceLandUnitKey.SHOTOK)).isEqualTo(0.0)
        assertThat(InheritanceConstants.convertToSqFeet(1.0, InheritanceLandUnitKey.BIGHA)).isWithin(1e-6).of(14400.0)
        assertThat(InheritanceConstants.convertFromSqFeet(435.6, InheritanceLandUnitKey.SHOTOK)).isWithin(1e-6).of(1.0)
        assertThat(InheritanceConstants.convertFromSqFeet(Double.NaN, InheritanceLandUnitKey.ACRE)).isEqualTo(0.0)
    }
}
