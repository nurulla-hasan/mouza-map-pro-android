package com.mouzamappro.core.designsystem.common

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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Badge
import com.mouzamappro.core.designsystem.ui.BadgeVariant

enum class HeadingAlignment {
    Left,
    Center,
}

/**
 * Consistent section header supporting `eyebrow` (with `clay` dot indicator), `badge`,
 * `leadingIcon`, `title`, `description`, `Left`/`Center` alignment, and a trailing `action` slot.
 */
@Composable
fun SectionHeading(
    title: String,
    modifier: Modifier = Modifier,
    eyebrow: String? = null,
    badge: String? = null,
    badgeVariant: BadgeVariant = BadgeVariant.Default,
    description: String? = null,
    leadingIcon: ImageVector? = null,
    alignment: HeadingAlignment = HeadingAlignment.Left,
    action: (@Composable () -> Unit)? = null,
) {
    val c = MmpTheme.colors
    val t = MmpTheme.typography
    val isCentered = alignment == HeadingAlignment.Center && action == null
    val horizontalAlignment = if (isCentered) Alignment.CenterHorizontally else Alignment.Start
    val textAlign = if (isCentered) TextAlign.Center else TextAlign.Start

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = horizontalAlignment,
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
        ) {
            if (!eyebrow.isNullOrBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(c.clay),
                    )
                    Text(
                        text = eyebrow,
                        style = t.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = c.primary,
                    )
                }
            }

            if (!badge.isNullOrBlank()) {
                Badge(
                    text = badge,
                    variant = badgeVariant,
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                if (leadingIcon != null && !isCentered) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(MmpRadius.shapeMd)
                            .background(c.primary.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = leadingIcon,
                            contentDescription = null,
                            tint = c.primary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                Column(
                    horizontalAlignment = horizontalAlignment,
                    verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                ) {
                    Text(
                        text = title,
                        style = t.headlineMedium,
                        color = c.foreground,
                        textAlign = textAlign,
                    )
                    if (!description.isNullOrBlank()) {
                        Text(
                            text = description,
                            style = t.bodyMedium,
                            color = c.mutedForeground,
                            textAlign = textAlign,
                        )
                    }
                }
            }
        }

        if (action != null) {
            Box(modifier = Modifier.padding(start = MmpSpacing.sm)) {
                action()
            }
        }
    }
}
