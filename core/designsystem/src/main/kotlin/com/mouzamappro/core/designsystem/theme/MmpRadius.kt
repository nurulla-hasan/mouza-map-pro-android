package com.mouzamappro.core.designsystem.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

/**
 * Standard corner radius tokens for Mouza Map Pro.
 * Derived from [base] (mirroring CSS `--radius`), so adjusting [base] scales the entire app uniformly.
 */
@Immutable
object MmpRadius {
    val base = 20.dp

    val sm = (base - 6.dp).coerceAtLeast(6.dp)
    val md = (base - 4.dp).coerceAtLeast(8.dp)
    val lg = base
    val xl = base + 6.dp
    val xxl = base + 12.dp
    val full = 999.dp

    val shapeSm = RoundedCornerShape(sm)
    val shapeMd = RoundedCornerShape(md)
    val shapeLg = RoundedCornerShape(lg)
    val shapeXl = RoundedCornerShape(xl)
    val shapeXxl = RoundedCornerShape(xxl)
    val shapeFull = CircleShape
}

internal fun MmpRadius.toMaterialShapes(): Shapes = Shapes(
    extraSmall = shapeSm,
    small = shapeMd,
    medium = shapeLg,
    large = shapeXl,
    extraLarge = shapeXxl,
)

val LocalMmpRadius = staticCompositionLocalOf { MmpRadius }
