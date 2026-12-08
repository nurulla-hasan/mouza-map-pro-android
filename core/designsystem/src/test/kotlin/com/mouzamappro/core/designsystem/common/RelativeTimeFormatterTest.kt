package com.mouzamappro.core.designsystem.common

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.time.Instant

class RelativeTimeFormatterTest {

    private val anchorNow = Instant.parse("2026-12-07T12:00:00Z").toEpochMilli()

    @Test
    fun `formatIso renders past timestamps in natural Bengali`() {
        assertThat(RelativeTimeFormatter.formatIso("2026-12-07T11:59:30Z", anchorNow)).isEqualTo("এইমাত্র")
        assertThat(RelativeTimeFormatter.formatIso("2026-12-07T11:55:00Z", anchorNow)).isEqualTo("৫ মিনিট আগে")
        assertThat(RelativeTimeFormatter.formatIso("2026-12-07T09:00:00Z", anchorNow)).isEqualTo("৩ ঘণ্টা আগে")
        assertThat(RelativeTimeFormatter.formatIso("2026-12-06T10:00:00Z", anchorNow)).isEqualTo("গতকাল")
        assertThat(RelativeTimeFormatter.formatIso("2026-11-30T12:00:00Z", anchorNow)).isEqualTo("৭ দিন আগে")
        assertThat(RelativeTimeFormatter.formatIso("2026-09-01T12:00:00Z", anchorNow)).isEqualTo("৩ মাস আগে")
        assertThat(RelativeTimeFormatter.formatIso("2024-11-01T12:00:00Z", anchorNow)).isEqualTo("২ বছর আগে")
    }

    @Test
    fun `formatIso handles timezone offsets and future timestamps`() {
        assertThat(RelativeTimeFormatter.formatIso("2026-12-07T17:50:00+06:00", anchorNow)).isEqualTo("১০ মিনিট আগে")
        assertThat(RelativeTimeFormatter.formatIso("2026-12-08T14:00:00Z", anchorNow)).isEqualTo("আগামীকাল")
        assertThat(RelativeTimeFormatter.formatIso("2026-12-12T12:00:00Z", anchorNow)).isEqualTo("৫ দিন বাকি")
    }

    @Test
    fun `formatIso returns fallback dash for null, blank, or malformed input`() {
        assertThat(RelativeTimeFormatter.formatIso(null, anchorNow)).isEqualTo("-")
        assertThat(RelativeTimeFormatter.formatIso("   ", anchorNow)).isEqualTo("-")
        assertThat(RelativeTimeFormatter.formatIso("not-a-timestamp", anchorNow)).isEqualTo("-")
    }
}
