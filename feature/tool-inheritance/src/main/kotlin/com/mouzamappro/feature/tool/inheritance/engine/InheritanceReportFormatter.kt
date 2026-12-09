package com.mouzamappro.feature.tool.inheritance.engine

/**
 * Pure-Kotlin shareable Bengali inheritance report formatter for clipboard copy and Android share intents.
 */
object InheritanceReportFormatter {

    private const val HEAVY_DIVIDER = "=================================================="
    private const val LIGHT_DIVIDER = "--------------------------------------------------"
    private const val REMAINING_LAND_EPSILON = 0.001

    private fun modeReportLabel(mode: InheritanceMode): String = when (mode) {
        InheritanceMode.FARAEZ -> "ইসলামিক ফারায়েজ (মুসলিম উত্তরাধিকার আইন)"
        InheritanceMode.HINDU -> "হিন্দু উত্তরাধিকার আইন (দায়ভাগ মতবাদ ও ১৯৩৭ আইন)"
        InheritanceMode.ANNA -> "১৬ আনা খতিয়ান হিস্যা বণ্টন"
        InheritanceMode.CUSTOM -> "সাধারণ অনুপাতিক বণ্টন"
    }

    /** Generates a formatted Bengali text report for [summary] with the given [dateLabelBn]. */
    fun generateInheritanceReport(summary: CalculationSummary, dateLabelBn: String): String {
        val unitDef = InheritanceConstants.INHERITANCE_LAND_UNITS[summary.unit]
            ?: InheritanceConstants.INHERITANCE_LAND_UNITS.getValue(InheritanceLandUnitKey.SHOTOK)

        val lines = mutableListOf(
            HEAVY_DIVIDER,
            "📋 জমি বণ্টন ও উত্তরাধিকার হিসাব বিবরণী",
            "মৌজা ম্যাপ প্রো",
            HEAVY_DIVIDER,
            "তারিখ: $dateLabelBn",
            "পদ্ধতি: ${modeReportLabel(summary.mode)}",
            "মোট জমি: ${InheritanceNumberFormatter.formatBnNumber(summary.totalLand)} ${unitDef.labelBn} (${InheritanceNumberFormatter.formatBnNumber(summary.totalSqFeet)} বর্গফুট)",
            LIGHT_DIVIDER,
            "ওয়ারিশ / অংশীদারগণের প্রাপ্য হিস্যার বিবরণ:",
            LIGHT_DIVIDER,
        )

        summary.heirs.forEachIndexed { index, heir ->
            val countSuffix = if (heir.count > 1) {
                " (${InheritanceNumberFormatter.toBnDigits(heir.count)} জন)"
            } else {
                ""
            }
            lines += "${InheritanceNumberFormatter.toBnDigits(index + 1)}. ${heir.relationBn}$countSuffix"
            lines += "   হিস্যা: ${heir.shareFractionBn}"
            lines += "   প্রাপ্য জমি: ${InheritanceNumberFormatter.formatBnNumber(heir.landAmount)} ${unitDef.labelBn} (${InheritanceNumberFormatter.formatBnNumber(heir.sqFeet)} বর্গফুট)"
            if (heir.count > 1) {
                lines += "   জনপ্রতি প্রাপ্য: ${InheritanceNumberFormatter.formatBnNumber(heir.individualLandAmount)} ${unitDef.labelBn} (${InheritanceNumberFormatter.formatBnNumber(heir.individualSqFeet)} বর্গফুট)"
            }
            lines += "   শতকরা অংশ: ${InheritanceNumberFormatter.formatBnPercent(heir.percentage)}"
            if (!heir.legalNoteBn.isNullOrBlank()) {
                lines += "   আইনি মন্তব্য: ${heir.legalNoteBn}"
            }
            lines += ""
        }

        lines += LIGHT_DIVIDER
        lines += "মোট বণ্টিত জমি: ${InheritanceNumberFormatter.formatBnNumber(summary.totalDistributedLand)} ${unitDef.labelBn}"
        lines += "মোট শতাংশ: ${InheritanceNumberFormatter.formatBnPercent(summary.totalDistributedPercentage)}"
        if (summary.remainingLand > REMAINING_LAND_EPSILON) {
            lines += "অবশিষ্ট জমি: ${InheritanceNumberFormatter.formatBnNumber(summary.remainingLand)} ${unitDef.labelBn}"
        }

        if (summary.notesBn.isNotEmpty()) {
            lines += LIGHT_DIVIDER
            lines += "আইনি ও প্রযুক্তিগত পর্যবেক্ষণ:"
            summary.notesBn.forEach { note ->
                lines += "• $note"
            }
        }

        lines += HEAVY_DIVIDER
        lines += "হিসাব প্রস্তুত: মৌজা ম্যাপ প্রো (উত্তরাধিকার ক্যালকুলেটর)"
        lines += "ওয়েবসাইট: https://mouzamappro.com/tools/inheritance-calculator"

        return lines.joinToString("\n")
    }
}
