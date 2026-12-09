package com.mouzamappro.feature.tool.inheritance.engine

/**
 * Pure-Kotlin Islamic Faraez (Muslim inheritance law) calculator.
 * Implements Quranic fixed shares (Furud), Asaba (2:1), Umariyyatan, Aul, and Radd.
 */
object FaraezCalculator {

    private const val RADD_REMAINDER_EPSILON = 0.0001

    private data class NormalizedFaraezInput(
        val totalLand: Double,
        val unit: InheritanceLandUnitKey,
        val totalSqFeet: Double,
        val deceasedGender: DeceasedGender,
        val wivesCount: Int,
        val husband: Boolean,
        val father: Boolean,
        val mother: Boolean,
        val sonsCount: Int,
        val daughtersCount: Int,
        val brothersCount: Int,
        val sistersCount: Int,
    ) {
        val hasChildren: Boolean get() = sonsCount > 0 || daughtersCount > 0
        val hasMultipleSiblings: Boolean get() = (brothersCount + sistersCount) >= 2
    }

    /** Distributes [input] land according to Islamic Faraez rules. */
    fun calculateFaraez(input: FaraezInput): CalculationSummary {
        val safeTotalLand = InheritanceConstants.sanitizeNonNegative(input.totalLand)
        val totalSqFeet = InheritanceConstants.convertToSqFeet(safeTotalLand, input.unit)
        val norm = NormalizedFaraezInput(
            totalLand = safeTotalLand,
            unit = input.unit,
            totalSqFeet = totalSqFeet,
            deceasedGender = input.deceasedGender,
            wivesCount = maxOf(0, input.wivesCount),
            husband = input.husband,
            father = input.father,
            mother = input.mother,
            sonsCount = maxOf(0, input.sonsCount),
            daughtersCount = maxOf(0, input.daughtersCount),
            brothersCount = maxOf(0, input.brothersCount),
            sistersCount = maxOf(0, input.sistersCount),
        )

        val spouseShare = computeSpouseShare(norm)
        val motherShare = if (norm.mother) {
            if (norm.hasChildren || norm.hasMultipleSiblings) 1.0 / 6.0 else 1.0 / 3.0
        } else {
            0.0
        }
        val fatherFixedShare = if (norm.father && norm.hasChildren) 1.0 / 6.0 else 0.0
        val daughtersFixedShare = if (norm.sonsCount == 0 && norm.daughtersCount > 0) {
            if (norm.daughtersCount == 1) 1.0 / 2.0 else 2.0 / 3.0
        } else {
            0.0
        }

        val fixedTotal = spouseShare + motherShare + fatherFixedShare + daughtersFixedShare
        val heirs = mutableListOf<HeirShare>()
        val notes = mutableListOf<String>()
        var isSpecialApplied = false
        var specialNoteTitleBn: String? = null
        var specialNoteDescriptionBn: String? = null

        if (fixedTotal > 1.0) {
            isSpecialApplied = true
            specialNoteTitleBn = "আউল (Aul) কার্যকর হয়েছে"
            val totalPctBn = InheritanceNumberFormatter.formatBnNumber(
                value = fixedTotal * 100.0,
                minDecimals = 1,
                maxDecimals = 1,
            )
            specialNoteDescriptionBn =
                "নির্ধারিত অংশীদারদের মোট হিস্যা ১০০% অতিক্রম করায় ($totalPctBn%) শরিয়াহর আউল নীতি অনুসারে সংখ্যানুপাতিক হারে সমন্বয় করা হয়েছে।"
            notes += specialNoteDescriptionBn

            populateAulHeirs(
                norm = norm,
                spouseShare = spouseShare,
                motherShare = motherShare,
                fatherFixedShare = fatherFixedShare,
                daughtersFixedShare = daughtersFixedShare,
                factor = 1.0 / fixedTotal,
                heirs = heirs,
            )
        } else {
            val raddOutcome = populateNormalAndSpecialHeirs(
                norm = norm,
                spouseShare = spouseShare,
                motherShare = motherShare,
                fatherFixedShare = fatherFixedShare,
                daughtersFixedShare = daughtersFixedShare,
                heirs = heirs,
                notes = notes,
            )
            if (raddOutcome != null) {
                isSpecialApplied = true
                specialNoteTitleBn = raddOutcome.first
                specialNoteDescriptionBn = raddOutcome.second
            }
        }

        val totalDistributedLand = heirs.sumOf { it.landAmount }
        val totalDistributedPercentage = heirs.sumOf { it.percentage }
        val remainingLand = maxOf(0.0, safeTotalLand - totalDistributedLand)

        return CalculationSummary(
            mode = InheritanceMode.FARAEZ,
            totalLand = safeTotalLand,
            unit = input.unit,
            totalSqFeet = totalSqFeet,
            totalDistributedLand = totalDistributedLand,
            totalDistributedPercentage = totalDistributedPercentage,
            remainingLand = remainingLand,
            heirs = heirs,
            notesBn = notes,
            isSpecialApplied = isSpecialApplied,
            isSpecialWarning = false,
            specialNoteTitleBn = specialNoteTitleBn,
            specialNoteDescriptionBn = specialNoteDescriptionBn,
        )
    }

