package com.mouzamappro.feature.tool.unitconverter.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.common.BengaliNumericInput
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Badge
import com.mouzamappro.core.designsystem.ui.BadgeSize
import com.mouzamappro.core.designsystem.ui.BadgeVariant
import com.mouzamappro.core.designsystem.ui.Card
import com.mouzamappro.core.designsystem.ui.CardSize
import com.mouzamappro.core.designsystem.ui.Field
import com.mouzamappro.core.designsystem.ui.FieldLabel
import com.mouzamappro.core.designsystem.ui.InputSize
import com.mouzamappro.core.designsystem.ui.Select
import com.mouzamappro.core.designsystem.ui.SelectOption
import com.mouzamappro.core.designsystem.ui.Separator
import com.mouzamappro.feature.tool.unitconverter.engine.AREA_UNIT_LIST
import com.mouzamappro.feature.tool.unitconverter.engine.AreaUnitCategory
import com.mouzamappro.feature.tool.unitconverter.engine.AreaUnitKey
import com.mouzamappro.feature.tool.unitconverter.engine.ConvertedAreaResult
import com.mouzamappro.feature.tool.unitconverter.engine.QUICK_PRESETS
import com.mouzamappro.feature.tool.unitconverter.engine.QuickPreset

@Composable
internal fun UnitAllInOneSection(
    amount: Double,
    selectedUnit: AreaUnitKey,
    results: List<ConvertedAreaResult>,
    onAmountChange: (Double) -> Unit,
    onUnitChange: (AreaUnitKey) -> Unit,
    onSelectPreset: (QuickPreset) -> Unit,
    onCopySingleResult: (ConvertedAreaResult) -> Unit,
    onCopyAllInOneReport: () -> Unit,
    onShareAllInOneReport: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    val areaOptions = remember {
        AREA_UNIT_LIST.map { unit ->
            SelectOption(
                value = unit.key,
                label = unit.labelBn,
                subtitle = unit.descriptionBn,
            )
        }
    }

    val kpiByKey = remember(results) { results.associateBy { it.unit.key } }
    val kpiMetrics = listOf(
        UnitKpiMetric(
            labelBn = "শতক",
            valueBn = kpiByKey[AreaUnitKey.SHOTOK]?.formattedBn ?: "০",
            unitSuffixBn = "শতক (Decimal)",
            accentColor = colors.primary,
        ),
        UnitKpiMetric(
            labelBn = "কাঠা",
            valueBn = kpiByKey[AreaUnitKey.KATHA]?.formattedBn ?: "০",
            unitSuffixBn = "প্রমিত কাঠা",
            accentColor = colors.blueprint,
        ),
        UnitKpiMetric(
            labelBn = "বিঘা",
            valueBn = kpiByKey[AreaUnitKey.BIGHA]?.formattedBn ?: "০",
            unitSuffixBn = "২০ কাঠায় বিঘা",
            accentColor = colors.clay,
        ),
        UnitKpiMetric(
            labelBn = "একর",
            valueBn = kpiByKey[AreaUnitKey.ACRE]?.formattedBn ?: "০",
            unitSuffixBn = "১০০ শতক = ১ একর",
            accentColor = colors.plum,
        ),
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            size = CardSize.Default,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                Field(modifier = Modifier.weight(1f)) {
                    FieldLabel(text = "পরিমাণ")
                    BengaliNumericInput(
                        value = amount,
                        onValueChange = onAmountChange,
                        min = 0.0,
                        size = InputSize.Default,
                        placeholder = "০",
                        imeAction = ImeAction.Done,
                    )
                }

                Field(modifier = Modifier.weight(1.35f)) {
                    FieldLabel(text = "একক")
                    Select(
                        options = areaOptions,
                        selected = selectedUnit,
                        onSelect = onUnitChange,
                        sheetTitle = "জমির একক নির্বাচন করুন",
                        searchable = true,
                        searchPlaceholder = "একক খুঁজুন...",
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs)) {
                Text(
                    text = "দ্রুত প্রিসেট",
                    style = typography.labelMedium,
                    color = colors.mutedForeground,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                ) {
                    QUICK_PRESETS.forEach { preset ->
                        val isPresetSelected = amount == preset.amount && selectedUnit == preset.unit
                        CompactPillChip(
                            label = preset.labelBn,
                            selected = isPresetSelected,
                            accentColor = colors.primary,
                            onClick = { onSelectPreset(preset) },
                        )
                    }
                }
            }
        }

        UnitKpiGrid(metrics = kpiMetrics)

        Card(
            modifier = Modifier.fillMaxWidth(),
            size = CardSize.Default,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "সকল এককে সমমান (১৬)",
                    style = typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.foreground,
                )
                Badge(
                    text = "ট্যাপ করে উৎস বদলান",
                    variant = BadgeVariant.Secondary,
                    size = BadgeSize.Sm,
                )
            }

            UnitReportActionRow(
                copyLabelBn = "রিপোর্ট কপি",
                shareLabelBn = "শেয়ার",
                onCopyClick = onCopyAllInOneReport,
                onShareClick = onShareAllInOneReport,
            )

            Separator()

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
            ) {
                results.forEach { item ->
                    val isSourceUnit = item.unit.key == selectedUnit
                    val categoryVariant = when (item.unit.category) {
                        AreaUnitCategory.STANDARD -> BadgeVariant.Primary
                        AreaUnitCategory.SURVEYOR -> BadgeVariant.Blueprint
                        AreaUnitCategory.CADASTRAL -> BadgeVariant.Clay
                        AreaUnitCategory.REGIONAL -> BadgeVariant.Plum
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .clickable(role = Role.Button) { onUnitChange(item.unit.key) },
                        shape = MmpRadius.shapeSm,
                        color = if (isSourceUnit) {
                            colors.primary.copy(alpha = 0.08f)
                        } else {
                            colors.muted.copy(alpha = 0.25f)
                        },
                        border = if (isSourceUnit) {
                            BorderStroke(1.dp, colors.primary.copy(alpha = 0.40f))
                        } else {
                            null
                        },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = MmpSpacing.sm, vertical = MmpSpacing.sm),
                            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs / 2),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                                ) {
                                    Text(
                                        text = item.unit.labelBn,
                                        style = typography.bodyMedium,
                                        fontWeight = if (isSourceUnit) FontWeight.SemiBold else FontWeight.Medium,
                                        color = colors.foreground,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false),
                                    )
                                    Badge(
                                        text = item.unit.category.badgeLabelBn,
                                        variant = categoryVariant,
                                        size = BadgeSize.Sm,
                                    )
                                }
                                Text(
                                    text = item.unit.descriptionBn,
                                    style = typography.labelMedium,
                                    color = colors.mutedForeground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }

                            Text(
                                text = item.formattedBn,
                                style = typography.monoValue,
                                color = if (isSourceUnit) colors.primary else colors.foreground,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )

                            CompactCopyIconButton(
                                contentDescription = "${item.unit.labelBn} কপি করুন",
                                onClick = { onCopySingleResult(item) },
                                tint = if (isSourceUnit) colors.primary else colors.mutedForeground,
                            )
                        }
                    }
                }
            }
        }
    }
}
