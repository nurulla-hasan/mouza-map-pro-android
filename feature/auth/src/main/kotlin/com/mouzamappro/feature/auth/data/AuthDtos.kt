package com.mouzamappro.feature.auth.data

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequestDto(
    val email: String,
    val password: String,
    val deviceId: String? = null,
    val deviceName: String? = null,
    val deviceModel: String? = null,
)

@Serializable
data class RegisterRequestDto(
    val name: String,
    val email: String,
    val password: String,
)

@Serializable
data class VerifyEmailRequestDto(
    val email: String,
    val otp: String,
)

@Serializable
data class EmailOnlyRequestDto(
    val email: String,
)

@Serializable
data class VerifyResetOtpRequestDto(
    val email: String,
    val otp: String,
)

@Serializable
data class ResetPasswordRequestDto(
    val email: String,
    val otp: String,
    val password: String,
    val confirmPassword: String,
)

@Serializable
data class GoogleMobileExchangeRequestDto(
    val code: String,
    val codeVerifier: String,
)

@Serializable
data class LogoutRequestDto(
    val refreshToken: String? = null,
)

@Serializable
data class AuthUserDto(
    val id: String,
    val name: String,
    val email: String,
    val role: String = "USER",
    val status: String = "ACTIVE",
    val isSubscribed: Boolean = false,
    val subscriptionEndDate: String? = null,
    val phone: String? = null,
    val whatsappNumber: String? = null,
    val district: String? = null,
    val upazila: String? = null,
    val imageUrl: String? = null,
    val emailVerified: Boolean = true,
)

@Serializable
data class AuthSessionResponseDto(
    val user: AuthUserDto,
    val accessToken: String,
    val refreshToken: String,
)

@Serializable
data class RegisterResponseDto(
    val email: String,
)

@Serializable
data class MeResponseDto(
    val user: AuthUserDto,
)
