package com.mouzamappro.core.designsystem.component

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.time.Instant

class MmpRelativeTimeFormatterTest {

    private val anchorNow = Instant.parse("2026-12-07T12:00:00Z").toEpochMilli()

    @Test
    fun `formatIso renders past timestamps in natural Bengali`() {
        assertThat(
            MmpRelativeTimeFormatter.formatIso("2026-12-07T11:59:30Z", anchorNow),
        ).isEqualTo("এইমাত্র")

        assertThat(
            MmpRelativeTimeFormatter.formatIso("2026-12-07T11:55:00Z", anchorNow),
        ).isEqualTo("৫ মিনিট আগে")

        assertThat(
            MmpRelativeTimeFormatter.formatIso("2026-12-07T09:00:00Z", anchorNow),
        ).isEqualTo("৩ ঘণ্টা আগে")

        assertThat(
            MmpRelativeTimeFormatter.formatIso("2026-12-06T10:00:00Z", anchorNow),
        ).isEqualTo("গতকাল")

        assertThat(
            MmpRelativeTimeFormatter.formatIso("2026-11-30T12:00:00Z", anchorNow),
        ).isEqualTo("৭ দিন আগে")

        assertThat(
            MmpRelativeTimeFormatter.formatIso("2026-09-01T12:00:00Z", anchorNow),
        ).isEqualTo("৩ মাস আগে")

        assertThat(
            MmpRelativeTimeFormatter.formatIso("2024-11-01T12:00:00Z", anchorNow),
        ).isEqualTo("২ বছর আগে")
    }

    @Test
    fun `formatIso handles timezone offsets and future lease expiry timestamps`() {
        // 2026-12-07T17:50:00+06:00 == 2026-12-07T11:50:00Z (10 minutes ago)
        assertThat(
            MmpRelativeTimeFormatter.formatIso("2026-12-07T17:50:00+06:00", anchorNow),
        ).isEqualTo("১০ মিনিট আগে")

        // Future timestamps (e.g. offline lease remaining validity)
        assertThat(
            MmpRelativeTimeFormatter.formatIso("2026-12-08T14:00:00Z", anchorNow),
        ).isEqualTo("আগামীকাল")

        assertThat(
            MmpRelativeTimeFormatter.formatIso("2026-12-12T12:00:00Z", anchorNow),
        ).isEqualTo("৫ দিন বাকি")
    }

    @Test
    fun `formatIso returns fallback dash for null, blank, or malformed input`() {
        assertThat(MmpRelativeTimeFormatter.formatIso(null, anchorNow)).isEqualTo("-")
        assertThat(MmpRelativeTimeFormatter.formatIso("   ", anchorNow)).isEqualTo("-")
        assertThat(MmpRelativeTimeFormatter.formatIso("not-a-timestamp", anchorNow)).isEqualTo("-")
    }
}
