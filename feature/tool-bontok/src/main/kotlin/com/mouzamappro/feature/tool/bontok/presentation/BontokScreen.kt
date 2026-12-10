package com.mouzamappro.feature.tool.bontok.presentation

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mouzamappro.core.designsystem.common.ConfirmationModal
import com.mouzamappro.core.designsystem.common.ScreenScaffold
import com.mouzamappro.core.designsystem.common.TopBar
import com.mouzamappro.core.designsystem.ui.Button
import com.mouzamappro.core.designsystem.ui.ButtonSize
import com.mouzamappro.core.designsystem.ui.ButtonVariant
import com.mouzamappro.feature.tool.bontok.engine.BontokConstants
import java.io.ByteArrayOutputStream

/**
 * Full-screen offline Canva-style A4 Bontok & Chitha Sheet Builder with pinch-zoom/pan,
 * direct tap-to-edit paper sections, local auto-save, A4 Print/PDF, and v2 JSON backup/restore.
 */
@Composable
fun BontokScreen(
    onNavigateBack: () -> Unit,
    onShowSnackbar: (messageBn: String, isError: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BontokViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    @Suppress("DEPRECATION")
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    var pendingBackupJson by remember { mutableStateOf<String?>(null) }
    var isMetadataSheetOpen by remember { mutableStateOf(false) }
    var selectedRowId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(uiState.rows) {
        if (selectedRowId != null && uiState.rows.none { it.id == selectedRowId }) {
            selectedRowId = null
        }
    }

    val exportDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        val jsonPayload = pendingBackupJson
        pendingBackupJson = null
        if (uri != null && jsonPayload != null) {
            val success = writeTextToUri(context, uri, jsonPayload)
            viewModel.onBackupExportResult(success)
        }
    }

    val importDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val bytes = readBoundedBytesFromUri(context, uri, BontokConstants.MAX_BACKUP_BYTES + 1)
        if (bytes == null) {
            onShowSnackbar("ফাইলের তথ্য পড়া যায়নি", true)
        } else {
            viewModel.importBackupBytes(bytes)
        }
    }

    DisposableEffect(viewModel) {
        onDispose {
            viewModel.flushPersistence()
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is BontokEffect.ShowSnackbar -> {
                    onShowSnackbar(effect.messageBn, effect.isError)
                }

                is BontokEffect.CopyReport -> {
                    clipboardManager.setText(AnnotatedString(effect.text))
                    onShowSnackbar(effect.messageBn, false)
                }

                is BontokEffect.ShareReport -> {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, effect.text)
                    }
                    val chooser = Intent.createChooser(shareIntent, effect.chooserTitleBn)
                    try {
                        context.startActivity(chooser)
                    } catch (_: ActivityNotFoundException) {
                        onShowSnackbar("শেয়ার অ্যাপ খোলা যায়নি", true)
                    } catch (_: SecurityException) {
                        onShowSnackbar("শেয়ার অ্যাপ খোলা যায়নি", true)
                    }
                }

                is BontokEffect.PrintDocument -> {
                    printBontokHtml(
                        context = context,
                        html = effect.html,
                        jobName = effect.jobName,
                        onError = { msg -> onShowSnackbar(msg, true) },
                    )
                }
            }
        }
    }

    ScreenScaffold(
        modifier = modifier,
        contentPadding = PaddingValues(0.dp),
        topBar = {
            TopBar(
                title = "জমি বণ্টক ও চিঠা",
                subtitle = "লাইভ A4 ক্যানভাস · ট্যাপ করে এডিট করুন",
                onNavigateBack = onNavigateBack,
                actions = {
                    Button(
                        icon = Icons.Outlined.Settings,
                        contentDescription = "শিট সেটিংস ও কলাম",
                        onClick = viewModel::onOpenSettings,
                        variant = ButtonVariant.Ghost,
                        size = ButtonSize.Icon,
                    )
                },
            )
        },
    ) {
        BontokCanvasViewport(
            uiState = uiState,
            selectedRowId = selectedRowId,
            onClearSelection = { selectedRowId = null },
            onHeaderClick = {
                selectedRowId = null
                isMetadataSheetOpen = true
            },
            onColumnHeaderClick = {
                selectedRowId = null
                viewModel.onOpenSettings()
            },
            onRowClick = { rowId ->
                if (selectedRowId == rowId) {
                    viewModel.openEditRowSheet(rowId)
                } else {
                    selectedRowId = rowId
                }
            },
            onBlankRowClick = {
                selectedRowId = null
                viewModel.openNewRowSheet()
            },
            onFooterClick = {
                selectedRowId = null
                isMetadataSheetOpen = true
            },
            onAddFirstRow = {
                selectedRowId = null
                viewModel.openNewRowSheet()
            },
            onLoadSample = viewModel::loadSampleData,
            onEditSelectedRow = viewModel::openEditRowSheet,
            onDuplicateSelectedRow = viewModel::duplicateRow,
            onMoveSelectedRowUp = viewModel::moveRowUp,
            onMoveSelectedRowDown = viewModel::moveRowDown,
            onDeleteSelectedRow = { rowId ->
                viewModel.deleteRow(rowId)
                selectedRowId = null
            },
            onAddRow = {
                selectedRowId = null
                viewModel.openNewRowSheet()
            },
            onEditMetadata = {
                selectedRowId = null
                isMetadataSheetOpen = true
            },
            onOpenSettings = {
                selectedRowId = null
                viewModel.onOpenSettings()
            },
            onPrintPdf = viewModel::onPrintPdf,
            onShareReport = viewModel::onShareReport,
            onCopyReport = viewModel::onCopyReport,
            onExportBackup = {
                val (fileName, json) = viewModel.exportBackupJson()
                pendingBackupJson = json
                exportDocumentLauncher.launch(fileName)
            },
            onImportBackup = {
                importDocumentLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
            },
            modifier = Modifier.fillMaxSize(),
        )
    }

    if (isMetadataSheetOpen) {
        BontokMetadataSheet(
            metadata = uiState.snapshot.metadata,
            onMetadataChange = viewModel::onMetadataChange,
            onDismiss = { isMetadataSheetOpen = false },
        )
    }

    val editingRow = uiState.editingRow
    if (editingRow != null) {
        BontokRowSheet(
            row = editingRow,
            isNewRow = uiState.isAddingNewRow,
            columns = uiState.columns,
            onSave = viewModel::saveEditingRow,
            onDismiss = viewModel::closeRowSheet,
            onDelete = if (!uiState.isAddingNewRow) {
                {
                    viewModel.deleteRow(editingRow.id)
                    selectedRowId = null
                }
            } else {
                null
            },
        )
    }

    if (uiState.isSettingsOpen) {
        BontokSettingsSheet(
            rows = uiState.rows,
            columns = uiState.columns,
            printOptions = uiState.printOptions,
            onToggleColumn = viewModel::toggleColumnVisibility,
            onAddCustomColumn = viewModel::addCustomColumn,
            onRenameColumn = viewModel::renameColumn,
            onDeleteColumn = viewModel::deleteColumn,
            onResetColumns = viewModel::resetColumns,
            onUpdatePrintOptions = viewModel::updatePrintOptions,
            onLoadSample = viewModel::loadSampleData,
            onRequestClearSheet = viewModel::onOpenClearConfirm,
            onDismiss = viewModel::onCloseSettings,
        )
    }

    ConfirmationModal(
        open = uiState.isClearConfirmOpen,
        onDismissRequest = viewModel::onDismissClearConfirm,
        onConfirm = { viewModel.clearSheet() },
        title = "সম্পূর্ণ শিট খালি করবেন?",
        description = "সকল মৌজা তথ্য ও দাগের সারি মুছে যাবে। এই কাজটি পূর্বাবস্থায় ফেরানো যাবে না।",
        confirmText = "হ্যাঁ, খালি করুন",
        destructive = true,
    )
}

