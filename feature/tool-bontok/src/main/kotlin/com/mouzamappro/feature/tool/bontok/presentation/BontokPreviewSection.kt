package com.mouzamappro.feature.tool.bontok.presentation

import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Button
import com.mouzamappro.core.designsystem.ui.ButtonSize
import com.mouzamappro.core.designsystem.ui.ButtonVariant
import com.mouzamappro.feature.tool.bontok.engine.BontokAreaCalculator
import com.mouzamappro.feature.tool.bontok.engine.BontokSheetSnapshot

/**
 * Tab 2 ("চিঠা প্রিভিউ"): Print/PDF, Copy, Share, and JSON Backup/Restore action bar +
 * horizontally-scrollable paper-styled Chitha A4 preview sheet.
 */
@Composable
internal fun BontokPreviewSection(
    uiState: BontokUiState,
    onPrintPdf: () -> Unit,
    onCopyReport: () -> Unit,
    onShareReport: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
    ) {
        PreviewActionBar(
            onPrintPdf = onPrintPdf,
            onCopyReport = onCopyReport,
            onShareReport = onShareReport,
            onExportBackup = onExportBackup,
            onImportBackup = onImportBackup,
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
        ) {
            PaperChithaSheet(
                snapshot = uiState.snapshot,
                displayTotalArea = uiState.totalAreaLabelBn,
                displayShareArea = uiState.totalShareLabelBn,
            )
        }
    }
}

@Composable
private fun PreviewActionBar(
    onPrintPdf: () -> Unit,
    onCopyReport: () -> Unit,
    onShareReport: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
        ) {
            Button(
                text = "A4 প্রিন্ট / PDF",
                onClick = onPrintPdf,
                variant = ButtonVariant.Default,
                size = ButtonSize.Sm,
                leadingIcon = Icons.Outlined.Print,
                modifier = Modifier.weight(1.3f),
            )
            Button(
                text = "কপি",
                onClick = onCopyReport,
                variant = ButtonVariant.Outline,
                size = ButtonSize.Sm,
                leadingIcon = Icons.Outlined.ContentCopy,
                modifier = Modifier.weight(0.85f),
            )
            Button(
                text = "শেয়ার",
                onClick = onShareReport,
                variant = ButtonVariant.Secondary,
                size = ButtonSize.Sm,
                leadingIcon = Icons.Outlined.Share,
                modifier = Modifier.weight(0.85f),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
        ) {
            Button(
                text = "ব্যাকআপ",
                onClick = onExportBackup,
                variant = ButtonVariant.Outline,
                size = ButtonSize.Sm,
                leadingIcon = Icons.Outlined.Download,
                modifier = Modifier.weight(1f),
            )
            Button(
                text = "রিস্টোর",
                onClick = onImportBackup,
                variant = ButtonVariant.Outline,
                size = ButtonSize.Sm,
                leadingIcon = Icons.Outlined.UploadFile,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
internal fun PaperSignatureFooter(
    snapshot: BontokSheetSnapshot,
    pageIndex: Int = 0,
    totalPages: Int = 1,
    showSignatures: Boolean = true,
) {
    val colors = MmpTheme.colors
    val opts = snapshot.printOptions
    val meta = snapshot.metadata
    val showAny = opts.showClientSign || opts.showSealBox || opts.showSurveyorSign

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (showSignatures && showAny) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                if (opts.showClientSign) {
                    SignatureBlock(
                        title = "শরিক / মালিকের স্বাক্ষর",
                        sub = meta.ownerName,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }

                if (opts.showSealBox) {
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 12.dp)
                            .width(96.dp)
                            .height(44.dp)
                            .border(1.dp, colors.sheetAccent, MmpRadius.shapeSm),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "সিলমোহর",
                            fontSize = 10.sp,
                            color = colors.sheetInkMuted,
                        )
                    }
                }

                if (opts.showSurveyorSign) {
                    SignatureBlock(
                        title = meta.surveyorName.ifBlank { "সার্ভেয়ার / আমিনের স্বাক্ষর" },
                        sub = if (meta.surveyorPhone.isNotBlank()) "মোবাইল: ${meta.surveyorPhone}" else "",
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        HorizontalDivider(color = colors.sheetBorder)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "মৌজা ম্যাপ প্রো ডিজিটাল বণ্টক ও চিঠা সিস্টেম",
                fontSize = 9.sp,
                color = colors.sheetInkMuted,
            )
            Text(
                text = "পৃষ্ঠা ${BontokAreaCalculator.formatBengaliDigits(pageIndex + 1)} / ${BontokAreaCalculator.formatBengaliDigits(totalPages)}",
                fontSize = 9.sp,
                color = colors.sheetInkMuted,
            )
        }
    }
}

@Composable
private fun SignatureBlock(
    title: String,
    sub: String,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    Column(
        modifier = modifier.padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        HorizontalDivider(color = colors.sheetBorderStrong)
        Text(
            text = title,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = colors.sheetInk,
            modifier = Modifier.padding(top = 3.dp),
            textAlign = TextAlign.Center,
        )
        if (sub.isNotBlank()) {
            Text(
                text = sub,
                fontSize = 9.sp,
                color = colors.sheetInkMuted,
                textAlign = TextAlign.Center,
            )
        }
    }
}
