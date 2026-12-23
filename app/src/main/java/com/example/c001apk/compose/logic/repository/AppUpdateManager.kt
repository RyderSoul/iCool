package com.example.c001apk.compose.logic.repository

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.c001apk.compose.BuildConfig
import com.example.c001apk.compose.constant.Constants.ICOOL_RELEASES_API_URL
import com.example.c001apk.compose.constant.Constants.ICOOL_RELEASES_PAGE_URL
import com.example.c001apk.compose.di.BaseHttpClient
import com.example.c001apk.compose.logic.model.GithubRelease
import com.example.c001apk.compose.util.AppVersionComparator
import com.example.c001apk.compose.util.longVersionCodeCompat
import com.google.gson.Gson
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.Call
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

data class AppUpdateInfo(
    val tagName: String,
    val displayVersion: String,
    val title: String,
    val releaseNotes: String,
    val releasePageUrl: String,
    val apkDownloadUrl: String?,
    val apkFileName: String?,
    val apkSizeBytes: Long,
)

sealed interface AppUpdateState {
    data object Idle : AppUpdateState
    data class Checking(val manual: Boolean) : AppUpdateState
    data class UpToDate(val currentVersion: String) : AppUpdateState
    data class Available(val info: AppUpdateInfo) : AppUpdateState
    data class Downloading(
        val info: AppUpdateInfo,
        val downloadedBytes: Long,
        val totalBytes: Long,
    ) : AppUpdateState
    data class ReadyToInstall(
        val info: AppUpdateInfo,
        val apkFile: File,
    ) : AppUpdateState
    data class Error(
        val message: String,
        val info: AppUpdateInfo? = null,
        val manual: Boolean = true,
    ) : AppUpdateState
}

enum class ApkInstallResult {
    LAUNCHED,
    NEED_PERMISSION,
    FAILED,
}

