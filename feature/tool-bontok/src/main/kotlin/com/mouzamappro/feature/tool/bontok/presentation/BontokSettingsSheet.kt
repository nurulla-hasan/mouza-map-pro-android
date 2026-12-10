package com.mouzamappro.feature.tool.bontok.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Badge
import com.mouzamappro.core.designsystem.ui.BadgeSize
import com.mouzamappro.core.designsystem.ui.BadgeVariant
import com.mouzamappro.core.designsystem.ui.Button
import com.mouzamappro.core.designsystem.ui.ButtonSize
import com.mouzamappro.core.designsystem.ui.ButtonVariant
import com.mouzamappro.core.designsystem.ui.Input
import com.mouzamappro.core.designsystem.ui.InputSize
import com.mouzamappro.core.designsystem.ui.Separator
import com.mouzamappro.core.designsystem.ui.Sheet
import com.mouzamappro.core.designsystem.ui.Switch
import com.mouzamappro.feature.tool.bontok.engine.BontokAreaCalculator
import com.mouzamappro.feature.tool.bontok.engine.BontokColumn
import com.mouzamappro.feature.tool.bontok.engine.BontokConstants
import com.mouzamappro.feature.tool.bontok.engine.BontokDensity
import com.mouzamappro.feature.tool.bontok.engine.BontokPagination
import com.mouzamappro.feature.tool.bontok.engine.BontokPrintOptions
import com.mouzamappro.feature.tool.bontok.engine.BontokRow

