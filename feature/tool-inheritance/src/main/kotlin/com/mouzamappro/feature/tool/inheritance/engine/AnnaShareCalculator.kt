package com.mouzamappro.feature.tool.inheritance.engine

import kotlin.math.abs

/**
 * Pure-Kotlin 16-Anna Khatian share calculator (Anna-Gonda-Kora-Kranti-Til, 16 Anna = 76,800 Til).
 */
object AnnaShareCalculator {

    /** Converts Anna, Gonda, Kora, Kranti, and Til components to total Til, clamping negatives to `0`. */
    fun convertAnnaPartsToTil(
        anna: Int,
        gonda: Int,
        kora: Int,
        kranti: Int,
        til: Int,
    ): Int =
        maxOf(0, anna) * InheritanceConstants.TIL_PER_ANNA +
            maxOf(0, gonda) * InheritanceConstants.TIL_PER_GONDA +
            maxOf(0, kora) * InheritanceConstants.TIL_PER_KORA +
            maxOf(0, kranti) * InheritanceConstants.TIL_PER_KRANTI +
            maxOf(0, til)

    /** Decomposes [totalTil] into Anna-Gonda-Kora-Kranti-Til parts, clamping negative values to `0`. */
    fun convertTilToAnnaParts(totalTil: Int): AnnaParts {
        var remaining = maxOf(0, totalTil)
        val anna = remaining / InheritanceConstants.TIL_PER_ANNA
        remaining %= InheritanceConstants.TIL_PER_ANNA

        val gonda = remaining / InheritanceConstants.TIL_PER_GONDA
        remaining %= InheritanceConstants.TIL_PER_GONDA

        val kora = remaining / InheritanceConstants.TIL_PER_KORA
        remaining %= InheritanceConstants.TIL_PER_KORA

        val kranti = remaining / InheritanceConstants.TIL_PER_KRANTI
        val til = remaining % InheritanceConstants.TIL_PER_KRANTI

        return AnnaParts(
            anna = anna,
            gonda = gonda,
            kora = kora,
            kranti = kranti,
            til = til,
        )
    }

    /** Formats [totalTil] as a Bengali Khatian share string (always includes `"০ তিল"` when zero). */
    fun formatAnnaSummaryString(totalTil: Int): String {
        val parts = convertTilToAnnaParts(totalTil)
        val elements = mutableListOf<String>()

        if (parts.anna > 0) elements += "${InheritanceNumberFormatter.toBnDigits(parts.anna)} আনা"
        if (parts.gonda > 0) elements += "${InheritanceNumberFormatter.toBnDigits(parts.gonda)} গণ্ডা"
        if (parts.kora > 0) elements += "${InheritanceNumberFormatter.toBnDigits(parts.kora)} কড়া"
        if (parts.kranti > 0) elements += "${InheritanceNumberFormatter.toBnDigits(parts.kranti)} ক্রান্তি"
        if (parts.til > 0 || elements.isEmpty()) elements += "${InheritanceNumberFormatter.toBnDigits(parts.til)} তিল"

        return elements.joinToString(" ")
    }

