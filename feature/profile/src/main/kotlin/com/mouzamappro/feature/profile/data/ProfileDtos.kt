package com.mouzamappro.feature.profile.data

import com.mouzamappro.feature.profile.domain.UserProfile
import kotlinx.serialization.Serializable

@Serializable
data class UserProfileDto(
    val id: String,
    val name: String,
    val email: String,
    val role: String = "USER",
    val status: String? = null,
    val phone: String? = null,
    val whatsappNumber: String? = null,
    val district: String? = null,
    val upazila: String? = null,
    val imageUrl: String? = null,
    val isSubscribed: Boolean = false,
    val emailVerified: Boolean? = null,
    val createdAt: String? = null,
) {
    fun toDomain(fallbackEmailVerified: Boolean = true): UserProfile = UserProfile(
        id = id,
        name = name,
        email = email,
        role = role,
        status = status,
        phone = phone,
        whatsappNumber = whatsappNumber,
        district = district,
        upazila = upazila,
        imageUrl = imageUrl,
        isSubscribed = isSubscribed,
        emailVerified = emailVerified ?: fallbackEmailVerified,
        createdAt = createdAt,
    )
}

@Serializable
data class UserProfileResponseDto(
    val user: UserProfileDto,
)

@Serializable
data class UpdateMeRequestDto(
    val name: String? = null,
    val phone: String? = null,
    val whatsappNumber: String? = null,
    val district: String? = null,
    val upazila: String? = null,
    val imageUrl: String? = null,
)

@Serializable
data class ChangePasswordRequestDto(
    val oldPassword: String? = null,
    val newPassword: String,
    val confirmPassword: String,
)
