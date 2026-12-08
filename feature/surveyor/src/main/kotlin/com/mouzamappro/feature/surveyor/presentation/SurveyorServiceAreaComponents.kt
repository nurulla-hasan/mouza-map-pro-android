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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.common.BengaliNumberFormatter
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Badge
import com.mouzamappro.core.designsystem.ui.BadgeVariant
import com.mouzamappro.core.designsystem.ui.Button
import com.mouzamappro.core.designsystem.ui.ButtonSize
import com.mouzamappro.core.designsystem.ui.ButtonVariant
import com.mouzamappro.core.designsystem.ui.Card
import com.mouzamappro.core.designsystem.ui.CardVariant
import com.mouzamappro.core.designsystem.ui.Field
import com.mouzamappro.core.designsystem.ui.FieldContent
import com.mouzamappro.core.designsystem.ui.FieldLabel
import com.mouzamappro.core.designsystem.ui.Select
import com.mouzamappro.core.designsystem.ui.SelectOption
import com.mouzamappro.core.designsystem.ui.Sheet
import com.mouzamappro.core.designsystem.ui.SheetFooter
import com.mouzamappro.core.designsystem.ui.Spinner
import com.mouzamappro.core.designsystem.ui.SpinnerSize
import com.mouzamappro.feature.surveyor.domain.DistrictOption
import com.mouzamappro.feature.surveyor.domain.SurveyorServiceArea

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ServiceAreaPickerSection(
    districts: List<DistrictOption>,
    serviceAreas: List<SurveyorServiceArea>,
    errorText: String?,
    enabled: Boolean,
    onAddOrUpdateArea: (district: String, upazilas: List<String>) -> Unit,
    onRemoveArea: (district: String) -> Unit,
    onRetryMetadata: () -> Unit,
    modifier: Modifier = Modifier,
    isLoadingMetadata: Boolean = false,
    metadataErrorBn: String? = null,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    var isPickerOpen by rememberSaveable { mutableStateOf(false) }
    var editingDistrict by rememberSaveable { mutableStateOf<String?>(null) }

    Card(
        variant = CardVariant.Outlined,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = MmpIcons.MapPin,
                        contentDescription = null,
                        tint = colors.blueprint,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "সেবা প্রদানের এলাকা *",
                        style = typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.cardForeground,
                    )
                }
                Badge(
                    text = "${BengaliNumberFormatter.formatInteger(serviceAreas.size)}টি জেলা",
                    variant = if (serviceAreas.isEmpty()) BadgeVariant.Secondary else BadgeVariant.Free,
                )
            }

            Text(
                text = "আপনি যে জেলা ও উপজেলাগুলোতে সার্ভে সেবা প্রদান করেন তা যোগ করুন।",
                style = typography.bodyMedium,
                color = colors.mutedForeground,
            )

            if (serviceAreas.isNotEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                ) {
                    serviceAreas.forEach { area ->
                        Surface(
                            shape = MmpRadius.shapeMd,
                            color = colors.muted,
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(MmpSpacing.md),
                                verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = area.district,
                                        style = typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.foreground,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs)) {
                                        IconButton(
                                            onClick = {
                                                editingDistrict = area.district
                                                isPickerOpen = true
                                            },
                                            enabled = enabled,
                                            modifier = Modifier.size(48.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Edit,
                                                contentDescription = "এলাকা সম্পাদনা করুন",
                                                tint = colors.blueprint,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                        IconButton(
                                            onClick = { onRemoveArea(area.district) },
                                            enabled = enabled,
                                            modifier = Modifier.size(48.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.DeleteOutline,
                                                contentDescription = "এলাকা মুছুন",
                                                tint = colors.destructive,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                }

                                if (area.upazilas.isEmpty()) {
                                    Text(
                                        text = "সম্পূর্ণ জেলা",
                                        style = typography.labelMedium,
                                        color = colors.mutedForeground,
                                    )
                                } else {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                                        verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                                    ) {
                                        area.upazilas.forEach { upazila ->
                                            Badge(
                                                text = upazila,
                                                variant = BadgeVariant.Secondary,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (districts.isEmpty()) {
                if (isLoadingMetadata) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                    ) {
                        Spinner(size = SpinnerSize.Sm, color = colors.primary)
                        Text(
                            text = "জেলার তালিকা লোড হচ্ছে...",
                            style = typography.bodyMedium,
                            color = colors.mutedForeground,
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = metadataErrorBn ?: "জেলার তালিকা লোড হয়নি।",
                            style = typography.bodyMedium,
                            color = if (metadataErrorBn != null) colors.destructive else colors.mutedForeground,
                            modifier = Modifier.weight(1f),
                        )
                        Button(
                            text = "পুনরায় লোড",
                            variant = ButtonVariant.Link,
                            size = ButtonSize.Default,
                            enabled = enabled,
                            onClick = onRetryMetadata,
                        )
                    }
                }
            }

            Button(
                text = "জেলা ও উপজেলা যোগ করুন",
                variant = ButtonVariant.Outline,
                size = ButtonSize.Default,
                leadingIcon = Icons.Outlined.Add,
                enabled = enabled && districts.isNotEmpty(),
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    editingDistrict = null
                    isPickerOpen = true
                },
            )

            if (!errorText.isNullOrBlank()) {
                Text(
                    text = errorText,
                    style = typography.labelMedium,
                    color = colors.destructive,
                )
            }
        }
    }

    if (isPickerOpen) {
        val initialArea = editingDistrict?.let { target ->
            serviceAreas.firstOrNull { it.district.equals(target, ignoreCase = true) }
        }
        ServiceAreaPickerSheet(
            districts = districts,
            initialDistrict = initialArea?.district,
            initialUpazilas = initialArea?.upazilas.orEmpty(),
            onSave = { district, upazilas ->
                onAddOrUpdateArea(district, upazilas)
                isPickerOpen = false
                editingDistrict = null
            },
            onDismiss = {
                isPickerOpen = false
                editingDistrict = null
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ServiceAreaPickerSheet(
    districts: List<DistrictOption>,
    initialDistrict: String?,
    initialUpazilas: List<String>,
    onSave: (district: String, upazilas: List<String>) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    var selectedDistrictName by rememberSaveable(initialDistrict) {
        mutableStateOf(initialDistrict.orEmpty())
    }
    var selectedUpazilas by rememberSaveable(
        initialDistrict,
        initialUpazilas,
        stateSaver = listSaver(
            save = { it.toList() },
            restore = { it.toSet() },
        ),
    ) {
        mutableStateOf(initialUpazilas.toSet())
    }

    val districtOptions = remember(districts) {
        districts.map { district ->
            SelectOption(
                value = district.name,
                label = district.name,
                subtitle = if (district.upazilas.isNotEmpty()) {
                    "${BengaliNumberFormatter.formatInteger(district.upazilas.size)}টি উপজেলা"
                } else {
                    null
                },
            )
        }
    }

    val activeDistrict = remember(districts, selectedDistrictName) {
        districts.firstOrNull { it.name.equals(selectedDistrictName, ignoreCase = true) }
    }

    Sheet(
        onDismissRequest = onDismiss,
        title = "সেবার জেলা ও উপজেলা",
        description = "জেলা নির্বাচন করে প্রযোজ্য উপজেলাগুলো বেছে নিন",
    ) {
        Field {
            FieldLabel(text = "জেলা নির্বাচন করুন *")
            FieldContent {
                Select(
                    options = districtOptions,
                    selected = selectedDistrictName.takeIf { it.isNotBlank() },
                    onSelect = { chosen ->
                        if (!chosen.equals(selectedDistrictName, ignoreCase = true)) {
                            selectedDistrictName = chosen
                            selectedUpazilas = emptySet()
                        }
                    },
                    placeholder = "জেলা বাছাই করুন",
                    sheetTitle = "জেলা নির্বাচন করুন",
                    searchable = true,
                    searchPlaceholder = "জেলার নাম খুঁজুন...",
                )
            }
        }

        val availableUpazilas = activeDistrict?.upazilas.orEmpty()
        if (activeDistrict != null) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "উপজেলা নির্বাচন (ঐচ্ছিক)",
                        style = typography.labelLarge,
                        color = colors.foreground,
                    )
                    if (availableUpazilas.isNotEmpty()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs)) {
                            Button(
                                text = "সব নির্বাচন",
                                variant = ButtonVariant.Link,
                                size = ButtonSize.Default,
                                onClick = { selectedUpazilas = availableUpazilas.toSet() },
                            )
                            if (selectedUpazilas.isNotEmpty()) {
                                Button(
                                    text = "সব মুছুন",
                                    variant = ButtonVariant.Ghost,
                                    size = ButtonSize.Default,
                                    onClick = { selectedUpazilas = emptySet() },
                                )
                            }
                        }
                    }
                }

                if (availableUpazilas.isEmpty()) {
                    Text(
                        text = "এই জেলার কোনো আলাদা উপজেলা তালিকা নেই; সম্পূর্ণ জেলা হিসেবে সংরক্ষিত হবে।",
                        style = typography.bodyMedium,
                        color = colors.mutedForeground,
                    )
                } else {
                    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                            verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                        ) {
                            availableUpazilas.forEach { upazila ->
                                val isSelected = selectedUpazilas.contains(upazila)
                                Surface(
                                    onClick = {
                                        selectedUpazilas = if (isSelected) {
                                            selectedUpazilas - upazila
                                        } else {
                                            selectedUpazilas + upazila
                                        }
                                    },
                                    shape = MmpRadius.shapeSm,
                                    color = if (isSelected) colors.blueprint else colors.card,
                                    contentColor = if (isSelected) colors.blueprintForeground else colors.foreground,
                                    border = BorderStroke(
                                        width = 1.dp,
                                        color = if (isSelected) colors.blueprint else colors.border,
                                    ),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 32.dp)
                                        .semantics {
                                            role = Role.Checkbox
                                            selected = isSelected
                                        },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(
                                            horizontal = MmpSpacing.md,
                                            vertical = MmpSpacing.xs,
                                        ),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                                    ) {
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Outlined.Check,
                                                contentDescription = null,
                                                tint = colors.blueprintForeground,
                                                modifier = Modifier.size(14.dp),
                                            )
                                        }
                                        Text(
                                            text = upazila,
                                            style = typography.labelMedium,
                                            color = if (isSelected) colors.blueprintForeground else colors.foreground,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        SheetFooter {
            Button(
                text = "বাতিল",
                variant = ButtonVariant.Outline,
                size = ButtonSize.Default,
                modifier = Modifier.weight(1f),
                onClick = onDismiss,
            )
            Button(
                text = "সংরক্ষণ করুন",
                variant = ButtonVariant.Default,
                size = ButtonSize.Default,
                enabled = selectedDistrictName.isNotBlank(),
                modifier = Modifier.weight(1f),
                onClick = {
                    onSave(selectedDistrictName, selectedUpazilas.toList())
                },
            )
        }
    }
}
