package com.example.c001apk.compose.util

import com.example.c001apk.compose.logic.model.GithubRelease
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import java.util.Locale

data class SemVer(
    val major: Int,
    val minor: Int,
    val patch: Int,
    val preRelease: String? = null,
) : Comparable<SemVer> {

    override fun compareTo(other: SemVer): Int {
        if (major != other.major) return major.compareTo(other.major)
        if (minor != other.minor) return minor.compareTo(other.minor)
        if (patch != other.patch) return patch.compareTo(other.patch)
        return when {
            preRelease == other.preRelease -> 0
            preRelease == null -> 1
            other.preRelease == null -> -1
            else -> comparePreRelease(preRelease, other.preRelease)
        }
    }

    private fun comparePreRelease(first: String, second: String): Int {
        val leftParts = first.split('.')
        val rightParts = second.split('.')
        for (index in 0 until minOf(leftParts.size, rightParts.size)) {
            val left = leftParts[index]
            val right = rightParts[index]
            if (left == right) continue
            val leftNumeric = left.all(Char::isDigit)
            val rightNumeric = right.all(Char::isDigit)
            return when {
                leftNumeric && rightNumeric && left.length != right.length ->
                    left.length.compareTo(right.length)
                leftNumeric != rightNumeric -> if (leftNumeric) -1 else 1
                else -> left.compareTo(right)
            }
        }
        return leftParts.size.compareTo(rightParts.size)
    }
}

object AppVersionComparator {

    private val SEMVER_REGEX = Regex(
        """^[vV]?(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)(?:\.(0|[1-9][0-9]*))?(?:-([0-9A-Za-z.-]+))?(?:\+([0-9A-Za-z.-]+))?$"""
    )

    fun parseSemVer(raw: String?): SemVer? {
        val trimmed = raw?.trim().orEmpty()
        if (trimmed.isEmpty()) return null
        val match = SEMVER_REGEX.matchEntire(trimmed) ?: return null
        val major = match.groupValues[1].toIntOrNull() ?: return null
        val minor = match.groupValues[2].toIntOrNull() ?: return null
        val patch = match.groupValues[3].ifEmpty { "0" }.toIntOrNull() ?: return null
        val pre = match.groups[4]?.value
        if (pre?.split('.')?.any {
                it.isEmpty() || (it.length > 1 && it.startsWith('0') && it.all(Char::isDigit))
            } == true
        ) return null
        if (match.groups[5]?.value?.split('.')?.any { it.isEmpty() } == true) return null
        return SemVer(major, minor, patch, pre)
    }

    fun normalizeDisplayVersion(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return ""
        return if (trimmed.startsWith("v", ignoreCase = true)) {
            "v${trimmed.substring(1)}"
        } else {
            "v$trimmed"
        }
    }

    fun isNewerVersion(currentVersion: String?, latestVersion: String?): Boolean {
        val latest = parseSemVer(latestVersion) ?: return false
        val current = parseSemVer(currentVersion)
            ?: return true // Legacy non-semver commit-hash build upgrades to semver release
        return latest > current
    }

    fun selectBestApkAsset(assets: List<GithubRelease.Asset>): GithubRelease.Asset? {
        val apkAssets = assets.filter { asset ->
            val url = asset.browserDownloadUrl.toHttpUrlOrNull()
            asset.name.endsWith(".apk", ignoreCase = true) &&
                url != null && url.isHttps && url.username.isEmpty() && url.password.isEmpty()
        }
        if (apkAssets.isEmpty()) return null
        val releaseApks = apkAssets.filterNot {
            it.name.contains("debug", ignoreCase = true)
        }.ifEmpty { apkAssets }
        return releaseApks.firstOrNull {
            it.name.startsWith("icool", ignoreCase = true)
        } ?: releaseApks.first()
    }

    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0L) return ""
        val kb = bytes / 1024.0
        if (kb < 1024.0) return String.format(Locale.US, "%.0f KB", kb)
        val mb = kb / 1024.0
        return String.format(Locale.US, "%.1f MB", mb)
    }

    fun formatReleaseNotes(raw: String?): String {
        val cleaned = raw.orEmpty()
            .replace("\r\n", "\n")
            .replace(Regex("<!--.*?-->", RegexOption.DOT_MATCHES_ALL), "")
            .lines()
            .map { it.trimEnd() }
            .joinToString("\n")
            .replace(Regex("\n{3,}"), "\n\n")
            .trim()
        return cleaned.ifBlank { "包含性能优化与体验改进，建议更新体验。" }
    }
}