/**
 * Bottom sheet for column visibility/custom-column/rename/delete/reset,
 * A4 print density & signature/seal switches, and sheet reset/clear actions.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BontokSettingsSheet(
    rows: List<BontokRow>,
    columns: List<BontokColumn>,
    printOptions: BontokPrintOptions,
    onToggleColumn: (String) -> Unit,
    onAddCustomColumn: (String) -> Unit,
    onRenameColumn: (String, String) -> Unit,
    onDeleteColumn: (String) -> Unit,
    onResetColumns: () -> Unit,
    onUpdatePrintOptions: ((BontokPrintOptions) -> BontokPrintOptions) -> Unit,
    onLoadSample: () -> Unit,
    onRequestClearSheet: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    var newColumnLabel by remember { mutableStateOf("") }
    var renamingColumnId by remember { mutableStateOf<String?>(null) }
    var renameDraft by remember { mutableStateOf("") }
    var customLineDraft by remember { mutableStateOf<String?>(null) }

    val visibleCols = remember(columns) {
        columns.filter { it.visible }.ifEmpty { BontokConstants.DEFAULT_BONTOK_COLUMNS }
    }
    val layout = remember(rows, printOptions, visibleCols) {
        BontokPagination.computeLayout(rows, printOptions, visibleCols)
    }
    val fontSizeBn = BontokPagination.formatFontSizeBn(layout.densityConfig.fontSizePx)
    val isCustomRowCount = (printOptions.pageBreakAfterRow != null && printOptions.pageBreakAfterRow >= 1) ||
        customLineDraft != null
    val activePreset = when (printOptions.density) {
        BontokDensity.AUTO -> {
            if (layout.densityConfig.density == BontokDensity.SPACIOUS) {
                BontokDensity.RELAXED
            } else {
                layout.densityConfig.density
            }
        }
        BontokDensity.SPACIOUS -> BontokDensity.RELAXED
        else -> printOptions.density
    }

    Sheet(
        onDismissRequest = onDismiss,
        title = "শিট সেটিংস ও কলাম",
        description = "কলাম দৃশ্যমানতা, A4 প্রিন্ট ঘনত্ব এবং স্বাক্ষর নিয়ন্ত্রণ করুন",
    ) {
        Text(
            text = "কলাম ব্যবস্থাপনা",
            style = typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = colors.foreground,
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
        ) {
            columns.forEach { col ->
                val isRenaming = renamingColumnId == col.id
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MmpRadius.shapeMd,
                    color = colors.muted.copy(alpha = 0.35f),
                    border = BorderStroke(1.dp, colors.border.copy(alpha = 0.65f)),
                ) {
                    if (isRenaming) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = MmpSpacing.sm, vertical = MmpSpacing.xs),
                            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Input(
                                value = renameDraft,
                                onValueChange = { renameDraft = it },
                                size = InputSize.Sm,
                                placeholder = "কলামের নাম",
                                modifier = Modifier.weight(1f),
                            )
                            Button(
                                icon = Icons.Outlined.Check,
                                contentDescription = "নাম সংরক্ষণ",
                                onClick = {
                                    onRenameColumn(col.id, renameDraft)
                                    renamingColumnId = null
                                },
                                variant = ButtonVariant.Default,
                                size = ButtonSize.IconSm,
                            )
                            Button(
                                icon = Icons.Outlined.Close,
                                contentDescription = "বাতিল",
                                onClick = { renamingColumnId = null },
                                variant = ButtonVariant.Ghost,
                                size = ButtonSize.IconSm,
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = MmpSpacing.sm, vertical = MmpSpacing.xs),
                            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Switch(
                                checked = col.visible,
                                onCheckedChange = { onToggleColumn(col.id) },
                            )
                            Text(
                                text = col.label,
                                style = typography.bodyMedium,
                                color = if (col.visible) colors.foreground else colors.mutedForeground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = MmpSpacing.xs),
                            )
                            Button(
                                icon = Icons.Outlined.Edit,
                                contentDescription = "${col.label} নাম পরিবর্তন",
                                onClick = {
                                    renamingColumnId = col.id
                                    renameDraft = col.label
                                },
                                variant = ButtonVariant.Ghost,
                                size = ButtonSize.IconXs,
                            )
                            if (col.isCustom == true) {
                                Button(
                                    icon = Icons.Outlined.DeleteOutline,
                                    contentDescription = "${col.label} মুছুন",
                                    onClick = { onDeleteColumn(col.id) },
                                    variant = ButtonVariant.Ghost,
                                    size = ButtonSize.IconXs,
                                )
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Input(
                value = newColumnLabel,
                onValueChange = { newColumnLabel = it },
                placeholder = "নতুন কলামের নাম (যেমন: মন্তব্য)",
                size = InputSize.Sm,
                modifier = Modifier.weight(1f),
            )
            Button(
                text = "যোগ",
                onClick = {
                    val trimmed = newColumnLabel.trim()
                    if (trimmed.isNotEmpty()) {
                        onAddCustomColumn(trimmed)
                        newColumnLabel = ""
                    } else {
                        onAddCustomColumn("")
                    }
                },
                variant = ButtonVariant.Outline,
                size = ButtonSize.Sm,
                leadingIcon = Icons.Outlined.Add,
            )
        }

        Button(
            text = "কলাম রিসেট করুন",
            onClick = onResetColumns,
            variant = ButtonVariant.Ghost,
            size = ButtonSize.Sm,
            leadingIcon = MmpIcons.RotateCcw,
        )

        Separator()

        Text(
            text = "২. A4 প্রিন্ট ও পেজ সেটিংস",
            style = typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = colors.foreground,
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MmpRadius.shapeLg,
            color = colors.muted.copy(alpha = 0.24f),
            border = BorderStroke(1.dp, colors.border),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MmpSpacing.md),
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "পেজ লেআউট ও লেখার মাপ",
                        style = typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.foreground,
                        modifier = Modifier.weight(1f),
                    )
                    Badge(
                        text = if (isCustomRowCount) "অটো · ${fontSizeBn}px" else "${fontSizeBn}px",
                        variant = BadgeVariant.Primary,
                        size = BadgeSize.Xs,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                ) {
                    Button(
                        text = "স্বয়ংক্রিয় পেজ",
                        onClick = {
                            customLineDraft = null
                            onUpdatePrintOptions { current ->
                                current.copy(
                                    pageBreakAfterRow = null,
                                    density = if (current.density == BontokDensity.AUTO) {
                                        BontokDensity.STANDARD
                                    } else {
                                        current.density
                                    },
                                )
                            }
                        },
                        variant = if (!isCustomRowCount) ButtonVariant.Default else ButtonVariant.Outline,
                        size = ButtonSize.Sm,
                        modifier = Modifier.weight(1f),
                    )
                    Button(
                        text = "নির্দিষ্ট লাইন",
                        onClick = {
                            if (!isCustomRowCount) {
                                val initialRows = (layout.pages.firstOrNull()?.rows?.size ?: 15).coerceIn(1, 100)
                                customLineDraft = null
                                onUpdatePrintOptions { current ->
                                    current.copy(
                                        pageBreakAfterRow = initialRows,
                                        density = BontokDensity.AUTO,
                                    )
                                }
                            }
                        },
                        variant = if (isCustomRowCount) ButtonVariant.Default else ButtonVariant.Outline,
                        size = ButtonSize.Sm,
                        modifier = Modifier.weight(1f),
                    )
                }

                if (!isCustomRowCount) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                    ) {
                        PresetDensityButton(
                            label = "কমপ্যাক্ট",
                            selected = activePreset == BontokDensity.COMPACT,
                            onClick = { onUpdatePrintOptions { it.copy(density = BontokDensity.COMPACT) } },
                            modifier = Modifier.weight(1f),
                        )
                        PresetDensityButton(
                            label = "স্বাভাবিক",
                            selected = activePreset == BontokDensity.STANDARD,
                            onClick = { onUpdatePrintOptions { it.copy(density = BontokDensity.STANDARD) } },
                            modifier = Modifier.weight(1f),
                        )
                        PresetDensityButton(
                            label = "বড়",
                            selected = activePreset == BontokDensity.RELAXED,
                            onClick = { onUpdatePrintOptions { it.copy(density = BontokDensity.RELAXED) } },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Text(
                        text = "A4 পেজে যতগুলো দাগ সুন্দরভাবে ধরে স্বয়ংক্রিয়ভাবে বসবে",
                        style = typography.labelMedium,
                        color = colors.mutedForeground,
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "প্রতি পেজে লাইন",
                            style = typography.labelLarge,
                            color = colors.foreground,
                        )
                        Box(modifier = Modifier.width(96.dp)) {
                            Input(
                                value = customLineDraft ?: (printOptions.pageBreakAfterRow?.toString() ?: ""),
                                onValueChange = { raw ->
                                    if (raw.isEmpty()) {
                                        customLineDraft = ""
                                    } else {
                                        val parsed = BontokAreaCalculator.toAsciiDigits(raw)
                                            .filter { it.isDigit() }
                                            .toIntOrNull()
                                        if (parsed != null && parsed >= 1) {
                                            customLineDraft = null
                                            val clamped = parsed.coerceIn(1, 100)
                                            onUpdatePrintOptions {
                                                it.copy(
                                                    pageBreakAfterRow = clamped,
                                                    density = BontokDensity.AUTO,
                                                )
                                            }
                                        }
                                    }
                                },
                                placeholder = "লাইন",
                                size = InputSize.Sm,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            )
                        }
                    }

                    val firstPageLines = layout.pages.firstOrNull()?.let { slice ->
                        slice.rows.size.takeIf { it > 0 } ?: slice.blankRowCount
                    } ?: 0
                    val hintText = if (layout.densityConfig.reachedMinScale) {
                        "ন্যূনতম পড়ার যোগ্য মাপে (${fontSizeBn}px) প্রথম পেজে সর্বোচ্চ ${BontokAreaCalculator.formatBengaliDigits(firstPageLines)}টি লাইন ধরছে; বাড়তি লাইন পরের পেজে যাবে"
                    } else {
                        "${BontokAreaCalculator.formatBengaliDigits(printOptions.pageBreakAfterRow ?: 0)} লাইন ফিট করতে লেখার মাপ স্বয়ংক্রিয়ভাবে ${fontSizeBn}px করা হয়েছে"
                    }
                    Text(
                        text = hintText,
                        style = typography.labelMedium,
                        color = colors.mutedForeground,
                    )
                }
            }
        }

        SettingsSwitchRow(
            label = "সার্ভেয়ার / আমিনের স্বাক্ষর",
            checked = printOptions.showSurveyorSign,
            onCheckedChange = { checked -> onUpdatePrintOptions { it.copy(showSurveyorSign = checked) } },
        )
        SettingsSwitchRow(
            label = "শরিক / মালিকের স্বাক্ষর",
            checked = printOptions.showClientSign,
            onCheckedChange = { checked -> onUpdatePrintOptions { it.copy(showClientSign = checked) } },
        )
        SettingsSwitchRow(
            label = "সিলমোহর বক্স দেখান",
            checked = printOptions.showSealBox,
            onCheckedChange = { checked -> onUpdatePrintOptions { it.copy(showSealBox = checked) } },
        )
        SettingsSwitchRow(
            label = "সর্বমোট সারি দেখান",
            checked = printOptions.showTotalRow,
            onCheckedChange = { checked -> onUpdatePrintOptions { it.copy(showTotalRow = checked) } },
        )
        SettingsSwitchRow(
            label = "খালি সারি দিয়ে পূর্ণ করুন",
            checked = printOptions.fillBlankRows,
            onCheckedChange = { checked -> onUpdatePrintOptions { it.copy(fillBlankRows = checked) } },
        )

        Separator()

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
        ) {
            Button(
                text = "নমুনা ডাটা লোড করুন",
                onClick = onLoadSample,
                variant = ButtonVariant.Outline,
                size = ButtonSize.Default,
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                text = "শিট খালি করুন",
                onClick = onRequestClearSheet,
                variant = ButtonVariant.Destructive,
                size = ButtonSize.Default,
                leadingIcon = Icons.Outlined.DeleteOutline,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun PresetDensityButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        text = label,
        onClick = onClick,
        variant = if (selected) ButtonVariant.Default else ButtonVariant.Outline,
        size = ButtonSize.Sm,
        modifier = modifier,
    )
}

@Composable
private fun SettingsSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MmpTheme.typography.bodyMedium,
            color = MmpTheme.colors.foreground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(end = MmpSpacing.sm),
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
