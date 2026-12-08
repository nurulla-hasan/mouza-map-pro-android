package com.mouzamappro.core.designsystem.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpTheme

enum class SpinnerSize(val dp: Dp) {
    Sm(16.dp),
    Default(20.dp),
    Lg(24.dp),
    Xl(32.dp),
}

/**
 * Mouza-themed orbital spinner matching `new/web/src/components/ui/spinner.tsx`.
 */
@Composable
fun Spinner(
    modifier: Modifier = Modifier,
    size: SpinnerSize = SpinnerSize.Default,
    color: Color = MmpTheme.colors.primary,
    contentDescriptionText: String = "লোড হচ্ছে",
) {
    val transition = rememberInfiniteTransition(label = "spinner_orbit")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "spinner_angle",
    )

    Canvas(
        modifier = modifier
            .size(size.dp)
            .semantics { contentDescription = contentDescriptionText },
    ) {
        val strokeWidth = (this.size.minDimension * 0.085f).coerceAtLeast(1.5f)
        val radius = (this.size.minDimension - strokeWidth) / 2f
        val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
        val arcSize = Size(radius * 2f, radius * 2f)

        // Outer subtle track
        drawCircle(
            color = color.copy(alpha = 0.20f),
            radius = radius,
            style = Stroke(width = strokeWidth * 0.85f),
        )

        // Cardinal compass ticks
        val tickLen = this.size.minDimension * 0.09f
        val tickStroke = strokeWidth * 0.75f
        val tickColor = color.copy(alpha = 0.45f)
        val cx = center.x
        val cy = center.y
        drawLine(tickColor, Offset(cx, 0f), Offset(cx, tickLen), tickStroke, StrokeCap.Round)
        drawLine(tickColor, Offset(cx, this.size.height - tickLen), Offset(cx, this.size.height), tickStroke, StrokeCap.Round)
        drawLine(tickColor, Offset(0f, cy), Offset(tickLen, cy), tickStroke, StrokeCap.Round)
        drawLine(tickColor, Offset(this.size.width - tickLen, cy), Offset(this.size.width, cy), tickStroke, StrokeCap.Round)

        // Orbiting dual arcs
        rotate(degrees = angle) {
            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = 72f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )
            drawArc(
                color = color.copy(alpha = 0.65f),
                startAngle = 90f,
                sweepAngle = 72f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )
        }

        // Center survey point
        drawCircle(
            color = color,
            radius = (this.size.minDimension * 0.08f).coerceAtLeast(1.5f),
        )
    }
}
