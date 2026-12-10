package com.mouzamappro.feature.tool.bontok.presentation

import com.mouzamappro.feature.tool.bontok.engine.BontokAreaCalculator
import com.mouzamappro.feature.tool.bontok.engine.BontokColumn
import com.mouzamappro.feature.tool.bontok.engine.BontokConstants
import com.mouzamappro.feature.tool.bontok.engine.BontokMetadata
import com.mouzamappro.feature.tool.bontok.engine.BontokPrintOptions
import com.mouzamappro.feature.tool.bontok.engine.BontokRow
import com.mouzamappro.feature.tool.bontok.engine.BontokSheetSnapshot
import java.time.LocalDate

/** Top-level 2-tab switch for the mobile Bontok & Chitha Sheet workflow. */
enum class BontokTab(val labelBn: String) {
    EDITOR("তথ্য ও সারি"),
    PREVIEW("চিঠা প্রিভিউ"),
}

/** One-shot UI side effects emitted by [BontokViewModel]. */
sealed interface BontokEffect {
    data class ShowSnackbar(
        val messageBn: String,
        val isError: Boolean = false,
    ) : BontokEffect

    data class CopyReport(
        val text: String,
        val messageBn: String = "চিঠা বিবরণী কপি হয়েছে",
    ) : BontokEffect

    data class ShareReport(
        val text: String,
        val chooserTitleBn: String = "চিঠা বিবরণী শেয়ার করুন",
    ) : BontokEffect

    data class PrintDocument(
        val html: String,
        val jobName: String,
    ) : BontokEffect
}

/** Immutable UI state for the Bontok & Chitha Sheet Builder screen. */
data class BontokUiState(
    val activeTab: BontokTab = BontokTab.EDITOR,
    val isLoaded: Boolean = false,
    val metadata: BontokMetadata = BontokConstants.DEFAULT_BONTOK_METADATA,
    val columns: List<BontokColumn> = BontokConstants.DEFAULT_BONTOK_COLUMNS,
    val rows: List<BontokRow> = emptyList(),
    val printOptions: BontokPrintOptions = BontokConstants.DEFAULT_BONTOK_PRINT_OPTIONS,
    val isRestored: Boolean = false,
    val isMetadataExpanded: Boolean = false,
    val isSettingsOpen: Boolean = false,
    val isClearConfirmOpen: Boolean = false,
    val editingRow: BontokRow? = null,
    val isAddingNewRow: Boolean = false,
    val totalAreaShotok: Double = 0.0,
    val totalShareShotok: Double = 0.0,
    val totalAreaLabelBn: String = "০ শতক",
    val totalShareLabelBn: String = "০ শতক",
) {
    val snapshot: BontokSheetSnapshot
        get() = BontokSheetSnapshot(
            metadata = metadata,
            columns = columns,
            rows = rows,
            printOptions = printOptions,
            isRestored = isRestored,
        )

    fun withRecomputedTotals(): BontokUiState {
        val totalArea = BontokAreaCalculator.calculateColumnTotal(rows, "totalArea")
        val totalShare = BontokAreaCalculator.calculateColumnTotal(rows, "shareArea")
        return copy(
            totalAreaShotok = totalArea,
            totalShareShotok = totalShare,
            totalAreaLabelBn = BontokAreaCalculator.formatShotok(totalArea).ifEmpty { "০ শতক" },
            totalShareLabelBn = BontokAreaCalculator.formatShotok(totalShare).ifEmpty { "০ শতক" },
        )
    }
}

internal object BontokDateFormatter {
    private val BENGALI_MONTHS = listOf(
        "জানুয়ারি",
        "ফেব্রুয়ারি",
        "মার্চ",
        "এপ্রিল",
        "মে",
        "জুন",
        "জুলাই",
        "আগস্ট",
        "সেপ্টেম্বর",
        "অক্টোবর",
        "নভেম্বর",
        "ডিসেম্বর",
    )

    fun formatTodayBn(today: LocalDate = LocalDate.now()): String {
        val dayBn = BontokAreaCalculator.formatBengaliDigits(today.dayOfMonth)
        val monthBn = BENGALI_MONTHS.getOrElse(today.monthValue - 1) { "" }
        val yearBn = BontokAreaCalculator.formatBengaliDigits(today.year)
        return "$dayBn $monthBn $yearBn"
    }
}
