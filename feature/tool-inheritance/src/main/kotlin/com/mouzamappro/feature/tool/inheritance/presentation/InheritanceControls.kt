package com.mouzamappro.feature.tool.inheritance.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Badge
import com.mouzamappro.core.designsystem.ui.BadgeSize
import com.mouzamappro.core.designsystem.ui.BadgeVariant
import com.mouzamappro.core.designsystem.ui.Button
import com.mouzamappro.core.designsystem.ui.ButtonSize
import com.mouzamappro.core.designsystem.ui.ButtonVariant
import com.mouzamappro.core.designsystem.ui.Field
import com.mouzamappro.core.designsystem.ui.FieldLabel
import com.mouzamappro.feature.tool.inheritance.engine.InheritanceMode
import com.mouzamappro.feature.tool.inheritance.engine.InheritanceNumberFormatter

@Composable
internal fun modeAccentColor(mode: InheritanceMode): Color {
    val colors = MmpTheme.colors
    return when (mode) {
        InheritanceMode.FARAEZ -> colors.primary
        InheritanceMode.HINDU -> colors.blueprint
        InheritanceMode.ANNA -> colors.clay
        InheritanceMode.CUSTOM -> colors.plum
    }
}

/** Compact horizontal mode tab pill matching shadcn sizing without Material 48dp bloat. */
@Composable
internal fun CompactModePill(
    label: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
        Surface(
            onClick = onClick,
            modifier = modifier
                .defaultMinSize(minHeight = 32.dp)
                .semantics {
                    role = Role.Tab
                    this.selected = selected
                },
            shape = MmpRadius.shapeSm,
            color = if (selected) accentColor.copy(alpha = 0.14f) else colors.card,
            border = BorderStroke(
                width = 1.dp,
                color = if (selected) accentColor else colors.border,
            ),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = MmpSpacing.md, vertical = MmpSpacing.xs),
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = if (selected) accentColor else colors.mutedForeground,
                        modifier = Modifier.size(14.dp),
                    )
                }
                Text(
                    text = label,
                    style = typography.labelMedium,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (selected) accentColor else colors.foreground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** Compact preset chip for quick land or equal-partner presets. */
@Composable
internal fun CompactPresetChip(
    label: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
        Surface(
            onClick = onClick,
            modifier = modifier
                .defaultMinSize(minHeight = 30.dp)
                .semantics {
                    role = Role.Button
                    this.selected = selected
                },
            shape = MmpRadius.shapeSm,
            color = if (selected) accentColor.copy(alpha = 0.14f) else colors.card,
            border = BorderStroke(
                width = 1.dp,
                color = if (selected) accentColor else colors.border,
            ),
        ) {
            Box(
                modifier = Modifier.padding(horizontal = MmpSpacing.sm, vertical = MmpSpacing.xs),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = typography.labelMedium,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (selected) accentColor else colors.foreground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** Compact single choice pill used inside binary toggles (gender, alive/deceased). */
@Composable
internal fun CompactChoicePill(
    label: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
        Surface(
            onClick = onClick,
            modifier = modifier
                .defaultMinSize(minHeight = 34.dp)
                .semantics {
                    role = Role.RadioButton
                    this.selected = selected
                },
            shape = MmpRadius.shapeMd,
            color = if (selected) accentColor.copy(alpha = 0.14f) else colors.card,
            border = BorderStroke(
                width = 1.dp,
                color = if (selected) accentColor else colors.border,
            ),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = MmpSpacing.sm, vertical = MmpSpacing.xs),
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = if (selected) accentColor else colors.mutedForeground,
                        modifier = Modifier.size(14.dp),
                    )
                }
                Text(
                    text = label,
                    style = typography.labelLarge,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (selected) accentColor else colors.foreground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** Compact heir count stepper field with Bengali tabular readout and optional inline tier badge. */
@Composable
internal fun HeirCounterField(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    min: Int = 0,
    max: Int = 20,
    badgeText: String? = null,
    badgeVariant: BadgeVariant = BadgeVariant.Outline,
    accentColor: Color = MmpTheme.colors.primary,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    Field(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FieldLabel(
                text = label,
                modifier = Modifier.weight(1f),
            )
            if (!badgeText.isNullOrBlank()) {
                Badge(
                    text = badgeText,
                    variant = badgeVariant,
                    size = BadgeSize.Xs,
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
        ) {
            Button(
                icon = Icons.Rounded.Remove,
                contentDescription = "$label কমান",
                onClick = { onValueChange((value - 1).coerceAtLeast(min)) },
                variant = ButtonVariant.Outline,
                size = ButtonSize.IconSm,
                enabled = value > min,
            )
            Box(
                modifier = Modifier.defaultMinSize(minWidth = 36.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = InheritanceNumberFormatter.toBnDigits(value),
                    style = typography.monoTitle,
                    fontWeight = FontWeight.Bold,
                    color = if (value > 0) accentColor else colors.mutedForeground,
                    maxLines = 1,
                )
            }
            Button(
                icon = Icons.Rounded.Add,
                contentDescription = "$label বাড়ান",
                onClick = { onValueChange((value + 1).coerceAtMost(max)) },
                variant = ButtonVariant.Outline,
                size = ButtonSize.IconSm,
                enabled = value < max,
            )
        }
    }
}

/** Compact two-option boolean selector for alive/deceased heir states. */
@Composable
internal fun HeirBinaryChoiceField(
    label: String,
    value: Boolean,
    trueLabel: String,
    falseLabel: String,
    onValueChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = MmpTheme.colors.primary,
) {
    Field(modifier = modifier) {
        FieldLabel(text = label)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
        ) {
            CompactChoicePill(
                label = trueLabel,
                selected = value,
                accentColor = accentColor,
                onClick = { onValueChange(true) },
                modifier = Modifier.weight(1f),
            )
            CompactChoicePill(
                label = falseLabel,
                selected = !value,
                accentColor = accentColor,
                onClick = { onValueChange(false) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}
