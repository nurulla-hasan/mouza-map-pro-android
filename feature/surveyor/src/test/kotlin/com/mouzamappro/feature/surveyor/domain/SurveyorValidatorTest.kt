package com.mouzamappro.feature.surveyor.domain

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class SurveyorValidatorTest {

    @Test
    fun `normalizeBengaliDigits converts Bengali numerals to ASCII digits`() {
        assertThat(SurveyorValidator.normalizeBengaliDigits("০১২৩৪৫৬৭৮৯")).isEqualTo("0123456789")
        assertThat(SurveyorValidator.normalizeBengaliDigits("অভিজ্ঞতা ১২ বছর")).isEqualTo("অভিজ্ঞতা 12 বছর")
        assertThat(SurveyorValidator.parseInt("  ১৫ ")).isEqualTo(15)
        assertThat(SurveyorValidator.parseDouble("৪.৫")).isEqualTo(4.5)
        assertThat(SurveyorValidator.parseInt("abc")).isNull()
    }

    @Test
    fun `validateReview accepts valid review`() {
        val errors = SurveyorValidator.validateReview(
            ReviewSubmissionInput(
                surveyorProfileId = "sp-1",
                rating = 5,
                comment = "খুবই দক্ষ ও সময়নিষ্ঠ সার্ভেয়ার।",
                serviceName = "জমি মাপজোখ",
            ),
        )
        assertThat(errors).isEmpty()
    }

    @Test
    fun `validateReview rejects invalid rating, short or long comment, long serviceName, and blank profileId`() {
        val lowRating = SurveyorValidator.validateReview(
            ReviewSubmissionInput(surveyorProfileId = "", rating = 0, comment = "না"),
        )
        assertThat(lowRating).containsKey("surveyorProfileId")
        assertThat(lowRating["rating"]).isEqualTo("১ থেকে ৫ এর মধ্যে রেটিং দিন")
        assertThat(lowRating["comment"]).isEqualTo("মন্তব্য কমপক্ষে ৩ অক্ষরের হতে হবে")

        val highRatingAndLongFields = SurveyorValidator.validateReview(
            ReviewSubmissionInput(
                surveyorProfileId = "sp-1",
                rating = 6,
                comment = "অ".repeat(2001),
                serviceName = "স".repeat(151),
            ),
        )
        assertThat(highRatingAndLongFields["rating"]).isEqualTo("১ থেকে ৫ এর মধ্যে রেটিং দিন")
        assertThat(highRatingAndLongFields).containsKey("comment")
        assertThat(highRatingAndLongFields).containsKey("serviceName")
    }

    @Test
    fun `validateProfileInput enforces application rules vs update rules`() {
        val validInput = SurveyorProfileInput(
            headline = "অভিজ্ঞ ভূমি সার্ভেয়ার",
            bio = "১০ বছরের অভিজ্ঞতা",
            experienceYears = 10,
            certificateUrl = "https://cdn.example.com/cert.pdf",
            serviceAreas = listOf(SurveyorServiceArea(district = "ঢাকা", upazilas = listOf("সাভার"))),
            services = listOf(SurveyorServicePricingInput(serviceId = "srv-1", startingPrice = 1500.0)),
        )
        assertThat(SurveyorValidator.validateProfileInput(validInput, isUpdate = false)).isEmpty()

        val twoCharHeadline = validInput.copy(headline = "কখ", serviceAreas = emptyList())
        val applyErrors = SurveyorValidator.validateProfileInput(twoCharHeadline, isUpdate = false)
        assertThat(applyErrors["headline"]).isEqualTo("পেশাগত শিরোনাম লিখুন (কমপক্ষে ৩ অক্ষর)")
        assertThat(applyErrors["serviceAreas"]).isEqualTo("কমপক্ষে একটি সেবার জেলা নির্বাচন করুন")

        val updateErrors = SurveyorValidator.validateProfileInput(twoCharHeadline, isUpdate = true)
        assertThat(updateErrors).doesNotContainKey("headline")
        assertThat(updateErrors).doesNotContainKey("serviceAreas")
    }

    @Test
    fun `validateProfileInput checks bio length, experience bounds, certificate url, and services`() {
        val invalid = SurveyorProfileInput(
            headline = "অ".repeat(201),
            bio = "ব".repeat(2001),
            experienceYears = 81,
            certificateUrl = "ftp://bad.example.com/file.pdf",
            serviceAreas = listOf(SurveyorServiceArea(district = "ঢাকা")),
            services = listOf(SurveyorServicePricingInput(serviceId = "srv-1", startingPrice = -10.0)),
        )
        val errors = SurveyorValidator.validateProfileInput(invalid, isUpdate = false)
        assertThat(errors).containsKey("headline")
        assertThat(errors).containsKey("bio")
        assertThat(errors["experienceYears"]).isEqualTo("অভিজ্ঞতা ০ থেকে ৮০ বছরের মধ্যে হতে হবে")
        assertThat(errors).containsKey("certificateUrl")
        assertThat(errors["services"]).isEqualTo("কমপক্ষে একটি সেবা ও সঠিক ফি নির্ধারণ করুন")

        val blankCertAndEmptyServices = invalid.copy(
            headline = "সঠিক শিরোনাম",
            bio = null,
            experienceYears = -1,
            certificateUrl = "",
            services = emptyList(),
        )
        val errors2 = SurveyorValidator.validateProfileInput(blankCertAndEmptyServices, isUpdate = false)
        assertThat(errors2).doesNotContainKey("certificateUrl")
        assertThat(errors2["experienceYears"]).isEqualTo("অভিজ্ঞতা ০ থেকে ৮০ বছরের মধ্যে হতে হবে")
        assertThat(errors2["services"]).isEqualTo("কমপক্ষে একটি সেবা ও সঠিক ফি নির্ধারণ করুন")
    }

    @Test
    fun `validateCertificatePublicId blocks blank and path traversal`() {
        assertThat(SurveyorValidator.validateCertificatePublicId("certs/abc-123")).isNull()
        assertThat(SurveyorValidator.validateCertificatePublicId("   ")).isNotNull()
        assertThat(SurveyorValidator.validateCertificatePublicId("../secret")).isNotNull()
    }
}
