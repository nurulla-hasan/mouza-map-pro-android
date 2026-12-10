package com.mouzamappro.feature.tool.bontok.engine

/**
 * Pure-Kotlin Bengali plain-text report formatter (for clipboard/share) and A4 portrait
 * HTML/CSS print document builder (for Android `PrintManager` + `WebView`).
 */
object BontokReportFormatter {

    private const val HEAVY_DIVIDER = "=================================================="
    private const val LIGHT_DIVIDER = "--------------------------------------------------"

    private data class DensityCssStyle(
        val fontSizePx: Double,
        val lineHeight: Double,
        val padY: Double,
        val padX: Double,
    )

    private data class HtmlPageSlice(
        val pageIndex: Int,
        val totalPages: Int,
        val rows: List<BontokRow>,
        val startSerial: Int,
        val blankRowCount: Int,
        val isLastPage: Boolean,
    )

    /** Formats a readable Bengali plain-text summary of [snapshot] for Clipboard and Share intents. */
    fun formatPlainTextReport(snapshot: BontokSheetSnapshot): String {
        val meta = snapshot.metadata
        val title = meta.title.ifBlank { BontokConstants.DEFAULT_BONTOK_METADATA.title }
        val visibleCols = snapshot.columns
            .filter { it.visible && it.key != "sl" }
            .ifEmpty { BontokConstants.DEFAULT_BONTOK_COLUMNS.filter { it.key != "sl" } }

        val lines = mutableListOf(
            HEAVY_DIVIDER,
            "📋 $title",
            "মৌজা ম্যাপ প্রো | বণ্টক ও চিঠা বিবরণী",
            HEAVY_DIVIDER,
            "মৌজা: ${meta.mouza.ifBlank { "..." }} | জে.এল নং: ${meta.jlNo.ifBlank { "..." }}",
            "থানা: ${meta.thana.ifBlank { "..." }} | জেলা: ${meta.district.ifBlank { "..." }}",
            "মালিক / শরিক: ${meta.ownerName.ifBlank { "..." }}",
        )

        if (meta.tofshil.isNotBlank() || meta.surveyDate.isNotBlank()) {
            val tofshilPart = if (meta.tofshil.isNotBlank()) "তফসিল: ${meta.tofshil}" else null
            val datePart = if (meta.surveyDate.isNotBlank()) "তারিখ: ${meta.surveyDate}" else null
            lines += listOfNotNull(tofshilPart, datePart).joinToString(" | ")
        }
        if (meta.surveyorName.isNotBlank() || meta.surveyorPhone.isNotBlank()) {
            val surveyor = meta.surveyorName.ifBlank { "সার্ভেয়ার" }
            val phone = if (meta.surveyorPhone.isNotBlank()) " (${meta.surveyorPhone})" else ""
            lines += "সার্ভেয়ার / আমিন: $surveyor$phone"
        }

        lines += LIGHT_DIVIDER
        lines += "দাগের বিবরণ (${BontokAreaCalculator.formatBengaliDigits(snapshot.rows.size)}টি সারি):"
        lines += LIGHT_DIVIDER

        if (snapshot.rows.isEmpty()) {
            lines += "কোনো দাগের তথ্য যোগ করা হয়নি।"
        } else {
            snapshot.rows.forEachIndexed { index, row ->
                val serial = BontokAreaCalculator.formatBengaliDigits(index + 1)
                val cells = visibleCols.mapNotNull { col ->
                    val raw = row.values[col.key]?.trim().orEmpty()
                    if (raw.isEmpty()) return@mapNotNull null
                    val singleLine = raw.replace('\n', ',').replace(Regex(",+"), ", ")
                    "${col.label}: $singleLine"
                }
                lines += if (cells.isEmpty()) {
                    "$serial. (খালি সারি)"
                } else {
                    "$serial. ${cells.joinToString(" | ")}"
                }
            }
        }

        val totalArea = BontokAreaCalculator.calculateColumnTotal(snapshot.rows, "totalArea")
        val shareArea = BontokAreaCalculator.calculateColumnTotal(snapshot.rows, "shareArea")
        val totalAreaLabel = BontokAreaCalculator.formatShotok(totalArea).ifEmpty { "০ শতক" }
        val shareAreaLabel = BontokAreaCalculator.formatShotok(shareArea).ifEmpty { "০ শতক" }

        lines += LIGHT_DIVIDER
        lines += "মোট দাগ: ${BontokAreaCalculator.formatBengaliDigits(snapshot.rows.size)}টি"
        lines += "মোট পরিমাণ: $totalAreaLabel"
        lines += "মোট অংশ: $shareAreaLabel"
        lines += HEAVY_DIVIDER
        lines += "মৌজা ম্যাপ প্রো ডিজিটাল বণ্টক ও চিঠা সিস্টেম"

        return lines.joinToString("\n")
    }

