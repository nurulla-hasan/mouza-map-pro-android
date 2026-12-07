package com.mouzamappro.core.designsystem.component

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.mouzamappro.core.designsystem.theme.MmpTheme

/**
 * Numeric input accepting both Bengali (`০-৯`) and ASCII (`0-9`) digits seamlessly.
 * Uses `InputTransformation` + `OutputTransformation` to emit normalized ASCII numeric strings
 * while rendering Bengali digits in `GeistMono` tabular numerals (`tnum`).
 */
@Composable
fun MmpBengaliNumericField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    onParsedValueChange: ((Double?) -> Unit)? = null,
    label: String? = null,
    placeholder: String? = "০",
    unitLabel: String? = null,
    helperText: String? = null,
    errorText: String? = null,
    allowDecimal: Boolean = true,
    allowNegative: Boolean = false,
    displayBengaliDigits: Boolean = true,
    enabled: Boolean = true,
    imeAction: ImeAction = ImeAction.Next,
    onKeyboardAction: KeyboardActionHandler? = null,
) {
    val normalizedValue = remember(value) {
        BengaliNumberFormatter.bengaliToAsciiDigits(value)
    }

    val numericInputTransformation = remember(allowDecimal, allowNegative) {
        InputTransformation {
            val current = asCharSequence().toString()
            val normalized = BengaliNumberFormatter.normalizeNumericInput(
                raw = current,
                allowDecimal = allowDecimal,
                allowNegative = allowNegative,
            )
            if (normalized == null) {
                revertAllChanges()
            } else if (normalized != current) {
                replace(0, length, normalized)
            }
        }
    }

    val bengaliOutputTransformation = remember(displayBengaliDigits) {
        if (displayBengaliDigits) BengaliDigitsOutputTransformation else null
    }

    MmpTextField(
        value = normalizedValue,
        onValueChange = { normalized ->
            onValueChange(normalized)
            onParsedValueChange?.invoke(
                BengaliNumberFormatter.parseDoubleOrNull(
                    raw = normalized,
                    allowNegative = allowNegative,
                ),
            )
        },
        modifier = modifier,
        label = label,
        placeholder = placeholder,
        helperText = helperText,
        errorText = errorText,
        enabled = enabled,
        singleLine = true,
        textStyle = MmpTheme.typography.monoValue,
        suffix = if (!unitLabel.isNullOrBlank()) {
            {
                Text(
                    text = unitLabel,
                    style = MmpTheme.typography.labelMedium,
                    color = MmpTheme.colors.mutedForeground,
                )
            }
        } else {
            null
        },
        inputTransformation = numericInputTransformation,
        outputTransformation = bengaliOutputTransformation,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (allowDecimal) KeyboardType.Decimal else KeyboardType.Number,
            imeAction = imeAction,
        ),
        onKeyboardAction = onKeyboardAction,
    )
}

private val BengaliDigitsOutputTransformation = OutputTransformation {
    for (index in 0 until length) {
        val ch = charAt(index)
        if (ch in '0'..'9') {
            replace(index, index + 1, BengaliNumberFormatter.toBengaliDigits(ch.toString()))
        }
    }
}
