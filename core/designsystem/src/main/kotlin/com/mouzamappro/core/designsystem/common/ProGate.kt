package com.mouzamappro.core.designsystem.common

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
import com.mouzamappro.core.designsystem.ui.Badge
import com.mouzamappro.core.designsystem.ui.BadgeVariant
import com.mouzamappro.core.designsystem.ui.Button
import com.mouzamappro.core.designsystem.ui.ButtonSize
import com.mouzamappro.core.designsystem.ui.ButtonVariant
import com.mouzamappro.core.designsystem.ui.Card
import com.mouzamappro.core.designsystem.ui.CardVariant

enum class ProGateMode {
    Inline,
    Overlay,
}

/**
 * Reusable Pro-feature/tool gate built on `ui.Card`, `ui.Badge`, and `ui.Button`.
 */
@Composable
fun ProGate(
    hasProAccess: Boolean,
    onUpgradeClick: () -> Unit,
    modifier: Modifier = Modifier,
    mode: ProGateMode = ProGateMode.Inline,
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
        ProGateMode.Inline -> {
            ProGateCard(
                title = title,
                description = description,
                ctaText = ctaText,
                leaseStatusText = leaseStatusText,
                onUpgradeClick = onUpgradeClick,
                modifier = modifier,
            )
        }
        ProGateMode.Overlay -> {
            Box(modifier = modifier.fillMaxSize()) {
                content?.invoke()
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MmpTheme.colors.background.copy(alpha = 0.86f))
                        .padding(MmpSpacing.lg),
                    contentAlignment = Alignment.Center,
                ) {
                    ProGateCard(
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
private fun ProGateCard(
    title: String,
    description: String,
    ctaText: String,
    leaseStatusText: String?,
    onUpgradeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = MmpTheme.colors
    val t = MmpTheme.typography

    Card(
        modifier = modifier.fillMaxWidth(),
        variant = CardVariant.Accent,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(MmpRadius.shapeMd)
                    .background(c.primary.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null,
                    tint = c.primary,
                    modifier = Modifier.size(20.dp),
                )
            }

            Badge(
                text = "PRO",
                variant = BadgeVariant.Pro,
                leadingIcon = Icons.Outlined.WorkspacePremium,
            )

            if (!leaseStatusText.isNullOrBlank()) {
                Badge(
                    text = leaseStatusText,
                    variant = BadgeVariant.Pending,
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs)) {
            Text(
                text = title,
                style = t.titleLarge,
                color = c.foreground,
            )
            Text(
                text = description,
                style = t.bodyMedium,
                color = c.mutedForeground,
            )
        }

        Button(
            text = ctaText,
            variant = ButtonVariant.Default,
            size = ButtonSize.Lg,
            leadingIcon = Icons.Outlined.WorkspacePremium,
            onClick = onUpgradeClick,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
