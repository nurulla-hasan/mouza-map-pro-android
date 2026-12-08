package com.mouzamappro.core.designsystem.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.material3.Button as MaterialButton
import androidx.compose.material3.IconButton as MaterialIconButton
import androidx.compose.material3.OutlinedButton as MaterialOutlinedButton
import androidx.compose.material3.TextButton as MaterialTextButton

enum class ButtonVariant {
    Default,
    Highlight,
    Blueprint,
    Clay,
    Outline,
    Secondary,
    Ghost,
    Destructive,
    Link,
}

enum class ButtonSize(
    val minHeight: Dp,
    val horizontalPadding: Dp,
    val iconSize: Dp,
    val isIconOnly: Boolean = false,
) {
    Xs(minHeight = 30.dp, horizontalPadding = MmpSpacing.sm, iconSize = 14.dp),
    Sm(minHeight = 34.dp, horizontalPadding = MmpSpacing.md, iconSize = 15.dp),
    Default(minHeight = 38.dp, horizontalPadding = MmpSpacing.lg, iconSize = 16.dp),
    Lg(minHeight = 42.dp, horizontalPadding = MmpSpacing.xl, iconSize = 17.dp),
    Xl(minHeight = 46.dp, horizontalPadding = MmpSpacing.xl, iconSize = 18.dp),
    TwoXl(minHeight = 50.dp, horizontalPadding = MmpSpacing.xxl, iconSize = 20.dp),
    Icon(minHeight = 36.dp, horizontalPadding = 0.dp, iconSize = 18.dp, isIconOnly = true),
    IconXs(minHeight = 30.dp, horizontalPadding = 0.dp, iconSize = 15.dp, isIconOnly = true),
    IconSm(minHeight = 32.dp, horizontalPadding = 0.dp, iconSize = 16.dp, isIconOnly = true),
    IconLg(minHeight = 40.dp, horizontalPadding = 0.dp, iconSize = 20.dp, isIconOnly = true),
    IconXl(minHeight = 44.dp, horizontalPadding = 0.dp, iconSize = 22.dp, isIconOnly = true),
}

@Composable
fun Button(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.Default,
    size: ButtonSize = ButtonSize.Default,
    enabled: Boolean = true,
    loading: Boolean = false,
    loadingText: String? = null,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        variant = variant,
        size = size,
        enabled = enabled,
        loading = loading,
        loadingText = loadingText,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
    ) {
        Text(
            text = if (loading && loadingText != null) loadingText else text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.Default,
    size: ButtonSize = ButtonSize.Default,
    enabled: Boolean = true,
    loading: Boolean = false,
    loadingText: String? = null,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val effectiveEnabled = enabled && !loading
    val colors = buttonColors(variant)
    val shape = MmpRadius.shapeMd
    val minModifier = modifier.defaultMinSize(minWidth = 36.dp, minHeight = size.minHeight)
    val contentPadding = PaddingValues(
        horizontal = size.horizontalPadding,
        vertical = 4.dp,
    )

    val innerContent: @Composable RowScope.() -> Unit = {
        ProvideTextStyle(value = MmpTheme.typography.labelLarge) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                if (loading) {
                    Spinner(
                        size = SpinnerSize.Sm,
                        color = colors.contentColor,
                        contentDescriptionText = loadingText ?: "লোড হচ্ছে",
                    )
                    if (loadingText != null) {
                        Text(
                            text = loadingText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    } else {
                        content()
                    }
                } else {
                    if (leadingIcon != null) {
                        Icon(
                            imageVector = leadingIcon,
                            contentDescription = null,
                            modifier = Modifier.size(size.iconSize),
                        )
                    }
                    content()
                    if (trailingIcon != null) {
                        Icon(
                            imageVector = trailingIcon,
                            contentDescription = null,
                            modifier = Modifier.size(size.iconSize),
                        )
                    }
                }
            }
        }
    }

    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
        when (variant) {
            ButtonVariant.Outline -> MaterialOutlinedButton(
                onClick = onClick,
                modifier = minModifier,
                enabled = effectiveEnabled,
                shape = shape,
                colors = colors,
                border = BorderStroke(1.dp, MmpTheme.colors.border),
                contentPadding = contentPadding,
                content = innerContent,
            )
            ButtonVariant.Ghost, ButtonVariant.Link -> MaterialTextButton(
                onClick = onClick,
                modifier = minModifier,
                enabled = effectiveEnabled,
                shape = shape,
                colors = colors,
                contentPadding = contentPadding,
                content = innerContent,
            )
            else -> MaterialButton(
                onClick = onClick,
                modifier = minModifier,
                enabled = effectiveEnabled,
                shape = shape,
                colors = colors,
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 0.dp,
                    disabledElevation = 0.dp,
                ),
                contentPadding = contentPadding,
                content = innerContent,
            )
        }
    }
}

@Composable
fun Button(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.Ghost,
    size: ButtonSize = ButtonSize.Icon,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    val effectiveEnabled = enabled && !loading
    val colors = buttonColors(variant)
    val targetSize = if (size.isIconOnly) size.minHeight else 40.dp

    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
        if (variant == ButtonVariant.Ghost || variant == ButtonVariant.Link) {
            MaterialIconButton(
                onClick = onClick,
                modifier = modifier.size(targetSize),
                enabled = effectiveEnabled,
            ) {
                if (loading) {
                    Spinner(size = SpinnerSize.Sm, color = colors.contentColor)
                } else {
                    Icon(
                        imageVector = icon,
                        contentDescription = contentDescription,
                        tint = colors.contentColor,
                        modifier = Modifier.size(size.iconSize),
                    )
                }
            }
        } else {
            MaterialButton(
                onClick = onClick,
                modifier = modifier.size(targetSize),
                enabled = effectiveEnabled,
                shape = MmpRadius.shapeMd,
                colors = colors,
                border = if (variant == ButtonVariant.Outline) {
                    BorderStroke(1.dp, MmpTheme.colors.border)
                } else {
                    null
                },
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 0.dp,
                    disabledElevation = 0.dp,
                ),
                contentPadding = PaddingValues(0.dp),
            ) {
                if (loading) {
                    Spinner(size = SpinnerSize.Sm, color = colors.contentColor)
                } else {
                    Icon(
                        imageVector = icon,
                        contentDescription = contentDescription,
                        modifier = Modifier.size(size.iconSize),
                    )
                }
            }
        }
    }
}

@Composable
private fun buttonColors(variant: ButtonVariant): ButtonColors {
    val c = MmpTheme.colors
    val (container, content) = when (variant) {
        ButtonVariant.Default -> c.primary to c.primaryForeground
        ButtonVariant.Highlight -> c.highlight to c.highlightForeground
        ButtonVariant.Blueprint -> c.blueprint to c.blueprintForeground
        ButtonVariant.Clay -> c.clay to c.clayForeground
        ButtonVariant.Outline -> Color.Transparent to c.foreground
        ButtonVariant.Secondary -> c.secondary to c.secondaryForeground
        ButtonVariant.Ghost -> Color.Transparent to c.foreground
        ButtonVariant.Destructive -> c.destructive.copy(alpha = 0.12f) to c.destructive
        ButtonVariant.Link -> Color.Transparent to c.primary
    }
    return ButtonDefaults.buttonColors(
        containerColor = container,
        contentColor = content,
        disabledContainerColor = container.copy(alpha = 0.45f),
        disabledContentColor = content.copy(alpha = 0.45f),
    )
}
