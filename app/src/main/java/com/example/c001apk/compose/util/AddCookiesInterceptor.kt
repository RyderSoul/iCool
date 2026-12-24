package com.example.c001apk.compose.util

import com.example.c001apk.compose.constant.Constants.API_VERSION
import com.example.c001apk.compose.constant.Constants.APP_ID
import com.example.c001apk.compose.constant.Constants.CHANNEL
import com.example.c001apk.compose.constant.Constants.LOCALE
import com.example.c001apk.compose.constant.Constants.MODE
import com.example.c001apk.compose.constant.Constants.REQUEST_WITH
import com.example.c001apk.compose.constant.Constants.VERSION_CODE
import com.example.c001apk.compose.constant.Constants.VERSION_NAME
import com.example.c001apk.compose.logic.network.CaptchaV2Proof
import com.example.c001apk.compose.util.CookieUtil.SESSID
import com.example.c001apk.compose.util.TokenDeviceUtils.getTokenV2
import okhttp3.Interceptor
import okhttp3.MultipartBody
import okhttp3.Request
import okhttp3.Response
import java.io.IOException

/**
 * Created by bggRGjQaUbCoE on 2024/6/3
 */
object AddCookiesInterceptor : Interceptor {

    @Throws(IOException::class)
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val builder: Request.Builder = original.newBuilder()
        val host = original.url.host
        val safeVersionName = HeaderSanitizer.sanitizeHeaderValue(CookieUtil.versionName, VERSION_NAME)
        val safeVersionCode = HeaderSanitizer.sanitizeNumericHeader(CookieUtil.versionCode, VERSION_CODE)
        val safeApiVersion = HeaderSanitizer.sanitizeNumericHeader(CookieUtil.apiVersion, API_VERSION)
        val safeSdkInt = HeaderSanitizer.sanitizeNumericHeader(CookieUtil.sdkInt, "33")
        val normalizedUa = HeaderSanitizer.safeUserAgent(
            userAgent = CookieUtil.userAgent,
            versionName = safeVersionName,
            versionCode = safeVersionCode,
            mode = MODE,
        )
        if (host != "coolapk.com" && !host.endsWith(".coolapk.com")) {
            return chain.proceed(builder.header("User-Agent", normalizedUa).build())
        }
        val deviceCode = HeaderSanitizer.sanitizeHeaderValue(CookieUtil.xAppDevice)
        val token = HeaderSanitizer.sanitizeHeaderValue(deviceCode.getTokenV2())
        builder.apply {
            header("User-Agent", normalizedUa)
            header("X-Requested-With", REQUEST_WITH)
            header("X-Sdk-Int", safeSdkInt)
            header("X-Sdk-Locale", LOCALE)
            header("X-App-Id", APP_ID)
            header("X-App-Token", token)
            header("X-App-Version", safeVersionName)
            header("X-App-Code", safeVersionCode)
            header("X-Api-Version", safeApiVersion)
            header("X-App-Device", deviceCode)
            header("X-Dark-Mode", if (CookieUtil.isDarkMode) "1" else "0")
            header("X-App-Channel", CHANNEL)
            header("X-App-Mode", MODE)
            header("X-App-Supported", safeVersionCode)
            if (original.body !is MultipartBody && original.header("Content-Type") == null) {
                header("Content-Type", "application/x-www-form-urlencoded")
            }
            val v2Validation = original.tag(CaptchaV2Proof::class.java)?.encoded
                ?: SessionCookieStore.getV2ValidationCookie()
            val cookieHeader = SessionCookieStore.buildCoolapkCookieHeader(
                isLogin = CookieUtil.isLogin,
                uid = CookieUtil.uid,
                username = CookieUtil.username,
                token = CookieUtil.token,
                sessId = SESSID,
                v2Validation = v2Validation,
            )
            if (cookieHeader.isNotEmpty()) {
                header("Cookie", cookieHeader)
            }
        }
        val finalRequest = builder.build().withReplyApiCompatibility()
        val shouldLogDiag = CaptchaDiagLog.isDiagEndpoint(finalRequest.url.encodedPath)
        val beforeSessTag = if (shouldLogDiag) CaptchaDiagLog.sessTag(SESSID) else ""
        val sentExtraKeys = if (shouldLogDiag) {
            SessionCookieStore.snapshotExtraCookies().map { it.first }
        } else {
            emptyList()
        }
        val hasV2Cookie = if (shouldLogDiag) {
            original.tag(CaptchaV2Proof::class.java) != null ||
                SessionCookieStore.getV2ValidationCookie() != null
        } else {
            false
        }
        val response = chain.proceed(finalRequest)
        val recvCookieKeys = captureCoolapkResponseCookies(response)
        if (shouldLogDiag) {
            CaptchaDiagLog.i(
                "http path=${finalRequest.url.encodedPath} host=${finalRequest.url.host} code=${response.code} " +
                    "ver=${finalRequest.header("X-App-Version")}/${finalRequest.header("X-App-Code")}/api${finalRequest.header("X-Api-Version")} " +
                    "login=${CookieUtil.isLogin} szlm=${CookieUtil.szlmId.isNotBlank()} v2Cookie=$hasV2Cookie " +
                    "sess=$beforeSessTag->${CaptchaDiagLog.sessTag(SESSID)} " +
                    "sentExtra=$sentExtraKeys recvSetCookie=$recvCookieKeys"
            )
        }
        return response
    }

    private fun captureCoolapkResponseCookies(response: Response): List<String> {
        val chainResponses = ArrayList<Response>(2)
        var cursor: Response? = response
        while (cursor != null) {
            chainResponses.add(cursor)
            cursor = cursor.priorResponse
        }
        val observedKeys = ArrayList<String>()
        for (resp in chainResponses.asReversed()) {
            val respHost = resp.request.url.host
            if (respHost == "coolapk.com" || respHost.endsWith(".coolapk.com")) {
                val headers = resp.headers("Set-Cookie")
                headers.forEach { raw ->
                    SessionCookieStore.parseSetCookiePair(raw)?.let { parsed ->
                        observedKeys.add(if (parsed.isExpired) "${parsed.name}(exp)" else parsed.name)
                    }
                }
                SessionCookieStore.updateFromSetCookies(headers)
            }
        }
        return observedKeys
    }
}