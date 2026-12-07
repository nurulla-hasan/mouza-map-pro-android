package com.mouzamappro.app.version

import com.mouzamappro.core.network.AppVersionConfigDto

/** Startup app version check result driving force or optional update dialogs. */
sealed interface AppUpdateState {
    data object None : AppUpdateState

    data class OptionalUpdate(
        val latestVersion: String,
        val downloadUrl: String,
        val releaseNotes: String? = null,
    ) : AppUpdateState

    data class ForceUpdate(
        val latestVersion: String,
        val minVersion: String,
        val downloadUrl: String,
        val releaseNotes: String? = null,
    ) : AppUpdateState
}

/** Pure Kotlin semver comparator for `GET /api/v1/app-config/version` startup checks. */
object AppVersionComparator {

    fun compareVersions(v1: String, v2: String): Int {
        val parts1 = parseSegments(v1)
        val parts2 = parseSegments(v2)
        val maxLen = maxOf(parts1.size, parts2.size)
        for (i in 0 until maxLen) {
            val a = parts1.getOrElse(i) { 0 }
            val b = parts2.getOrElse(i) { 0 }
            if (a != b) return a.compareTo(b)
        }
        return 0
    }

    fun evaluateUpdate(currentVersion: String, config: AppVersionConfigDto): AppUpdateState {
        val minVersion = config.effectiveMinVersion()
        if (compareVersions(currentVersion, minVersion) < 0) {
            return AppUpdateState.ForceUpdate(
                latestVersion = config.latestVersion,
                minVersion = minVersion,
                downloadUrl = config.downloadUrl,
                releaseNotes = config.releaseNotes,
            )
        }

        if (compareVersions(currentVersion, config.latestVersion) < 0) {
            return if (config.forceUpdate) {
                AppUpdateState.ForceUpdate(
                    latestVersion = config.latestVersion,
                    minVersion = minVersion,
                    downloadUrl = config.downloadUrl,
                    releaseNotes = config.releaseNotes,
                )
            } else {
                AppUpdateState.OptionalUpdate(
                    latestVersion = config.latestVersion,
                    downloadUrl = config.downloadUrl,
                    releaseNotes = config.releaseNotes,
                )
            }
        }

        return AppUpdateState.None
    }

    private fun parseSegments(raw: String): List<Int> {
        val cleaned = raw.trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore('-')
            .substringBefore('+')
        if (cleaned.isBlank()) return listOf(0)
        return cleaned.split('.').map { segment ->
            segment.trim().toIntOrNull() ?: 0
        }
    }
}
