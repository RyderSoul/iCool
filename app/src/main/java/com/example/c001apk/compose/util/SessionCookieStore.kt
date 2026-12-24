package com.example.c001apk.compose.util

import android.content.Context
import android.content.SharedPreferences
import com.example.c001apk.compose.constant.Constants.EMPTY_STRING
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

/**
 * Persists and merges Coolapk's server-issued session cookies (`SESSID` and auxiliary `.coolapk.com`
 * session cookies) across OkHttp API calls, WebView pages, and cold starts so legitimate
 * verification state is not lost between requests.
 */
object SessionCookieStore {

    private const val PREFS_NAME = "icool_session_prefs"
    private const val KEY_SESSID = "coolapk_sessid"
    private const val KEY_V2_VALIDATION = "coolapk_v2_validation"
    private const val KEY_V2_VALIDATION_SESS = "coolapk_v2_validation_sess"
    private const val KEY_V2_VALIDATION_UID = "coolapk_v2_validation_uid"
    private const val KEY_V2_VALIDATION_EXPIRES = "coolapk_v2_validation_expires"
    private const val V2_VALIDATION_TTL_MS = 24L * 60L * 60L * 1000L

    private val AUTH_MANAGED_COOKIE_NAMES = setOf("uid", "username", "token", "validate")
    private val COOKIE_NAME_REGEX = Regex("^[A-Za-z0-9_.-]+$")

    @Volatile
    private var prefs: SharedPreferences? = null

    @Volatile
    private var v2ValidationCookie: String = EMPTY_STRING

    @Volatile
    private var v2ValidationSess: String = EMPTY_STRING

    @Volatile
    private var v2ValidationUid: String = EMPTY_STRING

    @Volatile
    private var v2ValidationExpiresAtMs: Long = 0L

    private val extraSessionCookies = ConcurrentHashMap<String, String>()

    fun init(context: Context) {
        val sp = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = sp
        val saved = sp.getString(KEY_SESSID, EMPTY_STRING).orEmpty()
        val normalized = normalizeSessId(saved)
        if (normalized.isNotEmpty() && CookieUtil.SESSID.isBlank()) {
            CookieUtil.SESSID = normalized
        }
        v2ValidationCookie = HeaderSanitizer.sanitizeHeaderValue(
            sp.getString(KEY_V2_VALIDATION, EMPTY_STRING).orEmpty()
        )
        v2ValidationSess = normalizeSessId(sp.getString(KEY_V2_VALIDATION_SESS, EMPTY_STRING))
        v2ValidationUid = sp.getString(KEY_V2_VALIDATION_UID, EMPTY_STRING).orEmpty()
        v2ValidationExpiresAtMs = sp.getLong(KEY_V2_VALIDATION_EXPIRES, 0L)
    }

    fun updateSessId(rawCookiePair: String?) {
        val normalized = normalizeSessId(rawCookiePair)
        if (normalized.isEmpty()) return
        val previous = normalizeSessId(CookieUtil.SESSID)
        if (previous.isNotEmpty() && previous != normalized) {
            clearV2ValidationCookie()
        }
        if (CookieUtil.SESSID != normalized) {
            CookieUtil.SESSID = normalized
        }
        prefs?.edit()?.putString(KEY_SESSID, normalized)?.apply()
    }

    fun getV2ValidationCookie(
        sessId: String = CookieUtil.SESSID,
        uid: String = CookieUtil.uid,
        nowMs: Long = System.currentTimeMillis(),
    ): String? {
        val cookie = v2ValidationCookie
        if (cookie.isEmpty()) return null
        val currentSess = normalizeSessId(sessId)
        if (v2ValidationExpiresAtMs <= nowMs) return null
        if (v2ValidationSess != currentSess || v2ValidationUid != uid) return null
        return cookie
    }

    fun acceptV2ValidationCookie(
        encodedProof: String,
        sessId: String = CookieUtil.SESSID,
        uid: String = CookieUtil.uid,
        nowMs: Long = System.currentTimeMillis(),
    ) {
        val safeProof = HeaderSanitizer.sanitizeHeaderValue(encodedProof)
        val safeSess = normalizeSessId(sessId)
        if (safeProof.isEmpty()) return
        val expiresAt = nowMs + V2_VALIDATION_TTL_MS
        v2ValidationCookie = safeProof
        v2ValidationSess = safeSess
        v2ValidationUid = uid
        v2ValidationExpiresAtMs = expiresAt
        prefs?.edit()
            ?.putString(KEY_V2_VALIDATION, safeProof)
            ?.putString(KEY_V2_VALIDATION_SESS, safeSess)
            ?.putString(KEY_V2_VALIDATION_UID, uid)
            ?.putLong(KEY_V2_VALIDATION_EXPIRES, expiresAt)
            ?.apply()
    }

    fun clearV2ValidationCookie() {
        v2ValidationCookie = EMPTY_STRING
        v2ValidationSess = EMPTY_STRING
        v2ValidationUid = EMPTY_STRING
        v2ValidationExpiresAtMs = 0L
        prefs?.edit()
            ?.remove(KEY_V2_VALIDATION)
            ?.remove(KEY_V2_VALIDATION_SESS)
            ?.remove(KEY_V2_VALIDATION_UID)
            ?.remove(KEY_V2_VALIDATION_EXPIRES)
            ?.apply()
    }

