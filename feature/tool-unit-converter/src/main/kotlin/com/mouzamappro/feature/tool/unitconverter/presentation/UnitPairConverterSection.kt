package com.mouzamappro.feature.tool.unitconverter.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.common.BengaliNumericInput
import com.mouzamappro.core.designsystem.icon.MmpIcons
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
import com.mouzamappro.feature.tool.unitconverter.engine.LENGTH_UNITS
import com.mouzamappro.feature.tool.unitconverter.engine.LENGTH_UNIT_LIST
import com.mouzamappro.feature.tool.unitconverter.engine.LengthUnitKey
import com.mouzamappro.feature.tool.unitconverter.engine.MultiplierStepResult
import com.mouzamappro.feature.tool.unitconverter.engine.UnitCategory
import com.mouzamappro.feature.tool.unitconverter.engine.UnitNumberFormatter

@Composable
internal fun UnitPairConverterSection(
    category: UnitCategory,
    amount: Double,
    fromAreaUnit: AreaUnitKey,
    toAreaUnit: AreaUnitKey,
    fromLengthUnit: LengthUnitKey,
    toLengthUnit: LengthUnitKey,
    pairResult: Double,
    pairSteps: List<MultiplierStepResult>,
    onCategoryChange: (UnitCategory) -> Unit,
    onAmountChange: (Double) -> Unit,
    onFromAreaUnitChange: (AreaUnitKey) -> Unit,
    onToAreaUnitChange: (AreaUnitKey) -> Unit,
    onFromLengthUnitChange: (LengthUnitKey) -> Unit,
    onToLengthUnitChange: (LengthUnitKey) -> Unit,
    onSwapUnits: () -> Unit,
    onCopyPairResult: () -> Unit,
    onSharePairReport: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    val areaOptions = remember {
        AREA_UNIT_LIST.map { SelectOption(value = it.key, label = it.labelBn, subtitle = it.descriptionBn) }
    }
    val lengthOptions = remember {
        LENGTH_UNIT_LIST.map { SelectOption(value = it.key, label = it.labelBn, subtitle = it.descriptionBn) }
    }

    val (fromLabelBn, toLabelBn) = when (category) {
        UnitCategory.AREA -> (AREA_UNITS[fromAreaUnit]?.labelBn ?: "") to (AREA_UNITS[toAreaUnit]?.labelBn ?: "")
        UnitCategory.LENGTH -> (LENGTH_UNITS[fromLengthUnit]?.labelBn ?: "") to (LENGTH_UNITS[toLengthUnit]?.labelBn ?: "")
    }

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
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
            ) {
                UnitCategory.entries.forEach { cat ->
                    CompactPillChip(
                        label = cat.labelBn,
                        selected = category == cat,
                        accentColor = colors.blueprint,
                        onClick = { onCategoryChange(cat) },
                    )
                }
            }

            Field {
                FieldLabel(text = "রূপান্তরযোগ্য মান")
                BengaliNumericInput(
                    value = amount,
                    onValueChange = onAmountChange,
                    min = 0.0,
                    size = InputSize.Default,
                    placeholder = "০",
                    imeAction = ImeAction.Done,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                verticalAlignment = Alignment.Bottom,
            ) {
                Field(modifier = Modifier.weight(1f)) {
                    FieldLabel(text = "হতে")
                    when (category) {
                        UnitCategory.AREA -> Select(
                            options = areaOptions,
                            selected = fromAreaUnit,
                            onSelect = onFromAreaUnitChange,
                            sheetTitle = "উৎস ক্ষেত্রফল একক",
                            searchable = true,
                        )
                        UnitCategory.LENGTH -> Select(
                            options = lengthOptions,
                            selected = fromLengthUnit,
                            onSelect = onFromLengthUnitChange,
                            sheetTitle = "উৎস দৈর্ঘ্য একক",
                            searchable = true,
                        )
                    }
                }

                CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                    Surface(
                        onClick = onSwapUnits,
                        shape = MmpRadius.shapeMd,
                        color = colors.blueprint.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, colors.blueprint.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .padding(bottom = 2.dp)
                            .size(36.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = MmpIcons.ArrowLeftRight,
                                contentDescription = "একক অদল-বদল করুন",
                                tint = colors.blueprint,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }

                Field(modifier = Modifier.weight(1f)) {
                    FieldLabel(text = "পর্যন্ত")
                    when (category) {
                        UnitCategory.AREA -> Select(
                            options = areaOptions,
                            selected = toAreaUnit,
                            onSelect = onToAreaUnitChange,
                            sheetTitle = "গন্তব্য ক্ষেত্রফল একক",
                            searchable = true,
                        )
                        UnitCategory.LENGTH -> Select(
                            options = lengthOptions,
                            selected = toLengthUnit,
                            onSelect = onToLengthUnitChange,
                            sheetTitle = "গন্তব্য দৈর্ঘ্য একক",
                            searchable = true,
                        )
                    }
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MmpRadius.shapeLg,
            color = colors.blueprint.copy(alpha = 0.10f),
            border = BorderStroke(1.dp, colors.blueprint.copy(alpha = 0.35f)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MmpSpacing.md),
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                Text(
                    text = "${UnitNumberFormatter.formatBnValue(amount)} $fromLabelBn =",
                    style = typography.bodyMedium,
                    color = colors.mutedForeground,
                )
                Text(
                    text = "${UnitNumberFormatter.formatBnValue(pairResult)} $toLabelBn",
                    style = typography.monoHeadline,
                    color = colors.blueprint,
                    fontWeight = FontWeight.SemiBold,
                )
                UnitReportActionRow(
                    copyLabelBn = "কপি",
                    shareLabelBn = "শেয়ার",
                    onCopyClick = onCopyPairResult,
                    onShareClick = onSharePairReport,
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            size = CardSize.Default,
        ) {
            Text(
                text = "দ্রুত গুণিতক তালিকা",
                style = typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.foreground,
            )
            Separator()
            Column(verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs)) {
                pairSteps.forEach { step ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = MmpSpacing.xs / 2),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${UnitNumberFormatter.toBnDigits(step.multiple)} $fromLabelBn",
                            style = typography.bodyMedium,
                            color = colors.mutedForeground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = "${step.formattedBn} $toLabelBn",
                            style = typography.monoValue,
                            color = colors.foreground,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
