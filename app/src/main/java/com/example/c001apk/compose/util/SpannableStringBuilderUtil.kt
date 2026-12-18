package com.example.c001apk.compose.util

import android.content.Context
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.URLSpan
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.graphics.drawable.DrawableCompat
import androidx.core.text.HtmlCompat
import com.example.c001apk.compose.view.CenteredImageSpan
import com.example.c001apk.compose.view.MyURLSpan
import java.util.regex.Pattern

/**
 * Created by bggRGjQaUbCoE on 2024/6/4
 */
object SpannableStringBuilderUtil {

    private val EMOJI_PATTERN: Pattern = Pattern.compile("\\[[^\\]]+\\]")
    private val BADGE_TAGS = setOf("[楼主]", "[层主]", "[置顶]")

    fun isPlainText(text: String, showEmoji: Boolean): Boolean {
        if (text.isEmpty()) return true
        for (i in text.indices) {
            val c = text[i]
            if (c == '<' || c == '&') return false
            if (showEmoji && c == '[') return false
        }
        return true
    }

    fun setText(
        mContext: Context,
        text: String,
        size: Float,
        linkTextColor: Int,
        showEmoji: Boolean = CookieUtil.showEmoji,
        onShowTotalReply: (() -> Unit)? = null,
        onOpenLink: (String, String?) -> Unit,
        onShowImages: (String) -> Unit,
    ): CharSequence {
        if (isPlainText(text, showEmoji)) {
            return text
        }
        val htmlSource = if (text.indexOf('\n') >= 0) text.replace("\n", "<br/>") else text
        val mess = HtmlCompat.fromHtml(
            htmlSource,
            HtmlCompat.FROM_HTML_MODE_COMPACT
        )
        val builder = SpannableStringBuilder(mess)
        val urls = builder.getSpans(
            0, mess.length,
            URLSpan::class.java
        )
        urls.forEach {
            val myURLSpan =
                MyURLSpan(it.url, linkTextColor, onShowTotalReply, onOpenLink, onShowImages)
            val start = builder.getSpanStart(it)
            val end = builder.getSpanEnd(it)
            val flags = builder.getSpanFlags(it)
            builder.setSpan(myURLSpan, start, end, flags)
            builder.removeSpan(it)
        }
        if (showEmoji && builder.indexOf('[') >= 0) {
            val matcher = EMOJI_PATTERN.matcher(builder)
            val emojiSize = (size * 1.3).toInt()
            val badgeWidth = (size * 2).toInt()
            val badgeHeight = size.toInt()
            while (matcher.find()) {
                val group = matcher.group()
                EmojiUtils.emojiMap[group]?.let { resId ->
                    AppCompatResources.getDrawable(mContext, resId)?.mutate()?.let { emoji ->
                        if (group == "[图片]") {
                            DrawableCompat.setTint(emoji, linkTextColor)
                        }
                        if (group in BADGE_TAGS) {
                            emoji.setBounds(0, 0, badgeWidth, badgeHeight)
                            DrawableCompat.setTint(emoji, linkTextColor)
                        } else {
                            emoji.setBounds(0, 0, emojiSize, emojiSize)
                        }
                        val imageSpan = CenteredImageSpan(emoji, emojiSize, group)
                        builder.setSpan(
                            imageSpan,
                            matcher.start(),
                            matcher.end(),
                            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                        )
                    }
                }
            }
        }
        return builder
    }

}