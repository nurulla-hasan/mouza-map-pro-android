package com.mouzamappro.feature.tool.unitconverter.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.common.BengaliNumericInput
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Card
import com.mouzamappro.core.designsystem.ui.CardSize
import com.mouzamappro.core.designsystem.ui.Field
import com.mouzamappro.core.designsystem.ui.FieldLabel
import com.mouzamappro.core.designsystem.ui.InputSize
import com.mouzamappro.core.designsystem.ui.Select
import com.mouzamappro.core.designsystem.ui.SelectOption
import com.mouzamappro.core.designsystem.ui.Separator
import com.mouzamappro.feature.tool.unitconverter.engine.AREA_UNITS
import com.mouzamappro.feature.tool.unitconverter.engine.AREA_UNIT_LIST
import com.mouzamappro.feature.tool.unitconverter.engine.AreaUnitKey
import com.mouzamappro.feature.tool.unitconverter.engine.KhatianShareInput
import com.mouzamappro.feature.tool.unitconverter.engine.KhatianShareResult
import com.mouzamappro.feature.tool.unitconverter.engine.UnitNumberFormatter

@Composable
internal fun UnitKhatianShareSection(
    input: KhatianShareInput,
    result: KhatianShareResult,
    onTotalLandChange: (Double) -> Unit,
    onUnitChange: (AreaUnitKey) -> Unit,
    onShareFieldChange: (KhatianShareField, Int) -> Unit,
    onCopyKhatianReport: () -> Unit,
    onShareKhatianReport: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    val areaOptions = remember {
        AREA_UNIT_LIST.map { SelectOption(value = it.key, label = it.labelBn, subtitle = it.descriptionBn) }
    }
    val selectedUnitLabel = AREA_UNITS[input.unit]?.labelBn ?: "শতক"

    val kpiMetrics = listOf(
        UnitKpiMetric(
            labelBn = "প্রাপ্য শতক",
            valueBn = UnitNumberFormatter.formatBnValue(result.ownerLandInShotok),
            unitSuffixBn = "শতক (Decimal)",
            accentColor = colors.clay,
        ),
        UnitKpiMetric(
            labelBn = "প্রাপ্য বর্গফুট",
            valueBn = UnitNumberFormatter.formatBnValue(result.ownerLandInSqFt, 2),
            unitSuffixBn = "বর্গফুট",
            accentColor = colors.blueprint,
        ),
        UnitKpiMetric(
            labelBn = "প্রাপ্য কাঠা",
            valueBn = UnitNumberFormatter.formatBnValue(result.ownerLandInKatha),
            unitSuffixBn = "কাঠা",
            accentColor = colors.primary,
        ),
        UnitKpiMetric(
            labelBn = "হিস্যার শতকরা হার",
            valueBn = "${UnitNumberFormatter.formatBnValue(result.sharePercentage, 2)}%",
            unitSuffixBn = "${UnitNumberFormatter.formatBnValue(result.totalTil.toDouble(), 0)} তিল",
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
                    FieldLabel(text = "দাগের মোট জমি")
                    BengaliNumericInput(
                        value = input.totalLand,
                        onValueChange = onTotalLandChange,
                        min = 0.0,
                        size = InputSize.Default,
                        placeholder = "০",
                    )
                }

                Field(modifier = Modifier.weight(1.25f)) {
                    FieldLabel(text = "জমির একক")
                    Select(
                        options = areaOptions,
                        selected = input.unit,
                        onSelect = onUnitChange,
                        sheetTitle = "জমির একক নির্বাচন করুন",
                        searchable = true,
                    )
                }
            }

            Separator()

            Text(
                text = "খতিয়ানের অংশ / হিস্যা (১৬ আনা = ১ পূর্ণ অংশ)",
                style = typography.labelMedium,
                color = colors.mutedForeground,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
            ) {
                ShareIntField(
                    label = "আনা (০-১৬)",
                    value = input.anna,
                    max = 16,
                    onValueChange = { onShareFieldChange(KhatianShareField.ANNA, it) },
                    modifier = Modifier.weight(1f),
                )
                ShareIntField(
                    label = "গণ্ডা (০-১৯)",
                    value = input.gonda,
                    max = 19,
                    onValueChange = { onShareFieldChange(KhatianShareField.GONDA, it) },
                    modifier = Modifier.weight(1f),
                )
                ShareIntField(
                    label = "কড়া (০-৩)",
                    value = input.kora,
                    max = 3,
                    onValueChange = { onShareFieldChange(KhatianShareField.KORA, it) },
                    modifier = Modifier.weight(1f),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
            ) {
                ShareIntField(
                    label = "ক্রান্তি (০-২)",
                    value = input.kranti,
                    max = 2,
                    onValueChange = { onShareFieldChange(KhatianShareField.KRANTI, it) },
                    modifier = Modifier.weight(1f),
                )
                ShareIntField(
                    label = "তিল (০-১৯)",
                    value = input.til,
                    max = 19,
                    onValueChange = { onShareFieldChange(KhatianShareField.TIL, it) },
                    imeAction = ImeAction.Done,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        UnitKpiGrid(metrics = kpiMetrics)

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MmpRadius.shapeLg,
            color = colors.clay.copy(alpha = 0.08f),
            border = BorderStroke(1.dp, colors.clay.copy(alpha = 0.30f)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MmpSpacing.md),
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                Text(
                    text = "হিস্যা সারাংশ: ${result.annaDescription}",
                    style = typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.clay,
                )
                Text(
                    text = "নির্বাচিত এককে প্রাপ্য: ${UnitNumberFormatter.formatBnValue(result.ownerLandInSelectedUnit)} $selectedUnitLabel",
                    style = typography.bodyMedium,
                    color = colors.foreground,
                )
                UnitReportActionRow(
                    copyLabelBn = "রিপোর্ট কপি",
                    shareLabelBn = "শেয়ার",
                    onCopyClick = onCopyKhatianReport,
                    onShareClick = onShareKhatianReport,
                )
            }
        }
    }
}

@Composable
private fun ShareIntField(
    label: String,
    value: Int,
    max: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    imeAction: ImeAction = ImeAction.Next,
) {
    Field(modifier = modifier) {
        FieldLabel(text = label)
        BengaliNumericInput(
            value = value.toDouble(),
            onValueChange = { onValueChange(it.toInt().coerceIn(0, max)) },
            min = 0.0,
            max = max.toDouble(),
            integer = true,
            size = InputSize.Sm,
            placeholder = "০",
            hideZeroWhenBlurred = false,
            imeAction = imeAction,
        )
    }
}
