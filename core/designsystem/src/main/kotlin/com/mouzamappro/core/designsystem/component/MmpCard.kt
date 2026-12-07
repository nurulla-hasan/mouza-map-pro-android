package com.mouzamappro.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme

enum class MmpCardVariant {
    Elevated,
    Outlined,
    Muted,
    Accent,
}

/**
 * Semantic card container using `MmpRadius.lg` (`16.dp`) and `MmpTheme.colors.*` surface tokens.
 */
@Composable
fun MmpCard(
    modifier: Modifier = Modifier,
    variant: MmpCardVariant = MmpCardVariant.Outlined,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(MmpSpacing.lg),
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = MmpTheme.colors

    val containerColor = when (variant) {
        MmpCardVariant.Elevated -> colors.card
        MmpCardVariant.Outlined -> colors.card
        MmpCardVariant.Muted -> colors.muted
        MmpCardVariant.Accent -> colors.accent
    }
    val contentColor = when (variant) {
        MmpCardVariant.Elevated, MmpCardVariant.Outlined -> colors.cardForeground
        MmpCardVariant.Muted -> colors.foreground
        MmpCardVariant.Accent -> colors.accentForeground
    }
    val border = when (variant) {
        MmpCardVariant.Elevated -> BorderStroke(1.dp, colors.border.copy(alpha = 0.65f))
        MmpCardVariant.Outlined -> BorderStroke(1.dp, colors.border)
        MmpCardVariant.Muted -> BorderStroke(1.dp, colors.border.copy(alpha = 0.50f))
        MmpCardVariant.Accent -> BorderStroke(1.dp, colors.primary.copy(alpha = 0.28f))
    }
    val shadowElevation = if (variant == MmpCardVariant.Elevated && !colors.isDark) 2.dp else 0.dp

    if (onClick != null) {
        Surface(
            onClick = onClick,
            enabled = enabled,
            modifier = modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
            shape = MmpRadius.shapeLg,
            color = containerColor,
            contentColor = contentColor,
            border = border,
            shadowElevation = shadowElevation,
        ) {
            Column(
                modifier = Modifier.padding(contentPadding),
                content = content,
            )
        }
    } else {
        Surface(
            modifier = modifier,
            shape = MmpRadius.shapeLg,
            color = containerColor,
            contentColor = contentColor,
            border = border,
            shadowElevation = shadowElevation,
        ) {
            Column(
                modifier = Modifier.padding(contentPadding),
                content = content,
            )
        }
    }
}
