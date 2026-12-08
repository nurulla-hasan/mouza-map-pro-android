package com.mouzamappro.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Fixed print-accurate palette used across Light & Dark themes and A4 PDF renderers. */
@Immutable
object MmpSheetPalette {
    val sheetPaper = Color(0xFFFFFFFF)
    val sheetSurface = Color(0xFFF8F7F4)
    val sheetInk = Color(0xFF0A1016)
    val sheetInkMuted = Color(0xFF4F565E)
    val sheetBorder = Color(0xFFB2B8BF)
    val sheetBorderStrong = Color(0xFF212A33)
    val sheetPlotStroke = Color(0xFF00326C)
    val sheetPlotFill = Color(0xFF0077BD)
    val sheetDiagonal = Color(0xFFAF3D34)
    val sheetAccent = Color(0xFF006035)
}

/** Semantic color tokens for Mouza Map Pro matching `docs/DESIGN_SYSTEM.md`. */
@Immutable
data class MmpColors(
    val isDark: Boolean,
    val background: Color,
    val foreground: Color,
    val card: Color,
    val cardForeground: Color,
    val popover: Color,
    val popoverForeground: Color,
    val primary: Color,
    val primaryForeground: Color,
    val secondary: Color,
    val secondaryForeground: Color,
    val muted: Color,
    val mutedForeground: Color,
    val accent: Color,
    val accentForeground: Color,
    val destructive: Color,
    val destructiveForeground: Color,
    val border: Color,
    val input: Color,
    val ring: Color,
    val clay: Color,
    val clayForeground: Color,
    val gold: Color,
    val goldForeground: Color,
    val highlight: Color,
    val highlightForeground: Color,
    val blueprint: Color,
    val blueprintForeground: Color,
    val plum: Color,
    val plumForeground: Color,
    val chart1: Color,
    val chart2: Color,
    val chart3: Color,
    val chart4: Color,
    val chart5: Color,
    val sheetPaper: Color = MmpSheetPalette.sheetPaper,
    val sheetSurface: Color = MmpSheetPalette.sheetSurface,
    val sheetInk: Color = MmpSheetPalette.sheetInk,
    val sheetInkMuted: Color = MmpSheetPalette.sheetInkMuted,
    val sheetBorder: Color = MmpSheetPalette.sheetBorder,
    val sheetBorderStrong: Color = MmpSheetPalette.sheetBorderStrong,
    val sheetPlotStroke: Color = MmpSheetPalette.sheetPlotStroke,
    val sheetPlotFill: Color = MmpSheetPalette.sheetPlotFill,
    val sheetDiagonal: Color = MmpSheetPalette.sheetDiagonal,
    val sheetAccent: Color = MmpSheetPalette.sheetAccent,
)

val MmpLightColors = MmpColors(
    isDark = false,
    background = Color(0xFFFEFCF9),
    foreground = Color(0xFF14110E),
    card = Color(0xFFFFFFFF),
    cardForeground = Color(0xFF14110E),
    popover = Color(0xFFFFFFFF),
    popoverForeground = Color(0xFF14110E),
    primary = Color(0xFF008B5D),
    primaryForeground = Color(0xFFFCFCFC),
    secondary = Color(0xFFF5F1EA),
    secondaryForeground = Color(0xFF1E1A16),
    muted = Color(0xFFF5F3EF),
    mutedForeground = Color(0xFF5C5753),
    accent = Color(0xFFF6EBDD),
    accentForeground = Color(0xFF2F2016),
    destructive = Color(0xFFD6332E),
    destructiveForeground = Color(0xFFFCFCFC),
    border = Color(0xFFE5E3DD),
    input = Color(0xFFE5E3DD),
    ring = Color(0xFF006132),
    clay = Color(0xFFC26B49),
    clayForeground = Color(0xFFFCFCFC),
    gold = Color(0xFFE1BB74),
    goldForeground = Color(0xFF3E290F),
    highlight = Color(0xFFFFCD3E),
    highlightForeground = Color(0xFF1F1306),
    blueprint = Color(0xFF0077C7),
    blueprintForeground = Color(0xFFFCFCFC),
    plum = Color(0xFFAF4DA9),
    plumForeground = Color(0xFFFCFCFC),
    chart1 = Color(0xFF006132),
    chart2 = Color(0xFFC26B49),
    chart3 = Color(0xFFE1BB74),
    chart4 = Color(0xFF578861),
    chart5 = Color(0xFF5A4A34),
)

