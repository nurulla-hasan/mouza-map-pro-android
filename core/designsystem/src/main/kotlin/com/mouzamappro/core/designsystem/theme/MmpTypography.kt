package com.mouzamappro.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import com.mouzamappro.core.designsystem.R

val AnekBanglaFontFamily = FontFamily(
    Font(resId = R.font.anek_bangla_regular, weight = FontWeight.Normal),
    Font(resId = R.font.anek_bangla_medium, weight = FontWeight.Medium),
    Font(resId = R.font.anek_bangla_semibold, weight = FontWeight.SemiBold),
    Font(resId = R.font.anek_bangla_bold, weight = FontWeight.Bold),
)

val NotoSansBengaliFontFamily = AnekBanglaFontFamily

val GeistMonoFontFamily = FontFamily(
    Font(resId = R.font.geist_mono_regular, weight = FontWeight.Normal),
    Font(resId = R.font.geist_mono_medium, weight = FontWeight.Medium),
    Font(resId = R.font.geist_mono_semibold, weight = FontWeight.SemiBold),
)

private val BengaliPlatformTextStyle = PlatformTextStyle(includeFontPadding = false)
private val CompactLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.Both,
)
private const val TabularNumeralSettings = "tnum"

/** Typography tokens for Mouza Map Pro with Bengali matra safety and tabular numeric styles. */
@Immutable
data class MmpTypography(
    val displayLarge: TextStyle = TextStyle(
        fontFamily = NotoSansBengaliFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 29.sp,
        lineHeightStyle = CompactLineHeightStyle,
        platformStyle = BengaliPlatformTextStyle,
    ),
    val headlineMedium: TextStyle = TextStyle(
        fontFamily = NotoSansBengaliFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        lineHeight = 23.sp,
        lineHeightStyle = CompactLineHeightStyle,
        platformStyle = BengaliPlatformTextStyle,
    ),
    val titleLarge: TextStyle = TextStyle(
        fontFamily = NotoSansBengaliFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 20.sp,
        lineHeightStyle = CompactLineHeightStyle,
        platformStyle = BengaliPlatformTextStyle,
    ),
    val titleMedium: TextStyle = TextStyle(
        fontFamily = NotoSansBengaliFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 18.sp,
        lineHeightStyle = CompactLineHeightStyle,
        platformStyle = BengaliPlatformTextStyle,
    ),
    val bodyLarge: TextStyle = TextStyle(
        fontFamily = NotoSansBengaliFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 19.sp,
        lineHeightStyle = CompactLineHeightStyle,
        platformStyle = BengaliPlatformTextStyle,
    ),
    val bodyMedium: TextStyle = TextStyle(
        fontFamily = NotoSansBengaliFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 17.sp,
        lineHeightStyle = CompactLineHeightStyle,
        platformStyle = BengaliPlatformTextStyle,
    ),
    val labelLarge: TextStyle = TextStyle(
        fontFamily = NotoSansBengaliFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 16.sp,
        lineHeightStyle = CompactLineHeightStyle,
        platformStyle = BengaliPlatformTextStyle,
    ),
    val labelMedium: TextStyle = TextStyle(
        fontFamily = NotoSansBengaliFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.5.sp,
        lineHeight = 14.sp,
        lineHeightStyle = CompactLineHeightStyle,
        platformStyle = BengaliPlatformTextStyle,
    ),
    val monoValue: TextStyle = TextStyle(
        fontFamily = GeistMonoFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        fontFeatureSettings = TabularNumeralSettings,
        platformStyle = BengaliPlatformTextStyle,
    ),
    val monoSmall: TextStyle = TextStyle(
        fontFamily = GeistMonoFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.5.sp,
        lineHeight = 15.sp,
        fontFeatureSettings = TabularNumeralSettings,
        platformStyle = BengaliPlatformTextStyle,
    ),
    val monoTitle: TextStyle = TextStyle(
        fontFamily = GeistMonoFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 20.sp,
        fontFeatureSettings = TabularNumeralSettings,
        platformStyle = BengaliPlatformTextStyle,
    ),
    val monoHeadline: TextStyle = TextStyle(
        fontFamily = GeistMonoFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        lineHeight = 23.sp,
        fontFeatureSettings = TabularNumeralSettings,
        platformStyle = BengaliPlatformTextStyle,
    ),
)

val DefaultMmpTypography = MmpTypography()

internal fun MmpTypography.toMaterialTypography(): Typography = Typography(
    displayLarge = displayLarge,
    displayMedium = displayLarge,
    displaySmall = headlineMedium,
    headlineLarge = displayLarge,
    headlineMedium = headlineMedium,
    headlineSmall = titleLarge,
    titleLarge = titleLarge,
    titleMedium = titleMedium,
    titleSmall = labelLarge,
    bodyLarge = bodyLarge,
    bodyMedium = bodyMedium,
    bodySmall = labelMedium,
    labelLarge = labelLarge,
    labelMedium = labelMedium,
    labelSmall = monoSmall,
)

val LocalMmpTypography = staticCompositionLocalOf { DefaultMmpTypography }
