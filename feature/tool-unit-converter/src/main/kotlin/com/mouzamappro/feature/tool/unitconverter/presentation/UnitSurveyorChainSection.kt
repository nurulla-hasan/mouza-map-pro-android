package com.mouzamappro.feature.tool.unitconverter.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.mouzamappro.feature.tool.unitconverter.engine.SurveyorChainInput
import com.mouzamappro.feature.tool.unitconverter.engine.SurveyorChainResult
import com.mouzamappro.feature.tool.unitconverter.engine.SurveyorChainUnitType
import com.mouzamappro.feature.tool.unitconverter.engine.UnitNumberFormatter

@Composable
internal fun UnitSurveyorChainSection(
    input: SurveyorChainInput,
    result: SurveyorChainResult,
    onUnitTypeChange: (SurveyorChainUnitType) -> Unit,
    onLengthChange: (Double) -> Unit,
    onWidthChange: (Double) -> Unit,
    onCopySurveyorReport: () -> Unit,
    onShareSurveyorReport: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    val kpiMetrics = listOf(
        UnitKpiMetric(
            labelBn = "মোট শতক",
            valueBn = UnitNumberFormatter.formatBnValue(result.shotok),
            unitSuffixBn = "শতক (Decimal)",
            accentColor = colors.plum,
        ),
        UnitKpiMetric(
            labelBn = "মোট কাঠা",
            valueBn = UnitNumberFormatter.formatBnValue(result.katha),
            unitSuffixBn = "প্রমিত কাঠা",
            accentColor = colors.primary,
        ),
        UnitKpiMetric(
            labelBn = "বর্গ লিংক",
            valueBn = UnitNumberFormatter.formatBnValue(result.totalSqLinks, 2),
            unitSuffixBn = "বর্গ লিংক (কড়ি)",
            accentColor = colors.blueprint,
        ),
        UnitKpiMetric(
            labelBn = "বর্গফুট",
            valueBn = UnitNumberFormatter.formatBnValue(result.totalSqFeet, 2),
            unitSuffixBn = "মোট বর্গফুট",
            accentColor = colors.clay,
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
            Text(
                text = "পরিমাপের মাধ্যম",
                style = typography.labelMedium,
                color = colors.mutedForeground,
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
            ) {
                SurveyorChainUnitType.entries.forEach { type ->
                    CompactPillChip(
                        label = type.buttonLabelBn,
                        selected = input.unitType == type,
                        accentColor = colors.plum,
                        onClick = { onUnitTypeChange(type) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                Field(modifier = Modifier.weight(1f)) {
                    FieldLabel(text = "গড় দৈর্ঘ্য (${input.unitType.unitLabelBn})")
                    BengaliNumericInput(
                        value = input.length,
                        onValueChange = onLengthChange,
                        min = 0.0,
                        size = InputSize.Default,
                        placeholder = "০",
                    )
                }
                Field(modifier = Modifier.weight(1f)) {
                    FieldLabel(text = "গড় প্রস্থ (${input.unitType.unitLabelBn})")
                    BengaliNumericInput(
                        value = input.width,
                        onValueChange = onWidthChange,
                        min = 0.0,
                        size = InputSize.Default,
                        placeholder = "০",
                        imeAction = ImeAction.Done,
                    )
                }
            }
        }

        UnitKpiGrid(metrics = kpiMetrics)

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MmpRadius.shapeLg,
            color = colors.plum.copy(alpha = 0.08f),
            border = BorderStroke(1.dp, colors.plum.copy(alpha = 0.30f)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MmpSpacing.md),
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                Text(
                    text = "গুন্টার চেইন পরিমাপ সারাংশ",
                    style = typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.plum,
                )
                Text(
                    text = "ছটাক: ${UnitNumberFormatter.formatBnValue(result.chhatak)} • বিঘা: ${UnitNumberFormatter.formatBnValue(result.bigha)} • একর: ${UnitNumberFormatter.formatBnValue(result.acre)}",
                    style = typography.bodyMedium,
                    color = colors.foreground,
                )
                UnitReportActionRow(
                    copyLabelBn = "রিপোর্ট কপি",
                    shareLabelBn = "শেয়ার",
                    onCopyClick = onCopySurveyorReport,
                    onShareClick = onShareSurveyorReport,
                )
            }
        }
    }
}
