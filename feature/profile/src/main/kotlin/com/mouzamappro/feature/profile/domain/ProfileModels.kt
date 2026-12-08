package com.mouzamappro.feature.profile.domain

/**
 * Authenticated user profile domain model.
 */
data class UserProfile(
    val id: String,
    val name: String,
    val email: String,
    val role: String,
    val status: String? = null,
    val phone: String? = null,
    val whatsappNumber: String? = null,
    val district: String? = null,
    val upazila: String? = null,
    val imageUrl: String? = null,
    val isSubscribed: Boolean = false,
    val emailVerified: Boolean = true,
    val createdAt: String? = null,
)

/**
 * Partial profile update payload; `null` omits the field, while `""` clears optional fields.
 */
data class UpdateProfileInput(
    val name: String? = null,
    val phone: String? = null,
    val whatsappNumber: String? = null,
    val district: String? = null,
    val upazila: String? = null,
    val imageUrl: String? = null,
)

/**
 * Password change payload; [oldPassword] may be `null` or blank for Google-only accounts.
 */
data class ChangePasswordInput(
    val oldPassword: String? = null,
    val newPassword: String,
    val confirmPassword: String,
)
