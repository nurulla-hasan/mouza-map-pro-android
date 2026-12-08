package com.mouzamappro.feature.tool.unitconverter.engine

/** Total til in a full 16-anna Khatian share (16 * 20 * 4 * 3 * 20 = 76,800). */
const val TOTAL_TIL_IN_16_ANNA: Int = 76_800

/** Ordered list of all 16 supported land area units. */
val AREA_UNIT_LIST: List<AreaUnitDef> = listOf(
    AreaUnitDef(
        key = AreaUnitKey.SHOTOK,
        labelBn = "শতক (Decimal)",
        labelEn = "Decimal / Shotok",
        toSqFt = 435.6,
        category = AreaUnitCategory.STANDARD,
        descriptionBn = "১ শতক = ৪৩৫.৬ বর্গফুট = ১০০ অজুতাংশ",
    ),
    AreaUnitDef(
        key = AreaUnitKey.KATHA,
        labelBn = "কাঠা",
        labelEn = "Katha",
        toSqFt = 720.0,
        category = AreaUnitCategory.STANDARD,
        descriptionBn = "১ কাঠা = ৭২০ বর্গফুট = ১.৬৫২৮ শতক",
    ),
    AreaUnitDef(
        key = AreaUnitKey.BIGHA,
        labelBn = "বিঘা (প্রমিত)",
        labelEn = "Bigha (Standard)",
        toSqFt = 14400.0,
        category = AreaUnitCategory.STANDARD,
        descriptionBn = "১ বিঘা = ২০ কাঠা = ১৪,৪০০ বর্গফুট = ৩৩.০৬ শতক",
    ),
    AreaUnitDef(
        key = AreaUnitKey.ACRE,
        labelBn = "একর",
        labelEn = "Acre",
        toSqFt = 43560.0,
        category = AreaUnitCategory.STANDARD,
        descriptionBn = "১ একর = ১০০ শতক = ৩ বিঘা ৮ ছটাক",
    ),
    AreaUnitDef(
        key = AreaUnitKey.SQFT,
        labelBn = "বর্গফুট",
        labelEn = "Square Feet",
        toSqFt = 1.0,
        category = AreaUnitCategory.STANDARD,
        descriptionBn = "আন্তর্জাতিক বর্গফুট",
    ),
    AreaUnitDef(
        key = AreaUnitKey.SQM,
        labelBn = "বর্গমিটার",
        labelEn = "Square Meter",
        toSqFt = 10.7639,
        category = AreaUnitCategory.STANDARD,
        descriptionBn = "১ বর্গমিটার = ১০.৭৬৩৯ বর্গফুট",
    ),
    AreaUnitDef(
        key = AreaUnitKey.SQYARD,
        labelBn = "বর্গগজ",
        labelEn = "Square Yard",
        toSqFt = 9.0,
        category = AreaUnitCategory.STANDARD,
        descriptionBn = "১ বর্গগজ = ৯ বর্গফুট",
    ),
    AreaUnitDef(
        key = AreaUnitKey.HECTARE,
        labelBn = "হেক্টর",
        labelEn = "Hectare",
        toSqFt = 107639.1,
        category = AreaUnitCategory.STANDARD,
        descriptionBn = "১ হেক্টর = ২.৪৭ একর = ২৪৭.১ শতক",
    ),
    AreaUnitDef(
        key = AreaUnitKey.CHHATAK,
        labelBn = "ছটাক",
        labelEn = "Chhatak",
        toSqFt = 45.0,
        category = AreaUnitCategory.CADASTRAL,
        descriptionBn = "১ ছটাক = ৪৫ বর্গফুট (১৬ ছটাক = ১ কাঠা)",
    ),
    AreaUnitDef(
        key = AreaUnitKey.GONDA_AREA,
        labelBn = "গণ্ডা (জমি)",
        labelEn = "Gonda (Land)",
        toSqFt = 871.2,
        category = AreaUnitCategory.CADASTRAL,
        descriptionBn = "১ গণ্ডা জমি = ২ শতক = ৮৭১.২ বর্গফুট",
    ),
    AreaUnitDef(
        key = AreaUnitKey.OJUTANGSHO,
        labelBn = "অজুতাংশ",
        labelEn = "Ojutangsho",
        toSqFt = 4.356,
        category = AreaUnitCategory.CADASTRAL,
        descriptionBn = "১ শতক = ১০০ অজুতাংশ (৪.৩৫৬ বর্গফুট)",
    ),
    AreaUnitDef(
        key = AreaUnitKey.SQLINK,
        labelBn = "বর্গ লিংক (কড়ি)",
        labelEn = "Square Link",
        toSqFt = 0.4356,
        category = AreaUnitCategory.SURVEYOR,
        descriptionBn = "১,০০০ বর্গ লিংক = ১ শতক",
    ),
    AreaUnitDef(
        key = AreaUnitKey.SQCHAIN,
        labelBn = "বর্গ চেইন (শিকল)",
        labelEn = "Square Chain",
        toSqFt = 4356.0,
        category = AreaUnitCategory.SURVEYOR,
        descriptionBn = "১ বর্গ চেইন = ১০ শতক",
    ),
    AreaUnitDef(
        key = AreaUnitKey.KANI_STD,
        labelBn = "কানি (চট্টগ্রাম/নোয়াখালী)",
        labelEn = "Kani (40 Shotok)",
        toSqFt = 17424.0,
        category = AreaUnitCategory.REGIONAL,
        descriptionBn = "১ প্রমিত কানি = ২০ গণ্ডা = ৪০ শতক",
    ),
    AreaUnitDef(
        key = AreaUnitKey.KEDAR,
        labelBn = "কেদার (সিলেট)",
        labelEn = "Kedar (Sylhet 33 Shotok)",
        toSqFt = 14374.8,
        category = AreaUnitCategory.REGIONAL,
        descriptionBn = "১ কেদার = ৩৩ শতক (১ কানি = ১২ কেদার)",
    ),
    AreaUnitDef(
        key = AreaUnitKey.PAKHI,
        labelBn = "পাখী (ময়মনসিংহ/টাঙ্গাইল)",
        labelEn = "Pakhi (30 Shotok)",
        toSqFt = 13068.0,
        category = AreaUnitCategory.REGIONAL,
        descriptionBn = "১ পাখী = ৩০ শতক (কাঁচা বিঘা)",
    ),
)

