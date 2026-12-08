package com.mouzamappro.core.designsystem.common

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.mouzamappro.core.designsystem.ui.Button
import com.mouzamappro.core.designsystem.ui.ButtonSize
import com.mouzamappro.core.designsystem.ui.ButtonVariant
import com.mouzamappro.core.designsystem.ui.Input
import com.mouzamappro.core.designsystem.ui.InputSize

/**
 * Password field built on `ui.Input` with a `48.dp` accessible visibility toggle.
 */
@Composable
fun PasswordInput(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    size: InputSize = InputSize.Default,
    placeholder: String = "পাসওয়ার্ড লিখুন",
    enabled: Boolean = true,
    isError: Boolean = false,
    showStartIcon: Boolean = true,
    imeAction: ImeAction = ImeAction.Done,
    onKeyboardAction: KeyboardActionHandler? = null,
) {
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    val maskTransformation = remember(passwordVisible) {
        if (passwordVisible) {
            null
        } else {
            OutputTransformation {
                if (length > 0) {
                    replace(0, length, "•".repeat(length))
                }
            }
        }
    }

    Input(
        state = state,
        modifier = modifier,
        size = size,
        placeholder = placeholder,
        enabled = enabled,
        isError = isError,
        startIcon = if (showStartIcon) Icons.Outlined.Lock else null,
        endIcon = {
            Button(
                icon = if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                contentDescription = if (passwordVisible) "পাসওয়ার্ড লুকান" else "পাসওয়ার্ড দেখুন",
                onClick = { passwordVisible = !passwordVisible },
                variant = ButtonVariant.Ghost,
                size = ButtonSize.Icon,
                enabled = enabled,
            )
        },
        outputTransformation = maskTransformation,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = imeAction,
        ),
        onKeyboardAction = onKeyboardAction,
    )
}

/**
 * String-backed convenience overload for [PasswordInput].
 */
@Composable
fun PasswordInput(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    size: InputSize = InputSize.Default,
    placeholder: String = "পাসওয়ার্ড লিখুন",
    enabled: Boolean = true,
    isError: Boolean = false,
    showStartIcon: Boolean = true,
    imeAction: ImeAction = ImeAction.Done,
    onKeyboardAction: KeyboardActionHandler? = null,
) {
    val state = rememberTextFieldState(initialText = value)

    LaunchedEffect(value) {
        if (state.text.toString() != value) {
            state.edit { replace(0, length, value) }
        }
    }

    LaunchedEffect(state) {
        snapshotFlow { state.text.toString() }.collect { next ->
            if (next != value) {
                onValueChange(next)
            }
        }
    }

    PasswordInput(
        state = state,
        modifier = modifier,
        size = size,
        placeholder = placeholder,
        enabled = enabled,
        isError = isError,
        showStartIcon = showStartIcon,
        imeAction = imeAction,
        onKeyboardAction = onKeyboardAction,
    )
}
