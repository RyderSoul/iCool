package com.example.c001apk.compose.util

import com.example.c001apk.compose.logic.model.GithubRelease
import com.example.c001apk.compose.util.AppVersionComparator.formatFileSize
import com.example.c001apk.compose.util.AppVersionComparator.formatReleaseNotes
import com.example.c001apk.compose.util.AppVersionComparator.isNewerVersion
import com.example.c001apk.compose.util.AppVersionComparator.normalizeDisplayVersion
import com.example.c001apk.compose.util.AppVersionComparator.parseSemVer
import com.example.c001apk.compose.util.AppVersionComparator.selectBestApkAsset
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class AppVersionComparatorTest {

    @Test
    fun parsesTwoOrThreePartsWithOptionalPrefixAndWhitespace() {
        assertEquals(SemVer(0, 0, 0), parseSemVer("0.0"))
        assertEquals(SemVer(1, 2, 0), parseSemVer(" v1.2 "))
        assertEquals(SemVer(1, 10, 103), parseSemVer("V1.10.103"))
        assertEquals(SemVer(12, 0, 7), parseSemVer("12.0.7"))
    }

    @Test
    fun retainsPrereleaseAndIgnoresBuildMetadata() {
        assertEquals(SemVer(1, 2, 3, "rc-1.0"), parseSemVer("v1.2.3-rc-1.0+ci.001"))
        assertEquals(SemVer(1, 2, 0, "beta"), parseSemVer("1.2-beta"))
        assertEquals(SemVer(1, 2, 0), parseSemVer("1.2+build.42"))
        assertEquals(SemVer(1, 2, 3, "01a"), parseSemVer("1.2.3-01a"))
    }

    @Test
    fun rejectsMissingMalformedAndNonVersionTags() {
        assertNull(parseSemVer(null))
        listOf(
            "", " ", "v", "1", "1.", ".2", "1..2", "v.1.0", "v1.2.", "1.2.3.4",
            "1. 2", "1.-2.3", "1.2.-3", "vv1.2.3", "release-1.2", "b26dfd6",
            "1.2.3-", "1.2.3+", "1.2.3-beta!", "1.2.3+bad_name", "1.2.3+x+y",
            "1.2.3-.rc", "1.2.3-rc..1", "1.2.3-rc.", "1.2.3+.a", "1.2.3+a..b", "1.2.3+a.",
            "01.2.3", "1.02.3", "1.2.03", "1.2.3-01", "1.2.3-rc.00",
        ).forEach { raw -> assertNull(raw, parseSemVer(raw)) }
    }

    @Test
    fun rejectsOverflowInsteadOfConvertingPatchToZero() {
        assertEquals(SemVer(1, 2, Int.MAX_VALUE), parseSemVer("1.2.2147483647"))
        listOf("2147483648.0.0", "1.2147483648.0", "1.2.2147483648").forEach { raw ->
            assertNull(raw, parseSemVer(raw))
        }
    }

    @Test
    fun comparesCoreNumbersNumericallyAndRejectsEqualOrOlderVersions() {
        assertTrue(isNewerVersion("1.2.0", "v1.10.0"))
        assertTrue(isNewerVersion("1.10.9", "1.10.10"))
        assertTrue(isNewerVersion("1.99.99", "2.0"))
        assertFalse(isNewerVersion("1.10.0", "1.2.0"))
        assertFalse(isNewerVersion("1.2", "v1.2.0"))
        assertFalse(isNewerVersion("1.2.0+ci.12", "1.2.0+ci.13"))
    }

    @Test
    fun comparesPrereleaseNumbersNamesAndStableReleaseInOrder() {
        val versions = listOf(
            "1.0.0-alpha", "1.0.0-alpha.1", "1.0.0-alpha.beta", "1.0.0-beta",
            "1.0.0-beta.2", "1.0.0-beta.11", "1.0.0-beta.9999999999",
            "1.0.0-beta.10000000000", "1.0.0-beta.A", "1.0.0-beta.a",
            "1.0.0-rc.1", "1.0.0", "1.0.1-alpha",
        )
        versions.zipWithNext().forEach { (older, newer) ->
            assertTrue("$older < $newer", isNewerVersion(older, newer))
            assertFalse("$newer > $older", isNewerVersion(newer, older))
        }
        assertFalse(isNewerVersion("1.0.0-rc.1", "v1.0.0-rc.1+ci.42"))
    }

    @Test
    fun upgradesLegacyBuildOnlyWithValidLatestVersion() {
        assertTrue(isNewerVersion("b26dfd6", "v1.2.0"))
        assertFalse(isNewerVersion("b26dfd6", "nightly"))
        assertFalse(isNewerVersion("1.2.0", null))
        assertFalse(isNewerVersion("1.2.0", "2.0.0-rc..1"))
    }

    @Test
    fun normalizesDisplayPrefixOnce() {
        assertEquals("v1.2.0", normalizeDisplayVersion("1.2.0"))
        assertEquals("v1.2.0", normalizeDisplayVersion(" V1.2.0 "))
        assertEquals("v1.2.0-rc.1+ci", normalizeDisplayVersion("v1.2.0-rc.1+ci"))
        assertEquals("", normalizeDisplayVersion("  "))
    }

    private fun asset(name: String, url: String = "https://github.com/RyderSoul/iCool/releases/download/v1.2.0/$name") =
        GithubRelease.Asset(name = name, browserDownloadUrl = url)

    @Test
    fun prefersReleaseApkWithProductPrefixRegardlessOfCase() {
        val preferred = asset("ICOOL-v1.2.0.APK")
        val assets = listOf(
            asset("iCool.zip"), asset("iCool-debug.apk"), asset("app-release.apk"),
            preferred, asset("iCool-other.apk"),
        )
        assertSame(preferred, selectBestApkAsset(assets))
    }

    @Test
    fun fallsBackToOtherReleaseBeforeDebugAndHandlesDebugOnly() {
        val debug = asset("iCool-v1.2.0-DEBUG.apk")
        val fallback = asset("app-release.apk")
        assertSame(fallback, selectBestApkAsset(listOf(debug, fallback)))
        assertSame(debug, selectBestApkAsset(listOf(debug)))
        assertNull(selectBestApkAsset(emptyList()))
        assertNull(selectBestApkAsset(listOf(asset("iCool.apk.txt"), asset("iCool.aab"))))
    }

    @Test
    fun rejectsInsecureMalformedAndCredentialBearingUrls() {
        val invalid = listOf(
            "", "http://github.com/file.apk", "file:///tmp/file.apk", "javascript:alert(1)",
            "https://", "https://bad host/file.apk", "https://name:secret@github.com/file.apk",
        ).map { asset("iCool.apk", it) }
        assertNull(selectBestApkAsset(invalid))
        val valid = asset("fallback.apk")
        assertSame(valid, selectBestApkAsset(invalid + valid))
    }

    @Test
    fun formatsBinaryUnitsAndUnknownLengths() {
        assertEquals("", formatFileSize(-1))
        assertEquals("", formatFileSize(0))
        assertEquals("1 KB", formatFileSize(1024))
        assertEquals("2 KB", formatFileSize(1536))
        assertEquals("1023 KB", formatFileSize(1023L * 1024))
        assertEquals("1.0 MB", formatFileSize(1024L * 1024))
        assertEquals("1.5 MB", formatFileSize(1536L * 1024))
        assertEquals("4096.0 MB", formatFileSize(4L * 1024 * 1024 * 1024))
    }

    @Test
    fun stripsHiddenCommentsNormalizesLinesAndPreservesMarkdown() {
        val raw = "  ## 更新  \r\n<!-- from\r\nCI -->\r\n\r\n- 修复  \r\n  - 详情<!-- hidden -->\r\n "
        assertEquals("## 更新\n\n- 修复\n  - 详情", formatReleaseNotes(raw))
    }

    @Test
    fun suppliesNotesWhenMissingOrEntirelyHidden() {
        listOf(null, "", " \r\n", "<!-- hidden -->").forEach { raw ->
            assertEquals("包含性能优化与体验改进，建议更新体验。", formatReleaseNotes(raw))
        }
    }

    @Test
    fun readsGithubReleaseWithAdditionalFieldsAndSelectsApk() {
        val json = """
            {
              "id": 217123456,
              "html_url": "https://github.com/RyderSoul/iCool/releases/tag/v1.2.0",
              "tag_name": "v1.2.0",
              "target_commitish": "main",
              "author": {"login": "github-actions[bot]"},
              "name": "iCool v1.2.0",
              "draft": false,
              "prerelease": false,
              "published_at": "2026-12-23T08:00:00Z",
              "body": "## 更新\r\n- 支持应用内升级",
              "assets": [
                {"name": "notes.txt", "content_type": "text/plain", "size": 73},
                {
                  "name": "iCool-v1.2.0.apk",
                  "state": "uploaded",
                  "label": null,
                  "content_type": "application/vnd.android.package-archive",
                  "size": 21452841,
                  "download_count": 24,
                  "browser_download_url": "https://github.com/RyderSoul/iCool/releases/download/v1.2.0/iCool-v1.2.0.apk"
                }
              ]
            }
        """.trimIndent()
        val release = Gson().fromJson(json, GithubRelease::class.java)
        assertEquals("v1.2.0", release.tagName)
        assertEquals("iCool v1.2.0", release.name)
        assertEquals("https://github.com/RyderSoul/iCool/releases/tag/v1.2.0", release.htmlUrl)
        assertEquals("2026-12-23T08:00:00Z", release.publishedAt)
        assertEquals("## 更新\n- 支持应用内升级", formatReleaseNotes(release.body))
        assertFalse(release.draft)
        assertFalse(release.prerelease)
        assertEquals(2, release.assets.size)
        val apk = requireNotNull(selectBestApkAsset(release.assets))
        assertEquals("iCool-v1.2.0.apk", apk.name)
        assertEquals(asset(apk.name).browserDownloadUrl, apk.browserDownloadUrl)
        assertEquals("application/vnd.android.package-archive", apk.contentType)
        assertEquals(21452841L, apk.size)
    }

    @Test
    fun handlesNullableReleaseFieldsAndAbsentAssets() {
        val json = """{"tag_name":"v1.3.0-rc.1","name":null,"body":null,"published_at":null,"draft":true,"prerelease":true}"""
        val release = Gson().fromJson(json, GithubRelease::class.java)
        assertTrue(release.draft)
        assertTrue(release.prerelease)
        assertNull(release.name)
        assertNull(release.body)
        assertNull(release.publishedAt)
        assertTrue(release.assets.isEmpty())
        assertTrue(formatReleaseNotes(release.body).isNotBlank())
    }
}
