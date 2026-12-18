package com.example.c001apk.compose.ui.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.viewinterop.AndroidView
import com.example.c001apk.compose.constant.Constants.SUFFIX_THUMBNAIL
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.ui.theme.LocalIosColors
import com.example.c001apk.compose.util.HeaderSanitizer
import com.example.c001apk.compose.util.ImageShowUtil.getImageLp
import com.example.c001apk.compose.view.NineGridImageView

private data class PreparedNineImages(
    val urlList: List<String>,
    val imgWidth: Int,
    val imgHeight: Int,
)

/**
 * Created by bggRGjQaUbCoE on 2024/6/5
 */
@Composable
fun NineImageView(
    modifier: Modifier = Modifier,
    pic: String?,
    picArr: List<String>?,
    feedType: String?,
    isSingle: Boolean = false
) {
    val prefs = LocalUserPreferences.current
    val ios = LocalIosColors.current
    val isDarkMode = prefs.isDarkMode()

    val primaryContainer = MaterialTheme.colorScheme.primaryContainer.toArgb()
    val onPrimaryContainer = MaterialTheme.colorScheme.onPrimaryContainer.toArgb()
    val placeholderColor = ios.artworkPlaceholder.toArgb()
    val borderColor = ios.artworkBorder.toArgb()
    val imageScrimColor = ios.imageScrim.toArgb()
    val badgeScrimColor = ios.mediaOverlayScrim.toArgb()
    val badgeContentColor = ios.mediaOverlayContent.toArgb()
    val safeUserAgent = remember(prefs.userAgent, prefs.versionName, prefs.versionCode) {
        HeaderSanitizer.safeUserAgent(prefs.userAgent, prefs.versionName, prefs.versionCode)
    }

    val prepared = remember(pic, picArr, feedType) {
        if (picArr.isNullOrEmpty()) {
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
    }

    AndroidView(
        modifier = modifier,
        factory = {
            NineGridImageView(it)
        },
        onReset = {
            it.resetForReuse()
        },
        update = { imageView ->
            imageView.colorPrimaryContainer = primaryContainer
            imageView.colorOnPrimaryContainer = onPrimaryContainer
            imageView.isDarkMode = isDarkMode
            imageView.imageFilterEnabled = prefs.imageFilter
            imageView.darkScrimColor = imageScrimColor
            imageView.placeholderColor = placeholderColor
            imageView.contourBorderColor = borderColor
            imageView.badgeScrimColor = badgeScrimColor
            imageView.badgeContentColor = badgeContentColor
            imageView.isSingle = isSingle
            imageView.userAgent = safeUserAgent
            imageView.imgWidth = prepared.imgWidth
            imageView.imgHeight = prepared.imgHeight
            imageView.setUrlList(prepared.urlList)
        }
    )
}