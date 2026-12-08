package com.mouzamappro.feature.surveyor.presentation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.icon.MmpIcons
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Badge
import com.mouzamappro.core.designsystem.ui.BadgeVariant
import com.mouzamappro.core.designsystem.ui.Button
import com.mouzamappro.core.designsystem.ui.ButtonSize
import com.mouzamappro.core.designsystem.ui.ButtonVariant
import com.mouzamappro.core.designsystem.ui.Card
import com.mouzamappro.core.designsystem.ui.CardVariant
import kotlinx.coroutines.launch

@Composable
internal fun CertificateUploadSection(
    certificateUrl: String?,
    certificateFileName: String?,
    isUploading: Boolean,
    isDeleting: Boolean,
    errorText: String?,
    enabled: Boolean,
    onUploadPreparedFile: (PreparedCertificateFile) -> Unit,
    onPreparationError: (String) -> Unit,
    onDeleteCertificate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val handleUri: (android.net.Uri?) -> Unit = { uri ->
        if (uri != null) {
            coroutineScope.launch {
                when (val prep = prepareCertificateFile(context, uri)) {
                    is CertificatePrepResult.Success -> onUploadPreparedFile(prep.file)
                    is CertificatePrepResult.Error -> onPreparationError(prep.messageBn)
                }
            }
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = handleUri,
    )

    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = handleUri,
    )

    val launchImagePicker = {
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
        )
    }

    val launchDocumentPicker = {
        documentPickerLauncher.launch(
            arrayOf("application/pdf", "image/jpeg", "image/png", "image/webp"),
        )
    }

    val isBusy = isUploading || isDeleting
    val hasCertificate = !certificateUrl.isNullOrBlank()
    val isPdf = certificateFileName?.endsWith(".pdf", ignoreCase = true) == true ||
        certificateUrl?.contains(".pdf", ignoreCase = true) == true

    Card(
        variant = CardVariant.Outlined,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "সনদপত্র / লাইসেন্স (ঐচ্ছিক)",
                    style = typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.cardForeground,
                    modifier = Modifier.weight(1f),
                )
                if (hasCertificate) {
                    Badge(
                        text = "সংযুক্ত",
                        variant = BadgeVariant.Pro,
                        leadingIcon = MmpIcons.BadgeCheck,
                    )
                }
            }

            Text(
                text = "সার্ভে ট্রেনিং সার্টিফিকেট বা লাইসেন্স (ছবি বা PDF, সর্বোচ্চ ৫ মেগাবাইট) আপলোড করলে যাচাই প্রক্রিয়া দ্রুত হয়।",
                style = typography.bodyMedium,
                color = colors.mutedForeground,
            )

            if (isUploading || isDeleting) {
                Surface(
                    shape = MmpRadius.shapeMd,
                    color = colors.muted,
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(MmpSpacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MmpSpacing.md),
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = colors.primary,
                        )
                        Text(
                            text = if (isUploading) "সনদপত্র আপলোড হচ্ছে..." else "সনদপত্র মুছে ফেলা হচ্ছে...",
                            style = typography.bodyMedium,
                            color = colors.foreground,
                        )
                    }
                }
            } else if (hasCertificate) {
                Surface(
                    shape = MmpRadius.shapeMd,
                    color = colors.primary.copy(alpha = 0.06f),
                    border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.30f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(MmpSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                        ) {
                            Icon(
                                imageVector = if (isPdf) Icons.Outlined.PictureAsPdf else Icons.Outlined.Description,
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.size(22.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = certificateFileName?.takeIf { it.isNotBlank() } ?: "সনদপত্র সংযুক্ত",
                                    style = typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.foreground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "আপলোড সম্পন্ন হয়েছে",
                                    style = typography.labelMedium,
                                    color = colors.mutedForeground,
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                        ) {
                            Button(
                                text = "পরিবর্তন",
                                variant = ButtonVariant.Outline,
                                size = ButtonSize.Default,
                                leadingIcon = Icons.Outlined.UploadFile,
                                enabled = enabled && !isBusy,
                                modifier = Modifier.weight(1f),
                                onClick = launchDocumentPicker,
                            )
                            Button(
                                text = "মুছুন",
                                variant = ButtonVariant.Destructive,
                                size = ButtonSize.Default,
                                leadingIcon = Icons.Outlined.DeleteOutline,
                                enabled = enabled && !isBusy,
                                modifier = Modifier.weight(1f),
                                onClick = onDeleteCertificate,
                            )
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(MmpSpacing.sm),
                ) {
                    Button(
                        text = "ছবি বাছাই",
                        variant = ButtonVariant.Outline,
                        size = ButtonSize.Default,
                        leadingIcon = Icons.Outlined.PhotoLibrary,
                        enabled = enabled && !isBusy,
                        modifier = Modifier.weight(1f),
                        onClick = launchImagePicker,
                    )
                    Button(
                        text = "PDF / ফাইল",
                        variant = ButtonVariant.Secondary,
                        size = ButtonSize.Default,
                        leadingIcon = Icons.Outlined.UploadFile,
                        enabled = enabled && !isBusy,
                        modifier = Modifier.weight(1f),
                        onClick = launchDocumentPicker,
                    )
                }
            }

            if (!errorText.isNullOrBlank()) {
                Text(
                    text = errorText,
                    style = typography.labelMedium,
                    color = colors.destructive,
                )
            }
        }
    }
}
