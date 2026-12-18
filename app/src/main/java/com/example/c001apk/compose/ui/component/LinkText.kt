package com.example.c001apk.compose.ui.component

import android.text.TextUtils
import android.widget.TextView
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.text.HtmlCompat
import androidx.core.text.method.LinkMovementMethodCompat
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.util.HeaderSanitizer
import com.example.c001apk.compose.util.ImageShowUtil
import com.example.c001apk.compose.util.SpannableStringBuilderUtil
import com.example.c001apk.compose.view.LinkTextView

/**
 * Created by bggRGjQaUbCoE on 2024/6/2
 */
@Composable
fun LinkText(
    modifier: Modifier = Modifier,
    text: String?,
    textSize: Float = 15f,
    isBold: Boolean = false,
    lineSpacingMultiplier: Float = 1.22f,
    maxLines: Int? = null,
    ellipsize: TextUtils.TruncateAt = TextUtils.TruncateAt.END,
    color: Int? = null,
    onOpenLink: ((String, String?) -> Unit)? = null,
    isReply: Boolean = false,
    onShowTotalReply: (() -> Unit)? = null,
    imgList: List<String>? = null,
) {
    val contentColor = LocalContentColor.current
    val userPreference = LocalUserPreferences.current
    val rawText = text.orEmpty()
    val showEmoji = userPreference.showEmoji

    val isPlain = remember(rawText, showEmoji) {
        SpannableStringBuilderUtil.isPlainText(rawText, showEmoji)
    }

    if (isPlain) {
        val resolvedColor = remember(color, contentColor) {
            if (color != null) Color(color) else contentColor
        }
        Text(
            text = rawText,
            modifier = modifier,
            color = resolvedColor,
            fontSize = textSize.sp,
            lineHeight = (textSize * lineSpacingMultiplier).sp,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            maxLines = maxLines ?: Int.MAX_VALUE,
            overflow = if (maxLines != null) TextOverflow.Ellipsis else TextOverflow.Clip,
        )
        return
    }

    val primary = MaterialTheme.colorScheme.primary.toArgb()
    val resolvedColorArgb = color ?: contentColor.toArgb()
    val textSizePx = with(LocalDensity.current) { textSize.sp.toPx() }
    AndroidView(
        modifier = modifier,
        factory = { context ->
            LinkTextView(context)
        },
        onReset = { textView ->
            textView.resetForReuse()
        },
        update = { textView ->
            textView.bindRichText(
                rawText = rawText,
                textColor = resolvedColorArgb,
                linkColor = primary,
                textSizePx = textSizePx,
                isBold = isBold,
                lineSpacingMultiplier = lineSpacingMultiplier,
                maxLinesLimit = maxLines,
                ellipsizeMode = ellipsize,
                isReply = isReply,
                showEmoji = showEmoji,
                onShowTotalReply = onShowTotalReply,
                onOpenLink = { url, title ->
                    onOpenLink?.invoke(url, title)
                },
                onShowImages = { url ->
                    ImageShowUtil.startBigImgViewSimple(
                        textView.context,
                        imgList ?: listOf(url),
                        userAgent = HeaderSanitizer.safeUserAgent(
                            userPreference.userAgent,
                            userPreference.versionName,
                            userPreference.versionCode,
                        ),
                    )
                },
            )
        }
    )
}

@Composable
fun HtmlText(html: String, modifier: Modifier = Modifier) {
    val contentColor = LocalContentColor.current.toArgb()
    val primary = MaterialTheme.colorScheme.primary.toArgb()
    AndroidView(
        modifier = modifier,
        factory = { context ->
            TextView(context).apply {
                movementMethod = LinkMovementMethodCompat.getInstance()
            }
        },
        onReset = { textView ->
            textView.tag = null
            textView.text = ""
        },
        update = { textView ->
            textView.setTextColor(contentColor)
            textView.setLinkTextColor(primary)
            if (textView.tag != html) {
                textView.tag = html
                textView.text = HtmlCompat.fromHtml(html, HtmlCompat.FROM_HTML_MODE_COMPACT)
            }
        }
    )
}