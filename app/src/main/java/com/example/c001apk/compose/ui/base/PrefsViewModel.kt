package com.example.c001apk.compose.ui.base

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.c001apk.compose.constant.Constants
import com.example.c001apk.compose.logic.repository.UserPreferencesRepository
import com.example.c001apk.compose.util.CookieUtil.apiVersion
import com.example.c001apk.compose.util.CookieUtil.szlmId
import com.example.c001apk.compose.util.CookieUtil.versionCode
import com.example.c001apk.compose.util.CookieUtil.versionName
import com.example.c001apk.compose.util.TokenDeviceUtils.encode
import com.example.c001apk.compose.util.TokenDeviceUtils.randHexString
import com.example.c001apk.compose.util.Utils.randomAndroidVersionRelease
import com.example.c001apk.compose.util.Utils.randomBrand
import com.example.c001apk.compose.util.Utils.randomDeviceModel
import com.example.c001apk.compose.util.Utils.randomMacAddress
import com.example.c001apk.compose.util.Utils.randomManufacturer
import com.example.c001apk.compose.util.Utils.randomSdkInt
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Created by bggRGjQaUbCoE on 2024/6/15
 */
open class PrefsViewModel(
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private var initJob: Job? = null

    /**
     * 仅针对早期试验版 16.7.3 (2611121) 引发未登录详情页验证码风控的情况做一次平滑回退到稳态 13.4.1；
     * 用户在「设备参数」页主动修改的其他版本号保持不动。
     */
    fun syncAppVersionIfOutdated(currentVersionCode: String, currentUserAgent: String) {
        if (currentVersionCode.isNotEmpty() && currentVersionCode != "2611121") return
        val expectedUaSuffix =
            "+CoolMarket/${Constants.VERSION_NAME}-${Constants.VERSION_CODE}-${Constants.MODE}"
        val updatedUa = if (currentUserAgent.contains("+CoolMarket/")) {
            COOLMARKET_UA_REGEX.replace(currentUserAgent) { expectedUaSuffix }
        } else {
            currentUserAgent
        }
        viewModelScope.launch {
            userPreferencesRepository.updateAppVersion(
                versionName = Constants.VERSION_NAME,
                versionCode = Constants.VERSION_CODE,
                apiVersion = Constants.API_VERSION,
                userAgent = updatedUa.ifEmpty { currentUserAgent },
            )
        }
    }

    fun regenerateParams() {
        if (initJob?.isActive == true) return
        initJob = viewModelScope.launch {
            val manufacturer = randomManufacturer()
            val brand = randomBrand()
            val model = randomDeviceModel()
            val buildNumber = randHexString(16)
            val sdkInt = randomSdkInt()
            val androidVersion = randomAndroidVersionRelease()
            val mac = randomMacAddress()
            val effectiveVersionName = versionName.ifBlank { Constants.VERSION_NAME }
            val effectiveVersionCode =
                versionCode.takeIf { it.isNotBlank() && it != "2611121" } ?: Constants.VERSION_CODE
            val effectiveApiVersion =
                apiVersion.takeIf { it.isNotBlank() && effectiveVersionCode != Constants.VERSION_CODE }
                    ?: Constants.API_VERSION
            val userAgent =
                "Dalvik/2.1.0 (Linux; U; Android $androidVersion; $model $buildNumber) (#Build; $brand; $model; $buildNumber; $androidVersion) +CoolMarket/$effectiveVersionName-$effectiveVersionCode-${Constants.MODE}"
            val xAppDevice =
                encode("$szlmId; ; ; $mac; $manufacturer; $brand; $model; $buildNumber; null")

            userPreferencesRepository.updateDeviceParams(
                versionName = effectiveVersionName,
                versionCode = effectiveVersionCode,
                apiVersion = effectiveApiVersion,
                manufacturer = manufacturer,
                brand = brand,
                model = model,
                buildNumber = buildNumber,
                sdkInt = sdkInt,
                androidVersion = androidVersion,
                userAgent = userAgent,
                xAppDevice = xAppDevice,
            )
        }
    }

    companion object {
        private val COOLMARKET_UA_REGEX = Regex("\\+CoolMarket/[^\\s]+")
    }
}
