package com.mouzamappro.core.common

/**
 * Typed domain and infrastructure error hierarchy mapped from backend responses and transport failures.
 */
sealed interface AppError {
    data class SessionRevoked(val serverMessage: String? = null) : AppError
    data class SubscriptionInactive(val serverMessage: String? = null) : AppError
    data class RateLimitExceeded(val serverMessage: String? = null) : AppError
    data class ValidationError(
        val fieldErrors: Map<String, String> = emptyMap(),
        val serverMessage: String? = null,
    ) : AppError

    data class Unauthorized(val serverMessage: String? = null) : AppError
    data class Forbidden(val serverMessage: String? = null) : AppError
    data class NotFound(val serverMessage: String? = null) : AppError
    data class Conflict(val serverMessage: String? = null) : AppError
    data class NetworkError(val causeMessage: String? = null) : AppError
    data class Timeout(val causeMessage: String? = null) : AppError
    data class ServerError(
        val statusCode: Int = 500,
        val serverMessage: String? = null,
    ) : AppError

    data class Unknown(val serverMessage: String? = null) : AppError

    companion object {
        /**
         * Maps backend error code + HTTP status into a deterministic [AppError].
         * Explicit backend codes take precedence over generic HTTP status fallbacks.
         */
        fun fromBackendResponse(
            statusCode: Int,
            errorCode: String?,
            message: String? = null,
            fieldErrors: Map<String, String> = emptyMap(),
        ): AppError {
            val normalizedCode = errorCode?.trim()?.uppercase()
            return when (normalizedCode) {
                "SESSION_REVOKED" -> SessionRevoked(message)
                "SUBSCRIPTION_INACTIVE" -> SubscriptionInactive(message)
                "RATE_LIMIT_EXCEEDED" -> RateLimitExceeded(message)
                "VALIDATION_ERROR",
                "INVALID_JSON",
                "INVALID_DATA_TYPE",
                -> ValidationError(fieldErrors = fieldErrors, serverMessage = message)

                "UNAUTHORIZED" -> Unauthorized(message)
                "FORBIDDEN",
                "RESOURCE_FORBIDDEN",
                -> Forbidden(message)

                "NOT_FOUND" -> NotFound(message)
                "CONFLICT",
                "DUPLICATE_ENTRY",
                -> Conflict(message)

                "NETWORK_ERROR" -> NetworkError(message)
                "TIMEOUT" -> Timeout(message)
                "INTERNAL_SERVER_ERROR",
                "SERVER_ERROR",
                -> ServerError(statusCode = statusCode, serverMessage = message)

                else -> mapFromStatusCode(statusCode, message, fieldErrors)
            }
        }

        private fun mapFromStatusCode(
            statusCode: Int,
            message: String?,
            fieldErrors: Map<String, String>,
        ): AppError = when (statusCode) {
            401 -> Unauthorized(message)
            403 -> Forbidden(message)
            404 -> NotFound(message)
            408, 504 -> Timeout(message)
            409 -> Conflict(message)
            422 -> ValidationError(fieldErrors = fieldErrors, serverMessage = message)
            400 -> if (fieldErrors.isNotEmpty()) {
                ValidationError(fieldErrors = fieldErrors, serverMessage = message)
            } else {
                Unknown(message)
            }

            429 -> RateLimitExceeded(message)
            in 500..599 -> ServerError(statusCode = statusCode, serverMessage = message)
            else -> Unknown(message)
        }
    }
}

/**
 * Returns the standardized Bengali user-facing error message from `docs/API_AND_OFFLINE_CONTRACT.md`.
 */
fun AppError.toBengaliMessage(): String = when (this) {
    is AppError.SessionRevoked ->
        "অন্য ডিভাইসে লগইন হওয়ায় বা নিরাপত্তার কারণে আপনার সেশন বন্ধ হয়েছে। অনুগ্রহ করে আবার লগইন করুন।"

    is AppError.SubscriptionInactive ->
        "এই ফিচারটি ব্যবহার করতে সক্রিয় PRO সাবস্ক্রিপশন প্রয়োজন।"

    is AppError.RateLimitExceeded ->
        "অনেকবার চেষ্টা করা হয়েছে। অনুগ্রহ করে কিছুক্ষণ পর আবার চেষ্টা করুন।"

    is AppError.ValidationError ->
        "প্রদত্ত তথ্যগুলো যাচাই করুন।"

    is AppError.Unauthorized ->
        "লগইন তথ্য সঠিক নয় অথবা সেশনের মেয়াদ শেষ হয়েছে। অনুগ্রহ করে আবার লগইন করুন।"

    is AppError.Forbidden ->
        "এই কাজটি করার অনুমতি আপনার নেই।"

    is AppError.NotFound ->
        "কাঙ্ক্ষিত তথ্যটি খুঁজে পাওয়া যায়নি।"

    is AppError.Conflict ->
        "এই তথ্যটি ইতিমধ্যে ব্যবহৃত হয়েছে।"

    is AppError.NetworkError ->
        "ইন্টারনেট সংযোগ নেই। অফলাইন মোডে কাজ সংরক্ষণ করা হয়েছে।"

    is AppError.Timeout ->
        "সার্ভার থেকে সাড়া পেতে সময় বেশি লাগছে। ইন্টারনেট সংযোগ যাচাই করে আবার চেষ্টা করুন।"

    is AppError.ServerError ->
        "সার্ভারে সাময়িক ত্রুটি হয়েছে। অনুগ্রহ করে কিছুক্ষণ পর আবার চেষ্টা করুন।"

    is AppError.Unknown ->
        "অপ্রত্যাশিত ত্রুটি ঘটেছে। অনুগ্রহ করে আবার চেষ্টা করুন।"
}
