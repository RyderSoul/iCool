package com.example.c001apk.compose.logic.model

data class LoadUrlResponse(
    val status: Int?,
    val error: String?,
    val message: String?,
    val messageStatus: String? = null,
    val data: Data?
) {
    data class Data(
        val title: String,
        val logo: String?,
        val url: String,
        val description: String,
    )
}