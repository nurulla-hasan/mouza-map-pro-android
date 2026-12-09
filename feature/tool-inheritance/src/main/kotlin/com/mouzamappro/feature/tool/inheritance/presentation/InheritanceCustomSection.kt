package com.mouzamappro.feature.tool.inheritance.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.common.BengaliNumericInput
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Button
import com.mouzamappro.core.designsystem.ui.ButtonSize
import com.mouzamappro.core.designsystem.ui.ButtonVariant
import com.mouzamappro.core.designsystem.ui.Card
import com.mouzamappro.core.designsystem.ui.CardContent
import com.mouzamappro.core.designsystem.ui.CardDescription
import com.mouzamappro.core.designsystem.ui.CardHeader
import com.mouzamappro.core.designsystem.ui.CardSize
import com.mouzamappro.core.designsystem.ui.CardTitle
import com.mouzamappro.core.designsystem.ui.Field
import com.mouzamappro.core.designsystem.ui.FieldLabel
import com.mouzamappro.core.designsystem.ui.Input
import com.mouzamappro.core.designsystem.ui.InputSize
import com.mouzamappro.core.designsystem.ui.Separator
import com.mouzamappro.feature.tool.inheritance.engine.CustomInput
import com.mouzamappro.feature.tool.inheritance.engine.CustomPartner
import com.mouzamappro.feature.tool.inheritance.engine.InheritanceNumberFormatter

/** Input section for custom proportional ratio land distribution. */
@Composable
internal fun InheritanceCustomSection(
    input: CustomInput,
    onAddPartner: () -> Unit,
    onRemovePartner: (String) -> Unit,
    onPartnerNameChange: (String, String) -> Unit,
    onPartnerRatioChange: (String, Double) -> Unit,
    onSetEqualPreset: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val accentColor = MmpTheme.colors.plum

    Card(
        modifier = modifier.fillMaxWidth(),
        size = CardSize.Default,
    ) {
        CardHeader {
            CardTitle(text = "সাধারণ অনুপাতিক বণ্টন")
            CardDescription(text = "অংশীদারদের নিজস্ব অনুপাত বা অংশ লিখে যেকোনো পরিমাণ জমি বণ্টন করুন")
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            listOf(2, 3, 4).forEach { count ->
                CompactPresetChip(
                    label = "${InheritanceNumberFormatter.toBnDigits(count)} জন সমান",
                    selected = input.partners.size == count && input.partners.all { it.ratio == 1.0 },
                    accentColor = accentColor,
                    onClick = { onSetEqualPreset(count) },
                )
            }
            Button(
                text = "অংশীদার যোগ",
                onClick = onAddPartner,
                variant = ButtonVariant.Default,
                size = ButtonSize.Sm,
                leadingIcon = Icons.Rounded.Add,
            )
        }

        Separator()

        CardContent {
            input.partners.forEachIndexed { index, partner ->
                CustomPartnerCard(
                    index = index,
                    partner = partner,
                    canRemove = input.partners.size > 1,
                    isLast = index == input.partners.lastIndex,
                    onRemove = { onRemovePartner(partner.id) },
                    onNameChange = { onPartnerNameChange(partner.id, it) },
                    onRatioChange = { onPartnerRatioChange(partner.id, it) },
                )
            }
        }
    }
}

@Composable
private fun CustomPartnerCard(
    index: Int,
    partner: CustomPartner,
    canRemove: Boolean,
    isLast: Boolean,
    onRemove: () -> Unit,
    onNameChange: (String) -> Unit,
    onRatioChange: (Double) -> Unit,
) {
    val colors = MmpTheme.colors

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MmpRadius.shapeMd,
        color = colors.muted.copy(alpha = 0.25f),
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
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                verticalAlignment = Alignment.Bottom,
            ) {
                Field(modifier = Modifier.weight(1f)) {
                    FieldLabel(text = "অংশীদারের নাম")
                    Input(
                        value = partner.name,
                        onValueChange = onNameChange,
                        size = InputSize.Default,
                        placeholder = "অংশীদার ${InheritanceNumberFormatter.toBnDigits(index + 1)}",
                    )
                }

                if (canRemove) {
                    Button(
                        text = "মুছুন",
                        onClick = onRemove,
                        variant = ButtonVariant.Destructive,
                        size = ButtonSize.Sm,
                        leadingIcon = Icons.Outlined.DeleteOutline,
                    )
                }
            }

            Field {
                FieldLabel(text = "অনুপাত / অংশ")
                BengaliNumericInput(
                    value = partner.ratio,
                    onValueChange = onRatioChange,
                    min = 0.0,
                    size = InputSize.Default,
                    placeholder = "১",
                    hideZeroWhenBlurred = true,
                    imeAction = if (isLast) ImeAction.Done else ImeAction.Next,
                )
            }
        }
    }
}
