package com.mouzamappro.core.designsystem.component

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
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.theme.MmpThemeMode

/**
 * Light / Dark / System segmented selector with `48.dp` accessible touch targets.
 */
@Composable
fun MmpThemeToggle(
    selectedMode: MmpThemeMode,
    onModeSelected: (MmpThemeMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MmpRadius.shapeLg,
        color = colors.muted,
        border = BorderStroke(1.dp, colors.border),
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
                    color = if (isSelected) colors.card else colors.muted,
                    contentColor = if (isSelected) colors.primary else colors.mutedForeground,
                    border = if (isSelected) BorderStroke(1.dp, colors.border) else null,
                    shadowElevation = if (isSelected && !colors.isDark) 1.dp else 0.dp,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 36.dp)
                        .clip(MmpRadius.shapeMd)
                        .clickable(
                            role = Role.Tab,
                            onClick = { onModeSelected(mode) },
                        ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = MmpSpacing.sm, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs, Alignment.CenterHorizontally),
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = mode.labelBn,
                            style = typography.labelMedium,
                        )
                    }
                }
            }
        }
    }
}
