package com.mouzamappro.core.designsystem.ui

import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.mouzamappro.core.designsystem.theme.MmpTheme
import androidx.compose.material3.Switch as MaterialSwitch

@Composable
fun Switch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val c = MmpTheme.colors
    MaterialSwitch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier.minimumInteractiveComponentSize(),
        enabled = enabled,
        colors = SwitchDefaults.colors(
            checkedThumbColor = c.primaryForeground,
            checkedTrackColor = c.primary,
            checkedBorderColor = Color.Transparent,
            uncheckedThumbColor = if (c.isDark) c.foreground else c.background,
            uncheckedTrackColor = c.input,
            uncheckedBorderColor = Color.Transparent,
            disabledCheckedThumbColor = c.primaryForeground.copy(alpha = 0.60f),
            disabledCheckedTrackColor = c.primary.copy(alpha = 0.45f),
            disabledUncheckedThumbColor = c.mutedForeground.copy(alpha = 0.60f),
            disabledUncheckedTrackColor = c.muted,
        ),
    )
}
