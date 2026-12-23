package com.example.c001apk.compose.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build.VERSION.SDK_INT
import android.os.Environment
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.c001apk.compose.R
import com.example.c001apk.compose.constant.Constants.SUFFIX_THUMBNAIL
import com.example.c001apk.compose.ui.viewer.ImageViewerActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

object ImageShowUtil {

    /**
     * View-free entry used by the pure Compose nine-grid. Same thumbnail / origin mapping as the
     * legacy nine-grid: list items keep their `.s.jpg` thumbnail for the placeholder and the
     * suffix is stripped for the original image.
     */
    fun startBigImgView(
        context: Context,
        urlList: List<String>,
        position: Int,
        cookie: String? = null,
        userAgent: String? = null,
    ) {
        if (urlList.isEmpty()) return
        val thumbnailList = urlList.map { it.http2https }
        val originList = urlList.map {
            if (it.endsWith(SUFFIX_THUMBNAIL)) it.removeSuffix(SUFFIX_THUMBNAIL).http2https
            else it.http2https
        }
        ImageViewerActivity.start(
            context = context,
            thumbnailUrls = thumbnailList,
            originUrls = originList,
            initialPosition = position.coerceIn(0, urlList.lastIndex),
            cookie = cookie,
            userAgent = userAgent,
        )
    }

    fun startBigImgViewSimple(
        context: Context,
        urlList: List<String>,
        cookie: String? = null,
        userAgent: String? = null,
    ) {
        val thumbnailList = urlList.map {
            val httpsUrl = it.http2https
            if (httpsUrl.endsWith(SUFFIX_THUMBNAIL)) httpsUrl else "$httpsUrl$SUFFIX_THUMBNAIL"
        }
        val originList = urlList.map {
            val httpsUrl = it.http2https
            if (httpsUrl.endsWith(SUFFIX_THUMBNAIL)) httpsUrl.removeSuffix(SUFFIX_THUMBNAIL) else httpsUrl
        }
        ImageViewerActivity.start(
            context = context,
            thumbnailUrls = thumbnailList,
            originUrls = originList,
            initialPosition = 0,
            cookie = cookie,
            userAgent = userAgent,
        )
    }

    /**
     * View-free single image entry used by the pure Compose [ImageView][com.example.c001apk.compose.ui.component.ImageView].
     * Unlike the `List` overload it does NOT append `.s.jpg`: the given url is its own thumbnail
     * (avatars / covers / chat images have no Coolapk thumbnail variant).
     */
    fun startBigImgViewSimple(
        context: Context,
        url: String,
        cookie: String? = null,
        userAgent: String? = null,
    ) {
        val originUrl = if (url.endsWith(SUFFIX_THUMBNAIL)) {
            url.removeSuffix(SUFFIX_THUMBNAIL)
        } else {
            url
        }
        ImageViewerActivity.start(
            context = context,
            thumbnailUrls = listOf(url),
            originUrls = listOf(originUrl),
            initialPosition = 0,
            cookie = cookie,
            userAgent = userAgent,
        )
    }

    internal fun saveImage(
        context: Context,
        url: String,
        userAgent: String?,
    ) {
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            checkImageExist(appContext, url, true, userAgent)
        }
    }

    internal fun saveAllImages(
        context: Context,
        urlList: List<String>,
        userAgent: String?,
    ) {
        if (urlList.isEmpty()) return
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            urlList.forEachIndexed { index, itemUrl ->
                checkImageExist(appContext, itemUrl, index == urlList.lastIndex, userAgent)
            }
        }
    }

    internal fun shareImageUrl(
        context: Context,
        url: String,
        userAgent: String?,
    ) {
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            val filename = extractFileName(url)
            if (checkShareImageExist(appContext, filename)) {
                withContext(Dispatchers.Main) {
                    shareImage(
                        appContext,
                        File(appContext.externalCacheDir, "imageShare/$filename"),
                        null
                    )
                }
            } else {
                ImageDownloadUtil.downloadImage(
                    appContext,
                    url,
                    filename,
                    isEnd = true,
                    isShare = true,
                    userAgent = userAgent,
                )
            }
        }
    }

    internal fun copyImageUrl(
        context: Context,
        url: String,
    ) {
        context.copyText(url)
    }

    private fun extractFileName(url: String): String {
        val cleanUrl = url.substringBefore('?').substringBefore('#')
        val name = cleanUrl.substringAfterLast('/')
        return name.ifBlank { "image_${url.hashCode()}.jpg" }
    }

    private fun checkShareImageExist(context: Context, filename: String): Boolean {
        val imageCheckDir = File(context.externalCacheDir, "imageShare/$filename")
        return imageCheckDir.exists()
    }

    private suspend fun checkImageExist(
        context: Context,
        url: String,
        isEnd: Boolean,
        userAgent: String?,
    ) {
        val filename = extractFileName(url)
        val path = "${context.getString(R.string.app_name)}/$filename"
        val imageFile = if (SDK_INT >= 29) File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), path
        )
        else File(Environment.getExternalStorageDirectory().toString(), path)
        if (imageFile.exists()) {
            if (isEnd)
                withContext(Dispatchers.Main) {
                    context.makeToast("文件已存在")
                }
        } else {
            ImageDownloadUtil.downloadImage(context, url, filename, isEnd, userAgent = userAgent)
        }
    }

    private fun getFileProvider(context: Context, file: File): Uri {
        val authority = context.packageName + ".fileprovider"
        return FileProvider.getUriForFile(context, authority, file)
    }

    fun shareImage(context: Context, file: File, title: String?) {
        try {
            val contentUri = getFileProvider(context, file)
            val intent = Intent(Intent.ACTION_SEND)
            intent.type = "image/*"
            intent.putExtra(Intent.EXTRA_STREAM, contentUri)
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            val chooser = Intent.createChooser(intent, title).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            ContextCompat.startActivity(context, chooser, null)
        } catch (e: ActivityNotFoundException) {
            Handler(Looper.getMainLooper()).post {
                context.makeToast("图片分享失败")
            }
            e.printStackTrace()
        }
    }

    fun getImageLp(url: String): Pair<Int, Int> {
        val cleanUrl = url.substringBefore('?').substringBefore('#')
        val at = cleanUrl.lastIndexOf('@')
        if (at != -1) {
            val x = cleanUrl.indexOfAny(charArrayOf('x', 'X'), startIndex = at + 1)
            if (x > at + 1) {
                val dot = cleanUrl.indexOf('.', startIndex = x + 1)
                val end = if (dot > x + 1) dot else cleanUrl.length
                val imgWidth = cleanUrl.substring(at + 1, x).toIntOrNull()?.takeIf { it > 0 }
                val imgHeight = cleanUrl.substring(x + 1, end).toIntOrNull()?.takeIf { it > 0 }
                if (imgWidth != null && imgHeight != null) {
                    return Pair(imgWidth, imgHeight)
                }
            }
        }
        return Pair(1, 1)
    }

}