    private fun computeSpouseShare(norm: NormalizedFaraezInput): Double = when {
        norm.deceasedGender == DeceasedGender.MALE && norm.wivesCount > 0 ->
            if (norm.hasChildren) 1.0 / 8.0 else 1.0 / 4.0
        norm.deceasedGender == DeceasedGender.FEMALE && norm.husband ->
            if (norm.hasChildren) 1.0 / 4.0 else 1.0 / 2.0
        else -> 0.0
    }

    private fun populateAulHeirs(
        norm: NormalizedFaraezInput,
        spouseShare: Double,
        motherShare: Double,
        fatherFixedShare: Double,
        daughtersFixedShare: Double,
        factor: Double,
        heirs: MutableList<HeirShare>,
    ) {
        appendSpouseHeir(
            norm = norm,
            share = spouseShare * factor,
            fractionLabel = spouseFractionBase(norm) + " (আউল সমন্বিত)",
            heirs = heirs,
        )

        if (norm.mother) {
            heirs += createHeirShare(
                totalLand = norm.totalLand,
                totalSqFeet = norm.totalSqFeet,
                share = motherShare * factor,
                id = "mother",
                relationBn = "মাতা",
                relationEn = "Mother",
                count = 1,
                shareFractionBn = "১/৬ (আউল সমন্বিত)",
                legalNoteBn = "কোরআনিক নির্ধারিত ১/৬ অংশ",
                badgeTone = HeirBadgeTone.SECONDARY,
            )
        }

        if (norm.father && fatherFixedShare > 0.0) {
            heirs += createHeirShare(
                totalLand = norm.totalLand,
                totalSqFeet = norm.totalSqFeet,
                share = fatherFixedShare * factor,
                id = "father",
                relationBn = "পিতা",
                relationEn = "Father",
                count = 1,
                shareFractionBn = "১/৬ (আউল সমন্বিত)",
                legalNoteBn = "কোরআনিক নির্ধারিত ১/৬ অংশ",
                badgeTone = HeirBadgeTone.SECONDARY,
            )
        }

        if (norm.daughtersCount > 0 && norm.sonsCount == 0) {
            val baseFrac = if (norm.daughtersCount == 1) "১/২" else "২/৩"
            heirs += createHeirShare(
                totalLand = norm.totalLand,
                totalSqFeet = norm.totalSqFeet,
                share = daughtersFixedShare * factor,
                id = "daughter",
                relationBn = "কন্যা",
                relationEn = "Daughter",
                count = norm.daughtersCount,
                shareFractionBn = "$baseFrac (আউল সমন্বিত)",
                legalNoteBn = "${InheritanceNumberFormatter.toBnDigits(norm.daughtersCount)} জন কন্যার মাঝে সমান বণ্টন",
                badgeTone = HeirBadgeTone.SECONDARY,
            )
        }
    }

