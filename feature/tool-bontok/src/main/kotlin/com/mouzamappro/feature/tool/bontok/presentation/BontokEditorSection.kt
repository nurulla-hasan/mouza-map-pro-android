package com.mouzamappro.feature.tool.bontok.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.common.EmptyState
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
import com.mouzamappro.core.designsystem.ui.Card
import com.mouzamappro.core.designsystem.ui.CardSize
import com.mouzamappro.core.designsystem.ui.CardVariant
import com.mouzamappro.feature.tool.bontok.engine.BontokAreaCalculator
import com.mouzamappro.feature.tool.bontok.engine.BontokColumn
import com.mouzamappro.feature.tool.bontok.engine.BontokMetadata
import com.mouzamappro.feature.tool.bontok.engine.BontokRow

/**
 * Tab 1 ("তথ্য ও সারি"): Collapsible Mouza/Surveyor metadata card, live KPI strip,
 * friendly empty state, and card-based row editor list.
 */
@Composable
internal fun BontokEditorSection(
    uiState: BontokUiState,
    onToggleMetadata: () -> Unit,
    onMetadataChange: (BontokMetadata) -> Unit,
    onAddNewRow: () -> Unit,
    onEditRow: (String) -> Unit,
    onMoveRowUp: (String) -> Unit,
    onMoveRowDown: (String) -> Unit,
    onDuplicateRow: (String) -> Unit,
    onDeleteRow: (String) -> Unit,
    onLoadSample: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
    ) {
        MetadataCollapsibleCard(
            metadata = uiState.metadata,
            expanded = uiState.isMetadataExpanded,
            onToggle = onToggleMetadata,
            onChange = onMetadataChange,
        )

        BontokKpiStrip(
            rowCount = uiState.rows.size,
            totalAreaLabel = uiState.totalAreaLabelBn,
            totalShareLabel = uiState.totalShareLabelBn,
        )

        if (uiState.rows.isEmpty()) {
            EmptyState(
                title = "কোনো দাগের তথ্য যোগ করা হয়নি",
                description = "নতুন সারি যোগ করে চিঠা তৈরি শুরু করুন অথবা নমুনা ডাটা লোড করে দেখুন।",
                icon = MmpIcons.FileText,
                action = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Button(
                            text = "+ প্রথম সারি যোগ করুন",
                            onClick = onAddNewRow,
                            variant = ButtonVariant.Default,
                            size = ButtonSize.Default,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Button(
                            text = "নমুনা ডাটা লোড করুন",
                            onClick = onLoadSample,
                            variant = ButtonVariant.Outline,
                            size = ButtonSize.Default,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                },
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "দাগের সারি তালিকা (${BontokAreaCalculator.formatBengaliDigits(uiState.rows.size)}টি)",
                    style = MmpTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MmpTheme.colors.foreground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Button(
                    text = "নতুন সারি",
                    onClick = onAddNewRow,
                    variant = ButtonVariant.Default,
                    size = ButtonSize.Sm,
                    leadingIcon = Icons.Outlined.Add,
                )
            }

            uiState.rows.forEachIndexed { index, row ->
                BontokRowCard(
                    index = index,
                    totalRows = uiState.rows.size,
                    row = row,
                    columns = uiState.columns,
                    onEdit = { onEditRow(row.id) },
                    onMoveUp = { onMoveRowUp(row.id) },
                    onMoveDown = { onMoveRowDown(row.id) },
                    onDuplicate = { onDuplicateRow(row.id) },
                    onDelete = { onDeleteRow(row.id) },
                )
            }

            Button(
                text = "+ নতুন সারি যোগ করুন",
                onClick = onAddNewRow,
                variant = ButtonVariant.Outline,
                size = ButtonSize.Default,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun BontokRowCard(
    index: Int,
    totalRows: Int,
    row: BontokRow,
    columns: List<BontokColumn>,
    onEdit: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    val totalVal = BontokAreaCalculator.parseShotokValue(row.values["totalArea"])
    val shareVal = BontokAreaCalculator.parseShotokValue(row.values["shareArea"])
    val hasShareWarning = totalVal > 0.0 && shareVal > totalVal

    val newDag = row.values["newDag"]?.trim().orEmpty().replace('\n', ',')
    val formerDag = row.values["formerDag"]?.trim().orEmpty().replace('\n', ',')
    val landClass = row.values["landClass"]?.trim().orEmpty()
    val deedNo = row.values["deedNo"]?.trim().orEmpty().replace('\n', ',')
    val saKhatian = row.values["saKhatian"]?.trim().orEmpty().replace('\n', ',')
    val dpKhatian = row.values["dpKhatian"]?.trim().orEmpty().replace('\n', ',')
    val totalAreaText = row.values["totalArea"]?.trim().orEmpty().ifEmpty { "—" }
    val shareAreaText = row.values["shareArea"]?.trim().orEmpty().ifEmpty { "—" }

    val dagHeadline = when {
        newDag.isNotEmpty() && formerDag.isNotEmpty() -> "নতুন দাগ: $newDag · পুরাতন: $formerDag"
        newDag.isNotEmpty() -> "নতুন দাগ: $newDag"
        formerDag.isNotEmpty() -> "পুরাতন দাগ: $formerDag"
        else -> "দাগ নম্বর উল্লেখ নেই"
    }

    val subDetails = buildList {
        if (deedNo.isNotEmpty()) add("দলিল: $deedNo")
        if (saKhatian.isNotEmpty()) add("SA: $saKhatian")
        if (dpKhatian.isNotEmpty()) add("ডিপি: $dpKhatian")
        columns.filter { it.isCustom == true && it.visible }.forEach { col ->
            val v = row.values[col.key]?.trim().orEmpty()
            if (v.isNotEmpty()) add("${col.label}: $v")
        }
    }.joinToString(" · ")

    Card(
        onClick = onEdit,
        modifier = Modifier.fillMaxWidth(),
        variant = if (hasShareWarning) CardVariant.Outlined else CardVariant.Default,
        size = CardSize.Sm,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Badge(
                    text = "ক্র. ${BontokAreaCalculator.formatBengaliDigits(index + 1)}",
                    variant = BadgeVariant.Secondary,
                    size = BadgeSize.Xs,
                )
                if (landClass.isNotEmpty()) {
                    Badge(
                        text = landClass,
                        variant = BadgeVariant.Primary,
                        size = BadgeSize.Xs,
                    )
                }
                if (hasShareWarning) {
                    Badge(
                        text = "অংশ > মোট",
                        variant = BadgeVariant.Destructive,
                        size = BadgeSize.Xs,
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    icon = Icons.Outlined.Edit,
                    contentDescription = "সম্পাদনা",
                    onClick = onEdit,
                    variant = ButtonVariant.Ghost,
                    size = ButtonSize.IconXs,
                )
                Button(
                    icon = Icons.Outlined.KeyboardArrowUp,
                    contentDescription = "উপরে তুলুন",
                    onClick = onMoveUp,
                    enabled = index > 0,
                    variant = ButtonVariant.Ghost,
                    size = ButtonSize.IconXs,
                )
                Button(
                    icon = Icons.Outlined.KeyboardArrowDown,
                    contentDescription = "নিচে নামান",
                    onClick = onMoveDown,
                    enabled = index < totalRows - 1,
                    variant = ButtonVariant.Ghost,
                    size = ButtonSize.IconXs,
                )
                Button(
                    icon = Icons.Outlined.ContentCopy,
                    contentDescription = "অনুলিপি করুন",
                    onClick = onDuplicate,
                    variant = ButtonVariant.Ghost,
                    size = ButtonSize.IconXs,
                )
                Button(
                    icon = Icons.Outlined.DeleteOutline,
                    contentDescription = "মুছুন",
                    onClick = onDelete,
                    variant = ButtonVariant.Ghost,
                    size = ButtonSize.IconXs,
                )
            }
        }

        Text(
            text = dagHeadline,
            style = typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = colors.foreground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        if (subDetails.isNotEmpty()) {
            Text(
                text = subDetails,
                style = typography.labelMedium,
                color = colors.mutedForeground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
        ) {
            AreaPill(
                label = "মোট: $totalAreaText",
                color = colors.primary,
                modifier = Modifier.weight(1f),
            )
            AreaPill(
                label = "অংশ: $shareAreaText",
                color = if (hasShareWarning) colors.destructive else colors.clay,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun AreaPill(
    label: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = MmpRadius.shapeSm,
        color = color.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.25f)),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = MmpSpacing.sm, vertical = MmpSpacing.xs),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                text = label,
                style = MmpTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
