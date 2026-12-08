package com.mouzamappro.core.designsystem.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme

@Composable
fun AlertDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    dismissOnBackPress: Boolean = true,
    dismissOnClickOutside: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        modifier = modifier.widthIn(max = 420.dp),
        dismissOnBackPress = dismissOnBackPress,
        dismissOnClickOutside = dismissOnClickOutside,
        showCloseButton = false,
        content = content,
    )
}

@Composable
fun AlertDialog(
    onDismissRequest: () -> Unit,
    title: String,
    description: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    confirmText: String = "নিশ্চিত করুন",
    cancelText: String = "বাতিল",
    destructive: Boolean = false,
    isLoading: Boolean = false,
    media: (@Composable () -> Unit)? = null,
) {
    AlertDialog(
        onDismissRequest = { if (!isLoading) onDismissRequest() },
        modifier = modifier,
        dismissOnBackPress = !isLoading,
        dismissOnClickOutside = false,
    ) {
        AlertDialogHeader {
            if (media != null) {
                AlertDialogMedia { media() }
            }
            AlertDialogTitle(text = title)
            AlertDialogDescription(text = description)
        }
        AlertDialogFooter {
            AlertDialogCancel(
                text = cancelText,
                onClick = onDismissRequest,
                enabled = !isLoading,
            )
            AlertDialogAction(
                text = confirmText,
                onClick = onConfirm,
                variant = if (destructive) ButtonVariant.Destructive else ButtonVariant.Default,
                loading = isLoading,
            )
        }
    }
}

@Composable
fun AlertDialogHeader(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
        content = content,
    )
}

@Composable
fun AlertDialogMedia(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(MmpRadius.shapeMd)
            .background(MmpTheme.colors.muted),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
fun AlertDialogTitle(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = MmpTheme.typography.titleLarge,
        color = MmpTheme.colors.popoverForeground,
        modifier = modifier,
    )
}

@Composable
fun AlertDialogDescription(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = MmpTheme.typography.bodyMedium,
        color = MmpTheme.colors.mutedForeground,
        modifier = modifier,
    )
}

@Composable
fun AlertDialogFooter(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = MmpSpacing.xs),
        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm, Alignment.End),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

@Composable
fun AlertDialogAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.Default,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    Button(
        text = text,
        onClick = onClick,
        modifier = modifier,
        variant = variant,
        enabled = enabled,
        loading = loading,
    )
}

@Composable
fun AlertDialogCancel(
    text: String = "বাতিল",
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        text = text,
        onClick = onClick,
        modifier = modifier,
        variant = ButtonVariant.Outline,
        enabled = enabled,
    )
}
