package com.example.c001apk.compose.view

/*
MIT License

Copyright (c) 2021 Plain

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
*/


import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.os.Build
import android.text.TextPaint
import android.util.AttributeSet
import android.util.TypedValue
import android.view.ViewGroup
import android.widget.ImageView
import androidx.core.content.ContextCompat
import coil.dispose
import coil.load
import coil.request.CachePolicy
import com.example.c001apk.compose.constant.Constants.EMPTY_STRING
import com.example.c001apk.compose.constant.Constants.SUFFIX_GIF
import com.example.c001apk.compose.constant.Constants.SUFFIX_THUMBNAIL
import com.example.c001apk.compose.util.HeaderSanitizer
import com.example.c001apk.compose.util.ImageShowUtil
import com.example.c001apk.compose.util.ImageShowUtil.getImageLp
import com.example.c001apk.compose.util.dp
import com.example.c001apk.compose.util.http2https
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

class NineGridImageView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : ViewGroup(context, attrs, defStyleAttr) {

    var userAgent = ""

    var isSingle = false
    var isDarkMode = false
    var imageFilterEnabled = true
    var darkScrimColor: Int = Color.TRANSPARENT
    var placeholderColor: Int = Color.TRANSPARENT
    var contourBorderColor: Int = Color.TRANSPARENT
    var badgeScrimColor: Int = Color.TRANSPARENT
    var badgeContentColor: Int = Color.TRANSPARENT

    private var fullUrlList: List<String> = emptyList()
    private var urlList: List<String>? = null
    private var lastUserAgent: String? = null
    private var lastDarkFilter: Boolean? = null
    private var lastDarkScrimColor: Int? = null
    private var lastPlaceholderColor: Int? = null
    private var lastContourBorderColor: Int? = null
    private var lastBadgeScrimColor: Int? = null
    private var lastBadgeContentColor: Int? = null
    private var lastSingle: Boolean? = null
    private var lastImgWidth: Int = 1
    private var lastImgHeight: Int = 1

    var imgHeight = 1
    var imgWidth = 1

    private var singleWidth = 0
    private var singleHeight = 0

    private var totalWidth = 0

    private var columns: Int = 0
    private var rows: Int = 0

    private var gap: Int = 4.dp

    var colorPrimaryContainer: Int = Color.BLACK
    var colorOnPrimaryContainer: Int = Color.WHITE

