package com.example.c001apk.compose.logic.model

import com.example.c001apk.compose.logic.repository.NetworkRepo
import com.example.c001apk.compose.ui.blacklist.BlackListViewModel
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GsonModelsAndAdaptersTest {

    private val gson = Gson()

    @Test
    fun captchaStringErrorAndMessageStatus_deserializeWithoutNumberFormatException() {
        val captchaJson = """
            {
              "status": -1,
              "error": "err_request_captcha_v2",
              "messageStatus": "err_request_captcha_v2",
              "message": "需要图形验证码",
              "data": null
            }
        """.trimIndent()

        val homeFeed = gson.fromJson(captchaJson, HomeFeedResponse::class.java)
        assertEquals("err_request_captcha_v2", homeFeed.error)
        assertEquals("err_request_captcha_v2", homeFeed.messageStatus)

        val totalReply = gson.fromJson(captchaJson, TotalReplyResponse::class.java)
        assertEquals("err_request_captcha_v2", totalReply.error)

        val likeResp = gson.fromJson(captchaJson, LikeResponse::class.java)
        assertEquals("err_request_captcha_v2", likeResp.error)
        assertNull(likeResp.data)

        val createResp = gson.fromJson(captchaJson, CreateFeedResponse::class.java)
        assertEquals("err_request_captcha_v2", createResp.error)

        val loadUrl = gson.fromJson(captchaJson, LoadUrlResponse::class.java)
        assertEquals("err_request_captcha_v2", loadUrl.error)

        val ossResp = gson.fromJson(captchaJson, OSSUploadPrepareResponse::class.java)
        assertEquals("err_request_captcha_v2", ossResp.error)

        val loginResp = gson.fromJson(captchaJson, LoginResponse::class.java)
        assertEquals("err_request_captcha_v2", loginResp.messageStatus)
    }

    @Test
    fun numericErrorAndMessageStatus_stillDeserializeAsStrings() {
        val numericJson = """{"status": 1, "error": 0, "messageStatus": 200, "data": []}"""
        val homeFeed = gson.fromJson(numericJson, HomeFeedResponse::class.java)
        assertEquals("0", homeFeed.error)
        assertEquals("200", homeFeed.messageStatus)
    }

    @Test
    fun mapServerError_handlesCaptchaCodesGracefully() {
        assertTrue(NetworkRepo.isCaptchaError("err_request_captcha_v2", null))
        assertTrue(NetworkRepo.isCaptchaError(null, "err_request_captcha"))
        assertFalse(NetworkRepo.isCaptchaError("0", "0"))

        val loggedOutMsg = NetworkRepo.mapServerError(
            error = "err_request_captcha_v2",
            messageStatus = "err_request_captcha_v2",
            message = "captcha",
            isLoggedIn = false,
        )
        assertTrue(loggedOutMsg.contains("SZLM ID"))
        assertTrue(loggedOutMsg.contains("登录"))

        val loggedInMsg = NetworkRepo.mapServerError(
            error = "err_request_captcha_v2",
            messageStatus = null,
            message = null,
            isLoggedIn = true,
        )
        assertTrue(loggedInMsg.contains("SZLM ID"))
    }

    @Test
    fun feedAdapterAndLikeAdapter_handleNumberStringObjectNullAndUnexpectedArray() {
        val feedWithInt = gson.fromJson("""{"feed": 1234567890123}""", HomeFeedResponse.Data::class.java)
        assertEquals("1234567890123", feedWithInt.feed?.id)

        val feedWithObj = gson.fromJson(
            """{"feed": {"id": "42", "username": "cool"}}""",
            HomeFeedResponse.Data::class.java
        )
        assertEquals("42", feedWithObj.feed?.id)
        assertEquals("cool", feedWithObj.feed?.username)

        val feedWithNull = gson.fromJson("""{"feed": null}""", HomeFeedResponse.Data::class.java)
        assertNull(feedWithNull.feed)

        val feedWithArray = gson.fromJson("""{"feed": []}""", HomeFeedResponse.Data::class.java)
        assertNull(feedWithArray.feed)

        val likeWithNum = gson.fromJson("""{"data": 99}""", LikeResponse::class.java)
        assertEquals("99", likeWithNum.data?.count)

        val likeWithStr = gson.fromJson("""{"data": "删除成功"}""", LikeResponse::class.java)
        assertEquals("删除成功", likeWithStr.data?.count)

        val likeWithObj = gson.fromJson("""{"data": {"count": "12", "follow": 1}}""", LikeResponse::class.java)
        assertEquals("12", likeWithObj.data?.count)
        assertEquals(1, likeWithObj.data?.follow)

        val likeWithArray = gson.fromJson("""{"data": []}""", LikeResponse::class.java)
        assertNull(likeWithArray.data)
    }

    @Test
    fun blackListImportParser_handlesValidNullAndMalformedJsonSafely() {
        val ok = BlackListViewModel.parseImportJsonStatic("""[" 123 ", "456", "", null, "123"]""")
        assertTrue(ok.isSuccess)
        assertEquals(listOf("123", "456"), ok.getOrThrow())

        val nullJson = BlackListViewModel.parseImportJsonStatic("null")
        assertTrue(nullJson.isFailure)

        val brokenJson = BlackListViewModel.parseImportJsonStatic("{not an array}")
        assertTrue(brokenJson.isFailure)
    }
}
