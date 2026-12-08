package com.mouzamappro.feature.auth.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.common.BengaliNumberFormatter
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.AlertDialog
import com.mouzamappro.core.designsystem.ui.AlertDialogAction
import com.mouzamappro.core.designsystem.ui.AlertDialogCancel
import com.mouzamappro.core.designsystem.ui.AlertDialogDescription
import com.mouzamappro.core.designsystem.ui.AlertDialogHeader
import com.mouzamappro.core.designsystem.ui.AlertDialogMedia
import com.mouzamappro.core.designsystem.ui.AlertDialogTitle
import com.mouzamappro.core.designsystem.ui.ButtonVariant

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
    AlertDialog(
        onDismissRequest = { if (!isLoading) onDismiss() },
        modifier = modifier,
        dismissOnBackPress = !isLoading,
        dismissOnClickOutside = false,
    ) {
        AlertDialogHeader {
            AlertDialogMedia {
                Icon(
                    imageVector = Icons.Outlined.CloudOff,
                    contentDescription = null,
                    tint = MmpTheme.colors.primary,
                    modifier = Modifier.size(22.dp),
                )
            }
            AlertDialogTitle(text = "অসিঙ্ক করা হিসাব রয়েছে")
            AlertDialogDescription(
                text = "আপনার ${countBn}টি অফলাইন হিসাব এখনো ক্লাউডে সিঙ্ক হয়নি। সিঙ্ক না করে লগআউট করলে এই হিসাবগুলো হারিয়ে যেতে পারে।",
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
        ) {
            AlertDialogAction(
                text = "সিঙ্ক করে লগআউট",
                onClick = onSyncAndLogout,
                variant = ButtonVariant.Default,
                loading = isLoading,
                modifier = Modifier.fillMaxWidth(),
            )
            AlertDialogAction(
                text = "সিঙ্ক ছাড়াই লগআউট",
                onClick = onForceLogout,
                variant = ButtonVariant.Destructive,
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth(),
            )
            AlertDialogCancel(
                text = "বাতিল",
                onClick = onDismiss,
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
