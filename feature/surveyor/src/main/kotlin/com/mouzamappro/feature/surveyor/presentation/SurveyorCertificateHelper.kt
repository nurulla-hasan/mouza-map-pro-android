package com.mouzamappro.feature.surveyor.presentation

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

internal const val MAX_CERTIFICATE_BYTES = 5 * 1024 * 1024
private const val MAX_CERTIFICATE_IMAGE_DIMENSION = 1800

private val ALLOWED_CERTIFICATE_MIME_TYPES = setOf(
    "application/pdf",
    "image/jpeg",
    "image/jpg",
    "image/png",
    "image/webp",
)

private val JPEG_QUALITY_STEPS = intArrayOf(90, 80, 70, 60, 50)

data class PreparedCertificateFile(
    val bytes: ByteArray,
    val mimeType: String,
    val fileName: String,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is PreparedCertificateFile) return false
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

sealed interface CertificatePrepResult {
    data class Success(val file: PreparedCertificateFile) : CertificatePrepResult
    data class Error(val messageBn: String) : CertificatePrepResult
}

/**
 * Reads, validates, and downscales/compresses a picked surveyor certificate (image or PDF)
 * on [Dispatchers.IO] so the uploaded document stays within 5 MB and uses a backend-accepted MIME type.
 */
suspend fun prepareCertificateFile(
    context: Context,
    uri: Uri,
): CertificatePrepResult = withContext(Dispatchers.IO) {
    try {
        val rawBytes = context.contentResolver.openInputStream(uri)?.use { input ->
            input.readBytes()
        }
        if (rawBytes == null || rawBytes.isEmpty()) {
            return@withContext CertificatePrepResult.Error(
                "সার্টিফিকেট ফাইল পড়া যায়নি। অনুগ্রহ করে আবার চেষ্টা করুন।",
            )
        }

        val resolverMime = context.contentResolver.getType(uri)?.trim()?.lowercase().orEmpty()
        val sniffedMime = sniffCertificateMimeType(rawBytes)
        val resolvedMime = when {
            sniffedMime != null -> sniffedMime
            resolverMime in ALLOWED_CERTIFICATE_MIME_TYPES -> {
                if (resolverMime == "image/jpg") "image/jpeg" else resolverMime
            }
            else -> ""
        }

        val displayName = resolveDisplayFileName(context, uri)

        if (resolvedMime == "application/pdf") {
            if (!isPdfHeader(rawBytes)) {
                return@withContext CertificatePrepResult.Error(
                    "বৈধ PDF ফাইল নির্বাচন করুন।",
                )
            }
            if (rawBytes.size > MAX_CERTIFICATE_BYTES) {
                return@withContext CertificatePrepResult.Error(
                    "সার্টিফিকেট PDF ফাইলের আকার সর্বোচ্চ ৫ মেগাবাইট হতে পারবে।",
                )
            }
            val safeName = ensureFileExtension(displayName, "certificate.pdf", ".pdf")
            return@withContext CertificatePrepResult.Success(
                PreparedCertificateFile(
                    bytes = rawBytes,
                    mimeType = "application/pdf",
                    fileName = safeName,
                ),
            )
        }

        if (resolvedMime !in ALLOWED_CERTIFICATE_MIME_TYPES && sniffedMime == null) {
            return@withContext CertificatePrepResult.Error(
                "শুধুমাত্র PDF অথবা ছবি (JPG, PNG, WebP) ফাইল গ্রহণযোগ্য।",
            )
        }

        if (rawBytes.size <= MAX_CERTIFICATE_BYTES && resolvedMime in ALLOWED_CERTIFICATE_MIME_TYPES) {
            val defaultName = when (resolvedMime) {
                "image/png" -> "certificate.png"
                "image/webp" -> "certificate.webp"
                else -> "certificate.jpg"
            }
            val ext = when (resolvedMime) {
                "image/png" -> ".png"
                "image/webp" -> ".webp"
                else -> ".jpg"
            }
            return@withContext CertificatePrepResult.Success(
                PreparedCertificateFile(
                    bytes = rawBytes,
                    mimeType = resolvedMime,
                    fileName = ensureFileExtension(displayName, defaultName, ext),
                ),
            )
        }

        val boundsOptions = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, boundsOptions)
        if (boundsOptions.outWidth <= 0 || boundsOptions.outHeight <= 0) {
            return@withContext CertificatePrepResult.Error(
                "সার্টিফিকেট ছবি প্রক্রিয়াকরণ করা যায়নি। অনুগ্রহ করে অন্য একটি ফাইল নির্বাচন করুন।",
            )
        }

        val decodeOptions = BitmapFactory.Options().apply {
            inSampleSize = calculateInSampleSize(
                width = boundsOptions.outWidth,
                height = boundsOptions.outHeight,
                maxDimension = MAX_CERTIFICATE_IMAGE_DIMENSION,
            )
        }
        val bitmap = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOptions)
            ?: return@withContext CertificatePrepResult.Error(
                "সার্টিফিকেট ছবি প্রক্রিয়াকরণ করা যায়নি। অনুগ্রহ করে অন্য একটি ফাইল নির্বাচন করুন।",
            )

        val compressedBytes = try {
            compressBitmapToJpegLimit(bitmap)
        } finally {
            bitmap.recycle()
        }

        if (compressedBytes == null) {
            CertificatePrepResult.Error("সার্টিফিকেটের আকার সর্বোচ্চ ৫ মেগাবাইট হতে পারবে।")
        } else {
            CertificatePrepResult.Success(
                PreparedCertificateFile(
                    bytes = compressedBytes,
                    mimeType = "image/jpeg",
                    fileName = ensureJpegExtension(displayName),
                ),
            )
        }
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Throwable) {
        CertificatePrepResult.Error(
            "সার্টিফিকেট ফাইল প্রক্রিয়াকরণ করা যায়নি। অনুগ্রহ করে অন্য একটি ফাইল নির্বাচন করুন।",
        )
    }
}

