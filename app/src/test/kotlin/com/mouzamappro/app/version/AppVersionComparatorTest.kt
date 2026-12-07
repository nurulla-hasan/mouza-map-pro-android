package com.mouzamappro.app.version

import com.google.common.truth.Truth.assertThat
import com.mouzamappro.core.network.AppVersionConfigDto
import org.junit.Test

class AppVersionComparatorTest {

    @Test
    fun `compareVersions handles prefixes, patch numbers, and differing segment lengths`() {
        assertThat(AppVersionComparator.compareVersions("2.0.0", "2.0.0")).isEqualTo(0)
        assertThat(AppVersionComparator.compareVersions("v2.0.0", "2.0")).isEqualTo(0)
        assertThat(AppVersionComparator.compareVersions("2.0.1", "2.0.0")).isGreaterThan(0)
        assertThat(AppVersionComparator.compareVersions("1.9.9", "2.0.0")).isLessThan(0)
        assertThat(AppVersionComparator.compareVersions("2.10.0", "2.2.0")).isGreaterThan(0)
        assertThat(AppVersionComparator.compareVersions("2.0.0-beta.1", "2.0.0")).isEqualTo(0)
    }

    @Test
    fun `evaluateUpdate returns ForceUpdate when current is below minVersion`() {
        val config = AppVersionConfigDto(
            latestVersion = "2.2.0",
            minVersion = "2.1.0",
            forceUpdate = false,
            downloadUrl = "https://mouzamap.pro/download",
            releaseNotes = "গুরুত্বপূর্ণ নিরাপত্তা আপডেট",
        )

        val result = AppVersionComparator.evaluateUpdate("2.0.0", config)

        assertThat(result).isInstanceOf(AppUpdateState.ForceUpdate::class.java)
        val force = result as AppUpdateState.ForceUpdate
        assertThat(force.minVersion).isEqualTo("2.1.0")
        assertThat(force.latestVersion).isEqualTo("2.2.0")
        assertThat(force.downloadUrl).isEqualTo("https://mouzamap.pro/download")
    }

    @Test
    fun `evaluateUpdate returns ForceUpdate when forceUpdate is true and behind latestVersion`() {
        val config = AppVersionConfigDto(
            latestVersion = "2.1.0",
            minRequiredVersion = "1.0.0",
            forceUpdate = true,
            downloadUrl = "https://mouzamap.pro/download",
        )

        val result = AppVersionComparator.evaluateUpdate("2.0.0", config)
        assertThat(result).isInstanceOf(AppUpdateState.ForceUpdate::class.java)
    }

    @Test
    fun `evaluateUpdate returns OptionalUpdate when behind latestVersion and not forced`() {
        val config = AppVersionConfigDto(
            latestVersion = "2.1.0",
            minVersion = "2.0.0",
            forceUpdate = false,
            downloadUrl = "https://mouzamap.pro/download",
        )

        val result = AppVersionComparator.evaluateUpdate("2.0.0", config)
        assertThat(result).isInstanceOf(AppUpdateState.OptionalUpdate::class.java)
    }

    @Test
    fun `evaluateUpdate returns None when current equals or exceeds latestVersion`() {
        val config = AppVersionConfigDto(
            latestVersion = "2.0.0",
            minVersion = "1.5.0",
            forceUpdate = true,
            downloadUrl = "https://mouzamap.pro/download",
        )

        assertThat(AppVersionComparator.evaluateUpdate("2.0.0", config)).isEqualTo(AppUpdateState.None)
        assertThat(AppVersionComparator.evaluateUpdate("2.1.0", config)).isEqualTo(AppUpdateState.None)
    }
}
