package com.example.c001apk.compose.logic.datastore

import com.example.c001apk.compose.FollowType
import com.example.c001apk.compose.ThemeMode
import com.example.c001apk.compose.ThemeType
import com.example.c001apk.compose.constant.Constants
import com.example.c001apk.compose.ui.theme.GlassEffectMode
import com.example.c001apk.compose.util.CookieUtil
import com.example.c001apk.compose.util.DateUtils
import com.example.c001apk.compose.util.ReportType
import com.example.c001apk.compose.util.ShareType
import com.example.c001apk.compose.util.encode
import com.example.c001apk.compose.util.getAllLinkAndText
import com.example.c001apk.compose.util.getReportUrl
import com.example.c001apk.compose.util.getShareText
import com.example.c001apk.compose.util.http2https
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class PreferencesCookieAndExtensionsTest {

    private var origDarkMode: Boolean = false

    @Before
    fun setUp() {
        origDarkMode = CookieUtil.isDarkMode
    }

    @After
    fun tearDown() {
        CookieUtil.isDarkMode = origDarkMode
    }

    @Test
    fun userPreferencesCompatDefault_hasExpectedValuesAndProtoRoundTrips() {
        val defaults = UserPreferencesCompat.default()
        assertEquals(ThemeMode.FOLLOW_SYSTEM, defaults.themeMode)
        assertFalse(defaults.materialYou)
        assertFalse(defaults.pureBlack)
        assertEquals(1.00f, defaults.fontScale, 0.0001f)
        assertEquals(1.00f, defaults.contentScale, 0.0001f)
        assertEquals(0, defaults.imageQuality)
        assertTrue(defaults.imageFilter)
        assertFalse(defaults.openInBrowser)
        assertTrue(defaults.showSquare)
        assertTrue(defaults.recordHistory)
        assertTrue(defaults.showEmoji)
        assertTrue(defaults.checkUpdate)
        assertTrue(defaults.checkCount)
        assertEquals(Constants.VERSION_NAME, defaults.versionName)
        assertEquals(Constants.API_VERSION, defaults.apiVersion)
        assertEquals(Constants.VERSION_CODE, defaults.versionCode)
        assertFalse(defaults.isLogin)
        assertEquals(FollowType.ALL, defaults.followType)
        assertEquals(ThemeType.Default, defaults.themeType)
        assertEquals(0, defaults.paletteStyle)
        assertEquals(GlassEffectMode.LIGHTWEIGHT.value, defaults.glassEffectMode)

        val customized = defaults.copy(
            themeMode = ThemeMode.ALWAYS_ON,
            pureBlack = true,
            themeType = ThemeType.Custom,
            seedColor = "FF3366",
            paletteStyle = 2,
            glassEffectMode = GlassEffectMode.REALTIME.value,
            uid = "12345",
            isLogin = true,
        )
        val roundTripped = UserPreferencesCompat(customized.toProto())
        assertEquals(customized, roundTripped)
    }

    @Test
    fun themeTypeEnum_alignsWithSeedColorsCountAndCustomIndex19() {
        // Red Line #6: 19 preset seed colors (0..18), Custom == 19
        assertEquals(19, Constants.seedColors.size)
        assertEquals(0, ThemeType.Default.number)
        assertEquals(19, ThemeType.Custom.number)
        assertEquals(19, ThemeType.entries.indexOf(ThemeType.Custom))
    }

    @Test
    fun cookieUtilDefaultsAndDynamicDarkModeConstant() {
        assertEquals(Constants.VERSION_NAME, CookieUtil.versionName)
        assertEquals(Constants.VERSION_CODE, CookieUtil.versionCode)
        assertEquals(Constants.API_VERSION, CookieUtil.apiVersion)

        CookieUtil.isDarkMode = false
        assertEquals("0", Constants.DARK_MODE)
        CookieUtil.isDarkMode = true
        assertEquals("1", Constants.DARK_MODE)
    }

    @Test
    fun extensions_http2httpsEncodeAndShareHelpers() {
        assertEquals("https://image.coolapk.com/a.jpg", "http://image.coolapk.com/a.jpg".http2https)
        assertEquals("https://image.coolapk.com/a.jpg", "HTTP://image.coolapk.com/a.jpg".http2https)
        assertEquals("https://image.coolapk.com/a.jpg", "https://image.coolapk.com/a.jpg".http2https)
        assertEquals("", "".http2https)
        assertEquals("/feed/12345", "/feed/12345".http2https)

        val nullStr: String? = null
        assertEquals("", nullStr.encode)
        assertEquals("a%252Bb", "a+b".encode)

        assertEquals("https://www.coolapk1s.com/feed/999", getShareText(ShareType.FEED, "999"))
        assertEquals("https://www.coolapk1s.com/t/android", getShareText(ShareType.TOPIC, "android"))
        assertEquals(
            "https://m.coolapk.com/mp/do?c=feed&m=report&type=feed&id=123",
            getReportUrl("123", ReportType.FEED)
        )
        assertTrue(
            """看这里<a class="feed-link-url" href="https://example.com">链接</a>""".getAllLinkAndText
                .contains("https://example.com")
        )
    }

    @Test
    fun dateUtilsFromToday_clampsFutureOrZeroToJustNow() {
        val nowSec = System.currentTimeMillis() / 1000L
        assertEquals("刚刚", DateUtils.fromToday(nowSec))
        assertEquals("刚刚", DateUtils.fromToday(nowSec + 60))
        assertTrue(DateUtils.fromToday(nowSec - 30).endsWith("秒前"))
    }
}
