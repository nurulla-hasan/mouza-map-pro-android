package com.mouzamappro.feature.profile.data

import com.mouzamappro.core.common.AppError
import com.mouzamappro.core.common.AppResult
import com.mouzamappro.core.common.map
import com.mouzamappro.core.offline.SessionStore
import com.mouzamappro.feature.profile.domain.ChangePasswordInput
import com.mouzamappro.feature.profile.domain.ProfileRepository
import com.mouzamappro.feature.profile.domain.ProfileValidator
import com.mouzamappro.feature.profile.domain.UpdateProfileInput
import com.mouzamappro.feature.profile.domain.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject
import javax.inject.Singleton

/**
 * [ProfileRepository] implementation backed by [ProfileRemoteDataSource], in-memory profile
 * caching, and [SessionStore] synchronization.
 */
@Singleton
class ProfileRepositoryImpl @Inject constructor(
    private val remoteDataSource: ProfileRemoteDataSource,
    private val sessionStore: SessionStore,
) : ProfileRepository {

    private val cachedProfile = MutableStateFlow<UserProfile?>(null)

    override fun observeSessionProfile(): Flow<UserProfile?> =
        combine(sessionStore.sessionFlow, cachedProfile) { session, cached ->
            val userId = session.userId
            if (!session.isAuthenticated || userId.isNullOrBlank()) {
                null
            } else if (cached != null && cached.id == userId) {
                cached.copy(
                    name = session.userName ?: cached.name,
                    email = session.userEmail ?: cached.email,
                    role = session.userRole ?: cached.role,
                    isSubscribed = session.isSubscribed,
                )
            } else {
                UserProfile(
                    id = userId,
                    name = session.userName.orEmpty(),
                    email = session.userEmail.orEmpty(),
                    role = session.userRole ?: DEFAULT_ROLE,
                    isSubscribed = session.isSubscribed,
                )
            }
        }.distinctUntilChanged()

    override suspend fun getProfile(): AppResult<UserProfile> =
        when (val result = remoteDataSource.getProfile()) {
            is AppResult.Success -> AppResult.Success(syncProfile(result.data))
            is AppResult.Error -> result
        }

    override suspend fun updateProfile(input: UpdateProfileInput): AppResult<UserProfile> {
        val validation = ProfileValidator.validateUpdateProfile(input)
        if (!validation.isValid) {
            return AppResult.Error(AppError.ValidationError(fieldErrors = validation.fieldErrors))
        }

        val normalized = validation.normalizedInput
        val request = UpdateMeRequestDto(
            name = normalized.name,
            phone = normalized.phone,
            whatsappNumber = normalized.whatsappNumber,
            district = normalized.district,
            upazila = normalized.upazila,
            imageUrl = normalized.imageUrl,
        )

        return when (val result = remoteDataSource.updateProfile(request)) {
            is AppResult.Success -> AppResult.Success(syncProfile(result.data))
            is AppResult.Error -> result
        }
    }

    override suspend fun uploadProfileImage(
        bytes: ByteArray,
        mimeType: String,
        fileName: String,
    ): AppResult<UserProfile> {
        if (bytes.isEmpty()) {
            return AppResult.Error(
                AppError.ValidationError(
                    fieldErrors = mapOf("image" to ERROR_EMPTY_IMAGE),
                ),
            )
        }
        if (bytes.size > MAX_IMAGE_BYTES) {
            return AppResult.Error(
                AppError.ValidationError(
                    fieldErrors = mapOf("image" to ERROR_IMAGE_TOO_LARGE),
                ),
            )
        }

        val normalizedMime = mimeType.trim().lowercase()
        if (normalizedMime !in ALLOWED_IMAGE_MIME_TYPES) {
            return AppResult.Error(
                AppError.ValidationError(
                    fieldErrors = mapOf("image" to ERROR_UNSUPPORTED_IMAGE_TYPE),
                ),
            )
        }
        val effectiveMime = if (normalizedMime == "image/jpg") "image/jpeg" else normalizedMime

        return when (
            val result = remoteDataSource.uploadProfileImage(
                bytes = bytes,
                mimeType = effectiveMime,
                fileName = fileName,
            )
        ) {
            is AppResult.Success -> AppResult.Success(syncProfile(result.data))
            is AppResult.Error -> result
        }
    }

    override suspend fun changePassword(input: ChangePasswordInput): AppResult<String> {
        val validation = ProfileValidator.validateChangePassword(input)
        if (!validation.isValid) {
            return AppResult.Error(AppError.ValidationError(fieldErrors = validation.fieldErrors))
        }

        val request = ChangePasswordRequestDto(
            oldPassword = input.oldPassword?.takeIf { it.isNotBlank() },
            newPassword = input.newPassword,
            confirmPassword = input.confirmPassword,
        )
        return remoteDataSource.changePassword(request).map {
            SUCCESS_PASSWORD_CHANGED
        }
    }

    private suspend fun syncProfile(dto: UserProfileDto): UserProfile {
        val fallbackVerified = cachedProfile.value
            ?.takeIf { it.id == dto.id }
            ?.emailVerified
            ?: true
        val domain = dto.toDomain(fallbackEmailVerified = fallbackVerified)
        cachedProfile.value = domain

        val currentSession = sessionStore.currentSession()
        sessionStore.saveSession(
            currentSession.copy(
                userId = domain.id,
                userName = domain.name,
                userEmail = domain.email,
                userRole = domain.role,
                isSubscribed = domain.isSubscribed,
            ),
        )
        return domain
    }

    private companion object {
        const val DEFAULT_ROLE = "USER"
        const val MAX_IMAGE_BYTES = 5 * 1024 * 1024
        val ALLOWED_IMAGE_MIME_TYPES = setOf("image/jpeg", "image/jpg", "image/png", "image/webp")

        const val ERROR_EMPTY_IMAGE = "অনুগ্রহ করে একটি বৈধ ছবি নির্বাচন করুন"
        const val ERROR_IMAGE_TOO_LARGE = "ছবির আকার সর্বোচ্চ ৫ মেগাবাইট হতে পারবে"
        const val ERROR_UNSUPPORTED_IMAGE_TYPE = "শুধুমাত্র JPG, PNG অথবা WebP ছবি আপলোড করা যাবে"
        const val SUCCESS_PASSWORD_CHANGED = "পাসওয়ার্ড সফলভাবে পরিবর্তন হয়েছে"
    }
}
