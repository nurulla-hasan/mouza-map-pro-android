package com.mouzamappro.app.navigation

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri

private val ALLOWED_HTTP_SCHEMES = setOf("http", "https")
private val ALLOWED_EXTERNAL_SCHEMES = setOf("http", "https", "whatsapp")

internal fun String?.toSafeHttpUrlOrNull(): String? {
    val trimmed = this?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val uri = trimmed.toUri()
    val scheme = uri.scheme?.lowercase() ?: return null
    if (scheme !in ALLOWED_HTTP_SCHEMES) return null
    if (uri.host.isNullOrBlank()) return null
    return trimmed
}

internal fun openDownloadUrl(
    context: Context,
    rawUrl: String,
    onError: () -> Unit,
) {
    openExternalHttpUrl(context = context, rawUrl = rawUrl, onError = onError)
}

internal fun openExternalHttpUrl(
    context: Context,
    rawUrl: String,
    onError: () -> Unit,
) {
    val safeUrl = rawUrl.toSafeHttpUrlOrNull()
    if (safeUrl == null) {
        onError()
        return
    }
    val intent = Intent(Intent.ACTION_VIEW, safeUrl.toUri()).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    startActivitySafely(context = context, intent = intent, onError = onError)
}

internal fun openDialer(
    context: Context,
    phone: String,
    onError: () -> Unit,
) {
    val trimmed = phone.trim()
    if (trimmed.isEmpty()) {
        onError()
        return
    }
    val intent = Intent(Intent.ACTION_DIAL, "tel:$trimmed".toUri()).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    startActivitySafely(context = context, intent = intent, onError = onError)
}

internal fun openExternalUrl(
    context: Context,
    rawUrl: String,
    onError: () -> Unit,
) {
    val trimmed = rawUrl.trim()
    if (trimmed.isEmpty()) {
        onError()
        return
    }
    val uri = trimmed.toUri()
    val scheme = uri.scheme?.lowercase()
    if (scheme !in ALLOWED_EXTERNAL_SCHEMES || uri.schemeSpecificPart.isNullOrBlank()) {
        onError()
        return
    }
    val intent = Intent(Intent.ACTION_VIEW, uri).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    startActivitySafely(context = context, intent = intent, onError = onError)
}

private fun startActivitySafely(
    context: Context,
    intent: Intent,
    onError: () -> Unit,
) {
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        onError()
    } catch (_: SecurityException) {
        onError()
    }
}
