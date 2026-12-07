package com.mouzamappro.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

/** Persisted theme mode preference options used by `MmpTheme` and `MmpThemeToggle`. */
enum class MmpThemeMode(val labelBn: String) {
    Light("লাইট"),
    Dark("ডার্ক"),
    System("সিস্টেম"),
}

/** Root Compose theme for Mouza Map Pro providing semantic tokens and Material 3 mappings. */
@Composable
fun MmpTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    typography: MmpTypography = DefaultMmpTypography,
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) MmpDarkColors else MmpLightColors

    CompositionLocalProvider(
        LocalMmpColors provides colors,
        LocalMmpTypography provides typography,
        LocalMmpSpacing provides MmpSpacing,
        LocalMmpRadius provides MmpRadius,
    ) {
        MaterialTheme(
            colorScheme = colors.toMaterialColorScheme(),
            typography = typography.toMaterialTypography(),
            shapes = MmpRadius.toMaterialShapes(),
            content = content,
        )
    }
}

/** Convenient accessor for Mouza Map Pro theme tokens inside `@Composable` functions. */
object MmpTheme {
    val colors: MmpColors
        @Composable
        @ReadOnlyComposable
        get() = LocalMmpColors.current

    val typography: MmpTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalMmpTypography.current

    val spacing: MmpSpacing
        @Composable
        @ReadOnlyComposable
        get() = LocalMmpSpacing.current

    val radius: MmpRadius
        @Composable
        @ReadOnlyComposable
        get() = LocalMmpRadius.current
}
