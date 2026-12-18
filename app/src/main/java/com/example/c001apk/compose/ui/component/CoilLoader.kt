package com.example.c001apk.compose.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.c001apk.compose.constant.Constants.SUFFIX_GIF
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.ui.theme.LocalIosColors
import com.example.c001apk.compose.util.HeaderSanitizer
import com.example.c001apk.compose.util.http2https

/**
 * Created by bggRGjQaUbCoE on 2024/6/11
 */
@Composable
fun CoilLoader(
    modifier: Modifier = Modifier,
    url: String?,
    colorFilter: Long? = null,
) {
    val prefs = LocalUserPreferences.current
    val ios = LocalIosColors.current
    val isDarkMode = prefs.isDarkMode()
    url?.let { rawUrl ->
        val context = LocalContext.current
        val imageUrl = remember(rawUrl) { rawUrl.http2https }
        val isGif = remember(rawUrl) { rawUrl.endsWith(SUFFIX_GIF, ignoreCase = true) }
        val safeUserAgent = remember(prefs.userAgent, prefs.versionName, prefs.versionCode) {
            HeaderSanitizer.safeUserAgent(prefs.userAgent, prefs.versionName, prefs.versionCode)
        }
        val request = remember(context, imageUrl, safeUserAgent) {
            ImageRequest.Builder(context)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .diskCachePolicy(CachePolicy.ENABLED)
                .diskCacheKey(imageUrl)
                .data(imageUrl)
                .addHeader("User-Agent", safeUserAgent)
                .crossfade(false)
                .build()
        }
        val gpuColorFilter = remember(colorFilter, isGif, isDarkMode, prefs.imageFilter, ios.imageScrim) {
            when {
                colorFilter != null -> ColorFilter.tint(Color(colorFilter), BlendMode.SrcAtop)
                !isGif && isDarkMode && prefs.imageFilter && ios.imageScrim != Color.Transparent ->
                    ColorFilter.tint(ios.imageScrim, BlendMode.SrcAtop)
                else -> null
            }
        }
        AsyncImage(
            model = request,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            colorFilter = gpuColorFilter,
            modifier = modifier,
        )
    }
}