@Singleton
class AppUpdateManager @Inject constructor(
    @ApplicationContext private val appContext: Context,
    @BaseHttpClient private val baseHttpClient: OkHttpClient,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val gson = Gson()
    private val prefs by lazy {
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    // Derived from the shared clean base OkHttpClient: shares pool, never sends Coolapk cookies/headers to GitHub.
    private val httpClient by lazy {
        baseHttpClient.newBuilder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .callTimeout(15, TimeUnit.MINUTES)
            .followRedirects(true)
            .followSslRedirects(false)
            .addNetworkInterceptor { chain ->
                val url = chain.request().url
                if (!url.isHttps || url.port != 443 ||
                    (url.host != "api.github.com" && url.host != "github.com" &&
                        !url.host.endsWith(".githubusercontent.com"))
                ) {
                    throw IOException("更新地址不受信任")
                }
                chain.proceed(chain.request())
            }
            .build()
    }

    private val _state = MutableStateFlow<AppUpdateState>(AppUpdateState.Idle)
    val state: StateFlow<AppUpdateState> = _state.asStateFlow()

    private val _availableUpdate = MutableStateFlow<AppUpdateInfo?>(null)
    val availableUpdate: StateFlow<AppUpdateInfo?> = _availableUpdate.asStateFlow()

    private val _hasUnreadUpdate = MutableStateFlow(false)
    val hasUnreadUpdate: StateFlow<Boolean> = _hasUnreadUpdate.asStateFlow()

    private val downloadMutex = Mutex()
    private var activeDownloadCall: Call? = null
    private var hasAutoCheckedInSession = false

    @Synchronized
    fun checkOnLaunchIfNeeded() {
        if (hasAutoCheckedInSession) return
        hasAutoCheckedInSession = true
        val lastChecked = prefs.getLong(KEY_LAST_AUTO_CHECK_MS, 0L)
        if (System.currentTimeMillis() - lastChecked in 0L until AUTO_CHECK_INTERVAL_MS) {
            return
        }
        checkForUpdate(manual = false)
    }

    @Synchronized
    fun checkForUpdate(manual: Boolean) {
        when (val current = _state.value) {
            is AppUpdateState.Checking -> {
                if (manual && !current.manual) _state.value = AppUpdateState.Checking(true)
                return
            }
            is AppUpdateState.Downloading, is AppUpdateState.ReadyToInstall -> return
            else -> Unit
        }
        _state.value = AppUpdateState.Checking(manual)
        scope.launch {
            try {
                val info = fetchUpdate()
                if (!manual) {
                    prefs.edit().putLong(KEY_LAST_AUTO_CHECK_MS, System.currentTimeMillis()).apply()
                }
                val ignoredTag = prefs.getString(KEY_IGNORED_TAG, null)
                synchronized(this@AppUpdateManager) {
                    val showFeedback = (_state.value as? AppUpdateState.Checking)?.manual ?: return@launch
                    _availableUpdate.value = info
                    val isIgnored = info != null && ignoredTag == info.tagName
                    _hasUnreadUpdate.value = info != null && !isIgnored
                    _state.value = when {
                        info == null && showFeedback -> AppUpdateState.UpToDate(BuildConfig.VERSION_NAME)
                        info == null || (!showFeedback && isIgnored) -> AppUpdateState.Idle
                        else -> AppUpdateState.Available(info)
                    }
                }
            } catch (failure: Exception) {
                synchronized(this@AppUpdateManager) {
                    val checking = _state.value as? AppUpdateState.Checking ?: return@launch
                    _state.value = if (checking.manual && failure !is CancellationException) {
                        AppUpdateState.Error("检查更新失败，请检查网络连接（${failure.message ?: "网络异常"}）")
                    } else {
                        AppUpdateState.Idle
                    }
                }
                if (failure is CancellationException) throw failure
            }
        }
    }

    private fun fetchUpdate(): AppUpdateInfo? {
        val request = Request.Builder()
            .url(ICOOL_RELEASES_API_URL)
            .header("Accept", "application/vnd.github+json")
            .header("User-Agent", "iCool/${BuildConfig.VERSION_NAME}")
            .build()
        val call = httpClient.newCall(request)
        call.timeout().timeout(45, TimeUnit.SECONDS)
        val release = call.execute().use { response ->
            if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
            val body = response.body ?: throw IOException("更新信息为空")
            gson.fromJson(body.charStream(), GithubRelease::class.java)
                ?: throw IOException("更新信息格式错误")
        }
        if (release.draft || release.prerelease) return null
        if (AppVersionComparator.parseSemVer(release.tagName) == null) {
            throw IOException("无法识别发布版本号")
        }
        if (!AppVersionComparator.isNewerVersion(BuildConfig.VERSION_NAME, release.tagName)) return null
        val asset = AppVersionComparator.selectBestApkAsset(release.assets.filter {
            it.browserDownloadUrl.startsWith("$ICOOL_RELEASES_PAGE_URL/download/", ignoreCase = true)
        })
        val version = AppVersionComparator.normalizeDisplayVersion(release.tagName)
        return AppUpdateInfo(
            tagName = release.tagName.trim(),
            displayVersion = version,
            title = release.name.orEmpty().trim().ifBlank { "发现新版本 $version" },
            releaseNotes = AppVersionComparator.formatReleaseNotes(release.body),
            releasePageUrl = release.htmlUrl.takeIf {
                it.startsWith("$ICOOL_RELEASES_PAGE_URL/tag/", ignoreCase = true)
            } ?: ICOOL_RELEASES_PAGE_URL,
            apkDownloadUrl = asset?.browserDownloadUrl,
            apkFileName = asset?.name,
            apkSizeBytes = asset?.size ?: 0L,
        )
    }

    @Synchronized
    fun startDownload(info: AppUpdateInfo) {
        when (val current = _state.value) {
            is AppUpdateState.Available -> if (current.info != info) return
            is AppUpdateState.Error -> if (current.info != info) return
            else -> return
        }
        val downloadUrl = info.apkDownloadUrl
        if (downloadUrl.isNullOrBlank()) {
            _state.value = AppUpdateState.Error(
                message = "该版本暂未附带 APK 安装包，请前往浏览器查看发布页。",
                info = info,
                manual = true,
            )
            return
        }

        val call = try {
            val request = Request.Builder()
                .url(downloadUrl)
                .header("User-Agent", "iCool/${BuildConfig.VERSION_NAME}")
                .build()
            httpClient.newCall(request)
        } catch (failure: Exception) {
            _state.value = AppUpdateState.Error("无法创建下载请求", info)
            return
        }
        activeDownloadCall = call
        _state.value = AppUpdateState.Downloading(info, 0L, info.apkSizeBytes)
        scope.launch {
            try {
                val file = downloadMutex.withLock {
                    if (call.isCanceled()) return@launch
                    downloadApk(call, info)
                }
                publishDownload(call, AppUpdateState.ReadyToInstall(info, file))
            } catch (cancelled: CancellationException) {
                call.cancel()
                publishDownload(call, AppUpdateState.Available(info))
                throw cancelled
            } catch (failure: Exception) {
                publishDownload(call, AppUpdateState.Error(failure.message ?: "下载安装包失败", info))
            }
        }
    }

    private fun downloadApk(call: Call, info: AppUpdateInfo): File {
        val updatesDir = File(appContext.cacheDir, UPDATES_DIR)
        if (!updatesDir.isDirectory && !updatesDir.mkdirs()) throw IOException("无法创建更新目录")
        val safeName = sanitizeApkName(info.apkFileName ?: "iCool-${info.displayVersion}.apk")
        val target = File(updatesDir, safeName)
        val partial = File(updatesDir, "$safeName.part.apk")
        updatesDir.listFiles()?.forEach { existing ->
            if (existing != target && existing.isFile) existing.delete()
        }
        if (isValidApkArchive(target, info)) return target
        if (target.exists() && !target.delete()) throw IOException("无法清理旧安装包")
        try {
            call.execute().use { response ->
                if (!response.isSuccessful) throw IOException("下载失败（HTTP ${response.code}）")
                val body = response.body ?: throw IOException("响应体为空")
                val length = body.contentLength()
                if (info.apkSizeBytes > 0 && length >= 0 && length != info.apkSizeBytes) {
                    throw IOException("安装包大小与发布信息不符")
                }
                val total = info.apkSizeBytes.takeIf { it > 0 } ?: length
                var downloaded = 0L
                var lastEmitTime = 0L
                val buffer = ByteArray(16 * 1024)
                val input = body.byteStream()
                FileOutputStream(partial).use { output ->
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        downloaded += read
                        if (total > 0 && downloaded > total) throw IOException("安装包超出预期大小")
                        output.write(buffer, 0, read)
                        val now = System.currentTimeMillis()
                        if (now - lastEmitTime >= 120L || downloaded == total) {
                            lastEmitTime = now
                            publishDownload(call, AppUpdateState.Downloading(info, downloaded, total))
                        }
                    }
                }
                if (total > 0 && downloaded != total) throw IOException("安装包下载不完整，请重试")
            }
            if (!isValidApkArchive(partial, info)) throw IOException("安装包无效，或包名、版本不匹配")
            if (!partial.renameTo(target)) throw IOException("保存安装包失败")
            return target
        } finally {
            partial.delete()
        }
    }

    @Synchronized
    private fun publishDownload(call: Call, next: AppUpdateState) {
        if (activeDownloadCall !== call) return
        if (next !is AppUpdateState.Downloading) activeDownloadCall = null
        _state.value = next
    }

    @Synchronized
    fun cancelDownload() {
        val current = _state.value as? AppUpdateState.Downloading ?: return
        activeDownloadCall?.cancel()
        activeDownloadCall = null
        _state.value = AppUpdateState.Available(current.info)
    }

    @Synchronized
    fun ignoreVersion(tagName: String) {
        if ((_state.value as? AppUpdateState.Available)?.info?.tagName != tagName) return
        prefs.edit().putString(KEY_IGNORED_TAG, tagName).apply()
        _hasUnreadUpdate.value = false
        _state.value = AppUpdateState.Idle
    }

    @Synchronized
    fun dismissDialog() {
        if (_state.value !is AppUpdateState.Downloading && _state.value !is AppUpdateState.Checking) {
            _state.value = AppUpdateState.Idle
        }
    }

    @Synchronized
    fun clearTransientFeedback() {
        if (_state.value is AppUpdateState.UpToDate) {
            _state.value = AppUpdateState.Idle
        }
    }

    fun installApk(activityContext: Context, apkFile: File): ApkInstallResult {
        val ready = _state.value as? AppUpdateState.ReadyToInstall ?: return ApkInstallResult.FAILED
        if (apkFile != ready.apkFile || !apkFile.isFile ||
            (ready.info.apkSizeBytes > 0 && apkFile.length() != ready.info.apkSizeBytes)
        ) {
            return ApkInstallResult.FAILED
        }
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                !activityContext.packageManager.canRequestPackageInstalls()
            ) {
                val permissionIntent = Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${activityContext.packageName}"),
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                activityContext.startActivity(permissionIntent)
                return@runCatching ApkInstallResult.NEED_PERMISSION
            }
            val uri = FileProvider.getUriForFile(
                activityContext,
                "${activityContext.packageName}.fileprovider",
                apkFile,
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            activityContext.startActivity(intent)
            ApkInstallResult.LAUNCHED
        }.getOrDefault(ApkInstallResult.FAILED)
    }

    private fun sanitizeApkName(name: String): String {
        val cleaned = name.replace(Regex("[^A-Za-z0-9._-]"), "_")
        return if (cleaned.endsWith(".apk", ignoreCase = true)) cleaned else "$cleaned.apk"
    }

    @Suppress("DEPRECATION")
    private fun isValidApkArchive(file: File, info: AppUpdateInfo): Boolean {
        if (!file.isFile || (info.apkSizeBytes > 0 && file.length() != info.apkSizeBytes)) return false
        val archive = appContext.packageManager.getPackageArchiveInfo(file.absolutePath, 0) ?: return false
        return archive.packageName == appContext.packageName &&
            archive.longVersionCodeCompat >= BuildConfig.VERSION_CODE &&
            AppVersionComparator.parseSemVer(archive.versionName) == AppVersionComparator.parseSemVer(info.tagName)
    }

    companion object {
        private const val PREFS_NAME = "icool_app_update_prefs"
        private const val KEY_IGNORED_TAG = "ignored_version_tag"
        private const val KEY_LAST_AUTO_CHECK_MS = "last_auto_check_ms"
        private const val UPDATES_DIR = "updates"
        private const val AUTO_CHECK_INTERVAL_MS = 6L * 60L * 60L * 1000L
    }
}
