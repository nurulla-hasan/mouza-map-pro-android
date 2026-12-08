package com.mouzamappro.core.designsystem.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.mouzamappro.core.designsystem.ui.Select
import com.mouzamappro.core.designsystem.ui.SelectOption

@Immutable
data class FilterOption(
    val value: String,
    val label: String,
    val subtitle: String? = null,
    val enabled: Boolean = true,
)

/**
 * Compact filter select built on `ui.Select` with `"all"` reset option parity
 * (`new/web/src/components/common/filter-select.tsx`).
 * Selecting `"all"` invokes [onValueChange] with `null`.
 */
@Composable
fun FilterSelect(
    options: List<FilterOption>,
    selectedValue: String?,
    onValueChange: (String?) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "সকল",
    allLabel: String = placeholder,
    includeAllOption: Boolean = true,
    sheetTitle: String = "ফিল্টার নির্বাচন করুন",
    searchable: Boolean = options.size > 6,
    enabled: Boolean = true,
) {
    val allKey = "all"
    val selectOptions = remember(options, includeAllOption, allLabel) {
        val mapped = options.map {
            SelectOption(
                value = it.value,
                label = if (it.value == allKey && it.label.isBlank()) allLabel else it.label,
                subtitle = it.subtitle,
                enabled = it.enabled,
            )
        }
        val alreadyHasAll = mapped.any { it.value == allKey }
        if (includeAllOption && !alreadyHasAll) {
            listOf(SelectOption(value = allKey, label = allLabel)) + mapped
        } else {
            mapped
        }
    }

    val effectiveSelected = if (selectedValue.isNullOrBlank()) {
        if (selectOptions.any { it.value == allKey }) allKey else null
    } else {
        selectedValue
    }

    Select(
        options = selectOptions,
        selected = effectiveSelected,
        onSelect = { chosen ->
            onValueChange(if (chosen == allKey) null else chosen)
        },
        modifier = modifier,
        placeholder = placeholder,
        sheetTitle = sheetTitle,
        searchable = searchable,
        enabled = enabled,
    )
}