val MmpDarkColors = MmpColors(
    isDark = true,
    background = Color(0xFF111312),
    foreground = Color(0xFFF1F4F2),
    card = Color(0xFF171817),
    cardForeground = Color(0xFFF1F4F2),
    popover = Color(0xFF0F1411),
    popoverForeground = Color(0xFFF1F4F2),
    primary = Color(0xFF29B67C),
    primaryForeground = Color(0xFF030C07),
    secondary = Color(0xFF181D1A),
    secondaryForeground = Color(0xFFECEFED),
    muted = Color(0xFF151917),
    mutedForeground = Color(0xFFA0A6A3),
    accent = Color(0xFF15231B),
    accentForeground = Color(0xFFE6EDE9),
    destructive = Color(0xFFEF6663),
    destructiveForeground = Color(0xFF150A09),
    border = Color(0xFF2B302D),
    input = Color(0xFF333936),
    ring = Color(0xFF29B67C),
    clay = Color(0xFFE08764),
    clayForeground = Color(0xFF150A07),
    gold = Color(0xFFE8C17A),
    goldForeground = Color(0xFF211201),
    highlight = Color(0xFFF8CC2F),
    highlightForeground = Color(0xFF110D04),
    blueprint = Color(0xFF23B1F2),
    blueprintForeground = Color(0xFF060E15),
    plum = Color(0xFFDF86D7),
    plumForeground = Color(0xFF120A11),
    chart1 = Color(0xFF29B67C),
    chart2 = Color(0xFFE08764),
    chart3 = Color(0xFFE8C17A),
    chart4 = Color(0xFF339A83),
    chart5 = Color(0xFF608470),
)

internal fun MmpColors.toMaterialColorScheme(): ColorScheme {
    return if (isDark) {
        darkColorScheme(
            primary = primary,
            onPrimary = primaryForeground,
            primaryContainer = accent,
            onPrimaryContainer = accentForeground,
            secondary = secondary,
            onSecondary = secondaryForeground,
            secondaryContainer = muted,
            onSecondaryContainer = foreground,
            tertiary = clay,
            onTertiary = clayForeground,
            tertiaryContainer = gold,
            onTertiaryContainer = goldForeground,
            background = background,
            onBackground = foreground,
            surface = card,
            onSurface = cardForeground,
            surfaceVariant = muted,
            onSurfaceVariant = mutedForeground,
            surfaceContainer = popover,
            surfaceContainerHigh = popover,
            surfaceContainerHighest = secondary,
            surfaceContainerLow = card,
            surfaceContainerLowest = background,
            error = destructive,
            onError = destructiveForeground,
            errorContainer = destructive.copy(alpha = 0.20f),
            onErrorContainer = destructive,
            outline = border,
            outlineVariant = input,
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = primaryForeground,
            primaryContainer = accent,
            onPrimaryContainer = accentForeground,
            secondary = secondary,
            onSecondary = secondaryForeground,
            secondaryContainer = muted,
            onSecondaryContainer = foreground,
            tertiary = clay,
            onTertiary = clayForeground,
            tertiaryContainer = gold,
            onTertiaryContainer = goldForeground,
            background = background,
            onBackground = foreground,
            surface = card,
            onSurface = cardForeground,
            surfaceVariant = muted,
            onSurfaceVariant = mutedForeground,
            surfaceContainer = popover,
            surfaceContainerHigh = popover,
            surfaceContainerHighest = secondary,
            surfaceContainerLow = card,
            surfaceContainerLowest = background,
            error = destructive,
            onError = destructiveForeground,
            errorContainer = destructive.copy(alpha = 0.12f),
            onErrorContainer = destructive,
            outline = border,
            outlineVariant = input,
        )
    }
}

val LocalMmpColors = staticCompositionLocalOf { MmpLightColors }
