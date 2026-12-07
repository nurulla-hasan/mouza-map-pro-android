package com.mouzamappro.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme

@Immutable
data class MmpSelectOption<T>(
    val value: T,
    val label: String,
    val subtitle: String? = null,
)

/**
 * Single-select field opening a keyboard-safe searchable `MmpBottomSheet` for districts, divisions, etc.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> MmpSelectField(
    options: List<MmpSelectOption<T>>,
    selectedValue: T?,
    onValueSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String = "নির্বাচন করুন",
    sheetTitle: String? = label,
    searchPlaceholder: String = "খুঁজুন...",
    emptySearchText: String = "কোনো ফলাফল পাওয়া যায়নি",
    searchable: Boolean = options.size > 5,
    helperText: String? = null,
    errorText: String? = null,
    enabled: Boolean = true,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val isError = !errorText.isNullOrBlank()

    var sheetOpen by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }

    val selectedOption = remember(options, selectedValue) {
        options.firstOrNull { it.value == selectedValue }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
    ) {
        if (!label.isNullOrBlank()) {
            Text(
                text = label,
                style = typography.labelLarge,
                color = if (isError) colors.destructive else colors.foreground,
            )
        }

        Surface(
            onClick = {
                searchQuery = ""
                sheetOpen = true
            },
            enabled = enabled,
            shape = MmpRadius.shapeMd,
            color = if (enabled) colors.card else colors.muted,
            border = BorderStroke(
                width = 1.dp,
                color = if (isError) colors.destructive else colors.input,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MmpSpacing.lg, vertical = MmpSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                Text(
                    text = selectedOption?.label ?: placeholder,
                    style = typography.bodyLarge,
                    color = if (selectedOption != null) colors.foreground else colors.mutedForeground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = Icons.Outlined.KeyboardArrowDown,
                    contentDescription = null,
                    tint = colors.mutedForeground,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        val supporting = errorText?.takeIf { it.isNotBlank() }
            ?: helperText?.takeIf { it.isNotBlank() }
        if (supporting != null) {
            Text(
                text = supporting,
                style = typography.bodyMedium,
                color = if (isError) colors.destructive else colors.mutedForeground,
            )
        }
    }

    if (sheetOpen) {
        val filteredOptions = remember(options, searchQuery) {
            val q = searchQuery.trim()
            if (q.isEmpty()) {
                options
            } else {
                options.filter { opt ->
                    opt.label.contains(q, ignoreCase = true) ||
                        (opt.subtitle?.contains(q, ignoreCase = true) == true)
                }
            }
        }

        MmpBottomSheet(
            onDismissRequest = { sheetOpen = false },
            title = sheetTitle ?: placeholder,
        ) {
            if (searchable) {
                MmpSearchField(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = searchPlaceholder,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (filteredOptions.isEmpty()) {
                Text(
                    text = emptySearchText,
                    style = typography.bodyMedium,
                    color = colors.mutedForeground,
                    modifier = Modifier.padding(vertical = MmpSpacing.lg),
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs)) {
                    filteredOptions.forEach { option ->
                        val isSelected = option.value == selectedValue
                        Surface(
                            onClick = {
                                onValueSelected(option.value)
                                sheetOpen = false
                            },
                            shape = MmpRadius.shapeMd,
                            color = if (isSelected) colors.accent else colors.popover,
                            border = if (isSelected) {
                                BorderStroke(1.dp, colors.primary.copy(alpha = 0.35f))
                            } else {
                                null
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = MmpSpacing.md, vertical = MmpSpacing.md),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = option.label,
                                        style = typography.titleMedium,
                                        color = if (isSelected) colors.accentForeground else colors.popoverForeground,
                                    )
                                    if (!option.subtitle.isNullOrBlank()) {
                                        Text(
                                            text = option.subtitle,
                                            style = typography.bodyMedium,
                                            color = colors.mutedForeground,
                                        )
                                    }
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Outlined.Check,
                                        contentDescription = "নির্বাচিত",
                                        tint = colors.primary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
