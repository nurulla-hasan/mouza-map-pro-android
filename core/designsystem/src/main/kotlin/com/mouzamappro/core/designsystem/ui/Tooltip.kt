package com.mouzamappro.core.designsystem.ui

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.TooltipState
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpTheme
import androidx.compose.material3.TooltipBox as MaterialTooltipBox

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Tooltip(
    text: String,
    modifier: Modifier = Modifier,
    state: TooltipState = rememberTooltipState(),
    enableUserInput: Boolean = true,
    content: @Composable () -> Unit,
) {
    MaterialTooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
            positioning = TooltipAnchorPosition.Above,
        ),
        tooltip = {
            PlainTooltip(
                shape = MmpRadius.shapeSm,
                containerColor = MmpTheme.colors.foreground,
                contentColor = MmpTheme.colors.background,
            ) {
                Text(
                    text = text,
                    style = MmpTheme.typography.labelMedium,
                )
            }
        },
        state = state,
        modifier = modifier,
        enableUserInput = enableUserInput,
        content = content,
    )
}
