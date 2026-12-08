package com.mouzamappro.core.designsystem.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.SettingsBrightness
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.theme.MmpThemeMode

/**
 * Light / Dark / System segmented selector with `48.dp` accessible touch targets.
 */
@Composable
fun ThemeToggle(
    selectedMode: MmpThemeMode,
    onModeSelected: (MmpThemeMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = MmpTheme.colors
    val t = MmpTheme.typography

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MmpRadius.shapeLg,
        color = c.muted,
        border = BorderStroke(1.dp, c.border),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MmpSpacing.xs),
            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
        ) {
            MmpThemeMode.entries.forEach { mode ->
                val isSelected = mode == selectedMode
                val icon = when (mode) {
                    MmpThemeMode.Light -> Icons.Outlined.LightMode
                    MmpThemeMode.Dark -> Icons.Outlined.DarkMode
                    MmpThemeMode.System -> Icons.Outlined.SettingsBrightness
                }

                Surface(
                    shape = MmpRadius.shapeMd,
                    color = if (isSelected) c.card else c.muted,
                    contentColor = if (isSelected) c.primary else c.mutedForeground,
                    border = if (isSelected) BorderStroke(1.dp, c.border) else null,
                    shadowElevation = if (isSelected && !c.isDark) 1.dp else 0.dp,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(MmpRadius.shapeMd)
                        .clickable(
                            role = Role.Tab,
                            onClick = { onModeSelected(mode) },
                        )
                        .semantics { selected = isSelected },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = MmpSpacing.sm, vertical = MmpSpacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs, Alignment.CenterHorizontally),
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = mode.labelBn,
                            style = t.labelMedium,
                        )
                    }
                }
            }
        }
    }
}
