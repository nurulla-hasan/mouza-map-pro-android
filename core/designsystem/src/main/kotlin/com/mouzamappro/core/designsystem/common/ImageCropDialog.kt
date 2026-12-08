package com.mouzamappro.core.designsystem.common

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ImageDecoder
import android.graphics.Rect
import android.graphics.RectF
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.Button
import com.mouzamappro.core.designsystem.ui.ButtonSize
import com.mouzamappro.core.designsystem.ui.ButtonVariant
import com.mouzamappro.core.designsystem.ui.Slider
import com.mouzamappro.core.designsystem.ui.Spinner
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.util.Locale
import kotlin.math.roundToInt

enum class CropShape {
    Circle,
    Rect,
}

/**
 * Native Compose circular/square pinch-drag-zoom cropper (`1:1` avatar or custom aspect)
 * with zoom slider (`1.0x–3.0x`) and `Dispatchers.Default` JPEG compression output.
 * Mirrors `new/web/src/components/common/image-crop-dialog.tsx`.
 */
@Composable
fun ImageCropDialog(
    open: Boolean,
    sourceBitmap: Bitmap?,
    onDismissRequest: () -> Unit,
    onCropComplete: (ByteArray) -> Unit,
    modifier: Modifier = Modifier,
    title: String = "ছবি ক্রপ ও সমন্বয় করুন",
    description: String = "ছবিটি টেনে ও জুম করে নির্ধারিত ফ্রেমের মধ্যে বসিয়ে নিন।",
    aspectRatio: Float = 1f,
    cropShape: CropShape = CropShape.Circle,
    outputSizePx: Int = 512,
    jpegQuality: Int = 85,
    maxOutputBytes: Int = 500 * 1024,
) {
    if (!open || sourceBitmap == null) return

    val c = MmpTheme.colors
    val scope = rememberCoroutineScope()

    var zoom by remember(sourceBitmap) { mutableFloatStateOf(1f) }
    var offset by remember(sourceBitmap) { mutableStateOf(Offset.Zero) }
    var viewportSize by remember { mutableStateOf(IntSize.Zero) }
    var isProcessing by remember { mutableStateOf(false) }

    val imageBitmap = remember(sourceBitmap) { sourceBitmap.asImageBitmap() }

    fun clampOffset(candidate: Offset, currentZoom: Float): Offset {
        if (viewportSize.width <= 0 || viewportSize.height <= 0) return Offset.Zero
        val vpW = viewportSize.width.toFloat()
        val vpH = viewportSize.height.toFloat()
        val imgW = sourceBitmap.width.toFloat().coerceAtLeast(1f)
        val imgH = sourceBitmap.height.toFloat().coerceAtLeast(1f)
        val baseScale = maxOf(vpW / imgW, vpH / imgH)
        val scaledW = imgW * baseScale * currentZoom
        val scaledH = imgH * baseScale * currentZoom
        val maxX = ((scaledW - vpW) / 2f).coerceAtLeast(0f)
        val maxY = ((scaledH - vpH) / 2f).coerceAtLeast(0f)
        return Offset(
            x = candidate.x.coerceIn(-maxX, maxX),
            y = candidate.y.coerceIn(-maxY, maxY),
        )
    }

    Modal(
        open = open,
        onDismissRequest = { if (!isProcessing) onDismissRequest() },
        modifier = modifier,
        title = title,
        description = description,
        dismissOnBackPress = !isProcessing,
        dismissOnClickOutside = !isProcessing,
        showCloseButton = !isProcessing,
        footer = {
            Button(
                text = "বাতিল",
                onClick = onDismissRequest,
                variant = ButtonVariant.Outline,
                leadingIcon = Icons.Rounded.Close,
                enabled = !isProcessing,
            )
            Button(
                text = "ক্রপ ও সংরক্ষণ",
                onClick = {
                    if (viewportSize.width <= 0 || viewportSize.height <= 0) return@Button
                    scope.launch {
                        isProcessing = true
                        try {
                            val bytes = cropAndCompressBitmap(
                                source = sourceBitmap,
                                viewportSize = viewportSize,
                                zoom = zoom,
                                offset = offset,
                                aspectRatio = aspectRatio,
                                outputSizePx = outputSizePx,
                                initialQuality = jpegQuality,
                                maxBytes = maxOutputBytes,
                            )
                            onCropComplete(bytes)
                            onDismissRequest()
                        } catch (ce: CancellationException) {
                            throw ce
                        } finally {
                            isProcessing = false
                        }
                    }
                },
                leadingIcon = Icons.Rounded.Check,
                loading = isProcessing,
                loadingText = "প্রক্রিয়াধীন...",
            )
        },
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(MmpSpacing.md),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 300.dp)
                    .aspectRatio(aspectRatio.coerceIn(0.4f, 2.5f))
                    .clip(MmpRadius.shapeLg)
                    .clipToBounds()
                    .background(c.muted)
                    .onSizeChanged { newSize ->
                        viewportSize = newSize
                        offset = clampOffset(offset, zoom)
                    }
                    .pointerInput(sourceBitmap) {
                        detectTransformGestures { _, pan, gestureZoom, _ ->
                            val nextZoom = (zoom * gestureZoom).coerceIn(1f, 3f)
                            zoom = nextZoom
                            offset = clampOffset(offset + pan, nextZoom)
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    bitmap = imageBitmap,
                    contentDescription = "ক্রপ প্রিভিউ",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = zoom
                            scaleY = zoom
                            translationX = offset.x
                            translationY = offset.y
                        },
                )

                val scrimColor = c.background.copy(alpha = 0.62f)
                val frameColor = c.primaryForeground
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cropPath = Path().apply {
                        if (cropShape == CropShape.Circle) {
                            val radius = size.minDimension / 2f
                            addOval(
                                androidx.compose.ui.geometry.Rect(
                                    left = center.x - radius,
                                    top = center.y - radius,
                                    right = center.x + radius,
                                    bottom = center.y + radius,
                                ),
                            )
                        } else {
                            addRect(
                                androidx.compose.ui.geometry.Rect(
                                    offset = Offset.Zero,
                                    size = size,
                                ),
                            )
                        }
                    }

                    clipPath(cropPath, clipOp = ClipOp.Difference) {
                        drawRect(color = scrimColor, size = size)
                    }

                    if (cropShape == CropShape.Circle) {
                        drawCircle(
                            color = frameColor,
                            radius = size.minDimension / 2f - 1.dp.toPx(),
                            style = Stroke(width = 2.dp.toPx()),
                        )
                    } else {
                        drawRect(
                            color = frameColor,
                            topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                            size = Size(size.width - 2.dp.toPx(), size.height - 2.dp.toPx()),
                            style = Stroke(width = 2.dp.toPx()),
                        )
                    }
                }
            }

            // Zoom slider control (1.0x - 3.0x)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MmpSpacing.xs),
            ) {
                Button(
                    icon = Icons.Rounded.ZoomOut,
                    contentDescription = "জুম কমান",
                    onClick = {
                        val next = (zoom - 0.2f).coerceIn(1f, 3f)
                        zoom = next
                        offset = clampOffset(offset, next)
                    },
                    variant = ButtonVariant.Ghost,
                    size = ButtonSize.Icon,
                    enabled = !isProcessing && zoom > 1f,
                )

                Slider(
                    value = zoom,
                    onValueChange = { next ->
                        val clampedZoom = next.coerceIn(1f, 3f)
                        zoom = clampedZoom
                        offset = clampOffset(offset, clampedZoom)
                    },
                    valueRange = 1f..3f,
                    enabled = !isProcessing,
                    modifier = Modifier.weight(1f),
                )

                Button(
                    icon = Icons.Rounded.ZoomIn,
                    contentDescription = "জুম বাড়ান",
                    onClick = {
                        val next = (zoom + 0.2f).coerceIn(1f, 3f)
                        zoom = next
                        offset = clampOffset(offset, next)
                    },
                    variant = ButtonVariant.Ghost,
                    size = ButtonSize.Icon,
                    enabled = !isProcessing && zoom < 3f,
                )

                Text(
                    text = String.format(Locale.US, "%.1fx", zoom),
                    style = MmpTheme.typography.monoSmall,
                    color = c.mutedForeground,
                    modifier = Modifier
                        .widthIn(min = 38.dp)
                        .padding(end = MmpSpacing.xs),
                )
            }
        }
    }
}

