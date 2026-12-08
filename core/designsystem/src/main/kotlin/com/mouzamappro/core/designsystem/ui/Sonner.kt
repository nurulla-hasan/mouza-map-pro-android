package com.mouzamappro.core.designsystem.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import androidx.compose.material3.SnackbarHost as MaterialSnackbarHost
import androidx.compose.material3.Surface as MaterialSurface

enum class SnackbarTone {
    Default,
    Success,
    Error,
    Warning,
    Info,
}

data class AppSnackbarVisuals(
    override val message: String,
    val tone: SnackbarTone = SnackbarTone.Default,
    override val actionLabel: String? = null,
    override val duration: SnackbarDuration = SnackbarDuration.Short,
    override val withDismissAction: Boolean = false,
) : SnackbarVisuals

suspend fun SnackbarHostState.showAppSnackbar(
    message: String,
    tone: SnackbarTone = SnackbarTone.Default,
    actionLabel: String? = null,
    duration: SnackbarDuration = SnackbarDuration.Short,
    withDismissAction: Boolean = false,
): SnackbarResult = showSnackbar(
    AppSnackbarVisuals(
        message = message,
        tone = tone,
        actionLabel = actionLabel,
        duration = duration,
        withDismissAction = withDismissAction,
    ),
)

@Composable
fun AppSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    MaterialSnackbarHost(
        hostState = hostState,
        modifier = modifier,
    ) { data ->
        val visuals = data.visuals as? AppSnackbarVisuals
        val tone = visuals?.tone ?: SnackbarTone.Default
        val c = MmpTheme.colors

        val (accentColor, icon) = when (tone) {
            SnackbarTone.Success -> c.primary to Icons.Rounded.CheckCircle
            SnackbarTone.Error -> c.destructive to Icons.Rounded.Error
            SnackbarTone.Warning -> c.gold to Icons.Rounded.Warning
            SnackbarTone.Info -> c.blueprint to Icons.Rounded.Info
            SnackbarTone.Default -> c.foreground to null
        }

        val borderColor = if (tone == SnackbarTone.Default) {
            c.border
        } else {
            accentColor.copy(alpha = 0.45f)
        }

        MaterialSurface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MmpSpacing.lg, vertical = MmpSpacing.sm),
            shape = MmpRadius.shapeLg,
            color = c.popover,
            contentColor = c.popoverForeground,
            border = BorderStroke(1.dp, borderColor),
            shadowElevation = 6.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MmpSpacing.md, vertical = MmpSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Text(
                    text = data.visuals.message,
                    style = MmpTheme.typography.bodyMedium,
                    color = c.popoverForeground,
                    modifier = Modifier.weight(1f),
                )
                val actionLabel = data.visuals.actionLabel
                if (!actionLabel.isNullOrBlank()) {
                    Button(
                        text = actionLabel,
                        onClick = { data.performAction() },
                        variant = ButtonVariant.Ghost,
                        size = ButtonSize.Sm,
                    )
                }
                if (data.visuals.withDismissAction) {
                    Button(
                        icon = Icons.Rounded.Close,
                        contentDescription = "বন্ধ করুন",
                        onClick = { data.dismiss() },
                        variant = ButtonVariant.Ghost,
                        size = ButtonSize.IconSm,
                    )
                }
            }
        }
    }
}
