package com.mouzamappro.feature.surveyor.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.mouzamappro.core.designsystem.component.BengaliNumberFormatter
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.feature.surveyor.domain.PublicSurveyor
import com.mouzamappro.feature.surveyor.domain.SurveyorSortBy
import com.mouzamappro.feature.surveyor.domain.SurveyorValidator

/** Normalizes a phone string (including Bengali digits) into a dialable `tel:` number or `null`. */
fun normalizeDialPhone(raw: String?): String? {
    val normalized = raw
        ?.let(SurveyorValidator::normalizeBengaliDigits)
        ?.trim()
        ?.filter { it.isDigit() || it == '+' }
        .orEmpty()
    val digitCount = normalized.count { it.isDigit() }
    return normalized.takeIf { digitCount >= 6 }
}

/**
 * Normalizes Bangladesh and international WhatsApp numbers (`01XXXXXXXXX` -> `8801XXXXXXXXX`)
 * for `https://wa.me/...` deep links.
 */
fun normalizeBdWhatsAppNumber(raw: String?): String? {
    val digits = raw
        ?.let(SurveyorValidator::normalizeBengaliDigits)
        ?.filter { it.isDigit() }
        .orEmpty()
    if (digits.isEmpty()) return null
    return when {
        digits.length == 11 && digits.startsWith("01") -> "88$digits"
        digits.length == 10 && digits.startsWith("1") -> "880$digits"
        digits.length == 13 && digits.startsWith("8801") -> digits
        digits.startsWith("00") && digits.length >= 12 -> digits.drop(2)
        digits.length >= 10 -> digits
        else -> null
    }
}

/** Builds a safe `https://wa.me/<number>` URL or returns `null` if unavailable. */
fun buildWhatsAppUrl(raw: String?): String? =
    normalizeBdWhatsAppNumber(raw)?.let { "https://wa.me/$it" }

/** Formats a decimal rating in Bengali digits with 1 decimal place (e.g. `৪.৮`). */
fun formatRatingBn(rating: Double): String =
    BengaliNumberFormatter.formatDecimal(
        value = rating.coerceIn(0.0, 5.0),
        maxDecimals = 1,
        minDecimals = 1,
    )

/** Formats experience years in Bengali (e.g. `৮ বছর`). */
fun formatExperienceBn(years: Int): String =
    "${BengaliNumberFormatter.formatInteger(years.coerceAtLeast(0))} বছর"

/** Formats starting fee in BDT with Bengali digits (e.g. `৳১,৫০০` -> `৳১৫০০`). */
fun formatFeeBn(price: Double): String =
    "৳${BengaliNumberFormatter.formatDecimal(value = price.coerceAtLeast(0.0), maxDecimals = 0)}"

/** Extracts the display initial for a surveyor avatar fallback. */
fun surveyorInitial(name: String): String =
    name.trim().firstOrNull()?.uppercase() ?: "স"

/** Localized Bengali label for [SurveyorSortBy]. */
fun SurveyorSortBy.toLabelBn(): String = when (this) {
    SurveyorSortBy.RATING_DESC -> "রেটিং বেশি"
    SurveyorSortBy.EXPERIENCE_DESC -> "অভিজ্ঞতা"
    SurveyorSortBy.NEWEST -> "নতুন"
    SurveyorSortBy.OLDEST -> "পুরোনো"
}

/** Resolves a concise district/upazila location string for a surveyor. */
fun PublicSurveyor.primaryLocationLabel(): String? {
    val resolvedDistrict = district?.takeIf { it.isNotBlank() }
        ?: serviceAreas.firstOrNull()?.district?.takeIf { it.isNotBlank() }
    val resolvedUpazila = upazila?.takeIf { it.isNotBlank() }
        ?: serviceAreas.firstOrNull()?.upazilas?.firstOrNull()?.takeIf { it.isNotBlank() }
    return when {
        resolvedDistrict != null && resolvedUpazila != null -> "$resolvedUpazila, $resolvedDistrict"
        resolvedDistrict != null -> resolvedDistrict
        resolvedUpazila != null -> resolvedUpazila
        else -> null
    }
}

/**
 * Circular surveyor avatar with Coil 3 network image loading, initial letter fallback,
 * and a multi-accent PRO sweep-gradient ring when [isPro] is true.
 */
@Composable
fun SurveyorAvatar(
    name: String,
    imageUrl: String?,
    isPro: Boolean,
    size: Dp,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val context = LocalContext.current

    val initial = remember(name) { surveyorInitial(name) }
    val trimmedUrl = imageUrl?.trim()?.takeIf { it.isNotEmpty() }
    var loadFailed by remember(trimmedUrl) { mutableStateOf(false) }

    val rainbowRing = Brush.sweepGradient(
        listOf(
            colors.primary,
            colors.blueprint,
            colors.plum,
            colors.clay,
            colors.gold,
            colors.primary,
        ),
    )

    val outerModifier = if (isPro) {
        modifier
            .size(size)
            .clip(CircleShape)
            .background(rainbowRing)
            .padding(2.dp)
            .clip(CircleShape)
            .background(colors.card)
            .padding(1.5.dp)
            .clip(CircleShape)
            .background(accentColor.copy(alpha = 0.14f))
    } else {
        modifier
            .size(size)
            .clip(CircleShape)
            .background(accentColor.copy(alpha = 0.14f))
            .border(BorderStroke(1.dp, accentColor.copy(alpha = 0.28f)), CircleShape)
    }

    Box(
        modifier = outerModifier,
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initial,
            style = if (size >= 64.dp) typography.headlineMedium else typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = accentColor,
            maxLines = 1,
        )

        if (trimmedUrl != null && !loadFailed) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(trimmedUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = name.takeIf { it.isNotBlank() } ?: "সার্ভেয়ার ছবি",
                contentScale = ContentScale.Crop,
                onError = { loadFailed = true },
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape),
            )
        }
    }
}