    /**
     * Generates a self-contained A4 portrait HTML/CSS document matching web `BontokPrintPage`
     * with normalized column widths, total row, blank row padding, explicit page breaks,
     * and signature/seal footer.
     */
    fun buildPrintableHtml(snapshot: BontokSheetSnapshot): String {
        val visibleCols = snapshot.columns
            .filter { it.visible }
            .ifEmpty { BontokConstants.DEFAULT_BONTOK_COLUMNS }
        val colWidths = BontokAreaCalculator.computeColumnWidths(visibleCols)
        val densityCss = resolveDensityStyle(snapshot.printOptions.density, snapshot.rows.size)
        val pages = buildPages(snapshot.rows, snapshot.printOptions)

        val totalArea = BontokAreaCalculator.calculateColumnTotal(snapshot.rows, "totalArea")
        val shareArea = BontokAreaCalculator.calculateColumnTotal(snapshot.rows, "shareArea")
        val displayTotalArea = BontokAreaCalculator.formatShotok(totalArea).ifEmpty { "০ শতক" }
        val displayShareArea = BontokAreaCalculator.formatShotok(shareArea).ifEmpty { "০ শতক" }

        val title = escapeHtml(
            snapshot.metadata.title.ifBlank { BontokConstants.DEFAULT_BONTOK_METADATA.title },
        )

        val sb = StringBuilder(8192)
        sb.append(
            """
            <!DOCTYPE html>
            <html lang="bn">
            <head>
              <meta charset="UTF-8" />
              <meta name="viewport" content="width=device-width, initial-scale=1.0" />
              <title>$title</title>
              <style>
                @page {
                  size: A4 portrait;
                  margin: 10mm;
                }
                * {
                  box-sizing: border-box;
                  -webkit-print-color-adjust: exact;
                  print-color-adjust: exact;
                }
                html, body {
                  margin: 0;
                  padding: 0;
                  background: #FFFFFF;
                  color: #0A1016;
                  font-family: "Noto Sans Bengali", "SolaimanLipi", "Kalpurush", sans-serif;
                }
                .bontok-page {
                  width: 100%;
                  padding: 12px;
                  background: #FFFFFF;
                  border: 2px solid #212A33;
                  page-break-after: always;
                  break-after: page;
                }
                .bontok-page:last-child {
                  page-break-after: auto;
                  break-after: auto;
                }
                .header-top {
                  display: flex;
                  justify-content: space-between;
                  align-items: flex-start;
                  gap: 12px;
                  border-bottom: 2px solid #212A33;
                  padding-bottom: 8px;
                  margin-bottom: 8px;
                }
                .brand-kicker {
                  margin: 0;
                  font-size: 10px;
                  font-weight: 700;
                  letter-spacing: 0.04em;
                  color: #006035;
                }
                .sheet-title {
                  margin: 2px 0 0 0;
                  font-size: 16px;
                  font-weight: 700;
                  color: #0A1016;
                }
                .summary-box {
                  flex-shrink: 0;
                  border: 1px solid #B2B8BF;
                  background: #F8F7F4;
                  border-radius: 4px;
                  padding: 4px 10px;
                  text-align: right;
                  font-size: 11px;
                }
                .summary-box strong {
                  display: block;
                  color: #0A1016;
                }
                .summary-box span {
                  color: #4F565E;
                }
                .meta-grid {
                  width: 100%;
                  border-collapse: collapse;
                  background: #F8F7F4;
                  margin-bottom: 10px;
                  font-size: 11px;
                }
                .meta-grid td {
                  border: 1px solid #B2B8BF;
                  padding: 4px 8px;
                  vertical-align: middle;
                }
                .meta-label {
                  color: #4F565E;
                }
                .meta-value {
                  font-weight: 600;
                  color: #0A1016;
                }
                .data-table {
                  width: 100%;
                  table-layout: fixed;
                  border-collapse: collapse;
                  border: 1.5px solid #212A33;
                  font-size: ${densityCss.fontSizePx}px;
                  line-height: ${densityCss.lineHeight};
                }
                .data-table th {
                  background: #F8F7F4;
                  color: #0A1016;
                  font-weight: 700;
                  text-align: center;
                  border: 1px solid #212A33;
                  padding: ${densityCss.padY}px ${densityCss.padX}px;
                  word-wrap: break-word;
                }
                .data-table td {
                  border: 1px solid #B2B8BF;
                  padding: ${densityCss.padY}px ${densityCss.padX}px;
                  vertical-align: top;
                  word-wrap: break-word;
                  overflow-wrap: break-word;
                }
                .cell-sl {
                  text-align: center;
                  color: #4F565E;
                  font-weight: 600;
                  white-space: nowrap;
                  padding-left: 2px !important;
                  padding-right: 2px !important;
                }
                .cell-num {
                  text-align: right;
                  font-weight: 600;
                  color: #0A1016;
                }
                .cell-text {
                  text-align: left;
                  color: #0A1016;
                }
                .total-row td {
                  background: #F8F7F4;
                  border: 1px solid #212A33;
                  font-weight: 700;
                  padding: ${densityCss.padY}px ${densityCss.padX}px;
                }
                .total-label {
                  text-align: right;
                  color: #0A1016;
                }
                .total-value {
                  text-align: right;
                  color: #006035;
                }
                .sheet-footer {
                  margin-top: 10px;
                  border-top: 1px solid #B2B8BF;
                  padding-top: 8px;
                }
                .signatures {
                  display: flex;
                  justify-content: space-between;
                  align-items: flex-end;
                  gap: 16px;
                  padding-top: 18px;
                  margin-bottom: 10px;
                  font-size: 11px;
                }
                .sign-block {
                  width: 32%;
                  text-align: center;
                }
                .sign-line {
                  border-top: 1px dashed #212A33;
                  padding-top: 4px;
                }
                .sign-title {
                  font-weight: 700;
                  color: #0A1016;
                  margin: 0;
                }
                .sign-sub {
                  color: #4F565E;
                  margin: 2px 0 0 0;
                }
                .seal-box {
                  width: 105px;
                  height: 54px;
                  border: 1px dashed #006035;
                  border-radius: 4px;
                  display: flex;
                  align-items: center;
                  justify-content: center;
                  color: #4F565E;
                  font-size: 11px;
                  margin: 0 auto;
                }
                .footer-meta {
                  display: flex;
                  justify-content: space-between;
                  font-size: 10px;
                  color: #4F565E;
                }
              </style>
            </head>
            <body>
            """.trimIndent(),
        )

        for (page in pages) {
            appendPageHtml(
                sb = sb,
                page = page,
                metadata = snapshot.metadata,
                visibleCols = visibleCols,
                colWidths = colWidths,
                printOptions = snapshot.printOptions,
                totalRowsCount = snapshot.rows.size,
                displayTotalArea = displayTotalArea,
                displayShareArea = displayShareArea,
            )
        }

        sb.append("\n</body>\n</html>")
        return sb.toString()
    }

