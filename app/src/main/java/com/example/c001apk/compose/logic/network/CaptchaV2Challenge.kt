package com.example.c001apk.compose.logic.network

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import java.net.URLEncoder

/**
 * Redacted wrapper for a user-completed V2 captcha proof so raw validation tokens
 * never leak into logs, intents, or stack traces.
 */
class CaptchaV2Proof(proof: String) {
    val encoded: String = URLEncoder.encode(proof, "UTF-8")

    override fun toString(): String = "CaptchaV2Proof(redacted)"
}

/**
 * Parsed Coolapk `err_request_captcha_v2` challenge metadata.
 *
 * Protocol contract referenced from open-source Coolapk clients
 * (`daimiaopeng/coolapk-desktop` [MIT] and `KiritoXDone/c001apk` [AGPL-3.0]).
 */
data class CaptchaV2Challenge(
    val captchaId: String,
    val captchaField: String,
) {
    fun formatProof(validate: String): String? {
        val valid = validate.isNotEmpty() &&
            validate.length <= 8192 &&
            validate.none { ch -> ch.isWhitespace() || ch.code < 32 }
        if (!valid) return null
        return "NEC:${captchaId.take(8)}:$validate"
    }

    companion object {
        const val DEFAULT_COOLAPK_CAPTCHA_ID = "414e5c9b866a03db03f860a1a9101672"
        const val DEFAULT_CAPTCHA_FIELD = "_v2_post_token"

        private val CAPTCHA_ID_REGEX = Regex("^[a-zA-Z0-9]{16,64}$")
        private val CAPTCHA_FIELD_REGEX = Regex("^_[a-zA-Z0-9_]{1,63}$")

        fun fromJson(body: JsonObject?): CaptchaV2Challenge? {
            if (body == null) return null
            val messageStatus = body.get("messageStatus")
                ?.takeIf { it.isJsonPrimitive }
                ?.asString
            val error = body.get("error")
                ?.takeIf { it.isJsonPrimitive }
                ?.asString
            val isV2 = messageStatus.equals("err_request_captcha_v2", ignoreCase = true) ||
                error.equals("err_request_captcha_v2", ignoreCase = true)
            if (!isV2) return null

            val rawExtra = body.get("messageExtra") ?: body.get("extra")
            val extra = runCatching {
                when {
                    rawExtra?.isJsonObject == true -> rawExtra.asJsonObject
                    rawExtra?.isJsonPrimitive == true ->
                        JsonParser.parseString(rawExtra.asString).asJsonObject
                    else -> body
                }
            }.getOrDefault(body)

            val rawId = runCatching {
                extra.get("captchaId")?.takeIf { it.isJsonPrimitive }?.asString
            }.getOrNull()
            val rawField = runCatching {
                extra.get("captchaField")?.takeIf { it.isJsonPrimitive }?.asString
            }.getOrNull()

            val resolvedId = rawId?.takeIf { CAPTCHA_ID_REGEX.matches(it) }
                ?: DEFAULT_COOLAPK_CAPTCHA_ID
            val resolvedField = rawField
                ?.takeIf { it.isBlank() || CAPTCHA_FIELD_REGEX.matches(it.trim()) }
                ?.trim()
                ?: DEFAULT_CAPTCHA_FIELD

            return CaptchaV2Challenge(
                captchaId = resolvedId,
                captchaField = resolvedField,
            )
        }
    }
}

/** Marker tag to opt an OkHttp request out of interactive V2 captcha interception. */
object SkipCaptchaV2
