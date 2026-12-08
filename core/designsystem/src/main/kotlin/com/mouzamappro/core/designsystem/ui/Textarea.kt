package com.mouzamappro.core.designsystem.ui

import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpTheme
import androidx.compose.material3.OutlinedTextField as MaterialOutlinedTextField

@Composable
fun Textarea(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    isError: Boolean = false,
    minLines: Int = 3,
    maxLines: Int = 6,
    inputTransformation: InputTransformation? = null,
    outputTransformation: OutputTransformation? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    textStyle: TextStyle = MmpTheme.typography.bodyLarge,
) {
    MaterialOutlinedTextField(
        state = state,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 96.dp),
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
        isError = isError,
        inputTransformation = inputTransformation,
        outputTransformation = outputTransformation,
        keyboardOptions = keyboardOptions,
        lineLimits = TextFieldLineLimits.MultiLine(
            minHeightInLines = minLines,
            maxHeightInLines = maxLines,
        ),
        shape = MmpRadius.shapeMd,
        colors = inputFieldColors(),
    )
}

@Composable
fun Textarea(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    isError: Boolean = false,
    minLines: Int = 3,
    maxLines: Int = 6,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    textStyle: TextStyle = MmpTheme.typography.bodyLarge,
) {
    MaterialOutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 96.dp),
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
        isError = isError,
        keyboardOptions = keyboardOptions,
        minLines = minLines,
        maxLines = maxLines,
        shape = MmpRadius.shapeMd,
        colors = inputFieldColors(),
    )
}
