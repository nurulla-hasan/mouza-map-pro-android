package com.mouzamappro.feature.tool.bontok.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BontokPaginationTest {

    private val visibleCols = BontokConstants.DEFAULT_BONTOK_COLUMNS.filter { it.visible }

    private fun buildRows(count: Int): List<BontokRow> = List(count) { idx ->
        val num = idx + 1
        BontokRow(
            id = "row_$num",
            values = mapOf(
                "saKhatian" to "$num",
                "rsKhatian" to "৩১৬",
                "mutationKhatian" to "৫৫",
                "formerDag" to "৫৯",
                "newDag" to "২৯",
                "landClass" to "ডাঙ্গা",
                "totalArea" to "১১২ শতক",
                "shareArea" to "১১২ শতক",
            ),
        )
    }

    @Test
    fun `splits large sheet into multiple A4 pages with contiguous serials`() {
        val rows = buildRows(45)
        val layout = BontokPagination.computeLayout(
            rows = rows,
            printOptions = BontokPrintOptions(density = BontokDensity.STANDARD, fillBlankRows = true),
            visibleCols = visibleCols,
        )

        assertTrue("Expected at least 2 pages for 45 rows", layout.pages.size >= 2)
        assertEquals(45, layout.pages.sumOf { it.rows.size })

        var expectedSerial = 1
        layout.pages.forEachIndexed { idx, slice ->
            assertEquals(idx, slice.pageIndex)
            assertEquals(layout.pages.size, slice.totalPages)
            assertEquals(expectedSerial, slice.startSerial)
            expectedSerial += slice.rows.size
            if (idx < layout.pages.lastIndex) {
                assertFalse(slice.isLastPage)
                assertEquals(0, slice.blankRowCount)
            } else {
                assertTrue(slice.isLastPage)
            }
        }
    }

    @Test
    fun `auto scales font between 9px and 14px for explicit 10 lines per page`() {
        val rows = buildRows(12)
        val layout = BontokPagination.computeLayout(
            rows = rows,
            printOptions = BontokPrintOptions(
                density = BontokDensity.AUTO,
                pageBreakAfterRow = 10,
                fillBlankRows = true,
            ),
            visibleCols = visibleCols,
        )

        assertTrue(layout.densityConfig.isAutoScaled)
        assertFalse(layout.densityConfig.reachedMinScale)
        assertTrue(layout.densityConfig.fontSizePx in 9.0..14.0)
        assertEquals(2, layout.pages.size)
        assertEquals(10, layout.pages[0].rows.size)
        assertEquals(2, layout.pages[1].rows.size)
    }

    @Test
    fun `hits minimum 9px font floor and spills excess rows when 60 lines requested`() {
        val rows = buildRows(65)
        val layout = BontokPagination.computeLayout(
            rows = rows,
            printOptions = BontokPrintOptions(
                density = BontokDensity.AUTO,
                pageBreakAfterRow = 60,
                fillBlankRows = true,
            ),
            visibleCols = visibleCols,
        )

        assertTrue(layout.densityConfig.isAutoScaled)
        assertTrue(layout.densityConfig.reachedMinScale)
        assertEquals(9.0, layout.densityConfig.fontSizePx, 0.001)
        assertTrue(layout.pages.size >= 2)
        assertTrue(layout.pages.first().rows.size < 60)
    }
}
