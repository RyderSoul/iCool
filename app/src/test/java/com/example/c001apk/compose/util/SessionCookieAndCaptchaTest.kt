package com.example.c001apk.compose.util

import com.example.c001apk.compose.logic.repository.NetworkRepo
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SessionCookieAndCaptchaTest {

    private var origIsLogin = false
    private lateinit var origUid: String
    private lateinit var origUsername: String
    private lateinit var origToken: String
    private lateinit var origSessId: String
    private lateinit var origDevice: String

    @Before
    fun setUp() {
        origIsLogin = CookieUtil.isLogin
        origUid = CookieUtil.uid
        origUsername = CookieUtil.username
        origToken = CookieUtil.token
        origSessId = CookieUtil.SESSID
        origDevice = CookieUtil.xAppDevice
    }

    @After
    fun tearDown() {
        CookieUtil.isLogin = origIsLogin
        CookieUtil.uid = origUid
        CookieUtil.username = origUsername
        CookieUtil.token = origToken
        CookieUtil.SESSID = origSessId
        CookieUtil.xAppDevice = origDevice
    }

    @Test
    fun extractSessIdFromSetCookies_picksLatestValidSessIdAndIgnoresDeletedOrIllegal() {
        assertEquals(
            "SESSID=abc123xyz",
            SessionCookieStore.extractSessIdFromSetCookies(
                listOf(
                    "forward=https://www.coolapk.com; Path=/",
                    "SESSID=old111; Path=/; HttpOnly",
                    "SESSID=abc123xyz; Path=/; Secure",
                )
            )
        )
        assertNull(
            SessionCookieStore.extractSessIdFromSetCookies(
                listOf(
                    "SESSID=deleted; Max-Age=0",
                    "SESSID=bad\nvalue; Path=/",
                    "other=foo",
                )
            )
        )
    }

    @Test
    fun extractSessIdFromCookieString_extractsFromWebViewCookieHeader() {
        assertEquals(
            "SESSID=web987",
            SessionCookieStore.extractSessIdFromCookieString(
                "uid=123; SESSID=web987; token=tok"
            )
        )
        assertNull(SessionCookieStore.extractSessIdFromCookieString("uid=123; token=tok"))
    }

    @Test
    fun buildCoolapkCookieHeader_preservesSessIdWhenLoggedInAndLoggedOut() {
        val loggedInWithSess = SessionCookieStore.buildCoolapkCookieHeader(
            isLogin = true,
            uid = "1001",
            username = "ryder",
            token = "tok123",
            sessId = "SESSID=sess888",
        )
        assertEquals("SESSID=sess888; uid=1001; username=ryder; token=tok123", loggedInWithSess)

        val loggedInNoSess = SessionCookieStore.buildCoolapkCookieHeader(
            isLogin = true,
            uid = "1001",
            username = "ryder",
            token = "tok123",
            sessId = "",
        )
        assertEquals("uid=1001; username=ryder; token=tok123", loggedInNoSess)

        val guestWithSess = SessionCookieStore.buildCoolapkCookieHeader(
            isLogin = false,
            uid = "",
            username = "",
            token = "",
            sessId = "SESSID=guest777",
        )
        assertEquals("SESSID=guest777", guestWithSess)
    }

    @Test
    fun addCookiesInterceptor_includesSessIdWhenLoggedInAndCapturesSetCookieFromResponse() {
        CookieUtil.isLogin = true
        CookieUtil.uid = "42"
        CookieUtil.username = "tester"
        CookieUtil.token = "secret_token"
        CookieUtil.SESSID = "SESSID=initial_sess"
        CookieUtil.xAppDevice = "device123"

        var capturedRequest: Request? = null
        val chain = object : Interceptor.Chain {
            private val req = Request.Builder()
                .url("https://api.coolapk.com/v6/feed/replyList?id=1&page=1")
                .build()

            override fun request(): Request = req
            override fun proceed(request: Request): Response {
                capturedRequest = request
                return Response.Builder()
                    .request(request)
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .addHeader("Set-Cookie", "SESSID=refreshed_sess_99; Path=/; HttpOnly")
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

        val cookie = capturedRequest?.header("Cookie").orEmpty()
        assertTrue("Expected SESSID in logged-in Cookie header: $cookie", cookie.contains("SESSID=initial_sess"))
        assertTrue("Expected uid in Cookie header: $cookie", cookie.contains("uid=42"))
        assertTrue("Expected token in Cookie header: $cookie", cookie.contains("token=secret_token"))
        assertEquals("SESSID=refreshed_sess_99", CookieUtil.SESSID)
    }

    @Test
    fun networkRepo_captchaDetectionAndTypeExtraction() {
        assertTrue(NetworkRepo.isCaptchaError("err_request_captcha", null))
        assertTrue(NetworkRepo.isCaptchaError(null, "err_request_captcha_v2"))
        assertFalse(NetworkRepo.isCaptchaError("err_other", "ok"))

        assertEquals(
            "err_request_captcha_v2",
            NetworkRepo.extractCaptchaType("err_request_captcha", "err_request_captcha_v2")
        )
        assertEquals(
            "err_request_captcha",
            NetworkRepo.extractCaptchaType("err_request_captcha", null)
        )
        assertNull(NetworkRepo.extractCaptchaType(null, "normal_error"))
    }
}
