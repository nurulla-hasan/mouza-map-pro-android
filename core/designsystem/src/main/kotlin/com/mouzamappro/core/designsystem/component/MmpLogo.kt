package com.mouzamappro.core.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme

enum class MmpLogoVariant {
    Full,
    Compact,
    Monochrome,
}

enum class MmpLogoSize(val markSize: Dp) {
    Small(32.dp),
    Medium(40.dp),
    Large(48.dp),
}

/**
 * Mouza Map Pro brand mark and Bengali wordmark (`মৌজা ম্যাপ প্রো`) matching `new/web`'s `Logo`.
 */
@Composable
fun MmpLogo(
    modifier: Modifier = Modifier,
    variant: MmpLogoVariant = MmpLogoVariant.Full,
    size: MmpLogoSize = MmpLogoSize.Medium,
    showTagline: Boolean = false,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val showWordmark = variant != MmpLogoVariant.Compact

    val containerColor = if (variant == MmpLogoVariant.Monochrome) colors.foreground else colors.primary
    val plotColor = if (variant == MmpLogoVariant.Monochrome) colors.background else colors.primaryForeground
    val sunColor = if (variant == MmpLogoVariant.Monochrome) colors.background else colors.highlight

    val wordmarkBaseStyle = when (size) {
        MmpLogoSize.Small -> typography.titleMedium
        MmpLogoSize.Medium -> typography.titleLarge
        MmpLogoSize.Large -> typography.headlineMedium
    }.copy(fontWeight = FontWeight.Bold)

    val wordmarkStyle = if (variant == MmpLogoVariant.Monochrome) {
        wordmarkBaseStyle.copy(color = colors.foreground)
    } else {
        wordmarkBaseStyle.copy(
            brush = Brush.horizontalGradient(listOf(colors.primary, colors.clay)),
        )
    }

    Row(
        modifier = if (!showWordmark) {
            modifier.semantics { contentDescription = "মৌজা ম্যাপ প্রো" }
        } else {
            modifier
        },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
    ) {
        MmpBrandMarkCanvas(
            containerColor = containerColor,
            plotColor = plotColor,
            sunColor = sunColor,
            modifier = Modifier.size(size.markSize),
        )

        if (showWordmark) {
            Column(verticalArrangement = Arrangement.Center) {
                Text(
                    text = "মৌজা ম্যাপ প্রো",
                    style = wordmarkStyle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (showTagline) {
                    Text(
                        text = "ডিজিটাল ভূমি পরিমাপ",
                        style = typography.labelMedium,
                        color = colors.mutedForeground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
internal fun MmpBrandMarkCanvas(
    containerColor: Color,
    plotColor: Color,
    sunColor: Color,
    modifier: Modifier = Modifier,
    plotAlphas: FloatArray? = null,
    rippleProgress: Float? = null,
    rippleColor: Color = Color.Unspecified,
) {
    Canvas(modifier = modifier) {
        val scaleX = size.width / 120f
        val scaleY = size.height / 120f

        drawRoundRect(
            color = containerColor,
            topLeft = Offset(4f * scaleX, 4f * scaleY),
            size = Size(112f * scaleX, 112f * scaleY),
            cornerRadius = CornerRadius(28f * scaleX, 28f * scaleY),
        )

        fun polygon(vararg pts: Float): Path = Path().apply {
            moveTo(pts[0] * scaleX, pts[1] * scaleY)
            var i = 2
            while (i < pts.size) {
                lineTo(pts[i] * scaleX, pts[i + 1] * scaleY)
                i += 2
            }
            close()
        }

        val alpha1 = plotAlphas?.getOrElse(0) { 1f } ?: 1f
        val alpha2 = plotAlphas?.getOrElse(1) { 1f } ?: 1f
        val alpha3 = plotAlphas?.getOrElse(2) { 1f } ?: 1f
        val alpha4 = plotAlphas?.getOrElse(3) { 1f } ?: 1f

        drawPath(polygon(22f, 39f, 39f, 30f, 39f, 54f, 22f, 70f), plotColor.copy(alpha = alpha1))
        drawPath(polygon(22f, 75f, 39f, 59f, 39f, 87f, 22f, 95f), plotColor.copy(alpha = alpha2))
        drawPath(
            polygon(42.5f, 31f, 60f, 54f, 77.5f, 31f, 77.5f, 55f, 60f, 77f, 42.5f, 55f),
            plotColor.copy(alpha = alpha2),
        )
        drawPath(polygon(42.5f, 60f, 58.25f, 79.5f, 58.25f, 95f, 42.5f, 87f), plotColor.copy(alpha = alpha3))
        drawPath(polygon(61.75f, 79.5f, 77.5f, 60f, 77.5f, 87f, 61.75f, 95f), plotColor.copy(alpha = alpha3))
        drawPath(polygon(81f, 30f, 98f, 39f, 98f, 70f, 81f, 54f), plotColor.copy(alpha = alpha4))
        drawPath(polygon(81f, 59f, 98f, 75f, 98f, 95f, 81f, 87f), plotColor.copy(alpha = alpha4))

        if (rippleProgress != null && rippleColor != Color.Unspecified) {
            val radius = (9f + 11f * rippleProgress) * scaleX
            val strokeAlpha = (1f - rippleProgress).coerceIn(0f, 1f) * 0.85f
            drawCircle(
                color = rippleColor.copy(alpha = strokeAlpha),
                radius = radius,
                center = Offset(60f * scaleX, 34f * scaleY),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f * scaleX),
            )
        }

        drawCircle(
            color = sunColor,
            radius = 7.5f * scaleX,
            center = Offset(60f * scaleX, 34f * scaleY),
        )
    }
}
