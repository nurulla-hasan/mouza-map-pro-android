package com.mouzamappro.core.designsystem.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import kotlin.math.PI
import kotlin.math.sin

enum class MmpBrandLoaderSize(val dimension: Dp) {
    Small(56.dp),
    Medium(80.dp),
    Large(96.dp),
}

/**
 * Branded emerald mouza-plot pulse & radar ripple loader mirroring `new/web`'s `MouzaBrandLoader`.
 */
@Composable
fun MmpBrandLoader(
    modifier: Modifier = Modifier,
    label: String = "লোড হচ্ছে...",
    showLabel: Boolean = true,
    fullScreen: Boolean = false,
    size: MmpBrandLoaderSize = MmpBrandLoaderSize.Medium,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    val transition = rememberInfiniteTransition(label = "mmp_brand_loader")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "mmp_brand_loader_phase",
    )

    fun pulseAlpha(offset: Float): Float {
        val wave = sin(((phase + offset) % 1f) * 2.0 * PI).toFloat()
        return 0.72f + 0.28f * ((wave + 1f) * 0.5f)
    }

    val plotAlphas = floatArrayOf(
        pulseAlpha(0.00f),
        pulseAlpha(0.20f),
        pulseAlpha(0.40f),
        pulseAlpha(0.60f),
    )

    val containerModifier = if (fullScreen) {
        modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(MmpSpacing.lg)
    } else {
        modifier
    }

    Column(
        modifier = containerModifier.semantics { contentDescription = label },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm, Alignment.CenterVertically),
    ) {
        MmpBrandMarkCanvas(
            containerColor = colors.primary,
            plotColor = colors.primaryForeground,
            sunColor = colors.highlight,
            plotAlphas = plotAlphas,
            rippleProgress = phase,
            rippleColor = colors.gold,
            modifier = Modifier.size(size.dimension),
        )

        if (showLabel && label.isNotBlank()) {
            Text(
                text = label,
                style = typography.bodyMedium,
                color = colors.mutedForeground,
            )
        }
    }
}
