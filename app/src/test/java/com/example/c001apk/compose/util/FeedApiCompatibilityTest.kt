package com.example.c001apk.compose.util

import com.example.c001apk.compose.constant.Constants
import okhttp3.FormBody
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FeedApiCompatibilityTest {

    private lateinit var origVersionName: String
    private lateinit var origVersionCode: String
    private lateinit var origApiVersion: String
    private lateinit var origSdkInt: String
    private lateinit var origUserAgent: String
    private lateinit var origDevice: String
    private var origIsLogin: Boolean = false
    private lateinit var origUid: String
    private lateinit var origUsername: String
    private lateinit var origToken: String
    private lateinit var origSessid: String

    @Before
    fun setUp() {
        origVersionName = CookieUtil.versionName
        origVersionCode = CookieUtil.versionCode
        origApiVersion = CookieUtil.apiVersion
        origSdkInt = CookieUtil.sdkInt
        origUserAgent = CookieUtil.userAgent
        origDevice = CookieUtil.xAppDevice
        origIsLogin = CookieUtil.isLogin
        origUid = CookieUtil.uid
        origUsername = CookieUtil.username
        origToken = CookieUtil.token
        origSessid = CookieUtil.SESSID
    }

    @After
    fun tearDown() {
        CookieUtil.versionName = origVersionName
        CookieUtil.versionCode = origVersionCode
        CookieUtil.apiVersion = origApiVersion
        CookieUtil.sdkInt = origSdkInt
        CookieUtil.userAgent = origUserAgent
        CookieUtil.xAppDevice = origDevice
        CookieUtil.isLogin = origIsLogin
        CookieUtil.uid = origUid
        CookieUtil.username = origUsername
        CookieUtil.token = origToken
        CookieUtil.SESSID = origSessid
    }

    @Test
    fun replyListOnApiAndApi2_upgradesVersionHeadersAndUserAgent() {
        for (host in listOf("api.coolapk.com", "api2.coolapk.com")) {
            val request = Request.Builder()
                .url("https://$host/v6/feed/replyList?id=123&page=1")
                .header("X-App-Version", "13.4.1")
                .header("X-App-Code", "2312121")
                .header("X-App-Supported", "2312121")
                .header("X-Api-Version", "13")
                .header("User-Agent", "Dalvik/2.1.0 +CoolMarket/13.4.1-2312121-universal")
                .build()

            val updated = request.withReplyApiCompatibility()

            assertEquals("16.7.5", updated.header("X-App-Version"))
            assertEquals("2612081", updated.header("X-App-Code"))
            assertEquals("2612081", updated.header("X-App-Supported"))
            assertEquals("16", updated.header("X-Api-Version"))
            assertEquals(
                "Dalvik/2.1.0 +CoolMarket/16.7.5-2612081-${Constants.MODE}",
                updated.header("User-Agent")
            )
        }
    }

    @Test
    fun nonReplyEndpoint_keepsOriginalHeadersUnchanged() {
        val request = Request.Builder()
            .url("https://api2.coolapk.com/v6/main/indexV8?page=1")
            .header("X-App-Version", "13.4.1")
            .header("X-App-Code", "2312121")
            .header("X-Api-Version", "13")
            .header("User-Agent", "Dalvik/2.1.0 +CoolMarket/13.4.1-2312121-universal")
            .build()

        val updated = request.withReplyApiCompatibility()

        assertEquals("13.4.1", updated.header("X-App-Version"))
        assertEquals("2312121", updated.header("X-App-Code"))
        assertEquals("13", updated.header("X-Api-Version"))
    }

    @Test
    fun nonCoolapkHost_isNeverModified() {
        val request = Request.Builder()
            .url("https://example.com/v6/feed/replyList?id=123")
            .header("X-App-Code", "2312121")
            .build()

        val updated = request.withReplyApiCompatibility()

        assertEquals("2312121", updated.header("X-App-Code"))
    }

    @Test
    fun privateCreateFeed_upgradesHeaders_whilePublicDoesNot() {
        val privateRequest = Request.Builder()
            .url("https://api.coolapk.com/v6/feed/createFeed")
            .post(FormBody.Builder().add("publish_status", "1").add("message", "hi").build())
            .header("X-App-Code", "2312121")
            .header("X-Api-Version", "13")
            .header("User-Agent", "Dalvik/2.1.0")
            .build()

        val upgraded = privateRequest.withReplyApiCompatibility()
        assertEquals("2612081", upgraded.header("X-App-Code"))
        assertEquals("16", upgraded.header("X-Api-Version"))
        assertTrue(upgraded.header("User-Agent")!!.endsWith("+CoolMarket/16.7.5-2612081-${Constants.MODE}"))

        val publicRequest = Request.Builder()
            .url("https://api.coolapk.com/v6/feed/createFeed")
            .post(FormBody.Builder().add("publish_status", "0").add("message", "hi").build())
            .header("X-App-Code", "2312121")
            .header("X-Api-Version", "13")
            .build()

        val unchanged = publicRequest.withReplyApiCompatibility()
        assertEquals("2312121", unchanged.header("X-App-Code"))
        assertEquals("13", unchanged.header("X-Api-Version"))

        // ReplyActivity submits private feeds ("仅自己可见") with `status=-1`, and public feeds with `status=1`
        val statusPrivateRequest = Request.Builder()
            .url("https://api.coolapk.com/v6/feed/createFeed")
            .post(FormBody.Builder().add("status", "-1").add("message", "private").build())
            .header("X-App-Code", "2312121")
            .header("X-Api-Version", "13")
            .header("User-Agent", "Dalvik/2.1.0 +CoolMarket/13.4.1-2312121-universal")
            .build()

        val upgradedStatus = statusPrivateRequest.withReplyApiCompatibility()
        assertEquals("2612081", upgradedStatus.header("X-App-Code"))
        assertEquals("16", upgradedStatus.header("X-Api-Version"))
        assertEquals("16.7.5", upgradedStatus.header("X-App-Version"))

        val statusPublicOneRequest = Request.Builder()
            .url("https://api.coolapk.com/v6/feed/createFeed")
            .post(FormBody.Builder().add("status", "1").add("message", "public").build())
            .header("X-App-Code", "2312121")
            .header("X-Api-Version", "13")
            .build()

        val unchangedStatusOne = statusPublicOneRequest.withReplyApiCompatibility()
        assertEquals("2312121", unchangedStatusOne.header("X-App-Code"))
        assertEquals("13", unchangedStatusOne.header("X-Api-Version"))

        val statusZeroRequest = Request.Builder()
            .url("https://api.coolapk.com/v6/feed/createFeed")
            .post(FormBody.Builder().add("status", "0").add("message", "zero").build())
            .header("X-App-Code", "2312121")
            .header("X-Api-Version", "13")
            .build()

        val unchangedStatusZero = statusZeroRequest.withReplyApiCompatibility()
        assertEquals("2312121", unchangedStatusZero.header("X-App-Code"))
        assertEquals("13", unchangedStatusZero.header("X-Api-Version"))
    }

    @Test
    fun higherVersionHeaders_areNotDowngraded() {
        val request = Request.Builder()
            .url("https://api.coolapk.com/v6/feed/replyList?id=1")
            .header("X-App-Version", "17.0.0")
            .header("X-App-Code", "2700000")
            .header("X-App-Supported", "2700000")
            .header("X-Api-Version", "17")
            .header("User-Agent", "Dalvik/2.1.0 +CoolMarket/17.0.0-2700000-universal")
            .build()

        val updated = request.withReplyApiCompatibility()
        assertEquals("17.0.0", updated.header("X-App-Version"))
        assertEquals("2700000", updated.header("X-App-Code"))
        assertEquals("17", updated.header("X-Api-Version"))
    }

    @Test
    fun headerSanitizer_validatesAndSafelyReplacesSpecialRegexChars() {
        assertTrue(HeaderSanitizer.isValidHttpHeaderValue("Pixel 8 Pro\tAndroid 14"))
        assertFalse(HeaderSanitizer.isValidHttpHeaderValue("中文设备名"))
        assertFalse(HeaderSanitizer.isValidHttpHeaderValue("line1\nline2"))
        assertFalse(HeaderSanitizer.isValidHttpHeaderValue("bad\rheader"))

        assertTrue(HeaderSanitizer.isValidAsciiDigits("2312121"))
        assertFalse(HeaderSanitizer.isValidAsciiDigits(""))
        assertFalse(HeaderSanitizer.isValidAsciiDigits("13.4"))
        assertFalse(HeaderSanitizer.isValidAsciiDigits("12a"))

        // `$1` and `\` must not throw or corrupt replacement
        val ua = HeaderSanitizer.replaceCoolMarketUaSuffix(
            userAgent = "Dalvik/2.1.0 +CoolMarket/13.4.1-2312121-universal",
            versionName = "13.4\$1\\beta",
            versionCode = "2312121",
        )
        assertEquals("Dalvik/2.1.0 +CoolMarket/13.4\$1\\beta-2312121-${Constants.MODE}", ua)
    }

    @Test
    fun addCookiesInterceptor_sanitizesIllegalLegacyPrefsWithoutThrowing() {
        CookieUtil.versionName = "非法中文\n版本"
        CookieUtil.versionCode = "abc中文"
        CookieUtil.apiVersion = "13\n"
        CookieUtil.sdkInt = "非数字"
        CookieUtil.userAgent = "恶意\n中文UA"
        CookieUtil.xAppDevice = "abc123"
        CookieUtil.isLogin = false
        CookieUtil.SESSID = "SESSID=ok123"

        var captured: Request? = null
        val chain = object : Interceptor.Chain {
            private val req = Request.Builder()
                .url("https://api2.coolapk.com/v6/main/indexV8?page=1")
                .build()

            override fun request(): Request = req
            override fun proceed(request: Request): Response {
                captured = request
                return Response.Builder()
                    .request(request)
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body("{}".toResponseBody("application/json".toMediaType()))
                    .build()
            }

            override fun connection() = null
            override fun call() = throw UnsupportedOperationException()
            override fun connectTimeoutMillis() = 0
            override fun withConnectTimeout(timeout: Int, unit: java.util.concurrent.TimeUnit) = this
            override fun readTimeoutMillis() = 0
            override fun withReadTimeout(timeout: Int, unit: java.util.concurrent.TimeUnit) = this
            override fun writeTimeoutMillis() = 0
            override fun withWriteTimeout(timeout: Int, unit: java.util.concurrent.TimeUnit) = this
        }

        AddCookiesInterceptor.intercept(chain)

        val result = requireNotNull(captured)
        assertEquals(Constants.VERSION_NAME, result.header("X-App-Version"))
        assertEquals(Constants.VERSION_CODE, result.header("X-App-Code"))
        assertEquals(Constants.API_VERSION, result.header("X-Api-Version"))
        assertEquals("33", result.header("X-Sdk-Int"))
        assertTrue(HeaderSanitizer.isValidHttpHeaderValue(result.header("User-Agent").orEmpty()))
    }

    @Test
    fun safeUserAgent_sanitizesNullEmptyAndIllegalCharsToValidDefault() {
        val fromNull = HeaderSanitizer.safeUserAgent(null)
        assertTrue(HeaderSanitizer.isValidHttpHeaderValue(fromNull))
        assertTrue(fromNull.contains("+CoolMarket/"))

        val fromIllegal = HeaderSanitizer.safeUserAgent("非法中文\r\nUserAgent", "13.4.1", "2312121")
        assertTrue(HeaderSanitizer.isValidHttpHeaderValue(fromIllegal))
        assertTrue(fromIllegal.contains("+CoolMarket/13.4.1-2312121-${Constants.MODE}"))

        val fromValidCustom = HeaderSanitizer.safeUserAgent("CustomClient/1.0")
        assertEquals("CustomClient/1.0", fromValidCustom)
    }

    @Test
    fun loginCookiesInterceptor_sanitizesPoisonedUserAgentAndSessidWithoutThrowing() {
        CookieUtil.userAgent = "非法\n中文UA"
        CookieUtil.SESSID = "bad\ncookie中文"
        CookieUtil.versionName = Constants.VERSION_NAME
        CookieUtil.versionCode = Constants.VERSION_CODE

        fun interceptWithFlag(setFlag: () -> Unit): Request {
            CookieUtil.isPreGetLoginParam = false
            CookieUtil.isGetLoginParam = false
            CookieUtil.isTryLogin = false
            CookieUtil.isGetCaptcha = false
            CookieUtil.isGetSmsToken = false
            CookieUtil.isGetSmsLoginParam = false
            setFlag()

            var captured: Request? = null
            val chain = object : Interceptor.Chain {
                private val req = Request.Builder()
                    .url("https://account.coolapk.com/auth/loginByCoolApk")
                    .build()

                override fun request(): Request = req
                override fun proceed(request: Request): Response {
                    captured = request
                    return Response.Builder()
                        .request(request)
                        .protocol(Protocol.HTTP_1_1)
                        .code(200)
                        .message("OK")
                        .body("{}".toResponseBody("application/json".toMediaType()))
                        .build()
                }

                override fun connection() = null
                override fun call() = throw UnsupportedOperationException()
                override fun connectTimeoutMillis() = 0
                override fun withConnectTimeout(timeout: Int, unit: java.util.concurrent.TimeUnit) = this
                override fun readTimeoutMillis() = 0
                override fun withReadTimeout(timeout: Int, unit: java.util.concurrent.TimeUnit) = this
                override fun writeTimeoutMillis() = 0
                override fun withWriteTimeout(timeout: Int, unit: java.util.concurrent.TimeUnit) = this
            }
            LoginCookiesInterceptor.intercept(chain)
            return requireNotNull(captured)
        }

        val cases = listOf(
            interceptWithFlag { CookieUtil.isPreGetLoginParam = true },
            interceptWithFlag { CookieUtil.isGetLoginParam = true },
            interceptWithFlag { CookieUtil.isTryLogin = true },
            interceptWithFlag { CookieUtil.isGetCaptcha = true },
            interceptWithFlag { CookieUtil.isGetSmsToken = true },
            interceptWithFlag { CookieUtil.isGetSmsLoginParam = true },
        )
        for (req in cases) {
            val ua = req.header("User-Agent")
            assertTrue("Expected valid sanitized UA, got: $ua", !ua.isNullOrBlank() && HeaderSanitizer.isValidHttpHeaderValue(ua))
            req.header("Cookie")?.let { cookie ->
                assertTrue("Expected valid sanitized Cookie, got: $cookie", HeaderSanitizer.isValidHttpHeaderValue(cookie))
            }
        }
    }
}
