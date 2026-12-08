package com.mouzamappro.core.designsystem.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Badge
import com.mouzamappro.core.designsystem.ui.BadgeSize
import com.mouzamappro.core.designsystem.ui.BadgeVariant
import com.mouzamappro.core.designsystem.ui.Button
import com.mouzamappro.core.designsystem.ui.ButtonSize
import com.mouzamappro.core.designsystem.ui.ButtonVariant
import com.mouzamappro.core.designsystem.ui.Input
import com.mouzamappro.core.designsystem.ui.Sheet
import com.mouzamappro.core.designsystem.ui.Spinner
import com.mouzamappro.core.designsystem.ui.SpinnerSize

@Immutable
data class MultiSelectOption(
    val value: String,
    val label: String,
    val subtitle: String? = null,
    val enabled: Boolean = true,
)

/** Pure Kotlin state helpers for [MultiSelect] label caching and selection toggling. */
object MultiSelectHelper {
    fun mergeLabels(
        existing: Map<String, String>,
        options: List<MultiSelectOption>,
    ): Map<String, String> {
        if (options.isEmpty()) return existing
        var updated: MutableMap<String, String>? = null
        for (option in options) {
            if (option.value.isNotEmpty() && option.label.isNotEmpty() && existing[option.value] != option.label) {
                if (updated == null) {
                    updated = existing.toMutableMap()
                }
                updated[option.value] = option.label
            }
        }
        return updated ?: existing
    }

    fun resolveLabel(
        value: String,
        options: List<MultiSelectOption>,
        labelMap: Map<String, String>,
    ): String {
        return options.firstOrNull { it.value == value }?.label
            ?: labelMap[value]
            ?: value
    }

    fun toggleSelection(
        selected: List<String>,
        value: String,
    ): List<String> {
        return if (value in selected) {
            selected.filterNot { it == value }
        } else {
            selected + value
        }
    }
}

/**
 * Multi-select picker built on `ui.Sheet` + `ui.Badge` chips + `ui.Input` search,
 * matching `new/web/src/components/common/multi-select.tsx`:
 * - Persistent `labelMap` cache across pagination/search updates
 * - Removable `Badge` chips with `48.dp` accessible tap target
 * - Optional remote `onSearchChange` and `onLoadMore` pagination
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MultiSelect(
    options: List<MultiSelectOption>,
    selected: List<String>,
    onSelectionChange: (List<String>) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "একাধিক নির্বাচন করুন",
    sheetTitle: String = "বিকল্পসমূহ নির্বাচন করুন",
    searchPlaceholder: String = "খুঁজুন...",
    emptyText: String = "কোনো বিকল্প পাওয়া যায়নি",
    loadMoreText: String = "আরও দেখুন",
    enabled: Boolean = true,
    isError: Boolean = false,
    onSearchChange: ((String) -> Unit)? = null,
    onLoadMore: (() -> Unit)? = null,
    hasMore: Boolean = false,
    isLoadingMore: Boolean = false,
) {
    val c = MmpTheme.colors
    var sheetOpen by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var labelMap by remember {
        mutableStateOf(MultiSelectHelper.mergeLabels(emptyMap(), options))
    }

    LaunchedEffect(options) {
        labelMap = MultiSelectHelper.mergeLabels(labelMap, options)
    }

    val borderColor = when {
        isError -> c.destructive
        !enabled -> c.border.copy(alpha = 0.50f)
        else -> c.input
    }
    val containerColor = when {
        !enabled -> c.muted.copy(alpha = 0.50f)
        c.isDark -> c.input.copy(alpha = 0.30f)
        else -> Color.Transparent
    }

    Surface(
        onClick = { if (enabled) sheetOpen = true },
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp),
        shape = MmpRadius.shapeMd,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MmpSpacing.md, vertical = MmpSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
        ) {
            if (selected.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MmpTheme.typography.bodyLarge,
                    color = c.mutedForeground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = MmpSpacing.xs),
                )
            } else {
                FlowRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                ) {
                    selected.forEach { itemValue ->
                        val displayLabel = MultiSelectHelper.resolveLabel(itemValue, options, labelMap)
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(MmpRadius.shapeSm)
                                .clickable(
                                    enabled = enabled,
                                    role = Role.Button,
                                    onClick = {
                                        onSelectionChange(selected.filterNot { it == itemValue })
                                    },
                                )
                                .semantics { contentDescription = "$displayLabel সরান" },
                            contentAlignment = Alignment.Center,
                        ) {
                            Badge(
                                text = displayLabel,
                                variant = BadgeVariant.Secondary,
                                size = BadgeSize.Default,
                                trailingIcon = Icons.Rounded.Close,
                            )
                        }
                    }
                }
            }

            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = "তালিকা খুলুন",
                tint = c.mutedForeground,
                modifier = Modifier.size(20.dp),
            )
        }
    }

    if (sheetOpen) {
        val visibleOptions = remember(options, searchQuery, onSearchChange) {
            if (onSearchChange != null || searchQuery.isBlank()) {
                options
            } else {
                val q = searchQuery.trim().lowercase()
                options.filter {
                    it.label.lowercase().contains(q) ||
                        (it.subtitle?.lowercase()?.contains(q) == true)
                }
            }
        }

        Sheet(
            onDismissRequest = { sheetOpen = false },
            title = sheetTitle,
            scrollable = false,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
            ) {
                Input(
                    value = searchQuery,
                    onValueChange = { next ->
                        searchQuery = next
                        onSearchChange?.invoke(next)
                    },
                    placeholder = searchPlaceholder,
                    startIcon = Icons.Rounded.Search,
                )

                if (visibleOptions.isEmpty() && !isLoadingMore) {
                    Text(
                        text = emptyText,
                        style = MmpTheme.typography.bodyMedium,
                        color = c.mutedForeground,
                        modifier = Modifier.padding(vertical = MmpSpacing.lg),
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp),
                        verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                    ) {
                        items(visibleOptions, key = { it.value }) { option ->
                            val isSelected = option.value in selected
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(MmpRadius.shapeMd)
                                    .clickable(enabled = option.enabled) {
                                        onSelectionChange(
                                            MultiSelectHelper.toggleSelection(selected, option.value),
                                        )
                                    }
                                    .padding(
                                        horizontal = MmpSpacing.md,
                                        vertical = MmpSpacing.sm,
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
                                        style = MmpTheme.typography.bodyLarge,
                                        color = when {
                                            !option.enabled -> c.mutedForeground.copy(alpha = 0.50f)
                                            isSelected -> c.primary
                                            else -> c.foreground
                                        },
                                    )
                                    if (!option.subtitle.isNullOrBlank()) {
                                        Text(
                                            text = option.subtitle,
                                            style = MmpTheme.typography.bodyMedium,
                                            color = c.mutedForeground,
                                        )
                                    }
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "নির্বাচিত",
                                        tint = c.primary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }

                        if (hasMore && onLoadMore != null) {
                            item(key = "load_more") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = MmpSpacing.sm),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (isLoadingMore) {
                                        Spinner(size = SpinnerSize.Default)
                                    } else {
                                        Button(
                                            text = loadMoreText,
                                            onClick = onLoadMore,
                                            variant = ButtonVariant.Ghost,
                                            size = ButtonSize.Sm,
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
}
