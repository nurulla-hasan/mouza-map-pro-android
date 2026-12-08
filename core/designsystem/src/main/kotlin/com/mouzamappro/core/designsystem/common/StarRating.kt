package com.mouzamappro.core.designsystem.common

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.StarHalf
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import kotlin.math.roundToInt

/**
 * Compact interactive 1–5 star selector and read-only fractional rating display (`gold`).
 * Tapping the currently active star resets rating to `0`, matching `new/web/src/components/common/star-rating.tsx`.
 */
@Composable
fun StarRating(
    rating: Float,
    modifier: Modifier = Modifier,
    totalStars: Int = 5,
    onRate: ((Int) -> Unit)? = null,
    showNumericValue: Boolean = false,
    starSize: Dp = if (onRate != null) 24.dp else 16.dp,
) {
    val c = MmpTheme.colors
    val t = MmpTheme.typography
    val clamped = rating.coerceIn(0f, totalStars.toFloat())
    val activeWhole = clamped.roundToInt()

    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
        Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (onRate != null) MmpSpacing.xs else 2.dp),
        ) {
            for (starIndex in 1..totalStars) {
                val icon = when {
                    clamped >= starIndex -> Icons.Filled.Star
                    clamped >= starIndex - 0.5f -> Icons.AutoMirrored.Filled.StarHalf
                    else -> Icons.Outlined.StarOutline
                }
                val tint = if (clamped >= starIndex - 0.5f) {
                    c.gold
                } else {
                    c.mutedForeground.copy(alpha = 0.55f)
                }

                if (onRate != null) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .clickable(
                                role = Role.Button,
                                onClickLabel = "${BengaliNumberFormatter.formatInteger(starIndex)} তারকা",
                            ) {
                                onRate(if (activeWhole == starIndex) 0 else starIndex)
                            },
                        contentAlignment = Alignment.Center,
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
                    style = t.labelLarge,
                    color = c.foreground,
                )
            }
        }
    }
}