    private fun populateNormalAndSpecialHeirs(
        norm: NormalizedFaraezInput,
        spouseShare: Double,
        motherShare: Double,
        fatherFixedShare: Double,
        daughtersFixedShare: Double,
        heirs: MutableList<HeirShare>,
        notes: MutableList<String>,
    ): Pair<String, String>? {
        var actualMotherShare = motherShare
        if (norm.mother && !norm.hasChildren && !norm.hasMultipleSiblings && norm.father && spouseShare > 0.0) {
            actualMotherShare = (1.0 - spouseShare) / 3.0
            notes += "উমারিয়াতান মাসয়ালা: স্বামী/স্ত্রীর অংশ বাদ দেওয়ার পর বাকি অংশের ১/৩ অংশ মাতা এবং ২/৩ অংশ পিতা পাবেন।"
        }

        appendSpouseHeir(
            norm = norm,
            share = spouseShare,
            fractionLabel = spouseNormalFractionLabel(norm),
            heirs = heirs,
        )

        if (norm.mother) {
            heirs += createHeirShare(
                totalLand = norm.totalLand,
                totalSqFeet = norm.totalSqFeet,
                share = actualMotherShare,
                id = "mother",
                relationBn = "মাতা",
                relationEn = "Mother",
                count = 1,
                shareFractionBn = if (norm.hasChildren || norm.hasMultipleSiblings) "১/৬ (১৬.৬৭%)" else "১/৩ (৩৩.৩৩%)",
                legalNoteBn = when {
                    norm.hasChildren -> "সন্তানের উপস্থিতিতে ১/৬ অংশ"
                    norm.hasMultipleSiblings -> "একাধিক ভাই-বোনের উপস্থিতিতে ১/৬ অংশ"
                    else -> "১/৩ অংশ"
                },
                badgeTone = HeirBadgeTone.SECONDARY,
            )
        }

        val allocatedSoFar = spouseShare + (if (norm.mother) actualMotherShare else 0.0)
        val remainder = maxOf(0.0, 1.0 - allocatedSoFar - fatherFixedShare - daughtersFixedShare)

        if (norm.sonsCount > 0) {
            if (norm.father) {
                heirs += createHeirShare(
                    totalLand = norm.totalLand,
                    totalSqFeet = norm.totalSqFeet,
                    share = 1.0 / 6.0,
                    id = "father",
                    relationBn = "পিতা",
                    relationEn = "Father",
                    count = 1,
                    shareFractionBn = "১/৬ (১৬.৬৭%)",
                    legalNoteBn = "পুত্র সন্তানের উপস্থিতিতে নির্ধারিত ১/৬ অংশ",
                    badgeTone = HeirBadgeTone.SECONDARY,
                )
            }
            val totalUnits = norm.sonsCount * 2 + norm.daughtersCount
            val sonTotalShare = remainder * ((norm.sonsCount * 2).toDouble() / totalUnits.toDouble())
            heirs += createHeirShare(
                totalLand = norm.totalLand,
                totalSqFeet = norm.totalSqFeet,
                share = sonTotalShare,
                id = "son",
                relationBn = "পুত্র",
                relationEn = "Son",
                count = norm.sonsCount,
                shareFractionBn = "আসাবা (${InheritanceNumberFormatter.formatBnPercent(sonTotalShare * 100.0)})",
                legalNoteBn = "কন্যার দ্বিগুণ অংশ (২:১ অনুপাতে অবশিষ্টভোগী)",
                badgeTone = HeirBadgeTone.PRIMARY,
            )
            if (norm.daughtersCount > 0) {
                val daughterTotalShare = remainder * (norm.daughtersCount.toDouble() / totalUnits.toDouble())
                heirs += createHeirShare(
                    totalLand = norm.totalLand,
                    totalSqFeet = norm.totalSqFeet,
                    share = daughterTotalShare,
                    id = "daughter",
                    relationBn = "কন্যা",
                    relationEn = "Daughter",
                    count = norm.daughtersCount,
                    shareFractionBn = "আসাবা (${InheritanceNumberFormatter.formatBnPercent(daughterTotalShare * 100.0)})",
                    legalNoteBn = "পুত্রের অর্ধেক অংশ (২:১ অনুপাতে অবশিষ্টভোগী)",
                    badgeTone = HeirBadgeTone.PRIMARY,
                )
            }
            return null
        }

        if (norm.daughtersCount > 0) {
            return distributeDaughtersOnly(
                norm = norm,
                actualMotherShare = actualMotherShare,
                fatherFixedShare = fatherFixedShare,
                daughtersFixedShare = daughtersFixedShare,
                remainder = remainder,
                heirs = heirs,
                notes = notes,
            )
        }

        // No children at all
        if (norm.father) {
            heirs += createHeirShare(
                totalLand = norm.totalLand,
                totalSqFeet = norm.totalSqFeet,
                share = remainder,
                id = "father",
                relationBn = "পিতা",
                relationEn = "Father",
                count = 1,
                shareFractionBn = "আসাবা (${InheritanceNumberFormatter.formatBnPercent(remainder * 100.0)})",
                legalNoteBn = "সন্তান না থাকায় প্রধান আসাবা হিসেবে সমুদয় অবশিষ্টাংশ",
                badgeTone = HeirBadgeTone.PRIMARY,
            )
        } else if (norm.brothersCount > 0 || norm.sistersCount > 0) {
            appendAsabaSiblings(
                heirs = heirs,
                norm = norm,
                remainder = remainder,
                legalNoteBn = "পিতা ও সন্তান না থাকায় অবশিষ্টভোগী (আসাবা)",
            )
        }
        return null
    }

