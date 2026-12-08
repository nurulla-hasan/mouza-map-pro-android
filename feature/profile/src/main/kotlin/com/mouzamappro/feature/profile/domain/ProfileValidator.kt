package com.mouzamappro.feature.profile.domain

import java.net.URI

/**
 * Result of normalizing and validating a single profile input field.
 */
data class ProfileFieldValidation(
    val normalizedValue: String,
    val errorMessage: String?,
) {
    val isValid: Boolean get() = errorMessage == null
}

/**
 * Result of validating an [UpdateProfileInput] payload with normalized field values.
 */
data class UpdateProfileValidationResult(
    val normalizedInput: UpdateProfileInput,
    val fieldErrors: Map<String, String>,
) {
    val isValid: Boolean get() = fieldErrors.isEmpty()
}

/**
 * Result of validating a [ChangePasswordInput] payload.
 */
data class ChangePasswordValidationResult(
    val fieldErrors: Map<String, String>,
) {
    val isValid: Boolean get() = fieldErrors.isEmpty()
}

/**
 * Pure-Kotlin profile and password validator with Bengali digit normalization (`০-৯` → `0-9`)
 * and natural `bn-BD` validation messages matching `new/backend` rules.
 */
object ProfileValidator {

    private const val MIN_NAME_LENGTH = 2
    private const val MAX_NAME_LENGTH = 100
    private const val MAX_LOCATION_LENGTH = 100
    private const val MIN_PASSWORD_LENGTH = 8
    private const val MAX_PASSWORD_LENGTH = 72

    private val BD_PHONE_REGEX = Regex("""^(?:\+?88)?01[3-9]\d{8}$""")
    private val WHITESPACE_OR_HYPHEN_REGEX = Regex("""[\s-]+""")

    private const val ERROR_NAME_TOO_SHORT = "নাম লিখুন (কমপক্ষে ২ অক্ষর)"
    private const val ERROR_NAME_TOO_LONG = "নাম সর্বোচ্চ ১০০ অক্ষরের হতে পারে"
    private const val ERROR_INVALID_BD_PHONE =
        "সঠিক বাংলাদেশি মোবাইল নম্বর লিখুন (যেমন: 017XXXXXXXX)"
    private const val ERROR_INVALID_IMAGE_URL = "সঠিক ছবির লিংক লিখুন"
    private const val ERROR_PASSWORD_TOO_SHORT = "নতুন পাসওয়ার্ড কমপক্ষে ৮ অক্ষরের হতে হবে"
    private const val ERROR_PASSWORD_TOO_LONG = "সর্বোচ্চ ৭২ অক্ষরের হতে হবে"
    private const val ERROR_PASSWORD_SAME_AS_OLD =
        "নতুন পাসওয়ার্ড বর্তমান পাসওয়ার্ডের মতো হতে পারবে না"
    private const val ERROR_PASSWORD_MISMATCH = "পাসওয়ার্ড দুটি মিলছে না"

    fun normalizeBengaliDigits(raw: String): String = buildString(raw.length) {
        for (ch in raw) {
            if (ch in '০'..'৯') {
                append(('0'.code + (ch.code - '০'.code)).toChar())
            } else {
                append(ch)
            }
        }
    }

    fun validateName(raw: String): String? {
        val trimmed = raw.trim()
        return when {
            trimmed.length < MIN_NAME_LENGTH -> ERROR_NAME_TOO_SHORT
            trimmed.length > MAX_NAME_LENGTH -> ERROR_NAME_TOO_LONG
            else -> null
        }
    }

    fun normalizeAndValidateBdPhone(raw: String): ProfileFieldValidation {
        val stripped = normalizeBengaliDigits(raw).replace(WHITESPACE_OR_HYPHEN_REGEX, "")
        if (stripped.isEmpty()) {
            return ProfileFieldValidation(normalizedValue = "", errorMessage = null)
        }
        val error = if (BD_PHONE_REGEX.matches(stripped)) null else ERROR_INVALID_BD_PHONE
        return ProfileFieldValidation(normalizedValue = stripped, errorMessage = error)
    }

    fun validateLocationField(
        raw: String,
        fieldLabelBn: String = "অবস্থান",
    ): String? {
        val trimmed = raw.trim()
        return if (trimmed.length > MAX_LOCATION_LENGTH) {
            "$fieldLabelBn সর্বোচ্চ ১০০ অক্ষরের হতে পারে"
        } else {
            null
        }
    }

    fun validateImageUrl(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) {
            return null
        }
        val uri = runCatching { URI(trimmed) }.getOrNull() ?: return ERROR_INVALID_IMAGE_URL
        val scheme = uri.scheme?.lowercase()
        val host = uri.host
        return if ((scheme == "http" || scheme == "https") && !host.isNullOrBlank()) {
            null
        } else {
            ERROR_INVALID_IMAGE_URL
        }
    }

    fun validateUpdateProfile(input: UpdateProfileInput): UpdateProfileValidationResult {
        val fieldErrors = linkedMapOf<String, String>()

        val normalizedName = input.name?.let { raw ->
            val trimmed = raw.trim()
            validateName(trimmed)?.let { fieldErrors["name"] = it }
            trimmed
        }

        val normalizedPhone = input.phone?.let { raw ->
            val result = normalizeAndValidateBdPhone(raw)
            result.errorMessage?.let { fieldErrors["phone"] = it }
            result.normalizedValue
        }

        val normalizedWhatsapp = input.whatsappNumber?.let { raw ->
            val result = normalizeAndValidateBdPhone(raw)
            result.errorMessage?.let { fieldErrors["whatsappNumber"] = it }
            result.normalizedValue
        }

        val normalizedDistrict = input.district?.let { raw ->
            val trimmed = raw.trim()
            validateLocationField(trimmed, "জেলা")?.let { fieldErrors["district"] = it }
            trimmed
        }

        val normalizedUpazila = input.upazila?.let { raw ->
            val trimmed = raw.trim()
            validateLocationField(trimmed, "উপজেলা")?.let { fieldErrors["upazila"] = it }
            trimmed
        }

        val normalizedImageUrl = input.imageUrl?.let { raw ->
            val trimmed = raw.trim()
            validateImageUrl(trimmed)?.let { fieldErrors["imageUrl"] = it }
            trimmed
        }

        return UpdateProfileValidationResult(
            normalizedInput = UpdateProfileInput(
                name = normalizedName,
                phone = normalizedPhone,
                whatsappNumber = normalizedWhatsapp,
                district = normalizedDistrict,
                upazila = normalizedUpazila,
                imageUrl = normalizedImageUrl,
            ),
            fieldErrors = fieldErrors,
        )
    }

    fun validateChangePassword(input: ChangePasswordInput): ChangePasswordValidationResult {
        val fieldErrors = linkedMapOf<String, String>()

        val passwordLengthError = when {
            input.newPassword.length < MIN_PASSWORD_LENGTH -> ERROR_PASSWORD_TOO_SHORT
            input.newPassword.length > MAX_PASSWORD_LENGTH -> ERROR_PASSWORD_TOO_LONG
            else -> null
        }

        if (passwordLengthError != null) {
            fieldErrors["newPassword"] = passwordLengthError
        } else if (!input.oldPassword.isNullOrEmpty() && input.oldPassword == input.newPassword) {
            fieldErrors["newPassword"] = ERROR_PASSWORD_SAME_AS_OLD
        }

        if (input.confirmPassword != input.newPassword) {
            fieldErrors["confirmPassword"] = ERROR_PASSWORD_MISMATCH
        }

        return ChangePasswordValidationResult(fieldErrors = fieldErrors)
    }
}
