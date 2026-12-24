package com.example.c001apk.compose.ui.captcha

import android.annotation.SuppressLint
import android.os.Build.VERSION.SDK_INT
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import com.example.c001apk.compose.logic.network.CaptchaV2Coordinator
import com.example.c001apk.compose.logic.repository.UserPreferencesRepository
import com.example.c001apk.compose.ui.theme.C001apkComposeTheme
import com.example.c001apk.compose.ui.theme.IosHairlineDivider
import com.example.c001apk.compose.ui.theme.IosRadii
import com.example.c001apk.compose.ui.theme.LocalIosColors
import dagger.hilt.android.AndroidEntryPoint
import org.json.JSONObject
import javax.inject.Inject

/**
 * Interactive NetEase Yidun (V2) verification host for Coolapk `err_request_captcha_v2`.
 * The user completes the official slider/challenge manually; upon verification the widget
 * posts its single-use token over a scoped WebMessageListener back to [CaptchaV2Coordinator].
 */
@AndroidEntryPoint
class CaptchaV2Activity : ComponentActivity() {

    @Inject
    lateinit var userPreferencesRepository: UserPreferencesRepository

    private var requestId: String? = null

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        requestId = intent.getStringExtra(CaptchaV2Coordinator.EXTRA_REQUEST_ID)
        val pending = CaptchaV2Coordinator.pending(requestId)
        if (pending == null) {
            finish()
            return
        }
        pending.result.whenComplete { _, _ ->
            runOnUiThread {
                if (!isDestroyed && !isFinishing) {
                    finish()
                }
            }
        }

