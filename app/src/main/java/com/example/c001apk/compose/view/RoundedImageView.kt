package com.example.c001apk.compose.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Outline
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import android.view.ViewOutlineProvider
import android.widget.ImageView
import androidx.annotation.ColorInt
import androidx.annotation.IntRange
import androidx.annotation.Px
import kotlin.math.max

/**
 * 圆角view（基于硬件 Outline 裁剪，避免每帧 canvas.saveLayer 离屏开销）
 */
// https://github.com/weimingjue/RoundedImageView
open class RoundedImageView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) :
    ImageView(context, attrs, defStyleAttr) {
    private var radii: FloatArray? = null
    private var uniformRadius: Float = 0f
    private var isUniformRadii: Boolean = true
    private val clipPath = Path()
    private val borderPath = Path()
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val tempRectF = RectF()

    private var isOval: Boolean = false

    private val roundedOutlineProvider = object : ViewOutlineProvider() {
        override fun getOutline(view: View, outline: Outline) {
            val left = view.paddingStart
            val top = view.paddingTop
            val right = view.width - view.paddingEnd
            val bottom = view.height - view.paddingBottom
            if (right <= left || bottom <= top) return
            if (isOval) {
                outline.setOval(left, top, right, bottom)
            } else if (uniformRadius > 0f) {
                val maxR = minOf(right - left, bottom - top) / 2f
                outline.setRoundRect(left, top, right, bottom, uniformRadius.coerceAtMost(maxR))
            } else {
                outline.setRect(left, top, right, bottom)
            }
        }
    }

    init {
        super.setCropToPadding(true)
        borderPaint.style = Paint.Style.STROKE
        outlineProvider = roundedOutlineProvider
    }

    private fun updateOutlineClipping() {
        val useOutline = isOval || (isUniformRadii && uniformRadius > 0f)
        if (clipToOutline != useOutline) {
            clipToOutline = useOutline
        }
        invalidateOutline()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w != oldw || h != oldh) {
            newRadiusBorderPath()
            invalidateOutline()
        }
    }

    private fun setCornerRadiusPrivate(
        @Px @IntRange(from = 0) topLeft: Int,
        @Px @IntRange(from = 0) topRight: Int,
        @Px @IntRange(from = 0) bottomLeft: Int,
        @Px @IntRange(from = 0) bottomRight: Int,
        isInvalidate: Boolean
    ) {
        val allZero = topLeft <= 0 && topRight <= 0 && bottomLeft <= 0 && bottomRight <= 0
        if (allZero) {
            if (radii == null && uniformRadius == 0f) return
            radii = null
            uniformRadius = 0f
            isUniformRadii = true
        } else {
            val uniform = topLeft == topRight && topLeft == bottomLeft && topLeft == bottomRight
            val existing = radii
            if (existing != null &&
                existing[0] == topLeft.toFloat() &&
                existing[2] == topRight.toFloat() &&
                existing[4] == bottomRight.toFloat() &&
                existing[6] == bottomLeft.toFloat()
            ) {
                return
            }
            val arr = existing ?: FloatArray(8).also { radii = it }
            arr[0] = topLeft.toFloat()
            arr[1] = arr[0]
            arr[2] = topRight.toFloat()
            arr[3] = arr[2]
            arr[4] = bottomRight.toFloat()
            arr[5] = arr[4]
            arr[6] = bottomLeft.toFloat()
            arr[7] = arr[6]
            isUniformRadii = uniform
            uniformRadius = if (uniform) topLeft.toFloat() else 0f
        }
        updateOutlineClipping()
        if (isInvalidate) {
            newRadiusBorderPath()
            invalidate()
        }
    }

    /**
     * 重新计算圆角及path
     */
    protected open fun newRadiusBorderPath() {
        if (width == 0 || height == 0) {
            return
        }

        val stroke2 = borderPaint.strokeWidth / 2f
        val left = paddingStart.toFloat()
        val top = paddingTop.toFloat()
        val right = width - paddingEnd.toFloat()
        val bottom = height - paddingBottom.toFloat()

        if (isOval) {
            val rx = (right - left) / 2f
            val ry = (bottom - top) / 2f
            borderPath.reset()
            tempRectF.set(left + stroke2, top + stroke2, right - stroke2, bottom - stroke2)
            borderPath.addRoundRect(
                tempRectF,
                max(0f, rx - stroke2),
                max(0f, ry - stroke2),
                Path.Direction.CW
            )
        } else {
            val currentRadii = radii
            if (currentRadii != null) {
                if (!isUniformRadii) {
                    clipPath.reset()
                    tempRectF.set(left, top, right, bottom)
                    clipPath.addRoundRect(tempRectF, currentRadii, Path.Direction.CW)
                }

                borderPath.reset()
                val tl = max(0f, currentRadii[0] - stroke2)
                val tr = max(0f, currentRadii[2] - stroke2)
                val br = max(0f, currentRadii[4] - stroke2)
                val bl = max(0f, currentRadii[6] - stroke2)
                tempRectF.set(left + stroke2, top + stroke2, right - stroke2, bottom - stroke2)
                borderPath.addRoundRect(
                    tempRectF,
                    floatArrayOf(tl, tl, tr, tr, br, br, bl, bl),
                    Path.Direction.CW
                )
            } else {
                borderPath.reset()
                tempRectF.set(left + stroke2, top + stroke2, right - stroke2, bottom - stroke2)
                borderPath.addRect(tempRectF, Path.Direction.CW)
            }
        }
    }

    override fun onDraw(canvas: Canvas) {
        if (!isOval && !isUniformRadii && radii != null) {
            val saveCount = canvas.save()
            canvas.clipPath(clipPath)
            super.onDraw(canvas)
            canvas.restoreToCount(saveCount)
        } else {
            super.onDraw(canvas)
        }
        if (borderPaint.strokeWidth > 0f && borderPaint.color != 0) {
            canvas.drawPath(borderPath, borderPaint)
        }
    }

    override fun setPadding(left: Int, top: Int, right: Int, bottom: Int) {
        if (left == paddingLeft && top == paddingTop && right == paddingRight && bottom == paddingBottom) {
            return
        }
        super.setPadding(left, top, right, bottom)
        newRadiusBorderPath()
        invalidateOutline()
    }

    @Deprecated("设置false的效果也不好，并且会导致padding难以计算，所以暂不支持设置")
    override fun setCropToPadding(cropToPadding: Boolean) {//空实现
    }

    /////////////////////////////////////////////////////////////////////////////////////////////////
    // 公共方法（public method）
    /////////////////////////////////////////////////////////////////////////////////////////////////

    /**
     * =0表示无描边
     */
    fun setBorderWidth(@Px @IntRange(from = 0) borderWidth: Int) {
        val nextWidth = max(0f, borderWidth.toFloat())
        if (borderPaint.strokeWidth == nextWidth) return
        borderPaint.strokeWidth = nextWidth
        newRadiusBorderPath()
        invalidate()
    }

    fun setBorderColor(@ColorInt borderColor: Int) {
        if (borderPaint.color == borderColor) return
        borderPaint.color = borderColor
        invalidate()
    }

    /**
     * =0表示无圆角
     */
    fun setCornerRadius(@Px @IntRange(from = 0) radius: Int) {
        setCornerRadius(radius, radius, radius, radius)
    }

    fun setCornerRadius(
        @Px @IntRange(from = 0) topLeft: Int,
        @Px @IntRange(from = 0) topRight: Int,
        @Px @IntRange(from = 0) bottomLeft: Int,
        @Px @IntRange(from = 0) bottomRight: Int
    ) {
        setCornerRadiusPrivate(topLeft, topRight, bottomLeft, bottomRight, true)
    }

    /**
     * 是否以椭圆效果绘制
     */
    fun setIsOval(isOval: Boolean) {
        if (this.isOval == isOval) {
            return
        }
        this.isOval = isOval
        updateOutlineClipping()
        newRadiusBorderPath()
        invalidate()
    }
}