    private fun distributeDaughtersOnly(
        norm: NormalizedFaraezInput,
        actualMotherShare: Double,
        fatherFixedShare: Double,
        daughtersFixedShare: Double,
        remainder: Double,
        heirs: MutableList<HeirShare>,
        notes: MutableList<String>,
    ): Pair<String, String>? {
        val baseDaughterFraction = if (norm.daughtersCount == 1) "১/২ (৫০%)" else "২/৩ (৬৬.৬৭%)"
        val daughterCountBn = InheritanceNumberFormatter.toBnDigits(norm.daughtersCount)

        if (norm.father) {
            heirs += createHeirShare(
                totalLand = norm.totalLand,
                totalSqFeet = norm.totalSqFeet,
                share = daughtersFixedShare,
                id = "daughter",
                relationBn = "কন্যা",
                relationEn = "Daughter",
                count = norm.daughtersCount,
                shareFractionBn = baseDaughterFraction,
                legalNoteBn = "$daughterCountBn জন কন্যার মাঝে সমান বণ্টন",
                badgeTone = HeirBadgeTone.SECONDARY,
            )
            val fatherTotalShare = fatherFixedShare + remainder
            heirs += createHeirShare(
                totalLand = norm.totalLand,
                totalSqFeet = norm.totalSqFeet,
                share = fatherTotalShare,
                id = "father",
                relationBn = "পিতা",
                relationEn = "Father",
                count = 1,
                shareFractionBn = "১/৬ + আসাবা (${InheritanceNumberFormatter.formatBnPercent(fatherTotalShare * 100.0)})",
                legalNoteBn = "নির্ধারিত ১/৬ অংশ + পুত্র না থাকায় অবশিষ্টভোগী (আসাবা)",
                badgeTone = HeirBadgeTone.PRIMARY,
            )
            return null
        }

        if (norm.brothersCount > 0 || norm.sistersCount > 0) {
            heirs += createHeirShare(
                totalLand = norm.totalLand,
                totalSqFeet = norm.totalSqFeet,
                share = daughtersFixedShare,
                id = "daughter",
                relationBn = "কন্যা",
                relationEn = "Daughter",
                count = norm.daughtersCount,
                shareFractionBn = baseDaughterFraction,
                legalNoteBn = "$daughterCountBn জন কন্যার মাঝে সমান বণ্টন",
                badgeTone = HeirBadgeTone.SECONDARY,
            )
            appendAsabaSiblings(
                heirs = heirs,
                norm = norm,
                remainder = remainder,
                legalNoteBn = "পিতা ও পুত্র না থাকায় অবশিষ্টভোগী (আসাবা)",
            )
            return null
        }

        var daughterShareToDistribute = daughtersFixedShare
        var raddInfo: Pair<String, String>? = null
        if (remainder > RADD_REMAINDER_EPSILON) {
            val title = "রদ্দ (Radd) কার্যকর হয়েছে"
            val desc =
                "পুত্র, পিতা বা কোনো আসাবা না থাকায় অবশিষ্ট জমি শরিয়াহর রদ্দ নীতি অনুযায়ী কন্যা ও মাতার মাঝে সংখ্যানুপাতে পুনর্বণ্টন করা হয়েছে।"
            notes += desc
            raddInfo = title to desc

            val raddPool = (if (norm.mother) actualMotherShare else 0.0) + daughterShareToDistribute
            if (raddPool > 0.0) {
                val motherRaddBonus = if (norm.mother) remainder * (actualMotherShare / raddPool) else 0.0
                val daughterRaddBonus = remainder * (daughterShareToDistribute / raddPool)

                if (norm.mother) {
                    val motherIdx = heirs.indexOfFirst { it.id == "mother" }
                    if (motherIdx != -1) {
                        val totalM = actualMotherShare + motherRaddBonus
                        heirs[motherIdx] = createHeirShare(
                            totalLand = norm.totalLand,
                            totalSqFeet = norm.totalSqFeet,
                            share = totalM,
                            id = "mother",
                            relationBn = "মাতা",
                            relationEn = "Mother",
                            count = 1,
                            shareFractionBn = "১/৬ + রদ্দ (${InheritanceNumberFormatter.formatBnPercent(totalM * 100.0)})",
                            legalNoteBn = "নির্ধারিত ১/৬ অংশ + রদ্দ নীতিতে অবশিষ্টাংশ",
                            badgeTone = HeirBadgeTone.SECONDARY,
                        )
                    }
                }
                daughterShareToDistribute += daughterRaddBonus
            }
        }

        val raddPrefix = if (norm.daughtersCount == 1) "১/২" else "২/৩"
        heirs += createHeirShare(
            totalLand = norm.totalLand,
            totalSqFeet = norm.totalSqFeet,
            share = daughterShareToDistribute,
            id = "daughter",
            relationBn = "কন্যা",
            relationEn = "Daughter",
            count = norm.daughtersCount,
            shareFractionBn = "$raddPrefix + রদ্দ (${InheritanceNumberFormatter.formatBnPercent(daughterShareToDistribute * 100.0)})",
            legalNoteBn = "কোরআনিক অংশ + আসাবা না থাকায় রদ্দ সমন্বিত অংশ",
            badgeTone = HeirBadgeTone.SECONDARY,
        )
        return raddInfo
    }

