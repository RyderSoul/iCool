package com.example.c001apk.compose.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.c001apk.compose.constant.Constants.EMPTY_STRING
import com.example.c001apk.compose.constant.Constants.SUFFIX_GIF
import com.example.c001apk.compose.constant.Constants.SUFFIX_THUMBNAIL
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.ui.theme.IosRadii
import com.example.c001apk.compose.ui.theme.LocalIosColors
import com.example.c001apk.compose.util.HeaderSanitizer
import com.example.c001apk.compose.util.ImageShowUtil
import com.example.c001apk.compose.util.ImageShowUtil.getImageLp
import com.example.c001apk.compose.util.http2https
import kotlin.math.min

private const val MAX_VISIBLE_CELLS = 9
private const val LONG_IMAGE_RATIO = 22f / 9f
private const val TALL_SCREENSHOT_RATIO = 2.05f

private data class PreparedNineImages(
    val urlList: List<String>,
    val imgWidth: Int,
    val imgHeight: Int,
)

@Immutable
private class NineCell(
    val url: String,
    val badge: String?,
    val isLong: Boolean,
    val isTallScreenshot: Boolean,
)

@Immutable
private class NineGrid(
    /** Every image (thumbnail urls, https), passed untouched to the big image viewer. */
    val fullUrls: List<String>,
    /** At most [MAX_VISIBLE_CELLS] cells. */
    val cells: List<NineCell>,
    /** Hidden image count shown as `+N` on the 9th cell. */
    val extraCount: Int,
    val imgWidth: Int,
    val imgHeight: Int,
)

/**
 * Mirrors the former `NineGridImageView.setUrlList` normalisation 1:1 (https, 9-cell cap, `+N`,
 * GIF / 长图 detection and per-url aspect ratio override for single images).
 */
private fun buildNineGrid(prepared: PreparedNineImages): NineGrid {
    val fullUrls = prepared.urlList.map { it.http2https }
    if (fullUrls.isEmpty()) return NineGrid(emptyList(), emptyList(), 0, 1, 1)
    val visible = if (fullUrls.size > MAX_VISIBLE_CELLS) fullUrls.take(MAX_VISIBLE_CELLS) else fullUrls
    val extraCount = (fullUrls.size - MAX_VISIBLE_CELLS).coerceAtLeast(0)
    var imgWidth = prepared.imgWidth
    var imgHeight = prepared.imgHeight
    val cells = visible.mapIndexed { index, url ->
        val origin = url.replace(SUFFIX_THUMBNAIL, EMPTY_STRING)
        val lp = getImageLp(origin)
        val lpWidth = lp.first.takeIf { it > 0 } ?: 1
        val lpHeight = lp.second.takeIf { it > 0 } ?: 1
        if (visible.size == 1 && (lpWidth > 1 || lpHeight > 1)) {
            imgWidth = lpWidth
            imgHeight = lpHeight
        } else if (visible.size == 1 && (imgWidth <= 0 || imgHeight <= 0)) {
            imgWidth = 1
            imgHeight = 1
        }
        val isLong = lpHeight > lpWidth * LONG_IMAGE_RATIO
        val isTallScreenshot = lpHeight > lpWidth * TALL_SCREENSHOT_RATIO
        val badge = when {
            index == MAX_VISIBLE_CELLS - 1 && extraCount > 0 -> null // `+N` overlay instead
            origin.endsWith(SUFFIX_GIF) -> "GIF"
            isLong -> "长图"
            else -> null
        }
        NineCell(url = url, badge = badge, isLong = isLong, isTallScreenshot = isTallScreenshot)
    }
    return NineGrid(fullUrls, cells, extraCount, imgWidth, imgHeight)
}

/**
 * Created by bggRGjQaUbCoE on 2024/6/5
 *
 * Pure Compose nine-grid (replaces the `AndroidView` + `NineGridImageView` bridge). A single
 * custom [Layout] measures every cell in one pass with exactly the legacy ViewGroup rules, so
 * there is no SubcomposeLayout / BoxWithConstraints cost on the feed hot path.
 */
