package com.mouzamappro.feature.broadcast.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.feature.broadcast.domain.BroadcastAnnouncement

/** Compact dismissible foreground announcement banner for the top of the home feed. */
@Composable
fun BroadcastBanner(
    announcement: BroadcastAnnouncement,
    onClick: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val visuals = resolveBroadcastTypeVisuals(announcement.type, colors)

    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MmpRadius.shapeMd,
        color = colors.card,
        contentColor = colors.cardForeground,
        border = BorderStroke(1.dp, visuals.badgeBorder),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = MmpSpacing.md, end = MmpSpacing.xs, top = MmpSpacing.sm, bottom = MmpSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(visuals.iconContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = MmpIcons.Megaphone,
                    contentDescription = null,
                    tint = visuals.iconTint,
                    modifier = Modifier.size(16.dp),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                ) {
                    BroadcastTypeBadge(type = announcement.type)
                    Text(
                        text = announcement.title,
                        style = typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.cardForeground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                }
                Text(
                    text = announcement.message,
                    style = typography.labelMedium,
                    color = colors.mutedForeground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = MmpIcons.X,
                    contentDescription = "বন্ধ করুন",
                    tint = colors.mutedForeground,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}
