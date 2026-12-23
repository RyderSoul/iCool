package com.example.c001apk.compose.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.example.c001apk.compose.BuildConfig
import com.example.c001apk.compose.logic.repository.ApkInstallResult
import com.example.c001apk.compose.logic.repository.AppUpdateInfo
import com.example.c001apk.compose.logic.repository.AppUpdateManager
import com.example.c001apk.compose.logic.repository.AppUpdateState
import com.example.c001apk.compose.ui.theme.IosRadii
import com.example.c001apk.compose.ui.theme.IosTagPill
import com.example.c001apk.compose.ui.theme.LocalIosColors
import com.example.c001apk.compose.util.AppVersionComparator
import com.example.c001apk.compose.util.makeToast
import com.example.c001apk.compose.util.openInBrowser

@Composable
fun AppUpdateDialogHost(
    updateState: AppUpdateState,
    appUpdateManager: AppUpdateManager,
) {
    val context = LocalContext.current
    val ios = LocalIosColors.current

    when (updateState) {
        is AppUpdateState.UpToDate -> LaunchedEffect(updateState) {
            context.makeToast("已是最新版本 ${AppVersionComparator.normalizeDisplayVersion(updateState.currentVersion)}")
            appUpdateManager.clearTransientFeedback()
        }

        is AppUpdateState.Available -> {
            val info = updateState.info
            AlertDialog(
                onDismissRequest = { appUpdateManager.dismissDialog() },
                shape = RoundedCornerShape(26.dp),
                containerColor = ios.surfaceCard,
                title = {
                    UpdateDialogHeader(info = info)
                },
                text = {
                    UpdateDialogBody(info = info)
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            if (info.apkDownloadUrl != null) {
                                appUpdateManager.startDownload(info)
                            } else {
                                context.openInBrowser(info.releasePageUrl)
                                appUpdateManager.dismissDialog()
                            }
                        }
                    ) {
                        Text(
                            text = if (info.apkDownloadUrl != null) "立即更新" else "前往下载",
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                },
                dismissButton = {
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        TextButton(onClick = { appUpdateManager.ignoreVersion(info.tagName) }) {
                            Text(text = "忽略此版", color = ios.labelTertiary)
                        }
                        TextButton(onClick = { appUpdateManager.dismissDialog() }) {
                            Text(text = "稍后", color = ios.labelSecondary)
                        }
                    }
                },
            )
        }

        is AppUpdateState.Downloading -> {
            val info = updateState.info
            val progress = if (updateState.totalBytes > 0L) {
                (updateState.downloadedBytes.toFloat() / updateState.totalBytes.toFloat())
                    .coerceIn(0f, 1f)
            } else {
                null
            }
            AlertDialog(
                onDismissRequest = {},
                shape = RoundedCornerShape(26.dp),
                containerColor = ios.surfaceCard,
                title = {
                    UpdateDialogHeader(info = info, subtitle = "正在下载安装包…")
                },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (progress != null) {
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(99.dp)),
                                strokeCap = StrokeCap.Round,
                            )
                        } else {
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(99.dp)),
                                strokeCap = StrokeCap.Round,
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            val downloadedText = AppVersionComparator.formatFileSize(updateState.downloadedBytes)
                                .ifEmpty { "0 KB" }
                            val totalText = AppVersionComparator.formatFileSize(updateState.totalBytes)
                            Text(
                                text = if (totalText.isNotEmpty()) "$downloadedText / $totalText" else downloadedText,
                                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                color = ios.labelSecondary,
                            )
                            if (progress != null) {
                                Text(
                                    text = "${(progress * 100).toInt()}%",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            appUpdateManager.cancelDownload()
                            appUpdateManager.dismissDialog()
                            context.openInBrowser(info.apkDownloadUrl ?: info.releasePageUrl)
                        }
                    ) {
                        Text(text = "浏览器下载", color = ios.labelSecondary)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { appUpdateManager.cancelDownload() }) {
                        Text(text = "取消下载", color = ios.accentRed)
                    }
                },
            )
        }

        is AppUpdateState.ReadyToInstall -> {
            val info = updateState.info
            var attempted by rememberSaveable(info.tagName) { mutableStateOf(false) }
            var launching by remember { mutableStateOf(false) }
            fun install() {
                if (launching) return
                attempted = true
                launching = true
                when (appUpdateManager.installApk(context, updateState.apkFile)) {
                    ApkInstallResult.NEED_PERMISSION ->
                        context.makeToast("请开启「允许安装未知应用」权限后返回点击立即安装")
                    ApkInstallResult.FAILED -> {
                        launching = false
                        context.makeToast("无法调起系统安装器，可尝试浏览器下载")
                    }
                    ApkInstallResult.LAUNCHED -> Unit
                }
            }
            LifecycleResumeEffect(updateState) {
                if (!attempted) install()
                onPauseOrDispose { launching = false }
            }
            AlertDialog(
                onDismissRequest = { appUpdateManager.dismissDialog() },
                shape = RoundedCornerShape(26.dp),
                containerColor = ios.surfaceCard,
                title = {
                    UpdateDialogHeader(info = info, subtitle = "下载完成，准备安装")
                },
                text = {
                    Text(
                        text = "安装包 ${info.apkFileName ?: "${info.displayVersion}.apk"} 已就绪。如未自动弹出安装界面，请点击下方「立即安装」。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ios.labelSecondary,
                    )
                },
                confirmButton = {
                    TextButton(onClick = ::install, enabled = !launching) {
                        Text(text = "立即安装", fontWeight = FontWeight.SemiBold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { appUpdateManager.dismissDialog() }) {
                        Text(text = "稍后", color = ios.labelSecondary)
                    }
                },
            )
        }

        is AppUpdateState.Error -> {
            if (updateState.manual) {
                val info = updateState.info
                AlertDialog(
                    onDismissRequest = { appUpdateManager.dismissDialog() },
                    shape = RoundedCornerShape(26.dp),
                    containerColor = ios.surfaceCard,
                    title = {
                        Text(
                            text = if (info != null) "下载遇到问题" else "检查更新失败",
                            style = MaterialTheme.typography.titleLarge,
                            color = ios.labelPrimary,
                        )
                    },
                    text = {
                        Text(
                            text = updateState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ios.labelSecondary,
                        )
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                if (info != null) {
                                    appUpdateManager.startDownload(info)
                                } else {
                                    appUpdateManager.checkForUpdate(manual = true)
                                }
                            }
                        ) {
                            Text(text = "重试", fontWeight = FontWeight.SemiBold)
                        }
                    },
                    dismissButton = {
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            if (info != null) {
                                TextButton(
                                    onClick = {
                                        context.openInBrowser(info.apkDownloadUrl ?: info.releasePageUrl)
                                        appUpdateManager.dismissDialog()
                                    }
                                ) {
                                    Text(text = "浏览器下载", color = ios.accentBlue)
                                }
                            }
                            TextButton(onClick = { appUpdateManager.dismissDialog() }) {
                                Text(text = "关闭", color = ios.labelSecondary)
                            }
                        }
                    },
                )
            }
        }

        else -> Unit
    }
}

