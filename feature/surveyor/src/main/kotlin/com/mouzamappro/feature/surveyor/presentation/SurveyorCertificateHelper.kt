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
private const val HEADER_SNIFF_BYTES = 16
private const val STREAM_BUFFER_BYTES = 8 * 1024

private val ALLOWED_IMAGE_MIME_TYPES = setOf(
    "image/jpeg",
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

private data class CertificateFileMetadata(
    val displayName: String?,
    val sizeBytes: Long?,
)

private sealed interface StreamReadResult {
    data class Success(val bytes: ByteArray) : StreamReadResult
    data object TooLarge : StreamReadResult
    data object EmptyOrUnreadable : StreamReadResult
}

/**
 * Validates, streams (bounded to 5 MB), and downscales/compresses a picked surveyor certificate
 * (image or PDF) on [Dispatchers.IO] without loading unbounded files into memory.
 */
suspend fun prepareCertificateFile(
    context: Context,
    uri: Uri,
): CertificatePrepResult = withContext(Dispatchers.IO) {
    try {
        val metadata = resolveFileMetadata(context, uri)
        val headerBytes = readStreamHeader(context, uri)
        if (headerBytes == null || headerBytes.isEmpty()) {
            return@withContext CertificatePrepResult.Error(
                "সার্টিফিকেট ফাইল পড়া যায়নি। অনুগ্রহ করে আবার চেষ্টা করুন।",
            )
        }

        val sniffedMime = sniffCertificateMimeType(headerBytes)
        val displayName = metadata.displayName

        if (sniffedMime == "application/pdf") {
            if (metadata.sizeBytes != null && metadata.sizeBytes > MAX_CERTIFICATE_BYTES) {
                return@withContext CertificatePrepResult.Error(
                    "সার্টিফিকেট PDF ফাইলের আকার সর্বোচ্চ ৫ মেগাবাইট হতে পারবে।",
                )
            }
            return@withContext when (val readResult = readStreamWithCap(context, uri, MAX_CERTIFICATE_BYTES)) {
                StreamReadResult.TooLarge -> CertificatePrepResult.Error(
                    "সার্টিফিকেট PDF ফাইলের আকার সর্বোচ্চ ৫ মেগাবাইট হতে পারবে।",
                )
                StreamReadResult.EmptyOrUnreadable -> CertificatePrepResult.Error(
                    "সার্টিফিকেট ফাইল পড়া যায়নি। অনুগ্রহ করে আবার চেষ্টা করুন।",
                )
                is StreamReadResult.Success -> {
                    if (!isPdfHeader(readResult.bytes)) {
                        CertificatePrepResult.Error("বৈধ PDF ফাইল নির্বাচন করুন।")
                    } else {
                        CertificatePrepResult.Success(
                            PreparedCertificateFile(
                                bytes = readResult.bytes,
                                mimeType = "application/pdf",
                                fileName = ensureFileExtension(displayName, "certificate.pdf", ".pdf"),
                            ),
                        )
                    }
                }
            }
        }

        val boundsOptions = decodeImageBoundsFromStream(context, uri)
            ?: return@withContext CertificatePrepResult.Error(
                "সার্টিফিকেট ফাইল পড়া যায়নি। অনুগ্রহ করে আবার চেষ্টা করুন।",
            )

        if (boundsOptions.outWidth <= 0 || boundsOptions.outHeight <= 0) {
            return@withContext if (sniffedMime == null) {
                CertificatePrepResult.Error(
                    "শুধুমাত্র PDF অথবা ছবি (JPG, PNG, WebP) ফাইল গ্রহণযোগ্য।",
                )
            } else {
                CertificatePrepResult.Error(
                    "সার্টিফিকেট ছবি প্রক্রিয়াকরণ করা যায়নি। অনুগ্রহ করে অন্য একটি ফাইল নির্বাচন করুন।",
                )
            }
        }

        val decodedMime = boundsOptions.outMimeType
            ?.trim()
            ?.lowercase()
            ?.let { if (it == "image/jpg") "image/jpeg" else it }
        val validatedImageMime = sniffedMime?.takeIf { it in ALLOWED_IMAGE_MIME_TYPES }
            ?: decodedMime?.takeIf { it in ALLOWED_IMAGE_MIME_TYPES }

        if (validatedImageMime != null &&
            (metadata.sizeBytes == null || metadata.sizeBytes <= MAX_CERTIFICATE_BYTES)
        ) {
            when (val readResult = readStreamWithCap(context, uri, MAX_CERTIFICATE_BYTES)) {
                is StreamReadResult.Success -> {
                    val (defaultName, ext) = when (validatedImageMime) {
                        "image/png" -> "certificate.png" to ".png"
                        "image/webp" -> "certificate.webp" to ".webp"
                        else -> "certificate.jpg" to ".jpg"
                    }
                    return@withContext CertificatePrepResult.Success(
                        PreparedCertificateFile(
                            bytes = readResult.bytes,
                            mimeType = validatedImageMime,
                            fileName = ensureFileExtension(displayName, defaultName, ext),
                        ),
                    )
                }
                StreamReadResult.EmptyOrUnreadable -> {
                    return@withContext CertificatePrepResult.Error(
                        "সার্টিফিকেট ফাইল পড়া যায়নি। অনুগ্রহ করে আবার চেষ্টা করুন।",
                    )
                }
                StreamReadResult.TooLarge -> {
                    // Fall through to stream-based downscaling + JPEG compression.
                }
            }
        }

        val decodeOptions = BitmapFactory.Options().apply {
            inSampleSize = calculateInSampleSize(
                width = boundsOptions.outWidth,
                height = boundsOptions.outHeight,
                maxDimension = MAX_CERTIFICATE_IMAGE_DIMENSION,
            )
        }
        val bitmap = context.contentResolver.openInputStream(uri)?.use { input ->
            BitmapFactory.decodeStream(input, null, decodeOptions)
        } ?: return@withContext CertificatePrepResult.Error(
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
    } catch (_: Exception) {
        CertificatePrepResult.Error(
            "সার্টিফিকেট ফাইল প্রক্রিয়াকরণ করা যায়নি। অনুগ্রহ করে অন্য একটি ফাইল নির্বাচন করুন।",
        )
    }
}

private fun resolveFileMetadata(context: Context, uri: Uri): CertificateFileMetadata {
    return try {
        context.contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
            null,
            null,
            null,
        )?.use { cursor ->
            if (!cursor.moveToFirst()) {
                return@use CertificateFileMetadata(displayName = null, sizeBytes = null)
            }
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val displayName = if (nameIndex >= 0) {
                cursor.getString(nameIndex)?.trim()?.takeIf { it.isNotEmpty() }
            } else {
                null
            }
            val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
            val sizeBytes = if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) {
                cursor.getLong(sizeIndex).takeIf { it >= 0L }
            } else {
                null
            }
            CertificateFileMetadata(displayName = displayName, sizeBytes = sizeBytes)
        } ?: CertificateFileMetadata(displayName = null, sizeBytes = null)
    } catch (_: Exception) {
        CertificateFileMetadata(displayName = null, sizeBytes = null)
    }
}