    private fun appendPageHtml(
        sb: StringBuilder,
        page: HtmlPageSlice,
        metadata: BontokMetadata,
        visibleCols: List<BontokColumn>,
        colWidths: List<Double>,
        printOptions: BontokPrintOptions,
        totalRowsCount: Int,
        displayTotalArea: String,
        displayShareArea: String,
    ) {
        val title = escapeHtml(metadata.title.ifBlank { BontokConstants.DEFAULT_BONTOK_METADATA.title })
        val totalRowsBn = BontokAreaCalculator.formatBengaliDigits(totalRowsCount)
        val pageNoBn = BontokAreaCalculator.formatBengaliDigits(page.pageIndex + 1)
        val totalPagesBn = BontokAreaCalculator.formatBengaliDigits(page.totalPages)
        val headerSub = if (page.totalPages > 1) {
            "পৃষ্ঠা $pageNoBn / $totalPagesBn"
        } else {
            escapeHtml(metadata.surveyDate.ifBlank { "A4 চিঠা শিট" })
        }

        sb.append("<section class=\"bontok-page\">")
        sb.append("<header>")
        sb.append("<div class=\"header-top\">")
        sb.append("<div>")
        sb.append("<p class=\"brand-kicker\">মৌজা ম্যাপ প্রো | বণ্টক ও চিঠা বিবরণী</p>")
        sb.append("<h1 class=\"sheet-title\">$title</h1>")
        sb.append("</div>")
        sb.append("<div class=\"summary-box\">")
        sb.append("<strong>মোট দাগ: ${totalRowsBn}টি</strong>")
        sb.append("<span>$headerSub</span>")
        sb.append("</div>")
        sb.append("</div>")

        sb.append("<table class=\"meta-grid\">")
        sb.append("<tr>")
        sb.append("<td style=\"width:25%\"><span class=\"meta-label\">মৌজা: </span><span class=\"meta-value\">${escapeHtml(metadata.mouza.ifBlank { "..." })}</span></td>")
        sb.append("<td style=\"width:25%\"><span class=\"meta-label\">জে.এল নং: </span><span class=\"meta-value\">${escapeHtml(metadata.jlNo.ifBlank { "..." })}</span></td>")
        sb.append("<td style=\"width:25%\"><span class=\"meta-label\">থানা: </span><span class=\"meta-value\">${escapeHtml(metadata.thana.ifBlank { "..." })}</span></td>")
        sb.append("<td style=\"width:25%\"><span class=\"meta-label\">জেলা: </span><span class=\"meta-value\">${escapeHtml(metadata.district.ifBlank { "..." })}</span></td>")
        sb.append("</tr>")
        sb.append("<tr>")
        sb.append("<td colspan=\"2\"><span class=\"meta-label\">মালিক / শরিক: </span><span class=\"meta-value\">${escapeHtml(metadata.ownerName.ifBlank { "..." })}</span></td>")
        sb.append("<td><span class=\"meta-label\">তফসিল: </span><span class=\"meta-value\">${escapeHtml(metadata.tofshil.ifBlank { "..." })}</span></td>")
        sb.append("<td><span class=\"meta-label\">তারিখ: </span><span class=\"meta-value\">${escapeHtml(metadata.surveyDate.ifBlank { "..." })}</span></td>")
        sb.append("</tr>")
        sb.append("</table>")
        sb.append("</header>")

        sb.append("<table class=\"data-table\">")
        sb.append("<thead><tr>")
        visibleCols.forEachIndexed { idx, col ->
            val width = colWidths.getOrElse(idx) { 10.0 }
            val extraClass = if (col.key == "sl") " class=\"cell-sl\"" else ""
            sb.append("<th style=\"width:$width%;\"$extraClass>${escapeHtml(col.label)}</th>")
        }
        sb.append("</tr></thead>")

        sb.append("<tbody>")
        page.rows.forEachIndexed { idx, row ->
            val serialBn = BontokAreaCalculator.formatBengaliDigits(page.startSerial + idx)
            sb.append("<tr>")
            for (col in visibleCols) {
                when (col.key) {
                    "sl" -> sb.append("<td class=\"cell-sl\">$serialBn</td>")
                    "totalArea", "shareArea" -> {
                        val cellHtml = formatCellHtml(row.values[col.key])
                        sb.append("<td class=\"cell-num\">$cellHtml</td>")
                    }
                    else -> {
                        val cellHtml = formatCellHtml(row.values[col.key])
                        sb.append("<td class=\"cell-text\">$cellHtml</td>")
                    }
                }
            }
            sb.append("</tr>")
        }

        for (blankIdx in 0 until page.blankRowCount) {
            val serialBn = BontokAreaCalculator.formatBengaliDigits(
                page.startSerial + page.rows.size + blankIdx,
            )
            sb.append("<tr>")
            for (col in visibleCols) {
                if (col.key == "sl") {
                    sb.append("<td class=\"cell-sl\">$serialBn</td>")
                } else {
                    sb.append("<td>&nbsp;</td>")
                }
            }
            sb.append("</tr>")
        }
        sb.append("</tbody>")

        val showTotalRow = page.isLastPage &&
            printOptions.showTotalRow &&
            visibleCols.any { it.key == "totalArea" || it.key == "shareArea" }
        if (showTotalRow) {
            val firstAreaIdx = visibleCols.indexOfFirst {
                it.key == "totalArea" || it.key == "shareArea"
            }
            sb.append("<tfoot><tr class=\"total-row\">")
            if (firstAreaIdx > 0) {
                sb.append("<td colspan=\"$firstAreaIdx\" class=\"total-label\">মোট শতক / সর্বমোট:</td>")
            }
            for (col in visibleCols.drop(firstAreaIdx.coerceAtLeast(0))) {
                when (col.key) {
                    "totalArea" -> sb.append("<td class=\"total-value\">${escapeHtml(displayTotalArea)}</td>")
                    "shareArea" -> sb.append("<td class=\"total-value\">${escapeHtml(displayShareArea)}</td>")
                    else -> sb.append("<td>&nbsp;</td>")
                }
            }
            sb.append("</tr></tfoot>")
        }
        sb.append("</table>")

        val showSignatures = page.isLastPage &&
            (printOptions.showClientSign || printOptions.showSealBox || printOptions.showSurveyorSign)
        sb.append("<footer class=\"sheet-footer\">")
        if (showSignatures) {
            sb.append("<div class=\"signatures\">")
            if (printOptions.showClientSign) {
                sb.append("<div class=\"sign-block\">")
                sb.append("<div class=\"sign-line\">")
                sb.append("<p class=\"sign-title\">শরিক / মালিকের স্বাক্ষর</p>")
                if (metadata.ownerName.isNotBlank()) {
                    sb.append("<p class=\"sign-sub\">${escapeHtml(metadata.ownerName)}</p>")
                }
                sb.append("</div></div>")
            }
            if (printOptions.showSealBox) {
                sb.append("<div class=\"sign-block\"><div class=\"seal-box\">সিলমোহর</div></div>")
            }
            if (printOptions.showSurveyorSign) {
                val surveyorTitle = metadata.surveyorName.ifBlank { "সার্ভেয়ার / আমিনের স্বাক্ষর" }
                sb.append("<div class=\"sign-block\">")
                sb.append("<div class=\"sign-line\">")
                sb.append("<p class=\"sign-title\">${escapeHtml(surveyorTitle)}</p>")
                if (metadata.surveyorPhone.isNotBlank()) {
                    sb.append("<p class=\"sign-sub\">মোবাইল: ${escapeHtml(metadata.surveyorPhone)}</p>")
                }
                sb.append("</div></div>")
            }
            sb.append("</div>")
        }
        sb.append("<div class=\"footer-meta\">")
        sb.append("<span>মৌজা ম্যাপ প্রো ডিজিটাল বণ্টক ও চিঠা সিস্টেম</span>")
        sb.append("<span>পৃষ্ঠা $pageNoBn / $totalPagesBn</span>")
        sb.append("</div>")
        sb.append("</footer>")
        sb.append("</section>")
    }

