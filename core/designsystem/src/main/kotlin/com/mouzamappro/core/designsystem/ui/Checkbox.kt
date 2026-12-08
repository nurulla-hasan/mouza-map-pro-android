package com.mouzamappro.core.designsystem.ui

import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.mouzamappro.core.designsystem.theme.MmpTheme
import androidx.compose.material3.Checkbox as MaterialCheckbox

@Composable
fun Checkbox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val c = MmpTheme.colors
    MaterialCheckbox(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier.minimumInteractiveComponentSize(),
        enabled = enabled,
        colors = CheckboxDefaults.colors(
            checkedColor = c.primary,
            uncheckedColor = c.mutedForeground,
            checkmarkColor = c.primaryForeground,
            disabledCheckedColor = c.primary.copy(alpha = 0.45f),
            disabledUncheckedColor = c.mutedForeground.copy(alpha = 0.40f),
            disabledIndeterminateColor = Color.Transparent,
        ),
    )
}