private fun writeTextToUri(context: Context, uri: Uri, content: String): Boolean {
    return runCatching {
        context.contentResolver.openOutputStream(uri)?.use { stream ->
            stream.write(content.toByteArray(Charsets.UTF_8))
            stream.flush()
        } ?: return false
        true
    }.getOrDefault(false)
}

private fun readBoundedBytesFromUri(
    context: Context,
    uri: Uri,
    maxBytesToRead: Int,
): ByteArray? {
    return runCatching {
        context.contentResolver.openInputStream(uri)?.use { input ->
            val buffer = ByteArray(8192)
            val output = ByteArrayOutputStream()
            var total = 0
            while (total < maxBytesToRead) {
                val toRead = minOf(buffer.size, maxBytesToRead - total)
                val read = input.read(buffer, 0, toRead)
                if (read <= 0) break
                output.write(buffer, 0, read)
                total += read
            }
            output.toByteArray()
        }
    }.getOrNull()
}

private fun printBontokHtml(
    context: Context,
    html: String,
    jobName: String,
    onError: (String) -> Unit,
) {
    val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
    if (printManager == null) {
        onError("প্রিন্ট সেবা উপলব্ধ নয়")
        return
    }

    runCatching {
        val webView = WebView(context).apply {
            settings.javaScriptEnabled = false
        }
        webView.webViewClient = object : WebViewClient() {
            private var printed = false

            override fun onPageFinished(view: WebView?, url: String?) {
                if (printed) return
                printed = true
                val targetView = view ?: return
                val adapter = targetView.createPrintDocumentAdapter(jobName)
                val attributes = PrintAttributes.Builder()
                    .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                    .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                    .build()
                printManager.print(jobName, adapter, attributes)
            }
        }
        webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
    }.onFailure {
        onError("A4 প্রিন্ট শুরু করা যায়নি")
    }
}
