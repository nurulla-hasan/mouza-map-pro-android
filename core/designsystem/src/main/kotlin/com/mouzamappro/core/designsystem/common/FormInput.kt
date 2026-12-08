package com.mouzamappro.core.designsystem.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Button
import com.mouzamappro.core.designsystem.ui.ButtonSize
import com.mouzamappro.core.designsystem.ui.ButtonVariant
import com.mouzamappro.core.designsystem.ui.Calendar
import com.mouzamappro.core.designsystem.ui.Dialog
import com.mouzamappro.core.designsystem.ui.Field
import com.mouzamappro.core.designsystem.ui.FieldContent
import com.mouzamappro.core.designsystem.ui.FieldDescription
import com.mouzamappro.core.designsystem.ui.FieldError
import com.mouzamappro.core.designsystem.ui.FieldLabel
import com.mouzamappro.core.designsystem.ui.Input
import com.mouzamappro.core.designsystem.ui.InputSize
import com.mouzamappro.core.designsystem.ui.Select
import com.mouzamappro.core.designsystem.ui.SelectOption
import com.mouzamappro.core.designsystem.ui.Textarea
import java.time.LocalDate

enum class FormTextType {
    Text,
    Password,
    Textarea,
}

/**
 * Unified `ui.Field`-wrapped text / password / textarea input matching `form-input.tsx`.
 */
@Composable
fun FormInput(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    type: FormTextType = FormTextType.Text,
    placeholder: String? = null,
    description: String? = null,
    errorText: String? = null,
    required: Boolean = false,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    startIcon: ImageVector? = null,
    suffix: String? = null,
    size: InputSize = InputSize.Default,
    minLines: Int = 3,
    maxLines: Int = 6,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
) {
    val isError = !errorText.isNullOrBlank()
    Field(modifier = modifier, isError = isError) {
        FieldLabel(text = label, required = required, enabled = enabled)
        FieldContent {
            when (type) {
                FormTextType.Text -> Input(
                    value = value,
                    onValueChange = onValueChange,
                    size = size,
                    placeholder = placeholder,
                    enabled = enabled,
                    readOnly = readOnly,
                    isError = isError,
                    startIcon = startIcon,
                    suffix = suffix,
                    keyboardOptions = keyboardOptions,
                )
                FormTextType.Password -> PasswordInput(
                    value = value,
                    onValueChange = onValueChange,
                    size = size,
                    placeholder = placeholder ?: "পাসওয়ার্ড লিখুন",
                    enabled = enabled,
                    isError = isError,
                )
                FormTextType.Textarea -> Textarea(
                    value = value,
                    onValueChange = onValueChange,
                    placeholder = placeholder,
                    enabled = enabled,
                    readOnly = readOnly,
                    isError = isError,
                    minLines = minLines,
                    maxLines = maxLines,
                    keyboardOptions = keyboardOptions,
                )
            }
            if (!description.isNullOrBlank()) {
                FieldDescription(text = description)
            }
            FieldError(message = errorText)
        }
    }
}

/**
 * Unified `ui.Field`-wrapped Bengali numeric input.
 */
@Composable
fun FormInput(
    value: Double,
    onValueChange: (Double) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    min: Double = 0.0,
    max: Double? = null,
    integer: Boolean = false,
    size: InputSize = InputSize.Lg,
    placeholder: String? = null,
    description: String? = null,
    errorText: String? = null,
    required: Boolean = false,
    enabled: Boolean = true,
    hideZeroWhenBlurred: Boolean = true,
    suffix: String? = null,
    startIcon: ImageVector? = null,
    imeAction: ImeAction = ImeAction.Next,
) {
    val isError = !errorText.isNullOrBlank()
    Field(modifier = modifier, isError = isError) {
        FieldLabel(text = label, required = required, enabled = enabled)
        FieldContent {
            BengaliNumericInput(
                value = value,
                onValueChange = onValueChange,
                min = min,
                max = max,
                integer = integer,
                size = size,
                placeholder = placeholder,
                hideZeroWhenBlurred = hideZeroWhenBlurred,
                suffix = suffix,
                startIcon = startIcon,
                enabled = enabled,
                isError = isError,
                imeAction = imeAction,
            )
            if (!description.isNullOrBlank()) {
                FieldDescription(text = description)
            }
            FieldError(message = errorText)
        }
    }
}

/**
 * Unified `ui.Field`-wrapped single `Select` input.
 */
