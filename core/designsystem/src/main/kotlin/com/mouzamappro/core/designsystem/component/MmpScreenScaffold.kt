package com.mouzamappro.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme

/**
 * Standard content screen scaffold enforcing Section 5.3 of `docs/DESIGN_SYSTEM.md`:
 * - Adaptive tablet/foldable max width (`840.dp`)
 * - Proper `consumeWindowInsets(innerPadding)` before `imePadding()`
 * - `navigationBarsPadding()` on bottom bar / sticky footer
 * - Dedicated `offlineBanner` slot and zero hardcoded system bar heights
 */
@Composable
fun MmpScreenScaffold(
    modifier: Modifier = Modifier,
    topBar: (@Composable () -> Unit)? = null,
    bottomBar: (@Composable () -> Unit)? = null,
    applyBottomBarNavigationPadding: Boolean = true,
    offlineBanner: (@Composable () -> Unit)? = null,
    snackbarHost: (@Composable () -> Unit)? = null,
    floatingActionButton: (@Composable () -> Unit)? = null,
    scrollable: Boolean = false,
    maxContentWidth: Dp = 840.dp,
    contentPadding: PaddingValues = PaddingValues(
        start = MmpSpacing.lg,
        top = MmpSpacing.sm,
        end = MmpSpacing.lg,
        bottom = MmpSpacing.md,
    ),
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(MmpSpacing.lg),
    containerColor: Color = MmpTheme.colors.background,
    contentWindowInsets: WindowInsets = WindowInsets.safeDrawing,
    content: @Composable ColumnScope.() -> Unit,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            topBar?.invoke()
        },
        bottomBar = {
            if (bottomBar != null) {
                if (applyBottomBarNavigationPadding) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding(),
                    ) {
                        bottomBar()
                    }
                } else {
                    bottomBar()
                }
            }
        },
        snackbarHost = {
            snackbarHost?.invoke()
        },
        floatingActionButton = {
            floatingActionButton?.invoke()
        },
        containerColor = containerColor,
        contentColor = MmpTheme.colors.foreground,
        contentWindowInsets = contentWindowInsets,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = maxContentWidth),
            ) {
                if (offlineBanner != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = MmpSpacing.lg,
                                end = MmpSpacing.lg,
                                top = MmpSpacing.sm,
                            ),
                    ) {
                        offlineBanner()
                    }
                }

                val bodyModifier = if (scrollable) {
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(contentPadding)
                } else {
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(contentPadding)
                }

                Column(
                    modifier = bodyModifier,
                    verticalArrangement = verticalArrangement,
                    content = content,
                )
            }
        }
    }
}
