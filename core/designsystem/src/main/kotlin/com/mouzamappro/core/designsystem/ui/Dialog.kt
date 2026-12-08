package com.mouzamappro.core.designsystem.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import androidx.compose.material3.Surface as MaterialSurface
import androidx.compose.ui.window.Dialog as ComposeDialog

@Composable
fun Dialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    dismissOnBackPress: Boolean = true,
    dismissOnClickOutside: Boolean = true,
    showCloseButton: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    ComposeDialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            dismissOnBackPress = dismissOnBackPress,
            dismissOnClickOutside = dismissOnClickOutside,
            decorFitsSystemWindows = false,
            usePlatformDefaultWidth = false,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .safeDrawingPadding()
                .imePadding()
                .padding(horizontal = MmpSpacing.lg, vertical = MmpSpacing.md),
            contentAlignment = Alignment.Center,
        ) {
            MaterialSurface(
                modifier = modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                shape = MmpRadius.shapeXl,
                color = MmpTheme.colors.popover,
                contentColor = MmpTheme.colors.popoverForeground,
                border = BorderStroke(1.dp, MmpTheme.colors.border),
                shadowElevation = 8.dp,
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(MmpSpacing.lg),
                        verticalArrangement = Arrangement.spacedBy(MmpSpacing.lg),
                        content = content,
                    )

                    if (showCloseButton) {
                        Button(
                            icon = Icons.Rounded.Close,
                            contentDescription = "বন্ধ করুন",
                            onClick = onDismissRequest,
                            variant = ButtonVariant.Ghost,
                            size = ButtonSize.IconSm,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(MmpSpacing.xs),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DialogHeader(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(end = MmpSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
        content = content,
    )
}

@Composable
fun DialogTitle(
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
fun DialogDescription(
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
fun DialogFooter(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Separator()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MmpTheme.colors.muted.copy(alpha = 0.50f))
                .padding(top = MmpSpacing.md),
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm, Alignment.End),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}
