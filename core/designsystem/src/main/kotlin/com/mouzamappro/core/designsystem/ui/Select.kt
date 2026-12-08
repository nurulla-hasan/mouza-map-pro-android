package com.mouzamappro.core.designsystem.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import androidx.compose.material3.Surface as MaterialSurface

data class SelectOption<T>(
    val value: T,
    val label: String,
    val subtitle: String? = null,
    val enabled: Boolean = true,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> Select(
    options: List<SelectOption<T>>,
    selected: T?,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "নির্বাচন করুন",
    sheetTitle: String = "বিকল্প নির্বাচন করুন",
    searchable: Boolean = false,
    searchPlaceholder: String = "খুঁজুন...",
    emptyText: String = "কোনো তথ্য পাওয়া যায়নি",
    enabled: Boolean = true,
    isError: Boolean = false,
) {
    var open by remember { mutableStateOf(false) }
    val selectedOption = remember(options, selected) {
        options.firstOrNull { it.value == selected }
    }

    val borderColor = when {
        isError -> MmpTheme.colors.destructive
        !enabled -> MmpTheme.colors.border.copy(alpha = 0.50f)
        else -> MmpTheme.colors.input
    }
    val containerColor = when {
        !enabled -> MmpTheme.colors.muted.copy(alpha = 0.55f)
        else -> MmpTheme.colors.card
    }

    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
        MaterialSurface(
            onClick = { if (enabled) open = true },
            enabled = enabled,
            modifier = modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 40.dp),
            shape = MmpRadius.shapeMd,
            color = containerColor,
            border = BorderStroke(1.dp, borderColor),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = selectedOption?.label ?: placeholder,
                    style = MmpTheme.typography.bodyMedium,
                    color = if (selectedOption != null) {
                        MmpTheme.colors.foreground
                    } else {
                        MmpTheme.colors.mutedForeground
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "তালিকা খুলুন",
                    tint = MmpTheme.colors.mutedForeground,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }

    if (open) {
        var query by remember { mutableStateOf("") }
        val filteredOptions = remember(options, query, searchable) {
            if (!searchable || query.isBlank()) {
                options
            } else {
                val q = query.trim().lowercase()
                options.filter {
                    it.label.lowercase().contains(q) ||
                        (it.subtitle?.lowercase()?.contains(q) == true)
                }
            }
        }

        Sheet(
            onDismissRequest = { open = false },
            title = sheetTitle,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
            ) {
                if (searchable) {
                    Input(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = searchPlaceholder,
                        startIcon = Icons.Rounded.Search,
                    )
                }

                if (filteredOptions.isEmpty()) {
                    Text(
                        text = emptyText,
                        style = MmpTheme.typography.bodyMedium,
                        color = MmpTheme.colors.mutedForeground,
                        modifier = Modifier.padding(vertical = MmpSpacing.xl),
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp),
                        verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                    ) {
                        items(filteredOptions) { option ->
                            val isSelected = option.value == selected
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 42.dp)
                                    .clip(MmpRadius.shapeMd)
                                    .clickable(enabled = option.enabled) {
                                        onSelect(option.value)
                                        open = false
                                    }
                                    .padding(
                                        horizontal = MmpSpacing.md,
                                        vertical = 8.dp,
                                    ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        text = option.label,
                                        style = MmpTheme.typography.bodyMedium,
                                        color = when {
                                            !option.enabled -> MmpTheme.colors.mutedForeground.copy(alpha = 0.50f)
                                            isSelected -> MmpTheme.colors.primary
                                            else -> MmpTheme.colors.foreground
                                        },
                                    )
                                    if (!option.subtitle.isNullOrBlank()) {
                                        Text(
                                            text = option.subtitle,
                                            style = MmpTheme.typography.bodyMedium,
                                            color = MmpTheme.colors.mutedForeground,
                                        )
                                    }
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "নির্বাচিত",
                                        tint = MmpTheme.colors.primary,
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
