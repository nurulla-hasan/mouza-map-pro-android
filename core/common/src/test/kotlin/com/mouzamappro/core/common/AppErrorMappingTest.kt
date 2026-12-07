package com.mouzamappro.core.common

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertThrows
import org.junit.Test

class AppErrorMappingTest {

    @Test
    fun allAppErrors_mapToExpectedBengaliMessages() {
        assertThat(AppError.SessionRevoked().toBengaliMessage())
            .isEqualTo("অন্য ডিভাইসে লগইন হওয়ায় বা নিরাপত্তার কারণে আপনার সেশন বন্ধ হয়েছে। অনুগ্রহ করে আবার লগইন করুন।")
        assertThat(AppError.SubscriptionInactive().toBengaliMessage())
            .isEqualTo("এই ফিচারটি ব্যবহার করতে সক্রিয় PRO সাবস্ক্রিপশন প্রয়োজন।")
        assertThat(AppError.RateLimitExceeded().toBengaliMessage())
            .isEqualTo("অনেকবার চেষ্টা করা হয়েছে। অনুগ্রহ করে কিছুক্ষণ পর আবার চেষ্টা করুন।")
        assertThat(AppError.ValidationError().toBengaliMessage())
            .isEqualTo("প্রদত্ত তথ্যগুলো যাচাই করুন।")
        assertThat(AppError.Unauthorized().toBengaliMessage())
            .isEqualTo("লগইন তথ্য সঠিক নয় অথবা সেশনের মেয়াদ শেষ হয়েছে। অনুগ্রহ করে আবার লগইন করুন।")
        assertThat(AppError.Forbidden().toBengaliMessage())
            .isEqualTo("এই কাজটি করার অনুমতি আপনার নেই।")
        assertThat(AppError.NotFound().toBengaliMessage())
            .isEqualTo("কাঙ্ক্ষিত তথ্যটি খুঁজে পাওয়া যায়নি।")
        assertThat(AppError.Conflict().toBengaliMessage())
            .isEqualTo("এই তথ্যটি ইতিমধ্যে ব্যবহৃত হয়েছে।")
        assertThat(AppError.NetworkError().toBengaliMessage())
            .isEqualTo("ইন্টারনেট সংযোগ নেই। অফলাইন মোডে কাজ সংরক্ষণ করা হয়েছে।")
        assertThat(AppError.Timeout().toBengaliMessage())
            .isEqualTo("সার্ভার থেকে সাড়া পেতে সময় বেশি লাগছে। ইন্টারনেট সংযোগ যাচাই করে আবার চেষ্টা করুন।")
        assertThat(AppError.ServerError().toBengaliMessage())
            .isEqualTo("সার্ভারে সাময়িক ত্রুটি হয়েছে। অনুগ্রহ করে কিছুক্ষণ পর আবার চেষ্টা করুন।")
        assertThat(AppError.Unknown().toBengaliMessage())
            .isEqualTo("অপ্রত্যাশিত ত্রুটি ঘটেছে। অনুগ্রহ করে আবার চেষ্টা করুন।")
    }

    @Test
    fun fromBackendResponse_mapsExplicitCodesAndStatusFallbacks() {
        assertThat(
            AppError.fromBackendResponse(401, "SESSION_REVOKED", "revoked"),
        ).isEqualTo(AppError.SessionRevoked("revoked"))

        assertThat(
            AppError.fromBackendResponse(403, "SUBSCRIPTION_INACTIVE", "pro required"),
        ).isEqualTo(AppError.SubscriptionInactive("pro required"))

        assertThat(
            AppError.fromBackendResponse(429, "RATE_LIMIT_EXCEEDED", "too many"),
        ).isEqualTo(AppError.RateLimitExceeded("too many"))

        val fields = mapOf("email" to "Invalid email")
        assertThat(
            AppError.fromBackendResponse(422, "VALIDATION_ERROR", "bad input", fields),
        ).isEqualTo(AppError.ValidationError(fieldErrors = fields, serverMessage = "bad input"))

        assertThat(
            AppError.fromBackendResponse(403, "RESOURCE_FORBIDDEN", "forbidden"),
        ).isEqualTo(AppError.Forbidden("forbidden"))

        assertThat(
            AppError.fromBackendResponse(409, "DUPLICATE_ENTRY", "exists"),
        ).isEqualTo(AppError.Conflict("exists"))

        assertThat(AppError.fromBackendResponse(401, null, "unauth"))
            .isEqualTo(AppError.Unauthorized("unauth"))
        assertThat(AppError.fromBackendResponse(404, null, "missing"))
            .isEqualTo(AppError.NotFound("missing"))
        assertThat(AppError.fromBackendResponse(503, null, "down"))
            .isEqualTo(AppError.ServerError(statusCode = 503, serverMessage = "down"))
        assertThat(AppError.fromBackendResponse(418, null, "teapot"))
            .isEqualTo(AppError.Unknown("teapot"))
    }

    @Test
    fun appResultHelpers_transformAndInvokeCallbacksCorrectly() {
        var successSeen: Int? = null
        var errorSeen: AppError? = null

        val mapped = AppResult.Success(10)
            .map { it * 2 }
            .onSuccess { successSeen = it }
            .onError { errorSeen = it }

        assertThat(mapped.getOrNull()).isEqualTo(20)
        assertThat(mapped.errorOrNull()).isNull()
        assertThat(successSeen).isEqualTo(20)
        assertThat(errorSeen).isNull()

        val failure: AppResult<Int> = AppResult.Error(AppError.NotFound("missing"))
        val mappedFailure = failure
            .map { it * 2 }
            .onSuccess { successSeen = -1 }
            .onError { errorSeen = it }

        assertThat(mappedFailure.getOrNull()).isNull()
        assertThat(mappedFailure.errorOrNull()).isEqualTo(AppError.NotFound("missing"))
        assertThat(successSeen).isEqualTo(20)
        assertThat(errorSeen).isEqualTo(AppError.NotFound("missing"))
    }

    @Test
    fun runCatchingCancellable_rethrowsCancellationException_andCapturesOtherThrowables() {
        assertThrows(CancellationException::class.java) {
            runCatchingCancellable {
                throw CancellationException("coroutine cancelled")
            }
        }

        val failureResult = runCatchingCancellable {
            throw IllegalStateException("boom")
        }
        assertThat(failureResult.isFailure).isTrue()
        assertThat(failureResult.exceptionOrNull()).isInstanceOf(IllegalStateException::class.java)

        val successResult = runCatchingCancellable { 42 }
        assertThat(successResult.getOrNull()).isEqualTo(42)
    }

    @Test
    fun sessionEventBus_emitsSessionRevokedEvent() = runTest {
        val bus = SessionEventBus()
        bus.events.test {
            val event = SessionEvent.SessionRevoked()
            assertThat(bus.tryEmit(event)).isTrue()
            assertThat(awaitItem()).isEqualTo(event)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