/**
 * URI-backed overload for [ImageCropDialog] that decodes the source image on [Dispatchers.IO].
 */
@Composable
fun ImageCropDialog(
    open: Boolean,
    sourceUri: Uri?,
    onDismissRequest: () -> Unit,
    onCropComplete: (ByteArray) -> Unit,
    modifier: Modifier = Modifier,
    title: String = "ছবি ক্রপ ও সমন্বয় করুন",
    description: String = "ছবিটি টেনে ও জুম করে নির্ধারিত ফ্রেমের মধ্যে বসিয়ে নিন।",
    aspectRatio: Float = 1f,
    cropShape: CropShape = CropShape.Circle,
    outputSizePx: Int = 512,
    jpegQuality: Int = 85,
    maxOutputBytes: Int = 500 * 1024,
) {
    if (!open || sourceUri == null) return

    val context = LocalContext.current
    var decodedBitmap by remember(sourceUri) { mutableStateOf<Bitmap?>(null) }
    var decodeFailed by remember(sourceUri) { mutableStateOf(false) }

    LaunchedEffect(sourceUri) {
        decodedBitmap = null
        decodeFailed = false
        val loaded = decodeBitmapSafely(context.contentResolver, sourceUri)
        if (loaded != null) {
            decodedBitmap = loaded
        } else {
            decodeFailed = true
        }
    }

    if (decodedBitmap != null) {
        ImageCropDialog(
            open = open,
            sourceBitmap = decodedBitmap,
            onDismissRequest = onDismissRequest,
            onCropComplete = onCropComplete,
            modifier = modifier,
            title = title,
            description = description,
            aspectRatio = aspectRatio,
            cropShape = cropShape,
            outputSizePx = outputSizePx,
            jpegQuality = jpegQuality,
            maxOutputBytes = maxOutputBytes,
        )
    } else {
        Modal(
            open = open,
            onDismissRequest = onDismissRequest,
            title = title,
            showCloseFooter = decodeFailed,
        ) {
            if (decodeFailed) {
                Text(
                    text = "ছবিটি লোড করা যায়নি। অনুগ্রহ করে অন্য একটি ছবি নির্বাচন করুন।",
                    style = MmpTheme.typography.bodyMedium,
                    color = MmpTheme.colors.destructive,
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = MmpSpacing.xl),
                    contentAlignment = Alignment.Center,
                ) {
                    Spinner()
                }
            }
        }
    }
}

