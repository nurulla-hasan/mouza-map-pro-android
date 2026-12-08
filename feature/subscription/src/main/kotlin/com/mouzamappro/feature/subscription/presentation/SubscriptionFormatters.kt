package com.mouzamappro.feature.subscription.presentation

import com.mouzamappro.core.designsystem.component.BengaliNumberFormatter
import com.mouzamappro.feature.subscription.domain.BillingCycle
import com.mouzamappro.feature.subscription.domain.PaymentMethod
import com.mouzamappro.feature.subscription.domain.SubscriptionPlan
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeParseException

private val BENGALI_MONTHS = listOf(
    "জানুয়ারি",
    "ফেব্রুয়ারি",
    "মার্চ",
    "এপ্রিল",
    "মে",
    "জুন",
    "জুলাই",
    "আগস্ট",
    "সেপ্টেম্বর",
    "অক্টোবর",
    "নভেম্বর",
    "ডিসেম্বর",
)

private val DHAKA_ZONE: ZoneId = ZoneId.of("Asia/Dhaka")

internal fun formatBengaliDate(isoDate: String?): String {
    val raw = isoDate?.trim().orEmpty()
    if (raw.isEmpty()) return "আজীবন"

    val localDate = try {
        Instant.parse(raw).atZone(DHAKA_ZONE).toLocalDate()
    } catch (_: DateTimeParseException) {
        val datePrefix = raw.take(10)
        try {
            LocalDate.parse(datePrefix)
        } catch (_: DateTimeParseException) {
            null
        }
    }

    if (localDate == null) {
        return BengaliNumberFormatter.toBengaliDigits(raw)
    }

    val dayBn = BengaliNumberFormatter.formatInteger(localDate.dayOfMonth)
    val monthBn = BENGALI_MONTHS.getOrElse(localDate.monthValue - 1) { "" }
    val yearBn = BengaliNumberFormatter.formatInteger(localDate.year)
    return "$dayBn $monthBn $yearBn"
}

internal fun formatPaymentMethodBn(method: PaymentMethod?): String = when (method) {
    PaymentMethod.BKASH -> "বিকাশ"
    PaymentMethod.NAGAD -> "নগদ"
    PaymentMethod.ROCKET -> "রকেট"
    PaymentMethod.BANK -> "ব্যাংক"
    PaymentMethod.MANUAL, null -> "ম্যানুয়াল"
}

internal fun formatBillingPeriodBn(plan: SubscriptionPlan): String = when (plan.billingCycle) {
    BillingCycle.MONTHLY -> "/মাস"
    BillingCycle.SIX_MONTHS -> "/৬ মাস"
    BillingCycle.YEARLY -> "/বছর"
    BillingCycle.LIFETIME -> "আজীবন"
    BillingCycle.CUSTOM -> if (plan.durationDays > 0) {
        "/${BengaliNumberFormatter.formatInteger(plan.durationDays)} দিন"
    } else {
        ""
    }
}

internal fun formatDurationLabelBn(durationDays: Int): String =
    if (durationDays > 0) {
        "${BengaliNumberFormatter.formatInteger(durationDays)} দিন মেয়াদের প্যাকেজ"
    } else {
        "আজীবন মেয়াদের প্যাকেজ"
    }

internal fun formatDurationChipBn(durationDays: Int): String =
    if (durationDays > 0) {
        "${BengaliNumberFormatter.formatInteger(durationDays)} দিন"
    } else {
        "আজীবন"
    }

internal fun extractCopyableNumber(raw: String): String {
    val ascii = BengaliNumberFormatter.bengaliToAsciiDigits(raw.trim())
    val firstToken = ascii.split(Regex("\\s+")).firstOrNull().orEmpty()
    val digits = firstToken.filter { it.isDigit() }
    return digits.ifEmpty { ascii }
}
