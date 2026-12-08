package com.mouzamappro.feature.surveyor.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Button
import com.mouzamappro.core.designsystem.ui.ButtonVariant
import com.mouzamappro.core.designsystem.ui.Select
import com.mouzamappro.core.designsystem.ui.SelectOption
import com.mouzamappro.core.designsystem.ui.Sheet
import com.mouzamappro.core.designsystem.ui.SheetFooter
import com.mouzamappro.feature.surveyor.domain.DistrictOption
import com.mouzamappro.feature.surveyor.domain.ServiceCategory
import com.mouzamappro.feature.surveyor.domain.SurveyorFilter
import com.mouzamappro.feature.surveyor.domain.SurveyorSortBy

private data class RatingFilterOption(
    val value: Double?,
    val labelBn: String,
)

private val RATING_OPTIONS = listOf(
    RatingFilterOption(value = null, labelBn = "সব"),
    RatingFilterOption(value = 4.0, labelBn = "৪+"),
    RatingFilterOption(value = 4.5, labelBn = "৪.৫+"),
)

/**
 * Edge-to-edge & IME-safe filter modal bottom sheet for selecting district, service category,
 * minimum rating, and directory sort order.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SurveyorFilterSheet(
    currentFilter: SurveyorFilter,
    districts: List<DistrictOption>,
    services: List<ServiceCategory>,
    onApply: (district: String?, service: String?, minRating: Double?, sortBy: SurveyorSortBy) -> Unit,
    onClear: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    var selectedDistrict by remember(currentFilter) { mutableStateOf(currentFilter.district) }
    var selectedService by remember(currentFilter) { mutableStateOf(currentFilter.service) }
    var selectedMinRating by remember(currentFilter) { mutableStateOf(currentFilter.minRating) }
    var selectedSort by remember(currentFilter) { mutableStateOf(currentFilter.sortBy) }

    val districtOptions = remember(districts) {
        listOf(SelectOption(value = "", label = "সব জেলা")) +
            districts.map { SelectOption(value = it.name, label = it.name) }
    }
    val resolvedDistrict = remember(selectedDistrict, districts) {
        if (selectedDistrict.isNullOrBlank()) {
            ""
        } else {
            districts.firstOrNull {
                selectedDistrict.equals(it.name, ignoreCase = true) ||
                    selectedDistrict.equals(it.slug, ignoreCase = true)
            }?.name ?: selectedDistrict.orEmpty()
        }
    }

    val serviceOptions = remember(services) {
        listOf(SelectOption(value = "", label = "সব সেবা")) +
            services.map { SelectOption(value = it.name, label = it.name) }
    }
    val resolvedService = remember(selectedService, services) {
        if (selectedService.isNullOrBlank()) {
            ""
        } else {
            services.firstOrNull {
                selectedService.equals(it.name, ignoreCase = true) ||
                    selectedService.equals(it.slug, ignoreCase = true)
            }?.name ?: selectedService.orEmpty()
        }
    }

    Sheet(
        onDismissRequest = onDismiss,
        title = "ফিল্টার ও সাজান",
        description = "জেলা, সেবা ও রেটিং অনুযায়ী সার্ভেয়ার খুঁজুন",
    ) {
        FilterSection(title = "সাজানোর ক্রম") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                SurveyorSortBy.entries.forEach { sortOption ->
                    val isSelected = selectedSort == sortOption
                    FilterSelectChip(
                        label = sortOption.toLabelBn(),
                        selected = isSelected,
                        selectedContainerColor = colors.primary,
                        selectedContentColor = colors.primaryForeground,
                        onClick = { selectedSort = sortOption },
                    )
                }
            }
        }

        FilterSection(title = "ন্যূনতম রেটিং") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                RATING_OPTIONS.forEach { option ->
                    val isSelected = selectedMinRating == option.value
                    FilterSelectChip(
                        label = option.labelBn,
                        selected = isSelected,
                        selectedContainerColor = colors.highlight,
                        selectedContentColor = colors.highlightForeground,
                        onClick = { selectedMinRating = option.value },
                    )
                }
            }
        }

        FilterSection(title = "জেলা") {
            if (districts.isEmpty()) {
                Text(
                    text = "জেলার তালিকা লোড হচ্ছে...",
                    style = typography.bodyMedium,
                    color = colors.mutedForeground,
                )
            } else {
                Select(
                    options = districtOptions,
                    selected = resolvedDistrict,
                    onSelect = { chosen ->
                        selectedDistrict = chosen.takeIf { it.isNotBlank() }
                    },
                    placeholder = "সব জেলা",
                    sheetTitle = "জেলা নির্বাচন করুন",
                    searchable = true,
                    searchPlaceholder = "জেলার নাম খুঁজুন...",
                )
            }
        }

        FilterSection(title = "সার্ভে সেবা") {
            if (services.isEmpty()) {
                Text(
                    text = "সেবার তালিকা লোড হচ্ছে...",
                    style = typography.bodyMedium,
                    color = colors.mutedForeground,
                )
            } else {
                Select(
                    options = serviceOptions,
                    selected = resolvedService,
                    onSelect = { chosen ->
                        selectedService = chosen.takeIf { it.isNotBlank() }
                    },
                    placeholder = "সব সেবা",
                    sheetTitle = "সার্ভে সেবা নির্বাচন করুন",
                    searchable = true,
                    searchPlaceholder = "সেবার নাম খুঁজুন...",
                )
            }
        }

        SheetFooter {
            Button(
                text = "রিসেট",
                variant = ButtonVariant.Outline,
                onClick = {
                    onClear()
                    onDismiss()
                },
                modifier = Modifier.weight(1f),
            )
            Button(
                text = "ফিল্টার প্রয়োগ করুন",
                variant = ButtonVariant.Default,
                onClick = {
                    onApply(
                        selectedDistrict,
                        selectedService,
                        selectedMinRating,
                        selectedSort,
                    )
                    onDismiss()
                },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun FilterSection(
    title: String,
    content: @Composable () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
    ) {
        Text(
            text = title,
            style = typography.labelLarge.copy(fontSize = 14.sp),
            fontWeight = FontWeight.SemiBold,
            color = colors.foreground,
        )
        content()
    }
}

@Composable
private fun FilterSelectChip(
    label: String,
    selected: Boolean,
    selectedContainerColor: Color,
    selectedContentColor: Color,
    onClick: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
        Surface(
            onClick = onClick,
            shape = MmpRadius.shapeSm,
            color = if (selected) selectedContainerColor else colors.card,
            contentColor = if (selected) selectedContentColor else colors.foreground,
            border = BorderStroke(
                width = 1.dp,
                color = if (selected) selectedContainerColor else colors.border,
            ),
            modifier = Modifier.defaultMinSize(minHeight = 32.dp),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
            ) {
                if (selected) {
                    Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = null,
                        tint = selectedContentColor,
                        modifier = Modifier.size(13.dp),
                    )
                }
                Text(
                    text = label,
                    style = typography.labelMedium.copy(fontSize = 12.sp),
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (selected) selectedContentColor else colors.foreground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
