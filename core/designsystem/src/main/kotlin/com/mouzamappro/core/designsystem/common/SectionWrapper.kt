package com.mouzamappro.core.designsystem.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Separator

enum class SectionBg {
    None,
    White,
    Muted,
    Primary,
    Warm,
    Blueprint,
}

enum class SectionPadding(val vertical: Dp) {
    None(0.dp),
    Xs(MmpSpacing.md),
    Sm(MmpSpacing.lg),
    Md(MmpSpacing.xl),
    Lg(MmpSpacing.xxl),
    Xl(MmpSpacing.xxl + MmpSpacing.lg),
}

/**
 * Full-width alternating section surface with optional `840.dp` container constraint and
 * dark-mode top hairline divider (`border.copy(alpha = 0.40f)`), matching `section-wrapper.tsx`.
 */
@Composable
fun SectionWrapper(
    modifier: Modifier = Modifier,
    bg: SectionBg = SectionBg.None,
    padding: SectionPadding = SectionPadding.Md,
    constrained: Boolean = true,
    maxContentWidth: Dp = 840.dp,
    horizontalGutter: Dp = MmpSpacing.lg,
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(MmpSpacing.lg),
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = MmpTheme.colors
    val backgroundColor = when (bg) {
        SectionBg.None -> Color.Transparent
        SectionBg.White -> c.background
        SectionBg.Muted -> if (c.isDark) c.card else c.muted.copy(alpha = 0.45f)
        SectionBg.Primary -> c.primary.copy(alpha = 0.05f)
        SectionBg.Warm -> if (c.isDark) c.card else c.gold.copy(alpha = 0.06f)
        SectionBg.Blueprint -> if (c.isDark) c.card else c.blueprint.copy(alpha = 0.05f)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (bg != SectionBg.None) {
                    Modifier.background(backgroundColor)
                } else {
                    Modifier
                },
            ),
    ) {
        if (c.isDark && bg != SectionBg.None) {
            Separator(color = c.border.copy(alpha = 0.40f))
        }

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
            val contentModifier = Modifier
                .fillMaxWidth()
                .then(if (constrained) Modifier.widthIn(max = maxContentWidth) else Modifier)
                .then(if (constrained) Modifier.padding(horizontal = horizontalGutter) else Modifier)
                .padding(vertical = padding.vertical)

            Column(
                modifier = contentModifier,
                verticalArrangement = verticalArrangement,
                content = content,
            )
        }
    }
}