private fun readStreamHeader(context: Context, uri: Uri): ByteArray? {
    val stream = context.contentResolver.openInputStream(uri) ?: return null
    return stream.use { input ->
        val buffer = ByteArray(HEADER_SNIFF_BYTES)
        var offset = 0
        while (offset < buffer.size) {
            val read = input.read(buffer, offset, buffer.size - offset)
            if (read == -1) break
            offset += read
        }
        buffer.copyOf(offset)
    }
}

private fun readStreamWithCap(
    context: Context,
    uri: Uri,
    maxBytes: Int,
): StreamReadResult {
    val stream = context.contentResolver.openInputStream(uri) ?: return StreamReadResult.EmptyOrUnreadable
    return stream.use { input ->
        val out = ByteArrayOutputStream()
        val buffer = ByteArray(STREAM_BUFFER_BYTES)
        var totalBytes = 0
        while (true) {
            val read = input.read(buffer)
            if (read == -1) break
            totalBytes += read
            if (totalBytes > maxBytes) {
                return@use StreamReadResult.TooLarge
            }
            out.write(buffer, 0, read)
        }
        val bytes = out.toByteArray()
        if (bytes.isEmpty()) {
            StreamReadResult.EmptyOrUnreadable
        } else {
            StreamReadResult.Success(bytes)
        }
    }
}

private fun decodeImageBoundsFromStream(
    context: Context,
    uri: Uri,
): BitmapFactory.Options? {
    val options = BitmapFactory.Options().apply {
        inJustDecodeBounds = true
    }
    val opened = context.contentResolver.openInputStream(uri)?.use { input ->
        BitmapFactory.decodeStream(input, null, options)
        true
    } ?: false
    return if (opened) options else null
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
