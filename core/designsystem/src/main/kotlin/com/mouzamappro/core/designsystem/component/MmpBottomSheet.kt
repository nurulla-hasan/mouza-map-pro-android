package com.mouzamappro.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme

/**
 * Keyboard-safe `ModalBottomSheet` following Section 5.5 of `docs/DESIGN_SYSTEM.md`:
 * `contentWindowInsets = { WindowInsets(0, 0, 0, 0) }`, internal `navigationBarsPadding().imePadding()`,
 * and a scrollable body so inputs and CTAs never hide behind the keyboard or 3-button/gesture nav bar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MmpBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    sheetState: SheetState = rememberBottomSheetState(
        SheetValue.Hidden,
        setOf(SheetValue.Hidden, SheetValue.Expanded),
    ),
    showCloseButton: Boolean = !title.isNullOrBlank(),
    footer: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = MmpRadius.xxl, topEnd = MmpRadius.xxl),
        containerColor = colors.popover,
        contentColor = colors.popoverForeground,
        scrimColor = colors.sheetInk.copy(alpha = 0.52f),
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = MmpSpacing.md, bottom = MmpSpacing.sm)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(MmpRadius.shapeFull)
                    .background(colors.mutedForeground.copy(alpha = 0.35f)),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding(),
        ) {
            if (!title.isNullOrBlank() || showCloseButton) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = MmpSpacing.lg,
                            end = MmpSpacing.sm,
                            bottom = MmpSpacing.sm,
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                    ) {
                        if (!title.isNullOrBlank()) {
                            Text(
                                text = title,
                                style = typography.titleLarge,
                                color = colors.popoverForeground,
                            )
                        }
                        if (!subtitle.isNullOrBlank()) {
                            Text(
                                text = subtitle,
                                style = typography.bodyMedium,
                                color = colors.mutedForeground,
                            )
                        }
                    }

                    if (showCloseButton) {
                        IconButton(
                            onClick = onDismissRequest,
                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "বন্ধ করুন",
                                tint = colors.mutedForeground,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
                HorizontalDivider(thickness = 1.dp, color = colors.border)
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = MmpSpacing.lg, vertical = MmpSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
                content = content,
            )

            if (footer != null) {
                HorizontalDivider(thickness = 1.dp, color = colors.border)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(MmpSpacing.lg),
                ) {
                    footer()
                }
            }
        }
    }
}