@Composable
fun <T> FormInput(
    options: List<SelectOption<T>>,
    selected: T?,
    onSelect: (T) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "নির্বাচন করুন",
    sheetTitle: String = label,
    searchable: Boolean = options.size > 5,
    description: String? = null,
    errorText: String? = null,
    required: Boolean = false,
    enabled: Boolean = true,
) {
    val isError = !errorText.isNullOrBlank()
    Field(modifier = modifier, isError = isError) {
        FieldLabel(text = label, required = required, enabled = enabled)
        FieldContent {
            Select(
                options = options,
                selected = selected,
                onSelect = onSelect,
                placeholder = placeholder,
                sheetTitle = sheetTitle,
                searchable = searchable,
                enabled = enabled,
                isError = isError,
            )
            if (!description.isNullOrBlank()) {
                FieldDescription(text = description)
            }
            FieldError(message = errorText)
        }
    }
}

/**
 * Unified `ui.Field`-wrapped `MultiSelect` input.
 */
@Composable
fun FormInput(
    options: List<MultiSelectOption>,
    selected: List<String>,
    onSelectionChange: (List<String>) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "একাধিক নির্বাচন করুন",
    sheetTitle: String = label,
    description: String? = null,
    errorText: String? = null,
    required: Boolean = false,
    enabled: Boolean = true,
    onSearchChange: ((String) -> Unit)? = null,
    onLoadMore: (() -> Unit)? = null,
    hasMore: Boolean = false,
    isLoadingMore: Boolean = false,
) {
    val isError = !errorText.isNullOrBlank()
    Field(modifier = modifier, isError = isError) {
        FieldLabel(text = label, required = required, enabled = enabled)
        FieldContent {
            MultiSelect(
                options = options,
                selected = selected,
                onSelectionChange = onSelectionChange,
                placeholder = placeholder,
                sheetTitle = sheetTitle,
                enabled = enabled,
                isError = isError,
                onSearchChange = onSearchChange,
                onLoadMore = onLoadMore,
                hasMore = hasMore,
                isLoadingMore = isLoadingMore,
            )
            if (!description.isNullOrBlank()) {
                FieldDescription(text = description)
            }
            FieldError(message = errorText)
        }
    }
}

/**
 * Unified `ui.Field`-wrapped `Calendar` date picker input.
 */
@Composable
fun FormInput(
    selectedDate: LocalDate?,
    onDateSelected: (LocalDate) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "তারিখ নির্বাচন করুন",
    description: String? = null,
    errorText: String? = null,
    required: Boolean = false,
    enabled: Boolean = true,
    minDate: LocalDate? = null,
    maxDate: LocalDate? = null,
) {
    var calendarOpen by remember { mutableStateOf(false) }
    val isError = !errorText.isNullOrBlank()
    val c = MmpTheme.colors

    Field(modifier = modifier, isError = isError) {
        FieldLabel(text = label, required = required, enabled = enabled)
        FieldContent {
            Button(
                onClick = { if (enabled) calendarOpen = true },
                variant = ButtonVariant.Outline,
                size = ButtonSize.Lg,
                enabled = enabled,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = selectedDate?.let { formatBengaliDate(it) } ?: placeholder,
                        style = MmpTheme.typography.bodyLarge,
                        color = if (selectedDate != null) c.foreground else c.mutedForeground,
                    )
                    Icon(
                        imageVector = Icons.Outlined.CalendarToday,
                        contentDescription = null,
                        tint = c.mutedForeground,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            if (!description.isNullOrBlank()) {
                FieldDescription(text = description)
            }
            FieldError(message = errorText)
        }
    }

    if (calendarOpen) {
        Dialog(
            onDismissRequest = { calendarOpen = false },
            showCloseButton = true,
        ) {
            Calendar(
                selectedDate = selectedDate,
                onDateSelected = { picked ->
                    onDateSelected(picked)
                    calendarOpen = false
                },
                minDate = minDate,
                maxDate = maxDate,
            )
        }
    }
}

private val BengaliCalendarMonths = listOf(
    "জানুয়ারি",
    "ফেব্রুয়ারি",
    "মার্চ",
    "এপ্রিল",
    "মে",
    "জুন",
    "জুলাই",
    "আগস্ট",
    "সেপ্টেম্বর",
    "অক্টোবর",
    "নভেম্বর",
    "ডিসেম্বর",
)

private fun formatBengaliDate(date: LocalDate): String {
    val day = BengaliNumberFormatter.formatInteger(date.dayOfMonth)
    val month = BengaliCalendarMonths[date.monthValue - 1]
    val year = BengaliNumberFormatter.formatInteger(date.year)
    return "$day $month, $year"
}
