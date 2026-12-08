package com.mouzamappro.feature.profile.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.component.MmpBottomSheet
import com.mouzamappro.core.designsystem.component.MmpButton
import com.mouzamappro.core.designsystem.component.MmpButtonSize
import com.mouzamappro.core.designsystem.component.MmpButtonVariant
import com.mouzamappro.core.designsystem.component.MmpCard
import com.mouzamappro.core.designsystem.component.MmpCardVariant
import com.mouzamappro.core.designsystem.component.MmpPasswordField
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme

/**
 * IME-safe modal bottom sheet for changing or setting an account password.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangePasswordSheet(
    oldPassword: String,
    newPassword: String,
    confirmPassword: String,
    fieldErrors: Map<String, String>,
    bannerError: String?,
    isLoading: Boolean,
    onOldPasswordChanged: (String) -> Unit,
    onNewPasswordChanged: (String) -> Unit,
    onConfirmPasswordChanged: (String) -> Unit,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    MmpBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        title = "পাসওয়ার্ড পরিবর্তন করুন",
        subtitle = "নিরাপত্তার জন্য শক্তিশালী পাসওয়ার্ড ব্যবহার করুন",
        footer = {
            MmpButton(
                text = "পাসওয়ার্ড পরিবর্তন করুন",
                loadingText = "সংরক্ষণ করা হচ্ছে...",
                variant = MmpButtonVariant.Primary,
                size = MmpButtonSize.ExtraLarge,
                leadingIcon = MmpIcons.KeyRound,
                isLoading = isLoading,
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth(),
                onClick = onSubmit,
            )
        },
    ) {
        MmpCard(
            variant = MmpCardVariant.Muted,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = "গুগল দিয়ে সাইন ইন করা অ্যাকাউন্টের জন্য প্রথমবার পাসওয়ার্ড সেট করতে চাইলে বর্তমান পাসওয়ার্ডের ঘরটি খালি রাখুন।",
                style = typography.bodyMedium,
                color = colors.mutedForeground,
            )
        }

        if (!bannerError.isNullOrBlank()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MmpRadius.shapeMd,
                color = colors.destructive.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, colors.destructive.copy(alpha = 0.35f)),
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
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = bannerError,
                        style = typography.bodyMedium,
                        color = colors.destructive,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        MmpPasswordField(
            value = oldPassword,
            onValueChange = onOldPasswordChanged,
            label = "বর্তমান পাসওয়ার্ড (ঐচ্ছিক)",
            placeholder = "বর্তমান পাসওয়ার্ড লিখুন",
            errorText = fieldErrors[ProfileViewModel.FIELD_OLD_PASSWORD],
            enabled = !isLoading,
            imeAction = ImeAction.Next,
            modifier = Modifier.fillMaxWidth(),
        )

        MmpPasswordField(
            value = newPassword,
            onValueChange = onNewPasswordChanged,
            label = "নতুন পাসওয়ার্ড",
            placeholder = "কমপক্ষে ৮ অক্ষরের পাসওয়ার্ড লিখুন",
            errorText = fieldErrors[ProfileViewModel.FIELD_NEW_PASSWORD],
            enabled = !isLoading,
            imeAction = ImeAction.Next,
            modifier = Modifier.fillMaxWidth(),
        )

        MmpPasswordField(
            value = confirmPassword,
            onValueChange = onConfirmPasswordChanged,
            label = "নতুন পাসওয়ার্ড নিশ্চিত করুন",
            placeholder = "পুনরায় নতুন পাসওয়ার্ড লিখুন",
            errorText = fieldErrors[ProfileViewModel.FIELD_CONFIRM_PASSWORD],
            enabled = !isLoading,
            imeAction = ImeAction.Done,
            onKeyboardAction = { onSubmit() },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