/** Lookup map of all area unit definitions keyed by [AreaUnitKey]. */
val AREA_UNITS: Map<AreaUnitKey, AreaUnitDef> = AREA_UNIT_LIST.associateBy { it.key }

/** Ordered list of all 11 supported length units. */
val LENGTH_UNIT_LIST: List<LengthUnitDef> = listOf(
    LengthUnitDef(
        key = LengthUnitKey.INCH,
        labelBn = "ইঞ্চি",
        labelEn = "Inch",
        toFeet = 1.0 / 12.0,
        category = LengthUnitCategory.STANDARD,
        descriptionBn = "১ ফুট = ১২ ইঞ্চি",
    ),
    LengthUnitDef(
        key = LengthUnitKey.FOOT,
        labelBn = "ফুট",
        labelEn = "Foot",
        toFeet = 1.0,
        category = LengthUnitCategory.STANDARD,
        descriptionBn = "১ ফুট = ১২ ইঞ্চি",
    ),
    LengthUnitDef(
        key = LengthUnitKey.GAJ,
        labelBn = "গজ (Yard)",
        labelEn = "Yard",
        toFeet = 3.0,
        category = LengthUnitCategory.STANDARD,
        descriptionBn = "১ গজ = ৩ ফুট = ৩৬ ইঞ্চি",
    ),
    LengthUnitDef(
        key = LengthUnitKey.METER,
        labelBn = "মিটার",
        labelEn = "Meter",
        toFeet = 3.28084,
        category = LengthUnitCategory.STANDARD,
        descriptionBn = "১ মিটার = ৩.২৮০৮৪ ফুট",
    ),
    LengthUnitDef(
        key = LengthUnitKey.HAAT,
        labelBn = "হাত",
        labelEn = "Haat",
        toFeet = 1.5,
        category = LengthUnitCategory.CADASTRAL,
        descriptionBn = "১ হাত = ১৮ ইঞ্চি = ১.৫ ফুট",
    ),
    LengthUnitDef(
        key = LengthUnitKey.GIRA,
        labelBn = "গিরা",
        labelEn = "Gira",
        toFeet = 0.1875,
        category = LengthUnitCategory.CADASTRAL,
        descriptionBn = "১ গিরা = ২.২৫ ইঞ্চি (১ গজ = ১৬ গিরা)",
    ),
    LengthUnitDef(
        key = LengthUnitKey.LINK,
        labelBn = "লিংক (কড়ি)",
        labelEn = "Gunter Link",
        toFeet = 0.66,
        category = LengthUnitCategory.CADASTRAL,
        descriptionBn = "১ লিংক = ৭.৯২ ইঞ্চি = ০.৬৬ ফুট",
    ),
    LengthUnitDef(
        key = LengthUnitKey.CHAIN,
        labelBn = "চেইন (শিকল)",
        labelEn = "Gunter Chain",
        toFeet = 66.0,
        category = LengthUnitCategory.CADASTRAL,
        descriptionBn = "১ শিকল = ১০০ লিংক = ৬৬ ফুট = ২২ গজ = ৪৪ হাত",
    ),
    LengthUnitDef(
        key = LengthUnitKey.RASHI,
        labelBn = "রশি",
        labelEn = "Rashi",
        toFeet = 132.0,
        category = LengthUnitCategory.CADASTRAL,
        descriptionBn = "১ রশি = ২ শিকল = ১৩২ ফুট = ৮৮ হাত",
    ),
    LengthUnitDef(
        key = LengthUnitKey.KILOMETER,
        labelBn = "কিলোমিটার",
        labelEn = "Kilometer",
        toFeet = 3280.84,
        category = LengthUnitCategory.STANDARD,
        descriptionBn = "১ কিলোমিটার = ১,০০০ মিটার",
    ),
    LengthUnitDef(
        key = LengthUnitKey.MILE,
        labelBn = "মাইল",
        labelEn = "Mile",
        toFeet = 5280.0,
        category = LengthUnitCategory.STANDARD,
        descriptionBn = "১ মাইল = ৫,২৮০ ফুট = ৮০ শিকল = ১,৭৬০ গজ",
    ),
)

