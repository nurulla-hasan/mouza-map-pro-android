package com.mouzamappro.core.designsystem.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme

/**
 * Full-screen edge-to-edge tool scaffold enforcing Section 5 of `docs/DESIGN_SYSTEM.md`:
 * - Canvas draws edge-to-edge behind system bars
 * - Top overlays apply `statusBarsPadding()` + `displayCutoutPadding()`
 * - Bottom results pill & floating dock apply `navigationBarsPadding()` + `imePadding()`
 */
@Composable
fun ToolScaffold(
    canvas: @Composable BoxScope.() -> Unit,
    modifier: Modifier = Modifier,
    topBar: (@Composable () -> Unit)? = null,
    offlineBanner: (@Composable () -> Unit)? = null,
    resultsPill: (@Composable () -> Unit)? = null,
    floatingDock: (@Composable () -> Unit)? = null,
    snackbarHost: (@Composable () -> Unit)? = null,
    inspectorSheet: (@Composable () -> Unit)? = null,
) {
    val c = MmpTheme.colors

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(c.background),
    ) {
        canvas()

        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .displayCutoutPadding(),
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
        ) {
            topBar?.invoke()
            if (offlineBanner != null) {
                Box(modifier = Modifier.padding(horizontal = MmpSpacing.lg)) {
                    offlineBanner()
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = MmpSpacing.lg, vertical = MmpSpacing.md),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
        ) {
            snackbarHost?.invoke()
            resultsPill?.invoke()
            floatingDock?.invoke()
        }

        inspectorSheet?.invoke()
    }
}

/**
 * Floating bottom dock container for studio/map tool actions (`48.dp+` touch buttons).
 */
@Composable
fun FloatingDock(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    val c = MmpTheme.colors

    Surface(
        modifier = modifier,
        shape = MmpRadius.shapeXl,
        color = c.popover.copy(alpha = 0.96f),
        contentColor = c.popoverForeground,
        border = BorderStroke(1.dp, c.border),
        shadowElevation = 6.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = MmpSpacing.sm, vertical = MmpSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
            content = content,
        )
    }
}

/**
 * Floating live measurement readout pill (`GeistMono` tabular numbers + Bengali unit label).
 */
@Composable
fun ResultsPill(
    label: String,
    valueText: String,
    modifier: Modifier = Modifier,
    secondaryText: String? = null,
    trailingAction: (@Composable () -> Unit)? = null,
) {
    val c = MmpTheme.colors
    val t = MmpTheme.typography

    Surface(
        modifier = modifier,
        shape = MmpRadius.shapeFull,
        color = c.popover.copy(alpha = 0.96f),
        contentColor = c.popoverForeground,
        border = BorderStroke(1.dp, c.border),
        shadowElevation = 4.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = MmpSpacing.lg, vertical = MmpSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
        ) {
            Text(
                text = label,
                style = t.labelMedium,
                color = c.mutedForeground,
            )
            Text(
                text = valueText,
                style = t.monoValue,
                color = c.primary,
            )
            if (!secondaryText.isNullOrBlank()) {
                Text(
                    text = secondaryText,
                    style = t.monoSmall,
                    color = c.popoverForeground,
                )
            }
            trailingAction?.invoke()
        }
    }
}
