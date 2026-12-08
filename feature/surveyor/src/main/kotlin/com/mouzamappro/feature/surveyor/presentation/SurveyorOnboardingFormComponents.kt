package com.mouzamappro.feature.surveyor.presentation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.common.BengaliNumberFormatter
import com.mouzamappro.core.designsystem.common.FormInput
import com.mouzamappro.core.designsystem.common.FormTextType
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
import com.mouzamappro.core.designsystem.ui.FieldDescription
import com.mouzamappro.core.designsystem.ui.FieldError
import com.mouzamappro.core.designsystem.ui.FieldLabel
import com.mouzamappro.core.designsystem.ui.Input
import com.mouzamappro.core.designsystem.ui.InputSize
import com.mouzamappro.core.designsystem.ui.Select
import com.mouzamappro.core.designsystem.ui.SelectOption
import com.mouzamappro.core.designsystem.ui.Sheet
import com.mouzamappro.core.designsystem.ui.SheetFooter
import com.mouzamappro.feature.surveyor.domain.DistrictOption
import com.mouzamappro.feature.surveyor.domain.ServiceCategory
import com.mouzamappro.feature.surveyor.domain.SurveyorApplication
import com.mouzamappro.feature.surveyor.domain.SurveyorServiceArea
import com.mouzamappro.feature.surveyor.domain.SurveyorVerificationStatus
import kotlinx.coroutines.launch

@Composable
internal fun SurveyorVerificationStatusBanner(
    application: SurveyorApplication,
    onViewPublicProfile: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    val (badgeText, badgeVariant, statusHeadline, statusBody) = when (application.status) {
        SurveyorVerificationStatus.APPROVED -> StatusBannerCopy(
            badgeText = "যাচাইকৃত",
            badgeVariant = BadgeVariant.Pro,
            headline = "আপনার সার্ভেয়ার প্রোফাইল অনুমোদিত",
            body = "আপনার প্রোফাইল পাবলিক সার্ভেয়ার ডিরেক্টরিতে প্রদর্শিত হচ্ছে।",
        )
        SurveyorVerificationStatus.REJECTED -> StatusBannerCopy(
            badgeText = "প্রত্যাখ্যাত",
            badgeVariant = BadgeVariant.Destructive,
            headline = "আবেদনটি পুনঃনিরীক্ষণ প্রয়োজন",
            body = "প্রয়োজনীয় তথ্য ও সনদপত্র আপডেট করে পুনরায় সংরক্ষণ করুন।",
        )
        SurveyorVerificationStatus.PENDING -> StatusBannerCopy(
            badgeText = "যাচাই অপেক্ষমাণ",
            badgeVariant = BadgeVariant.Pending,
            headline = "আবেদনটি পর্যালোচনাধীন রয়েছে",
            body = "যাচাই সম্পন্ন হওয়ার আগেই আপনি আপনার তথ্য হালনাগাদ করতে পারবেন।",
        )
    }

    val cardVariant = when (application.status) {
        SurveyorVerificationStatus.APPROVED -> CardVariant.Accent
        SurveyorVerificationStatus.REJECTED, SurveyorVerificationStatus.PENDING -> CardVariant.Outlined
    }

    Card(
        variant = cardVariant,
        modifier = modifier.fillMaxWidth(),
    ) {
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
                    text = statusHeadline,
                    style = typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.cardForeground,
                    modifier = Modifier.weight(1f),
                )
                Badge(
                    text = badgeText,
                    variant = badgeVariant,
                    leadingIcon = when (application.status) {
                        SurveyorVerificationStatus.APPROVED -> MmpIcons.BadgeCheck
                        SurveyorVerificationStatus.REJECTED -> MmpIcons.AlertCircle
                        SurveyorVerificationStatus.PENDING -> null
                    },
                )
            }

            Text(
                text = statusBody,
                style = typography.bodyMedium,
                color = colors.mutedForeground,
            )

            val adminNote = application.adminNote?.trim()?.takeIf { it.isNotEmpty() }
            if (adminNote != null) {
                Surface(
                    shape = MmpRadius.shapeMd,
                    color = if (application.status == SurveyorVerificationStatus.REJECTED) {
                        colors.destructive.copy(alpha = 0.10f)
                    } else {
                        colors.muted
                    },
                    border = BorderStroke(
                        1.dp,
                        if (application.status == SurveyorVerificationStatus.REJECTED) {
                            colors.destructive.copy(alpha = 0.30f)
                        } else {
                            colors.border
                        },
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "অ্যাডমিন নোট: $adminNote",
                        style = typography.bodyMedium,
                        color = colors.foreground,
                        modifier = Modifier.padding(MmpSpacing.md),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                ) {
                    Icon(
                        imageVector = MmpIcons.StarFilled,
                        contentDescription = null,
                        tint = if (colors.isDark) colors.gold else colors.goldForeground,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "রেটিং: ${formatRatingBn(application.rating)} (${BengaliNumberFormatter.formatInteger(application.totalReviews)}টি রিভিউ)",
                        style = typography.labelLarge,
                        color = colors.cardForeground,
                    )
                }
            }

            if (application.status == SurveyorVerificationStatus.APPROVED &&
                application.slug.isNotBlank() &&
                onViewPublicProfile != null
            ) {
                Button(
                    text = "পাবলিক প্রোফাইল দেখুন",
                    variant = ButtonVariant.Outline,
                    size = ButtonSize.Default,
                    trailingIcon = MmpIcons.ArrowUpRight,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onViewPublicProfile(application.slug) },
                )
            }
        }
    }
}