@Composable
private fun UpdateDialogHeader(
    info: AppUpdateInfo,
    subtitle: String? = null,
) {
    val ios = LocalIosColors.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = subtitle ?: "发现新版本",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = ios.labelPrimary,
            )
            IosTagPill(
                text = info.displayVersion,
                containerColor = MaterialTheme.colorScheme.primary.copy(
                    alpha = if (ios.isDark) 0.22f else 0.13f
                ),
                contentColor = MaterialTheme.colorScheme.primary,
            )
        }
        val currentDisplay = AppVersionComparator.normalizeDisplayVersion(BuildConfig.VERSION_NAME)
        val sizeText = AppVersionComparator.formatFileSize(info.apkSizeBytes)
        Text(
            text = buildString {
                append("当前 $currentDisplay → ${info.displayVersion}")
                if (sizeText.isNotEmpty()) {
                    append("  ·  $sizeText")
                }
            },
            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
            color = ios.labelSecondary,
        )
    }
}

@Composable
private fun UpdateDialogBody(info: AppUpdateInfo) {
    val ios = LocalIosColors.current
    val context = LocalContext.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 220.dp)
                .clip(RoundedCornerShape(IosRadii.SearchField))
                .background(ios.surfaceElevated)
                .border(0.5.dp, ios.cardBorder, RoundedCornerShape(IosRadii.SearchField))
                .padding(12.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = info.releaseNotes,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 13.5.sp,
                    lineHeight = 20.sp,
                ),
                color = ios.labelPrimary,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            TextButton(
                onClick = {
                    context.openInBrowser(info.releasePageUrl)
                }
            ) {
                Text(
                    text = "查看发布页",
                    style = MaterialTheme.typography.labelMedium,
                    color = ios.labelSecondary,
                )
            }
        }
    }
}
