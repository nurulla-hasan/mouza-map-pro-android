package com.mouzamappro.feature.auth.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.mouzamappro.core.designsystem.common.Logo
import com.mouzamappro.core.designsystem.common.LogoSize
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Badge
import com.mouzamappro.core.designsystem.ui.BadgeVariant
import com.mouzamappro.core.designsystem.ui.Spinner
import com.mouzamappro.core.designsystem.ui.SpinnerSize

@Composable
internal fun AuthHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    badgeText: String? = null,
    badgeVariant: BadgeVariant = BadgeVariant.Free,
    icon: ImageVector? = null,
    accentColor: Color? = null,
    showLogo: Boolean = false,
    centered: Boolean = true,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val resolvedAccent = accentColor ?: colors.primary

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
    ) {
        if (showLogo || badgeText != null || icon != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 2.dp),
                horizontalArrangement = when {
                    centered && (showLogo || icon != null) && badgeText == null -> Arrangement.Center
                    centered -> Arrangement.spacedBy(MmpSpacing.sm, Alignment.CenterHorizontally)
                    else -> Arrangement.SpaceBetween
                },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (showLogo) {
                    Logo(size = LogoSize.Small)
                } else if (icon != null) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(MmpRadius.shapeMd)
                            .background(resolvedAccent.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = resolvedAccent,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
                if (badgeText != null) {
                    Badge(
                        text = badgeText,
                        variant = badgeVariant,
                    )
                }
            }
        }

        Text(
            text = title,
            style = typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = colors.foreground,
            textAlign = if (centered) TextAlign.Center else TextAlign.Start,
        )
        Text(
            text = subtitle,
            style = typography.bodyMedium,
            color = colors.mutedForeground,
            textAlign = if (centered) TextAlign.Center else TextAlign.Start,
        )
    }
}

@Composable
internal fun AuthErrorBanner(
    message: String?,
    modifier: Modifier = Modifier,
) {
    if (message.isNullOrBlank()) return
    val colors = MmpTheme.colors

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MmpRadius.shapeMd,
        color = colors.destructive.copy(alpha = 0.10f),
        contentColor = colors.destructive,
        border = BorderStroke(1.dp, colors.destructive.copy(alpha = 0.25f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MmpSpacing.md, vertical = MmpSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
        ) {
            Icon(
                imageVector = MmpIcons.AlertCircle,
                contentDescription = null,
                tint = colors.destructive,
                modifier = Modifier.size(17.dp),
            )
            Text(
                text = message,
                style = MmpTheme.typography.labelMedium,
                color = colors.destructive,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
internal fun AuthDividerWithLabel(
    label: String,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.md),
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = colors.border,
        )
        Text(
            text = label,
            style = MmpTheme.typography.labelMedium,
            color = colors.mutedForeground,
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = colors.border,
        )
    }
}

@Composable
internal fun GoogleContinueButton(
    isLoading: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    Surface(
        onClick = onClick,
        enabled = enabled && !isLoading,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp),
        shape = MmpRadius.shapeMd,
        color = colors.background,
        contentColor = colors.foreground,
        border = BorderStroke(1.dp, colors.border),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MmpSpacing.lg, vertical = MmpSpacing.sm),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (isLoading) {
                Spinner(
                    size = SpinnerSize.Sm,
                    color = colors.primary,
                    contentDescriptionText = "গুগলে সংযুক্ত হচ্ছে",
                )
            } else {
                Icon(
                    imageVector = MmpIcons.GoogleG,
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(modifier = Modifier.width(MmpSpacing.sm))
            Text(
                text = if (isLoading) "গুগলে সংযুক্ত হচ্ছে..." else "Google দিয়ে চালিয়ে যান",
                style = typography.labelLarge,
                color = colors.foreground,
            )
        }
    }
}

/**
 * Resets a pending Google Sign-In loading state when the user leaves to the browser/Custom Tab
 * and returns (`ON_RESUME`) without an incoming deep-link callback.
 */
@Composable
internal fun GoogleAuthResumeEffect(
    isGoogleLoading: Boolean,
    onResumedWithoutCallback: () -> Unit,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentIsGoogleLoading by rememberUpdatedState(isGoogleLoading)
    val currentOnResumed by rememberUpdatedState(onResumedWithoutCallback)
    var pausedDuringGoogleAuth by rememberSaveable { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    if (currentIsGoogleLoading) {
                        pausedDuringGoogleAuth = true
                    }
                }

                Lifecycle.Event.ON_RESUME -> {
                    if (pausedDuringGoogleAuth) {
                        pausedDuringGoogleAuth = false
                        currentOnResumed()
                    }
                }

                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
}
