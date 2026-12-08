package com.mouzamappro.feature.calculation.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Button
import com.mouzamappro.core.designsystem.ui.ButtonSize
import com.mouzamappro.core.designsystem.ui.ButtonVariant
import com.mouzamappro.core.designsystem.ui.Field
import com.mouzamappro.core.designsystem.ui.FieldContent
import com.mouzamappro.core.designsystem.ui.FieldError
import com.mouzamappro.core.designsystem.ui.FieldLabel
import com.mouzamappro.core.designsystem.ui.Input
import com.mouzamappro.core.designsystem.ui.Sheet
import com.mouzamappro.core.designsystem.ui.SheetFooter

/**
 * IME-safe Design System v2 bottom sheet for PRO-gated calculation metadata editing (`name` & `mapName`).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculationEditSheet(
    state: CalculationEditState,
    onNameChange: (String) -> Unit,
    onMapNameChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val isSaving = state.isSaving
    val latestIsSaving by rememberUpdatedState(isSaving)
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { !latestIsSaving },
    )

    Sheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        sheetState = sheetState,
        title = "হিসাব সম্পাদনা করুন",
        description = "হিসাব ও ম্যাপ ফাইলের নাম হালনাগাদ করুন",
        showCloseButton = !isSaving,
    ) {
        if (!state.bannerError.isNullOrBlank()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MmpRadius.shapeMd,
                color = colors.destructive.copy(alpha = 0.12f),
                border = BorderStroke(HairlineBorderWidth, colors.destructive.copy(alpha = 0.35f)),
            ) {
                Row(
                    modifier = Modifier.padding(MmpSpacing.md),
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = MmpIcons.AlertCircle,
                        contentDescription = null,
                        tint = colors.destructive,
                        modifier = Modifier.size(MmpSpacing.lg),
                    )
                    Text(
                        text = state.bannerError,
                        style = typography.bodyMedium,
                        color = colors.destructive,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        val nameError = state.fieldErrors["name"]
        Field(isError = !nameError.isNullOrBlank()) {
            FieldLabel(text = "হিসাবের নাম", enabled = !isSaving)
            FieldContent {
                Input(
                    value = state.name,
                    onValueChange = onNameChange,
                    placeholder = "যেমন: দাগ ১০১ - উত্তর পাড়া",
                    enabled = !isSaving,
                    isError = !nameError.isNullOrBlank(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth(),
                )
                FieldError(message = nameError)
            }
        }

        val mapNameError = state.fieldErrors["mapName"]
        Field(isError = !mapNameError.isNullOrBlank()) {
            FieldLabel(text = "ম্যাপ ফাইলের নাম (ঐচ্ছিক)", enabled = !isSaving)
            FieldContent {
                Input(
                    value = state.mapName,
                    onValueChange = onMapNameChange,
                    placeholder = "যেমন: মৌজা_সিট_০৪.jpg",
                    enabled = !isSaving,
                    isError = !mapNameError.isNullOrBlank(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    modifier = Modifier.fillMaxWidth(),
                )
                FieldError(message = mapNameError)
            }
        }

        SheetFooter {
            Button(
                text = "বাতিল",
                onClick = onDismiss,
                variant = ButtonVariant.Outline,
                size = ButtonSize.Default,
                enabled = !isSaving,
            )
            Button(
                text = "সংরক্ষণ করুন",
                loadingText = "সংরক্ষণ হচ্ছে...",
                onClick = onSubmit,
                variant = ButtonVariant.Default,
                size = ButtonSize.Default,
                loading = isSaving,
            )
        }
    }
}

private val HairlineBorderWidth = 1.dp
