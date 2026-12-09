package com.mouzamappro.feature.tool.inheritance.engine

/**
 * Pure-Kotlin Hindu inheritance calculator following Dayabhaga school and
 * the Hindu Women's Rights to Property Act, 1937 (applicable in Bangladesh).
 */
object HinduInheritanceCalculator {

    /** Distributes [input] land according to the 7-tier Dayabhaga + 1937 Act priority ladder. */
    fun calculateHinduInheritance(input: HinduInput): CalculationSummary {
        val safeTotalLand = InheritanceConstants.sanitizeNonNegative(input.totalLand)
        val totalSqFeet = InheritanceConstants.convertToSqFeet(safeTotalLand, input.unit)

        val widowsCount = maxOf(0, input.widowsCount)
        val sonsCount = maxOf(0, input.sonsCount)
        val predeceasedSonsCount = maxOf(0, input.predeceasedSonsCount)
        val unmarriedDaughtersCount = maxOf(0, input.unmarriedDaughtersCount)
        val marriedDaughtersWithSonCount = maxOf(0, input.marriedDaughtersWithSonCount)
        val daughterSonsCount = maxOf(0, input.daughterSonsCount)
        val fullBrothersCount = maxOf(0, input.fullBrothersCount)

        val heirs = mutableListOf<HeirShare>()
        val notes = mutableListOf<String>()
        var isSpecialApplied = false
        var specialNoteTitleBn: String? = null
        var specialNoteDescriptionBn: String? = null

        val hasMaleIssue = sonsCount > 0 || predeceasedSonsCount > 0
        val hasWidow = widowsCount > 0

        when {
            hasMaleIssue -> {
                val widowUnits = if (hasWidow) 1 else 0
                val totalUnits = sonsCount + predeceasedSonsCount + widowUnits
                val totalUnitsBn = InheritanceNumberFormatter.toBnDigits(totalUnits)

                notes += "হিন্দু উইমেন্স রাইটস টু প্রপার্টি অ্যাক্ট, ১৯৩৭ ও দায়ভাগ আইন: পুত্রদের সাথে বিধবা স্ত্রী একত্রে এক পুত্রের সমপরিমাণ হিস্যা (জীবনস্বত্ব) পাবেন।"

                if (hasWidow) {
                    isSpecialApplied = true
                    specialNoteTitleBn = "১৯৩৭ সালের হিন্দু নারী সম্পত্তি অধিকার আইন প্রযোজ্য"
                    specialNoteDescriptionBn =
                        "আইনের ৩(১) ধারা অনুযায়ী পুত্রদের উপস্থিতিতে বিধবা স্ত্রী এক পুত্রের সমান অংশ (সীমিত স্বত্ব / জীবনস্বত্ব) প্রাপ্ত হয়েছেন। একাধিক স্ত্রী থাকলে তারা একত্রে ১টি পুত্রের অংশ সমান ভাগে বণ্টন করে নিবেন।"

                    val widowsBn = InheritanceNumberFormatter.toBnDigits(widowsCount)
                    heirs += createShare(
                        totalLand = safeTotalLand,
                        totalSqFeet = totalSqFeet,
                        totalFraction = 1.0 / totalUnits.toDouble(),
                        count = widowsCount,
                        id = "widow",
                        relationBn = "বিধবা স্ত্রী",
                        relationEn = "Widow",
                        shareFractionBn = if (widowsCount > 1) {
                            "১/$totalUnitsBn অংশ (সকল স্ত্রী একত্রে)"
                        } else {
                            "১/$totalUnitsBn অংশ"
                        },
                        legalNoteBn = if (widowsCount > 1) {
                            "$widowsBn জন বিধবা স্ত্রী একত্রে ১ পুত্রের অংশ সমান ভাগে পাবেন (জীবনস্বত্ব / Limited Estate)"
                        } else {
                            "এক পুত্রের সমান অংশ (জীবনস্বত্ব / Limited Estate under 1937 Act)"
                        },
                        badgeTone = HeirBadgeTone.SECONDARY,
                    )
                }

                if (sonsCount > 0) {
                    heirs += createShare(
                        totalLand = safeTotalLand,
                        totalSqFeet = totalSqFeet,
                        totalFraction = sonsCount.toDouble() / totalUnits.toDouble(),
                        count = sonsCount,
                        id = "son",
                        relationBn = "পুত্র",
                        relationEn = "Son",
                        shareFractionBn = "১/$totalUnitsBn অংশ (জনপ্রতি)",
                        legalNoteBn = "দায়ভাগ আইন অনুযায়ী পূর্ণ স্বত্বাধিকারী (Absolute Estate)",
                        badgeTone = HeirBadgeTone.PRIMARY,
                    )
                }

                if (predeceasedSonsCount > 0) {
                    heirs += createShare(
                        totalLand = safeTotalLand,
                        totalSqFeet = totalSqFeet,
                        totalFraction = predeceasedSonsCount.toDouble() / totalUnits.toDouble(),
                        count = predeceasedSonsCount,
                        id = "predeceased_son_branch",
                        relationBn = "মৃত পুত্রের পরিবার",
                        relationEn = "Predeceased Son Branch",
                        shareFractionBn = "১/$totalUnitsBn অংশ (শাখা প্রতি)",
                        legalNoteBn = "প্রতিনিধিত্বের নীতি (Doctrine of Representation) অনুযায়ী মৃত পুত্রের ওয়ারিশদের প্রাপ্য",
                        badgeTone = HeirBadgeTone.OUTLINE,
                    )
                }
            }

            hasWidow -> {
                isSpecialApplied = true
                specialNoteTitleBn = "বিধবা স্ত্রীর একক উত্তরাধিকার (দায়ভাগ আইন)"
                specialNoteDescriptionBn =
                    "পুত্র বা পৌত্র না থাকায় দায়ভাগ আইন অনুযায়ী বিধবা স্ত্রী সমগ্র সম্পত্তি জীবনস্বত্ব (Hindu Woman's Estate) হিসেবে ভোগ করবেন।"
                notes += specialNoteDescriptionBn

                val widowsBn = InheritanceNumberFormatter.toBnDigits(widowsCount)
                heirs += createShare(
                    totalLand = safeTotalLand,
                    totalSqFeet = totalSqFeet,
                    totalFraction = 1.0,
                    count = widowsCount,
                    id = "widow",
                    relationBn = "বিধবা স্ত্রী",
                    relationEn = "Widow",
                    shareFractionBn = if (widowsCount > 1) {
                        "১০০% ($widowsBn জনে সমবণ্টন)"
                    } else {
                        "১০০% (সমুদয় সম্পত্তি)"
                    },
                    legalNoteBn = "পুত্র না থাকায় সমগ্র সম্পত্তির জীবনস্বত্বাধিকারী (হিন্দু উইমেন্স এস্টেট)",
                    badgeTone = HeirBadgeTone.SECONDARY,
                )
            }

            unmarriedDaughtersCount > 0 -> {
                notes += "দায়ভাগ আইন: পুত্র ও বিধবা না থাকায় কুমারী কন্যারা বিবাহিতা কন্যাদের সম্পূর্ণ বাদ দিয়ে অগ্রাধিকার পান।"
                heirs += createEqualFullShare(
                    totalLand = safeTotalLand,
                    totalSqFeet = totalSqFeet,
                    count = unmarriedDaughtersCount,
                    id = "unmarried_daughter",
                    relationBn = "কুমারী কন্যা",
                    relationEn = "Unmarried Daughter",
                    legalNoteBn = "বিবাহিতা কন্যাদের বাদ দিয়ে প্রথম অগ্রাধিকারপ্রাপ্ত (জীবনস্বত্ব / Limited Estate)",
                    badgeTone = HeirBadgeTone.PRIMARY,
                )
            }

            marriedDaughtersWithSonCount > 0 -> {
                notes += "দায়ভাগ আইন: কুমারী কন্যা না থাকায় পুত্রবতী বা সন্তানসম্ভবা বিবাহিতা কন্যারা সমবণ্টন পান (নিঃসন্তান বা বন্ধ্যা কন্যারা অংশ পান না)।"
                heirs += createEqualFullShare(
                    totalLand = safeTotalLand,
                    totalSqFeet = totalSqFeet,
                    count = marriedDaughtersWithSonCount,
                    id = "married_daughter_with_son",
                    relationBn = "পুত্রবতী বিবাহিতা কন্যা",
                    relationEn = "Married Daughter with Son",
                    legalNoteBn = "পুত্রবতী কন্যা হিসেবে জীবনস্বত্বাধিকারী (Limited Estate)",
                    badgeTone = HeirBadgeTone.SECONDARY,
                )
            }

            daughterSonsCount > 0 -> {
                notes += "দায়ভাগ আইন: কন্যাদের অবর্তমানে দৌহিত্র (মেয়ের পুত্রসন্তান) পূর্ণ স্বত্বে (Absolute Estate) মালিকানা পান।"
                heirs += createEqualFullShare(
                    totalLand = safeTotalLand,
                    totalSqFeet = totalSqFeet,
                    count = daughterSonsCount,
                    id = "daughter_son",
                    relationBn = "দৌহিত্র / নাতি",
                    relationEn = "Daughter's Son",
                    legalNoteBn = "দৌহিত্র হিসেবে সমুদয় সম্পত্তির পূর্ণ স্বত্বাধিকারী (Absolute Estate)",
                    badgeTone = HeirBadgeTone.PRIMARY,
                )
            }

            input.father -> {
                notes += "দায়ভাগ আইন: বংশধরদের অবর্তমানে পিতা সমগ্র সম্পত্তির পূর্ণ স্বত্বাধিকারী।"
                heirs += createEqualFullShare(
                    totalLand = safeTotalLand,
                    totalSqFeet = totalSqFeet,
                    count = 1,
                    id = "father",
                    relationBn = "পিতা",
                    relationEn = "Father",
                    legalNoteBn = "উত্তরাধিকার ক্রম অনুযায়ী পিতার পূর্ণ স্বত্বাধিকার",
                    badgeTone = HeirBadgeTone.PRIMARY,
                )
            }

            input.mother -> {
                notes += "দায়ভাগ আইন: পিতার অবর্তমানে মাতা সমগ্র সম্পত্তি জীবনস্বত্ব (Limited Estate) হিসেবে পান।"
                heirs += createEqualFullShare(
                    totalLand = safeTotalLand,
                    totalSqFeet = totalSqFeet,
                    count = 1,
                    id = "mother",
                    relationBn = "মাতা",
                    relationEn = "Mother",
                    legalNoteBn = "পিতার অবর্তমানে মাতার জীবনস্বত্বাধিকার (Hindu Woman's Estate)",
                    badgeTone = HeirBadgeTone.SECONDARY,
                )
            }

            fullBrothersCount > 0 -> {
                notes += "দায়ভাগ আইন: পিতামাতার অবর্তমানে সহোদর ভাইয়েরা সমান অংশে পূর্ণ স্বত্বাধিকার পান।"
                heirs += createEqualFullShare(
                    totalLand = safeTotalLand,
                    totalSqFeet = totalSqFeet,
                    count = fullBrothersCount,
                    id = "full_brother",
                    relationBn = "সহোদর ভাই",
                    relationEn = "Full Brother",
                    legalNoteBn = "সহোদর ভাই হিসেবে পূর্ণ স্বত্বাধিকারী",
                    badgeTone = HeirBadgeTone.PRIMARY,
                )
            }
        }

        val totalDistributedLand = heirs.sumOf { it.landAmount }
        val totalDistributedPercentage = heirs.sumOf { it.percentage }
        val remainingLand = maxOf(0.0, safeTotalLand - totalDistributedLand)

        return CalculationSummary(
            mode = InheritanceMode.HINDU,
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

    private fun createEqualFullShare(
        totalLand: Double,
        totalSqFeet: Double,
        count: Int,
        id: String,
        relationBn: String,
        relationEn: String,
        legalNoteBn: String,
        badgeTone: HeirBadgeTone,
    ): HeirShare {
        val shareFractionBn = if (count > 1) {
            "১/${InheritanceNumberFormatter.toBnDigits(count)} অংশ (জনপ্রতি)"
        } else {
            "১০০% (সমুদয় সম্পত্তি)"
        }
        return createShare(
            totalLand = totalLand,
            totalSqFeet = totalSqFeet,
            totalFraction = 1.0,
            count = count,
            id = id,
            relationBn = relationBn,
            relationEn = relationEn,
            shareFractionBn = shareFractionBn,
            legalNoteBn = legalNoteBn,
            badgeTone = badgeTone,
        )
    }

    private fun createShare(
        totalLand: Double,
        totalSqFeet: Double,
        totalFraction: Double,
        count: Int,
        id: String,
        relationBn: String,
        relationEn: String,
        shareFractionBn: String,
        legalNoteBn: String,
        badgeTone: HeirBadgeTone,
    ): HeirShare {
        val safeCount = if (count > 0) count else 1
        val landAmount = totalLand * totalFraction
        val sqFeet = totalSqFeet * totalFraction
        return HeirShare(
            id = id,
            relationBn = relationBn,
            relationEn = relationEn,
            count = count,
            shareFractionBn = shareFractionBn,
            percentage = totalFraction * 100.0,
            individualPercentage = (totalFraction / safeCount.toDouble()) * 100.0,
            landAmount = landAmount,
            individualLandAmount = landAmount / safeCount.toDouble(),
            sqFeet = sqFeet,
            individualSqFeet = sqFeet / safeCount.toDouble(),
            legalNoteBn = legalNoteBn,
            badgeTone = badgeTone,
        )
    }
}
