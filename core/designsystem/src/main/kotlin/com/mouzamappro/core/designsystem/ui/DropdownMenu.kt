package com.mouzamappro.core.designsystem.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import androidx.compose.material3.DropdownMenu as MaterialDropdownMenu
import androidx.compose.material3.DropdownMenuItem as MaterialDropdownMenuItem

enum class DropdownMenuItemVariant {
    Default,
    Destructive,
}

@Composable
fun DropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    offset: DpOffset = DpOffset(0.dp, 4.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    MaterialDropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        offset = offset,
        shape = MmpRadius.shapeLg,
        containerColor = MmpTheme.colors.popover,
        border = BorderStroke(1.dp, MmpTheme.colors.border),
        shadowElevation = 6.dp,
        content = content,
    )
}

@Composable
fun DropdownMenuItem(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: DropdownMenuItemVariant = DropdownMenuItemVariant.Default,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    enabled: Boolean = true,
) {
    val c = MmpTheme.colors
    val textColor = when {
        !enabled -> c.mutedForeground.copy(alpha = 0.50f)
        variant == DropdownMenuItemVariant.Destructive -> c.destructive
        else -> c.popoverForeground
    }
    val iconColor = when {
        !enabled -> c.mutedForeground.copy(alpha = 0.50f)
        variant == DropdownMenuItemVariant.Destructive -> c.destructive
        else -> c.mutedForeground
    }

    MaterialDropdownMenuItem(
        text = {
            Text(
                text = text,
                style = MmpTheme.typography.bodyMedium,
            )
        },
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
        leadingIcon = leadingIcon?.let { icon ->
            {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            }
        },
        trailingIcon = trailingIcon?.let { icon ->
            {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            }
        },
        enabled = enabled,
        colors = MenuDefaults.itemColors(
            textColor = textColor,
            leadingIconColor = iconColor,
            trailingIconColor = iconColor,
            disabledTextColor = c.mutedForeground.copy(alpha = 0.50f),
            disabledLeadingIconColor = c.mutedForeground.copy(alpha = 0.50f),
            disabledTrailingIconColor = c.mutedForeground.copy(alpha = 0.50f),
        ),
    )
}

@Composable
fun DropdownMenuLabel(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = MmpTheme.typography.labelMedium,
        color = MmpTheme.colors.mutedForeground,
        modifier = modifier.padding(horizontal = MmpSpacing.md, vertical = MmpSpacing.xs),
    )
}

@Composable
fun DropdownMenuSeparator(
    modifier: Modifier = Modifier,
) {
    Separator(modifier = modifier.padding(vertical = MmpSpacing.xs))
}
