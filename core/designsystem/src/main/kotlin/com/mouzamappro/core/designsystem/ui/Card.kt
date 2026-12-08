package com.mouzamappro.core.designsystem.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import androidx.compose.material3.Surface as MaterialSurface

enum class CardVariant {
    Default,
    Glass,
    Outlined,
    Muted,
    Accent,
}

enum class CardSize(val padding: Dp) {
    Default(MmpSpacing.lg),
    Sm(MmpSpacing.md),
}

@Composable
fun Card(
    modifier: Modifier = Modifier,
    variant: CardVariant = CardVariant.Default,
    size: CardSize = CardSize.Default,
    content: @Composable ColumnScope.() -> Unit,
) {
    val (containerColor, contentColor, borderColor, elevation) = cardStyle(variant)

    MaterialSurface(
        modifier = modifier,
        shape = MmpRadius.shapeLg,
        color = containerColor,
        contentColor = contentColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = elevation,
    ) {
        Column(
            modifier = Modifier.padding(size.padding),
            verticalArrangement = Arrangement.spacedBy(size.padding),
            content = content,
        )
    }
}

@Composable
fun Card(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    variant: CardVariant = CardVariant.Default,
    size: CardSize = CardSize.Default,
    content: @Composable ColumnScope.() -> Unit,
) {
    val (containerColor, contentColor, borderColor, elevation) = cardStyle(variant)

    MaterialSurface(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = MmpRadius.shapeLg,
        color = containerColor,
        contentColor = contentColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = elevation,
    ) {
        Column(
            modifier = Modifier.padding(size.padding),
            verticalArrangement = Arrangement.spacedBy(size.padding),
            content = content,
        )
    }
}

@Composable
fun CardHeader(
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
            content = content,
        )
        if (action != null) {
            Box(modifier = Modifier.padding(start = MmpSpacing.sm)) {
                action()
            }
        }
    }
}

@Composable
fun CardTitle(
    text: String,
    modifier: Modifier = Modifier,
) {
    CardTitle(modifier = modifier) {
        Text(text = text)
    }
}

@Composable
fun CardTitle(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    ProvideTextStyle(value = MmpTheme.typography.titleLarge) {
        Box(modifier = modifier) {
            content()
        }
    }
}

@Composable
fun CardDescription(
    text: String,
    modifier: Modifier = Modifier,
) {
    CardDescription(modifier = modifier) {
        Text(text = text)
    }
}

@Composable
fun CardDescription(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalContentColor provides MmpTheme.colors.mutedForeground) {
        ProvideTextStyle(value = MmpTheme.typography.bodyMedium) {
            Box(modifier = modifier) {
                content()
            }
        }
    }
}

@Composable
fun CardAction(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(modifier = modifier, contentAlignment = Alignment.TopEnd) {
        content()
    }
}

@Composable
fun CardContent(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
        content = content,
    )
}

@Composable
fun CardFooter(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Separator()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MmpTheme.colors.muted.copy(alpha = 0.50f))
                .padding(horizontal = MmpSpacing.lg, vertical = MmpSpacing.md),
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm, Alignment.End),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

private data class CardStyleTuple(
    val containerColor: androidx.compose.ui.graphics.Color,
    val contentColor: androidx.compose.ui.graphics.Color,
    val borderColor: androidx.compose.ui.graphics.Color,
    val elevation: Dp,
)

@Composable
private fun cardStyle(variant: CardVariant): CardStyleTuple {
    val c = MmpTheme.colors
    return when (variant) {
        CardVariant.Default -> CardStyleTuple(
            containerColor = c.card,
            contentColor = c.cardForeground,
            borderColor = c.border,
            elevation = 1.dp,
        )
        CardVariant.Glass -> CardStyleTuple(
            containerColor = c.card.copy(alpha = 0.78f),
            contentColor = c.cardForeground,
            borderColor = c.border.copy(alpha = 0.70f),
            elevation = 0.dp,
        )
        CardVariant.Outlined -> CardStyleTuple(
            containerColor = c.background,
            contentColor = c.foreground,
            borderColor = c.border,
            elevation = 0.dp,
        )
        CardVariant.Muted -> CardStyleTuple(
            containerColor = c.muted,
            contentColor = c.foreground,
            borderColor = c.border.copy(alpha = 0.60f),
            elevation = 0.dp,
        )
        CardVariant.Accent -> CardStyleTuple(
            containerColor = c.accent,
            contentColor = c.accentForeground,
            borderColor = c.border,
            elevation = 0.dp,
        )
    }
}
