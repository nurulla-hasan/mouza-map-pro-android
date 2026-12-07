package com.mouzamappro.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme

/**
 * Standard Bengali-friendly outlined text field backed by Compose's state-based `TextFieldState`
 * with external label, helper text, and inline destructive error message.
 */
@Composable
fun MmpTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    helperText: String? = null,
    errorText: String? = null,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else 5,
    textStyle: TextStyle = MmpTheme.typography.bodyMedium,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    suffix: (@Composable () -> Unit)? = null,
    inputTransformation: InputTransformation? = null,
    outputTransformation: OutputTransformation? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onKeyboardAction: KeyboardActionHandler? = null,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val isError = !errorText.isNullOrBlank()

    val textFieldState = rememberTextFieldState(initialText = value)
    val latestOnValueChange by rememberUpdatedState(onValueChange)
    val latestValue by rememberUpdatedState(value)

    LaunchedEffect(value) {
        if (textFieldState.text.toString() != value) {
            textFieldState.setTextAndPlaceCursorAtEnd(value)
        }
    }

    LaunchedEffect(textFieldState) {
        snapshotFlow { textFieldState.text.toString() }.collect { current ->
            if (current != latestValue) {
                latestOnValueChange(current)
            }
        }
    }

    val lineLimits = if (singleLine) {
        TextFieldLineLimits.SingleLine
    } else {
        TextFieldLineLimits.MultiLine(minHeightInLines = minLines, maxHeightInLines = maxLines)
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
    ) {
        if (!label.isNullOrBlank()) {
            Text(
                text = label,
                style = typography.labelMedium,
                color = if (isError) colors.destructive else colors.foreground,
            )
        }

        OutlinedTextField(
            state = textFieldState,
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 44.dp),
            enabled = enabled,
            readOnly = readOnly,
            textStyle = textStyle.copy(color = colors.foreground),
            placeholder = if (!placeholder.isNullOrBlank()) {
                {
                    Text(
                        text = placeholder,
                        style = textStyle,
                        color = colors.mutedForeground,
                    )
                }
            } else {
                null
            },
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            suffix = suffix,
            isError = isError,
            inputTransformation = inputTransformation,
            outputTransformation = outputTransformation,
            keyboardOptions = keyboardOptions,
            onKeyboardAction = onKeyboardAction,
            lineLimits = lineLimits,
            shape = MmpRadius.shapeMd,
            contentPadding = OutlinedTextFieldDefaults.contentPadding(
                start = 14.dp,
                top = 10.dp,
                end = 14.dp,
                bottom = 10.dp,
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = colors.card,
                unfocusedContainerColor = colors.card,
                disabledContainerColor = colors.muted,
                errorContainerColor = colors.card,
                focusedBorderColor = colors.ring,
                unfocusedBorderColor = colors.input,
                disabledBorderColor = colors.border,
                errorBorderColor = colors.destructive,
                focusedTextColor = colors.foreground,
                unfocusedTextColor = colors.foreground,
                disabledTextColor = colors.mutedForeground,
                errorTextColor = colors.foreground,
                cursorColor = colors.primary,
                errorCursorColor = colors.destructive,
                focusedLeadingIconColor = colors.mutedForeground,
                unfocusedLeadingIconColor = colors.mutedForeground,
                focusedTrailingIconColor = colors.mutedForeground,
                unfocusedTrailingIconColor = colors.mutedForeground,
            ),
        )

        val supportingMessage = errorText?.takeIf { it.isNotBlank() }
            ?: helperText?.takeIf { it.isNotBlank() }
        if (supportingMessage != null) {
            Text(
                text = supportingMessage,
                style = typography.labelMedium,
                color = if (isError) colors.destructive else colors.mutedForeground,
            )
        }
    }
}
