package com.example.c001apk.compose.logic.model

import java.util.UUID

data class FeedArticleContentBean(
    val key: String? = null,
    val type: String?,
    val message: String?,
    val url: String?,
    val description: String?,
    val title: String?,
    val subTitle: String?,
    val logo: String?,
) {
    fun resolvedKey(fallbackIndex: Int): String =
        key?.takeIf { it.isNotBlank() } ?: "article_$fallbackIndex"

    fun ensureKey(fallbackIndex: Int): FeedArticleContentBean =
        if (!key.isNullOrBlank()) this
        else copy(key = "article_${fallbackIndex}_${UUID.randomUUID()}")
}