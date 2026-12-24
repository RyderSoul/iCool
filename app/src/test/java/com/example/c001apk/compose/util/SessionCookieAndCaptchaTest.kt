package com.example.c001apk.compose.util

import com.example.c001apk.compose.logic.model.LikeResponse
import com.example.c001apk.compose.logic.network.CaptchaV2Challenge
import com.example.c001apk.compose.logic.network.CaptchaV2Interceptor
import com.example.c001apk.compose.logic.network.CaptchaV2Proof
import com.example.c001apk.compose.logic.repository.NetworkRepo
import com.example.c001apk.compose.ui.feed.FeedViewModel
import com.google.gson.JsonParser
import okhttp3.Call
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Timeout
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
        SessionCookieStore.clearSessId()
    }

    @After
    fun tearDown() {
        SessionCookieStore.clearSessId()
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
    fun updateFromSetCookies_tracksAuxiliarySessionCookiesRespectsExpiryAndIgnoresAuthCookies() {
        SessionCookieStore.updateFromSetCookies(
            listOf(
                "SESSID=sess_abc; Path=/; HttpOnly",
                "acw_tc=waf_123; Path=/",
                "captcha_sid=cap_456; Path=/",
                "uid=hijack; Path=/",
                "token=hijack_tok; Path=/",
            )
        )
        assertEquals("SESSID=sess_abc", CookieUtil.SESSID)
        assertEquals(
            "SESSID=sess_abc; acw_tc=waf_123; captcha_sid=cap_456; uid=1001; username=ryder; token=tok123",
            SessionCookieStore.buildCoolapkCookieHeader(
                isLogin = true,
                uid = "1001",
                username = "ryder",
                token = "tok123",
                sessId = CookieUtil.SESSID,
            )
        )

        // Expiring an auxiliary cookie removes it without clobbering SESSID
        SessionCookieStore.updateFromSetCookies(listOf("captcha_sid=deleted; Max-Age=0; Path=/"))
        assertEquals(
            "SESSID=sess_abc; acw_tc=waf_123",
            SessionCookieStore.buildCoolapkCookieHeader(
                isLogin = false,
                uid = "",
                username = "",
                token = "",
                sessId = CookieUtil.SESSID,
            )
        )

        SessionCookieStore.clearSessId()
        assertEquals("", CookieUtil.SESSID)
        assertTrue(SessionCookieStore.snapshotExtraCookies().isEmpty())
    }

    @Test
    fun buildCoolapkCookieHeader_preservesSessIdWhenLoggedInAndLoggedOut() {
        val loggedInWithSess = SessionCookieStore.buildCoolapkCookieHeader(
            isLogin = true,
            uid = "1001",
            username = "ryder",
            token = "tok123",
            sessId = "SESSID=sess888",
            extraCookies = emptyMap(),
        )
        assertEquals("SESSID=sess888; uid=1001; username=ryder; token=tok123", loggedInWithSess)

        val loggedInNoSess = SessionCookieStore.buildCoolapkCookieHeader(
            isLogin = true,
            uid = "1001",
            username = "ryder",
            token = "tok123",
            sessId = "",
            extraCookies = emptyMap(),
        )
        assertEquals("uid=1001; username=ryder; token=tok123", loggedInNoSess)

        val guestWithSess = SessionCookieStore.buildCoolapkCookieHeader(
            isLogin = false,
            uid = "",
            username = "",
            token = "",
            sessId = "SESSID=guest777",
            extraCookies = emptyMap(),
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
                val prior = Response.Builder()
                    .request(request)
                    .protocol(Protocol.HTTP_1_1)
                    .code(302)
                    .message("Found")
                    .addHeader("Set-Cookie", "redirect_cookie=from_302; Path=/")
                    .build()
                return Response.Builder()
                    .request(request)
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .priorResponse(prior)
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
        assertTrue(
            SessionCookieStore.snapshotExtraCookies().contains("redirect_cookie" to "from_302")
        )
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

    @Test
    fun feedViewModel_requestValidatePayloadMatchesUpstreamContract() {
        val payload = FeedViewModel.buildRequestValidatePayload(" ab12 ")
        assertEquals("err_request_captcha", payload["type"])
        assertEquals("ab12", payload["code"])
        assertEquals("", payload["mobile"])
        assertEquals("", payload["idcard"])
        assertEquals("", payload["name"])
    }

    @Test
    fun feedViewModel_validateResponseParsingAndAutoRefreshRules() {
        val ok = LikeResponse(
            data = LikeResponse.Data(count = "验证通过"),
            status = 0,
            error = null,
            message = null,
            messageStatus = null,
        )
        assertTrue(FeedViewModel.isValidateSuccess(ok))

        val wrongCode = LikeResponse(
            data = null,
            status = -2,
            error = null,
            message = "请输入正确的图形验证码",
            messageStatus = "err_request_captcha",
        )
        assertFalse(FeedViewModel.isValidateSuccess(wrongCode))
        assertEquals("请输入正确的图形验证码（err_request_captcha）", FeedViewModel.formatValidateFailureMessage(wrongCode))
        assertTrue(FeedViewModel.shouldAutoRefreshCaptchaOnFailure(wrongCode))

        val unsupportedChallenge = LikeResponse(
            data = null,
            status = -1,
            error = "err_request_captcha_v2",
            message = "当前请求需要安全验证",
            messageStatus = null,
        )
        assertFalse(FeedViewModel.isValidateSuccess(unsupportedChallenge))
        assertEquals("当前请求需要安全验证（err_request_captcha_v2）", FeedViewModel.formatValidateFailureMessage(unsupportedChallenge))
        assertFalse(FeedViewModel.shouldAutoRefreshCaptchaOnFailure(unsupportedChallenge))
    }

    @Test
    fun captchaDiagLog_masksSensitiveFieldsAndFingerprintsSessIdWithoutLeakingValue() {
        assertEquals("empty", CaptchaDiagLog.sessTag(""))
        val tag = CaptchaDiagLog.sessTag("SESSID=super_secret_session_value")
        assertTrue(tag.startsWith("len=26#"))
        assertFalse(tag.contains("super_secret"))

        val snippet = CaptchaDiagLog.sanitizeBodySnippet(
            """{"status":-2,"message":"图形验证码错误","token":"secret_tok","sessid":"abc123"}"""
        )
        assertTrue(snippet.contains("图形验证码错误"))
        assertFalse(snippet.contains("secret_tok"))
        assertFalse(snippet.contains("abc123"))
        assertTrue(snippet.contains("\"token\":\"<redacted>\""))
        assertTrue(snippet.contains("\"sessid\":\"<redacted>\""))
    }

    @Test
    fun captchaV2Challenge_parsesDefaultAndCustomExtrasAndFormatsProof() {
        val defaultJson = JsonParser.parseString(
            """{"messageStatus":"err_request_captcha_v2","message":"当前访问需要验证码"}"""
        ).asJsonObject
        val defaultChallenge = CaptchaV2Challenge.fromJson(defaultJson)
        assertEquals(CaptchaV2Challenge.DEFAULT_COOLAPK_CAPTCHA_ID, defaultChallenge?.captchaId)
        assertEquals(CaptchaV2Challenge.DEFAULT_CAPTCHA_FIELD, defaultChallenge?.captchaField)
        assertEquals(
            "NEC:414e5c9b:val_token_123",
            defaultChallenge?.formatProof("val_token_123")
        )
        assertNull(defaultChallenge?.formatProof("bad token with space"))

        val cookieModeJson = JsonParser.parseString(
            """{"messageStatus":"err_request_captcha_v2","messageExtra":"{\"captchaId\":\"abcdef1234567890abcd\",\"captchaField\":\"\"}"}"""
        ).asJsonObject
        val cookieChallenge = CaptchaV2Challenge.fromJson(cookieModeJson)
        assertEquals("abcdef1234567890abcd", cookieChallenge?.captchaId)
        assertEquals("", cookieChallenge?.captchaField)
        assertEquals("CaptchaV2Proof(redacted)", CaptchaV2Proof("NEC:abcdef12:tok").toString())
    }

    @Test
    fun sessionCookieStore_v2ValidationBoundToSessIdAndClearedOnRotation() {
        CookieUtil.uid = "1001"
        SessionCookieStore.updateSessId("SESSID=sess_one")
        SessionCookieStore.acceptV2ValidationCookie(
            encodedProof = "NEC%3A414e5c9b%3Atok",
            sessId = CookieUtil.SESSID,
            uid = CookieUtil.uid,
            nowMs = 1_000L,
        )
        assertEquals(
            "NEC%3A414e5c9b%3Atok",
            SessionCookieStore.getV2ValidationCookie(nowMs = 2_000L)
        )

        val header = SessionCookieStore.buildCoolapkCookieHeader(
            isLogin = true,
            uid = "1001",
            username = "ryder",
            token = "tok",
            sessId = CookieUtil.SESSID,
            v2Validation = SessionCookieStore.getV2ValidationCookie(nowMs = 2_000L),
        )
        assertTrue(header.contains("validate=NEC%3A414e5c9b%3Atok"))

        // Rotating SESSID invalidates previous V2 validation cookie
        SessionCookieStore.updateSessId("SESSID=sess_two")
        assertNull(SessionCookieStore.getV2ValidationCookie(nowMs = 2_000L))
    }

    @Test
    fun captchaV2Interceptor_replaysOnceWithQueryParamOrCookieAndNeverLoops() {
        CookieUtil.isLogin = true
        CookieUtil.uid = "42"
        CookieUtil.SESSID = "SESSID=sess_v2"
        val seenRequests = ArrayList<Request>()
        var promptCount = 0

        val interceptor = CaptchaV2Interceptor { challenge, _ ->
            promptCount++
            challenge.formatProof("verified_token_xyz")
        }

        val dummyCall = object : Call {
            override fun request(): Request = Request.Builder().url("https://api2.coolapk.com/v6/feed/replyList").build()
            override fun execute(): Response = throw UnsupportedOperationException()
            override fun enqueue(responseCallback: okhttp3.Callback) = throw UnsupportedOperationException()
            override fun cancel() {}
            override fun isExecuted(): Boolean = false
            override fun isCanceled(): Boolean = false
            override fun timeout(): Timeout = Timeout.NONE
            override fun clone(): Call = this
        }

        val chain = object : Interceptor.Chain {
            private val initialReq = Request.Builder()
                .url("https://api2.coolapk.com/v6/feed/replyList?id=123&page=1")
                .build()

            override fun request(): Request = initialReq
            override fun proceed(request: Request): Response {
                seenRequests.add(request)
                val body = if (seenRequests.size == 1) {
                    """{"messageStatus":"err_request_captcha_v2","message":"当前访问需要验证码"}"""
                } else {
                    """{"data":[{"id":"1"}]}"""
                }
                return Response.Builder()
                    .request(request)
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body(body.toResponseBody("application/json".toMediaType()))
                    .build()
            }

            override fun connection() = null
            override fun call(): Call = dummyCall
            override fun connectTimeoutMillis() = 0
            override fun withConnectTimeout(timeout: Int, unit: java.util.concurrent.TimeUnit) = this
            override fun readTimeoutMillis() = 0
            override fun withReadTimeout(timeout: Int, unit: java.util.concurrent.TimeUnit) = this
            override fun writeTimeoutMillis() = 0
            override fun withWriteTimeout(timeout: Int, unit: java.util.concurrent.TimeUnit) = this
        }

        val finalResp = interceptor.intercept(chain)
        assertEquals(200, finalResp.code)
        assertEquals(1, promptCount)
        assertEquals(2, seenRequests.size)
        assertEquals(
            "NEC:414e5c9b:verified_token_xyz",
            seenRequests[1].url.queryParameter("_v2_post_token")
        )
    }
}