    private val density = resources.displayMetrics.density
    private val cornerPx = 10f * density
    private val cornerPxInt = cornerPx.roundToInt()
    private val borderWidthPx = max(1, (0.5f * density).roundToInt())
    private val highlightColor by lazy(LazyThreadSafetyMode.NONE) { resolveControlHighlightColor() }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        val sizeWidth = MeasureSpec.getSize(widthMeasureSpec)
        totalWidth = sizeWidth - paddingLeft - paddingRight
        val childrenCount = min(urlList?.size ?: 0, childCount)
        if (childrenCount <= 0 || rows <= 0 || columns <= 0) {
            setMeasuredDimension(sizeWidth, 0)
            return
        }
        var defaultWidth = (totalWidth - gap * (3 - 1)) / 3
        if (childrenCount == 1) {
            val safeImgWidth = if (imgWidth > 0) imgWidth else 1
            val safeImgHeight = if (imgHeight > 0) imgHeight else 1
            if (isSingle) {
                singleWidth = totalWidth
                singleHeight =
                    if (safeImgHeight >= safeImgWidth * 22f / 9f)
                        totalWidth * 22 / 9
                    else totalWidth * safeImgHeight / safeImgWidth
            } else if (safeImgHeight < safeImgWidth) {
                singleHeight = defaultWidth * 2
                singleWidth = singleHeight * safeImgWidth / safeImgHeight
                if (singleWidth > totalWidth) {
                    singleWidth = totalWidth
                    singleHeight = singleWidth * safeImgHeight / safeImgWidth
                }
            } else if (safeImgHeight > safeImgWidth) {
                if (safeImgHeight < safeImgWidth * 1.5) {
                    singleWidth = defaultWidth * 2
                    singleHeight = singleWidth * safeImgHeight / safeImgWidth
                } else if (safeImgHeight <= safeImgWidth * 22f / 9f) {
                    singleWidth = defaultWidth
                    singleHeight = singleWidth * safeImgHeight / safeImgWidth
                } else {
                    singleWidth = defaultWidth
                    singleHeight = singleWidth * 22 / 9
                }
            } else {
                singleWidth = defaultWidth * 2
                singleHeight = defaultWidth * 2
            }
        } else if (childrenCount == 2) {
            defaultWidth = (totalWidth - gap * (2 - 1)) / 2
            singleWidth = defaultWidth
            singleHeight = defaultWidth
        } else {
            singleWidth = defaultWidth
            singleHeight = defaultWidth
        }
        val widthSpec = MeasureSpec.makeMeasureSpec(singleWidth, MeasureSpec.EXACTLY)
        val heightSpec = MeasureSpec.makeMeasureSpec(singleHeight, MeasureSpec.EXACTLY)
        for (i in 0 until childrenCount) {
            getChildAt(i).measure(widthSpec, heightSpec)
        }
        val measureHeight: Int = singleHeight * rows + gap * (rows - 1) + paddingTop + paddingBottom
        setMeasuredDimension(sizeWidth, measureHeight)
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        layoutChildrenView()
    }

    private fun layoutChildrenView() {
        val childrenCount = min(urlList?.size ?: 0, childCount)
        if (childrenCount <= 0 || columns <= 0) {
            return
        }
        for (i in 0 until childrenCount) {
            val row = i / columns
            val col = i % columns
            val left = (singleWidth + gap) * col + paddingLeft
            val top = (singleHeight + gap) * row + paddingTop
            val right = left + singleWidth
            val bottom = top + singleHeight
            getChildAt(i).layout(left, top, right, bottom)
        }
    }

    private fun generateChildrenLayout(length: Int) {
        if (length <= 3) {
            rows = 1
            columns = length
        } else if (length <= 6) {
            rows = 2
            columns = 3
            if (length == 4) {
                columns = 2
            }
        } else {
            rows = 3
            columns = 3
        }
    }

    fun getImageViews(): List<ImageView> {
        val imageViews = mutableListOf<ImageView>()
        for (i in 0 until childCount) {
            val imageView = getChildAt(i)
            if (imageView is ImageView) {
                imageViews.add(imageView)
            }
        }
        return imageViews
    }

    fun getImageViewAt(position: Int) = getChildAt(position) as? ImageView

    fun resetForReuse() {
        for (i in 0 until childCount) {
            val child = getChildAt(i) as? FrostedBadgeImageView ?: continue
            child.dispose()
            child.setImageDrawable(null)
            child.clearColorFilter()
            child.setBadge(null)
            child.setOnClickListener(null)
            child.tag = null
            child.visibility = GONE
        }
        fullUrlList = emptyList()
        urlList = null
        lastUserAgent = null
        lastDarkFilter = null
        lastDarkScrimColor = null
        lastPlaceholderColor = null
        lastContourBorderColor = null
        lastBadgeScrimColor = null
        lastBadgeContentColor = null
        lastSingle = null
        rows = 0
        columns = 0
    }

    private fun createTileView(): FrostedBadgeImageView {
        return FrostedBadgeImageView(context).apply {
            setCornerRadius(cornerPxInt)
            setBorderWidth(borderWidthPx)
            setPadding(1, 1, 1, 1)
            val mask = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = cornerPx
                setColor(Color.BLACK)
            }
            foreground = RippleDrawable(ColorStateList.valueOf(highlightColor), null, mask)
            scaleType = ImageView.ScaleType.CENTER_CROP
        }
    }

    fun setUrlList(urlList: List<String>?) {
        val normalizedAll = urlList.orEmpty().map { it.http2https }
        val normalized = if (normalizedAll.size > 9) normalizedAll.take(9) else normalizedAll
        val safeUa = HeaderSanitizer.safeUserAgent(userAgent)
        val useDarkFilter = isDarkMode && imageFilterEnabled && darkScrimColor != Color.TRANSPARENT
        val effectiveScrim = if (useDarkFilter) darkScrimColor else Color.TRANSPARENT
        val effectivePlaceholder = placeholderColor
        val effectiveBorder = contourBorderColor
        val effectiveBadgeScrim = badgeScrimColor
        val effectiveBadgeContent = badgeContentColor

        if (normalized.isEmpty()) {
            if (!this.urlList.isNullOrEmpty() || childCount > 0) {
                resetForReuse()
                requestLayout()
            }
            return
        }

        if (this.urlList == normalized &&
            this.fullUrlList == normalizedAll &&
            lastUserAgent == safeUa
        ) {
            val filterChanged = lastDarkFilter != useDarkFilter || lastDarkScrimColor != effectiveScrim
            val styleChanged = lastPlaceholderColor != effectivePlaceholder ||
                lastContourBorderColor != effectiveBorder
            val badgeStyleChanged = lastBadgeScrimColor != effectiveBadgeScrim ||
                lastBadgeContentColor != effectiveBadgeContent
            if (filterChanged || styleChanged || badgeStyleChanged) {
                lastDarkFilter = useDarkFilter
                lastDarkScrimColor = effectiveScrim
                lastPlaceholderColor = effectivePlaceholder
                lastContourBorderColor = effectiveBorder
                lastBadgeScrimColor = effectiveBadgeScrim
                lastBadgeContentColor = effectiveBadgeContent
                for (i in 0 until normalized.size) {
                    val child = getChildAt(i) as? FrostedBadgeImageView ?: continue
                    if (filterChanged) {
                        applyDarkFilter(child, useDarkFilter, effectiveScrim)
                    }
                    if (styleChanged) {
                        child.setBorderColor(effectiveBorder)
                        (child.background as? GradientDrawable)?.setColor(effectivePlaceholder)
                    }
                    if (badgeStyleChanged) {
                        child.setBadgeColors(effectiveBadgeScrim, effectiveBadgeContent)
                    }
                }
            }
            if (lastSingle != isSingle || lastImgWidth != imgWidth || lastImgHeight != imgHeight) {
                lastSingle = isSingle
                lastImgWidth = imgWidth
                lastImgHeight = imgHeight
                requestLayout()
            }
            return
        }

        val countChanged = this.urlList?.size != normalized.size
        this.fullUrlList = normalizedAll
        this.urlList = normalized
        lastUserAgent = safeUa
        lastDarkFilter = useDarkFilter
        lastDarkScrimColor = effectiveScrim
        lastPlaceholderColor = effectivePlaceholder
        lastContourBorderColor = effectiveBorder
        lastBadgeScrimColor = effectiveBadgeScrim
        lastBadgeContentColor = effectiveBadgeContent
        lastSingle = isSingle

        generateChildrenLayout(normalized.size)

        val targetScaleType = if (normalized.size == 1) {
            ImageView.ScaleType.FIT_CENTER
        } else {
            ImageView.ScaleType.CENTER_CROP
        }

        while (childCount < normalized.size) {
            addView(createTileView(), generateDefaultLayoutParams())
        }
        for (i in normalized.size until childCount) {
            val unused = getChildAt(i) as? FrostedBadgeImageView ?: continue
            unused.dispose()
            unused.setImageDrawable(null)
            unused.setBadge(null)
            unused.setOnClickListener(null)
            unused.tag = null
            unused.visibility = GONE
        }

        val extraCount = (normalizedAll.size - 9).coerceAtLeast(0)
        normalized.forEachIndexed { index, imageUrl ->
            val imageView = getChildAt(index) as FrostedBadgeImageView
            imageView.visibility = VISIBLE
            imageView.setBorderColor(effectiveBorder)
            val bg = (imageView.background as? GradientDrawable) ?: GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = cornerPx
                imageView.background = this
            }
            bg.setColor(effectivePlaceholder)
            if (imageView.scaleType != targetScaleType) {
                imageView.scaleType = targetScaleType
            }
            applyDarkFilter(imageView, useDarkFilter, effectiveScrim)

            val replace = imageUrl.replace(SUFFIX_THUMBNAIL, EMPTY_STRING)
            val imageLp = getImageLp(replace)
            val lpWidth = imageLp.first.takeIf { it > 0 } ?: 1
            val lpHeight = imageLp.second.takeIf { it > 0 } ?: 1
            if (normalized.size == 1 && (lpWidth > 1 || lpHeight > 1)) {
                imgWidth = lpWidth
                imgHeight = lpHeight
            } else if (normalized.size == 1 && (imgWidth <= 0 || imgHeight <= 0)) {
                imgWidth = 1
                imgHeight = 1
            }

            val badge = when {
                index == 8 && extraCount > 0 -> "+$extraCount"
                replace.endsWith(SUFFIX_GIF) -> "GIF"
                lpHeight > lpWidth * 22f / 9f -> "长图"
                else -> null
            }
            imageView.setBadgeColors(effectiveBadgeScrim, effectiveBadgeContent)
            imageView.setBadge(badge)

            imageView.setOnClickListener {
                ImageShowUtil.startBigImgView(
                    this,
                    imageView,
                    fullUrlList,
                    index,
                    userAgent = safeUa,
                )
            }

            val loadTag = Pair(imageUrl, safeUa)
            if (imageView.tag != loadTag) {
                imageView.tag = loadTag
                imageView.load(imageUrl) {
                    memoryCachePolicy(CachePolicy.ENABLED)
                    diskCachePolicy(CachePolicy.ENABLED)
                    diskCacheKey(imageUrl)
                    crossfade(false)
                    addHeader("User-Agent", safeUa)
                }
            }
        }
        lastImgWidth = imgWidth
        lastImgHeight = imgHeight
        if (countChanged || normalized.size == 1) {
            requestLayout()
        }
    }

    private fun applyDarkFilter(imageView: ImageView, enabled: Boolean, scrimColor: Int) {
        if (enabled && scrimColor != Color.TRANSPARENT) {
            imageView.setColorFilter(scrimColor, PorterDuff.Mode.SRC_ATOP)
        } else {
            imageView.clearColorFilter()
        }
    }

    private fun resolveControlHighlightColor(): Int {
        val typedValue = TypedValue()
        return if (context.theme.resolveAttribute(android.R.attr.colorControlHighlight, typedValue, true)) {
            if (typedValue.resourceId != 0) ContextCompat.getColor(context, typedValue.resourceId)
            else typedValue.data
        } else {
            0x1F000000
        }
    }

    private class FrostedBadgeImageView(context: Context) : RoundedImageView(context) {
        private var badgeText: String? = null
        private val density = resources.displayMetrics.density
        private val cornerRadius = 6f * density
        private val horizontalPadding = 6f * density
        private val verticalPadding = 2.5f * density
        private val margin = 6f * density

        private val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.TRANSPARENT
        }

        private val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            color = Color.TRANSPARENT
            textSize = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP,
                10f,
                resources.displayMetrics
            )
            typeface = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                Typeface.create(Typeface.DEFAULT, 600, false)
            } else {
                Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
        }

        fun setBadgeColors(scrimColor: Int, contentColor: Int) {
            if (pillPaint.color == scrimColor && textPaint.color == contentColor) return
            pillPaint.color = scrimColor
            textPaint.color = contentColor
            if (badgeText != null) invalidate()
        }

        fun setBadge(text: String?) {
            if (badgeText == text) return
            badgeText = text
            invalidate()
        }

        override fun draw(canvas: Canvas) {
            super.draw(canvas)
            val text = badgeText ?: return
            val textWidth = textPaint.measureText(text)
            val fm = textPaint.fontMetrics
            val textHeight = fm.descent - fm.ascent
            val pillWidth = textWidth + horizontalPadding * 2f
            val pillHeight = textHeight + verticalPadding * 2f
            val right = width - margin
            val bottom = height - margin
            val left = right - pillWidth
            val top = bottom - pillHeight
            if (left >= 0f && top >= 0f) {
                canvas.drawRoundRect(
                    left,
                    top,
                    right,
                    bottom,
                    cornerRadius,
                    cornerRadius,
                    pillPaint
                )
                val textX = left + horizontalPadding
                val textY = top + (pillHeight - textHeight) / 2f - fm.ascent
                canvas.drawText(text, textX, textY, textPaint)
            }
        }
    }

}