    private fun buildPages(
        rows: List<BontokRow>,
        printOptions: BontokPrintOptions,
    ): List<HtmlPageSlice> {
        val minRows = printOptions.minRowsCount.coerceIn(
            BontokConstants.MIN_ROWS_LIMIT,
            BontokConstants.MAX_ROWS_LIMIT,
        )
        val explicitBreak = printOptions.pageBreakAfterRow?.coerceIn(
            BontokConstants.MIN_ROWS_LIMIT,
            BontokConstants.MAX_ROWS_LIMIT,
        )

        val chunks: List<List<BontokRow>> = when {
            rows.isEmpty() -> listOf(emptyList())
            explicitBreak != null -> rows.chunked(explicitBreak)
            else -> listOf(rows)
        }

        val totalPages = chunks.size
        var runningSerial = 1

        return chunks.mapIndexed { pageIndex, pageRows ->
            val startSerial = runningSerial
            runningSerial += pageRows.size
            val isLastPage = pageIndex == totalPages - 1
            val blankCount = if (isLastPage && printOptions.fillBlankRows) {
                val targetRows = if (explicitBreak != null) {
                    if (totalPages == 1) minOf(explicitBreak, minRows) else explicitBreak
                } else {
                    minRows
                }
                (targetRows - pageRows.size).coerceAtLeast(0)
            } else {
                0
            }

            HtmlPageSlice(
                pageIndex = pageIndex,
                totalPages = totalPages,
                rows = pageRows,
                startSerial = startSerial,
                blankRowCount = blankCount,
                isLastPage = isLastPage,
            )
        }
    }

