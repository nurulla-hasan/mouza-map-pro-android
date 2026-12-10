package com.mouzamappro.feature.tool.bontok.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.ui.Button
import com.mouzamappro.core.designsystem.ui.ButtonSize
import com.mouzamappro.core.designsystem.ui.ButtonVariant
import com.mouzamappro.core.designsystem.ui.Sheet
import com.mouzamappro.feature.tool.bontok.engine.BontokMetadata

/**
 * Bottom sheet for editing Mouza, owner, date, sheet title, and surveyor information
 * when tapped directly from the live A4 Canvas or bottom action dock.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BontokMetadataSheet(
    metadata: BontokMetadata,
    onMetadataChange: (BontokMetadata) -> Unit,
    onDismiss: () -> Unit,
) {
    Sheet(
        onDismissRequest = onDismiss,
        title = "মৌজা, মালিক ও সার্ভেয়ারের তথ্য",
        description = "কাগজের হেডার ও স্বাক্ষর অংশে দেখানো তথ্য আপডেট করুন",
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = MmpSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
        ) {
            MetadataFieldsContent(
                metadata = metadata,
                onChange = onMetadataChange,
            )

            Button(
                text = "সম্পন্ন",
                onClick = onDismiss,
                variant = ButtonVariant.Default,
                size = ButtonSize.Sm,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
