package com.example.c001apk.compose.ui.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.example.c001apk.compose.FollowType
import com.example.c001apk.compose.ThemeMode
import com.example.c001apk.compose.ThemeType
import com.example.c001apk.compose.constant.Constants
import com.example.c001apk.compose.logic.repository.UserPreferencesRepository
import com.example.c001apk.compose.ui.base.PrefsViewModel
import com.example.c001apk.compose.util.HeaderSanitizer
import com.example.c001apk.compose.util.TokenDeviceUtils
import com.example.c001apk.compose.util.Utils.randomMacAddress
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Created by bggRGjQaUbCoE on 2024/5/31
 */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository
) : PrefsViewModel(userPreferencesRepository) {

    fun setDarkTheme(value: ThemeMode) {
        viewModelScope.launch {
            userPreferencesRepository.setThemeMode(value)
        }
    }

    fun setMaterialYou(value: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.setMaterialYou(value)
        }
    }

    fun setPureBlack(value: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.setPureBlack(value)
        }
    }

    fun setFontScale(value: Float) {
        viewModelScope.launch {
            userPreferencesRepository.setFontScale(value)
        }
    }

    fun setContentScale(value: Float) {
        viewModelScope.launch {
            userPreferencesRepository.setContentScale(value)
        }
    }

    var toastText by mutableStateOf<String?>(null)
        private set

    fun resetToastText() {
        toastText = null
    }

    fun setSZLMId(value: String) {
        val trimmed = value.trim()
        if (trimmed.isNotEmpty() && !HeaderSanitizer.isValidHttpHeaderValue(trimmed)) {
            toastText = "SZLM ID 仅支持可见 ASCII 字符"
            return
        }
        viewModelScope.launch {
            userPreferencesRepository.updateCustom { current ->
                val updatedDevice = TokenDeviceUtils.withIdentifier(current.xAppDevice, trimmed)
                    ?: TokenDeviceUtils.encode(
                        "$trimmed; ; ; ${randomMacAddress()}; ${current.manufacturer}; ${current.brand}; ${current.model}; ${current.buildNumber}; null"
                    )
                current.copy(
                    szlmId = trimmed,
                    xAppDevice = updatedDevice,
                )
            }
        }
    }

    fun setCustomThemeColor(seedColor: String, themeType: ThemeType = ThemeType.Custom) {
        viewModelScope.launch {
            userPreferencesRepository.updateCustom { current ->
                current.copy(
                    seedColor = seedColor,
                    themeType = themeType,
                )
            }
        }
    }

    fun setGlassEffectMode(value: Int) {
        viewModelScope.launch {
            userPreferencesRepository.setGlassEffectMode(value)
        }
    }

    fun updateDeviceParam(
        versionName: String? = null,
        apiVersion: String? = null,
        versionCode: String? = null,
        manufacturer: String? = null,
        brand: String? = null,
        model: String? = null,
        buildNumber: String? = null,
        sdkInt: String? = null,
        androidVersion: String? = null,
    ) {
        val numericFields = listOf(
            "API 版本" to apiVersion,
            "版本号" to versionCode,
            "SDK 版本" to sdkInt,
        )
        for ((label, raw) in numericFields) {
            if (raw != null) {
                val trimmed = raw.trim()
                if (!HeaderSanitizer.isValidAsciiDigits(trimmed)) {
                    toastText = "$label 仅支持纯数字"
                    return
                }
            }
        }
        val asciiFields = listOf(
            "版本名" to versionName,
            "制造商" to manufacturer,
            "品牌" to brand,
            "型号" to model,
            "Build 号" to buildNumber,
            "Android 版本" to androidVersion,
        )
        for ((label, raw) in asciiFields) {
            if (raw != null) {
                val trimmed = raw.trim()
                if (trimmed.isEmpty() || !HeaderSanitizer.isValidHttpHeaderValue(trimmed)) {
                    toastText = "$label 仅支持合法 ASCII 字符且不能为空"
                    return
                }
            }
        }
        viewModelScope.launch {
            userPreferencesRepository.updateCustom { cur ->
                val nextVersionName = versionName?.trim() ?: cur.versionName
                val nextApiVersion = apiVersion?.trim() ?: cur.apiVersion
                val nextVersionCode = versionCode?.trim() ?: cur.versionCode
                val nextManufacturer = manufacturer?.trim() ?: cur.manufacturer
                val nextBrand = brand?.trim() ?: cur.brand
                val nextModel = model?.trim() ?: cur.model
                val nextBuildNumber = buildNumber?.trim() ?: cur.buildNumber
                val nextSdkInt = sdkInt?.trim() ?: cur.sdkInt
                val nextAndroidVersion = androidVersion?.trim() ?: cur.androidVersion

                val needRebuildUa = versionName != null ||
                    versionCode != null ||
                    brand != null ||
                    model != null ||
                    buildNumber != null ||
                    androidVersion != null
                val nextUa = if (needRebuildUa) {
                    "Dalvik/2.1.0 (Linux; U; Android $nextAndroidVersion; $nextModel $nextBuildNumber) (#Build; $nextBrand; $nextModel; $nextBuildNumber; $nextAndroidVersion) +CoolMarket/$nextVersionName-$nextVersionCode-${Constants.MODE}"
                } else {
                    cur.userAgent
                }

                val needRebuildDevice = manufacturer != null ||
                    brand != null ||
                    model != null ||
                    buildNumber != null
                val nextXAppDevice = if (needRebuildDevice) {
                    val preservedMac = runCatching {
                        val decoded = android.util.Base64.decode(
                            cur.xAppDevice.reversed(),
                            android.util.Base64.DEFAULT
                        ).toString(java.nio.charset.StandardCharsets.UTF_8)
                        decoded.split(";").getOrNull(3)?.trim()?.takeIf { it.isNotEmpty() }
                    }.getOrNull() ?: randomMacAddress()
                    TokenDeviceUtils.encode(
                        "${cur.szlmId}; ; ; $preservedMac; $nextManufacturer; $nextBrand; $nextModel; $nextBuildNumber; null"
                    )
                } else {
                    cur.xAppDevice
                }

                cur.copy(
                    versionName = nextVersionName,
                    apiVersion = nextApiVersion,
                    versionCode = nextVersionCode,
                    manufacturer = nextManufacturer,
                    brand = nextBrand,
                    model = nextModel,
                    buildNumber = nextBuildNumber,
                    sdkInt = nextSdkInt,
                    androidVersion = nextAndroidVersion,
                    userAgent = nextUa,
                    xAppDevice = nextXAppDevice,
                )
            }
        }
    }

    fun setImageQuality(value: Int) {
        viewModelScope.launch {
            userPreferencesRepository.setImageQuality(value)
        }
    }

    fun setImageFilter(value: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.setImageFilter(value)
        }
    }

    fun setOpenInBrowser(value: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.setOpenInBrowser(value)
        }
    }

    fun setShowSquare(value: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.setShowSquare(value)
        }
    }

    fun setRecordHistory(value: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.setRecordHistory(value)
        }
    }

    fun setShowEmoji(value: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.setShowEmoji(value)
        }
    }

    fun setCheckUpdate(value: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.setCheckUpdate(value)
        }
    }

    fun setCheckCount(value: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.setCheckCount(value)
        }
    }

    fun setVersionName(value: String) = updateDeviceParam(versionName = value)

    fun setApiVersion(value: String) = updateDeviceParam(apiVersion = value)

    fun setVersionCode(value: String) = updateDeviceParam(versionCode = value)

    fun setManufacturer(value: String) = updateDeviceParam(manufacturer = value)

    fun setBrand(value: String) = updateDeviceParam(brand = value)

    fun setModel(value: String) = updateDeviceParam(model = value)

    fun setBuildNumber(value: String) = updateDeviceParam(buildNumber = value)

    fun setSdkInt(value: String) = updateDeviceParam(sdkInt = value)

    fun setAndroidVersion(value: String) = updateDeviceParam(androidVersion = value)

    fun setUserAgent(value: String) {
        val trimmed = value.trim()
        if (trimmed.isEmpty() || !HeaderSanitizer.isValidHttpHeaderValue(trimmed)) {
            toastText = "User-Agent 仅支持合法 ASCII 字符且不能为空"
            return
        }
        viewModelScope.launch {
            userPreferencesRepository.setUserAgent(trimmed)
        }
    }

    fun setXAppDevice(value: String) {
        val trimmed = value.trim()
        if (trimmed.isEmpty() || !HeaderSanitizer.isValidHttpHeaderValue(trimmed)) {
            toastText = "X-App-Device 仅支持合法 ASCII 字符且不能为空"
            return
        }
        viewModelScope.launch {
            userPreferencesRepository.setXAppDevice(trimmed)
        }
    }

    fun setXAppToken(value: String) {
        val trimmed = value.trim()
        if (trimmed.isNotEmpty() && !HeaderSanitizer.isValidHttpHeaderValue(trimmed)) {
            toastText = "X-App-Token 仅支持合法 ASCII 字符"
            return
        }
        viewModelScope.launch {
            userPreferencesRepository.setXAppToken(trimmed)
        }
    }

    fun setFollowType(value: FollowType) {
        viewModelScope.launch {
            userPreferencesRepository.setFollowType(value)
        }
    }

    fun setThemeType(value: ThemeType) {
        viewModelScope.launch {
            userPreferencesRepository.setThemeType(value)
        }
    }

    fun setSeedColor(value: String) {
        viewModelScope.launch {
            userPreferencesRepository.setSeedColor(value)
        }
    }

    fun setPaletteStyle(value: Int) {
        viewModelScope.launch {
            userPreferencesRepository.setPaletteStyle(value)
        }
    }

}