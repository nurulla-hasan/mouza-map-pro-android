package com.mouzamappro.core.designsystem.common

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

enum class BrandLoaderSize(val dimension: Dp) {
    Small(56.dp),
    Medium(80.dp),
    Large(96.dp),
}

/**
 * Branded emerald mouza-plot pulse & gold radar ripple loader built on [BrandMarkCanvas],
 * mirroring `new/web/src/components/common/brand-loader.tsx`.
 */
@Composable
fun BrandLoader(
    modifier: Modifier = Modifier,
    label: String = "লোড হচ্ছে...",
    showLabel: Boolean = true,
    fullScreen: Boolean = false,
    size: BrandLoaderSize = BrandLoaderSize.Medium,
) {
    val c = MmpTheme.colors
    val t = MmpTheme.typography

    val transition = rememberInfiniteTransition(label = "brand_loader")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "brand_loader_phase",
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
            .background(c.background)
            .padding(MmpSpacing.lg)
    } else {
        modifier
    }

    Column(
        modifier = containerModifier.semantics { contentDescription = label },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm, Alignment.CenterVertically),
    ) {
        BrandMarkCanvas(
            containerColor = c.primary,
            plotColor = c.primaryForeground,
            sunColor = c.highlight,
            plotAlphas = plotAlphas,
            rippleProgress = phase,
            rippleColor = c.gold,
            modifier = Modifier.size(size.dimension),
        )

        if (showLabel && label.isNotBlank()) {
            Text(
                text = label,
                style = t.bodyMedium,
                color = c.mutedForeground,
            )
        }
    }
}
