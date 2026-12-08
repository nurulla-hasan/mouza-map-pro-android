package com.mouzamappro.feature.surveyor.domain

import java.net.URI

/**
 * Pure-Kotlin input validator for surveyor reviews, applications, and profile updates.
 * All user-facing validation errors are strictly in natural Bengali (`bn-BD`).
 */
object SurveyorValidator {

    private const val MIN_REVIEW_COMMENT_LENGTH = 3
    private const val MAX_REVIEW_COMMENT_LENGTH = 2000
    private const val MAX_SERVICE_NAME_LENGTH = 150
    private const val MIN_HEADLINE_APPLY_LENGTH = 3
    private const val MIN_HEADLINE_UPDATE_LENGTH = 2
    private const val MAX_HEADLINE_LENGTH = 200
    private const val MAX_BIO_LENGTH = 2000
    private const val MIN_EXPERIENCE_YEARS = 0
    private const val MAX_EXPERIENCE_YEARS = 80
    private const val MAX_PUBLIC_ID_LENGTH = 300

    /** Converts Bengali digits (`০-৯`) to ASCII digits (`0-9`) before numeric parsing. */
    fun normalizeBengaliDigits(input: String): String = buildString(input.length) {
        for (ch in input) {
            if (ch in '\u09E6'..'\u09EF') {
                append(('0'.code + (ch.code - '\u09E6'.code)).toChar())
            } else {
                append(ch)
            }
        }
    }

    /** Parses an integer after normalizing Bengali digits (`০-৯` -> `0-9`). */
    fun parseInt(raw: String): Int? =
        normalizeBengaliDigits(raw).trim().toIntOrNull()

    /** Parses a decimal number after normalizing Bengali digits (`০-৯` -> `0-9`). */
    fun parseDouble(raw: String): Double? =
        normalizeBengaliDigits(raw).trim().toDoubleOrNull()

    /** Validates a customer review submission and returns field-keyed Bengali error messages. */
    fun validateReview(input: ReviewSubmissionInput): Map<String, String> {
        val errors = linkedMapOf<String, String>()
        if (input.surveyorProfileId.isBlank()) {
            errors["surveyorProfileId"] = "সার্ভেয়ার নির্বাচন করুন"
        }
        if (input.rating !in 1..5) {
            errors["rating"] = "১ থেকে ৫ এর মধ্যে রেটিং দিন"
        }
        val trimmedComment = input.comment.trim()
        when {
            trimmedComment.length < MIN_REVIEW_COMMENT_LENGTH ->
                errors["comment"] = "মন্তব্য কমপক্ষে ৩ অক্ষরের হতে হবে"
            trimmedComment.length > MAX_REVIEW_COMMENT_LENGTH ->
                errors["comment"] = "মন্তব্য সর্বোচ্চ ২০০০ অক্ষরের মধ্যে লিখুন"
        }
        val trimmedServiceName = input.serviceName?.trim()
        if (!trimmedServiceName.isNullOrEmpty() && trimmedServiceName.length > MAX_SERVICE_NAME_LENGTH) {
            errors["serviceName"] = "সেবার নাম সর্বোচ্চ ১৫০ অক্ষরের মধ্যে লিখুন"
        }
        return errors
    }

    /**
     * Validates surveyor application (`isUpdate = false`) or profile update (`isUpdate = true`) input,
     * returning field-keyed Bengali error messages.
     */
    fun validateProfileInput(
        input: SurveyorProfileInput,
        isUpdate: Boolean = false,
    ): Map<String, String> {
        val errors = linkedMapOf<String, String>()
        val minHeadlineLength = if (isUpdate) MIN_HEADLINE_UPDATE_LENGTH else MIN_HEADLINE_APPLY_LENGTH
        val trimmedHeadline = input.headline.trim()
        when {
            trimmedHeadline.length < minHeadlineLength ->
                errors["headline"] = if (isUpdate) {
                    "পেশাগত শিরোনাম লিখুন (কমপক্ষে ২ অক্ষর)"
                } else {
                    "পেশাগত শিরোনাম লিখুন (কমপক্ষে ৩ অক্ষর)"
                }
            trimmedHeadline.length > MAX_HEADLINE_LENGTH ->
                errors["headline"] = "পেশাগত শিরোনাম সর্বোচ্চ ২০০ অক্ষরের মধ্যে লিখুন"
        }

        val trimmedBio = input.bio?.trim()
        if (!trimmedBio.isNullOrEmpty() && trimmedBio.length > MAX_BIO_LENGTH) {
            errors["bio"] = "পরিচিতি সর্বোচ্চ ২০০০ অক্ষরের মধ্যে লিখুন"
        }

        if (input.experienceYears !in MIN_EXPERIENCE_YEARS..MAX_EXPERIENCE_YEARS) {
            errors["experienceYears"] = "অভিজ্ঞতা ০ থেকে ৮০ বছরের মধ্যে হতে হবে"
        }

        val trimmedCertificateUrl = input.certificateUrl?.trim().orEmpty()
        if (trimmedCertificateUrl.isNotEmpty() && !isValidHttpUrl(trimmedCertificateUrl)) {
            errors["certificateUrl"] = "সঠিক সার্টিফিকেট লিংক দিন (http বা https)"
        }

        val hasValidAreas = input.serviceAreas.all { it.district.isNotBlank() }
        if (!isUpdate && (input.serviceAreas.isEmpty() || !hasValidAreas)) {
            errors["serviceAreas"] = "কমপক্ষে একটি সেবার জেলা নির্বাচন করুন"
        } else if (isUpdate && !hasValidAreas) {
            errors["serviceAreas"] = "কমপক্ষে একটি সেবার জেলা নির্বাচন করুন"
        }

        val hasValidServices = input.services.isNotEmpty() && input.services.all {
            it.serviceId.isNotBlank() && it.startingPrice.isFinite() && it.startingPrice >= 0.0
        }
        if (!hasValidServices) {
            errors["services"] = "কমপক্ষে একটি সেবা ও সঠিক ফি নির্ধারণ করুন"
        }

        return errors
    }

    /** Validates a certificate `publicId` before deletion; returns Bengali error or `null` if valid. */
    fun validateCertificatePublicId(publicId: String): String? {
        val trimmed = publicId.trim()
        return when {
            trimmed.isEmpty() || trimmed.length > MAX_PUBLIC_ID_LENGTH || trimmed.contains("..") ->
                "সঠিক সার্টিফিকেট আইডি প্রদান করুন"
            else -> null
        }
    }

    private fun isValidHttpUrl(rawUrl: String): Boolean {
        if (rawUrl.any { it.isWhitespace() }) return false
        return try {
            val uri = URI(rawUrl)
            val scheme = uri.scheme?.lowercase()
            (scheme == "http" || scheme == "https") && !uri.host.isNullOrBlank()
        } catch (_: Exception) {
            false
        }
    }
}
