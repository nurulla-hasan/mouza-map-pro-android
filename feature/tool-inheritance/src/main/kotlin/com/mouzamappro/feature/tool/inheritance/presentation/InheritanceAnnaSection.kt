package com.mouzamappro.feature.tool.inheritance.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.common.BengaliNumericInput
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
import com.mouzamappro.feature.tool.inheritance.engine.AnnaInput
import com.mouzamappro.feature.tool.inheritance.engine.AnnaPartner
import com.mouzamappro.feature.tool.inheritance.engine.InheritanceConstants
import com.mouzamappro.feature.tool.inheritance.engine.InheritanceNumberFormatter

/** Input section for 16-Anna Khatian share distribution (Anna, Gonda, Kora, Kranti, Til). */
@Composable
internal fun InheritanceAnnaSection(
    input: AnnaInput,
    totalTil: Int,
    onAddPartner: () -> Unit,
    onRemovePartner: (String) -> Unit,
    onPartnerNameChange: (String, String) -> Unit,
    onPartnerPartChange: (String, AnnaSharePartField, Int) -> Unit,
    onSetEqualPreset: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val accentColor = colors.clay

    val isExact16 = totalTil == InheritanceConstants.TOTAL_TIL_IN_16_ANNA
    val isOver16 = totalTil > InheritanceConstants.TOTAL_TIL_IN_16_ANNA
    val totalAnnaApproxBn = InheritanceNumberFormatter.formatBnNumber(
        value = totalTil.toDouble() / InheritanceConstants.TIL_PER_ANNA.toDouble(),
        minDecimals = 0,
        maxDecimals = 2,
    )
    val statusSuffixBn = when {
        isExact16 -> " (পূর্ণ)"
        isOver16 -> " (বেশি)"
        else -> " (অবশিষ্ট আছে)"
    }
    val statusBadgeVariant = when {
        isExact16 -> BadgeVariant.Primary
        isOver16 -> BadgeVariant.Destructive
        else -> BadgeVariant.Clay
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MmpRadius.shapeLg,
            color = accentColor.copy(alpha = 0.08f),
            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.28f)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MmpSpacing.md),
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "খতিয়ানের ১৬ আনা হিস্যা সূত্র",
                        style = typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.foreground,
                    )
                }
                Text(
                    text = "১ আনা = ২০ গণ্ডা = ৪,৮০০ তিল | ১ গণ্ডা = ৪ কড়া = ২৪০ তিল | ১ কড়া = ৩ ক্রান্তি = ৬০ তিল | ১ ক্রান্তি = ২০ তিল | ১৬ আনা = ৭৬,৮০০ তিল",
                    style = typography.bodyMedium,
                    color = colors.mutedForeground,
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            size = CardSize.Default,
        ) {
            CardHeader {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CardTitle(
                        text = "খতিয়ান অংশীদার ও হিস্যা এন্ট্রি",
                        modifier = Modifier.weight(1f),
                    )
                    Badge(
                        text = "মোট: $totalAnnaApproxBn / ১৬ আনা$statusSuffixBn",
                        variant = statusBadgeVariant,
                        size = BadgeSize.Sm,
                    )
                }
                CardDescription(text = "খতিয়ানে উল্লেখিত আনা, গণ্ডা, কড়া, ক্রান্তি ও তিলের পরিমাপ বসান")
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CompactPresetChip(
                    label = "২ জন (৮ আনা করে)",
                    selected = input.partners.size == 2 && input.partners.all {
                        it.anna == 8 && it.gonda == 0 && it.kora == 0 && it.kranti == 0 && it.til == 0
                    },
                    accentColor = accentColor,
                    onClick = { onSetEqualPreset(2) },
                )
                CompactPresetChip(
                    label = "৪ জন (৪ আনা করে)",
                    selected = input.partners.size == 4 && input.partners.all {
                        it.anna == 4 && it.gonda == 0 && it.kora == 0 && it.kranti == 0 && it.til == 0
                    },
                    accentColor = accentColor,
                    onClick = { onSetEqualPreset(4) },
                )
                Button(
                    text = "অংশীদার যোগ",
                    onClick = onAddPartner,
                    variant = ButtonVariant.Clay,
                    size = ButtonSize.Sm,
                    leadingIcon = Icons.Rounded.Add,
                )
            }

            Separator()

            CardContent {
                input.partners.forEachIndexed { index, partner ->
                    AnnaPartnerCard(
                        index = index,
                        partner = partner,
                        canRemove = input.partners.size > 1,
                        onRemove = { onRemovePartner(partner.id) },
                        onNameChange = { onPartnerNameChange(partner.id, it) },
                        onPartChange = { field, value -> onPartnerPartChange(partner.id, field, value) },
                    )
                }
            }
        }
    }
}

@Composable
private fun AnnaPartnerCard(
    index: Int,
    partner: AnnaPartner,
    canRemove: Boolean,
    onRemove: () -> Unit,
    onNameChange: (String) -> Unit,
    onPartChange: (AnnaSharePartField, Int) -> Unit,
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
            ) {
                AnnaPartIntField(
                    field = AnnaSharePartField.ANNA,
                    value = partner.anna,
                    onValueChange = { onPartChange(AnnaSharePartField.ANNA, it) },
                    modifier = Modifier.weight(1f),
                )
                AnnaPartIntField(
                    field = AnnaSharePartField.GONDA,
                    value = partner.gonda,
                    onValueChange = { onPartChange(AnnaSharePartField.GONDA, it) },
                    modifier = Modifier.weight(1f),
                )
                AnnaPartIntField(
                    field = AnnaSharePartField.KORA,
                    value = partner.kora,
                    onValueChange = { onPartChange(AnnaSharePartField.KORA, it) },
                    modifier = Modifier.weight(1f),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
            ) {
                AnnaPartIntField(
                    field = AnnaSharePartField.KRANTI,
                    value = partner.kranti,
                    onValueChange = { onPartChange(AnnaSharePartField.KRANTI, it) },
                    modifier = Modifier.weight(1f),
                )
                AnnaPartIntField(
                    field = AnnaSharePartField.TIL,
                    value = partner.til,
                    onValueChange = { onPartChange(AnnaSharePartField.TIL, it) },
                    imeAction = ImeAction.Done,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun AnnaPartIntField(
    field: AnnaSharePartField,
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    imeAction: ImeAction = ImeAction.Next,
) {
    Field(modifier = modifier) {
        FieldLabel(text = field.labelBn)
        BengaliNumericInput(
            value = value.toDouble(),
            onValueChange = { onValueChange(it.toInt().coerceIn(0, field.max)) },
            min = 0.0,
            max = field.max.toDouble(),
            integer = true,
            size = InputSize.Default,
            placeholder = "০",
            hideZeroWhenBlurred = false,
            imeAction = imeAction,
        )
    }
}
