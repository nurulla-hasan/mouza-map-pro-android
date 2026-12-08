package com.mouzamappro.core.designsystem.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpSpacing

enum class PagePadding(val top: Dp, val bottom: Dp) {
    Default(top = MmpSpacing.xl, bottom = MmpSpacing.xxl),
    Compact(top = MmpSpacing.md, bottom = MmpSpacing.xl),
    Spacious(top = MmpSpacing.xxl, bottom = MmpSpacing.xxl + MmpSpacing.lg),
    None(top = 0.dp, bottom = 0.dp),
}

/**
 * Standard page container aligning horizontal gutters (`MmpSpacing.lg`), vertical section rhythm
 * (`spacedBy(MmpSpacing.lg)`), adaptive tablet width (`840.dp`), optional scrolling, and bottom slot.
 */
@Composable
fun PageWrapper(
    modifier: Modifier = Modifier,
    padding: PagePadding = PagePadding.Default,
    scrollable: Boolean = false,
    maxContentWidth: Dp = 840.dp,
    horizontalGutter: Dp = MmpSpacing.lg,
    sectionSpacing: Dp = MmpSpacing.lg,
    bottomSlot: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = maxContentWidth)
                .padding(horizontal = horizontalGutter),
        ) {
            val bodyModifier = Modifier
                .fillMaxWidth()
                .then(
                    if (scrollable && bottomSlot != null) {
                        Modifier.weight(1f, fill = false)
                    } else {
                        Modifier
                    },
                )
                .then(
                    if (scrollable) {
                        Modifier.verticalScroll(rememberScrollState())
                    } else {
                        Modifier
                    },
                )
                .padding(
                    top = padding.top,
                    bottom = if (bottomSlot != null) MmpSpacing.lg else padding.bottom,
                )

            Column(
                modifier = bodyModifier,
                verticalArrangement = Arrangement.spacedBy(sectionSpacing),
                content = content,
            )

            if (bottomSlot != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = padding.bottom),
                ) {
                    bottomSlot()
                }
            }
        }
    }
}
