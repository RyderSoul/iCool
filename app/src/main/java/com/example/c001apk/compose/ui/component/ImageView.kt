package com.example.c001apk.compose.ui.component

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.viewinterop.AndroidView
import coil.drawable.CrossfadeDrawable
import coil.load
import com.example.c001apk.compose.constant.Constants.PREFIX_HTTP
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.util.CookieUtil.token
import com.example.c001apk.compose.util.CookieUtil.uid
import com.example.c001apk.compose.util.CookieUtil.username
import com.example.c001apk.compose.util.ImageShowUtil.startBigImgViewSimple
import com.example.c001apk.compose.util.dp
import com.example.c001apk.compose.util.http2https
import com.example.c001apk.compose.view.RoundedImageView

/**
 * Created by bggRGjQaUbCoE on 2024/6/10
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
    val prefs = LocalUserPreferences.current
    val isDarkMode = prefs.isDarkMode()
    val cookie = "uid=$uid; username=$username; token=$token"
    val surfaceColor = MaterialTheme.colorScheme.surface

    val content: @Composable (Modifier) -> Unit = { viewModifier ->
        AndroidView(
            modifier = viewModifier,
            factory = { context ->
                RoundedImageView(context).apply {
                    scaleType = android.widget.ImageView.ScaleType.CENTER_CROP
                }
            },
            update = { imageView ->
                imageView.setCornerRadius(if (isRound) 1000 else 0)
                imageView.setBorderWidth((borderWidth ?: 0f).dp)
                imageView.setBorderColor(borderColor ?: AndroidColor.TRANSPARENT)

                imageView.setOnClickListener {
                    if (isChat) {
                        onClearFocus?.invoke()
                    }
                    if (url.startsWith(PREFIX_HTTP)) {
                        startBigImgViewSimple(
                            imageView,
                            url = if (isChat) url else url.http2https,
                            cookie = if (isChat) cookie else null,
                            userAgent = prefs.userAgent,
                        )
                    }
                }

                val resolvedUrl = if (isChat) url else url.http2https
                val loadKey = listOf(resolvedUrl, isChat, prefs.userAgent, if (isChat) cookie else null)
                if (imageView.tag != loadKey) {
                    imageView.tag = loadKey
                    imageView.load(resolvedUrl) {
                        crossfade(CrossfadeDrawable.DEFAULT_DURATION)
                        addHeader("User-Agent", prefs.userAgent)
                        if (isChat) {
                            addHeader("Cookie", cookie)
                        }
                    }
                }
            }
        )
    }

    if (isCover) {
        val scrimBrush = if (isDarkMode) {
            Brush.verticalGradient(
                0.0f to Color.Black.copy(alpha = 0.42f),
                0.45f to Color.Black.copy(alpha = 0.16f),
                1.0f to surfaceColor.copy(alpha = 0.88f),
            )
        } else {
            Brush.verticalGradient(
                0.0f to surfaceColor.copy(alpha = 0.28f),
                0.45f to surfaceColor.copy(alpha = 0.12f),
                1.0f to surfaceColor.copy(alpha = 0.86f),
            )
        }
        Box(modifier = modifier) {
            content(Modifier.matchParentSize())
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(scrimBrush)
            )
        }
    } else {
        content(modifier)
    }
}