    /** Distributes [input] land among Khatian partners relative to 16 Anna (`76,800` Til). */
    fun calculateAnnaInheritance(input: AnnaInput): CalculationSummary {
        val safeTotalLand = InheritanceConstants.sanitizeNonNegative(input.totalLand)
        val totalSqFeet = InheritanceConstants.convertToSqFeet(safeTotalLand, input.unit)
        val heirs = mutableListOf<HeirShare>()
        val notes = mutableListOf<String>()

        var grandTotalTil = 0
        val totalTilDenom = InheritanceConstants.TOTAL_TIL_IN_16_ANNA.toDouble()

        input.partners.forEachIndexed { idx, partner ->
            val partnerTil = convertAnnaPartsToTil(
                anna = partner.anna,
                gonda = partner.gonda,
                kora = partner.kora,
                kranti = partner.kranti,
                til = partner.til,
            )
            grandTotalTil += partnerTil

            val fraction = partnerTil.toDouble() / totalTilDenom
            val percentage = fraction * 100.0
            val landAmount = safeTotalLand * fraction
            val sqFeet = totalSqFeet * fraction
            val partnerName = partner.name.ifBlank {
                "অংশীদার ${InheritanceNumberFormatter.toBnDigits(idx + 1)}"
            }

            heirs += HeirShare(
                id = partner.id.ifBlank { "partner-$idx" },
                relationBn = partnerName,
                relationEn = "Co-Sharer",
                name = partnerName,
                count = 1,
                shareFractionBn = formatAnnaSummaryString(partnerTil),
                percentage = percentage,
                individualPercentage = percentage,
                landAmount = landAmount,
                individualLandAmount = landAmount,
                sqFeet = sqFeet,
                individualSqFeet = sqFeet,
                legalNoteBn = "মোট ${InheritanceNumberFormatter.toBnDigits(partnerTil)} তিল (${InheritanceNumberFormatter.toBnDigits(InheritanceConstants.TOTAL_TIL_IN_16_ANNA)} তিলের মধ্যে)",
                badgeTone = HeirBadgeTone.PRIMARY,
            )
        }

        val totalDistributedLand = heirs.sumOf { it.landAmount }
        val totalDistributedPercentage = heirs.sumOf { it.percentage }
        val remainingLand = maxOf(0.0, safeTotalLand - totalDistributedLand)

        var isSpecialApplied = false
        var isSpecialWarning = false
        var specialNoteTitleBn: String? = null
        var specialNoteDescriptionBn: String? = null

        val tilDiff = InheritanceConstants.TOTAL_TIL_IN_16_ANNA - grandTotalTil
        when {
            tilDiff > 0 -> {
                isSpecialApplied = true
                specialNoteTitleBn = "খতিয়ানের হিস্যা অপূর্ণ (১৬ আনার কম)"
                val missingAnnaStr = formatAnnaSummaryString(tilDiff)
                specialNoteDescriptionBn =
                    "মোট হিস্যা ১৬ আনা পূর্ণ হয়নি। এখনো $missingAnnaStr (${InheritanceNumberFormatter.toBnDigits(tilDiff)} তিল) অবণ্টিত রয়েছে।"
                notes += specialNoteDescriptionBn
            }
            tilDiff < 0 -> {
                isSpecialApplied = true
                isSpecialWarning = true
                specialNoteTitleBn = "সতর্কতা: মোট হিস্যা ১৬ আনা অতিক্রম করেছে!"
                val excessTil = abs(tilDiff)
                val excessAnnaStr = formatAnnaSummaryString(excessTil)
                specialNoteDescriptionBn =
                    "অংশীদারদের যোগফল ১৬ আনা ছাড়িয়ে গেছে! অতিরিক্ত অংশ: $excessAnnaStr (${InheritanceNumberFormatter.toBnDigits(excessTil)} তিল)। অনুগ্রহ করে খতিয়ান যাচাই করুন।"
                notes += specialNoteDescriptionBn
            }
            else -> {
                notes += "খতিয়ানের মোট হিস্যা সম্পূর্ণ ১৬ আনা (৭৬,৮০০ তিল) নির্ভুলভাবে মিলেছে।"
            }
        }

        return CalculationSummary(
            mode = InheritanceMode.ANNA,
            totalLand = safeTotalLand,
            unit = input.unit,
            totalSqFeet = totalSqFeet,
            totalDistributedLand = totalDistributedLand,
            totalDistributedPercentage = totalDistributedPercentage,
            remainingLand = remainingLand,
            heirs = heirs,
            notesBn = notes,
            isSpecialApplied = isSpecialApplied,
            isSpecialWarning = isSpecialWarning,
            specialNoteTitleBn = specialNoteTitleBn,
            specialNoteDescriptionBn = specialNoteDescriptionBn,
        )
    }
}
