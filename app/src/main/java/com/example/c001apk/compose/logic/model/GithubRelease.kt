package com.example.c001apk.compose.logic.model

import com.google.gson.annotations.SerializedName

data class GithubRelease(
    @SerializedName("tag_name") val tagName: String = "",
    @SerializedName("name") val name: String? = null,
    @SerializedName("body") val body: String? = null,
    @SerializedName("html_url") val htmlUrl: String = "",
    @SerializedName("published_at") val publishedAt: String? = null,
    @SerializedName("prerelease") val prerelease: Boolean = false,
    @SerializedName("draft") val draft: Boolean = false,
    @SerializedName("assets") val assets: List<Asset> = emptyList(),
) {
    data class Asset(
        @SerializedName("name") val name: String = "",
        @SerializedName("browser_download_url") val browserDownloadUrl: String = "",
        @SerializedName("size") val size: Long = 0L,
        @SerializedName("content_type") val contentType: String = "",
    )
}
