package com.mouzamappro.feature.tool.unitconverter.engine

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class UnitReportFormatterTest {

    @Test
    fun `generateAllInOneReport renders header, 16 units, formulas, and footer link`() {
        val results = ConversionEngine.convertAreaToAll(1.0, AreaUnitKey.ACRE)
        val report = UnitReportFormatter.generateAllInOneReport(
            inputValue = 1.0,
            inputUnitLabelBn = AREA_UNITS.getValue(AreaUnitKey.ACRE).labelBn,
            results = results,
            dateLabelBn = "৮ ডিসেম্বর, ২০২৬",
        )

        assertThat(report).contains("📐 জমির একক রূপান্তর বিবরণী (মৌজা ম্যাপ প্রো)")
        assertThat(report).contains("তারিখ: ৮ ডিসেম্বর, ২০২৬")
        assertThat(report).contains("মূল মান: ১ একর")
        assertThat(report).contains("১. শতক (Decimal): ১০০ Decimal / Shotok")
        assertThat(report).contains("১৬. পাখী (ময়মনসিংহ/টাঙ্গাইল):")
        assertThat(report).contains("মূল সূত্রাবলী:")
        assertThat(report).contains("ক্যালকুলেটর: https://mouzamappro.com/tools/unit-converter")
    }

    @Test
    fun `generatePairReport formats source and target values in Bengali`() {
        val report = UnitReportFormatter.generatePairReport(
            amount = 100.0,
            fromLabelBn = "শতক (Decimal)",
            result = 1.0,
            toLabelBn = "একর",
        )

        assertThat(report).contains("ডুয়াল একক রূপান্তর বিবরণী")
        assertThat(report).contains("রূপান্তর: ১০০ শতক (Decimal) = ১ একর")
        assertThat(report).contains("https://mouzamappro.com/tools/unit-converter")
    }

    @Test
    fun `generateKhatianReport includes share description and owner land outputs`() {
        val input = KhatianShareInput(totalLand = 100.0, unit = AreaUnitKey.SHOTOK, anna = 8)
        val result = KhatianShareCalculator.calculateKhatianShareToLand(input)
        val report = UnitReportFormatter.generateKhatianReport(
            input = input,
            unitLabelBn = "শতক (Decimal)",
            result = result,
        )

        assertThat(report).contains("খতিয়ান হিস্যা ➔ জমির পরিমাণ")
        assertThat(report).contains("দাগের মোট জমি: ১০০ শতক (Decimal)")
        assertThat(report).contains("হিস্যা বিবরণ: ৮ আনা (৫০%)")
        assertThat(report).contains("প্রাপ্য জমি (শতক): ৫০ শতক")
        assertThat(report).contains("https://mouzamappro.com/tools/unit-converter")
    }

    @Test
    fun `generateSurveyorChainReport includes dimensions and area breakdown`() {
        val input = SurveyorChainInput(length = 1000.0, width = 100.0, unitType = SurveyorChainUnitType.LINK)
        val result = SurveyorChainCalculator.calculateSurveyorChainArea(input)
        val report = UnitReportFormatter.generateSurveyorChainReport(
            input = input,
            unitLabelBn = input.unitType.unitLabelBn,
            result = result,
        )

        assertThat(report).contains("সার্ভেয়ার চেইন পরিমাপ বিবরণী")
        assertThat(report).contains("গড় দৈর্ঘ্য ও প্রস্থ: ১,০০০ × ১০০ লিংক (কড়ি)")
        assertThat(report).contains("মোট শতক: ১০০ শতক")
        assertThat(report).contains("মোট একর: ১ একর")
        assertThat(report).contains("https://mouzamappro.com/tools/unit-converter")
    }
}