private fun resolveDisplayFileName(context: Context, uri: Uri): String? {
    return try {
        context.contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null,
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index >= 0) cursor.getString(index)?.trim()?.takeIf { it.isNotEmpty() } else null
            } else {
                null
            }
        }
    } catch (_: Throwable) {
        null
    }
}

private fun ensureFileExtension(
    rawName: String?,
    fallback: String,
    expectedExtension: String,
): String {
    val clean = rawName?.trim()?.replace("\"", "")?.takeIf { it.isNotEmpty() } ?: return fallback
    return if (clean.contains('.')) clean else "$clean$expectedExtension"
}

private fun ensureJpegExtension(rawName: String?): String {
    val clean = rawName?.trim()?.replace("\"", "")?.takeIf { it.isNotEmpty() } ?: return "certificate.jpg"
    val dotIndex = clean.lastIndexOf('.')
    val stem = if (dotIndex > 0) clean.substring(0, dotIndex) else clean
    return "$stem.jpg"
}

private fun isPdfHeader(bytes: ByteArray): Boolean {
    if (bytes.size < 5) return false
    return bytes[0] == 0x25.toByte() &&
        bytes[1] == 0x50.toByte() &&
        bytes[2] == 0x44.toByte() &&
        bytes[3] == 0x46.toByte() &&
        bytes[4] == 0x2D.toByte()
}

private fun sniffCertificateMimeType(bytes: ByteArray): String? {
    if (isPdfHeader(bytes)) return "application/pdf"
    if (bytes.size >= 3 &&
        bytes[0] == 0xFF.toByte() &&
        bytes[1] == 0xD8.toByte() &&
        bytes[2] == 0xFF.toByte()
    ) {
        return "image/jpeg"
    }
    if (bytes.size >= 8 &&
        bytes[0] == 0x89.toByte() &&
        bytes[1] == 0x50.toByte() &&
        bytes[2] == 0x4E.toByte() &&
        bytes[3] == 0x47.toByte() &&
        bytes[4] == 0x0D.toByte() &&
        bytes[5] == 0x0A.toByte() &&
        bytes[6] == 0x1A.toByte() &&
        bytes[7] == 0x0A.toByte()
    ) {
        return "image/png"
    }
    if (bytes.size >= 12 &&
        bytes[0] == 0x52.toByte() &&
        bytes[1] == 0x49.toByte() &&
        bytes[2] == 0x46.toByte() &&
        bytes[3] == 0x46.toByte() &&
        bytes[8] == 0x57.toByte() &&
        bytes[9] == 0x45.toByte() &&
        bytes[10] == 0x42.toByte() &&
        bytes[11] == 0x50.toByte()
    ) {
        return "image/webp"
    }
    return null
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
        if (bytes.size <= MAX_CERTIFICATE_BYTES) {
            return bytes
        }
    }
    return null
}
