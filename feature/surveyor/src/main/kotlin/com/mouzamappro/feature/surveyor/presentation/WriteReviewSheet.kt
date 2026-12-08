package com.mouzamappro.feature.surveyor.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.common.FormInput
import com.mouzamappro.core.designsystem.common.FormTextType
import com.mouzamappro.core.designsystem.common.StarRating
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Button
import com.mouzamappro.core.designsystem.ui.ButtonVariant
import com.mouzamappro.core.designsystem.ui.Field
import com.mouzamappro.core.designsystem.ui.FieldError
import com.mouzamappro.core.designsystem.ui.FieldLabel
import com.mouzamappro.core.designsystem.ui.Sheet
import com.mouzamappro.core.designsystem.ui.SheetFooter

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun WriteReviewSheet(
    surveyorName: String,
    suggestedServices: List<String>,
    rating: Int,
    serviceName: String,
    comment: String,
    fieldErrors: Map<String, String>,
    bannerError: String?,
    isSubmitting: Boolean,
    onRatingChange: (Int) -> Unit,
    onServiceNameChange: (String) -> Unit,
    onCommentChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    Sheet(
        onDismissRequest = onDismiss,
        title = "রিভিউ লিখুন",
        description = surveyorName.takeIf { it.isNotBlank() }?.let { "$it সম্পর্কে আপনার অভিজ্ঞতা জানান" },
    ) {
        if (!bannerError.isNullOrBlank()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MmpRadius.shapeMd,
                color = colors.destructive.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, colors.destructive.copy(alpha = 0.32f)),
            ) {
                Text(
                    text = bannerError,
                    style = typography.bodyMedium,
                    color = colors.destructive,
                    modifier = Modifier.padding(MmpSpacing.md),
                )
            }
        }

        Field(isError = fieldErrors.containsKey("rating")) {
            FieldLabel(text = "রেটিং দিন")
            StarRating(
                rating = rating.toFloat(),
                onRate = onRatingChange,
                showNumericValue = true,
            )
            FieldError(message = fieldErrors["rating"])
        }

        if (suggestedServices.isNotEmpty()) {
            Field {
                FieldLabel(text = "কোন সেবা নিয়েছেন? (ঐচ্ছিক)")
                CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                    ) {
                        suggestedServices.forEach { suggestion ->
                            val isSelected = serviceName.equals(suggestion, ignoreCase = true)
                            Surface(
                                onClick = {
                                    onServiceNameChange(if (isSelected) "" else suggestion)
                                },
                                shape = MmpRadius.shapeMd,
                                color = if (isSelected) colors.primary else colors.muted,
                                contentColor = if (isSelected) colors.primaryForeground else colors.foreground,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) colors.primary else colors.border,
                                ),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 32.dp)
                                    .semantics {
                                        role = Role.Checkbox
                                        selected = isSelected
                                    },
                            ) {
                                Box(
                                    modifier = Modifier.padding(
                                        horizontal = MmpSpacing.md,
                                        vertical = MmpSpacing.xs,
                                    ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = suggestion,
                                        style = typography.labelMedium,
                                        color = if (isSelected) colors.primaryForeground else colors.foreground,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        FormInput(
            value = serviceName,
            onValueChange = onServiceNameChange,
            label = "সেবার নাম (ঐচ্ছিক)",
            placeholder = "যেমন: জমি পরিমাপ ও সীমানা নির্ধারণ",
            errorText = fieldErrors["serviceName"],
            enabled = !isSubmitting,
        )

        FormInput(
            value = comment,
            onValueChange = onCommentChange,
            label = "আপনার মতামত",
            placeholder = "কাজের মান, সময়ানুবর্তিতা ও ব্যবহার সম্পর্কে লিখুন...",
            type = FormTextType.Textarea,
            errorText = fieldErrors["comment"],
            enabled = !isSubmitting,
            minLines = 3,
            maxLines = 6,
        )

        SheetFooter {
            Button(
                text = "বাতিল",
                variant = ButtonVariant.Outline,
                enabled = !isSubmitting,
                onClick = onDismiss,
                modifier = Modifier.weight(1f),
            )
            Button(
                text = "রিভিউ জমা দিন",
                variant = ButtonVariant.Default,
                loading = isSubmitting,
                loadingText = "জমা হচ্ছে...",
                onClick = onSubmit,
                modifier = Modifier.weight(1f),
            )
        }
    }
}
