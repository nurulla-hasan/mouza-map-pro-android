package com.mouzamappro.feature.surveyor.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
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
import com.mouzamappro.core.designsystem.ui.Spinner
import com.mouzamappro.core.designsystem.ui.SpinnerSize
import com.mouzamappro.feature.surveyor.domain.ServiceCategory
import com.mouzamappro.feature.surveyor.domain.SurveyorApplication
import com.mouzamappro.feature.surveyor.domain.SurveyorVerificationStatus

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
    isLoadingMetadata: Boolean = false,
    metadataErrorBn: String? = null,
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
                        if (isLoadingMetadata) {
                            Spinner(size = SpinnerSize.Default, color = colors.primary)
                            Text(
                                text = "সেবার তালিকা লোড হচ্ছে...",
                                style = typography.bodyMedium,
                                color = colors.mutedForeground,
                            )
                        } else {
                            Text(
                                text = metadataErrorBn ?: "বর্তমানে কোনো সেবার তালিকা লোড হয়নি।",
                                style = typography.bodyMedium,
                                color = if (metadataErrorBn != null) colors.destructive else colors.mutedForeground,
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
    val latestNormalizedValue by rememberUpdatedState(normalizedValue)
    val latestOnValueChange by rememberUpdatedState(onValueChange)
    val state = rememberTextFieldState(initialText = normalizedValue)

    LaunchedEffect(normalizedValue) {
        if (state.text.toString() != normalizedValue) {
            state.edit { replace(0, length, normalizedValue) }
        }
    }

    LaunchedEffect(state) {
        snapshotFlow { state.text.toString() }.collect { current ->
            if (current != latestNormalizedValue) {
                latestOnValueChange(current)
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
