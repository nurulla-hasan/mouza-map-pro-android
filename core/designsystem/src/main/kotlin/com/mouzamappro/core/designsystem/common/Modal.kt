package com.mouzamappro.core.designsystem.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.ui.Button
import com.mouzamappro.core.designsystem.ui.ButtonVariant
import com.mouzamappro.core.designsystem.ui.Dialog
import com.mouzamappro.core.designsystem.ui.DialogDescription
import com.mouzamappro.core.designsystem.ui.DialogFooter
import com.mouzamappro.core.designsystem.ui.DialogHeader
import com.mouzamappro.core.designsystem.ui.DialogTitle
import com.mouzamappro.core.designsystem.ui.Separator

enum class ModalSize(val maxWidth: Dp) {
    Sm(384.dp),
    Default(512.dp),
    Lg(640.dp),
    Xl(768.dp),
}

/**
 * Keyboard-safe application modal built on `ui.Dialog` with bordered header, scrollable body,
 * and optional footer / close action, matching `new/web/src/components/common/modal.tsx`.
 */
@Composable
fun Modal(
    open: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    description: String? = null,
    size: ModalSize = ModalSize.Default,
    showCloseButton: Boolean = true,
    showCloseFooter: Boolean = false,
    closeFooterText: String = "বন্ধ করুন",
    dismissOnBackPress: Boolean = true,
    dismissOnClickOutside: Boolean = true,
    footer: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (!open) return

    Dialog(
        onDismissRequest = onDismissRequest,
        modifier = modifier.widthIn(max = size.maxWidth),
        dismissOnBackPress = dismissOnBackPress,
        dismissOnClickOutside = dismissOnClickOutside,
        showCloseButton = showCloseButton,
    ) {
        if (!title.isNullOrBlank() || !description.isNullOrBlank()) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
            ) {
                DialogHeader {
                    if (!title.isNullOrBlank()) {
                        DialogTitle(text = title)
                    }
                    if (!description.isNullOrBlank()) {
                        DialogDescription(text = description)
                    }
                }
                Separator()
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
            content = content,
        )

        if (footer != null) {
            DialogFooter(content = footer)
        } else if (showCloseFooter) {
            DialogFooter {
                Button(
                    text = closeFooterText,
                    onClick = onDismissRequest,
                    variant = ButtonVariant.Outline,
                )
            }
        }
    }
}
