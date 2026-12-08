package com.mouzamappro.core.designsystem.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpTheme

enum class InputSize(val minHeight: Dp) {
    Sm(34.dp),
    Default(40.dp),
    Lg(44.dp),
    Xl(48.dp),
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
    textStyle: TextStyle = MmpTheme.typography.bodyMedium,
) {
    val colors = MmpTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val effectiveTextStyle = textStyle.copy(
        color = if (enabled) colors.foreground else colors.mutedForeground,
    )

    BasicTextField(
        state = state,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        readOnly = readOnly,
        textStyle = effectiveTextStyle,
        inputTransformation = inputTransformation,
        outputTransformation = outputTransformation,
        keyboardOptions = keyboardOptions,
        onKeyboardAction = onKeyboardAction,
        lineLimits = TextFieldLineLimits.SingleLine,
        interactionSource = interactionSource,
        cursorBrush = SolidColor(if (isError) colors.destructive else colors.primary),
        decorator = TextFieldDecorator { innerTextField ->
            InputDecoratorContainer(
                size = size,
                isEmpty = state.text.isEmpty(),
                placeholder = placeholder,
                enabled = enabled,
                isFocused = isFocused,
                isError = isError,
                startIcon = startIcon,
                endIcon = endIcon,
                suffix = suffix,
                textStyle = textStyle,
                innerTextField = innerTextField,
            )
        },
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
    textStyle: TextStyle = MmpTheme.typography.bodyMedium,
) {
    val colors = MmpTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val effectiveTextStyle = textStyle.copy(
        color = if (enabled) colors.foreground else colors.mutedForeground,
    )

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        readOnly = readOnly,
        textStyle = effectiveTextStyle,
        keyboardOptions = keyboardOptions,
        singleLine = true,
        interactionSource = interactionSource,
        cursorBrush = SolidColor(if (isError) colors.destructive else colors.primary),
        decorationBox = { innerTextField ->
            InputDecoratorContainer(
                size = size,
                isEmpty = value.isEmpty(),
                placeholder = placeholder,
                enabled = enabled,
                isFocused = isFocused,
                isError = isError,
                startIcon = startIcon,
                endIcon = endIcon,
                suffix = suffix,
                textStyle = textStyle,
                innerTextField = innerTextField,
            )
        },
    )
}

@Composable
private fun InputDecoratorContainer(
    size: InputSize,
    isEmpty: Boolean,
    placeholder: String?,
    enabled: Boolean,
    isFocused: Boolean,
    isError: Boolean,
    startIcon: ImageVector?,
    endIcon: (@Composable () -> Unit)?,
    suffix: String?,
    textStyle: TextStyle,
    innerTextField: @Composable () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    val containerColor = when {
        !enabled -> colors.muted.copy(alpha = 0.55f)
        isError -> colors.destructive.copy(alpha = 0.04f)
        else -> colors.card
    }
    val borderColor = when {
        !enabled -> colors.border.copy(alpha = 0.50f)
        isError -> colors.destructive
        isFocused -> colors.ring
        else -> colors.input
    }
    val borderWidth = if (isError || isFocused) 1.5.dp else 1.dp

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = size.minHeight),
        shape = MmpRadius.shapeMd,
        color = containerColor,
        border = BorderStroke(borderWidth, borderColor),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 12.dp,
                    end = if (endIcon != null) 4.dp else 12.dp,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (startIcon != null) {
                Icon(
                    imageVector = startIcon,
                    contentDescription = null,
                    tint = if (isFocused) colors.primary else colors.mutedForeground,
                    modifier = Modifier.size(18.dp),
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 6.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (isEmpty && placeholder != null) {
                    Text(
                        text = placeholder,
                        style = textStyle,
                        color = colors.mutedForeground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                innerTextField()
            }

            if (suffix != null) {
                Text(
                    text = suffix,
                    style = typography.labelMedium,
                    color = colors.mutedForeground,
                    maxLines = 1,
                )
            }

            if (endIcon != null) {
                endIcon()
            }
        }
    }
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
