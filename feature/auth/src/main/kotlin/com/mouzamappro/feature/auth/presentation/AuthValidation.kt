package com.mouzamappro.feature.auth.presentation

import com.mouzamappro.core.common.AppError
import com.mouzamappro.core.designsystem.component.BengaliNumberFormatter

internal object AuthValidation {

    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val OTP_REGEX = Regex("^\\d{6}$")

    fun validateName(name: String): String? {
        val trimmed = name.trim()
        return when {
            trimmed.isEmpty() -> "অনুগ্রহ করে আপনার পূর্ণ নাম লিখুন।"
            trimmed.length < 2 -> "নাম কমপক্ষে ২ অক্ষরের হতে হবে।"
            trimmed.length > 100 -> "নাম সর্বোচ্চ ১০০ অক্ষরের মধ্যে হতে হবে।"
            else -> null
        }
    }

    fun validateEmail(email: String): String? {
        val trimmed = email.trim()
        return when {
            trimmed.isEmpty() -> "অনুগ্রহ করে ইমেইল ঠিকানা লিখুন।"
            !EMAIL_REGEX.matches(trimmed) -> "সঠিক ইমেইল ঠিকানা লিখুন।"
            else -> null
        }
    }

    fun validateLoginPassword(password: String): String? = when {
        password.isEmpty() -> "অনুগ্রহ করে পাসওয়ার্ড লিখুন।"
        else -> null
    }

    fun validateNewPassword(password: String): String? = when {
        password.isEmpty() -> "অনুগ্রহ করে নতুন পাসওয়ার্ড লিখুন।"
        password.length < 8 -> "পাসওয়ার্ড কমপক্ষে ৮ অক্ষরের হতে হবে।"
        password.length > 72 -> "পাসওয়ার্ড সর্বোচ্চ ৭২ অক্ষরের মধ্যে হতে হবে।"
        else -> null
    }

    fun validateConfirmPassword(password: String, confirmPassword: String): String? = when {
        confirmPassword.isEmpty() -> "পাসওয়ার্ডটি পুনরায় লিখুন।"
        password != confirmPassword -> "দুটি পাসওয়ার্ড মিলছে না।"
        else -> null
    }

    fun normalizeOtp(rawOtp: String): String =
        BengaliNumberFormatter.bengaliToAsciiDigits(rawOtp.trim())

    fun validateOtp(rawOtp: String): String? {
        val normalized = normalizeOtp(rawOtp)
        return when {
            normalized.isEmpty() -> "অনুগ্রহ করে ৬ সংখ্যার ওটিপি কোড লিখুন।"
            !OTP_REGEX.matches(normalized) -> "সম্পূর্ণ ৬ সংখ্যার ওটিপি কোড লিখুন।"
            else -> null
        }
    }

    fun extractFieldError(error: AppError, vararg keys: String): String? {
        if (error !is AppError.ValidationError) return null
        for (key in keys) {
            val matched = error.fieldErrors[key]
                ?: error.fieldErrors.entries.firstOrNull { it.key.equals(key, ignoreCase = true) }?.value
            if (!matched.isNullOrBlank()) {
                return matched
            }
        }
        return null
    }
}
