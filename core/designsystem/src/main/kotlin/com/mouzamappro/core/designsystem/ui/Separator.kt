package com.mouzamappro.core.designsystem.ui

import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpTheme

enum class SeparatorOrientation {
    Horizontal,
    Vertical,
}

@Composable
fun Separator(
    modifier: Modifier = Modifier,
    orientation: SeparatorOrientation = SeparatorOrientation.Horizontal,
    thickness: Dp = 1.dp,
    color: Color = MmpTheme.colors.border,
) {
    when (orientation) {
        SeparatorOrientation.Horizontal -> HorizontalDivider(
            modifier = modifier,
            thickness = thickness,
            color = color,
        )
        SeparatorOrientation.Vertical -> VerticalDivider(
            modifier = modifier,
            thickness = thickness,
            color = color,
        )
    }
}
