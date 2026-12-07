package com.mouzamappro.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme

enum class MmpSnackbarTone {
    Default,
    Success,
    Error,
    Warning,
}

data class MmpSnackbarVisuals(
    override val message: String,
    val tone: MmpSnackbarTone = MmpSnackbarTone.Default,
    override val actionLabel: String? = null,
    override val withDismissAction: Boolean = false,
    override val duration: SnackbarDuration = SnackbarDuration.Short,
) : SnackbarVisuals

suspend fun SnackbarHostState.showMmpSnackbar(
    message: String,
    tone: MmpSnackbarTone = MmpSnackbarTone.Default,
    actionLabel: String? = null,
    duration: SnackbarDuration = SnackbarDuration.Short,
): SnackbarResult = showSnackbar(
    MmpSnackbarVisuals(
        message = message,
        tone = tone,
        actionLabel = actionLabel,
        duration = duration,
    ),
)

/**
 * Semantic snackbar host rendering `Success` (`primary`), `Error` (`destructive`),
 * `Warning` (`gold`), and `Default` (`popover`) toasts.
 */
@Composable
fun MmpSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    SnackbarHost(
        hostState = hostState,
        modifier = modifier,
    ) { snackbarData ->
        val tone = (snackbarData.visuals as? MmpSnackbarVisuals)?.tone ?: MmpSnackbarTone.Default

        val (containerColor, contentColor, borderColor, icon) = when (tone) {
            MmpSnackbarTone.Success -> SnackbarStyle(
                container = colors.primary,
                content = colors.primaryForeground,
                border = colors.primary,
                icon = Icons.Outlined.CheckCircle,
            )
            MmpSnackbarTone.Error -> SnackbarStyle(
                container = colors.destructive,
                content = colors.destructiveForeground,
                border = colors.destructive,
                icon = Icons.Outlined.ErrorOutline,
            )
            MmpSnackbarTone.Warning -> SnackbarStyle(
                container = colors.gold,
                content = colors.goldForeground,
                border = colors.goldForeground.copy(alpha = 0.25f),
                icon = Icons.Outlined.WarningAmber,
            )
            MmpSnackbarTone.Default -> SnackbarStyle(
                container = colors.popover,
                content = colors.popoverForeground,
                border = colors.border,
                icon = Icons.Outlined.Info,
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MmpSpacing.lg, vertical = MmpSpacing.sm),
            shape = MmpRadius.shapeMd,
            color = containerColor,
            contentColor = contentColor,
            border = BorderStroke(1.dp, borderColor),
            shadowElevation = 4.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .padding(horizontal = MmpSpacing.md, vertical = MmpSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(20.dp),
                )

                Text(
                    text = snackbarData.visuals.message,
                    style = typography.bodyMedium,
                    color = contentColor,
                    modifier = Modifier.weight(1f),
                )

                val actionLabel = snackbarData.visuals.actionLabel
                if (!actionLabel.isNullOrBlank()) {
                    TextButton(
                        onClick = { snackbarData.performAction() },
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                    ) {
                        Text(
                            text = actionLabel,
                            style = typography.labelLarge,
                            color = contentColor,
                        )
                    }
                }
            }
        }
    }
}

private data class SnackbarStyle(
    val container: androidx.compose.ui.graphics.Color,
    val content: androidx.compose.ui.graphics.Color,
    val border: androidx.compose.ui.graphics.Color,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
)
