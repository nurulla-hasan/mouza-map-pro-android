package com.mouzamappro.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme

enum class MmpBadgeVariant {
    Pro,
    Free,
    BestOffer,
    Pending,
    Neutral,
    Destructive,
}

/**
 * Semantic status & tier badge (`PRO`, `ফ্রি`, `সেরা অফার`, `অপেক্ষমাণ`, etc.).
 */
@Composable
fun MmpBadge(
    text: String,
    modifier: Modifier = Modifier,
    variant: MmpBadgeVariant = MmpBadgeVariant.Neutral,
    leadingIcon: ImageVector? = null,
) {
    val colors = MmpTheme.colors

    val (container, content, borderColor) = when (variant) {
        MmpBadgeVariant.Pro -> Triple(
            colors.primary.copy(alpha = 0.15f),
            colors.primary,
            colors.primary.copy(alpha = 0.35f),
        )
        MmpBadgeVariant.Free -> Triple(
            colors.blueprint.copy(alpha = 0.15f),
            colors.blueprint,
            colors.blueprint.copy(alpha = 0.35f),
        )
        MmpBadgeVariant.BestOffer -> Triple(
            colors.clay.copy(alpha = 0.15f),
            colors.clay,
            colors.clay.copy(alpha = 0.35f),
        )
        MmpBadgeVariant.Pending -> Triple(
            colors.gold.copy(alpha = 0.24f),
            if (colors.isDark) colors.gold else colors.goldForeground,
            colors.gold.copy(alpha = 0.45f),
        )
        MmpBadgeVariant.Neutral -> Triple(
            colors.muted,
            colors.mutedForeground,
            colors.border,
        )
        MmpBadgeVariant.Destructive -> Triple(
            colors.destructive.copy(alpha = 0.15f),
            colors.destructive,
            colors.destructive.copy(alpha = 0.35f),
        )
    }

    Surface(
        modifier = modifier,
        shape = MmpRadius.shapeSm,
        color = container,
        contentColor = content,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = MmpSpacing.sm, vertical = MmpSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                )
            }
            Text(
                text = text,
                style = MmpTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
