package com.mouzamappro.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme

enum class MmpButtonVariant {
    Primary,
    Secondary,
    Outline,
    Ghost,
    Destructive,
    Clay,
    Blueprint,
}

enum class MmpButtonSize(
    val minHeight: Dp,
    val horizontalPadding: Dp,
    val iconSize: Dp,
) {
    Default(minHeight = 42.dp, horizontalPadding = 14.dp, iconSize = 16.dp),
    Large(minHeight = 46.dp, horizontalPadding = 18.dp, iconSize = 18.dp),
    ExtraLarge(minHeight = 48.dp, horizontalPadding = 20.dp, iconSize = 19.dp),
    Icon(minHeight = 42.dp, horizontalPadding = 0.dp, iconSize = 18.dp),
}

/**
 * Primary action button enforcing `48.dp+` minimum touch targets and semantic variants.
 */
@Composable
fun MmpButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: MmpButtonVariant = MmpButtonVariant.Primary,
    size: MmpButtonSize = MmpButtonSize.Default,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    loadingText: String? = null,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val palette = resolveButtonPalette(variant, colors)

    val textStyle = when (size) {
        MmpButtonSize.ExtraLarge -> typography.titleMedium
        MmpButtonSize.Large, MmpButtonSize.Default, MmpButtonSize.Icon -> typography.labelLarge
    }

    val contentPadding = when (size) {
        MmpButtonSize.Icon -> PaddingValues(0.dp)
        MmpButtonSize.Default -> PaddingValues(horizontal = size.horizontalPadding, vertical = 6.dp)
        MmpButtonSize.Large -> PaddingValues(horizontal = size.horizontalPadding, vertical = 8.dp)
        MmpButtonSize.ExtraLarge -> PaddingValues(horizontal = size.horizontalPadding, vertical = 10.dp)
    }

    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        shape = MmpRadius.shapeMd,
        contentPadding = contentPadding,
        border = palette.borderColor?.let { BorderStroke(1.dp, it) },
        colors = ButtonDefaults.buttonColors(
            containerColor = palette.container,
            contentColor = palette.content,
            disabledContainerColor = palette.container.copy(alpha = if (palette.container.alpha == 0f) 0f else 0.48f),
            disabledContentColor = palette.content.copy(alpha = 0.55f),
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            disabledElevation = 0.dp,
        ),
        modifier = modifier.defaultMinSize(minWidth = 42.dp, minHeight = size.minHeight),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(size.iconSize),
                    color = palette.content,
                    strokeWidth = 2.dp,
                )
            } else if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    modifier = Modifier.size(size.iconSize),
                )
            }

            val resolvedLabel = if (isLoading && loadingText != null) loadingText else text
            if (resolvedLabel.isNotEmpty() && size != MmpButtonSize.Icon) {
                Text(
                    text = resolvedLabel,
                    style = textStyle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (!isLoading && trailingIcon != null && size != MmpButtonSize.Icon) {
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    modifier = Modifier.size(size.iconSize),
                )
            }
        }
    }
}

/**
 * Accessible `48.dp` icon-only `MmpButton` overload using the same variant system.
 */
@Composable
fun MmpButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: MmpButtonVariant = MmpButtonVariant.Outline,
    enabled: Boolean = true,
    isLoading: Boolean = false,
) {
    val colors = MmpTheme.colors
    val palette = resolveButtonPalette(variant, colors)

    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        shape = MmpRadius.shapeMd,
        contentPadding = PaddingValues(0.dp),
        border = palette.borderColor?.let { BorderStroke(1.dp, it) },
        colors = ButtonDefaults.buttonColors(
            containerColor = palette.container,
            contentColor = palette.content,
            disabledContainerColor = palette.container.copy(alpha = if (palette.container.alpha == 0f) 0f else 0.48f),
            disabledContentColor = palette.content.copy(alpha = 0.55f),
        ),
        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
        modifier = modifier.defaultMinSize(minWidth = 42.dp, minHeight = 42.dp),
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = palette.content,
                strokeWidth = 2.dp,
            )
        } else {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

private data class ButtonPalette(
    val container: Color,
    val content: Color,
    val borderColor: Color? = null,
)

private fun resolveButtonPalette(
    variant: MmpButtonVariant,
    colors: com.mouzamappro.core.designsystem.theme.MmpColors,
): ButtonPalette = when (variant) {
    MmpButtonVariant.Primary -> ButtonPalette(
        container = colors.primary,
        content = colors.primaryForeground,
    )
    MmpButtonVariant.Secondary -> ButtonPalette(
        container = colors.secondary,
        content = colors.secondaryForeground,
    )
    MmpButtonVariant.Outline -> ButtonPalette(
        container = colors.background,
        content = colors.foreground,
        borderColor = colors.border,
    )
    MmpButtonVariant.Ghost -> ButtonPalette(
        container = Color.Transparent,
        content = colors.foreground,
    )
    MmpButtonVariant.Destructive -> ButtonPalette(
        container = colors.destructive,
        content = colors.destructiveForeground,
    )
    MmpButtonVariant.Clay -> ButtonPalette(
        container = colors.clay,
        content = colors.clayForeground,
    )
    MmpButtonVariant.Blueprint -> ButtonPalette(
        container = colors.blueprint,
        content = colors.blueprintForeground,
    )
}
