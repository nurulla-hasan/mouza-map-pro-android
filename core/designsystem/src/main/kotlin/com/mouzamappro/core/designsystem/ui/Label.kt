package com.mouzamappro.core.designsystem.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme

enum class LabelSize {
    Default,
    Xs,
}

enum class LabelTone {
    Default,
    Muted,
}

@Composable
fun Label(
    text: String,
    modifier: Modifier = Modifier,
    size: LabelSize = LabelSize.Default,
    tone: LabelTone = LabelTone.Default,
    required: Boolean = false,
    enabled: Boolean = true,
) {
    Label(
        modifier = modifier,
        size = size,
        tone = tone,
        enabled = enabled,
    ) {
        Text(text = text)
        if (required) {
            Text(
                text = "*",
                color = MmpTheme.colors.destructive,
            )
        }
    }
}

@Composable
fun Label(
    modifier: Modifier = Modifier,
    size: LabelSize = LabelSize.Default,
    tone: LabelTone = LabelTone.Default,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val baseColor = when (tone) {
        LabelTone.Default -> MmpTheme.colors.foreground
        LabelTone.Muted -> MmpTheme.colors.mutedForeground
    }
    val contentColor = if (enabled) baseColor else baseColor.copy(alpha = 0.50f)
    val style = when (size) {
        LabelSize.Default -> MmpTheme.typography.labelLarge
        LabelSize.Xs -> MmpTheme.typography.labelMedium
    }

    CompositionLocalProvider(LocalContentColor provides contentColor) {
        ProvideTextStyle(value = style) {
            Row(
                modifier = modifier,
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                content = content,
            )
        }
    }
}
