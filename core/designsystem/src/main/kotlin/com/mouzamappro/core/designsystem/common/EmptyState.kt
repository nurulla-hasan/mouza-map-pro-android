package com.mouzamappro.core.designsystem.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Button
import com.mouzamappro.core.designsystem.ui.ButtonVariant

/**
 * Dashed-border empty state card with primary-tinted icon badge, title, description,
 * and optional `ui.Button` CTA matching `new/web/src/components/common/empty-state.tsx`.
 */
@Composable
fun EmptyState(
    title: String,
    description: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null,
    actionVariant: ButtonVariant = ButtonVariant.Default,
    action: (@Composable () -> Unit)? = null,
) {
    val c = MmpTheme.colors
    val t = MmpTheme.typography
    val borderColor = c.border
    val cornerRadius = MmpRadius.lg

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(MmpRadius.shapeLg)
            .background(c.card.copy(alpha = 0.50f))
            .drawBehind {
                val strokeWidth = 1.dp.toPx()
                val radiusPx = cornerRadius.toPx()
                drawRoundRect(
                    color = borderColor,
                    cornerRadius = CornerRadius(radiusPx, radiusPx),
                    style = Stroke(
                        width = strokeWidth,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f),
                    ),
                )
            }
            .padding(horizontal = MmpSpacing.xl, vertical = MmpSpacing.xxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(MmpRadius.shapeLg)
                .background(c.primary.copy(alpha = 0.10f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = c.primary,
                modifier = Modifier.size(24.dp),
            )
        }

        Column(
            modifier = Modifier.widthIn(max = 380.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
        ) {
            Text(
                text = title,
                style = t.titleMedium,
                color = c.foreground,
                textAlign = TextAlign.Center,
            )
            Text(
                text = description,
                style = t.bodyMedium,
                color = c.mutedForeground,
                textAlign = TextAlign.Center,
            )
        }

        when {
            action != null -> action()
            !actionText.isNullOrBlank() && onActionClick != null -> {
                Button(
                    text = actionText,
                    onClick = onActionClick,
                    variant = actionVariant,
                )
            }
        }
    }
}
