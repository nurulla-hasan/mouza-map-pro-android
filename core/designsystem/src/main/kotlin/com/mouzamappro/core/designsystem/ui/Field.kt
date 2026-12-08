package com.mouzamappro.core.designsystem.ui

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
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme

enum class FieldOrientation {
    Vertical,
    Horizontal,
}

@Composable
fun FieldSet(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.lg),
        content = content,
    )
}

@Composable
fun FieldLegend(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = MmpTheme.typography.titleMedium,
        color = MmpTheme.colors.foreground,
        modifier = modifier.padding(bottom = MmpSpacing.xs),
    )
}

@Composable
fun FieldGroup(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.lg),
        content = content,
    )
}

@Composable
fun Field(
    modifier: Modifier = Modifier,
    orientation: FieldOrientation = FieldOrientation.Vertical,
    isError: Boolean = false,
    content: @Composable () -> Unit,
) {
    val contentColor = if (isError) MmpTheme.colors.destructive else MmpTheme.colors.foreground
    CompositionLocalProvider(LocalContentColor provides contentColor) {
        when (orientation) {
            FieldOrientation.Vertical -> Column(
                modifier = modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                content()
            }
            FieldOrientation.Horizontal -> Row(
                modifier = modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                content()
            }
        }
    }
}

@Composable
fun FieldContent(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
        content = content,
    )
}

@Composable
fun FieldLabel(
    text: String,
    modifier: Modifier = Modifier,
    required: Boolean = false,
    enabled: Boolean = true,
) {
    Label(
        text = text,
        modifier = modifier,
        required = required,
        enabled = enabled,
    )
}

@Composable
fun FieldLabel(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    Label(
        modifier = modifier,
        enabled = enabled,
        content = content,
    )
}

@Composable
fun FieldDescription(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = MmpTheme.typography.bodyMedium,
        color = MmpTheme.colors.mutedForeground,
        modifier = modifier,
    )
}

@Composable
fun FieldError(
    message: String?,
    modifier: Modifier = Modifier,
) {
    if (message.isNullOrBlank()) return
    Text(
        text = message,
        style = MmpTheme.typography.labelMedium,
        color = MmpTheme.colors.destructive,
        modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
}

@Composable
fun FieldSeparator(
    modifier: Modifier = Modifier,
    label: String? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
    ) {
        Separator(modifier = Modifier.weight(1f))
        if (!label.isNullOrBlank()) {
            ProvideTextStyle(value = MmpTheme.typography.labelMedium) {
                Box(modifier = Modifier.padding(horizontal = MmpSpacing.xs)) {
                    Text(
                        text = label,
                        color = MmpTheme.colors.mutedForeground,
                    )
                }
            }
            Separator(modifier = Modifier.weight(1f))
        }
    }
}