    private fun resolveDensityStyle(
        density: BontokDensity,
        rowCount: Int,
    ): DensityCssStyle {
        val concrete = when (density) {
            BontokDensity.AUTO -> when {
                rowCount > 22 -> BontokDensity.COMPACT
                rowCount > 14 -> BontokDensity.STANDARD
                else -> BontokDensity.RELAXED
            }
            else -> density
        }
        return when (concrete) {
            BontokDensity.COMPACT -> DensityCssStyle(fontSizePx = 11.0, lineHeight = 1.25, padY = 3.0, padX = 5.0)
            BontokDensity.STANDARD -> DensityCssStyle(fontSizePx = 12.0, lineHeight = 1.35, padY = 4.0, padX = 6.0)
            BontokDensity.RELAXED,
            BontokDensity.SPACIOUS,
            BontokDensity.AUTO -> DensityCssStyle(fontSizePx = 13.5, lineHeight = 1.4, padY = 6.0, padX = 8.0)
        }
    }

    private fun formatCellHtml(raw: String?): String {
        if (raw.isNullOrEmpty()) return "&nbsp;"
        return escapeHtml(raw).replace("\n", "<br/>")
    }

    private fun escapeHtml(raw: String): String {
        if (raw.isEmpty()) return raw
        val sb = StringBuilder(raw.length)
        for (ch in raw) {
            when (ch) {
                '&' -> sb.append("&amp;")
                '<' -> sb.append("&lt;")
                '>' -> sb.append("&gt;")
                '"' -> sb.append("&quot;")
                '\'' -> sb.append("&#39;")
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }
}
