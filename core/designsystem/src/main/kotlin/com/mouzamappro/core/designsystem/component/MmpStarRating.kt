package com.mouzamappro.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.StarHalf
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme

/**
 * Interactive 1–5 star selector (`48.dp` touch targets) and read-only fractional rating display (`gold`).
 */
@Composable
fun MmpStarRating(
    rating: Float,
    modifier: Modifier = Modifier,
    maxStars: Int = 5,
    onRatingChange: ((Int) -> Unit)? = null,
    showNumericValue: Boolean = false,
    starSize: Dp = if (onRatingChange != null) 28.dp else 18.dp,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val clamped = rating.coerceIn(0f, maxStars.toFloat())

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(
            if (onRatingChange != null) MmpSpacing.xs else 2.dp,
        ),
    ) {
        for (starIndex in 1..maxStars) {
            val icon = when {
                clamped >= starIndex -> Icons.Filled.Star
                clamped >= starIndex - 0.5f -> Icons.AutoMirrored.Filled.StarHalf
                else -> Icons.Outlined.StarOutline
            }
            val tint = if (clamped >= starIndex - 0.5f) {
                colors.gold
            } else {
                colors.mutedForeground.copy(alpha = 0.55f)
            }

            if (onRatingChange != null) {
                IconButton(
                    onClick = { onRatingChange(starIndex) },
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = "${BengaliNumberFormatter.formatInteger(starIndex)} তারকা",
                        tint = tint,
                        modifier = Modifier.size(starSize),
                    )
                }
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(starSize),
                )
            }
        }

        if (showNumericValue) {
            Text(
                text = BengaliNumberFormatter.formatDecimal(
                    value = clamped.toDouble(),
                    maxDecimals = 1,
                    minDecimals = 1,
                ),
                style = typography.labelLarge,
                color = colors.foreground,
            )
        }
    }
}
