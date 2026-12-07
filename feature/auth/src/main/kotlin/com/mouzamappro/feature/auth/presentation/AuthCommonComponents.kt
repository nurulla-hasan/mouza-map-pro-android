package com.mouzamappro.feature.auth.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme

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
        color = colors.destructive.copy(alpha = 0.12f),
        contentColor = colors.destructive,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MmpSpacing.md, vertical = MmpSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
        ) {
            Icon(
                imageVector = Icons.Outlined.ErrorOutline,
                contentDescription = null,
                tint = colors.destructive,
                modifier = Modifier.size(MmpSpacing.lg),
            )
            Text(
                text = message,
                style = MmpTheme.typography.bodyMedium,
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
