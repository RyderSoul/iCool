package com.example.c001apk.compose.util

import com.example.c001apk.compose.constant.Constants.MODE
import okhttp3.FormBody
import okhttp3.Request

private const val REPLY_COMPAT_VERSION_NAME = "16.7.5"
private const val REPLY_COMPAT_VERSION_CODE = 2612081L
private const val REPLY_COMPAT_API_VERSION = 16
private val coolMarketUaPattern = Regex("""\+CoolMarket/\S+""")

/**
 * Aligns request version headers exclusively for endpoints that enforce Coolapk's newer v6
 * client-version check (currently `/v6/feed/replyList` and private feed submission), while
 * keeping general feed/topic/product requests on the stable baseline API version.
 */
internal fun Request.withReplyApiCompatibility(): Request {
    if (url.host !in setOf("api.coolapk.com", "api2.coolapk.com")) return this

    val isReplyEndpoint = url.encodedPath == "/v6/feed/replyList"
    val isPrivateCreateFeed = method == "POST" &&
        url.encodedPath == "/v6/feed/createFeed" &&
        (body as? FormBody)?.let { form ->
            (0 until form.size).any { i ->
                val name = form.name(i)
                val value = form.value(i)
                (name == "status" && value == "-1") ||
                    (name == "publish_status" && value == "1")
            }
        } == true

    if (!isReplyEndpoint && !isPrivateCreateFeed) return this

    return newBuilder().apply {
        val currentCode = header("X-App-Code")?.toLongOrNull() ?: 0L
        if (currentCode < REPLY_COMPAT_VERSION_CODE) {
            header("X-App-Version", REPLY_COMPAT_VERSION_NAME)
            header("X-App-Code", REPLY_COMPAT_VERSION_CODE.toString())
            header("X-App-Supported", REPLY_COMPAT_VERSION_CODE.toString())

            val ua = header("User-Agent").orEmpty()
            val compatSuffix = "+CoolMarket/$REPLY_COMPAT_VERSION_NAME-$REPLY_COMPAT_VERSION_CODE-$MODE"
            header(
                "User-Agent",
                if (coolMarketUaPattern.containsMatchIn(ua)) {
                    coolMarketUaPattern.replace(ua) { compatSuffix }
                } else {
                    "$ua $compatSuffix".trim()
                }
            )
        }
        val currentApi = header("X-Api-Version")?.toIntOrNull() ?: 0
        if (currentApi < REPLY_COMPAT_API_VERSION) {
            header("X-Api-Version", REPLY_COMPAT_API_VERSION.toString())
        }
    }.build()
}
