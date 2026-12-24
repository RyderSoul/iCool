package com.example.c001apk.compose.util

import android.content.Context
import android.content.SharedPreferences
import com.example.c001apk.compose.constant.Constants.EMPTY_STRING

/**
 * Persists and merges Coolapk's server-issued `SESSID` session cookie across OkHttp API calls,
 * WebView pages, and cold starts so legitimate verification state is not lost between requests.
 */
object SessionCookieStore {

    private const val PREFS_NAME = "icool_session_prefs"
    private const val KEY_SESSID = "coolapk_sessid"

    @Volatile
    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        val sp = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = sp
        val saved = sp.getString(KEY_SESSID, EMPTY_STRING).orEmpty()
        val normalized = normalizeSessId(saved)
        if (normalized.isNotEmpty() && CookieUtil.SESSID.isBlank()) {
            CookieUtil.SESSID = normalized
        }
    }

    fun updateSessId(rawCookiePair: String?) {
        val normalized = normalizeSessId(rawCookiePair)
        if (normalized.isEmpty()) return
        if (CookieUtil.SESSID != normalized) {
            CookieUtil.SESSID = normalized
        }
        prefs?.edit()?.putString(KEY_SESSID, normalized)?.apply()
    }

    fun updateFromSetCookies(setCookieHeaders: List<String>) {
        val extracted = extractSessIdFromSetCookies(setCookieHeaders)
        if (extracted != null) {
            updateSessId(extracted)
        }
    }

    fun updateFromCookieHeader(cookieHeader: String?) {
        val extracted = extractSessIdFromCookieString(cookieHeader)
        if (extracted != null) {
            updateSessId(extracted)
        }
    }

    fun clearSessId() {
        CookieUtil.SESSID = EMPTY_STRING
        prefs?.edit()?.remove(KEY_SESSID)?.apply()
    }

    internal fun normalizeSessId(raw: String?): String {
        val firstPart = raw?.substringBefore(';')?.trim().orEmpty()
        if (firstPart.isEmpty()) return EMPTY_STRING
        val sanitized = HeaderSanitizer.sanitizeHeaderValue(firstPart)
        if (sanitized.isEmpty()) return EMPTY_STRING
        if (!sanitized.startsWith("SESSID=", ignoreCase = true)) return EMPTY_STRING
        val value = sanitized.substringAfter('=').trim()
        if (value.isEmpty() || value.equals("deleted", ignoreCase = true)) return EMPTY_STRING
        return "SESSID=$value"
    }

    internal fun extractSessIdFromSetCookies(setCookieHeaders: List<String>): String? {
        for (header in setCookieHeaders.asReversed()) {
            val normalized = normalizeSessId(header)
            if (normalized.isNotEmpty()) return normalized
        }
        return null
    }

    internal fun extractSessIdFromCookieString(cookieHeader: String?): String? {
        if (cookieHeader.isNullOrBlank()) return null
        for (part in cookieHeader.split(';')) {
            val normalized = normalizeSessId(part)
            if (normalized.isNotEmpty()) return normalized
        }
        return null
    }

    internal fun buildCoolapkCookieHeader(
        isLogin: Boolean,
        uid: String,
        username: String,
        token: String,
        sessId: String,
    ): String {
        val parts = ArrayList<String>(4)
        val safeSessId = normalizeSessId(sessId)
        if (safeSessId.isNotEmpty()) {
            parts.add(safeSessId)
        }
        if (isLogin) {
            val safeUid = HeaderSanitizer.sanitizeHeaderValue(uid)
            val safeUsername = HeaderSanitizer.sanitizeHeaderValue(username)
            val safeToken = HeaderSanitizer.sanitizeHeaderValue(token)
            parts.add("uid=$safeUid")
            parts.add("username=$safeUsername")
            parts.add("token=$safeToken")
        }
        return parts.joinToString("; ")
    }
}
