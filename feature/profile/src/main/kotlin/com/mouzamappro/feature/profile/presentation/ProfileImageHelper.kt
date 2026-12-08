package com.mouzamappro.feature.profile.presentation

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

private const val MAX_PROFILE_IMAGE_BYTES = 5 * 1024 * 1024
private const val MAX_IMAGE_DIMENSION = 1600
private val ALLOWED_IMAGE_MIME_TYPES = setOf(
    "image/jpeg",
    "image/jpg",
    "image/png",
    "image/webp",
)
private val JPEG_QUALITY_STEPS = intArrayOf(90, 80, 70, 60, 50)

data class PreparedProfileImage(
    val bytes: ByteArray,
    val mimeType: String,
    val fileName: String,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is PreparedProfileImage) return false
        return bytes.contentEquals(other.bytes) &&
            mimeType == other.mimeType &&
            fileName == other.fileName
    }

    override fun hashCode(): Int {
        var result = bytes.contentHashCode()
        result = 31 * result + mimeType.hashCode()
        result = 31 * result + fileName.hashCode()
        return result
    }
}

sealed interface ProfileImagePrepResult {
    data class Success(val image: PreparedProfileImage) : ProfileImagePrepResult
    data class Error(val messageBn: String) : ProfileImagePrepResult
}

/**
 * Reads, validates, and downscales/compresses a picked image on [Dispatchers.IO] so the
 * uploaded avatar never exceeds 5 MB and uses a backend-accepted MIME type.
 */
suspend fun prepareProfileImage(
    context: Context,
    uri: Uri,
): ProfileImagePrepResult = withContext(Dispatchers.IO) {
    try {
        val rawBytes = context.contentResolver.openInputStream(uri)?.use { input ->
            input.readBytes()
        }
        if (rawBytes == null || rawBytes.isEmpty()) {
            return@withContext ProfileImagePrepResult.Error(
                "ছবি পড়া যায়নি। অনুগ্রহ করে আবার চেষ্টা করুন।",
            )
        }

        val resolvedMime = context.contentResolver.getType(uri)?.trim()?.lowercase().orEmpty()
        if (rawBytes.size <= MAX_PROFILE_IMAGE_BYTES && resolvedMime in ALLOWED_IMAGE_MIME_TYPES) {
            val normalizedMime = if (resolvedMime == "image/jpg") "image/jpeg" else resolvedMime
            val fileName = when (normalizedMime) {
                "image/png" -> "avatar.png"
                "image/webp" -> "avatar.webp"
                else -> "avatar.jpg"
            }
            return@withContext ProfileImagePrepResult.Success(
                PreparedProfileImage(
                    bytes = rawBytes,
                    mimeType = normalizedMime,
                    fileName = fileName,
                ),
            )
        }

        val boundsOptions = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, boundsOptions)
        if (boundsOptions.outWidth <= 0 || boundsOptions.outHeight <= 0) {
            return@withContext ProfileImagePrepResult.Error(
                "ছবি প্রক্রিয়াকরণ করা যায়নি। অনুগ্রহ করে অন্য একটি ছবি নির্বাচন করুন।",
            )
        }

        val decodeOptions = BitmapFactory.Options().apply {
            inSampleSize = calculateInSampleSize(
                width = boundsOptions.outWidth,
                height = boundsOptions.outHeight,
                maxDimension = MAX_IMAGE_DIMENSION,
            )
        }
        val bitmap = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOptions)
            ?: return@withContext ProfileImagePrepResult.Error(
                "ছবি প্রক্রিয়াকরণ করা যায়নি। অনুগ্রহ করে অন্য একটি ছবি নির্বাচন করুন।",
            )

        val compressedBytes = try {
            compressBitmapToJpegLimit(bitmap)
        } finally {
            bitmap.recycle()
        }

        if (compressedBytes == null) {
            ProfileImagePrepResult.Error("ছবির আকার সর্বোচ্চ ৫ মেগাবাইট হতে পারবে।")
        } else {
            ProfileImagePrepResult.Success(
                PreparedProfileImage(
                    bytes = compressedBytes,
                    mimeType = "image/jpeg",
                    fileName = "avatar.jpg",
                ),
            )
        }
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Throwable) {
        ProfileImagePrepResult.Error(
            "ছবি প্রক্রিয়াকরণ করা যায়নি। অনুগ্রহ করে অন্য একটি ছবি নির্বাচন করুন।",
        )
    }
}

private fun calculateInSampleSize(
    width: Int,
    height: Int,
    maxDimension: Int,
): Int {
    var sampleSize = 1
    var halfWidth = width
    var halfHeight = height
    while (halfWidth > maxDimension || halfHeight > maxDimension) {
        halfWidth /= 2
        halfHeight /= 2
        sampleSize *= 2
    }
    return sampleSize.coerceAtLeast(1)
}

private fun compressBitmapToJpegLimit(bitmap: Bitmap): ByteArray? {
    val stream = ByteArrayOutputStream()
    for (quality in JPEG_QUALITY_STEPS) {
        stream.reset()
        val ok = bitmap.compress(Bitmap.CompressFormat.JPEG, quality, stream)
        if (!ok) {
            return null
        }
        val bytes = stream.toByteArray()
        if (bytes.size <= MAX_PROFILE_IMAGE_BYTES) {
            return bytes
        }
    }
    return null
}
