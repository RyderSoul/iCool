package com.example.c001apk.compose.logic.network

import com.example.c001apk.compose.util.CaptchaDiagLog
import com.example.c001apk.compose.util.CookieUtil
import com.example.c001apk.compose.util.SessionCookieStore
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonToken
import okhttp3.FormBody
import okhttp3.Interceptor
import okhttp3.MultipartBody
import okhttp3.Request
import okhttp3.Response

/**
 * Application interceptor placed outside [com.example.c001apk.compose.util.AddCookiesInterceptor].
 *
 * When a Coolapk API response returns `err_request_captcha_v2`, prompts the user to complete
 * the official NetEase Yidun interactive verification widget via [CaptchaV2Coordinator], then
 * replays the blocked request at most once with the verified proof attached either via the
 * server-specified field (default `_v2_post_token`) or via a session-scoped `validate` cookie.
 */
class CaptchaV2Interceptor(
    private val requestProof: (CaptchaV2Challenge, () -> Boolean) -> String? =
        CaptchaV2Coordinator::request,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (!isCoolapkApiHost(request.url.host) || request.tag(SkipCaptchaV2::class.java) != null) {
            return chain.proceed(request)
        }

        val epochAtStart = CaptchaV2Coordinator.epoch.get()
        val sentValidation = SessionCookieStore.getV2ValidationCookie()
        val response = chain.proceed(request)

        if (
            !isCoolapkApiHost(response.request.url.host) ||
            response.body?.contentType()?.subtype.equals("event-stream", ignoreCase = true)
        ) {
            return response
        }

        if (!isCaptchaV2Response(response)) {
            return response
        }

        val jsonBody = peekJsonObject(response)
        val challenge = CaptchaV2Challenge.fromJson(jsonBody) ?: return response
        val hasExtra = jsonBody?.has("messageExtra") == true || jsonBody?.has("extra") == true
        CaptchaDiagLog.i(
            "v2_challenge path=${request.url.encodedPath} host=${request.url.host} " +
                "field='${challenge.captchaField}' idPrefix=${challenge.captchaId.take(8)} " +
                "hasExtra=$hasExtra keys=${jsonBody?.keySet()}"
        )

        // If another concurrent request just refreshed a session-wide cookie validation, reuse it once.
        val currentValidation = SessionCookieStore.getV2ValidationCookie()
        if (
            challenge.captchaField.isEmpty() &&
            currentValidation != null &&
            currentValidation != sentValidation
        ) {
            CaptchaDiagLog.i("v2_reuse_cookie path=${request.url.encodedPath}")
            response.close()
            return chain.proceed(request)
        }

        if (epochAtStart != CaptchaV2Coordinator.epoch.get()) {
            return response
        }

        val sessIdBefore = CookieUtil.SESSID
        val uidBefore = CookieUtil.uid
        if (challenge.captchaField.isEmpty()) {
            SessionCookieStore.clearV2ValidationCookie()
        }

        val proof = requestProof(challenge) { !chain.call().isCanceled() }
        if (proof == null || chain.call().isCanceled()) {
            CaptchaDiagLog.i("v2_cancelled path=${request.url.encodedPath}")
            return response
        }

        val retryRequest = buildRetryRequest(request, challenge, proof) ?: return response

        // Strictly a single replay after user verification; never loops.
        response.close()
        val verified = chain.proceed(retryRequest)
        val verifiedBody = peekJsonObject(verified)
        val accepted = verified.isSuccessful && isAcceptedResponse(verifiedBody)
        val postMsgStatus = runCatching {
            verifiedBody?.get("messageStatus")?.takeIf { it.isJsonPrimitive }?.asString
        }.getOrNull()
        CaptchaDiagLog.i(
            "v2_replay path=${request.url.encodedPath} http=${verified.code} " +
                "field='${challenge.captchaField}' accepted=$accepted msgStatus=$postMsgStatus"
        )

        if (challenge.captchaField.isEmpty()) {
            if (accepted && CookieUtil.uid == uidBefore) {
                val activeSess = CookieUtil.SESSID.ifBlank { sessIdBefore }
                SessionCookieStore.acceptV2ValidationCookie(
                    encodedProof = CaptchaV2Proof(proof).encoded,
                    sessId = activeSess,
                    uid = uidBefore,
                )
            } else {
                SessionCookieStore.clearV2ValidationCookie()
            }
        }
        return verified
    }

    internal fun buildRetryRequest(
        original: Request,
        challenge: CaptchaV2Challenge,
        proof: String,
    ): Request? {
        val builder = original.newBuilder()
        if (challenge.captchaField.isEmpty()) {
            builder.tag(CaptchaV2Proof::class.java, CaptchaV2Proof(proof))
            return builder.build()
        }

        return when (val body = original.body) {
            is FormBody -> {
                val form = FormBody.Builder()
                for (i in 0 until body.size) {
                    if (body.name(i) != challenge.captchaField) {
                        form.addEncoded(body.encodedName(i), body.encodedValue(i))
                    }
                }
                form.add(challenge.captchaField, proof)
                builder.method(original.method, form.build()).build()
            }

            is MultipartBody -> {
                if (body.isOneShot()) return null
                val multipart = MultipartBody.Builder().setType(body.type)
                body.parts
                    .filterNot { part ->
                        part.headers?.get("Content-Disposition")
                            ?.contains("name=\"${challenge.captchaField}\"") == true
                    }
                    .forEach(multipart::addPart)
                multipart.addFormDataPart(challenge.captchaField, proof)
                builder.method(original.method, multipart.build()).build()
            }

            else -> {
                val nextUrl = original.url.newBuilder()
                    .setQueryParameter(challenge.captchaField, proof)
                    .build()
                builder.url(nextUrl).build()
            }
        }
    }

    companion object {
        private const val PEEK_LIMIT_BYTES = 1024L * 1024L

        internal fun isCoolapkApiHost(host: String): Boolean {
            return host.equals("api.coolapk.com", ignoreCase = true) ||
                host.equals("api2.coolapk.com", ignoreCase = true)
        }

        internal fun isCaptchaV2Response(response: Response): Boolean = runCatching {
            val contentType = response.body?.contentType()
            if (contentType != null && contentType.type != "application" && contentType.type != "text") {
                return@runCatching false
            }
            response.peekBody(PEEK_LIMIT_BYTES).charStream().use { stream ->
                val reader = JsonReader(stream)
                reader.isLenient = true
                if (reader.peek() != JsonToken.BEGIN_OBJECT) return@runCatching false
                var matched = false
                reader.beginObject()
                while (reader.hasNext()) {
                    val name = reader.nextName()
                    if ((name == "messageStatus" || name == "error") && reader.peek() == JsonToken.STRING) {
                        if (reader.nextString().equals("err_request_captcha_v2", ignoreCase = true)) {
                            matched = true
                        }
                    } else {
                        reader.skipValue()
                    }
                }
                reader.endObject()
                reader.isLenient = false
                matched && reader.peek() == JsonToken.END_DOCUMENT
            }
        }.getOrDefault(false)

        private fun peekJsonObject(response: Response): JsonObject? = runCatching {
            JsonParser.parseString(response.peekBody(PEEK_LIMIT_BYTES).string()).asJsonObject
        }.getOrNull()

        internal fun isAcceptedResponse(body: JsonObject?): Boolean {
            if (body == null || !body.has("data")) return false
            val msgStatus = runCatching {
                body.get("messageStatus")?.takeIf { it.isJsonPrimitive }?.asString
            }.getOrNull()
            if (msgStatus?.startsWith("err_", ignoreCase = true) == true) return false
            val status = runCatching {
                body.get("status")?.takeIf { it.isJsonPrimitive }?.asInt
            }.getOrNull()
            if (status != null && status != 0 && status != 1) return false
            val code = runCatching {
                body.get("code")?.takeIf { it.isJsonPrimitive }?.asInt
            }.getOrNull()
            if (code != null && code != 0 && code != 1 && code != 200) return false
            val error = body.get("error")
            if (error != null && !error.isJsonNull) {
                val errText = error.toString()
                if (errText !in setOf("0", "false", "\"\"")) return false
            }
            return true
        }
    }
}
