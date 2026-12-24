package com.example.c001apk.compose.util

import android.util.Log

/**
 * Privacy-safe diagnostics for troubleshooting Coolapk captcha & session cookie flows via
 * `adb logcat -s iCoolCaptcha`. Never logs auth tokens, uid, username, raw SESSID/cookie values,
 * or user-entered captcha codes.
 */
object CaptchaDiagLog {

    const val TAG = "iCoolCaptcha"

    private val SENSITIVE_JSON_FIELD_REGEX = Regex(
        pattern = """"(token|sessid|cookie|password|secret|authorization|uid|username)"\s*:\s*"[^"]*"""",
        option = RegexOption.IGNORE_CASE,
    )

    fun i(message: String) {
        runCatching { Log.i(TAG, message) }
    }

    fun isDiagEndpoint(encodedPath: String): Boolean {
        return encodedPath == "/v6/feed/replyList" ||
            encodedPath == "/v6/feed/detail" ||
            encodedPath == "/v6/feed/reply" ||
            encodedPath == "/v6/account/captchaImage" ||
            encodedPath == "/v6/account/requestValidate"
    }

    fun sessTag(rawSessId: String?): String {
        val value = SessionCookieStore.normalizeSessId(rawSessId).substringAfter('=', "")
        if (value.isEmpty()) return "empty"
        val hashHex = (value.hashCode().toLong() and 0xFFFFL).toString(16).padStart(4, '0')
        return "len=${value.length}#$hashHex"
    }

    fun sanitizeBodySnippet(raw: String?, maxLen: Int = 220): String {
        if (raw == null) return "<null>"
        val collapsed = raw.replace('\r', ' ').replace('\n', ' ').trim()
        if (collapsed.isEmpty()) return "<empty>"
        val redacted = SENSITIVE_JSON_FIELD_REGEX.replace(collapsed) { match ->
            "\"${match.groupValues[1]}\":\"<redacted>\""
        }
        return if (redacted.length > maxLen) redacted.take(maxLen) + "..." else redacted
    }
}