        setContent {
            val userPreferences by userPreferencesRepository.data
                .collectAsStateWithLifecycle(
                    initialValue = null,
                    lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current,
                )
            val preferences = userPreferences ?: return@setContent

            C001apkComposeTheme(
                darkTheme = preferences.isDarkMode(),
                themeType = preferences.themeType,
                seedColor = preferences.seedColor,
                materialYou = preferences.materialYou,
                pureBlack = preferences.pureBlack,
                paletteStyle = preferences.paletteStyle,
                fontScale = preferences.fontScale,
                contentScale = preferences.contentScale,
            ) {
                val ios = LocalIosColors.current
                var reloadKey by remember { mutableIntStateOf(0) }
                val supportsWebMessage = remember {
                    WebViewFeature.isFeatureSupported(WebViewFeature.WEB_MESSAGE_LISTENER)
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = ios.bgGrouped,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            IconButton(onClick = { finish() }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "关闭",
                                    tint = ios.labelPrimary,
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "酷安安全验证",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                    color = ios.labelPrimary,
                                )
                            }
                            IconButton(onClick = { reloadKey++ }) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "重新加载",
                                    tint = ios.labelPrimary,
                                )
                            }
                        }

                        IosHairlineDivider()

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = "请完成下方的网易易盾人机验证，验证通过后将自动返回并加载内容。",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 13.sp,
                                    lineHeight = 19.sp,
                                ),
                                color = ios.labelSecondary,
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .clip(RoundedCornerShape(IosRadii.Card))
                                    .background(ios.surfaceCard)
                                    .border(
                                        width = 0.5.dp,
                                        color = ios.cardBorder,
                                        shape = RoundedCornerShape(IosRadii.Card),
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (!supportsWebMessage) {
                                    Text(
                                        text = "当前系统 WebView 版本过旧，暂不支持安全验证组件，请升级 Android System WebView 后重试。",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ios.labelSecondary,
                                        modifier = Modifier.padding(24.dp),
                                    )
                                } else {
                                    val bgHex = ios.surfaceCard.toCssHex()
                                    val textHex = ios.labelPrimary.toCssHex()
                                    val subTextHex = ios.labelSecondary.toCssHex()
                                    val isDark = ios.isDark
                                    val cardArgb = ios.surfaceCard.toArgb()

                                    key(reloadKey, isDark) {
                                        AndroidView(
                                            modifier = Modifier.fillMaxSize(),
                                            factory = { context ->
                                                WebView(context).apply {
                                                    layoutParams = ViewGroup.LayoutParams(
                                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                                    )
                                                    setBackgroundColor(cardArgb)
                                                    settings.apply {
                                                        javaScriptEnabled = true
                                                        domStorageEnabled = true
                                                        allowFileAccess = false
                                                        allowContentAccess = false
                                                        javaScriptCanOpenWindowsAutomatically = false
                                                        mixedContentMode =
                                                            WebSettings.MIXED_CONTENT_NEVER_ALLOW
                                                    }
                                                    runCatching {
                                                        if (SDK_INT >= 32 && WebViewFeature.isFeatureSupported(
                                                                WebViewFeature.ALGORITHMIC_DARKENING
                                                            )
                                                        ) {
                                                            WebSettingsCompat.setAlgorithmicDarkeningAllowed(
                                                                settings,
                                                                isDark,
                                                            )
                                                        }
                                                    }
                                                    CookieManager.getInstance().let { cm ->
                                                        cm.setAcceptCookie(true)
                                                        cm.setAcceptThirdPartyCookies(this, true)
                                                    }
                                                    webViewClient = object : WebViewClient() {
                                                        override fun shouldOverrideUrlLoading(
                                                            view: WebView?,
                                                            request: WebResourceRequest?,
                                                        ): Boolean {
                                                            return request?.isForMainFrame == true
                                                        }
                                                    }
                                                    WebViewCompat.addWebMessageListener(
                                                        this,
                                                        "CaptchaResult",
                                                        setOf(SYNTHETIC_ORIGIN),
                                                    ) { _, message, _, isMainFrame, _ ->
                                                        if (isMainFrame) {
                                                            pending.challenge
                                                                .formatProof(message.data.orEmpty())
                                                                ?.let { proof ->
                                                                    CaptchaV2Coordinator.complete(
                                                                        pending.id,
                                                                        proof,
                                                                    )
                                                                }
                                                        }
                                                    }
                                                    loadDataWithBaseURL(
                                                        "$SYNTHETIC_ORIGIN/",
                                                        buildCaptchaHtml(
                                                            captchaId = pending.challenge.captchaId,
                                                            bgHex = bgHex,
                                                            textHex = textHex,
                                                            subTextHex = subTextHex,
                                                            isDark = isDark,
                                                        ),
                                                        "text/html",
                                                        "UTF-8",
                                                        null,
                                                    )
                                                }
                                            },
                                            onRelease = { webView ->
                                                webView.stopLoading()
                                                webView.destroy()
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        if (!isChangingConfigurations) {
            requestId?.let { CaptchaV2Coordinator.complete(it, null) }
        }
        super.onDestroy()
    }

    private fun Color.toCssHex(): String {
        val rgb = toArgb() and 0xFFFFFF
        return String.format("#%06X", rgb)
    }

    private fun buildCaptchaHtml(
        captchaId: String,
        bgHex: String,
        textHex: String,
        subTextHex: String,
        isDark: Boolean,
    ): String {
        val scheme = if (isDark) "dark" else "light"
        return """
            <!doctype html>
            <html lang="zh-CN">
            <head>
              <meta charset="utf-8">
              <meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no">
              <style>
                :root { color-scheme: $scheme; }
                * { box-sizing: border-box; }
                html, body {
                  margin: 0;
                  padding: 0;
                  width: 100%;
                  min-height: 100%;
                  background: $bgHex;
                  color: $textHex;
                  font-family: -apple-system, BlinkMacSystemFont, "PingFang SC", sans-serif;
                }
                .wrap {
                  display: flex;
                  flex-direction: column;
                  align-items: center;
                  padding: 20px 16px 28px;
                  gap: 16px;
                }
                #status {
                  margin: 0;
                  font-size: 14px;
                  line-height: 1.5;
                  color: $subTextHex;
                  text-align: center;
                }
                #captcha {
                  width: 100%;
                  display: flex;
                  justify-content: center;
                }
              </style>
            </head>
            <body>
              <div class="wrap">
                <p id="status">正在加载网易易盾验证组件…</p>
                <div id="captcha"></div>
              </div>
              <script>
                function setStatus(text) {
                  var el = document.getElementById('status');
                  if (el) el.textContent = text;
                }
                var loadTimer = setTimeout(function() {
                  setStatus('验证组件加载超时，请点击右上角刷新重试');
                }, 15000);
                var script = document.createElement('script');
                script.src = 'https://cstaticdun.126.net/load.min.js';
                script.onerror = function() {
                  clearTimeout(loadTimer);
                  setStatus('验证组件脚本加载失败，请检查网络或点击右上角刷新');
                };
                script.onload = function() {
                  try {
                    initNECaptcha(
                      {
                        captchaId: ${JSONObject.quote(captchaId)},
                        element: '#captcha',
                        protocol: 'https',
                        mode: 'embed',
                        apiVersion: 2,
                        width: Math.min(320, Math.max(260, window.innerWidth - 36)) + 'px',
                        lang: 'zh-CN',
                        onVerify: function(err, data) {
                          if (!err && data && data.validate) {
                            setStatus('验证通过，正在返回…');
                            window.CaptchaResult.postMessage(data.validate);
                          } else if (err) {
                            setStatus('验证未通过，请重试');
                          }
                        }
                      },
                      function() {
                        clearTimeout(loadTimer);
                        setStatus('请拖动滑块或按提示完成人机验证');
                      },
                      function() {
                        clearTimeout(loadTimer);
                        setStatus('验证组件初始化失败，请点击右上角刷新');
                      }
                    );
                  } catch (e) {
                    clearTimeout(loadTimer);
                    setStatus('验证组件初始化异常，请点击右上角刷新');
                  }
                };
                document.head.appendChild(script);
              </script>
            </body>
            </html>
        """.trimIndent()
    }

    companion object {
        private const val SYNTHETIC_ORIGIN = "https://captcha.icool.invalid"
    }
}
