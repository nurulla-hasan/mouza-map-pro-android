package com.mouzamappro.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme

enum class MmpProGateMode {
    Inline,
    Overlay,
}

/**
 * Reusable Pro-feature/tool gate rendering either an inline upgrade banner or a blocking gate overlay.
 */
@Composable
fun MmpProGate(
    hasProAccess: Boolean,
    onUpgradeClick: () -> Unit,
    modifier: Modifier = Modifier,
    mode: MmpProGateMode = MmpProGateMode.Inline,
    title: String = "প্রো সাবস্ক্রিপশন প্রয়োজন",
    description: String = "এই প্রফেশনাল টুল ও প্রিন্ট-রেডি রিপোর্ট ব্যবহার করতে প্রো প্ল্যানে আপগ্রেড করুন।",
    ctaText: String = "প্রো আনলক করুন",
    leaseStatusText: String? = null,
    content: (@Composable () -> Unit)? = null,
) {
    if (hasProAccess) {
        content?.invoke()
        return
    }

    when (mode) {
        MmpProGateMode.Inline -> {
            MmpProGateCard(
                title = title,
                description = description,
                ctaText = ctaText,
                leaseStatusText = leaseStatusText,
                onUpgradeClick = onUpgradeClick,
                modifier = modifier,
            )
        }
        MmpProGateMode.Overlay -> {
            Box(modifier = modifier.fillMaxSize()) {
                content?.invoke()
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MmpTheme.colors.background.copy(alpha = 0.86f))
                        .padding(MmpSpacing.lg),
                    contentAlignment = Alignment.Center,
                ) {
                    MmpProGateCard(
                        title = title,
                        description = description,
                        ctaText = ctaText,
                        leaseStatusText = leaseStatusText,
                        onUpgradeClick = onUpgradeClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 440.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun MmpProGateCard(
    title: String,
    description: String,
    ctaText: String,
    leaseStatusText: String?,
    onUpgradeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    MmpCard(
        modifier = modifier.fillMaxWidth(),
        variant = MmpCardVariant.Accent,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(MmpSpacing.md)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(MmpRadius.shapeMd)
                        .background(colors.primary.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(20.dp),
                    )
                }

                MmpBadge(
                    text = "PRO",
                    variant = MmpBadgeVariant.Pro,
                    leadingIcon = Icons.Outlined.WorkspacePremium,
                )

                if (!leaseStatusText.isNullOrBlank()) {
                    MmpBadge(
                        text = leaseStatusText,
                        variant = MmpBadgeVariant.Pending,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs)) {
                Text(
                    text = title,
                    style = typography.titleLarge,
                    color = colors.foreground,
                )
                Text(
                    text = description,
                    style = typography.bodyMedium,
                    color = colors.mutedForeground,
                )
            }

            MmpButton(
                text = ctaText,
                variant = MmpButtonVariant.Primary,
                size = MmpButtonSize.Large,
                leadingIcon = Icons.Outlined.WorkspacePremium,
                onClick = onUpgradeClick,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
