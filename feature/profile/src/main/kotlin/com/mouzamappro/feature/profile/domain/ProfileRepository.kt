package com.mouzamappro.feature.profile.domain

import com.mouzamappro.core.common.AppResult
import kotlinx.coroutines.flow.Flow

/**
 * Repository contract for authenticated user profile retrieval, editing, avatar upload,
 * and password management.
 */
interface ProfileRepository {
    fun observeSessionProfile(): Flow<UserProfile?>

    suspend fun getProfile(): AppResult<UserProfile>

    suspend fun updateProfile(input: UpdateProfileInput): AppResult<UserProfile>

    suspend fun uploadProfileImage(
        bytes: ByteArray,
        mimeType: String,
        fileName: String,
    ): AppResult<UserProfile>

    suspend fun changePassword(input: ChangePasswordInput): AppResult<String>
}