/** Lookup map of all length unit definitions keyed by [LengthUnitKey]. */
val LENGTH_UNITS: Map<LengthUnitKey, LengthUnitDef> = LENGTH_UNIT_LIST.associateBy { it.key }

/** Eight common quick-fill presets for the all-in-one land converter. */
val QUICK_PRESETS: List<QuickPreset> = listOf(
    QuickPreset(labelBn = "১ শতক", amount = 1.0, unit = AreaUnitKey.SHOTOK),
    QuickPreset(labelBn = "৫ শতক", amount = 5.0, unit = AreaUnitKey.SHOTOK),
    QuickPreset(labelBn = "১০ শতক", amount = 10.0, unit = AreaUnitKey.SHOTOK),
    QuickPreset(labelBn = "১ কাঠা", amount = 1.0, unit = AreaUnitKey.KATHA),
    QuickPreset(labelBn = "৫ কাঠা", amount = 5.0, unit = AreaUnitKey.KATHA),
    QuickPreset(labelBn = "১ বিঘা (৩৩.০৬ শতক)", amount = 1.0, unit = AreaUnitKey.BIGHA),
    QuickPreset(labelBn = "১০০ শতক (১ একর)", amount = 100.0, unit = AreaUnitKey.SHOTOK),
    QuickPreset(labelBn = "৪০ শতক (১ কানি)", amount = 40.0, unit = AreaUnitKey.SHOTOK),
)

/** Multipliers displayed in the pair converter reference table. */
val PAIR_MULTIPLIER_STEPS: List<Int> = listOf(1, 2, 5, 10, 20, 50, 100)
