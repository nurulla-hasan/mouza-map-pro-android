package com.mouzamappro.core.designsystem.common

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Input
import com.mouzamappro.core.designsystem.ui.InputSize

/**
 * Bengali-aware numeric input built on `ui.Input` and `GeistMono` tabular numerals,
 * matching `new/web/src/components/common/bengali-numeric-input.tsx`:
 * - Normalizes `০-৯` and `0-9` digits seamlessly
 * - Preserves live user typing in a local draft while focused
 * - Hides `0` when blurred if [hideZeroWhenBlurred] is true
 */
@Composable
fun BengaliNumericInput(
    value: Double,
    onValueChange: (Double) -> Unit,
    modifier: Modifier = Modifier,
    min: Double = 0.0,
    max: Double? = null,
    integer: Boolean = false,
    size: InputSize = InputSize.Lg,
    placeholder: String? = null,
    hideZeroWhenBlurred: Boolean = true,
    displayBengaliDigits: Boolean = true,
    suffix: String? = null,
    startIcon: ImageVector? = null,
    enabled: Boolean = true,
    isError: Boolean = false,
    imeAction: ImeAction = ImeAction.Next,
) {
    var focused by remember { mutableStateOf(false) }
    var draft by remember { mutableStateOf("") }

    val displayValue = if (focused) {
        draft
    } else {
        BengaliNumberFormatter.formatBlurDisplay(
            value = value,
            integer = integer,
            hideZeroWhenBlurred = hideZeroWhenBlurred,
            useBengaliDigits = displayBengaliDigits,
        )
    }

    Input(
        value = displayValue,
        onValueChange = { raw ->
            draft = raw
            val parsed = BengaliNumberFormatter.parseBnEnNumber(raw, integer = integer)
            onValueChange(BengaliNumberFormatter.clampNumericValue(parsed, min = min, max = max))
        },
        modifier = modifier.onFocusChanged { focusState ->
            val nowFocused = focusState.isFocused
            if (nowFocused && !focused) {
                draft = BengaliNumberFormatter.formatBlurDisplay(
                    value = value,
                    integer = integer,
                    hideZeroWhenBlurred = hideZeroWhenBlurred,
                    useBengaliDigits = displayBengaliDigits,
                )
            }
            focused = nowFocused
        },
        size = size,
        placeholder = placeholder,
        enabled = enabled,
        isError = isError,
        startIcon = startIcon,
        suffix = suffix,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (integer) KeyboardType.Number else KeyboardType.Decimal,
            imeAction = imeAction,
        ),
        textStyle = MmpTheme.typography.monoValue,
    )
}
