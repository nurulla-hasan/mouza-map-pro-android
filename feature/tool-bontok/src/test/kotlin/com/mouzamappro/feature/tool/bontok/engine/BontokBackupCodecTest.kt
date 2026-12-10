package com.mouzamappro.feature.tool.bontok.engine

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class BontokBackupCodecTest {

    @Test
    fun `encodes v2 backup JSON and round-trips cleanly`() {
        val snapshot = BontokSheetSnapshot(
            metadata = BontokConstants.SAMPLE_BONTOK_METADATA,
            columns = BontokConstants.DEFAULT_BONTOK_COLUMNS,
            rows = BontokConstants.SAMPLE_BONTOK_ROWS,
            printOptions = BontokConstants.DEFAULT_BONTOK_PRINT_OPTIONS.copy(
                density = BontokDensity.AUTO,
                showSealBox = true,
                pageBreakAfterRow = 15,
            ),
            isRestored = false,
        )

        val encoded = BontokBackupCodec.encodeBackupJson(
            snapshot = snapshot,
            exportedAtIso = "2026-12-09T06:00:00Z",
        )

        assertThat(encoded).contains("\"version\": 2")
        assertThat(encoded).contains("\"appName\": \"Mouza Map Pro - Bontok Sheet\"")
        assertThat(encoded).contains("\"exportedAt\": \"2026-12-09T06:00:00Z\"")

        val decoded = BontokBackupCodec.decodeBackupJson(
            rawJson = encoded,
            fallbackDate = "৯ ডিসেম্বর ২০২৬",
            forceRestored = true,
        ).getOrThrow()

        assertThat(decoded.metadata).isEqualTo(snapshot.metadata)
        assertThat(decoded.columns).isEqualTo(snapshot.columns)
        assertThat(decoded.rows).isEqualTo(snapshot.rows)
        assertThat(decoded.printOptions).isEqualTo(snapshot.printOptions)
        assertThat(decoded.isRestored).isTrue()
    }

    @Test
    fun `normalizes v1, state-wrapped, numeric cells, and clamped print options`() {
        val legacyWrappedJson = """
            {
              "state": {
                "metadata": {
                  "mouza": "দাড়াইল",
                  "surveyDate": "  ",
                  "unexpected": 123
                },
                "rows": [
                  {
                    "values": {
                      "newDag": 101,
                      "totalArea": 61.5,
                      "badNested": { "x": 1 },
                      "boolField": true
                    }
                  },
                  "invalid-row",
                  {
                    "id": "custom-id",
                    "values": { "landClass": "নাল" }
                  }
                ],
                "printOptions": {
                  "density": "unknown-density",
                  "minRowsCount": 999,
                  "pageBreakAfterRow": 0
                }
              }
            }
        """.trimIndent()

        val decoded = BontokBackupCodec.decodeBackupJson(
            rawJson = legacyWrappedJson,
            fallbackDate = "৯ ডিসেম্বর ২০২৬",
        ).getOrThrow()

        assertThat(decoded.metadata.mouza).isEqualTo("দাড়াইল")
        assertThat(decoded.metadata.surveyDate).isEqualTo("৯ ডিসেম্বর ২০২৬")
        assertThat(decoded.columns).isEqualTo(BontokConstants.DEFAULT_BONTOK_COLUMNS)
        assertThat(decoded.rows).hasSize(2)
        assertThat(decoded.rows[0].id).isEqualTo("row-1")
        assertThat(decoded.rows[0].values["newDag"]).isEqualTo("101")
        assertThat(decoded.rows[0].values["totalArea"]).isEqualTo("61.5")
        assertThat(decoded.rows[0].values).doesNotContainKey("badNested")
        assertThat(decoded.rows[0].values).doesNotContainKey("boolField")
        assertThat(decoded.rows[1].id).isEqualTo("custom-id")
        assertThat(decoded.printOptions.density).isEqualTo(BontokDensity.STANDARD)
        assertThat(decoded.printOptions.minRowsCount).isEqualTo(60)
        assertThat(decoded.printOptions.pageBreakAfterRow).isNull()
        assertThat(decoded.isRestored).isFalse()
    }

    @Test
    fun `clamps minimum rows and pageBreakAfterRow lower and upper bounds`() {
        val json = """
            {
              "rows": [],
              "printOptions": {
                "density": "compact",
                "minRowsCount": -5,
                "pageBreakAfterRow": 120
              }
            }
        """.trimIndent()

        val decoded = BontokBackupCodec.decodeBackupJson(json, fallbackDate = "আজ").getOrThrow()
        assertThat(decoded.printOptions.density).isEqualTo(BontokDensity.COMPACT)
        assertThat(decoded.printOptions.minRowsCount).isEqualTo(1)
        assertThat(decoded.printOptions.pageBreakAfterRow).isEqualTo(60)
    }

    @Test
    fun `rejects oversized, malformed, non-object, and unrecognized backup payloads`() {
        val overTwoMb = "a".repeat(BontokConstants.MAX_BACKUP_BYTES + 1)
        val oversizeResult = BontokBackupCodec.decodeBackupJson(overTwoMb)
        assertThat(oversizeResult.isFailure).isTrue()
        assertThat(oversizeResult.exceptionOrNull()?.message)
            .isEqualTo("ব্যাকআপ ফাইলের আকার ২ মেগাবাইটের বেশি হতে পারবে না।")

        val invalidJsonResult = BontokBackupCodec.decodeBackupJson("{not valid json")
        assertThat(invalidJsonResult.isFailure).isTrue()
        assertThat(invalidJsonResult.exceptionOrNull()?.message).contains("ফাইলের তথ্য পড়া যায়নি")

        val arrayJsonResult = BontokBackupCodec.decodeBackupJson("[]")
        assertThat(arrayJsonResult.isFailure).isTrue()
        assertThat(arrayJsonResult.exceptionOrNull()?.message)
            .isEqualTo("ফাইলের কাঠামো সঠিক JSON অবজেক্ট নয়")

        val unrecognizedResult = BontokBackupCodec.decodeBackupJson("""{"foo":"bar"}""")
        assertThat(unrecognizedResult.isFailure).isTrue()
        assertThat(unrecognizedResult.exceptionOrNull()?.message)
            .isEqualTo("ফাইলে বৈধ বণ্টক শিটের কোনো তথ্য পাওয়া যায়নি")
    }

    @Test
    fun `builds sanitized Bontok export filenames with restore marker and fallback`() {
        val fileName = BontokBackupCodec.buildBontokFileName(
            metadata = BontokConstants.SAMPLE_BONTOK_METADATA,
            isRestored = false,
            dateStr = "2026-12-09",
        )
        assertThat(fileName).isEqualTo("জামান_দাড়াইল_১৭৪_2026-12-09")

        val restoredUnsafe = BontokBackupCodec.buildBontokFileName(
            metadata = BontokMetadata(
                ownerName = "  আব্দুল: করিম/মিয়া  ",
                mouza = "দাড়াইল?",
                jlNo = "",
            ),
            isRestored = true,
            dateStr = "2026-12-09",
        )
        assertThat(restoredUnsafe).isEqualTo("আব্দুল_করিমমিয়া_দাড়াইল_restore_2026-12-09")

        val blankFallback = BontokBackupCodec.buildBontokFileName(
            metadata = BontokConstants.DEFAULT_BONTOK_METADATA,
            isRestored = false,
            dateStr = "2026-12-09",
        )
        assertThat(blankFallback).isEqualTo("চিঠা_বণ্টক_2026-12-09")
    }
}
