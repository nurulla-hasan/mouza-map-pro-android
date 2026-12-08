package com.mouzamappro.core.designsystem.common

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Avatar
import com.mouzamappro.core.designsystem.ui.AvatarFallback
import com.mouzamappro.core.designsystem.ui.AvatarImage
import com.mouzamappro.core.designsystem.ui.AvatarSize
import com.mouzamappro.core.designsystem.ui.Spinner
import com.mouzamappro.core.designsystem.ui.SpinnerSize

/**
 * Profile avatar uploader with `ui.Avatar(isPro = ...)`, loading overlay, floating `48.dp`
 * camera action button, and built-in [ImageCropDialog] integration.
 * Mirrors `new/web/src/components/common/profile-avatar-upload.tsx`.
 */
@Composable
fun ProfileAvatarUpload(
    modifier: Modifier = Modifier,
    painter: Painter? = null,
    initials: String? = null,
    name: String = "প্রোফাইল ছবি",
    size: AvatarSize = AvatarSize.Xl,
    isPro: Boolean = false,
    editable: Boolean = true,
    isUploading: Boolean = false,
    onPickImageClick: () -> Unit = {},
    cropSourceBitmap: Bitmap? = null,
    cropSourceUri: Uri? = null,
    onCropDismiss: () -> Unit = {},
    onImageCropped: (ByteArray) -> Unit = {},
    avatarContent: (@Composable () -> Unit)? = null,
) {
    val c = MmpTheme.colors

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(size.dp)
                .alpha(if (isUploading) 0.60f else 1f),
            contentAlignment = Alignment.Center,
        ) {
            Avatar(size = size, isPro = isPro) {
                when {
                    avatarContent != null -> avatarContent()
                    painter != null -> AvatarImage(
                        painter = painter,
                        contentDescription = name,
                    )
                    else -> AvatarFallback(initials = initials)
                }
            }

            if (isUploading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(c.background.copy(alpha = 0.72f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Spinner(size = SpinnerSize.Lg)
                }
            }
        }

        if (editable && !isUploading) {
            CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                Surface(
                    onClick = onPickImageClick,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(28.dp),
                    shape = CircleShape,
                    color = c.primary,
                    contentColor = c.primaryForeground,
                    border = BorderStroke(1.5.dp, c.card),
                    shadowElevation = 2.dp,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.PhotoCamera,
                            contentDescription = "প্রোফাইল ছবি পরিবর্তন করুন",
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }
        }
    }

    if (cropSourceBitmap != null) {
        ImageCropDialog(
            open = true,
            sourceBitmap = cropSourceBitmap,
            onDismissRequest = onCropDismiss,
            onCropComplete = onImageCropped,
        )
    } else if (cropSourceUri != null) {
        ImageCropDialog(
            open = true,
            sourceUri = cropSourceUri,
            onDismissRequest = onCropDismiss,
            onCropComplete = onImageCropped,
        )
    }
}
