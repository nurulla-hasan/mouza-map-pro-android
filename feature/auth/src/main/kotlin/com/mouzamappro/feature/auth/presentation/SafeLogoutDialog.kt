package com.mouzamappro.feature.auth.presentation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mouzamappro.core.designsystem.component.BengaliNumberFormatter
import com.mouzamappro.core.designsystem.component.MmpConfirmationDialog

/**
 * Safe Logout Guard dialog displayed when unsynced local calculations exist in Room.
 */
@Composable
fun SafeLogoutDialog(
    pendingCount: Int,
    isLoading: Boolean,
    onSyncAndLogout: () -> Unit,
    onForceLogout: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val countBn = BengaliNumberFormatter.formatInteger(pendingCount)
    MmpConfirmationDialog(
        title = "অসিঙ্ক করা হিসাব রয়েছে",
        message = "আপনার ${countBn}টি অফলাইন হিসাব এখনো ক্লাউডে সিঙ্ক হয়নি। সিঙ্ক না করে লগআউট করলে এই হিসাবগুলো হারিয়ে যেতে পারে।",
        confirmText = "সিঙ্ক করে লগআউট",
        secondaryActionText = "সিঙ্ক ছাড়াই লগআউট",
        isSecondaryDestructive = true,
        dismissText = "বাতিল",
        isDestructive = false,
        isLoading = isLoading,
        icon = Icons.Outlined.CloudOff,
        onConfirm = onSyncAndLogout,
        onSecondaryAction = onForceLogout,
        onDismiss = onDismiss,
        modifier = modifier,
    )
}
