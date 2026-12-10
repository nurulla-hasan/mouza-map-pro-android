package com.mouzamappro.feature.tool.bontok.engine

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class BontokReportFormatterTest {

    @Test
    fun `formats plain text Bengali report with metadata, rows, and totals`() {
        val snapshot = BontokSheetSnapshot(
            metadata = BontokConstants.SAMPLE_BONTOK_METADATA,
            columns = BontokConstants.DEFAULT_BONTOK_COLUMNS,
            rows = BontokConstants.SAMPLE_BONTOK_ROWS,
            printOptions = BontokConstants.DEFAULT_BONTOK_PRINT_OPTIONS,
        )

        val report = BontokReportFormatter.formatPlainTextReport(snapshot)

        assertThat(report).contains("জমি বণ্টক ও খতিয়ান-দাগ বিবরণী (চিঠা)")
        assertThat(report).contains("মৌজা: দাড়াইল | জে.এল নং: ১৭৪")
        assertThat(report).contains("থানা: সদর | জেলা: দিনাজপুর")
        assertThat(report).contains("মালিক / শরিক: জামান")
        assertThat(report).contains("সার্ভেয়ার / আমিন: মো: মোশাররফ হোসেন (০১৭১৫০০৪০৩৪)")
        assertThat(report).contains("১. দলিল নং: ৪১৩৯")
        assertThat(report).contains("৩. দলিল নং: ২২৫৭৬, ১১১৪৯, ৮৭৩")
        assertThat(report).contains("৬. পুরাতন দাগ: ০৯")
        assertThat(report).contains("মোট দাগ: ৬টি")
        assertThat(report).contains("মোট পরিমাণ: ২৭৩ শতক")
        assertThat(report).contains("মোট অংশ: ২১০.৫ শতক")
    }

    @Test
    fun `formats plain text empty sheet gracefully and respects hidden columns`() {
        val hiddenCols = BontokConstants.DEFAULT_BONTOK_COLUMNS.map { col ->
            if (col.key == "saKhatian") col.copy(visible = false) else col
        }
        val emptySnapshot = BontokSheetSnapshot(
            metadata = BontokConstants.DEFAULT_BONTOK_METADATA,
            columns = hiddenCols,
            rows = emptyList(),
        )

        val emptyReport = BontokReportFormatter.formatPlainTextReport(emptySnapshot)
        assertThat(emptyReport).contains("কোনো দাগের তথ্য যোগ করা হয়নি।")
        assertThat(emptyReport).contains("মোট দাগ: ০টি")
        assertThat(emptyReport).contains("মোট পরিমাণ: ০ শতক")
        assertThat(emptyReport).contains("মোট অংশ: ০ শতক")

        val singleRowSnapshot = emptySnapshot.copy(
            rows = listOf(BontokConstants.SAMPLE_BONTOK_ROWS.first()),
        )
        val filteredReport = BontokReportFormatter.formatPlainTextReport(singleRowSnapshot)
        assertThat(filteredReport).doesNotContain("SA খং নং:")
        assertThat(filteredReport).contains("নতুন দাগ: ১৪")
    }

    @Test
    fun `builds A4 printable HTML with visible columns, totals, blank row padding, and signatures`() {
        val columns = BontokConstants.DEFAULT_BONTOK_COLUMNS.map { col ->
            if (col.key == "mutationKhatian") col.copy(visible = false) else col
        }
        val snapshot = BontokSheetSnapshot(
            metadata = BontokConstants.SAMPLE_BONTOK_METADATA,
            columns = columns,
            rows = BontokConstants.SAMPLE_BONTOK_ROWS,
            printOptions = BontokPrintOptions(
                density = BontokDensity.STANDARD,
                showSurveyorSign = true,
                showClientSign = true,
                showSealBox = true,
                showTotalRow = true,
                fillBlankRows = true,
                minRowsCount = 10,
                pageBreakAfterRow = null,
            ),
        )

        val html = BontokReportFormatter.buildPrintableHtml(snapshot)

        assertThat(html).contains("size: A4 portrait;")
        assertThat(html).contains("মৌজা ম্যাপ প্রো | বণ্টক ও চিঠা বিবরণী")
        assertThat(html).doesNotContain("খারিজ খং নং")
        assertThat(html).contains("মোট শতক / সর্বমোট:")
        assertThat(html).contains("২৭৩ শতক")
        assertThat(html).contains("২১০.৫ শতক")
        // 6 data rows + 4 blank padding rows = serials up to ১০
        assertThat(html).contains("<td class=\"cell-sl\">১০</td>")
        assertThat(html).doesNotContain("<td class=\"cell-sl\">১১</td>")
        assertThat(html).contains("শরিক / মালিকের স্বাক্ষর")
        assertThat(html).contains("সিলমোহর")
        assertThat(html).contains("মো: মোশাররফ হোসেন")
        assertThat(html).contains("২২৫৭৬<br/>১১১৪৯<br/>৮৭৩")
    }

    @Test
    fun `splits printable HTML into multiple A4 pages on pageBreakAfterRow and escapes HTML`() {
        val rows = (1..5).map { idx ->
            BontokRow(
                id = "r-$idx",
                values = mapOf(
                    "newDag" to "দাগ-$idx",
                    "totalArea" to "১০ শতক",
                    "shareArea" to "৫ শতক",
                ),
            )
        }
        val snapshot = BontokSheetSnapshot(
            metadata = BontokMetadata(
                mouza = "<script>alert(1)</script>",
                ownerName = "রহিম & করিম",
            ),
            columns = BontokConstants.DEFAULT_BONTOK_COLUMNS,
            rows = rows,
            printOptions = BontokPrintOptions(
                density = BontokDensity.AUTO,
                showSurveyorSign = false,
                showClientSign = false,
                showSealBox = false,
                showTotalRow = false,
                fillBlankRows = false,
                minRowsCount = 20,
                pageBreakAfterRow = 3,
            ),
        )

        val html = BontokReportFormatter.buildPrintableHtml(snapshot)

        assertThat(html).contains("পৃষ্ঠা ১ / ২")
        assertThat(html).contains("পৃষ্ঠা ২ / ২")
        assertThat(html).doesNotContain("মোট শতক / সর্বমোট:")
        assertThat(html).doesNotContain("শরিক / মালিকের স্বাক্ষর")
        assertThat(html).doesNotContain("সিলমোহর")
        assertThat(html).doesNotContain("<script>")
        assertThat(html).contains("&lt;script&gt;alert(1)&lt;/script&gt;")
        assertThat(html).contains("রহিম &amp; করিম")
        assertThat(html).doesNotContain("<td class=\"cell-sl\">৬</td>")
    }
}
