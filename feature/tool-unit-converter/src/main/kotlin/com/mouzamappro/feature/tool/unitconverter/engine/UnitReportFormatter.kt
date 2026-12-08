package com.mouzamappro.feature.tool.unitconverter.engine

/**
 * Pure-Kotlin report text formatters for clipboard copy and Android share intents.
 */
object UnitReportFormatter {

    private const val HEAVY_DIVIDER = "=================================================="
    private const val LIGHT_DIVIDER = "--------------------------------------------------"
    private const val FOOTER_LINE = "ক্যালকুলেটর: https://mouzamappro.com/tools/unit-converter"

    /** Generates the full 16-unit conversion report matching web reportFormatter.ts. */
    fun generateAllInOneReport(
        inputValue: Double,
        inputUnitLabelBn: String,
        results: List<ConvertedAreaResult>,
        dateLabelBn: String,
    ): String {
        val lines = mutableListOf(
            HEAVY_DIVIDER,
            "📐 জমির একক রূপান্তর বিবরণী (মৌজা ম্যাপ প্রো)",
            HEAVY_DIVIDER,
            "তারিখ: $dateLabelBn",
            "মূল মান: ${UnitNumberFormatter.formatBnValue(inputValue)} $inputUnitLabelBn",
            LIGHT_DIVIDER,
            "এক নজরে সকল এককে সমমান:",
            LIGHT_DIVIDER,
        )

        results.forEachIndexed { index, item ->
            lines += "${UnitNumberFormatter.toBnDigits(index + 1)}. ${item.unit.labelBn}: ${item.formattedBn} ${item.unit.labelEn}"
        }

        lines += LIGHT_DIVIDER
        lines += "মূল সূত্রাবলী:"
        lines += "• ১ শতক = ৪৩৫.৬ বর্গফুট = ১,০০০ বর্গ লিংক"
        lines += "• ১ কাঠা = ৭২০ বর্গফুট = ১.৬৫ শতক"
        lines += "• ১ বিঘা = ২০ কাঠা = ১৪,৪০০ বর্গফুট = ৩৩.০৬ শতক"
        lines += "• ১ একর = ১০০ শতক = ৪৩,৫৬০ বর্গফুট"
        lines += HEAVY_DIVIDER
        lines += FOOTER_LINE

        return lines.joinToString("\n")
    }

    /** Generates a concise Bengali summary for a pair unit conversion. */
    fun generatePairReport(
        amount: Double,
        fromLabelBn: String,
        result: Double,
        toLabelBn: String,
    ): String {
        return listOf(
            HEAVY_DIVIDER,
            "📐 ডুয়াল একক রূপান্তর বিবরণী (মৌজা ম্যাপ প্রো)",
            HEAVY_DIVIDER,
            "রূপান্তর: ${UnitNumberFormatter.formatBnValue(amount)} $fromLabelBn = ${UnitNumberFormatter.formatBnValue(result)} $toLabelBn",
            HEAVY_DIVIDER,
            FOOTER_LINE,
        ).joinToString("\n")
    }

    /** Generates a Bengali share-to-land report for a Khatian calculation. */
    fun generateKhatianReport(
        input: KhatianShareInput,
        unitLabelBn: String,
        result: KhatianShareResult,
    ): String {
        return listOf(
            HEAVY_DIVIDER,
            "📜 খতিয়ান হিস্যা ➔ জমির পরিমাণ (মৌজা ম্যাপ প্রো)",
            HEAVY_DIVIDER,
            "দাগের মোট জমি: ${UnitNumberFormatter.formatBnValue(input.totalLand)} $unitLabelBn",
            "হিস্যা বিবরণ: ${result.annaDescription} (${UnitNumberFormatter.formatBnValue(result.sharePercentage, 2)}%)",
            "মোট তিল: ${UnitNumberFormatter.formatBnValue(result.totalTil.toDouble(), 0)} তিল",
            LIGHT_DIVIDER,
            "প্রাপ্য জমি (শতক): ${UnitNumberFormatter.formatBnValue(result.ownerLandInShotok)} শতক",
            "প্রাপ্য জমি (কাঠা): ${UnitNumberFormatter.formatBnValue(result.ownerLandInKatha)} কাঠা",
            "প্রাপ্য জমি (বর্গফুট): ${UnitNumberFormatter.formatBnValue(result.ownerLandInSqFt, 2)} বর্গফুট",
            "প্রাপ্য জমি ($unitLabelBn): ${UnitNumberFormatter.formatBnValue(result.ownerLandInSelectedUnit)} $unitLabelBn",
            HEAVY_DIVIDER,
            FOOTER_LINE,
        ).joinToString("\n")
    }

    /** Generates a Bengali report for a Gunter surveyor chain measurement. */
    fun generateSurveyorChainReport(
        input: SurveyorChainInput,
        unitLabelBn: String,
        result: SurveyorChainResult,
    ): String {
        return listOf(
            HEAVY_DIVIDER,
            "📏 সার্ভেয়ার চেইন পরিমাপ বিবরণী (মৌজা ম্যাপ প্রো)",
            HEAVY_DIVIDER,
            "পরিমাপের মাধ্যম: $unitLabelBn",
            "গড় দৈর্ঘ্য ও প্রস্থ: ${UnitNumberFormatter.formatBnValue(input.length)} × ${UnitNumberFormatter.formatBnValue(input.width)} $unitLabelBn",
            LIGHT_DIVIDER,
            "মোট শতক: ${UnitNumberFormatter.formatBnValue(result.shotok)} শতক",
            "মোট কাঠা: ${UnitNumberFormatter.formatBnValue(result.katha)} কাঠা",
            "মোট ছটাক: ${UnitNumberFormatter.formatBnValue(result.chhatak)} ছটাক",
            "মোট বিঘা: ${UnitNumberFormatter.formatBnValue(result.bigha)} বিঘা",
            "মোট একর: ${UnitNumberFormatter.formatBnValue(result.acre)} একর",
            "মোট বর্গফুট: ${UnitNumberFormatter.formatBnValue(result.totalSqFeet, 2)} বর্গফুট",
            "মোট বর্গ লিংক: ${UnitNumberFormatter.formatBnValue(result.totalSqLinks, 2)} বর্গ লিংক",
            HEAVY_DIVIDER,
            FOOTER_LINE,
        ).joinToString("\n")
    }
}
