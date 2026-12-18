package com.example.c001apk.compose.util

import android.webkit.CookieManager

/**
 * Clears Coolapk auth cookies from Android WebView without wiping unrelated site cookies
 * or calling blocking synchronous flush() on the main thread.
 */
object WebCookieCleaner {

    private val COOLAPK_COOKIE_URLS = listOf(
        "https://coolapk.com",
        "https://www.coolapk.com",
        "https://account.coolapk.com",
        "https://m.coolapk.com",
    )

    private val AUTH_COOKIE_NAMES = listOf(
        "uid",
        "username",
        "token",
        "SESSID",
    )

    fun clearCoolapkCookies() {
        runCatching {
            val cookieManager = CookieManager.getInstance()
            val expiredSuffix = "; Max-Age=0; Expires=Thu, 01 Jan 1970 00:00:00 GMT; Path=/"
            for (url in COOLAPK_COOKIE_URLS) {
                for (name in AUTH_COOKIE_NAMES) {
                    cookieManager.setCookie(url, "$name=$expiredSuffix")
                    cookieManager.setCookie(url, "$name=$expiredSuffix; Domain=.coolapk.com")
                }
            }
        }
    }
}