private data class StatusBannerCopy(
    val badgeText: String,
    val badgeVariant: BadgeVariant,
    val headline: String,
    val body: String,
)

@Composable
internal fun SurveyorValidationErrorBanner(
    message: String,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MmpRadius.shapeMd,
        color = colors.destructive.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, colors.destructive.copy(alpha = 0.35f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MmpSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
        ) {
            Icon(
                imageVector = MmpIcons.AlertCircle,
                contentDescription = null,
                tint = colors.destructive,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = message,
                style = typography.bodyMedium,
                color = colors.foreground,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
internal fun SurveyorBasicDetailsSection(
    headline: String,
    bio: String,
    experienceYearsText: String,
    fieldErrors: Map<String, String>,
    enabled: Boolean,
    onHeadlineChanged: (String) -> Unit,
    onBioChanged: (String) -> Unit,
    onExperienceYearsChanged: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    Card(
        variant = CardVariant.Outlined,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
        ) {
            Text(
                text = "পেশাগত তথ্য",
                style = typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.cardForeground,
            )

            FormInput(
                value = headline,
                onValueChange = onHeadlineChanged,
                label = "পেশাগত শিরোনাম *",
                placeholder = "যেমন: ডিজিটাল মৌজা ম্যাপ ও জমি পরিমাপ বিশেষজ্ঞ",
                errorText = fieldErrors["headline"],
                enabled = enabled,
            )

            BengaliIntegerTextField(
                value = experienceYearsText,
                onValueChange = onExperienceYearsChanged,
                label = "অভিজ্ঞতা (বছর) *",
                placeholder = "৫",
                unitLabel = "বছর",
                helperText = "০ থেকে ৮০ বছরের মধ্যে সংখ্যা লিখুন",
                errorText = fieldErrors["experienceYears"],
                enabled = enabled,
                imeAction = ImeAction.Next,
            )

            FormInput(
                value = bio,
                onValueChange = onBioChanged,
                label = "সংক্ষিপ্ত পরিচিতি (ঐচ্ছিক)",
                placeholder = "আপনার সার্ভে অভিজ্ঞতা, ব্যবহৃত যন্ত্রপাতি ও কর্মক্ষেত্র সম্পর্কে লিখুন...",
                type = FormTextType.Textarea,
                errorText = fieldErrors["bio"],
                enabled = enabled,
                minLines = 3,
                maxLines = 6,
            )
        }
    }
}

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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "জেলার তালিকা লোড হয়নি।",
                        style = typography.bodyMedium,
                        color = colors.mutedForeground,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = onRetryMetadata, enabled = enabled) {
                        Text(
                            text = "পুনরায় লোড",
                            style = typography.labelLarge,
                            color = colors.primary,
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
    var selectedUpazilas by remember(initialDistrict, initialUpazilas) {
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
                            TextButton(
                                onClick = { selectedUpazilas = availableUpazilas.toSet() },
                            ) {
                                Text(
                                    text = "সব নির্বাচন",
                                    style = typography.labelMedium,
                                    color = colors.primary,
                                )
                            }
                            if (selectedUpazilas.isNotEmpty()) {
                                TextButton(
                                    onClick = { selectedUpazilas = emptySet() },
                                ) {
                                    Text(
                                        text = "সব মুছুন",
                                        style = typography.labelMedium,
                                        color = colors.mutedForeground,
                                    )
                                }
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
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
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
                                    modifier = Modifier.defaultMinSize(minHeight = 30.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(
                                            horizontal = 10.dp,
                                            vertical = 5.dp,
                                        ),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                                    ) {
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Outlined.Check,
                                                contentDescription = null,
                                                tint = colors.blueprintForeground,
                                                modifier = Modifier.size(13.dp),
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

@Composable
internal fun ServicePricingBuilderSection(
    services: List<ServiceCategory>,
    selectedServices: Map<String, String>,
    errorText: String?,
    enabled: Boolean,
    onToggleService: (String) -> Unit,
    onPriceChanged: (serviceId: String, rawPrice: String) -> Unit,
    onRetryMetadata: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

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
                        imageVector = MmpIcons.Briefcase,
                        contentDescription = null,
                        tint = colors.clay,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "প্রদেয় সেবা ও প্রারম্ভিক ফি *",
                        style = typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.cardForeground,
                    )
                }
                Badge(
                    text = "${BengaliNumberFormatter.formatInteger(selectedServices.size)}টি নির্বাচিত",
                    variant = if (selectedServices.isEmpty()) BadgeVariant.Secondary else BadgeVariant.BestOffer,
                )
            }

            Text(
                text = "আপনি যে সেবাগুলো প্রদান করেন সেগুলো চালু করুন এবং শুরুর ফি (টাকায়) নির্ধারণ করুন।",
                style = typography.bodyMedium,
                color = colors.mutedForeground,
            )

            if (services.isEmpty()) {
                Surface(
                    shape = MmpRadius.shapeMd,
                    color = colors.muted,
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(MmpSpacing.lg),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                    ) {
                        Text(
                            text = "বর্তমানে কোনো সেবার তালিকা লোড হয়নি।",
                            style = typography.bodyMedium,
                            color = colors.mutedForeground,
                        )
                        Button(
                            text = "পুনরায় লোড করুন",
                            variant = ButtonVariant.Outline,
                            size = ButtonSize.Default,
                            enabled = enabled,
                            onClick = onRetryMetadata,
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                ) {
                    services.forEach { category ->
                        val rawPrice = selectedServices[category.id]
                        val isSelected = rawPrice != null

                        Surface(
                            shape = MmpRadius.shapeMd,
                            color = if (isSelected) colors.primary.copy(alpha = 0.06f) else colors.muted,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isSelected) colors.primary.copy(alpha = 0.38f) else colors.border,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(MmpSpacing.md),
                                verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(end = MmpSpacing.sm),
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Text(
                                            text = category.name,
                                            style = typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.foreground,
                                        )
                                        val desc = category.description?.trim()?.takeIf { it.isNotEmpty() }
                                        if (desc != null) {
                                            Text(
                                                text = desc,
                                                style = typography.bodyMedium,
                                                color = colors.mutedForeground,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }

                                    Switch(
                                        checked = isSelected,
                                        enabled = enabled,
                                        onCheckedChange = { onToggleService(category.id) },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = colors.primaryForeground,
                                            checkedTrackColor = colors.primary,
                                        ),
                                    )
                                }

                                if (isSelected) {
                                    HorizontalDivider(thickness = 1.dp, color = colors.border)
                                    BengaliIntegerTextField(
                                        value = rawPrice.orEmpty(),
                                        onValueChange = { next -> onPriceChanged(category.id, next) },
                                        label = "প্রারম্ভিক ফি (টাকা)",
                                        placeholder = "১০০০",
                                        unitLabel = "৳",
                                        enabled = enabled,
                                        imeAction = ImeAction.Next,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (!errorText.isNullOrBlank()) {
                Text(
                    text = errorText,
                    style = typography.labelMedium,
                    color = colors.destructive,
                )
            }
        }
    }
}

@Composable
internal fun CertificateUploadSection(
    certificateUrl: String?,
    certificateFileName: String?,
    isUploading: Boolean,
    isDeleting: Boolean,
    errorText: String?,
    enabled: Boolean,
    onUploadPreparedFile: (PreparedCertificateFile) -> Unit,
    onPreparationError: (String) -> Unit,
    onDeleteCertificate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val handleUri: (android.net.Uri?) -> Unit = { uri ->
        if (uri != null) {
            coroutineScope.launch {
                when (val prep = prepareCertificateFile(context, uri)) {
                    is CertificatePrepResult.Success -> onUploadPreparedFile(prep.file)
                    is CertificatePrepResult.Error -> onPreparationError(prep.messageBn)
                }
            }
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = handleUri,
    )

    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = handleUri,
    )

    val launchImagePicker = {
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
        )
    }

    val launchDocumentPicker = {
        documentPickerLauncher.launch(
            arrayOf("application/pdf", "image/jpeg", "image/png", "image/webp"),
        )
    }

    val isBusy = isUploading || isDeleting
    val hasCertificate = !certificateUrl.isNullOrBlank()
    val isPdf = certificateFileName?.endsWith(".pdf", ignoreCase = true) == true ||
        certificateUrl?.contains(".pdf", ignoreCase = true) == true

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
                Text(
                    text = "সনদপত্র / লাইসেন্স (ঐচ্ছিক)",
                    style = typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.cardForeground,
                    modifier = Modifier.weight(1f),
                )
                if (hasCertificate) {
                    Badge(
                        text = "সংযুক্ত",
                        variant = BadgeVariant.Pro,
                        leadingIcon = MmpIcons.BadgeCheck,
                    )
                }
            }

            Text(
                text = "সার্ভে ট্রেনিং সার্টিফিকেট বা লাইসেন্স (ছবি বা PDF, সর্বোচ্চ ৫ মেগাবাইট) আপলোড করলে যাচাই প্রক্রিয়া দ্রুত হয়।",
                style = typography.bodyMedium,
                color = colors.mutedForeground,
            )

            if (isUploading || isDeleting) {
                Surface(
                    shape = MmpRadius.shapeMd,
                    color = colors.muted,
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(MmpSpacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.md),
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = colors.primary,
                        )
                        Text(
                            text = if (isUploading) "সনদপত্র আপলোড হচ্ছে..." else "সনদপত্র মুছে ফেলা হচ্ছে...",
                            style = typography.bodyMedium,
                            color = colors.foreground,
                        )
                    }
                }
            } else if (hasCertificate) {
                Surface(
                    shape = MmpRadius.shapeMd,
                    color = colors.primary.copy(alpha = 0.06f),
                    border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.30f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(MmpSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                        ) {
                            Icon(
                                imageVector = if (isPdf) Icons.Outlined.PictureAsPdf else Icons.Outlined.Description,
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.size(22.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = certificateFileName?.takeIf { it.isNotBlank() } ?: "সনদপত্র সংযুক্ত",
                                    style = typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.foreground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "আপলোড সম্পন্ন হয়েছে",
                                    style = typography.labelMedium,
                                    color = colors.mutedForeground,
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                        ) {
                            Button(
                                text = "পরিবর্তন",
                                variant = ButtonVariant.Outline,
                                size = ButtonSize.Default,
                                leadingIcon = Icons.Outlined.UploadFile,
                                enabled = enabled && !isBusy,
                                modifier = Modifier.weight(1f),
                                onClick = launchDocumentPicker,
                            )
                            Button(
                                text = "মুছুন",
                                variant = ButtonVariant.Destructive,
                                size = ButtonSize.Default,
                                leadingIcon = Icons.Outlined.DeleteOutline,
                                enabled = enabled && !isBusy,
                                modifier = Modifier.weight(1f),
                                onClick = onDeleteCertificate,
                            )
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                ) {
                    Button(
                        text = "ছবি বাছাই",
                        variant = ButtonVariant.Outline,
                        size = ButtonSize.Default,
                        leadingIcon = Icons.Outlined.PhotoLibrary,
                        enabled = enabled && !isBusy,
                        modifier = Modifier.weight(1f),
                        onClick = launchImagePicker,
                    )
                    Button(
                        text = "PDF / ফাইল",
                        variant = ButtonVariant.Secondary,
                        size = ButtonSize.Default,
                        leadingIcon = Icons.Outlined.UploadFile,
                        enabled = enabled && !isBusy,
                        modifier = Modifier.weight(1f),
                        onClick = launchDocumentPicker,
                    )
                }
            }

            if (!errorText.isNullOrBlank()) {
                Text(
                    text = errorText,
                    style = typography.labelMedium,
                    color = colors.destructive,
                )
            }
        }
    }
}

@Composable
private fun BengaliIntegerTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    unitLabel: String? = null,
    helperText: String? = null,
    errorText: String? = null,
    enabled: Boolean = true,
    imeAction: ImeAction = ImeAction.Next,
) {
    val normalizedValue = remember(value) {
        BengaliNumberFormatter.bengaliToAsciiDigits(value)
    }
    val state = rememberTextFieldState(initialText = normalizedValue)

    LaunchedEffect(normalizedValue) {
        if (state.text.toString() != normalizedValue) {
            state.edit { replace(0, length, normalizedValue) }
        }
    }

    LaunchedEffect(state) {
        snapshotFlow { state.text.toString() }.collect { current ->
            if (current != normalizedValue) {
                onValueChange(current)
            }
        }
    }

    val numericInputTransformation = remember {
        InputTransformation {
            val current = asCharSequence().toString()
            val normalized = BengaliNumberFormatter.normalizeNumericInput(
                raw = current,
                allowDecimal = false,
                allowNegative = false,
            )
            if (normalized == null) {
                revertAllChanges()
            } else if (normalized != current) {
                replace(0, length, normalized)
            }
        }
    }

    val bengaliOutputTransformation = remember {
        OutputTransformation {
            val current = asCharSequence().toString()
            val bengali = BengaliNumberFormatter.toBengaliDigits(current)
            if (bengali != current) {
                replace(0, length, bengali)
            }
        }
    }

    val isError = !errorText.isNullOrBlank()
    Field(isError = isError) {
        FieldLabel(text = label, enabled = enabled)
        FieldContent {
            Input(
                state = state,
                size = InputSize.Lg,
                placeholder = placeholder,
                enabled = enabled,
                isError = isError,
                suffix = unitLabel,
                inputTransformation = numericInputTransformation,
                outputTransformation = bengaliOutputTransformation,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = imeAction,
                ),
                textStyle = MmpTheme.typography.monoValue,
            )
            if (!helperText.isNullOrBlank()) {
                FieldDescription(text = helperText)
            }
            FieldError(message = errorText)
        }
    }
}
