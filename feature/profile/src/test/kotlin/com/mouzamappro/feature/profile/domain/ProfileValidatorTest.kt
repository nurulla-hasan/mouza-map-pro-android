package com.mouzamappro.feature.profile.domain

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ProfileValidatorTest {

    @Test
    fun `normalizeBengaliDigits converts all Bengali digits to Latin while preserving other chars`() {
        assertThat(ProfileValidator.normalizeBengaliDigits("০১২৩৪৫৬৭৮৯")).isEqualTo("0123456789")
        assertThat(ProfileValidator.normalizeBengaliDigits("+৮৮ ০১৭-১২৩৪ ৫৬৭৮"))
            .isEqualTo("+88 017-1234 5678")
    }

    @Test
    fun `normalizeAndValidateBdPhone accepts valid BD prefixes including Bengali digits and formatting`() {
        val validInputs = listOf(
            "01712345678" to "01712345678",
            "০১৭১২৩৪৫৬৭৮" to "01712345678",
            "+৮৮০১৮১২-৩৪৫ ৬৭৮" to "+8801812345678",
            "8801912345678" to "8801912345678",
            "01300000000" to "01300000000",
            "01400000000" to "01400000000",
            "01500000000" to "01500000000",
            "01600000000" to "01600000000",
        )

        for ((raw, expectedNormalized) in validInputs) {
            val result = ProfileValidator.normalizeAndValidateBdPhone(raw)
            assertThat(result.isValid).isTrue()
            assertThat(result.normalizedValue).isEqualTo(expectedNormalized)
            assertThat(result.errorMessage).isNull()
        }
    }

    @Test
    fun `normalizeAndValidateBdPhone allows blank string to clear phone number`() {
        val emptyResult = ProfileValidator.normalizeAndValidateBdPhone("")
        assertThat(emptyResult.isValid).isTrue()
        assertThat(emptyResult.normalizedValue).isEmpty()

        val spacesResult = ProfileValidator.normalizeAndValidateBdPhone("   -  ")
        assertThat(spacesResult.isValid).isTrue()
        assertThat(spacesResult.normalizedValue).isEmpty()
    }

    @Test
    fun `normalizeAndValidateBdPhone rejects invalid BD phone numbers with Bengali error`() {
        val invalidInputs = listOf(
            "01112345678",
            "01212345678",
            "0171234567",
            "017123456789",
            "০১৭১২৩৪৫৬৭",
            "abc01712345678",
        )

        for (raw in invalidInputs) {
            val result = ProfileValidator.normalizeAndValidateBdPhone(raw)
            assertThat(result.isValid).isFalse()
            assertThat(result.errorMessage)
                .isEqualTo("সঠিক বাংলাদেশি মোবাইল নম্বর লিখুন (যেমন: 017XXXXXXXX)")
        }
    }

    @Test
    fun `validateName enforces trimmed length between 2 and 100 characters`() {
        assertThat(ProfileValidator.validateName(" ")).isEqualTo("নাম লিখুন (কমপক্ষে ২ অক্ষর)")
        assertThat(ProfileValidator.validateName("ক")).isEqualTo("নাম লিখুন (কমপক্ষে ২ অক্ষর)")
        assertThat(ProfileValidator.validateName("  আ  ")).isEqualTo("নাম লিখুন (কমপক্ষে ২ অক্ষর)")
        assertThat(ProfileValidator.validateName("রহিম")).isNull()
        assertThat(ProfileValidator.validateName("a".repeat(100))).isNull()
        assertThat(ProfileValidator.validateName("a".repeat(101)))
            .isEqualTo("নাম সর্বোচ্চ ১০০ অক্ষরের হতে পারে")
    }

    @Test
    fun `validateLocationField enforces max 100 characters`() {
        assertThat(ProfileValidator.validateLocationField("", "জেলা")).isNull()
        assertThat(ProfileValidator.validateLocationField("ঢাকা", "জেলা")).isNull()
        assertThat(ProfileValidator.validateLocationField("d".repeat(100), "জেলা")).isNull()
        assertThat(ProfileValidator.validateLocationField("d".repeat(101), "জেলা"))
            .isEqualTo("জেলা সর্বোচ্চ ১০০ অক্ষরের হতে পারে")
    }

    @Test
    fun `validateImageUrl allows blank and http or https URLs and rejects invalid URLs`() {
        assertThat(ProfileValidator.validateImageUrl("")).isNull()
        assertThat(ProfileValidator.validateImageUrl("https://cdn.example.com/avatar.jpg")).isNull()
        assertThat(ProfileValidator.validateImageUrl("http://localhost:5000/a.png")).isNull()
        assertThat(ProfileValidator.validateImageUrl("ftp://example.com/a.png"))
            .isEqualTo("সঠিক ছবির লিংক লিখুন")
        assertThat(ProfileValidator.validateImageUrl("not a url"))
            .isEqualTo("সঠিক ছবির লিংক লিখুন")
    }

    @Test
    fun `validateUpdateProfile normalizes valid fields and collects fieldErrors on invalid fields`() {
        val valid = ProfileValidator.validateUpdateProfile(
            UpdateProfileInput(
                name = "  করিম উদ্দিন  ",
                phone = "০১৭১২-৩৪৫৬৭৮",
                whatsappNumber = "",
                district = "  ঢাকা ",
                upazila = " সাভার ",
            ),
        )
        assertThat(valid.isValid).isTrue()
        assertThat(valid.normalizedInput.name).isEqualTo("করিম উদ্দিন")
        assertThat(valid.normalizedInput.phone).isEqualTo("01712345678")
        assertThat(valid.normalizedInput.whatsappNumber).isEmpty()
        assertThat(valid.normalizedInput.district).isEqualTo("ঢাকা")
        assertThat(valid.normalizedInput.upazila).isEqualTo("সাভার")
        assertThat(valid.normalizedInput.imageUrl).isNull()

        val invalid = ProfileValidator.validateUpdateProfile(
            UpdateProfileInput(
                name = "ক",
                phone = "01199999999",
                whatsappNumber = "123",
                district = "x".repeat(101),
            ),
        )
        assertThat(invalid.isValid).isFalse()
        assertThat(invalid.fieldErrors.keys)
            .containsExactly("name", "phone", "whatsappNumber", "district")
    }

    @Test
    fun `validateChangePassword checks length, confirmation match, and difference from old password`() {
        val tooShort = ProfileValidator.validateChangePassword(
            ChangePasswordInput(
                oldPassword = "OldPassword1",
                newPassword = "1234567",
                confirmPassword = "1234567",
            ),
        )
        assertThat(tooShort.isValid).isFalse()
        assertThat(tooShort.fieldErrors)
            .containsEntry("newPassword", "নতুন পাসওয়ার্ড কমপক্ষে ৮ অক্ষরের হতে হবে")

        val tooLong = ProfileValidator.validateChangePassword(
            ChangePasswordInput(
                oldPassword = "OldPassword1",
                newPassword = "a".repeat(73),
                confirmPassword = "a".repeat(73),
            ),
        )
        assertThat(tooLong.isValid).isFalse()
        assertThat(tooLong.fieldErrors)
            .containsEntry("newPassword", "সর্বোচ্চ ৭২ অক্ষরের হতে হবে")

        val mismatch = ProfileValidator.validateChangePassword(
            ChangePasswordInput(
                oldPassword = "OldPassword1",
                newPassword = "NewPassword1",
                confirmPassword = "NewPassword2",
            ),
        )
        assertThat(mismatch.isValid).isFalse()
        assertThat(mismatch.fieldErrors)
            .containsEntry("confirmPassword", "পাসওয়ার্ড দুটি মিলছে না")

        val sameAsOld = ProfileValidator.validateChangePassword(
            ChangePasswordInput(
                oldPassword = "SamePassword1",
                newPassword = "SamePassword1",
                confirmPassword = "SamePassword1",
            ),
        )
        assertThat(sameAsOld.isValid).isFalse()
        assertThat(sameAsOld.fieldErrors)
            .containsEntry("newPassword", "নতুন পাসওয়ার্ড বর্তমান পাসওয়ার্ডের মতো হতে পারবে না")

        val validWithOld = ProfileValidator.validateChangePassword(
            ChangePasswordInput(
                oldPassword = "OldPassword1",
                newPassword = "NewPassword1",
                confirmPassword = "NewPassword1",
            ),
        )
        assertThat(validWithOld.isValid).isTrue()

        val validGoogleOnly = ProfileValidator.validateChangePassword(
            ChangePasswordInput(
                oldPassword = null,
                newPassword = "NewPassword1",
                confirmPassword = "NewPassword1",
            ),
        )
        assertThat(validGoogleOnly.isValid).isTrue()
    }
}
