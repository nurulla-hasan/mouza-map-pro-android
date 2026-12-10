package com.mouzamappro.core.designsystem.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.ButtonVariant

/**
 * Shared floating bottom toolbar matching web `StudioFloatingDock` for all interactive canvas tools.
 * Renders a pill-compact translucent surface that wraps content up to viewport width and scrolls
 * horizontally on narrow phones.
 */
@Composable
fun CanvasFloatingDock(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = MmpTheme.colors

    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
        Surface(
            modifier = modifier
                .navigationBarsPadding()
                .padding(horizontal = MmpSpacing.sm, vertical = MmpSpacing.md),
            shape = MmpRadius.shapeLg,
            color = colors.card.copy(alpha = 0.95f),
            border = BorderStroke(1.dp, colors.border),
            shadowElevation = 6.dp,
        ) {
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically,
                content = content,
            )
        }
    }
}

/**
 * Compact 40dp square icon action button styled consistently for [CanvasFloatingDock].
 */
@Composable
fun FloatingDockIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.Ghost,
    enabled: Boolean = true,
) {
    val (containerColor, contentColor, border) = resolveDockColors(variant, enabled)

    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
        Surface(
            onClick = onClick,
            enabled = enabled,
            modifier = modifier
                .size(40.dp)
                .semantics { role = Role.Button },
            shape = MmpRadius.shapeMd,
            color = containerColor,
            contentColor = contentColor,
            border = border,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = contentColor,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

/**
 * Compact 38dp label+icon chip button inside [CanvasFloatingDock] (for zoom/fit indicators or mode labels).
 */
@Composable
fun FloatingDockChipButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    variant: ButtonVariant = ButtonVariant.Outline,
    enabled: Boolean = true,
) {
    val (containerColor, contentColor, border) = resolveDockColors(variant, enabled)
    val typography = MmpTheme.typography

    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
        Surface(
            onClick = onClick,
            enabled = enabled,
            modifier = modifier
                .height(38.dp)
                .defaultMinSize(minWidth = 40.dp)
                .semantics { role = Role.Button },
            shape = MmpRadius.shapeMd,
            color = containerColor,
            contentColor = contentColor,
            border = border,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Text(
                    text = text,
                    style = typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Vertical divider separating logical tool groups inside [CanvasFloatingDock].
 */
@Composable
fun FloatingDockSeparator(
    modifier: Modifier = Modifier,
) {
    VerticalDivider(
        modifier = modifier
            .padding(horizontal = 3.dp)
            .height(24.dp),
        thickness = 1.dp,
        color = MmpTheme.colors.border,
    )
}

@Composable
private fun resolveDockColors(
    variant: ButtonVariant,
    enabled: Boolean,
): Triple<Color, Color, BorderStroke?> {
    val colors = MmpTheme.colors
    val (bg, fg, border) = when (variant) {
        ButtonVariant.Default -> Triple(colors.primary, colors.primaryForeground, null)
        ButtonVariant.Highlight -> Triple(colors.accent, colors.accentForeground, null)
        ButtonVariant.Outline -> Triple(colors.card, colors.foreground, BorderStroke(1.dp, colors.border))
        ButtonVariant.Secondary -> Triple(colors.secondary, colors.secondaryForeground, null)
        ButtonVariant.Destructive -> Triple(colors.destructive, colors.destructiveForeground, null)
        else -> Triple(Color.Transparent, colors.foreground, null)
    }
    val effectiveFg = if (enabled) fg else fg.copy(alpha = 0.38f)
    val effectiveBg = if (enabled || bg == Color.Transparent) bg else bg.copy(alpha = 0.55f)
    return Triple(effectiveBg, effectiveFg, border)
}