private suspend fun decodeBitmapSafely(
    resolver: ContentResolver,
    uri: Uri,
): Bitmap? = withContext(Dispatchers.IO) {
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(resolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val maxDim = 2048
                val w = info.size.width
                val h = info.size.height
                if (w > maxDim || h > maxDim) {
                    val scale = maxDim.toFloat() / maxOf(w, h).toFloat()
                    decoder.setTargetSize(
                        (w * scale).roundToInt().coerceAtLeast(1),
                        (h * scale).roundToInt().coerceAtLeast(1),
                    )
                }
            }
        } else {
            resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            }
        }
    } catch (ce: CancellationException) {
        throw ce
    } catch (_: Exception) {
        null
    }
}

private suspend fun cropAndCompressBitmap(
    source: Bitmap,
    viewportSize: IntSize,
    zoom: Float,
    offset: Offset,
    aspectRatio: Float,
    outputSizePx: Int,
    initialQuality: Int,
    maxBytes: Int,
): ByteArray = withContext(Dispatchers.Default) {
    val vpW = viewportSize.width.toFloat().coerceAtLeast(1f)
    val vpH = viewportSize.height.toFloat().coerceAtLeast(1f)
    val imgW = source.width.toFloat().coerceAtLeast(1f)
    val imgH = source.height.toFloat().coerceAtLeast(1f)

    val baseScale = maxOf(vpW / imgW, vpH / imgH)
    val totalScale = (baseScale * zoom).coerceAtLeast(0.0001f)
    val scaledW = imgW * totalScale
    val scaledH = imgH * totalScale

    val srcLeft = (((scaledW - vpW) / 2f - offset.x) / totalScale).coerceIn(0f, imgW - 1f)
    val srcTop = (((scaledH - vpH) / 2f - offset.y) / totalScale).coerceIn(0f, imgH - 1f)
    val srcWidth = (vpW / totalScale).coerceIn(1f, imgW - srcLeft)
    val srcHeight = (vpH / totalScale).coerceIn(1f, imgH - srcTop)

    val outW = outputSizePx.coerceAtLeast(64)
    val outH = (outW / aspectRatio.coerceIn(0.4f, 2.5f)).roundToInt().coerceAtLeast(64)

    val output = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
    try {
        val canvas = Canvas(output)
        val srcRect = Rect(
            srcLeft.roundToInt(),
            srcTop.roundToInt(),
            (srcLeft + srcWidth).roundToInt().coerceAtMost(source.width),
            (srcTop + srcHeight).roundToInt().coerceAtMost(source.height),
        )
        val dstRect = RectF(0f, 0f, outW.toFloat(), outH.toFloat())
        canvas.drawBitmap(source, srcRect, dstRect, null)

        val stream = ByteArrayOutputStream()
        var quality = initialQuality.coerceIn(40, 100)
        output.compress(Bitmap.CompressFormat.JPEG, quality, stream)
        while (stream.size() > maxBytes && quality > 45) {
            stream.reset()
            quality = (quality - 10).coerceAtLeast(45)
            output.compress(Bitmap.CompressFormat.JPEG, quality, stream)
        }
        stream.toByteArray()
    } finally {
        output.recycle()
    }
}
