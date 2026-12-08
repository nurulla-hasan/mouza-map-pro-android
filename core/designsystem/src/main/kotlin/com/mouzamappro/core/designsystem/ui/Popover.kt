package com.mouzamappro.core.designsystem.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import androidx.compose.material3.Surface as MaterialSurface

@Composable
fun Popover(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    alignment: Alignment = Alignment.TopStart,
    offset: IntOffset = IntOffset(0, 8),
    content: @Composable ColumnScope.() -> Unit,
) {
    if (!expanded) return

    Popup(
        alignment = alignment,
        offset = offset,
        onDismissRequest = onDismissRequest,
        properties = PopupProperties(
            focusable = true,
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
        ),
    ) {
        MaterialSurface(
            modifier = modifier.widthIn(min = 200.dp, max = 320.dp),
            shape = MmpRadius.shapeLg,
            color = MmpTheme.colors.popover,
            contentColor = MmpTheme.colors.popoverForeground,
            border = BorderStroke(1.dp, MmpTheme.colors.border),
            shadowElevation = 6.dp,
        ) {
            Column(
                modifier = Modifier.padding(MmpSpacing.md),
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                content = content,
            )
        }
    }
}

@Composable
fun PopoverHeader(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
        content = content,
    )
}

@Composable
fun PopoverTitle(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = MmpTheme.typography.titleMedium,
        color = MmpTheme.colors.popoverForeground,
        modifier = modifier,
    )
}

@Composable
fun PopoverDescription(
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
