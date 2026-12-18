package com.example.c001apk.compose.logic.datastore

import androidx.datastore.core.DataStore
import com.example.c001apk.compose.FollowType
import com.example.c001apk.compose.ThemeMode
import com.example.c001apk.compose.ThemeType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class UserPreferencesDataSource @Inject constructor(
    private val userPreferences: DataStore<UserPreferencesCompat>
) {
    val data get() = userPreferences.data

    suspend fun setThemeMode(value: ThemeMode) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(themeMode = value) }
    }

    suspend fun setMaterialYou(value: Boolean) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(materialYou = value) }
    }

    suspend fun setPureBlack(value: Boolean) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(pureBlack = value) }
    }

    suspend fun setFontScale(value: Float) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(fontScale = value) }
    }

    suspend fun setContentScale(value: Float) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(contentScale = value) }
    }

    suspend fun setSZLMId(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(szlmId = value) }
    }

    suspend fun setImageQuality(value: Int) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(imageQuality = value) }
    }

    suspend fun setImageFilter(value: Boolean) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(imageFilter = value) }
    }

    suspend fun setOpenInBrowser(value: Boolean) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(openInBrowser = value) }
    }

    suspend fun setShowSquare(value: Boolean) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(showSquare = value) }
    }

    suspend fun setRecordHistory(value: Boolean) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(recordHistory = value) }
    }

    suspend fun setShowEmoji(value: Boolean) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(showEmoji = value) }
    }

    suspend fun setCheckUpdate(value: Boolean) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(checkUpdate = value) }
    }

    suspend fun setCheckCount(value: Boolean) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(checkCount = value) }
    }

    suspend fun setVersionName(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(versionName = value) }
    }

    suspend fun setApiVersion(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(apiVersion = value) }
    }

    suspend fun setVersionCode(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(versionCode = value) }
    }

    suspend fun setManufacturer(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(manufacturer = value) }
    }

    suspend fun setBrand(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(brand = value) }
    }

    suspend fun setModel(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(model = value) }
    }

    suspend fun setBuildNumber(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(buildNumber = value) }
    }

    suspend fun setSdkInt(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(sdkInt = value) }
    }

    suspend fun setAndroidVersion(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(androidVersion = value) }
    }

    suspend fun setUserAgent(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(userAgent = value) }
    }

    suspend fun setXAppDevice(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(xAppDevice = value) }
    }

    suspend fun setXAppToken(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(xAppToken = value) }
    }

    suspend fun setIsLogin(value: Boolean) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(isLogin = value) }
    }

    suspend fun setUserAvatar(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(userAvatar = value) }
    }

    suspend fun setUsername(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(username = value) }
    }

    suspend fun setLevel(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(level = value) }
    }

    suspend fun setExperience(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(experience = value) }
    }

    suspend fun setNextLevelExperience(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(nextLevelExperience = value) }
    }

    suspend fun setUid(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(uid = value) }
    }

    suspend fun setToken(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(token = value) }
    }

    suspend fun setFollowType(value: FollowType) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(followType = value) }
    }

    suspend fun setRecentIds(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(recentIds = value) }
    }

    suspend fun setCheckCountPeriod(value: Int) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(checkCountPeriod = value) }
    }

    suspend fun setInstallTime(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(installTime = value) }
    }

    suspend fun setThemeType(value: ThemeType) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(themeType = value) }
    }

    suspend fun setSeedColor(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(seedColor = value) }
    }

    suspend fun setPaletteStyle(value: Int) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(paletteStyle = value) }
    }

    suspend fun setGlassEffectMode(value: Int) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(glassEffectMode = value) }
    }

    suspend fun updateLoginSession(
        uid: String,
        username: String,
        token: String,
        userAvatar: String? = null,
    ) = withContext(Dispatchers.IO) {
        userPreferences.updateData {
            it.copy(
                uid = uid,
                username = username,
                token = token,
                userAvatar = userAvatar ?: it.userAvatar,
                isLogin = true,
            )
        }
    }

    suspend fun updateLoginSessionIfMatches(
        expectedUid: String,
        expectedToken: String,
        uid: String,
        username: String,
        token: String,
        userAvatar: String? = null,
        epochCheck: () -> Boolean,
    ): Boolean = withContext(Dispatchers.IO) {
        var applied = false
        userPreferences.updateData { current ->
            if (!epochCheck() || !current.isLogin || current.uid != expectedUid || current.token != expectedToken) {
                current
            } else {
                applied = true
                current.copy(
                    uid = uid,
                    username = username,
                    token = token,
                    userAvatar = userAvatar ?: current.userAvatar,
                    isLogin = true,
                )
            }
        }
        applied
    }

    suspend fun clearLoginSessionIfMatches(
        expectedUid: String,
        expectedToken: String,
        epochCheck: () -> Boolean,
    ): Boolean = withContext(Dispatchers.IO) {
        var cleared = false
        userPreferences.updateData { current ->
            if (!epochCheck() || !current.isLogin || current.uid != expectedUid || current.token != expectedToken) {
                current
            } else {
                cleared = true
                current.copy(
                    uid = "",
                    userAvatar = "",
                    username = "",
                    token = "",
                    level = "",
                    experience = "",
                    nextLevelExperience = "",
                    isLogin = false,
                )
            }
        }
        cleared
    }

    suspend fun clearLoginSession() = withContext(Dispatchers.IO) {
        userPreferences.updateData {
            it.copy(
                uid = "",
                userAvatar = "",
                username = "",
                token = "",
                level = "",
                experience = "",
                nextLevelExperience = "",
                isLogin = false,
            )
        }
    }

    suspend fun updateProfileInfo(
        userAvatar: String,
        username: String,
        level: String,
        experience: String,
        nextLevelExperience: String,
    ) = withContext(Dispatchers.IO) {
        userPreferences.updateData {
            it.copy(
                userAvatar = userAvatar,
                username = username,
                level = level,
                experience = experience,
                nextLevelExperience = nextLevelExperience,
            )
        }
    }

    suspend fun updateSZLMIdAndDevice(
        szlmId: String,
        xAppDevice: String?,
    ) = withContext(Dispatchers.IO) {
        userPreferences.updateData {
            it.copy(
                szlmId = szlmId,
                xAppDevice = xAppDevice ?: it.xAppDevice,
            )
        }
    }

    suspend fun updateCustom(transform: (UserPreferencesCompat) -> UserPreferencesCompat) =
        withContext(Dispatchers.IO) {
            userPreferences.updateData(transform)
        }

    suspend fun updateDeviceParams(
        versionName: String,
        versionCode: String,
        apiVersion: String,
        manufacturer: String,
        brand: String,
        model: String,
        buildNumber: String,
        sdkInt: String,
        androidVersion: String,
        userAgent: String,
        xAppDevice: String,
    ) = withContext(Dispatchers.IO) {
        userPreferences.updateData {
            it.copy(
                versionName = versionName,
                versionCode = versionCode,
                apiVersion = apiVersion,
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

    suspend fun updateAppVersion(
        versionName: String,
        versionCode: String,
        apiVersion: String,
        userAgent: String,
    ) = withContext(Dispatchers.IO) {
        userPreferences.updateData {
            it.copy(
                versionName = versionName,
                versionCode = versionCode,
                apiVersion = apiVersion,
                userAgent = userAgent,
            )
        }
    }

}