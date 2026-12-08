package com.mouzamappro.core.designsystem.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import androidx.compose.material3.ModalBottomSheet as MaterialModalBottomSheet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Sheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    title: String? = null,
    description: String? = null,
    showCloseButton: Boolean = true,
    scrollable: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    MaterialModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier.statusBarsPadding(),
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = MmpRadius.xxl, topEnd = MmpRadius.xxl),
        containerColor = MmpTheme.colors.popover,
        contentColor = MmpTheme.colors.popoverForeground,
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = MmpSpacing.sm, bottom = MmpSpacing.xs)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(MmpRadius.shapeFull)
                    .background(MmpTheme.colors.mutedForeground.copy(alpha = 0.35f)),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .then(if (scrollable) Modifier.verticalScroll(rememberScrollState()) else Modifier)
                .padding(horizontal = MmpSpacing.lg, vertical = MmpSpacing.md),
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
        ) {
            if (!title.isNullOrBlank() || !description.isNullOrBlank() || showCloseButton) {
                SheetHeader(
                    title = title,
                    description = description,
                    onClose = if (showCloseButton) onDismissRequest else null,
                )
            }
            content()
        }
    }
}

@Composable
fun SheetHeader(
    title: String?,
    modifier: Modifier = Modifier,
    description: String? = null,
    bordered: Boolean = false,
    onClose: (() -> Unit)? = null,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
            ) {
                if (!title.isNullOrBlank()) {
                    SheetTitle(text = title)
                }
                if (!description.isNullOrBlank()) {
                    SheetDescription(text = description)
                }
            }
            if (onClose != null) {
                Button(
                    icon = Icons.Rounded.Close,
                    contentDescription = "বন্ধ করুন",
                    onClick = onClose,
                    variant = ButtonVariant.Ghost,
                    size = ButtonSize.IconSm,
                )
            }
        }
        if (bordered) {
            Separator(modifier = Modifier.padding(top = MmpSpacing.sm))
        }
    }
}

@Composable
fun SheetTitle(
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
fun SheetDescription(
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
fun SheetFooter(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = MmpSpacing.sm),
        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm, Alignment.End),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}
