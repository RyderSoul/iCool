package com.example.c001apk.compose.util

import com.example.c001apk.compose.constant.Constants.API_VERSION
import com.example.c001apk.compose.constant.Constants.APP_ID
import com.example.c001apk.compose.constant.Constants.CHANNEL
import com.example.c001apk.compose.constant.Constants.LOCALE
import com.example.c001apk.compose.constant.Constants.MODE
import com.example.c001apk.compose.constant.Constants.REQUEST_WITH
import com.example.c001apk.compose.constant.Constants.VERSION_CODE
import com.example.c001apk.compose.constant.Constants.VERSION_NAME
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
            if (CookieUtil.isLogin) {
                val safeUid = HeaderSanitizer.sanitizeHeaderValue(CookieUtil.uid)
                val safeUsername = HeaderSanitizer.sanitizeHeaderValue(CookieUtil.username)
                val safeToken = HeaderSanitizer.sanitizeHeaderValue(CookieUtil.token)
                header(
                    "Cookie",
                    "uid=$safeUid; username=$safeUsername; token=$safeToken"
                )
            } else {
                header("Cookie", HeaderSanitizer.sanitizeHeaderValue(SESSID))
            }
        }
        return chain.proceed(builder.build().withReplyApiCompatibility())
    }
}