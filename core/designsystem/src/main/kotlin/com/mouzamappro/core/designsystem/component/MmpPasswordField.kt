package com.mouzamappro.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme

/**
 * Secure password field using Material 3 `OutlinedSecureTextField`, accessible `48.dp` visibility toggle,
 * and optional validation/strength hint slot.
 */
@Composable
fun MmpPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = "পাসওয়ার্ড",
    placeholder: String? = "পাসওয়ার্ড লিখুন",
    helperText: String? = null,
    errorText: String? = null,
    enabled: Boolean = true,
    imeAction: ImeAction = ImeAction.Done,
    onKeyboardAction: KeyboardActionHandler? = null,
    validationSlot: (@Composable () -> Unit)? = null,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val isError = !errorText.isNullOrBlank()
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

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

        OutlinedSecureTextField(
            state = textFieldState,
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 44.dp),
            enabled = enabled,
            textStyle = typography.bodyMedium.copy(color = colors.foreground),
            placeholder = if (!placeholder.isNullOrBlank()) {
                {
                    Text(
                        text = placeholder,
                        style = typography.bodyMedium,
                        color = colors.mutedForeground,
                    )
                }
            } else {
                null
            },
            trailingIcon = {
                IconButton(
                    onClick = { passwordVisible = !passwordVisible },
                    enabled = enabled,
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(
                        imageVector = if (passwordVisible) {
                            Icons.Outlined.VisibilityOff
                        } else {
                            Icons.Outlined.Visibility
                        },
                        contentDescription = if (passwordVisible) {
                            "পাসওয়ার্ড লুকান"
                        } else {
                            "পাসওয়ার্ড দেখুন"
                        },
                        tint = colors.mutedForeground,
                        modifier = Modifier.size(18.dp),
                    )
                }
            },
            isError = isError,
            textObfuscationMode = if (passwordVisible) {
                TextObfuscationMode.Visible
            } else {
                TextObfuscationMode.RevealLastTyped
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = imeAction,
            ),
            onKeyboardAction = onKeyboardAction,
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

        if (validationSlot != null) {
            validationSlot()
        }
    }
}
