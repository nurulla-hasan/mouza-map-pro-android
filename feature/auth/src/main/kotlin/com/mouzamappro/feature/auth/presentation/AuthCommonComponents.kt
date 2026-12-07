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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.component.MmpBadge
import com.mouzamappro.core.designsystem.component.MmpBadgeVariant
import com.mouzamappro.core.designsystem.component.MmpLogo
import com.mouzamappro.core.designsystem.component.MmpLogoSize
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme

@Composable
internal fun AuthHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    badgeText: String? = null,
    badgeVariant: MmpBadgeVariant = MmpBadgeVariant.Free,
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
                    MmpLogo(size = MmpLogoSize.Small)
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
                    MmpBadge(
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
            .defaultMinSize(minHeight = 42.dp),
        shape = MmpRadius.shapeMd,
        color = colors.background,
        contentColor = colors.foreground,
        border = BorderStroke(1.dp, colors.border),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MmpSpacing.lg, vertical = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    color = colors.primary,
                    strokeWidth = 2.dp,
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
