package com.mouzamappro.core.designsystem.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpTheme

/**
 * Animated shimmer loading skeleton respecting `MmpTheme.colors.muted`.
 */
@Composable
fun MmpSkeleton(
    modifier: Modifier = Modifier,
    shape: Shape = MmpRadius.shapeMd,
) {
    val colors = MmpTheme.colors
    val transition = rememberInfiniteTransition(label = "mmp_skeleton")
    val translateAnim by transition.animateFloat(
        initialValue = -300f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "mmp_skeleton_shimmer",
    )

    val base = colors.muted
    val highlight = colors.foreground.copy(alpha = if (colors.isDark) 0.09f else 0.06f)
    val brush = Brush.linearGradient(
        colors = listOf(base, highlight, base),
        start = Offset(translateAnim, 0f),
        end = Offset(translateAnim + 280f, 160f),
    )

    Box(
        modifier = modifier
            .clip(shape)
            .background(brush)
            .semantics { contentDescription = "লোড হচ্ছে" },
    )
}
