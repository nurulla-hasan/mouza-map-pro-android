package com.mouzamappro.core.designsystem.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

/** Standard corner radius tokens for Mouza Map Pro. */
@Immutable
object MmpRadius {
    val sm = 10.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 22.dp
    val xxl = 28.dp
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