    private fun spouseFractionBase(norm: NormalizedFaraezInput): String = when {
        norm.deceasedGender == DeceasedGender.MALE -> if (norm.hasChildren) "১/৮" else "১/৪"
        else -> if (norm.hasChildren) "১/৪" else "১/২"
    }

    private fun spouseNormalFractionLabel(norm: NormalizedFaraezInput): String = when {
        norm.deceasedGender == DeceasedGender.MALE ->
            if (norm.hasChildren) "১/৮ (১২.৫%)" else "১/৪ (২৫%)"
        else ->
            if (norm.hasChildren) "১/৪ (২৫%)" else "১/২ (৫০%)"
    }

    private fun appendSpouseHeir(
        norm: NormalizedFaraezInput,
        share: Double,
        fractionLabel: String,
        heirs: MutableList<HeirShare>,
    ) {
        if (norm.deceasedGender == DeceasedGender.MALE && norm.wivesCount > 0) {
            heirs += createHeirShare(
                totalLand = norm.totalLand,
                totalSqFeet = norm.totalSqFeet,
                share = share,
                id = "wife",
                relationBn = "স্ত্রী",
                relationEn = "Wife",
                count = norm.wivesCount,
                shareFractionBn = fractionLabel,
                legalNoteBn = when {
                    norm.wivesCount > 1 -> "${InheritanceNumberFormatter.toBnDigits(norm.wivesCount)} জন স্ত্রীর মাঝে সমান বণ্টন"
                    norm.hasChildren -> "সন্তানের উপস্থিতিতে ১/৮ অংশ"
                    else -> "সন্তান না থাকায় ১/৪ অংশ"
                },
                badgeTone = HeirBadgeTone.SECONDARY,
            )
        } else if (norm.deceasedGender == DeceasedGender.FEMALE && norm.husband) {
            heirs += createHeirShare(
                totalLand = norm.totalLand,
                totalSqFeet = norm.totalSqFeet,
                share = share,
                id = "husband",
                relationBn = "স্বামী",
                relationEn = "Husband",
                count = 1,
                shareFractionBn = fractionLabel,
                legalNoteBn = if (norm.hasChildren) "সন্তানের উপস্থিতিতে ১/৪ অংশ" else "সন্তান না থাকায় ১/২ অংশ",
                badgeTone = HeirBadgeTone.SECONDARY,
            )
        }
    }

