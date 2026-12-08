package com.mouzamappro.core.designsystem.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Button
import com.mouzamappro.core.designsystem.ui.ButtonSize
import com.mouzamappro.core.designsystem.ui.ButtonVariant
import com.mouzamappro.core.designsystem.ui.Separator

enum class TopBarVariant {
    Solid,
    Floating,
}

/**
 * WindowInsets-aware top bar for content screens and full-screen map/studio tools.
 * Enforces `48.dp` touch target for navigation back and never hardcodes status-bar heights.
 */
@Composable
fun TopBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onNavigateBack: (() -> Unit)? = null,
    backContentDescription: String = "পেছনে যান",
    leadingContent: (@Composable () -> Unit)? = null,
    variant: TopBarVariant = TopBarVariant.Solid,
    containerColor: Color? = null,
    shadowElevation: Dp = 2.dp,
    applySystemBarInsets: Boolean = true,
    showBottomDivider: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val c = MmpTheme.colors
    val t = MmpTheme.typography

    val resolvedContainerColor = containerColor ?: when (variant) {
        TopBarVariant.Solid -> c.card
        TopBarVariant.Floating -> c.popover.copy(alpha = 0.94f)
    }

    val insetModifier = if (applySystemBarInsets) {
        Modifier
            .statusBarsPadding()
            .displayCutoutPadding()
    } else {
        Modifier
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = resolvedContainerColor,
        contentColor = c.foreground,
        shadowElevation = shadowElevation,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(insetModifier)
                    .defaultMinSize(minHeight = 52.dp)
                    .padding(horizontal = MmpSpacing.md, vertical = MmpSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
            ) {
                when {
                    onNavigateBack != null -> {
                        Button(
                            icon = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = backContentDescription,
                            onClick = onNavigateBack,
                            variant = ButtonVariant.Ghost,
                            size = ButtonSize.Icon,
                        )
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
                            style = t.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = c.foreground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            style = t.labelMedium,
                            color = c.mutedForeground,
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
                Separator()
            }
        }
    }
}
