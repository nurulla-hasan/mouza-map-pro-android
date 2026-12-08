package com.mouzamappro.core.designsystem.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpTheme

enum class AvatarSize(val dp: Dp) {
    Sm(24.dp),
    Default(32.dp),
    Lg(40.dp),
    Xl(80.dp),
    TwoXl(96.dp),
}

private val ProAvatarConicStops = arrayOf(
    0.00f to Color(0xFFFF2E93),
    0.20f to Color(0xFFFF8A00),
    0.40f to Color(0xFFFFDD00),
    0.60f to Color(0xFF00E676),
    0.80f to Color(0xFF00B0FF),
    0.90f to Color(0xFF9C27B0),
    1.00f to Color(0xFFFF2E93),
)

@Composable
fun Avatar(
    modifier: Modifier = Modifier,
    size: AvatarSize = AvatarSize.Default,
    isPro: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    if (isPro) {
        val ringBrush = Brush.sweepGradient(colorStops = ProAvatarConicStops)
        Box(
            modifier = modifier
                .size(size.dp)
                .clip(CircleShape)
                .background(ringBrush)
                .padding(2.dp)
                .clip(CircleShape)
                .background(MmpTheme.colors.background)
                .padding(2.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .border(1.dp, MmpTheme.colors.border, CircleShape),
                contentAlignment = Alignment.Center,
                content = content,
            )
        }
    } else {
        Box(
            modifier = modifier
                .size(size.dp)
                .clip(CircleShape)
                .border(1.dp, MmpTheme.colors.border, CircleShape),
            contentAlignment = Alignment.Center,
            content = content,
        )
    }
}

@Composable
fun AvatarImage(
    painter: Painter,
    contentDescription: String?,
    modifier: Modifier = Modifier,
) {
    Image(
        painter = painter,
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .fillMaxSize()
            .clip(CircleShape),
    )
}

@Composable
fun AvatarFallback(
    modifier: Modifier = Modifier,
    initials: String? = null,
    content: (@Composable () -> Unit)? = null,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(CircleShape)
            .background(MmpTheme.colors.muted),
        contentAlignment = Alignment.Center,
    ) {
        when {
            content != null -> content()
            !initials.isNullOrBlank() -> Text(
                text = initials.take(2).uppercase(),
                style = MmpTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MmpTheme.colors.mutedForeground,
            )
            else -> DefaultAvatar()
        }
    }
}

@Composable
fun DefaultAvatar(modifier: Modifier = Modifier) {
    val bgColor = MmpTheme.colors.muted
    val silhouetteColor = MmpTheme.colors.mutedForeground.copy(alpha = 0.40f)
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .clip(CircleShape),
    ) {
        drawRect(color = bgColor)
        val w = size.width
        val h = size.height
        // Head
        drawCircle(
            color = silhouetteColor,
            radius = w * (11f / 64f),
            center = Offset(w * 0.5f, h * (24f / 64f)),
        )
        // Shoulders
        drawCircle(
            color = silhouetteColor,
            radius = w * (22f / 64f),
            center = Offset(w * 0.5f, h * (64f / 64f)),
        )
    }
}

@Composable
fun BoxScope.AvatarBadge(
    modifier: Modifier = Modifier,
    color: Color = MmpTheme.colors.primary,
    size: Dp = 10.dp,
    content: (@Composable () -> Unit)? = null,
) {
    Box(
        modifier = modifier
            .align(Alignment.BottomEnd)
            .size(size)
            .clip(CircleShape)
            .background(color)
            .border(1.5.dp, MmpTheme.colors.background, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        content?.invoke()
    }
}

@Composable
fun AvatarGroup(
    modifier: Modifier = Modifier,
    overlap: Dp = (-8).dp,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(overlap),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}
