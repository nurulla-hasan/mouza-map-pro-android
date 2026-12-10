package com.mouzamappro.feature.tool.bontok.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mouzamappro.feature.tool.bontok.data.BontokStorage
import com.mouzamappro.feature.tool.bontok.engine.BontokBackupCodec
import com.mouzamappro.feature.tool.bontok.engine.BontokColumn
import com.mouzamappro.feature.tool.bontok.engine.BontokConstants
import com.mouzamappro.feature.tool.bontok.engine.BontokMetadata
import com.mouzamappro.feature.tool.bontok.engine.BontokPrintOptions
import com.mouzamappro.feature.tool.bontok.engine.BontokReportFormatter
import com.mouzamappro.feature.tool.bontok.engine.BontokRow
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import javax.inject.Inject

/**
 * ViewModel managing Bontok/Chitha sheet state, 300 ms debounced local persistence,
 * row/column/metadata editing, JSON backup/restore, and report/A4 print effects.
 */
@HiltViewModel
class BontokViewModel @Inject constructor(
    private val storage: BontokStorage,
) : ViewModel() {

    private val _uiState = MutableStateFlow(BontokUiState())
    val uiState: StateFlow<BontokUiState> = _uiState.asStateFlow()

    private val _effects = Channel<BontokEffect>(Channel.BUFFERED)
    val effects: Flow<BontokEffect> = _effects.receiveAsFlow()

    private var autoSaveJob: Job? = null
    private var rowSequence = 0
    private var columnSequence = 0

    init {
        hydrateFromStorage()
    }

    private fun hydrateFromStorage() {
        viewModelScope.launch {
            val saved = storage.loadSnapshot()
            val todayBn = BontokDateFormatter.formatTodayBn()
            _uiState.update { current ->
                if (saved != null) {
                    val hydratedMeta = if (saved.metadata.surveyDate.isBlank()) {
                        saved.metadata.copy(surveyDate = todayBn)
                    } else {
                        saved.metadata
                    }
                    current.copy(
                        isLoaded = true,
                        metadata = hydratedMeta,
                        columns = saved.columns.ifEmpty { BontokConstants.DEFAULT_BONTOK_COLUMNS },
                        rows = saved.rows,
                        printOptions = saved.printOptions,
                        isRestored = saved.isRestored,
                    ).withRecomputedTotals()
                } else {
                    current.copy(
                        isLoaded = true,
                        metadata = current.metadata.copy(
                            surveyDate = current.metadata.surveyDate.ifBlank { todayBn },
                        ),
                    ).withRecomputedTotals()
                }
            }
        }
    }

    fun onSelectTab(tab: BontokTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun onToggleMetadataExpanded() {
        _uiState.update { it.copy(isMetadataExpanded = !it.isMetadataExpanded) }
    }

    fun onOpenSettings() {
        _uiState.update { it.copy(isSettingsOpen = true) }
    }

    fun onCloseSettings() {
        _uiState.update { it.copy(isSettingsOpen = false) }
    }

    fun onOpenClearConfirm() {
        _uiState.update { it.copy(isSettingsOpen = false, isClearConfirmOpen = true) }
    }

    fun onDismissClearConfirm() {
        _uiState.update { it.copy(isClearConfirmOpen = false) }
    }

    fun onMetadataChange(metadata: BontokMetadata) {
        updateStateAndAutoSave { it.copy(metadata = metadata) }
    }

    // --- Row Sheet & CRUD ---

    fun openNewRowSheet() {
        _uiState.update { state ->
            state.copy(
                editingRow = BontokRow(id = nextRowId(state.rows)),
                isAddingNewRow = true,
            )
        }
    }

    fun openEditRowSheet(rowId: String) {
        _uiState.update { state ->
            val target = state.rows.firstOrNull { it.id == rowId } ?: return@update state
            state.copy(editingRow = target, isAddingNewRow = false)
        }
    }

    fun closeRowSheet() {
        _uiState.update { it.copy(editingRow = null, isAddingNewRow = false) }
    }

    fun saveEditingRow(values: Map<String, String>, openNextAfterSave: Boolean = false) {
        val editing = _uiState.value.editingRow ?: return
        updateStateAndAutoSave { state ->
            val updatedRow = editing.copy(values = values)
            val exists = state.rows.any { it.id == editing.id }
            val nextRows = if (state.isAddingNewRow || !exists) {
                state.rows + updatedRow
            } else {
                state.rows.map { if (it.id == editing.id) updatedRow else it }
            }
            val nextEditing = if (openNextAfterSave) {
                BontokRow(id = nextRowId(nextRows))
            } else {
                null
            }
            state.copy(
                rows = nextRows,
                editingRow = nextEditing,
                isAddingNewRow = openNextAfterSave,
            )
        }
        if (openNextAfterSave) {
            emitEffect(BontokEffect.ShowSnackbar("সারি সংরক্ষিত হয়েছে — পরের সারি যোগ করুন"))
        }
    }

    fun addRow(values: Map<String, String> = emptyMap()): String {
        var createdId = ""
        updateStateAndAutoSave { state ->
            createdId = nextRowId(state.rows)
            state.copy(rows = state.rows + BontokRow(id = createdId, values = values))
        }
        return createdId
    }

    fun updateRow(rowId: String, values: Map<String, String>) {
        updateStateAndAutoSave { state ->
            state.copy(
                rows = state.rows.map { row ->
                    if (row.id == rowId) row.copy(values = values) else row
                },
            )
        }
    }

    fun deleteRow(rowId: String) {
        updateStateAndAutoSave { state ->
            state.copy(
                rows = state.rows.filterNot { it.id == rowId },
                editingRow = if (state.editingRow?.id == rowId) null else state.editingRow,
            )
        }
    }

    fun duplicateRow(rowId: String) {
        updateStateAndAutoSave { state ->
            val index = state.rows.indexOfFirst { it.id == rowId }
            if (index < 0) return@updateStateAndAutoSave state
            val copyRow = state.rows[index].copy(id = nextRowId(state.rows))
            val nextRows = state.rows.toMutableList().apply { add(index + 1, copyRow) }
            state.copy(rows = nextRows)
        }
    }

    fun moveRowUp(rowId: String) {
        moveRow(rowId, delta = -1)
    }

    fun moveRowDown(rowId: String) {
        moveRow(rowId, delta = 1)
    }

    private fun moveRow(rowId: String, delta: Int) {
        updateStateAndAutoSave { state ->
            val index = state.rows.indexOfFirst { it.id == rowId }
            val target = index + delta
            if (index < 0 || target !in state.rows.indices) return@updateStateAndAutoSave state
            val mutable = state.rows.toMutableList()
            val item = mutable.removeAt(index)
            mutable.add(target, item)
            state.copy(rows = mutable)
        }
    }

    // --- Column Management ---

    fun toggleColumnVisibility(columnId: String) {
        updateStateAndAutoSave { state ->
            state.copy(
                columns = state.columns.map { col ->
                    if (col.id == columnId) col.copy(visible = !col.visible) else col
                },
            )
        }
    }

    fun addCustomColumn(rawLabel: String) {
        val label = rawLabel.trim()
        if (label.isEmpty()) {
            emitEffect(BontokEffect.ShowSnackbar("কলামের নাম লিখুন", isError = true))
            return
        }
        updateStateAndAutoSave { state ->
            val existingKeys = state.columns.mapTo(HashSet()) { it.key }
            var candidate: String
            do {
                columnSequence += 1
                candidate = "custom_$columnSequence"
            } while (candidate in existingKeys)

            val newCol = BontokColumn(
                id = candidate,
                key = candidate,
                label = label,
                visible = true,
                isCustom = true,
                widthPercent = 10.0,
            )
            state.copy(columns = state.columns + newCol)
        }
    }

    fun renameColumn(columnId: String, rawLabel: String) {
        val label = rawLabel.trim()
        if (label.isEmpty()) {
            emitEffect(BontokEffect.ShowSnackbar("কলামের নাম খালি রাখা যাবে না", isError = true))
            return
        }
        updateStateAndAutoSave { state ->
            state.copy(
                columns = state.columns.map { col ->
                    if (col.id == columnId) col.copy(label = label) else col
                },
            )
        }
    }

    fun deleteColumn(columnId: String) {
        updateStateAndAutoSave { state ->
            val target = state.columns.firstOrNull { it.id == columnId } ?: return@updateStateAndAutoSave state
            if (target.isCustom != true) return@updateStateAndAutoSave state
            state.copy(
                columns = state.columns.filterNot { it.id == columnId },
                rows = state.rows.map { row ->
                    if (target.key in row.values) row.copy(values = row.values - target.key) else row
                },
            )
        }
    }

    fun resetColumns() {
        updateStateAndAutoSave { state ->
            state.copy(columns = BontokConstants.DEFAULT_BONTOK_COLUMNS)
        }
        emitEffect(BontokEffect.ShowSnackbar("কলাম ডিফল্ট অবস্থায় রিসেট হয়েছে"))
    }

    // --- Print Options ---

    fun updatePrintOptions(transform: (BontokPrintOptions) -> BontokPrintOptions) {
        updateStateAndAutoSave { state ->
            val raw = transform(state.printOptions)
            val clamped = raw.copy(
                minRowsCount = raw.minRowsCount.coerceIn(
                    BontokConstants.MIN_ROWS_LIMIT,
                    BontokConstants.MAX_ROWS_LIMIT,
                ),
                pageBreakAfterRow = raw.pageBreakAfterRow?.coerceIn(
                    BontokConstants.MIN_ROWS_LIMIT,
                    BontokConstants.MAX_ROWS_LIMIT,
                ),
            )
            state.copy(printOptions = clamped)
        }
    }

    // --- Sample, Clear, Backup, Report & Print ---

    fun loadSampleData() {
        updateStateAndAutoSave { state ->
            state.copy(
                metadata = BontokConstants.SAMPLE_BONTOK_METADATA,
                columns = BontokConstants.DEFAULT_BONTOK_COLUMNS,
                rows = BontokConstants.SAMPLE_BONTOK_ROWS,
                isRestored = false,
                isSettingsOpen = false,
            )
        }
        emitEffect(BontokEffect.ShowSnackbar("নমুনা ডাটা লোড হয়েছে"))
    }

    fun clearSheet() {
        autoSaveJob?.cancel()
        val todayBn = BontokDateFormatter.formatTodayBn()
        _uiState.update { state ->
            state.copy(
                metadata = BontokConstants.DEFAULT_BONTOK_METADATA.copy(surveyDate = todayBn),
                columns = BontokConstants.DEFAULT_BONTOK_COLUMNS,
                rows = emptyList(),
                printOptions = BontokConstants.DEFAULT_BONTOK_PRINT_OPTIONS,
                isRestored = false,
                isSettingsOpen = false,
                isClearConfirmOpen = false,
                editingRow = null,
                isAddingNewRow = false,
            ).withRecomputedTotals()
        }
        autoSaveJob = viewModelScope.launch { storage.clear() }
        emitEffect(BontokEffect.ShowSnackbar("শিট খালি করা হয়েছে"))
    }

    fun exportBackupJson(): Pair<String, String> {
        val state = _uiState.value
        val fileName = "${BontokBackupCodec.buildBontokFileName(state.metadata, state.isRestored)}.json"
        val json = BontokBackupCodec.encodeBackupJson(
            snapshot = state.snapshot,
            exportedAtIso = Instant.now().toString(),
        )
        return fileName to json
    }

    fun onBackupExportResult(success: Boolean) {
        if (success) {
            emitEffect(BontokEffect.ShowSnackbar("ব্যাকআপ ফাইল সংরক্ষণ করা হয়েছে"))
        } else {
            emitEffect(BontokEffect.ShowSnackbar("ব্যাকআপ ফাইল সংরক্ষণ করা যায়নি", isError = true))
        }
    }

    fun importBackupBytes(bytes: ByteArray) {
        BontokBackupCodec.validateBackupSize(bytes.size.toLong()).onFailure { err ->
            emitEffect(
                BontokEffect.ShowSnackbar(
                    messageBn = err.message ?: "ব্যাকআপ ফাইলের আকার ২ মেগাবাইটের বেশি হতে পারবে না।",
                    isError = true,
                ),
            )
            return
        }

        val rawJson = bytes.toString(Charsets.UTF_8)
        BontokBackupCodec.decodeBackupJson(
            rawJson = rawJson,
            fallbackDate = BontokDateFormatter.formatTodayBn(),
            forceRestored = true,
        ).onFailure { err ->
            emitEffect(
                BontokEffect.ShowSnackbar(
                    messageBn = err.message ?: "ব্যাকআপ ফাইল পড়া যায়নি",
                    isError = true,
                ),
            )
        }.onSuccess { restored ->
            autoSaveJob?.cancel()
            _uiState.update { state ->
                state.copy(
                    metadata = restored.metadata,
                    columns = restored.columns,
                    rows = restored.rows,
                    printOptions = restored.printOptions,
                    isRestored = true,
                    editingRow = null,
                    isAddingNewRow = false,
                ).withRecomputedTotals()
            }
            val snapshot = _uiState.value.snapshot
            autoSaveJob = viewModelScope.launch { storage.saveSnapshot(snapshot) }
            emitEffect(BontokEffect.ShowSnackbar("ব্যাকআপ সফলভাবে রিস্টোর হয়েছে"))
        }
    }

    fun onCopyReport() {
        val report = BontokReportFormatter.formatPlainTextReport(_uiState.value.snapshot)
        emitEffect(BontokEffect.CopyReport(text = report))
    }

    fun onShareReport() {
        val report = BontokReportFormatter.formatPlainTextReport(_uiState.value.snapshot)
        emitEffect(BontokEffect.ShareReport(text = report))
    }

    fun onPrintPdf() {
        val state = _uiState.value
        val html = BontokReportFormatter.buildPrintableHtml(state.snapshot)
        val jobName = BontokBackupCodec.buildBontokFileName(state.metadata, state.isRestored)
        emitEffect(BontokEffect.PrintDocument(html = html, jobName = jobName))
    }

    fun flushPersistence() {
        autoSaveJob?.cancel()
        val snapshot = _uiState.value.snapshot
        autoSaveJob = viewModelScope.launch {
            withContext(NonCancellable) {
                storage.saveSnapshot(snapshot)
            }
        }
    }

    private inline fun updateStateAndAutoSave(
        crossinline transform: (BontokUiState) -> BontokUiState,
    ) {
        _uiState.update { current -> transform(current).withRecomputedTotals() }
        scheduleAutoSave()
    }

    private fun scheduleAutoSave() {
        autoSaveJob?.cancel()
        autoSaveJob = viewModelScope.launch {
            delay(AUTO_SAVE_DEBOUNCE_MS)
            storage.saveSnapshot(_uiState.value.snapshot)
        }
    }

    private fun nextRowId(existingRows: List<BontokRow>): String {
        val existingIds = existingRows.mapTo(HashSet()) { it.id }
        var candidate: String
        do {
            rowSequence += 1
            candidate = "row-$rowSequence"
        } while (candidate in existingIds)
        return candidate
    }

    private fun emitEffect(effect: BontokEffect) {
        viewModelScope.launch { _effects.send(effect) }
    }

    companion object {
        const val AUTO_SAVE_DEBOUNCE_MS: Long = 300L
    }
}
