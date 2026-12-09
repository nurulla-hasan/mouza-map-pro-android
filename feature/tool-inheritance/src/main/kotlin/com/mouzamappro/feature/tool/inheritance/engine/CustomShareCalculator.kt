package com.mouzamappro.feature.tool.inheritance.engine

/**
 * Pure-Kotlin proportional land distribution calculator using arbitrary partner ratios.
 */
object CustomShareCalculator {

    /** Distributes [input] land proportionally across partner ratios with a zero-total guard. */
    fun calculateCustomInheritance(input: CustomInput): CalculationSummary {
        val safeTotalLand = InheritanceConstants.sanitizeNonNegative(input.totalLand)
        val totalSqFeet = InheritanceConstants.convertToSqFeet(safeTotalLand, input.unit)
        val heirs = mutableListOf<HeirShare>()
        val notes = mutableListOf<String>()

        val sanitizedRatios = input.partners.map { InheritanceConstants.sanitizeNonNegative(it.ratio) }
        val totalRatio = sanitizedRatios.sum()

        if (totalRatio > 0.0) {
            val totalRatioBn = InheritanceNumberFormatter.toBnDigits(totalRatio)
            input.partners.forEachIndexed { idx, partner ->
                val ratioVal = sanitizedRatios[idx]
                val fraction = ratioVal / totalRatio
                val percentage = fraction * 100.0
                val landAmount = safeTotalLand * fraction
                val sqFeet = totalSqFeet * fraction
                val partnerName = partner.name.ifBlank {
                    "অংশীদার ${InheritanceNumberFormatter.toBnDigits(idx + 1)}"
                }
                val ratioBn = InheritanceNumberFormatter.toBnDigits(ratioVal)

                heirs += HeirShare(
                    id = partner.id.ifBlank { "custom-$idx" },
                    relationBn = partnerName,
                    relationEn = "Partner",
                    name = partnerName,
                    count = 1,
                    shareFractionBn = "$ratioBn / $totalRatioBn অংশ",
                    percentage = percentage,
                    individualPercentage = percentage,
                    landAmount = landAmount,
                    individualLandAmount = landAmount,
                    sqFeet = sqFeet,
                    individualSqFeet = sqFeet,
                    legalNoteBn = "নির্ধারিত অনুপাত: $ratioBn",
                    badgeTone = HeirBadgeTone.PRIMARY,
                )
            }
        }

        val totalDistributedLand = heirs.sumOf { it.landAmount }
        val totalDistributedPercentage = heirs.sumOf { it.percentage }
        val remainingLand = maxOf(0.0, safeTotalLand - totalDistributedLand)

        notes += "মোট অনুপাত যোগফল: ${InheritanceNumberFormatter.toBnDigits(totalRatio)}। এর ভিত্তিতে সংখ্যানুপাতে মোট জমি বণ্টন করা হয়েছে।"

        return CalculationSummary(
            mode = InheritanceMode.CUSTOM,
            totalLand = safeTotalLand,
            unit = input.unit,
            totalSqFeet = totalSqFeet,
            totalDistributedLand = totalDistributedLand,
            totalDistributedPercentage = totalDistributedPercentage,
            remainingLand = remainingLand,
            heirs = heirs,
            notesBn = notes,
            isSpecialApplied = false,
            isSpecialWarning = false,
        )
    }
}