@Composable
fun NineImageView(
    modifier: Modifier = Modifier,
    pic: String?,
    picArr: List<String>?,
    feedType: String?,
    isSingle: Boolean = false
) {
    val context = LocalContext.current
    val prefs = LocalUserPreferences.current
    val ios = LocalIosColors.current
    val isDarkMode = prefs.isDarkMode()
    val safeUserAgent = remember(prefs.userAgent, prefs.versionName, prefs.versionCode) {
        HeaderSanitizer.safeUserAgent(prefs.userAgent, prefs.versionName, prefs.versionCode)
    }

    val grid = remember(pic, picArr, feedType) {
        val prepared = if (picArr.isNullOrEmpty()) {
            PreparedNineImages(emptyList(), 1, 1)
        } else {
            val isArticleOrTrade = feedType == "feedArticle" || feedType == "trade"
            val lp = if (picArr.size == 1 || isArticleOrTrade) {
                getImageLp(pic ?: picArr[0])
            } else {
                Pair(1, 1)
            }
            val urls = if (isArticleOrTrade && lp.first > lp.second) {
                val chosen = if (!pic.isNullOrEmpty()) pic else picArr[0]
                listOf("$chosen$SUFFIX_THUMBNAIL")
            } else {
                picArr.map { "$it$SUFFIX_THUMBNAIL" }
            }
            PreparedNineImages(urls, lp.first, lp.second)
        }
        buildNineGrid(prepared)
    }

    val useDarkFilter = isDarkMode && prefs.imageFilter && ios.imageScrim != Color.Transparent
    val colorFilter = remember(useDarkFilter, ios.imageScrim) {
        if (useDarkFilter) ColorFilter.tint(ios.imageScrim, BlendMode.SrcAtop) else null
    }
    val cellShape = remember { RoundedCornerShape(IosRadii.Media) }
    val badgeShape = remember { RoundedCornerShape(IosRadii.Badge) }
    val isSingleCell = grid.cells.size == 1
    val fullUrls = grid.fullUrls

    Layout(
        modifier = modifier,
        content = {
            grid.cells.forEachIndexed { index, cell ->
                val onClick = remember(context, fullUrls, index, safeUserAgent) {
                    {
                        ImageShowUtil.startBigImgView(
                            context,
                            fullUrls,
                            index,
                            userAgent = safeUserAgent,
                        )
                    }
                }
                NineCellTile(
                    url = cell.url,
                    userAgent = safeUserAgent,
                    contentScale = when {
                        isSingleCell && (!isSingle || cell.isLong) -> ContentScale.Crop
                        isSingleCell -> ContentScale.Fit
                        else -> ContentScale.Crop
                    },
                    alignment = if (isSingleCell && (cell.isLong || (!isSingle && cell.isTallScreenshot))) {
                        Alignment.TopCenter
                    } else {
                        Alignment.Center
                    },
                    colorFilter = colorFilter,
                    shape = cellShape,
                    badgeShape = badgeShape,
                    placeholderColor = ios.artworkPlaceholder,
                    borderColor = ios.artworkBorder,
                    overlayScrim = ios.mediaOverlayScrim,
                    overlayContent = ios.mediaOverlayContent,
                    badge = cell.badge,
                    moreCount = if (index == MAX_VISIBLE_CELLS - 1) grid.extraCount else 0,
                    onClick = onClick,
                )
            }
        },
    ) { measurables, constraints ->
        val sizeWidth = if (constraints.hasBoundedWidth) constraints.maxWidth else constraints.minWidth
        val count = min(measurables.size, grid.cells.size)
        if (count <= 0 || sizeWidth <= 0) {
            return@Layout layout(sizeWidth, constraints.constrainHeight(0)) {}
        }
        val gap = 4.dp.roundToPx()
        val rows: Int
        val columns: Int
        when {
            count <= 3 -> {
                rows = 1; columns = count
            }

            count <= 6 -> {
                rows = 2; columns = if (count == 4) 2 else 3
            }

            else -> {
                rows = 3; columns = 3
            }
        }

        var defaultWidth = (sizeWidth - gap * 2) / 3
        var singleWidth: Int
        var singleHeight: Int
        if (count == 1) {
            val w = grid.imgWidth.takeIf { it > 0 } ?: 1
            val h = grid.imgHeight.takeIf { it > 0 } ?: 1
            if (isSingle) {
                singleWidth = sizeWidth
                singleHeight = if (h >= w * LONG_IMAGE_RATIO) {
                    (sizeWidth.toLong() * 22 / 9).toInt()
                } else {
                    (sizeWidth.toLong() * h / w).toInt()
                }
            } else {
                val maxSingleHeight = (sizeWidth * 0.58f).toInt().coerceAtLeast(1)
                if (h < w) {
                    singleHeight = min(defaultWidth * 2, maxSingleHeight)
                    singleWidth = (singleHeight.toLong() * w / h).toInt()
                    if (singleWidth > sizeWidth) {
                        singleWidth = sizeWidth
                        singleHeight = (singleWidth.toLong() * h / w).toInt().coerceAtMost(maxSingleHeight)
                    }
                } else if (h > w) {
                    val minPortraitWidth = (sizeWidth * 0.42f).toInt()
                    val maxPortraitWidth = (sizeWidth * 0.64f).toInt()
                    val naturalWidthFromMaxHeight = (maxSingleHeight.toLong() * w / h).toInt()
                    singleWidth = naturalWidthFromMaxHeight.coerceIn(minPortraitWidth, maxPortraitWidth)
                    val naturalHeight = (singleWidth.toLong() * h / w).toInt()
                    singleHeight = naturalHeight.coerceAtMost(maxSingleHeight)
                } else {
                    val squareSide = (sizeWidth * 0.56f).toInt()
                    singleWidth = squareSide
                    singleHeight = squareSide
                }
            }
        } else if (count == 2) {
            defaultWidth = (sizeWidth - gap) / 2
            singleWidth = defaultWidth
            singleHeight = (defaultWidth * 0.84f).toInt()
        } else {
            singleWidth = defaultWidth
            singleHeight = defaultWidth
        }
        singleWidth = singleWidth.coerceIn(0, sizeWidth)
        singleHeight = singleHeight.coerceAtLeast(0)

        val cellConstraints = Constraints.fixed(singleWidth, singleHeight)
        val placeables = List(count) { measurables[it].measure(cellConstraints) }
        val totalHeight = singleHeight * rows + gap * (rows - 1)
        layout(sizeWidth, constraints.constrainHeight(totalHeight)) {
            placeables.forEachIndexed { i, placeable ->
                val row = i / columns
                val col = i % columns
                placeable.place(
                    x = (singleWidth + gap) * col,
                    y = (singleHeight + gap) * row,
                )
            }
        }
    }
}

