package com.example.c001apk.compose.ui.component

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import com.example.c001apk.compose.constant.Constants.PREFIX_HTTP
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.ui.theme.LocalIosColors
import com.example.c001apk.compose.util.HeaderSanitizer
import com.example.c001apk.compose.util.ImageShowUtil.startBigImgViewSimple
import com.example.c001apk.compose.util.http2https

/**
 * Created by bggRGjQaUbCoE on 2024/6/10
 *
 * Pure Compose image (avatar / cover / chat picture). Replaces the former `AndroidView` +
 * `RoundedImageView` bridge: no View inflation, no `onReset` churn inside lazy lists, and the
 * [ImageRequest] is remembered so recompositions never re-trigger a load.
 */
@Composable
fun ImageView(
    modifier: Modifier = Modifier,
    url: String,
    isRound: Boolean = false,
    borderWidth: Float? = null,
    borderColor: Int? = null,
    isCover: Boolean = false,
    isChat: Boolean = false,
    onClearFocus: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val prefs = LocalUserPreferences.current
    val ios = LocalIosColors.current
    val isDarkMode = prefs.isDarkMode()

    val safeUserAgent = remember(prefs.userAgent, prefs.versionName, prefs.versionCode) {
        HeaderSanitizer.safeUserAgent(prefs.userAgent, prefs.versionName, prefs.versionCode)
    }
    val resolvedUrl = remember(url, isChat) { if (isChat) url.http2https else url.http2https }
    val cookie: String? = remember(isChat, resolvedUrl, prefs.uid, prefs.username, prefs.token) {
        if (isChat && isTrustedCoolapkImageUrl(resolvedUrl)) {
            "uid=${HeaderSanitizer.sanitizeHeaderValue(prefs.uid)}; " +
                "username=${HeaderSanitizer.sanitizeHeaderValue(prefs.username)}; " +
                "token=${HeaderSanitizer.sanitizeHeaderValue(prefs.token)}"
        } else {
            null
        }
    }

    val request: ImageRequest? = remember(context, resolvedUrl, safeUserAgent, cookie) {
        if (resolvedUrl.isBlank()) {
            null
        } else {
            ImageRequest.Builder(context)
                .data(resolvedUrl)
                .crossfade(true)
                .addHeader("User-Agent", safeUserAgent)
                .apply { if (cookie != null) addHeader("Cookie", cookie) }
                .build()
        }
    }

    val applyDarkScrim = !isCover && isDarkMode && prefs.imageFilter && ios.imageScrim != Color.Transparent
    val colorFilter = remember(applyDarkScrim, ios.imageScrim) {
        if (applyDarkScrim) ColorFilter.tint(ios.imageScrim, BlendMode.SrcAtop) else null
    }

    val surfaceColor = MaterialTheme.colorScheme.surface
    val coverScrim: Brush? = remember(isCover, isDarkMode, surfaceColor, ios.mediaOverlayScrim) {
        when {
            !isCover -> null
            isDarkMode -> Brush.verticalGradient(
                0.0f to ios.mediaOverlayScrim.copy(alpha = 0.42f),
                0.45f to ios.mediaOverlayScrim.copy(alpha = 0.16f),
                1.0f to surfaceColor.copy(alpha = 0.88f),
            )

            else -> Brush.verticalGradient(
                0.0f to surfaceColor.copy(alpha = 0.28f),
                0.45f to surfaceColor.copy(alpha = 0.12f),
                1.0f to surfaceColor.copy(alpha = 0.86f),
            )
        }
    }

    val borderDp = (borderWidth ?: 0f).dp
    val resolvedBorderColor = borderColor?.let { Color(it) } ?: Color.Transparent
    val shape = if (isRound) CircleShape else RectangleShape

    AsyncImage(
        model = request,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        colorFilter = colorFilter,
        modifier = modifier
            .then(if (isRound) Modifier.clip(CircleShape) else Modifier)
            .then(
                if (coverScrim != null) {
                    Modifier.drawWithContent {
                        drawContent()
                        drawRect(coverScrim)
                    }
                } else {
                    Modifier
                }
            )
            .then(
                if (borderDp > 0.dp && resolvedBorderColor != Color.Transparent) {
                    Modifier.border(borderDp, resolvedBorderColor, shape)
                } else {
                    Modifier
                }
            )
            .clickable(interactionSource = null, indication = null) {
                if (isChat) {
                    onClearFocus?.invoke()
                }
                if (url.startsWith(PREFIX_HTTP)) {
                    startBigImgViewSimple(
                        context,
                        url = resolvedUrl,
                        cookie = cookie,
                        userAgent = safeUserAgent,
                    )
                }
            },
    )
}

private fun isTrustedCoolapkImageUrl(rawUrl: String): Boolean {
    val parsed = rawUrl.toHttpUrlOrNull() ?: return false
    if (!parsed.isHttps) return false
    val host = parsed.host.lowercase()
    return host == "coolapk.com" ||
        host.endsWith(".coolapk.com") ||
        host == "coolapk1s.com" ||
        host.endsWith(".coolapk1s.com")
}
