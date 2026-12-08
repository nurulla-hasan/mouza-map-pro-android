package com.mouzamappro.core.designsystem.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import androidx.compose.material3.Surface as MaterialSurface

enum class BadgeVariant {
    Default,
    Secondary,
    Destructive,
    Outline,
    Ghost,
    Success,
    Info,
    Warning,
    Pending,
    Primary,
    Clay,
    Blueprint,
    Plum,
    Highlight,
    Pro,
    Free,
    BestOffer,
}

enum class BadgeSize(val horizontalPadding: Dp, val verticalPadding: Dp, val iconSize: Dp) {
    Xs(horizontalPadding = 5.dp, verticalPadding = 1.dp, iconSize = 10.dp),
    Sm(horizontalPadding = 6.dp, verticalPadding = 1.5.dp, iconSize = 12.dp),
    Default(horizontalPadding = 8.dp, verticalPadding = 3.dp, iconSize = 12.dp),
    Lg(horizontalPadding = 10.dp, verticalPadding = 4.dp, iconSize = 14.dp),
    Xl(horizontalPadding = 12.dp, verticalPadding = 5.dp, iconSize = 14.dp),
}

@Composable
fun Badge(
    text: String,
    modifier: Modifier = Modifier,
    variant: BadgeVariant = BadgeVariant.Default,
    size: BadgeSize = BadgeSize.Default,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
) {
    Badge(
        modifier = modifier,
        variant = variant,
        size = size,
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(size.iconSize),
            )
        }
        Text(
            text = text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (trailingIcon != null) {
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                modifier = Modifier.size(size.iconSize),
            )
        }
    }
}

@Composable
fun Badge(
    modifier: Modifier = Modifier,
    variant: BadgeVariant = BadgeVariant.Default,
    size: BadgeSize = BadgeSize.Default,
    content: @Composable RowScope.() -> Unit,
) {
    val (bgColor, fgColor, borderColor) = badgeStyle(variant)
    val padding = PaddingValues(horizontal = size.horizontalPadding, vertical = size.verticalPadding)
    val shape = when (size) {
        BadgeSize.Xs, BadgeSize.Sm -> RoundedCornerShape(6.dp)
        else -> MmpRadius.shapeSm
    }
    val textStyle = if (size == BadgeSize.Xs) {
        MmpTheme.typography.labelMedium.copy(
            fontSize = 9.5.sp,
            lineHeight = 12.sp,
            fontWeight = FontWeight.Bold,
        )
    } else {
        MmpTheme.typography.labelMedium
    }

    MaterialSurface(
        modifier = modifier,
        shape = shape,
        color = bgColor,
        contentColor = fgColor,
        border = borderColor?.let { BorderStroke(1.dp, it) },
    ) {
        ProvideTextStyle(value = textStyle) {
            Row(
                modifier = Modifier.padding(padding),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                content = content,
            )
        }
    }
}

private data class BadgeStyleTuple(
    val background: Color,
    val foreground: Color,
    val border: Color?,
)

@Composable
private fun badgeStyle(variant: BadgeVariant): BadgeStyleTuple {
    val c = MmpTheme.colors
    return when (variant) {
        BadgeVariant.Default, BadgeVariant.Pro -> BadgeStyleTuple(
            background = c.primary,
            foreground = c.primaryForeground,
            border = null,
        )
        BadgeVariant.Secondary -> BadgeStyleTuple(
            background = c.secondary,
            foreground = c.secondaryForeground,
            border = null,
        )
        BadgeVariant.Destructive -> BadgeStyleTuple(
            background = c.destructive.copy(alpha = 0.14f),
            foreground = c.destructive,
            border = c.destructive.copy(alpha = 0.30f),
        )
        BadgeVariant.Outline -> BadgeStyleTuple(
            background = Color.Transparent,
            foreground = c.foreground,
            border = c.border,
        )
        BadgeVariant.Ghost -> BadgeStyleTuple(
            background = c.muted.copy(alpha = 0.60f),
            foreground = c.mutedForeground,
            border = null,
        )
        BadgeVariant.Success, BadgeVariant.Primary -> BadgeStyleTuple(
            background = c.primary.copy(alpha = 0.15f),
            foreground = c.primary,
            border = c.primary.copy(alpha = 0.35f),
        )
        BadgeVariant.Info, BadgeVariant.Blueprint -> BadgeStyleTuple(
            background = c.blueprint.copy(alpha = 0.15f),
            foreground = c.blueprint,
            border = c.blueprint.copy(alpha = 0.35f),
        )
        BadgeVariant.Free -> BadgeStyleTuple(
            background = c.blueprint,
            foreground = c.blueprintForeground,
            border = null,
        )
        BadgeVariant.Warning, BadgeVariant.Pending -> BadgeStyleTuple(
            background = c.gold.copy(alpha = 0.25f),
            foreground = if (c.isDark) c.gold else c.goldForeground,
            border = c.gold.copy(alpha = 0.45f),
        )
        BadgeVariant.Clay -> BadgeStyleTuple(
            background = c.clay.copy(alpha = 0.15f),
            foreground = c.clay,
            border = c.clay.copy(alpha = 0.35f),
        )
        BadgeVariant.BestOffer -> BadgeStyleTuple(
            background = c.clay,
            foreground = c.clayForeground,
            border = null,
        )
        BadgeVariant.Plum -> BadgeStyleTuple(
            background = c.plum.copy(alpha = 0.15f),
            foreground = c.plum,
            border = c.plum.copy(alpha = 0.35f),
        )
        BadgeVariant.Highlight -> BadgeStyleTuple(
            background = c.highlight.copy(alpha = 0.22f),
            foreground = if (c.isDark) c.highlight else c.highlightForeground,
            border = c.highlight.copy(alpha = 0.50f),
        )
    }
}
