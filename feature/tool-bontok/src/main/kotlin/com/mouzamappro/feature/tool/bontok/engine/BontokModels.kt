package com.mouzamappro.feature.tool.bontok.engine

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Row density options for A4 Bontok/Chitha sheet rendering and printing. */
@Serializable
enum class BontokDensity(val wireValue: String, val labelBn: String) {
    @SerialName("auto")
    AUTO("auto", "স্বয়ংক্রিয়"),

    @SerialName("compact")
    COMPACT("compact", "ঘন"),

    @SerialName("standard")
    STANDARD("standard", "মানসম্মত"),

    @SerialName("relaxed")
    RELAXED("relaxed", "প্রশস্ত"),

    @SerialName("spacious")
    SPACIOUS("spacious", "অধিক প্রশস্ত");

    companion object {
        fun fromWire(raw: String?): BontokDensity =
            entries.firstOrNull { it.wireValue.equals(raw, ignoreCase = true) } ?: STANDARD
    }
}

/** Configurable table column definition matching web `BontokColumn`. */
@Serializable
data class BontokColumn(
    val id: String,
    val key: String,
    val label: String,
    val visible: Boolean = true,
    val isCustom: Boolean? = null,
    val widthPercent: Double? = null,
)

/** Single row in the Bontok/Chitha sheet, storing string values keyed by column key. */
@Serializable
data class BontokRow(
    val id: String,
    val values: Map<String, String> = emptyMap(),
)

/** Mouza, owner, and surveyor header metadata for a Bontok/Chitha sheet. */
@Serializable
data class BontokMetadata(
    val mouza: String = "",
    val jlNo: String = "",
    val ownerName: String = "",
    val thana: String = "",
    val district: String = "",
    val tofshil: String = "",
    val surveyDate: String = "",
    val title: String = "জমি বণ্টক ও খতিয়ান-দাগ বিবরণী (চিঠা)",
    val surveyorName: String = "",
    val surveyorPhone: String = "",
)

/** Print, pagination, and signature/seal visibility options. */
@Serializable
data class BontokPrintOptions(
    val density: BontokDensity = BontokDensity.STANDARD,
    val showSurveyorSign: Boolean = true,
    val showClientSign: Boolean = true,
    val showSealBox: Boolean = false,
    val showTotalRow: Boolean = true,
    val fillBlankRows: Boolean = true,
    val minRowsCount: Int = 20,
    val pageBreakAfterRow: Int? = null,
)

/** Complete normalized state snapshot of a Bontok/Chitha sheet. */
@Serializable
data class BontokSheetSnapshot(
    val metadata: BontokMetadata = BontokConstants.DEFAULT_BONTOK_METADATA,
    val columns: List<BontokColumn> = BontokConstants.DEFAULT_BONTOK_COLUMNS,
    val rows: List<BontokRow> = emptyList(),
    val printOptions: BontokPrintOptions = BontokConstants.DEFAULT_BONTOK_PRINT_OPTIONS,
    val isRestored: Boolean = false,
)

/** Versioned v2 JSON export envelope 100% compatible with web `.json` backups. */
@Serializable
data class BontokBackupEnvelope(
    val version: Int = BontokConstants.BACKUP_VERSION,
    val appName: String = BontokConstants.APP_NAME,
    val exportedAt: String = "",
    val metadata: BontokMetadata = BontokConstants.DEFAULT_BONTOK_METADATA,
    val columns: List<BontokColumn> = BontokConstants.DEFAULT_BONTOK_COLUMNS,
    val rows: List<BontokRow> = emptyList(),
    val printOptions: BontokPrintOptions = BontokConstants.DEFAULT_BONTOK_PRINT_OPTIONS,
    val isRestored: Boolean = false,
)
