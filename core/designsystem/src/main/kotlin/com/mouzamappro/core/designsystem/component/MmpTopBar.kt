package com.mouzamappro.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme

enum class MmpTopBarVariant {
    Solid,
    Floating,
}

/**
 * WindowInsets-aware top bar for content screens and full-screen map/studio tools.
 * Never uses hardcoded status-bar heights.
 */
@Composable
fun MmpTopBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onNavigateBack: (() -> Unit)? = null,
    backContentDescription: String = "পেছনে যান",
    leadingContent: (@Composable () -> Unit)? = null,
    variant: MmpTopBarVariant = MmpTopBarVariant.Solid,
    containerColor: androidx.compose.ui.graphics.Color? = null,
    shadowElevation: androidx.compose.ui.unit.Dp = 0.dp,
    applySystemBarInsets: Boolean = true,
    showBottomDivider: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    val resolvedContainerColor = containerColor ?: when (variant) {
        MmpTopBarVariant.Solid -> colors.background
        MmpTopBarVariant.Floating -> colors.popover.copy(alpha = 0.94f)
    }

    val insetModifier = if (applySystemBarInsets) {
        Modifier.statusBarsPadding().displayCutoutPadding()
    } else {
        Modifier
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = resolvedContainerColor,
        contentColor = colors.foreground,
        shadowElevation = shadowElevation,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(insetModifier)
                    .defaultMinSize(minHeight = 46.dp)
                    .padding(horizontal = MmpSpacing.md, vertical = 0.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
            ) {
                when {
                    onNavigateBack != null -> {
                        IconButton(
                            onClick = onNavigateBack,
                            modifier = Modifier.size(42.dp),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = backContentDescription,
                                tint = colors.foreground,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                    leadingContent != null -> {
                        Row(
                            modifier = Modifier.padding(start = MmpSpacing.sm),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            leadingContent()
                        }
                    }
                }

                val startTextPadding = if (onNavigateBack == null && leadingContent == null) {
                    MmpSpacing.sm
                } else {
                    0.dp
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = startTextPadding, end = MmpSpacing.sm),
                    verticalArrangement = Arrangement.Center,
                ) {
                    if (title.isNotBlank()) {
                        Text(
                            text = title,
                            style = typography.titleLarge,
                            color = colors.foreground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            style = typography.labelMedium,
                            color = colors.mutedForeground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                    content = actions,
                )
            }

            if (showBottomDivider) {
                HorizontalDivider(thickness = 1.dp, color = colors.border)
            }
        }
    }
}
