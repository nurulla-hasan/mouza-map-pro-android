package com.mouzamappro.core.database

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

class MmpDatabaseSchemaAndConvertersTest {

    private val converters = MmpTypeConverters()

    @Test
    fun `SyncStatus round-trips all enum values and falls back safely`() {
        SyncStatus.entries.forEach { status ->
            val encoded = converters.fromSyncStatus(status)
            assertThat(converters.toSyncStatus(encoded)).isEqualTo(status)
        }
        assertThat(converters.toSyncStatus("UNKNOWN_STATUS")).isEqualTo(SyncStatus.SYNCED)
    }

    @Test
    fun `PendingMutationStatus round-trips all enum values and falls back safely`() {
        PendingMutationStatus.entries.forEach { status ->
            val encoded = converters.fromPendingMutationStatus(status)
            assertThat(converters.toPendingMutationStatus(encoded)).isEqualTo(status)
        }
        assertThat(converters.toPendingMutationStatus("UNKNOWN_STATUS"))
            .isEqualTo(PendingMutationStatus.PENDING)
    }

    @Test
    fun `exported Room v1 schema JSON exists with all nine tables`() {
        val candidates = listOf(
            File("schemas/com.mouzamappro.core.database.MmpDatabase/1.json"),
            File("core/database/schemas/com.mouzamappro.core.database.MmpDatabase/1.json"),
        )
        val schemaFile = candidates.firstOrNull { it.isFile }
        assertThat(schemaFile).isNotNull()

        val jsonText = schemaFile!!.readText()
        val expectedTables = listOf(
            "calculations",
            "plots",
            "pending_mutations",
            "local_tool_drafts",
            "cached_surveyors",
            "cached_districts",
            "cached_services",
            "cached_plans",
            "cached_broadcasts",
        )
        expectedTables.forEach { tableName ->
            assertThat(jsonText).contains("\"tableName\": \"$tableName\"")
        }
    }
}
