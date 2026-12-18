package com.example.c001apk.compose.util

import com.example.c001apk.compose.constant.Constants

/**
 * Validates and sanitizes HTTP header values before passing them to OkHttp 4.12+,
 * which rejects non-ASCII or control characters with IllegalArgumentException.
 */
object HeaderSanitizer {

    private val coolMarketUaRegex = Regex("""\+CoolMarket/\S+""")

    fun isValidHttpHeaderValue(value: String): Boolean {
        for (i in value.indices) {
            val c = value[i]
            if (c != '\t' && c !in '\u0020'..'\u007e') {
                return false
            }
        }
        return true
    }

    fun isValidAsciiDigits(value: String): Boolean {
        if (value.isEmpty()) return false
        for (i in value.indices) {
            val c = value[i]
            if (c !in '0'..'9') return false
        }
        return true
    }

    fun sanitizeHeaderValue(value: String, fallback: String = ""): String {
        val trimmed = value.trim()
        return if (trimmed.isNotEmpty() && isValidHttpHeaderValue(trimmed)) {
            trimmed
        } else {
            fallback
        }
    }

    fun sanitizeNumericHeader(value: String, fallback: String): String {
        val trimmed = value.trim()
        return if (isValidAsciiDigits(trimmed)) trimmed else fallback
    }

    fun safeUserAgent(
        userAgent: String? = CookieUtil.userAgent,
        versionName: String = CookieUtil.versionName,
        versionCode: String = CookieUtil.versionCode,
        mode: String = Constants.MODE,
    ): String {
        return replaceCoolMarketUaSuffix(
            userAgent = userAgent.orEmpty(),
            versionName = versionName,
            versionCode = versionCode,
            mode = mode,
        )
    }

    fun replaceCoolMarketUaSuffix(
        userAgent: String,
        versionName: String,
        versionCode: String,
        mode: String = Constants.MODE,
    ): String {
        val safeUa = sanitizeHeaderValue(userAgent, fallback = defaultUserAgent(versionName, versionCode, mode))
        val safeVersionName = sanitizeHeaderValue(versionName, Constants.VERSION_NAME)
        val safeVersionCode = sanitizeNumericHeader(versionCode, Constants.VERSION_CODE)
        val expectedSuffix = "+CoolMarket/$safeVersionName-$safeVersionCode-$mode"
        return if (coolMarketUaRegex.containsMatchIn(safeUa)) {
            coolMarketUaRegex.replace(safeUa) { expectedSuffix }
        } else {
            safeUa
        }
    }

    fun defaultUserAgent(
        versionName: String = Constants.VERSION_NAME,
        versionCode: String = Constants.VERSION_CODE,
        mode: String = Constants.MODE,
    ): String {
        val safeVersionName = sanitizeHeaderValue(versionName, Constants.VERSION_NAME)
        val safeVersionCode = sanitizeNumericHeader(versionCode, Constants.VERSION_CODE)
        return "Dalvik/2.1.0 (Linux; U; Android 14; Pixel 8) +CoolMarket/$safeVersionName-$safeVersionCode-$mode"
    }
}