    private fun appendAsabaSiblings(
        heirs: MutableList<HeirShare>,
        norm: NormalizedFaraezInput,
        remainder: Double,
        legalNoteBn: String,
    ) {
        val sibUnits = norm.brothersCount * 2 + norm.sistersCount
        if (sibUnits <= 0) return

        if (norm.brothersCount > 0) {
            val brShare = remainder * ((norm.brothersCount * 2).toDouble() / sibUnits.toDouble())
            heirs += createHeirShare(
                totalLand = norm.totalLand,
                totalSqFeet = norm.totalSqFeet,
                share = brShare,
                id = "brother",
                relationBn = "ভাই",
                relationEn = "Brother",
                count = norm.brothersCount,
                shareFractionBn = "আসাবা (${InheritanceNumberFormatter.formatBnPercent(brShare * 100.0)})",
                legalNoteBn = legalNoteBn,
                badgeTone = HeirBadgeTone.PRIMARY,
            )
        }
        if (norm.sistersCount > 0) {
            val sisShare = remainder * (norm.sistersCount.toDouble() / sibUnits.toDouble())
            heirs += createHeirShare(
                totalLand = norm.totalLand,
                totalSqFeet = norm.totalSqFeet,
                share = sisShare,
                id = "sister",
                relationBn = "বোন",
                relationEn = "Sister",
                count = norm.sistersCount,
                shareFractionBn = "আসাবা (${InheritanceNumberFormatter.formatBnPercent(sisShare * 100.0)})",
                legalNoteBn = legalNoteBn,
                badgeTone = HeirBadgeTone.PRIMARY,
            )
        }
    }

    private fun createHeirShare(
        totalLand: Double,
        totalSqFeet: Double,
        share: Double,
        id: String,
        relationBn: String,
        relationEn: String,
        count: Int,
        shareFractionBn: String,
        legalNoteBn: String,
        badgeTone: HeirBadgeTone,
    ): HeirShare {
        val safeCount = if (count > 0) count else 1
        val landAmount = totalLand * share
        val sqFeet = totalSqFeet * share
        return HeirShare(
            id = id,
            relationBn = relationBn,
            relationEn = relationEn,
            count = count,
            shareFractionBn = shareFractionBn,
            percentage = share * 100.0,
            individualPercentage = (share / safeCount.toDouble()) * 100.0,
            landAmount = landAmount,
            individualLandAmount = landAmount / safeCount.toDouble(),
            sqFeet = sqFeet,
            individualSqFeet = sqFeet / safeCount.toDouble(),
            legalNoteBn = legalNoteBn,
            badgeTone = badgeTone,
        )
    }
}
