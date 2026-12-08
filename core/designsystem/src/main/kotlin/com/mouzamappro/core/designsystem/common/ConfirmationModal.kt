package com.mouzamappro.core.designsystem.common

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.mouzamappro.core.designsystem.ui.AlertDialog
import com.mouzamappro.core.designsystem.ui.AlertDialogAction
import com.mouzamappro.core.designsystem.ui.AlertDialogCancel
import com.mouzamappro.core.designsystem.ui.AlertDialogDescription
import com.mouzamappro.core.designsystem.ui.AlertDialogFooter
import com.mouzamappro.core.designsystem.ui.AlertDialogHeader
import com.mouzamappro.core.designsystem.ui.AlertDialogMedia
import com.mouzamappro.core.designsystem.ui.AlertDialogTitle
import com.mouzamappro.core.designsystem.ui.ButtonVariant
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/**
 * Confirmation modal built on `ui.AlertDialog` supporting async confirmation loading states
 * and Bengali defaults, matching `new/web/src/components/common/confirmation-modal.tsx`.
 */
@Composable
fun ConfirmationModal(
    open: Boolean,
    onDismissRequest: () -> Unit,
    onConfirm: suspend () -> Unit,
    modifier: Modifier = Modifier,
    title: String = "আপনি কি নিশ্চিত?",
    description: String = "এই কাজটি পূর্বাবস্থায় ফেরানো যাবে না।",
    confirmText: String = "নিশ্চিত করুন",
    loadingText: String = "প্রক্রিয়াধীন...",
    cancelText: String = "বাতিল",
    destructive: Boolean = false,
    isLoading: Boolean? = null,
    media: (@Composable () -> Unit)? = null,
    content: (@Composable ColumnScope.() -> Unit)? = null,
) {
    if (!open) return

    val scope = rememberCoroutineScope()
    var internalLoading by remember { mutableStateOf(false) }
    val effectiveLoading = isLoading ?: internalLoading

    AlertDialog(
        onDismissRequest = { if (!effectiveLoading) onDismissRequest() },
        modifier = modifier,
        dismissOnBackPress = !effectiveLoading,
        dismissOnClickOutside = false,
    ) {
        AlertDialogHeader {
            if (media != null) {
                AlertDialogMedia { media() }
            }
            AlertDialogTitle(text = title)
            if (description.isNotBlank()) {
                AlertDialogDescription(text = description)
            }
        }

        if (content != null) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                content = content,
            )
        }

        AlertDialogFooter {
            AlertDialogCancel(
                text = cancelText,
                onClick = onDismissRequest,
                enabled = !effectiveLoading,
            )
            AlertDialogAction(
                text = if (effectiveLoading) loadingText else confirmText,
                onClick = {
                    if (isLoading != null) {
                        scope.launch {
                            onConfirm()
                        }
                    } else {
                        scope.launch {
                            internalLoading = true
                            try {
                                onConfirm()
                                onDismissRequest()
                            } catch (ce: CancellationException) {
                                throw ce
                            } finally {
                                internalLoading = false
                            }
                        }
                    }
                },
                variant = if (destructive) ButtonVariant.Destructive else ButtonVariant.Default,
                loading = effectiveLoading,
            )
        }
    }
}
