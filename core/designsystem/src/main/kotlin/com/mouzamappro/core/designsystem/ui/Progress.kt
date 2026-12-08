package com.mouzamappro.core.designsystem.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpTheme

@Composable
fun Progress(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = MmpTheme.colors.primary,
    trackColor: Color = MmpTheme.colors.muted,
) {
    LinearProgressIndicator(
        progress = { progress.coerceIn(0f, 1f) },
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(MmpRadius.shapeFull),
        color = color,
        trackColor = trackColor,
        strokeCap = StrokeCap.Round,
    )
}

@Composable
fun Progress(
    modifier: Modifier = Modifier,
    color: Color = MmpTheme.colors.primary,
    trackColor: Color = MmpTheme.colors.muted,
) {
    LinearProgressIndicator(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(MmpRadius.shapeFull),
        color = color,
        trackColor = trackColor,
        strokeCap = StrokeCap.Round,
    )
}
