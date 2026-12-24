package com.example.c001apk.compose.ui.component

import android.annotation.SuppressLint
import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build.VERSION.SDK_INT
import android.os.Environment
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.URLUtil
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewFeature
import com.example.c001apk.compose.constant.Constants.APP_ID
import com.example.c001apk.compose.constant.Constants.UTF8
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.ui.theme.LocalIosColors
import com.example.c001apk.compose.ui.webview.ActionType
import com.example.c001apk.compose.util.CaptchaDiagLog
import com.example.c001apk.compose.util.CookieUtil
import com.example.c001apk.compose.util.HeaderSanitizer
import com.example.c001apk.compose.util.SessionCookieStore
import com.example.c001apk.compose.util.WebCookieCleaner
import com.example.c001apk.compose.util.copyText
import com.example.c001apk.compose.util.decode
import com.example.c001apk.compose.util.makeToast
import com.example.c001apk.compose.util.openInBrowser
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.net.URISyntaxException

/**
 * Created by bggRGjQaUbCoE on 2024/6/9
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebView(
    modifier: Modifier = Modifier,
    url: String,
    isLogin: Boolean,
    onBack: Boolean,
    onBackReset: () -> Unit,
    actionType: ActionType = ActionType.NONE,
    resetActionType: () -> Unit,
    onFinishLogin: (String) -> Unit,
    onFinish: () -> Unit,
    onUpdateProgress: (Float) -> Unit,
    onUpdateTitle: (String) -> Unit,
    onShowSnackbar: (String) -> Unit,
) {

    val ios = LocalIosColors.current
    val prefs = LocalUserPreferences.current
    val isDarkMode = ios.isDark
    val canvasColorArgb = ios.bgCanvas.toArgb()
    val sanitizedUserAgent = HeaderSanitizer.safeUserAgent(
        userAgent = prefs.userAgent,
        versionName = prefs.versionName,
        versionCode = prefs.versionCode,
    )
    val latestOnFinishLogin by rememberUpdatedState(onFinishLogin)
    val latestOnFinish by rememberUpdatedState(onFinish)
    val latestOnUpdateProgress by rememberUpdatedState(onUpdateProgress)
    val latestOnUpdateTitle by rememberUpdatedState(onUpdateTitle)
    val latestOnShowSnackbar by rememberUpdatedState(onShowSnackbar)

    fun syncWebViewTheme(webView: WebView) {
        webView.setBackgroundColor(canvasColorArgb)
        runCatching {
            if (SDK_INT >= 32 && WebViewFeature.isFeatureSupported(WebViewFeature.ALGORITHMIC_DARKENING)) {
                WebSettingsCompat.setAlgorithmicDarkeningAllowed(webView.settings, isDarkMode)
            }
            if (SDK_INT < 33 && WebViewFeature.isFeatureSupported(WebViewFeature.FORCE_DARK)) {
                WebSettingsCompat.setForceDark(
                    webView.settings,
                    if (isDarkMode) WebSettingsCompat.FORCE_DARK_ON else WebSettingsCompat.FORCE_DARK_OFF
                )
            }
        }
    }

    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { context ->
            WebView(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )

                settings.apply {
                    javaScriptEnabled = true
                    blockNetworkImage = false
                    mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                    domStorageEnabled = true
                    setSupportZoom(true)
                    builtInZoomControls = true
                    displayZoomControls = false
                    cacheMode = WebSettings.LOAD_NO_CACHE
                    defaultTextEncodingName = UTF8
                    allowContentAccess = true
                    useWideViewPort = true
                    loadWithOverviewMode = true
                    javaScriptCanOpenWindowsAutomatically = true
                    loadsImagesAutomatically = true
                    allowFileAccess = false
                    userAgentString = sanitizedUserAgent
                }
                syncWebViewTheme(this)

                var isReleased = false

                val applyCookiesAndLoad: () -> Unit = {
                    if (!isReleased) {
                        val cm = CookieManager.getInstance()
                        if (prefs.isLogin) {
                            if (prefs.szlmId.isNotBlank()) {
                                cm.setCookie(".coolapk.com", "DID=${prefs.szlmId}")
                            }
                            cm.setCookie(".coolapk.com", "forward=https://www.coolapk.com")
                            cm.setCookie(".coolapk.com", "displayVersion=v14")
                            cm.setCookie(".coolapk.com", "uid=${prefs.uid}")
                            cm.setCookie(".coolapk.com", "username=${prefs.username}")
                            cm.setCookie(".coolapk.com", "token=${prefs.token}")
                        } else {
                            WebCookieCleaner.clearCoolapkCookies()
                        }
                        val sessId = SessionCookieStore.normalizeSessId(CookieUtil.SESSID)
                        if (sessId.isNotEmpty()) {
                            cm.setCookie(".coolapk.com", sessId)
                        }
                        SessionCookieStore.snapshotExtraCookies().forEach { (name, value) ->
                            cm.setCookie(".coolapk.com", "$name=$value")
                        }
                        loadUrl(url, mapOf("X-Requested-With" to APP_ID))
                    }
                }

                CookieManager.getInstance().let { cm ->
                    cm.setAcceptCookie(true)
                    cm.setAcceptThirdPartyCookies(this@apply, true)
                }

                setDownloadListener { downloadUrl, userAgent, contentDisposition, mimetype, _ ->
                    if (isReleased) return@setDownloadListener
                    val fileName = URLUtil.guessFileName(downloadUrl, contentDisposition, mimetype).decode
                    MaterialAlertDialogBuilder(context).apply {
                        setTitle("确定下载文件吗？")
                        setMessage(fileName)
                        setNeutralButton("外部打开") { _, _ ->
                            context.openInBrowser(downloadUrl)
                        }
                        setNegativeButton("取消", null)
                        setPositiveButton("确定") { _, _ ->
                            try {
                                val cookieHeader = CookieManager.getInstance().getCookie(downloadUrl)
                                    ?.let { HeaderSanitizer.sanitizeHeaderValue(it) }
                                val safeDownloadUa = HeaderSanitizer.safeUserAgent(userAgent)
                                val request = DownloadManager.Request(Uri.parse(downloadUrl))
                                    .setMimeType(mimetype)
                                    .apply {
                                        if (!cookieHeader.isNullOrEmpty()) {
                                            addRequestHeader("cookie", cookieHeader)
                                        }
                                    }
                                    .addRequestHeader("User-Agent", safeDownloadUa)
                                    .setTitle(fileName)
                                    .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                                    .setDestinationInExternalPublicDir(
                                        Environment.DIRECTORY_DOWNLOADS,
                                        fileName
                                    )
                                val downloadManager =
                                    context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                                downloadManager.enqueue(request)
                            } catch (e: Exception) {
                                context.makeToast("下载失败")
                                context.copyText(downloadUrl)
                                e.printStackTrace()
                            }
                        }
                        show()
                    }
                }

                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, loadedUrl: String?) {
                        super.onPageFinished(view, loadedUrl)
                        if (isReleased || loadedUrl.isNullOrBlank()) return
                        val host = runCatching { Uri.parse(loadedUrl).host.orEmpty() }.getOrDefault("")
                        if (host == "coolapk.com" || host.endsWith(".coolapk.com")) {
                            val cookieStr = CookieManager.getInstance().getCookie(loadedUrl)
                            SessionCookieStore.updateFromCookieHeader(cookieStr)
                            CaptchaDiagLog.i(
                                "webview_sync host=$host sess=${CaptchaDiagLog.sessTag(CookieUtil.SESSID)} extraKeys=${SessionCookieStore.snapshotExtraCookies().map { it.first }}"
                            )
                        }
                    }

                    override fun shouldOverrideUrlLoading(
                        webView: WebView?, request: WebResourceRequest?
                    ): Boolean {
                        if (isReleased) return true

                        request?.let {
                            val requestUrl = request.url.toString()

                            if (isLogin && requestUrl == "https://www.coolapk.com/") {
                                val cookie = CookieManager.getInstance().getCookie(requestUrl).orEmpty()
                                SessionCookieStore.updateFromCookieHeader(cookie)
                                latestOnFinishLogin(cookie)
                            }

                            try {
                                //处理intent协议
                                if (requestUrl.startsWith("intent://")) {
                                    val intent: Intent
                                    try {
                                        intent =
                                            Intent.parseUri(requestUrl, Intent.URI_INTENT_SCHEME)
                                        intent.addCategory("android.intent.category.BROWSABLE")
                                        intent.component = null
                                        intent.selector = null
                                        val resolves =
                                            context.packageManager.queryIntentActivities(
                                                intent,
                                                0
                                            )
                                        if (resolves.size > 0) {
                                            ContextCompat.startActivity(context, intent, null)
                                        }
                                        return true
                                    } catch (e: URISyntaxException) {
                                        e.printStackTrace()
                                    }
                                }
                                // 处理自定义scheme协议
                                if (!requestUrl.startsWith("http")) {
                                    latestOnShowSnackbar(requestUrl)
                                    return true
                                }
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                        return super.shouldOverrideUrlLoading(webView, request)
                    }
                }

                webChromeClient = object : WebChromeClient() {
                    override fun onCloseWindow(window: WebView?) {
                        super.onCloseWindow(window)
                        if (!isReleased) latestOnFinish()
                    }

                    override fun onProgressChanged(view: WebView?, newProgress: Int) {
                        if (!isReleased) latestOnUpdateProgress(newProgress / 100f)
                    }

                    override fun onReceivedTitle(view: WebView, title: String) {
                        super.onReceivedTitle(view, title)
                        if (!isReleased) latestOnUpdateTitle(title)
                    }
                }

                tag = { isReleased = true }
                applyCookiesAndLoad()
            }
        },
        onRelease = { webView ->
            (webView.tag as? Function0<*>)?.invoke()
            webView.tag = null
            webView.setDownloadListener(null)
            webView.stopLoading()
            webView.webChromeClient = null
            webView.webViewClient = WebViewClient()
            webView.destroy()
        },
        update = { webView ->
            syncWebViewTheme(webView)
            if (webView.settings.userAgentString != sanitizedUserAgent) {
                webView.settings.userAgentString = sanitizedUserAgent
            }

            when (actionType) {
                ActionType.REFRESH -> {
                    resetActionType()
                    webView.reload()
                }

                ActionType.COPY -> {
                    resetActionType()
                    webView.context.copyText(webView.url)
                }

                ActionType.OPEN -> {
                    resetActionType()
                    webView.url?.let { webView.context.openInBrowser(it) }
                }

                ActionType.CLEAN -> {
                    resetActionType()
                    webView.clearHistory()
                    webView.clearCache(true)
                    webView.clearFormData()
                    webView.context.makeToast("清除缓存成功")
                }

                ActionType.NONE -> {}
            }


            if (onBack) {
                onBackReset()
                if (webView.canGoBack())
                    webView.goBack()
                else
                    onFinish()
            }
        }
    )

}