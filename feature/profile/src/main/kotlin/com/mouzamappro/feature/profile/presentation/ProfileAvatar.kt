package com.mouzamappro.feature.profile.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.mouzamappro.core.designsystem.theme.MmpTheme

/**
 * Circular user avatar with Coil 3 network image loading, initial fallback, optional PRO rainbow
 * ring, and upload progress overlay.
 */
@Composable
fun ProfileAvatar(
    name: String?,
    imageUrl: String?,
    modifier: Modifier = Modifier,
    isPro: Boolean = false,
    size: Dp = 64.dp,
    fallbackInitial: String = "ম",
    isUploading: Boolean = false,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val context = LocalContext.current

    val initial = name?.trim()?.firstOrNull()?.uppercase() ?: fallbackInitial
    val trimmedUrl = imageUrl?.trim()?.takeIf { it.isNotEmpty() }
    var loadFailed by remember(trimmedUrl) { mutableStateOf(false) }

    val rainbowRing = Brush.sweepGradient(
        listOf(
            colors.primary,
            colors.blueprint,
            colors.plum,
            colors.clay,
            colors.gold,
            colors.primary,
        ),
    )

    val outerModifier = if (isPro) {
        modifier
            .size(size)
            .clip(CircleShape)
            .background(rainbowRing)
            .padding(2.dp)
            .clip(CircleShape)
            .background(colors.card)
            .padding(1.5.dp)
            .clip(CircleShape)
            .background(colors.accent)
    } else {
        modifier
            .size(size)
            .clip(CircleShape)
            .background(colors.accent)
            .border(1.dp, colors.border, CircleShape)
    }

    Box(
        modifier = outerModifier,
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initial,
            style = if (size >= 72.dp) typography.headlineMedium else typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = colors.accentForeground,
            maxLines = 1,
        )

        if (trimmedUrl != null && !loadFailed) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(trimmedUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = name?.takeIf { it.isNotBlank() } ?: "প্রোফাইল ছবি",
                contentScale = ContentScale.Crop,
                onError = { loadFailed = true },
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape),
            )
        }

        if (isUploading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(colors.sheetInk.copy(alpha = 0.45f)),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size((size * 0.36f).coerceAtLeast(18.dp)),
                    strokeWidth = 2.dp,
                    color = colors.primaryForeground,
                )
            }
        }
    }
}
