package com.mouzamappro.core.designsystem.common

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Input
import com.mouzamappro.core.designsystem.ui.InputSize
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop

/**
 * Debounced search input built on `ui.Input` with `300ms` debounce and a `48.dp` clear button,
 * matching `new/web/src/components/common/search-input.tsx`.
 */
@OptIn(FlowPreview::class)
@Composable
fun SearchInput(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "খুঁজুন...",
    debounceMs: Long = 300L,
    enabled: Boolean = true,
    size: InputSize = InputSize.Default,
    onSearchSubmit: ((String) -> Unit)? = null,
) {
    val state = rememberTextFieldState(initialText = value)
    val latestOnValueChange by rememberUpdatedState(onValueChange)
    val latestOnSubmit by rememberUpdatedState(onSearchSubmit)

    LaunchedEffect(value) {
        if (state.text.toString() != value) {
            state.edit { replace(0, length, value) }
        }
    }

    LaunchedEffect(state, debounceMs) {
        snapshotFlow { state.text.toString() }
            .distinctUntilChanged()
            .drop(1)
            .debounce(debounceMs.coerceAtLeast(0L))
            .collect { query ->
                if (query != value) {
                    latestOnValueChange(query)
                }
            }
    }

    val currentText = state.text.toString()

    Input(
        state = state,
        modifier = modifier,
        size = size,
        placeholder = placeholder,
        enabled = enabled,
        startIcon = Icons.Rounded.Search,
        endIcon = if (currentText.isNotEmpty()) {
            {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(MmpRadius.shapeSm)
                        .clickable(
                            enabled = enabled,
                            role = Role.Button,
                            onClick = {
                                state.edit { replace(0, length, "") }
                                latestOnValueChange("")
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "সার্চ মুছুন",
                        tint = MmpTheme.colors.mutedForeground,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        } else {
            null
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Search,
        ),
        onKeyboardAction = KeyboardActionHandler {
            val query = state.text.toString()
            latestOnValueChange(query)
            latestOnSubmit?.invoke(query)
        },
    )
}
