package com.example.c001apk.compose.util

import android.content.Context
import android.os.Environment
import coil.Coil
import coil.annotation.ExperimentalCoilApi
import java.io.File
import java.text.DecimalFormat

object CacheDataManager {
    /**
     * 获取整体缓存大小
     *
     * @param context
     * @return
     * @throws Exception
     */
    @Throws(Exception::class)
    fun getTotalCacheSize(context: Context): String {
        var cacheSize = getFolderSize(context.cacheDir)
        if (Environment.getExternalStorageState() == Environment.MEDIA_MOUNTED) {
            cacheSize += getFolderSize(context.externalCacheDir)
        }
        return getFormatSize(cacheSize)
    }

    /**
     * 获取文件
     * Context.getExternalFilesDir() --> SDCard/Android/data/你的应用的包名/files/ 目录，一般放一些长时间保存的数据
     * Context.getExternalCacheDir() --> SDCard/Android/data/你的应用包名/cache/目录，一般存放临时缓存数据
     *
     * @param file
     * @return
     * @throws Exception
     */
    @Throws(Exception::class)
    fun getFolderSize(file: File?): Long {
        var size: Long = 0
        try {
            file?.listFiles()?.forEach { value ->
                // 如果下面还有文件
                size = if (value.isDirectory()) {
                    size + getFolderSize(value)
                } else {
                    size + value.length()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return size
    }

    /**
     * 格式化单位
     *
     * @param size
     */
    private fun getFormatSize(size: Long): String {
        val k = 1.shl(10)
        val m = 1.shl(20)
        val g = 1.shl(30)
        val df = DecimalFormat("0.00")
        return if (size >= g) {
            df.format(size.toFloat() / g) + "GB"
        } else if (size >= m) {
            df.format(size.toFloat() / m) + "MB"
        } else if (size >= k) {
            df.format(size.toFloat() / k) + "KB"
        } else {
            "$size B"
        }
    }

    /**
     * 清空方法（按缓存所有者安全清理：Coil 内存/磁盘缓存 + 应用内部/外部缓存目录，跳过活跃的 image_cache 目录避免破坏 Coil Journal）。
     *
     * @param context
     * @return 清理失败的条目数（0 表示全部成功）
     */
    @OptIn(ExperimentalCoilApi::class)
    fun clearAllCache(context: Context): Int {
        val appContext = context.applicationContext
        var failedCount = 0
        val imageLoader = Coil.imageLoader(appContext)
        imageLoader.memoryCache?.clear()
        val coilDiskDir = imageLoader.diskCache?.directory?.toFile()?.canonicalFile
        runCatching { imageLoader.diskCache?.clear() }
            .onFailure { failedCount++ }
        failedCount += clearDirContents(appContext.cacheDir, skipDir = coilDiskDir)
        if (Environment.getExternalStorageState() == Environment.MEDIA_MOUNTED) {
            failedCount += clearDirContents(appContext.externalCacheDir, skipDir = coilDiskDir)
        }
        return failedCount
    }

    private fun clearDirContents(dir: File?, skipDir: File? = null): Int {
        val children = dir?.listFiles() ?: return 0
        var failedCount = 0
        for (child in children) {
            val canonical = runCatching { child.canonicalFile }.getOrNull()
            if (skipDir != null && canonical == skipDir) continue
            if (child.isDirectory) {
                failedCount += clearDirContents(child, skipDir)
            }
            val deleted = runCatching { child.delete() }.getOrDefault(false)
            if (!deleted && child.exists()) {
                failedCount++
            }
        }
        return failedCount
    }
}
