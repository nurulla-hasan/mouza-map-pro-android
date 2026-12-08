package com.mouzamappro.core.designsystem.ui

import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpTheme
import androidx.compose.material3.Slider as MaterialSlider

@Composable
fun Slider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
) {
    val c = MmpTheme.colors
    MaterialSlider(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
        enabled = enabled,
        valueRange = valueRange,
        steps = steps,
        onValueChangeFinished = onValueChangeFinished,
        colors = SliderDefaults.colors(
            thumbColor = c.primary,
            activeTrackColor = c.primary,
            inactiveTrackColor = c.muted,
            activeTickColor = c.primaryForeground,
            inactiveTickColor = c.mutedForeground.copy(alpha = 0.40f),
            disabledThumbColor = c.mutedForeground,
            disabledActiveTrackColor = c.primary.copy(alpha = 0.40f),
            disabledInactiveTrackColor = c.muted.copy(alpha = 0.60f),
        ),
    )
}
