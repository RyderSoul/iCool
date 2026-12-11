package com.example.c001apk.compose.ui.component

import android.graphics.Typeface
import android.text.TextUtils
import android.widget.TextView
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.text.HtmlCompat
import androidx.core.text.method.LinkMovementMethodCompat
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.util.ImageShowUtil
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

    val primary = MaterialTheme.colorScheme.primary.toArgb()
    AndroidView(
        modifier = modifier,
        factory = { context ->
            LinkTextView(context)
        },
        update = { textView ->
            textView.setParams(
                isReply = isReply,
                size = textSize,
                fontScale = userPreference.fontScale,
            )
            textView.setTypeface(
                Typeface.DEFAULT,
                if (isBold) Typeface.BOLD else Typeface.NORMAL,
            )
            textView.setLineSpacing(0.0f, lineSpacingMultiplier)
            if (maxLines != null) {
                textView.maxLines = maxLines
                textView.ellipsize = ellipsize
            } else {
                textView.maxLines = Int.MAX_VALUE
                textView.ellipsize = null
            }
            textView.setTextColor(color ?: contentColor.toArgb())
            textView.setSpText(
                text = text.orEmpty(),
                color = primary,
                onOpenLink = { url, title ->
                    onOpenLink?.let { it(url, title) }
                },
                onShowTotalReply = onShowTotalReply,
                onShowImages = { url ->
                    ImageShowUtil.startBigImgViewSimple(
                        textView.context,
                        imgList ?: listOf(url),
                        userAgent = userPreference.userAgent,
                    )
                }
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
        update = { textView ->
            textView.setTextColor(contentColor)
            textView.setLinkTextColor(primary)
            textView.text = HtmlCompat.fromHtml(html, HtmlCompat.FROM_HTML_MODE_COMPACT)
        }
    )
}