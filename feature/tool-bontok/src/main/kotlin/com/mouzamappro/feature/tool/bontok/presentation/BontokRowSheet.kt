package com.mouzamappro.feature.tool.bontok.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Button
import com.mouzamappro.core.designsystem.ui.ButtonSize
import com.mouzamappro.core.designsystem.ui.ButtonVariant
import com.mouzamappro.core.designsystem.ui.Field
import com.mouzamappro.core.designsystem.ui.FieldLabel
import com.mouzamappro.core.designsystem.ui.Input
import com.mouzamappro.core.designsystem.ui.InputSize
import com.mouzamappro.core.designsystem.ui.Separator
import com.mouzamappro.core.designsystem.ui.Sheet
import com.mouzamappro.feature.tool.bontok.engine.BontokAreaCalculator
import com.mouzamappro.feature.tool.bontok.engine.BontokColumn
import com.mouzamappro.feature.tool.bontok.engine.BontokConstants
import com.mouzamappro.feature.tool.bontok.engine.BontokRow

private val MULTILINE_COLUMN_KEYS = setOf(
    "deedNo",
    "deedDate",
    "saKhatian",
    "mutationKhatian",
    "dpKhatian",
    "formerDag",
    "newDag",
)

/**
 * Bottom sheet editor for adding or editing a single Bontok/Chitha row, featuring
 * 1-tap land-class chips, soft share-over-total warning, and "Save & Next row".
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun BontokRowSheet(
    row: BontokRow,
    isNewRow: Boolean,
    columns: List<BontokColumn>,
    onSave: (values: Map<String, String>, openNextAfterSave: Boolean) -> Unit,
    onDismiss: () -> Unit,
    onDelete: (() -> Unit)? = null,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    var values by remember(row.id) { mutableStateOf(row.values) }
    val editableColumns = remember(columns) {
        columns.filter { it.visible && it.key != "sl" }
            .ifEmpty { BontokConstants.DEFAULT_BONTOK_COLUMNS.filter { it.key != "sl" } }
    }

    val totalVal = BontokAreaCalculator.parseShotokValue(values["totalArea"])
    val shareVal = BontokAreaCalculator.parseShotokValue(values["shareArea"])
    val hasShareWarning = totalVal > 0.0 && shareVal > totalVal

    Sheet(
        onDismissRequest = onDismiss,
        title = if (isNewRow) "নতুন দাগের সারি যোগ করুন" else "দাগের সারি সম্পাদনা",
        description = "একক সহ বা শুধু সংখ্যায় লিখুন (যেমন: ৪০ শতক, ১ বিঘা)",
    ) {
        if (hasShareWarning) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MmpRadius.shapeMd,
                color = colors.destructive.copy(alpha = 0.10f),
                border = BorderStroke(1.dp, colors.destructive.copy(alpha = 0.35f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = MmpSpacing.md, vertical = MmpSpacing.sm),
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = MmpIcons.AlertCircle,
                        contentDescription = null,
                        tint = colors.destructive,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "অংশের পরিমাণ মোট পরিমাণের চেয়ে বেশি হতে পারবে না",
                        style = typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = colors.destructive,
                    )
                }
            }
        }

        editableColumns.forEach { col ->
            val currentVal = values[col.key].orEmpty()
            val placeholder = BontokConstants.COLUMN_PLACEHOLDERS[col.key]

            if (col.key == "landClass") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                ) {
                    FieldLabel(text = col.label)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                    ) {
                        BontokConstants.LAND_CLASS_CHIPS.forEach { chip ->
                            LandClassChip(
                                label = chip,
                                selected = currentVal.trim() == chip,
                                onClick = { values = values + (col.key to chip) },
                            )
                        }
                    }
                    Input(
                        value = currentVal,
                        onValueChange = { next -> values = values + (col.key to next) },
                        placeholder = "রকম লিখুন বা উপর থেকে নির্বাচন করুন",
                        size = InputSize.Sm,
                    )
                }
            } else {
                Field {
                    FieldLabel(text = col.label)
                    if (col.key in MULTILINE_COLUMN_KEYS) {
                        CompactMultilineInput(
                            value = currentVal,
                            onValueChange = { next -> values = values + (col.key to next) },
                            placeholder = placeholder,
                        )
                    } else {
                        Input(
                            value = currentVal,
                            onValueChange = { next -> values = values + (col.key to next) },
                            placeholder = placeholder,
                            size = InputSize.Sm,
                            isError = col.key == "shareArea" && hasShareWarning,
                        )
                    }
                }
            }
        }

        Separator()

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                if (!isNewRow && onDelete != null) {
                    Button(
                        text = "মুছুন",
                        onClick = onDelete,
                        variant = ButtonVariant.Destructive,
                        size = ButtonSize.Default,
                    )
                }
                Button(
                    text = "সংরক্ষণ করুন",
                    onClick = { onSave(values, false) },
                    variant = ButtonVariant.Default,
                    size = ButtonSize.Default,
                    modifier = Modifier.weight(1f),
                )
            }
            Button(
                text = "সংরক্ষণ ও পরের সারি",
                onClick = { onSave(values, true) },
                variant = ButtonVariant.Outline,
                size = ButtonSize.Default,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun LandClassChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
        Surface(
            onClick = onClick,
            modifier = Modifier
                .defaultMinSize(minHeight = 28.dp)
                .semantics {
                    role = Role.Button
                    this.selected = selected
                },
            shape = MmpRadius.shapeSm,
            color = if (selected) colors.primary.copy(alpha = 0.14f) else colors.card,
            border = BorderStroke(1.dp, if (selected) colors.primary else colors.border),
        ) {
            Box(
                modifier = Modifier.padding(horizontal = MmpSpacing.sm, vertical = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = typography.labelMedium,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (selected) colors.primary else colors.foreground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun CompactMultilineInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String?,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val state = rememberTextFieldState(initialText = value)
    val latestValue by rememberUpdatedState(value)
    val latestOnValueChange by rememberUpdatedState(onValueChange)

    LaunchedEffect(value) {
        if (state.text.toString() != value) {
            state.setTextAndPlaceCursorAtEnd(value)
        }
    }
    LaunchedEffect(state) {
        snapshotFlow { state.text.toString() }
            .distinctUntilChanged()
            .collect { text ->
                if (text != latestValue) {
                    latestOnValueChange(text)
                }
            }
    }

    BasicTextField(
        state = state,
        modifier = Modifier.fillMaxWidth(),
        textStyle = typography.bodyMedium.copy(color = colors.foreground),
        lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 1, maxHeightInLines = 3),
        interactionSource = interactionSource,
        cursorBrush = SolidColor(colors.primary),
        decorator = { innerTextField ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 36.dp),
                shape = MmpRadius.shapeMd,
                color = colors.card,
                border = BorderStroke(
                    width = if (isFocused) 1.5.dp else 1.dp,
                    color = if (isFocused) colors.ring else colors.input,
                ),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (state.text.isEmpty() && placeholder != null) {
                        Text(
                            text = placeholder,
                            style = typography.bodyMedium,
                            color = colors.mutedForeground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    innerTextField()
                }
            }
        },
    )
}
