package com.mouzamappro.core.designsystem.component

import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpTheme
import kotlinx.coroutines.delay

/**
 * Search bar with leading search icon, `48.dp` clear button, and optional debounced callback.
 */
@Composable
fun MmpSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "অনুসন্ধান করুন...",
    enabled: Boolean = true,
    debounceMillis: Long = 300L,
    onDebouncedQueryChange: ((String) -> Unit)? = null,
    onSearchAction: ((String) -> Unit)? = null,
) {
    val latestDebouncedCallback by rememberUpdatedState(onDebouncedQueryChange)

    if (onDebouncedQueryChange != null) {
        LaunchedEffect(query, debounceMillis) {
            if (debounceMillis > 0L && query.isNotEmpty()) {
                delay(debounceMillis)
            }
            latestDebouncedCallback?.invoke(query)
        }
    }

    MmpTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier,
        placeholder = placeholder,
        enabled = enabled,
        singleLine = true,
        leadingIcon = {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                tint = MmpTheme.colors.mutedForeground,
                modifier = Modifier.size(20.dp),
            )
        },
        trailingIcon = if (query.isNotEmpty()) {
            {
                IconButton(
                    onClick = { onQueryChange("") },
                    enabled = enabled,
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "অনুসন্ধান মুছুন",
                        tint = MmpTheme.colors.mutedForeground,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        } else {
            null
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        onKeyboardAction = if (onSearchAction != null) {
            { onSearchAction(query) }
        } else {
            null
        },
    )
}
