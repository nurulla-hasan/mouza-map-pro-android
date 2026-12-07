package com.mouzamappro.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme

/**
 * Keyboard-safe confirmation dialog with Bengali default actions (`নিশ্চিত করুন` / `বাতিল`).
 */
@Composable
fun MmpConfirmationDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    confirmText: String = "নিশ্চিত করুন",
    dismissText: String = "বাতিল",
    isDestructive: Boolean = false,
    isLoading: Boolean = false,
    icon: ImageVector? = null,
    secondaryActionText: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
    isSecondaryDestructive: Boolean = false,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    MmpDialog(
        onDismissRequest = {
            if (!isLoading) onDismiss()
        },
        modifier = modifier,
        title = title,
        showCloseButton = !isLoading,
        dismissOnBackPress = !isLoading,
        dismissOnClickOutside = !isLoading,
        footer = {
            if (secondaryActionText != null && onSecondaryAction != null) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                ) {
                    MmpButton(
                        text = confirmText,
                        variant = if (isDestructive) {
                            MmpButtonVariant.Destructive
                        } else {
                            MmpButtonVariant.Primary
                        },
                        isLoading = isLoading,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onConfirm,
                    )
                    MmpButton(
                        text = secondaryActionText,
                        variant = if (isSecondaryDestructive) {
                            MmpButtonVariant.Destructive
                        } else {
                            MmpButtonVariant.Outline
                        },
                        enabled = !isLoading,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onSecondaryAction,
                    )
                    MmpButton(
                        text = dismissText,
                        variant = MmpButtonVariant.Ghost,
                        enabled = !isLoading,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onDismiss,
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MmpButton(
                        text = dismissText,
                        variant = MmpButtonVariant.Outline,
                        enabled = !isLoading,
                        onClick = onDismiss,
                    )
                    MmpButton(
                        text = confirmText,
                        variant = if (isDestructive) {
                            MmpButtonVariant.Destructive
                        } else {
                            MmpButtonVariant.Primary
                        },
                        isLoading = isLoading,
                        onClick = onConfirm,
                    )
                }
            }
        },
    ) {
        if (icon != null) {
            val iconAccent = if (isDestructive) colors.destructive else colors.primary
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(MmpRadius.shapeMd)
                    .background(iconAccent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconAccent,
                    modifier = Modifier.size(22.dp),
                )
            }
        }

        Text(
            text = message,
            style = typography.bodyLarge,
            color = colors.popoverForeground,
        )
    }
}
