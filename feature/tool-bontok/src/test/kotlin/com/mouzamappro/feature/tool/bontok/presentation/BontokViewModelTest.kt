package com.mouzamappro.feature.tool.bontok.presentation

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.mouzamappro.feature.tool.bontok.data.BontokStorage
import com.mouzamappro.feature.tool.bontok.engine.BontokConstants
import com.mouzamappro.feature.tool.bontok.engine.BontokDensity
import com.mouzamappro.feature.tool.bontok.engine.BontokMetadata
import com.mouzamappro.feature.tool.bontok.engine.BontokRow
import com.mouzamappro.feature.tool.bontok.engine.BontokSheetSnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BontokViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeStorage: FakeBontokStorage

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeStorage = FakeBontokStorage()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialHydration_populatesTodayBengaliDateWhenStorageEmpty() = runTest(testDispatcher) {
        val vm = BontokViewModel(fakeStorage)
        advanceUntilIdle()

        val state = vm.uiState.value
        assertThat(state.isLoaded).isTrue()
        assertThat(state.rows).isEmpty()
        assertThat(state.columns).isEqualTo(BontokConstants.DEFAULT_BONTOK_COLUMNS)
        assertThat(state.metadata.surveyDate).isNotEmpty()
        assertThat(state.totalAreaShotok).isEqualTo(0.0)
        assertThat(state.totalAreaLabelBn).isEqualTo("০ শতক")
    }

    @Test
    fun initialHydration_restoresSavedSnapshotAndComputesTotals() = runTest(testDispatcher) {
        fakeStorage.storedSnapshot = BontokSheetSnapshot(
            metadata = BontokConstants.SAMPLE_BONTOK_METADATA,
            columns = BontokConstants.DEFAULT_BONTOK_COLUMNS,
            rows = BontokConstants.SAMPLE_BONTOK_ROWS,
            printOptions = BontokConstants.DEFAULT_BONTOK_PRINT_OPTIONS.copy(minRowsCount = 15),
            isRestored = true,
        )

        val vm = BontokViewModel(fakeStorage)
        advanceUntilIdle()

        val state = vm.uiState.value
        assertThat(state.isLoaded).isTrue()
        assertThat(state.isRestored).isTrue()
        assertThat(state.metadata.mouza).isEqualTo("দাড়াইল")
        assertThat(state.rows).hasSize(6)
        assertThat(state.totalAreaShotok).isWithin(0.001).of(273.0)
        assertThat(state.totalShareShotok).isWithin(0.001).of(210.5)
        assertThat(state.totalAreaLabelBn).isEqualTo("২৭৩ শতক")
        assertThat(state.totalShareLabelBn).isEqualTo("২১০.৫ শতক")
    }

    @Test
    fun autoSave_debounces300msAndFlushPersistenceSavesImmediately() = runTest(testDispatcher) {
        val vm = BontokViewModel(fakeStorage)
        advanceUntilIdle()
        assertThat(fakeStorage.saveCount).isEqualTo(0)

        vm.onMetadataChange(vm.uiState.value.metadata.copy(mouza = "রামনগর"))
        runCurrent()
        assertThat(fakeStorage.saveCount).isEqualTo(0)

        advanceTimeBy(BontokViewModel.AUTO_SAVE_DEBOUNCE_MS - 1)
        runCurrent()
        assertThat(fakeStorage.saveCount).isEqualTo(0)

        advanceTimeBy(1)
        runCurrent()
        assertThat(fakeStorage.saveCount).isEqualTo(1)
        assertThat(fakeStorage.storedSnapshot?.metadata?.mouza).isEqualTo("রামনগর")

        vm.addRow(mapOf("newDag" to "৫৫", "totalArea" to "১০ শতক"))
        runCurrent()
        assertThat(fakeStorage.saveCount).isEqualTo(1)

        vm.flushPersistence()
        runCurrent()
        assertThat(fakeStorage.saveCount).isEqualTo(2)
        assertThat(fakeStorage.storedSnapshot?.rows).hasSize(1)
    }

    @Test
    fun rowOperations_addUpdateDuplicateMoveUpDownAndDeleteWorkCorrectly() = runTest(testDispatcher) {
        val vm = BontokViewModel(fakeStorage)
        advanceUntilIdle()

        val id1 = vm.addRow(mapOf("newDag" to "১০১", "totalArea" to "১ বিঘা", "shareArea" to "১৬.৫ শতক"))
        val id2 = vm.addRow(mapOf("newDag" to "১০২", "totalArea" to "১০ কাঠা", "shareArea" to "৫ শতক"))

        assertThat(vm.uiState.value.rows.map { it.id }).containsExactly(id1, id2).inOrder()
        assertThat(vm.uiState.value.totalAreaShotok).isWithin(0.001).of(49.5)
        assertThat(vm.uiState.value.totalShareShotok).isWithin(0.001).of(21.5)

        vm.updateRow(id2, mapOf("newDag" to "১০২-খ", "totalArea" to "২০ শতক", "shareArea" to "১০ শতক"))
        assertThat(vm.uiState.value.rows[1].values["newDag"]).isEqualTo("১০২-খ")
        assertThat(vm.uiState.value.totalAreaShotok).isWithin(0.001).of(53.0)

        // Move up/down and boundary guards
        vm.moveRowUp(id1) // no-op at top
        assertThat(vm.uiState.value.rows.map { it.id }).containsExactly(id1, id2).inOrder()
        vm.moveRowUp(id2)
        assertThat(vm.uiState.value.rows.map { it.id }).containsExactly(id2, id1).inOrder()
        vm.moveRowDown(id1) // no-op at bottom
        assertThat(vm.uiState.value.rows.map { it.id }).containsExactly(id2, id1).inOrder()
        vm.moveRowDown(id2)
        assertThat(vm.uiState.value.rows.map { it.id }).containsExactly(id1, id2).inOrder()

        // Duplicate inserts right after original with unique ID
        vm.duplicateRow(id1)
        val afterDup = vm.uiState.value.rows
        assertThat(afterDup).hasSize(3)
        assertThat(afterDup[0].id).isEqualTo(id1)
        assertThat(afterDup[1].id).isNotEqualTo(id1)
        assertThat(afterDup[1].values).isEqualTo(afterDup[0].values)
        assertThat(afterDup[2].id).isEqualTo(id2)

        vm.deleteRow(afterDup[1].id)
        assertThat(vm.uiState.value.rows.map { it.id }).containsExactly(id1, id2).inOrder()
    }

    @Test
    fun rowSheet_saveAndSaveNextAdvancesCleanly() = runTest(testDispatcher) {
        val vm = BontokViewModel(fakeStorage)
        advanceUntilIdle()

        vm.openNewRowSheet()
        val firstId = vm.uiState.value.editingRow?.id
        assertThat(firstId).isNotNull()
        assertThat(vm.uiState.value.isAddingNewRow).isTrue()

        vm.saveEditingRow(
            values = mapOf("newDag" to "১৪", "totalArea" to "২৫ শতক", "shareArea" to "১২.৫ শতক"),
            openNextAfterSave = true,
        )
        assertThat(vm.uiState.value.rows).hasSize(1)
        assertThat(vm.uiState.value.rows[0].id).isEqualTo(firstId)
        val secondId = vm.uiState.value.editingRow?.id
        assertThat(secondId).isNotNull()
        assertThat(secondId).isNotEqualTo(firstId)
        assertThat(vm.uiState.value.isAddingNewRow).isTrue()

        vm.saveEditingRow(
            values = mapOf("newDag" to "১৫", "totalArea" to "১৫ শতক", "shareArea" to "১৫ শতক"),
            openNextAfterSave = false,
        )
        assertThat(vm.uiState.value.rows).hasSize(2)
        assertThat(vm.uiState.value.editingRow).isNull()
        assertThat(vm.uiState.value.totalAreaShotok).isWithin(0.001).of(40.0)
    }

    @Test
    fun columnManagement_toggleAddRenameDeleteAndReset() = runTest(testDispatcher) {
        val vm = BontokViewModel(fakeStorage)
        advanceUntilIdle()

        vm.toggleColumnVisibility("dpKhatian")
        val dpCol = vm.uiState.value.columns.first { it.id == "dpKhatian" }
        assertThat(dpCol.visible).isFalse()

        vm.addCustomColumn("মন্তব্য")
        val customCol = vm.uiState.value.columns.last()
        assertThat(customCol.label).isEqualTo("মন্তব্য")
        assertThat(customCol.isCustom).isTrue()
        assertThat(customCol.visible).isTrue()

        vm.renameColumn(customCol.id, "বিশেষ নোট")
        assertThat(vm.uiState.value.columns.last().label).isEqualTo("বিশেষ নোট")

        // Built-in column cannot be deleted
        vm.deleteColumn("deedNo")
        assertThat(vm.uiState.value.columns.any { it.id == "deedNo" }).isTrue()

        // Custom column can be deleted
        vm.deleteColumn(customCol.id)
        assertThat(vm.uiState.value.columns.any { it.id == customCol.id }).isFalse()

        vm.resetColumns()
        assertThat(vm.uiState.value.columns).isEqualTo(BontokConstants.DEFAULT_BONTOK_COLUMNS)
    }

    @Test
    fun printOptions_clampsMinRowsAndPageBreak() = runTest(testDispatcher) {
        val vm = BontokViewModel(fakeStorage)
        advanceUntilIdle()

        vm.updatePrintOptions {
            it.copy(
                density = BontokDensity.COMPACT,
                showSealBox = true,
                minRowsCount = 999,
                pageBreakAfterRow = 0,
            )
        }
        val opts = vm.uiState.value.printOptions
        assertThat(opts.density).isEqualTo(BontokDensity.COMPACT)
        assertThat(opts.showSealBox).isTrue()
        assertThat(opts.minRowsCount).isEqualTo(60)
        assertThat(opts.pageBreakAfterRow).isEqualTo(1)
    }

    @Test
    fun loadSampleAndClearSheet_updateStateAndClearStorage() = runTest(testDispatcher) {
        val vm = BontokViewModel(fakeStorage)
        advanceUntilIdle()

        vm.loadSampleData()
        advanceUntilIdle()
        assertThat(vm.uiState.value.rows).hasSize(6)
        assertThat(vm.uiState.value.metadata.mouza).isEqualTo("দাড়াইল")
        assertThat(fakeStorage.storedSnapshot).isNotNull()

        vm.clearSheet()
        advanceUntilIdle()
        assertThat(vm.uiState.value.rows).isEmpty()
        assertThat(vm.uiState.value.metadata.mouza).isEmpty()
        assertThat(vm.uiState.value.metadata.surveyDate).isNotEmpty()
        assertThat(fakeStorage.clearCount).isEqualTo(1)
        assertThat(fakeStorage.storedSnapshot).isNull()
    }

    @Test
    fun backupExportAndImport_roundTripsAndEnforces2MbAndJsonValidation() = runTest(testDispatcher) {
        val vm = BontokViewModel(fakeStorage)
        advanceUntilIdle()

        vm.loadSampleData()
        val (fileName, json) = vm.exportBackupJson()
        assertThat(fileName).endsWith(".json")
        assertThat(fileName).contains("জামান_দাড়াইল_১৭৪")
        assertThat(json).contains("\"version\": 2")

        vm.clearSheet()
        advanceUntilIdle()
        assertThat(vm.uiState.value.rows).isEmpty()

        vm.effects.test {
            // Drain snackbars emitted by loadSampleData() and clearSheet()
            awaitItem()
            awaitItem()

            // Valid import
            vm.importBackupBytes(json.toByteArray(Charsets.UTF_8))
            advanceUntilIdle()
            val restoreSnack = awaitItem() as BontokEffect.ShowSnackbar
            assertThat(restoreSnack.isError).isFalse()
            assertThat(vm.uiState.value.isRestored).isTrue()
            assertThat(vm.uiState.value.rows).hasSize(6)

            // Oversize (> 2 MB) rejection
            val oversized = ByteArray(BontokConstants.MAX_BACKUP_BYTES + 1) { 'a'.code.toByte() }
            vm.importBackupBytes(oversized)
            advanceUntilIdle()
            val oversizeSnack = awaitItem() as BontokEffect.ShowSnackbar
            assertThat(oversizeSnack.isError).isTrue()
            assertThat(oversizeSnack.messageBn).contains("২ মেগাবাইট")

            // Invalid JSON rejection
            vm.importBackupBytes("{invalid".toByteArray(Charsets.UTF_8))
            advanceUntilIdle()
            val invalidSnack = awaitItem() as BontokEffect.ShowSnackbar
            assertThat(invalidSnack.isError).isTrue()

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun reportAndPrintActions_emitFormattedEffects() = runTest(testDispatcher) {
        val vm = BontokViewModel(fakeStorage)
        advanceUntilIdle()
        vm.loadSampleData()

        vm.effects.test {
            // Drain sample load snackbar
            awaitItem()

            vm.onCopyReport()
            val copyEffect = awaitItem() as BontokEffect.CopyReport
            assertThat(copyEffect.text).contains("দাড়াইল")
            assertThat(copyEffect.text).contains("২৭৩ শতক")

            vm.onShareReport()
            val shareEffect = awaitItem() as BontokEffect.ShareReport
            assertThat(shareEffect.text).contains("মৌজা ম্যাপ প্রো")

            vm.onPrintPdf()
            val printEffect = awaitItem() as BontokEffect.PrintDocument
            assertThat(printEffect.html).contains("<!DOCTYPE html>")
            assertThat(printEffect.html).contains("দাড়াইল")
            assertThat(printEffect.jobName).contains("জামান")

            cancelAndIgnoreRemainingEvents()
        }
    }

    private class FakeBontokStorage : BontokStorage {
        var storedSnapshot: BontokSheetSnapshot? = null
        var saveCount: Int = 0
        var clearCount: Int = 0

        override suspend fun loadSnapshot(): BontokSheetSnapshot? = storedSnapshot

        override suspend fun saveSnapshot(snapshot: BontokSheetSnapshot): Result<Unit> {
            saveCount += 1
            storedSnapshot = snapshot
            return Result.success(Unit)
        }

        override suspend fun clear(): Result<Unit> {
            clearCount += 1
            storedSnapshot = null
            return Result.success(Unit)
        }
    }
}
