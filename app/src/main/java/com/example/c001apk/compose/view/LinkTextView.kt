package com.example.c001apk.compose.view

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.text.Selection
import android.text.Spannable
import android.text.TextUtils
import android.text.method.LinkMovementMethod
import android.text.method.Touch
import android.text.style.ClickableSpan
import android.util.AttributeSet
import android.util.TypedValue
import android.view.MotionEvent
import android.widget.TextView
import com.example.c001apk.compose.util.SpannableStringBuilderUtil

//https://stackoverflow.com/questions/8558732
class LinkTextView : androidx.appcompat.widget.AppCompatTextView {

    override fun getHighlightColor(): Int {
        return Color.TRANSPARENT
    }

    private var dontConsumeNonUrlClicks = true
    var linkHit = false

    private var lastRawText: String? = null
    private var lastLinkColor: Int? = null
    private var lastTextColor: Int? = null
    private var lastSizePx: Float = Float.NaN
    private var lastIsBold: Boolean? = null
    private var lastLineSpacing: Float = Float.NaN
    private var lastMaxLines: Int? = null
    private var lastEllipsize: TextUtils.TruncateAt? = null
    private var lastIsReply: Boolean? = null
    private var lastShowEmoji: Boolean? = null

    private var onOpenLinkRef: ((String, String?) -> Unit)? = null
    private var onShowTotalReplyRef: (() -> Unit)? = null
    private var onShowImagesRef: ((String) -> Unit)? = null

    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs)
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) :
            super(context, attrs, defStyleAttr)

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        linkHit = false
        val res = super.onTouchEvent(event)
        return if (dontConsumeNonUrlClicks) linkHit else res
    }

    class LocalLinkMovementMethod(private val isReply: Boolean) : LinkMovementMethod() {
        override fun onTouchEvent(
            widget: TextView,
            buffer: Spannable, event: MotionEvent
        ): Boolean {
            val action = event.action
            if (action == MotionEvent.ACTION_UP ||
                action == MotionEvent.ACTION_DOWN
            ) {
                var x = event.x.toInt()
                var y = event.y.toInt()
                x -= widget.totalPaddingLeft
                y -= widget.totalPaddingTop
                x += widget.scrollX
                y += widget.scrollY
                val layout = widget.layout ?: return false
                val isOutOfLineBounds: Boolean = if (y < 0 || y > layout.height) {
                    true
                } else {
                    val line = layout.getLineForVertical(y)
                    (x < layout.getLineLeft(line) || x > layout.getLineRight(line))
                }
                if (isOutOfLineBounds) {
                    Selection.removeSelection(buffer)
                    return Touch.onTouchEvent(widget, buffer, event)
                }
                val line = layout.getLineForVertical(y)
                val off = layout.getOffsetForHorizontal(line, x.toFloat())
                val link = buffer.getSpans(
                    off, off, ClickableSpan::class.java
                )
                if (link.isNotEmpty()) {
                    if (action == MotionEvent.ACTION_UP) {
                        link[0].onClick(widget)
                    } else {
                        /*Selection.setSelection(
                            buffer,
                            buffer.getSpanStart(link[0]),
                            buffer.getSpanEnd(link[0])
                        )*/
                    }
                    val linkText =
                        buffer.substring(buffer.getSpanStart(link[0]), buffer.getSpanEnd(link[0]))
                    if (widget is LinkTextView) {
                        widget.linkHit = if (isReply) true else linkText != "查看更多"
                    }
                    return true
                } else {
                    Selection.removeSelection(buffer)
                    return Touch.onTouchEvent(widget, buffer, event)
                }
            }
            return super.onTouchEvent(widget, buffer, event)
        }

        companion object {
            private var sInstance: LocalLinkMovementMethod? = null
            private var rInstance: LocalLinkMovementMethod? = null
            val instance: LocalLinkMovementMethod?
                get() {
                    if (sInstance == null) sInstance = LocalLinkMovementMethod(false)
                    return sInstance
                }

            val instanceR: LocalLinkMovementMethod?
                get() {
                    if (rInstance == null) rInstance = LocalLinkMovementMethod(true)
                    return rInstance
                }
        }
    }

    fun bindRichText(
        rawText: String,
        textColor: Int,
        linkColor: Int,
        textSizePx: Float,
        isBold: Boolean,
        lineSpacingMultiplier: Float,
        maxLinesLimit: Int?,
        ellipsizeMode: TextUtils.TruncateAt,
        isReply: Boolean,
        showEmoji: Boolean,
        onShowTotalReply: (() -> Unit)?,
        onOpenLink: (String, String?) -> Unit,
        onShowImages: (String) -> Unit,
    ) {
        onOpenLinkRef = onOpenLink
        onShowTotalReplyRef = onShowTotalReply
        onShowImagesRef = onShowImages

        if (lastIsReply != isReply) {
            lastIsReply = isReply
            movementMethod =
                if (isReply) LocalLinkMovementMethod.instanceR else LocalLinkMovementMethod.instance
        }

        val sizeChanged = lastSizePx != textSizePx
        if (sizeChanged) {
            lastSizePx = textSizePx
            setTextSize(TypedValue.COMPLEX_UNIT_PX, textSizePx)
        }

        if (lastIsBold != isBold) {
            lastIsBold = isBold
            setTypeface(
                Typeface.DEFAULT,
                if (isBold) Typeface.BOLD else Typeface.NORMAL,
            )
        }

        if (lastLineSpacing != lineSpacingMultiplier) {
            lastLineSpacing = lineSpacingMultiplier
            setLineSpacing(0.0f, lineSpacingMultiplier)
        }

        val targetMaxLines = maxLinesLimit ?: Int.MAX_VALUE
        val targetEllipsize = if (maxLinesLimit != null) ellipsizeMode else null
        if (lastMaxLines != targetMaxLines) {
            lastMaxLines = targetMaxLines
            maxLines = targetMaxLines
        }
        if (lastEllipsize != targetEllipsize) {
            lastEllipsize = targetEllipsize
            ellipsize = targetEllipsize
        }

        if (lastTextColor != textColor) {
            lastTextColor = textColor
            setTextColor(textColor)
        }

        val contentChanged = lastRawText != rawText ||
            lastLinkColor != linkColor ||
            lastShowEmoji != showEmoji ||
            sizeChanged

        if (contentChanged) {
            lastRawText = rawText
            lastLinkColor = linkColor
            lastShowEmoji = showEmoji
            val spText = SpannableStringBuilderUtil.setText(
                mContext = context,
                text = rawText,
                size = textSize,
                linkTextColor = linkColor,
                showEmoji = showEmoji,
                onShowTotalReply = { onShowTotalReplyRef?.invoke() },
                onOpenLink = { url, title -> onOpenLinkRef?.invoke(url, title) },
                onShowImages = { url -> onShowImagesRef?.invoke(url) },
            )
            setText(spText)
        }
    }

    fun resetForReuse() {
        onOpenLinkRef = null
        onShowTotalReplyRef = null
        onShowImagesRef = null
        lastRawText = null
        text = ""
    }

    fun setParams(
        isReply: Boolean = false,
        size: Float,
        fontScale: Float,
    ) {
        movementMethod =
            if (isReply) LocalLinkMovementMethod.instanceR else LocalLinkMovementMethod.instance
        setTextSize(TypedValue.COMPLEX_UNIT_SP, size * fontScale)
    }

    fun setSpText(
        text: String,
        color: Int,
        onShowTotalReply: (() -> Unit)? = null,
        onOpenLink: (String, String?) -> Unit,
        onShowImages: (String) -> Unit,
    ) {
        val spText = SpannableStringBuilderUtil.setText(
            context,
            text,
            textSize,
            color,
            onShowTotalReply = onShowTotalReply,
            onOpenLink = onOpenLink,
            onShowImages = onShowImages,
        )
        setText(spText)
    }

}