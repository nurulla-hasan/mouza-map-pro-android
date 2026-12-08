package com.mouzamappro.app.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mouzamappro.app.version.AppUpdateState
import com.mouzamappro.core.designsystem.common.ConfirmationModal
import com.mouzamappro.core.designsystem.common.EmptyState
import com.mouzamappro.core.designsystem.common.Modal
import com.mouzamappro.core.designsystem.common.ScreenScaffold
import com.mouzamappro.core.designsystem.common.TopBar
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Button
import com.mouzamappro.core.designsystem.ui.ButtonVariant

@Composable
internal fun AppUpdateDialogHost(
    updateState: AppUpdateState,
    onOpenDownloadUrl: (String) -> Unit,
    onDismissOptional: () -> Unit,
) {
    when (updateState) {
        AppUpdateState.None -> Unit
        is AppUpdateState.ForceUpdate -> {
            Modal(
                open = true,
                onDismissRequest = {},
                title = "নতুন আপডেট আবশ্যক",
                description = "সংস্করণ ${updateState.latestVersion}",
                showCloseButton = false,
                dismissOnBackPress = false,
                dismissOnClickOutside = false,
                footer = {
                    Button(
                        text = "আপডেট করুন",
                        variant = ButtonVariant.Default,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onOpenDownloadUrl(updateState.downloadUrl) },
                    )
                },
            ) {
                Text(
                    text = updateState.releaseNotes?.takeIf { it.isNotBlank() }
                        ?: "অ্যাপটি ব্যবহার চালিয়ে যেতে সর্বশেষ সংস্করণে (${updateState.latestVersion}) আপডেট করুন।",
                    style = MmpTheme.typography.bodyLarge,
                    color = MmpTheme.colors.popoverForeground,
                )
            }
        }
        is AppUpdateState.OptionalUpdate -> {
            ConfirmationModal(
                open = true,
                onDismissRequest = onDismissOptional,
                onConfirm = {
                    onDismissOptional()
                    onOpenDownloadUrl(updateState.downloadUrl)
                },
                title = "নতুন আপডেট পাওয়া গেছে",
                description = updateState.releaseNotes?.takeIf { it.isNotBlank() }
                    ?: "নতুন সংস্করণ (${updateState.latestVersion}) পাওয়া গেছে। আপনি কি এখনই আপডেট করতে চান?",
                confirmText = "আপডেট করুন",
                cancelText = "পরে",
                media = {
                    Icon(
                        imageVector = Icons.Outlined.SystemUpdate,
                        contentDescription = null,
                        tint = MmpTheme.colors.primary,
                        modifier = Modifier.size(22.dp),
                    )
                },
            )
        }
    }
}

@Composable
internal fun SurveyorAuthRequiredGuardScreen(
    title: String,
    subtitle: String,
    onNavigateBack: () -> Unit,
    onRequireLogin: () -> Unit,
) {
    ScreenScaffold(
        topBar = {
            TopBar(
                title = title,
                showBottomDivider = false,
                onNavigateBack = onNavigateBack,
            )
        },
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            EmptyState(
                title = "সাইন ইন প্রয়োজন",
                description = subtitle,
                icon = MmpIcons.User,
                actionText = "সাইন ইন করুন",
                onActionClick = onRequireLogin,
            )
        }
    }
}
