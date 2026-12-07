package com.mouzamappro.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

/** Standard spacing scale for Mouza Map Pro. */
@Immutable
object MmpSpacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
}

val LocalMmpSpacing = staticCompositionLocalOf { MmpSpacing }
