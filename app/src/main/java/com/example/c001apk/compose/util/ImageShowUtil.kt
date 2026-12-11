package com.example.c001apk.compose.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build.VERSION.SDK_INT
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.widget.ImageView
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.c001apk.compose.R
import com.example.c001apk.compose.constant.Constants.SUFFIX_THUMBNAIL
import com.example.c001apk.compose.ui.viewer.ImageViewerActivity
import com.example.c001apk.compose.view.NineGridImageView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

object ImageShowUtil {

    fun startBigImgView(
        nineGridView: NineGridImageView,
        imageView: ImageView,
        urlList: List<String>,
        position: Int,
        cookie: String? = null,
        userAgent: String? = null,
    ) {
        val thumbnailList = urlList.map { it.http2https }
        val originList = urlList.map {
            if (it.endsWith(SUFFIX_THUMBNAIL)) it.removeSuffix(SUFFIX_THUMBNAIL).http2https
            else it.http2https
        }
        ImageViewerActivity.start(
            context = imageView.context,
            thumbnailUrls = thumbnailList,
            originUrls = originList,
            initialPosition = position,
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

    fun startBigImgViewSimple(
        imageView: ImageView,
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
            context = imageView.context,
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
        CoroutineScope(Dispatchers.IO).launch {
            checkImageExist(context, url, true, userAgent)
        }
    }

    internal fun saveAllImages(
        context: Context,
        urlList: List<String>,
        userAgent: String?,
    ) {
        if (urlList.isEmpty()) return
        CoroutineScope(Dispatchers.IO).launch {
            urlList.forEachIndexed { index, itemUrl ->
                checkImageExist(context, itemUrl, index == urlList.lastIndex, userAgent)
            }
        }
    }

    internal fun shareImageUrl(
        context: Context,
        url: String,
        userAgent: String?,
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            val filename = extractFileName(url)
            if (checkShareImageExist(context, filename)) {
                withContext(Dispatchers.Main) {
                    shareImage(
                        context,
                        File(context.externalCacheDir, "imageShare/$filename"),
                        null
                    )
                }
            } else {
                ImageDownloadUtil.downloadImage(
                    context,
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
            ContextCompat.startActivity(context, Intent.createChooser(intent, title), null)
        } catch (e: ActivityNotFoundException) {
            Handler(Looper.getMainLooper()).post {
                context.makeToast("图片分享失败")
            }
            e.printStackTrace()
        }
    }

    fun getImageLp(url: String): Pair<Int, Int> {
        var imgWidth = 1
        var imgHeight = 1
        val at = url.lastIndexOf("@")
        val x = url.lastIndexOf("x")
        val dot = url.lastIndexOf(".")
        if (at != -1 && x > at + 1 && dot > x + 1) {
            imgWidth = url.substring(at + 1, x).toIntOrNull()?.takeIf { it > 0 } ?: 1
            imgHeight = url.substring(x + 1, dot).toIntOrNull()?.takeIf { it > 0 } ?: 1
        }
        return Pair(imgWidth, imgHeight)
    }

}