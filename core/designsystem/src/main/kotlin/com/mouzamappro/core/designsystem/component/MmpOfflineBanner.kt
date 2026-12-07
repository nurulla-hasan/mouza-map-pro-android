package com.mouzamappro.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme

/**
 * Persistent top pill indicating offline connectivity, remaining Pro lease validity, and pending sync count.
 */
@Composable
fun MmpOfflineBanner(
    isOffline: Boolean,
    modifier: Modifier = Modifier,
    remainingLeaseText: String? = null,
    pendingSyncCount: Int = 0,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null,
) {
    if (!isOffline && pendingSyncCount <= 0) return

    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    val hasProLease = !remainingLeaseText.isNullOrBlank()
    val containerColor = when {
        isOffline && hasProLease -> colors.accent
        isOffline -> colors.gold.copy(alpha = 0.20f)
        else -> colors.blueprint.copy(alpha = 0.14f)
    }
    val borderColor = when {
        isOffline && hasProLease -> colors.primary.copy(alpha = 0.35f)
        isOffline -> colors.gold.copy(alpha = 0.50f)
        else -> colors.blueprint.copy(alpha = 0.35f)
    }
    val accentTint = when {
        isOffline && hasProLease -> colors.primary
        isOffline -> if (colors.isDark) colors.gold else colors.goldForeground
        else -> colors.blueprint
    }

    val headline = when {
        isOffline && hasProLease -> "অফলাইন প্রো সক্রিয় • $remainingLeaseText"
        isOffline -> "অফলাইন মোড • ইন্টারনেট সংযোগ নেই"
        else -> "${BengaliNumberFormatter.formatInteger(pendingSyncCount)}টি হিসাব সিঙ্ক অপেক্ষমাণ"
    }

    val subline = if (isOffline && pendingSyncCount > 0) {
        "${BengaliNumberFormatter.formatInteger(pendingSyncCount)}টি হিসাব অনলাইনে এলে স্বয়ংক্রিয়ভাবে সিঙ্ক হবে"
    } else {
        null
    }

    val leadingIcon = when {
        isOffline && hasProLease -> Icons.Outlined.VerifiedUser
        isOffline -> Icons.Outlined.CloudOff
        else -> Icons.Outlined.Sync
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MmpRadius.shapeMd,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .padding(horizontal = MmpSpacing.md, vertical = MmpSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
        ) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = accentTint,
                modifier = Modifier.size(20.dp),
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = headline,
                    style = typography.labelLarge,
                    color = colors.foreground,
                )
                if (subline != null) {
                    Text(
                        text = subline,
                        style = typography.labelMedium,
                        color = colors.mutedForeground,
                    )
                }
            }

            if (!actionText.isNullOrBlank() && onActionClick != null) {
                TextButton(
                    onClick = onActionClick,
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                ) {
                    Text(
                        text = actionText,
                        style = typography.labelLarge,
                        color = accentTint,
                    )
                }
            }
        }
    }
}
