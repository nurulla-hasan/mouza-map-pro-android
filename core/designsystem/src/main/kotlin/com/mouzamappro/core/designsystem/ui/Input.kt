package com.mouzamappro.core.designsystem.ui

import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpTheme
import androidx.compose.material3.OutlinedTextField as MaterialOutlinedTextField

enum class InputSize(val minHeight: Dp) {
    Default(48.dp),
    Lg(52.dp),
    Xl(56.dp),
}

@Composable
fun Input(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    size: InputSize = InputSize.Default,
    placeholder: String? = null,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    isError: Boolean = false,
    startIcon: ImageVector? = null,
    endIcon: (@Composable () -> Unit)? = null,
    suffix: String? = null,
    inputTransformation: InputTransformation? = null,
    outputTransformation: OutputTransformation? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onKeyboardAction: KeyboardActionHandler? = null,
    textStyle: TextStyle = MmpTheme.typography.bodyLarge,
) {
    MaterialOutlinedTextField(
        state = state,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = size.minHeight),
        enabled = enabled,
        readOnly = readOnly,
        textStyle = textStyle.copy(color = MmpTheme.colors.foreground),
        placeholder = placeholder?.let {
            {
                Text(
                    text = it,
                    style = MmpTheme.typography.bodyLarge,
                    color = MmpTheme.colors.mutedForeground,
                )
            }
        },
        leadingIcon = startIcon?.let { icon ->
            {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MmpTheme.colors.mutedForeground,
                    modifier = Modifier.size(18.dp),
                )
            }
        },
        trailingIcon = endIcon,
        suffix = suffix?.let {
            {
                Text(
                    text = it,
                    style = MmpTheme.typography.bodyMedium,
                    color = MmpTheme.colors.mutedForeground,
                )
            }
        },
        isError = isError,
        inputTransformation = inputTransformation,
        outputTransformation = outputTransformation,
        keyboardOptions = keyboardOptions,
        onKeyboardAction = onKeyboardAction,
        lineLimits = TextFieldLineLimits.SingleLine,
        shape = MmpRadius.shapeMd,
        colors = inputFieldColors(),
    )
}

@Composable
fun Input(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    size: InputSize = InputSize.Default,
    placeholder: String? = null,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    isError: Boolean = false,
    startIcon: ImageVector? = null,
    endIcon: (@Composable () -> Unit)? = null,
    suffix: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    textStyle: TextStyle = MmpTheme.typography.bodyLarge,
) {
    MaterialOutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = size.minHeight),
        enabled = enabled,
        readOnly = readOnly,
        textStyle = textStyle.copy(color = MmpTheme.colors.foreground),
        placeholder = placeholder?.let {
            {
                Text(
                    text = it,
                    style = MmpTheme.typography.bodyLarge,
                    color = MmpTheme.colors.mutedForeground,
                )
            }
        },
        leadingIcon = startIcon?.let { icon ->
            {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MmpTheme.colors.mutedForeground,
                    modifier = Modifier.size(18.dp),
                )
            }
        },
        trailingIcon = endIcon,
        suffix = suffix?.let {
            {
                Text(
                    text = it,
                    style = MmpTheme.typography.bodyMedium,
                    color = MmpTheme.colors.mutedForeground,
                )
            }
        },
        isError = isError,
        keyboardOptions = keyboardOptions,
        singleLine = true,
        shape = MmpRadius.shapeMd,
        colors = inputFieldColors(),
    )
}

@Composable
internal fun inputFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = MmpTheme.colors.foreground,
    unfocusedTextColor = MmpTheme.colors.foreground,
    disabledTextColor = MmpTheme.colors.mutedForeground,
    errorTextColor = MmpTheme.colors.foreground,
    focusedContainerColor = if (MmpTheme.colors.isDark) MmpTheme.colors.input.copy(alpha = 0.30f) else Color.Transparent,
    unfocusedContainerColor = if (MmpTheme.colors.isDark) MmpTheme.colors.input.copy(alpha = 0.30f) else Color.Transparent,
    disabledContainerColor = MmpTheme.colors.muted.copy(alpha = 0.50f),
    errorContainerColor = MmpTheme.colors.destructive.copy(alpha = 0.04f),
    cursorColor = MmpTheme.colors.primary,
    errorCursorColor = MmpTheme.colors.destructive,
    focusedBorderColor = MmpTheme.colors.ring,
    unfocusedBorderColor = MmpTheme.colors.input,
    disabledBorderColor = MmpTheme.colors.border.copy(alpha = 0.50f),
    errorBorderColor = MmpTheme.colors.destructive,
)