    fun updateFromSetCookies(setCookieHeaders: List<String>) {
        for (header in setCookieHeaders) {
            val parsed = parseSetCookiePair(header) ?: continue
            val (name, value, isExpired) = parsed
            val lowerName = name.lowercase(Locale.US)
            if (lowerName in AUTH_MANAGED_COOKIE_NAMES) continue
            if (lowerName == "sessid") {
                if (!isExpired && value.isNotEmpty()) {
                    updateSessId("SESSID=$value")
                }
            } else {
                if (isExpired || value.isEmpty()) {
                    extraSessionCookies.remove(name)
                } else {
                    extraSessionCookies[name] = value
                }
            }
        }
    }

    fun updateFromCookieHeader(cookieHeader: String?) {
        if (cookieHeader.isNullOrBlank()) return
        for (part in cookieHeader.split(';')) {
            val trimmed = part.trim()
            val eqIdx = trimmed.indexOf('=')
            if (eqIdx <= 0) continue
            val name = HeaderSanitizer.sanitizeHeaderValue(trimmed.substring(0, eqIdx).trim())
            val value = HeaderSanitizer.sanitizeHeaderValue(trimmed.substring(eqIdx + 1).trim())
            if (name.isEmpty() || !COOKIE_NAME_REGEX.matches(name)) continue
            val lowerName = name.lowercase(Locale.US)
            if (lowerName in AUTH_MANAGED_COOKIE_NAMES) continue
            if (lowerName == "sessid") {
                if (value.isNotEmpty() && !value.equals("deleted", ignoreCase = true)) {
                    updateSessId("SESSID=$value")
                }
            } else if (value.isNotEmpty() && !value.equals("deleted", ignoreCase = true)) {
                extraSessionCookies[name] = value
            }
        }
    }

    fun snapshotExtraCookies(): List<Pair<String, String>> {
        return extraSessionCookies.entries
            .map { it.key to it.value }
            .sortedBy { it.first }
    }

    fun clearSessId() {
        CookieUtil.SESSID = EMPTY_STRING
        extraSessionCookies.clear()
        clearV2ValidationCookie()
        prefs?.edit()?.remove(KEY_SESSID)?.apply()
    }

    internal data class ParsedSetCookie(
        val name: String,
        val value: String,
        val isExpired: Boolean,
    )

    internal fun parseSetCookiePair(rawSetCookie: String?): ParsedSetCookie? {
        if (rawSetCookie.isNullOrBlank()) return null
        val segments = rawSetCookie.split(';')
        val firstPart = segments.firstOrNull()?.trim().orEmpty()
        val eqIdx = firstPart.indexOf('=')
        if (eqIdx <= 0) return null
        val name = HeaderSanitizer.sanitizeHeaderValue(firstPart.substring(0, eqIdx).trim())
        val value = HeaderSanitizer.sanitizeHeaderValue(firstPart.substring(eqIdx + 1).trim())
        if (name.isEmpty() || !COOKIE_NAME_REGEX.matches(name)) return null
        val hasMaxAgeZero = segments.drop(1).any { attr ->
            val trimmed = attr.trim()
            trimmed.startsWith("Max-Age=", ignoreCase = true) &&
                (trimmed.substringAfter('=').trim().toLongOrNull() ?: 1L) <= 0L
        }
        val isExpired = hasMaxAgeZero || value.equals("deleted", ignoreCase = true)
        return ParsedSetCookie(name = name, value = value, isExpired = isExpired)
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
        extraCookies: Map<String, String> = extraSessionCookies,
        v2Validation: String? = null,
    ): String {
        val parts = ArrayList<String>(5 + extraCookies.size)
        val safeSessId = normalizeSessId(sessId)
        if (safeSessId.isNotEmpty()) {
            parts.add(safeSessId)
        }
        extraCookies.entries
            .sortedBy { it.key }
            .forEach { (rawName, rawValue) ->
                val name = HeaderSanitizer.sanitizeHeaderValue(rawName)
                val value = HeaderSanitizer.sanitizeHeaderValue(rawValue)
                val lower = name.lowercase(Locale.US)
                if (
                    name.isNotEmpty() &&
                    value.isNotEmpty() &&
                    COOKIE_NAME_REGEX.matches(name) &&
                    lower != "sessid" &&
                    lower !in AUTH_MANAGED_COOKIE_NAMES
                ) {
                    parts.add("$name=$value")
                }
            }
        if (isLogin) {
            val safeUid = HeaderSanitizer.sanitizeHeaderValue(uid)
            val safeUsername = HeaderSanitizer.sanitizeHeaderValue(username)
            val safeToken = HeaderSanitizer.sanitizeHeaderValue(token)
            parts.add("uid=$safeUid")
            parts.add("username=$safeUsername")
            parts.add("token=$safeToken")
        }
        val safeValidation = HeaderSanitizer.sanitizeHeaderValue(v2Validation.orEmpty())
        if (safeValidation.isNotEmpty()) {
            parts.add("validate=$safeValidation")
        }
        return parts.joinToString("; ")
    }
}
