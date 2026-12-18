package com.example.c001apk.compose.ui.home.app

import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.c001apk.compose.c001Application
import com.example.c001apk.compose.logic.model.AppItem
import com.example.c001apk.compose.logic.model.UpdateCheckItem
import com.example.c001apk.compose.util.Utils
import com.example.c001apk.compose.util.longVersionCodeCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Created by bggRGjQaUbCoE on 2024/6/9
 */
class AppListViewModel : ViewModel() {

    var appList by mutableStateOf<List<AppItem>>(emptyList())
        private set
    var dataList by mutableStateOf<List<UpdateCheckItem>>(emptyList())
        private set
    var isRefreshing by mutableStateOf(false)
        private set
    var isLoading by mutableStateOf(false)
        private set
    private var hasLoaded = false
    private var scanJob: Job? = null

    fun ensureLoaded() {
        if (hasLoaded || scanJob?.isActive == true) return
        hasLoaded = true
        isLoading = true
        startScan()
    }

    private fun startScan() {
        if (scanJob?.isActive == true) return
        scanJob = viewModelScope.launch(Dispatchers.IO) {
            try {
                val pm = c001Application.packageManager
                val infoList = pm.getInstalledApplications(PackageManager.GET_SHARED_LIBRARY_FILES)
                val itemList = ArrayList<AppItem>()
                val updateList = ArrayList<UpdateCheckItem>()

                infoList.forEach { info ->
                    if ((info.flags and ApplicationInfo.FLAG_SYSTEM) != ApplicationInfo.FLAG_SYSTEM) {
                        val packageInfo = try {
                            pm.getPackageInfo(info.packageName, 0)
                        } catch (_: PackageManager.NameNotFoundException) {
                            return@forEach
                        }

                        if (info.packageName != "com.example.c001apk.compose") {
                            itemList.add(
                                AppItem(
                                    label = info.loadLabel(pm).toString(),
                                    packageInfo = packageInfo
                                )
                            )
                            updateList.add(
                                UpdateCheckItem(
                                    info.packageName,
                                    "0,${packageInfo.longVersionCodeCompat},${
                                        Utils.getInstalledAppMd5(info)
                                    }"
                                )
                            )
                        }
                    }
                }

                val sortedItems = itemList.sortedByDescending { it.packageInfo.lastUpdateTime }
                withContext(Dispatchers.Main) {
                    appList = sortedItems
                    dataList = updateList
                    hasLoaded = true
                }
            } finally {
                withContext(Dispatchers.Main + NonCancellable) {
                    isRefreshing = false
                    isLoading = false
                }
            }
        }
    }

    fun refresh() {
        if (scanJob?.isActive == true) return
        isRefreshing = true
        startScan()
    }

}