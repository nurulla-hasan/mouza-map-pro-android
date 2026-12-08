package com.mouzamappro.core.designsystem.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme

enum class TabsListVariant {
    Default,
    Line,
}

enum class TabsTone {
    Default,
    Primary,
    Blueprint,
    Clay,
    Plum,
    Highlight,
}

@Immutable
private data class TabsScopeState(
    val selectedIndex: Int,
    val onSelect: (Int) -> Unit,
    val listVariant: TabsListVariant = TabsListVariant.Default,
    val fullWidth: Boolean = false,
)

private val LocalTabsState = staticCompositionLocalOf {
    TabsScopeState(selectedIndex = 0, onSelect = {})
}

@Composable
fun Tabs(
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    CompositionLocalProvider(
        LocalTabsState provides TabsScopeState(selectedIndex = selectedIndex, onSelect = onSelect),
    ) {
        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            content = content,
        )
    }
}

@Composable
fun TabsList(
    modifier: Modifier = Modifier,
    variant: TabsListVariant = TabsListVariant.Default,
    fullWidth: Boolean = false,
    scrollable: Boolean = false,
    content: @Composable RowScope.() -> Unit,
) {
    val current = LocalTabsState.current
    val containerColor = when (variant) {
        TabsListVariant.Default -> MmpTheme.colors.muted
        TabsListVariant.Line -> Color.Transparent
    }

    val rowModifier = modifier
        .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier)
        .clip(if (variant == TabsListVariant.Default) MmpRadius.shapeMd else MmpRadius.shapeSm)
        .background(containerColor)
        .padding(if (variant == TabsListVariant.Default) MmpSpacing.xs else 0.dp)
        .then(if (scrollable) Modifier.horizontalScroll(rememberScrollState()) else Modifier)

    CompositionLocalProvider(
        LocalTabsState provides current.copy(listVariant = variant, fullWidth = fullWidth),
    ) {
        Column {
            Row(
                modifier = rowModifier,
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
                content = content,
            )
            if (variant == TabsListVariant.Line) {
                Separator()
            }
        }
    }
}

@Composable
fun RowScope.TabsTrigger(
    index: Int,
    text: String,
    modifier: Modifier = Modifier,
    tone: TabsTone = TabsTone.Default,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
) {
    val state = LocalTabsState.current
    val isSelected = state.selectedIndex == index
    val c = MmpTheme.colors

    val (activeBg, activeFg, activeBorder) = when (tone) {
        TabsTone.Default -> Triple(c.background, c.foreground, c.border)
        TabsTone.Primary -> Triple(c.primary, c.primaryForeground, c.primary)
        TabsTone.Blueprint -> Triple(c.blueprint, c.blueprintForeground, c.blueprint)
        TabsTone.Clay -> Triple(c.clay, c.clayForeground, c.clay)
        TabsTone.Plum -> Triple(c.plum, c.plumForeground, c.plum)
        TabsTone.Highlight -> Triple(c.highlight, c.highlightForeground, c.highlight)
    }

    val inactiveFg = c.mutedForeground
    val bgColor = when {
        state.listVariant == TabsListVariant.Line -> Color.Transparent
        isSelected -> activeBg
        else -> Color.Transparent
    }
    val fgColor = when {
        !enabled -> inactiveFg.copy(alpha = 0.50f)
        state.listVariant == TabsListVariant.Line && isSelected ->
            if (tone == TabsTone.Default) c.foreground else activeBg
        isSelected -> activeFg
        else -> inactiveFg
    }

    val baseModifier = modifier
        .then(if (state.fullWidth) Modifier.weight(1f) else Modifier)
        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
        .clip(MmpRadius.shapeSm)
        .background(bgColor)
        .then(
            if (isSelected && state.listVariant == TabsListVariant.Default) {
                Modifier.border(1.dp, activeBorder.copy(alpha = 0.35f), MmpRadius.shapeSm)
            } else {
                Modifier
            },
        )
        .clickable(
            enabled = enabled,
            role = Role.Tab,
            onClick = { state.onSelect(index) },
        )
        .semantics { selected = isSelected }

    Column(
        modifier = baseModifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides fgColor) {
            ProvideTextStyle(value = MmpTheme.typography.labelLarge) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = MmpSpacing.md,
                        vertical = MmpSpacing.sm,
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
                ) {
                    if (leadingIcon != null) {
                        Icon(
                            imageVector = leadingIcon,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Text(
                        text = text,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        if (state.listVariant == TabsListVariant.Line && isSelected) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(if (tone == TabsTone.Default) c.primary else activeBg),
            )
        }
    }
}

@Composable
fun TabsContent(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val state = LocalTabsState.current
    if (state.selectedIndex == index) {
        Box(modifier = modifier.fillMaxWidth()) {
            content()
        }
    }
}
