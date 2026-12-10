package com.mouzamappro.feature.tool.bontok.engine

/**
 * Default columns, land-class quick chips, metadata/print defaults, placeholders,
 * and 6 sample rows matching `new/web/src/features/bontok/constants.ts`.
 */
object BontokConstants {
    const val BACKUP_VERSION: Int = 2
    const val APP_NAME: String = "Mouza Map Pro - Bontok Sheet"
    const val MAX_BACKUP_BYTES: Int = 2 * 1024 * 1024
    const val MIN_ROWS_LIMIT: Int = 1
    const val MAX_ROWS_LIMIT: Int = 60

    val DEFAULT_BONTOK_COLUMNS: List<BontokColumn> = listOf(
        BontokColumn(id = "sl", key = "sl", label = "ক্র. নং", visible = true, widthPercent = 5.0),
        BontokColumn(id = "deedNo", key = "deedNo", label = "দলিল নং", visible = true, widthPercent = 10.0),
        BontokColumn(id = "deedDate", key = "deedDate", label = "দলিল তাং", visible = true, widthPercent = 10.0),
        BontokColumn(id = "saKhatian", key = "saKhatian", label = "SA খং নং", visible = true, widthPercent = 8.0),
        BontokColumn(id = "mutationKhatian", key = "mutationKhatian", label = "খারিজ খং নং", visible = true, widthPercent = 9.0),
        BontokColumn(id = "dpKhatian", key = "dpKhatian", label = "ডিপি খং নং", visible = true, widthPercent = 8.0),
        BontokColumn(id = "formerDag", key = "formerDag", label = "পুরাতন দাগ", visible = true, widthPercent = 10.0),
        BontokColumn(id = "newDag", key = "newDag", label = "নতুন দাগ", visible = true, widthPercent = 10.0),
        BontokColumn(id = "landClass", key = "landClass", label = "রকম", visible = true, widthPercent = 8.0),
        BontokColumn(id = "totalArea", key = "totalArea", label = "মোট পরিমাণ", visible = true, widthPercent = 11.0),
        BontokColumn(id = "shareArea", key = "shareArea", label = "অংশ", visible = true, widthPercent = 11.0),
    )

    val LAND_CLASS_CHIPS: List<String> = listOf(
        "নাল",
        "ডাঙ্গা",
        "বাড়ি",
        "ভিটা",
        "ডোবা",
        "পুকুর",
        "পুকুর পাড়",
        "ধানী",
        "বাগান",
        "পতিত",
        "রাস্তা",
    )

    val DEFAULT_BONTOK_METADATA: BontokMetadata = BontokMetadata(
        mouza = "",
        jlNo = "",
        ownerName = "",
        thana = "",
        district = "",
        tofshil = "",
        surveyDate = "",
        title = "জমি বণ্টক ও খতিয়ান-দাগ বিবরণী (চিঠা)",
        surveyorName = "",
        surveyorPhone = "",
    )

    val DEFAULT_BONTOK_PRINT_OPTIONS: BontokPrintOptions = BontokPrintOptions(
        density = BontokDensity.STANDARD,
        showSurveyorSign = true,
        showClientSign = true,
        showSealBox = false,
        showTotalRow = true,
        fillBlankRows = true,
        minRowsCount = 20,
        pageBreakAfterRow = null,
    )

    val SAMPLE_BONTOK_METADATA: BontokMetadata = BontokMetadata(
        mouza = "দাড়াইল",
        jlNo = "১৭৪",
        ownerName = "জামান",
        thana = "সদর",
        district = "দিনাজপুর",
        tofshil = "ক",
        surveyDate = "১৩ অক্টোবর ২০২৬",
        title = "জমি বণ্টক ও খতিয়ান-দাগ বিবরণী (চিঠা)",
        surveyorName = "মো: মোশাররফ হোসেন",
        surveyorPhone = "০১৭১৫০০৪০৩৪",
    )

    val SAMPLE_BONTOK_ROWS: List<BontokRow> = listOf(
        BontokRow(
            id = "row-1",
            values = mapOf(
                "deedNo" to "৪১৩৯",
                "deedDate" to "২২-০৪-১৯৭২",
                "saKhatian" to "১৩৪",
                "mutationKhatian" to "",
                "dpKhatian" to "৭৬",
                "formerDag" to "১০",
                "newDag" to "১৪",
                "landClass" to "দলা",
                "totalArea" to "৬১ শতক",
                "shareArea" to "৬১ শতক",
            ),
        ),
        BontokRow(
            id = "row-2",
            values = mapOf(
                "deedNo" to "২২৫৭৬",
                "deedDate" to "১৮-০৮-১৯৭৯",
                "saKhatian" to "৩১৬",
                "mutationKhatian" to "",
                "dpKhatian" to "৬৬",
                "formerDag" to "৩২",
                "newDag" to "১৬",
                "landClass" to "দলা",
                "totalArea" to "২১ শতক",
                "shareArea" to "১০.৫ শতক",
            ),
        ),
        BontokRow(
            id = "row-3",
            values = mapOf(
                "deedNo" to "২২৫৭৬\n১১১৪৯\n৮৭৩",
                "deedDate" to "১৮-০৮-১৯৭৯\n২৮-০৮-১৯৭২\n২৮-০১-১৯৯৯",
                "saKhatian" to "৩১৬\n২৩০",
                "mutationKhatian" to "",
                "dpKhatian" to "৬৬",
                "formerDag" to "৫১",
                "newDag" to "৪১",
                "landClass" to "পুকুর",
                "totalArea" to "১৮ শতক",
                "shareArea" to "০৬ শতক",
            ),
        ),
        BontokRow(
            id = "row-4",
            values = mapOf(
                "deedNo" to "২২৫৭৬\n১১১৪৯\n৮৭৩",
                "deedDate" to "১৮-০৮-১৯৭৯\n২৮-০৮-১৯৭২\n২৮-০১-১৯৯৯",
                "saKhatian" to "৩১৬\n২৩০",
                "mutationKhatian" to "",
                "dpKhatian" to "৬৬",
                "formerDag" to "৫২",
                "newDag" to "৩৯",
                "landClass" to "ডাঙ্গা",
                "totalArea" to "১৮ শতক",
                "shareArea" to "০৬ শতক",
            ),
        ),
        BontokRow(
            id = "row-5",
            values = mapOf(
                "deedNo" to "২২৪৭৪\n১১১৪৯",
                "deedDate" to "১৮-০৮-১৯৭৯\n২৮-০৮-১৯৭২",
                "saKhatian" to "৩১৬",
                "mutationKhatian" to "",
                "dpKhatian" to "৬৬",
                "formerDag" to "৩৪",
                "newDag" to "১৮",
                "landClass" to "দলা",
                "totalArea" to "১১২ শতক",
                "shareArea" to "১১২ শতক",
            ),
        ),
        BontokRow(
            id = "row-6",
            values = mapOf(
                "deedNo" to "",
                "deedDate" to "",
                "saKhatian" to "",
                "mutationKhatian" to "",
                "dpKhatian" to "",
                "formerDag" to "০৯",
                "newDag" to "১২",
                "landClass" to "দলা",
                "totalArea" to "৪৩ শতক",
                "shareArea" to "১৫ শতক",
            ),
        ),
    )

    val COLUMN_PLACEHOLDERS: Map<String, String> = mapOf(
        "deedNo" to "৪১৩৯",
        "deedDate" to "২২-০৪-১৯৭২",
        "totalArea" to "৪০ শতক",
        "shareArea" to "৪০ শতক",
        "newDag" to "১৫২৯",
        "formerDag" to "১৩৪৮",
    )
}