@Composable
private fun NineCellTile(
    url: String,
    userAgent: String,
    contentScale: ContentScale,
    alignment: Alignment,
    colorFilter: ColorFilter?,
    shape: Shape,
    badgeShape: Shape,
    placeholderColor: Color,
    borderColor: Color,
    overlayScrim: Color,
    overlayContent: Color,
    badge: String?,
    moreCount: Int,
    onClick: () -> Unit,
) {
    val context = LocalContext.current
    val request = remember(context, url, userAgent) {
        ImageRequest.Builder(context)
            .data(url)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .diskCachePolicy(CachePolicy.ENABLED)
            .diskCacheKey(url)
            .crossfade(false)
            .addHeader("User-Agent", userAgent)
            .build()
    }
    Box(
        modifier = Modifier
            .clip(shape)
            .background(placeholderColor)
            .border(0.5.dp, borderColor, shape)
            .clickable(onClick = onClick),
    ) {
        AsyncImage(
            model = request,
            contentDescription = null,
            contentScale = contentScale,
            alignment = alignment,
            colorFilter = colorFilter,
            modifier = Modifier.fillMaxSize(),
        )
        if (moreCount > 0) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(overlayScrim),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "+$moreCount",
                    color = overlayContent,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        } else if (badge != null) {
            Text(
                text = badge,
                color = overlayContent,
                fontSize = 10.sp,
                lineHeight = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp)
                    .background(overlayScrim, badgeShape)
                    .padding(horizontal = 6.dp, vertical = 2.5.dp),
            )
        }
    }
}
