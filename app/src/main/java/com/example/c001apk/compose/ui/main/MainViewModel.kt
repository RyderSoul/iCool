package com.example.c001apk.compose.ui.main

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.example.c001apk.compose.constant.Constants.EMPTY_STRING
import com.example.c001apk.compose.logic.repository.AuthSessionCoordinator
import com.example.c001apk.compose.logic.repository.NetworkRepo
import com.example.c001apk.compose.logic.repository.UserPreferencesRepository
import com.example.c001apk.compose.ui.base.PrefsViewModel
import com.example.c001apk.compose.util.CookieUtil
import com.example.c001apk.compose.util.CookieUtil.SESSID
import com.example.c001apk.compose.util.WebCookieCleaner
import com.example.c001apk.compose.util.encode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Created by bggRGjQaUbCoE on 2024/6/3
 */
@HiltViewModel
class MainViewModel @Inject constructor(
    private val networkRepo: NetworkRepo,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val authSessionCoordinator: AuthSessionCoordinator,
) : PrefsViewModel(userPreferencesRepository) {

    private var hasCheckedLogin = false

    fun ensureLoginChecked() {
        if (hasCheckedLogin) return
        hasCheckedLogin = true
        getCheckLoginInfo()
    }

    var badge by mutableIntStateOf(0)
        private set

    private fun getCheckLoginInfo() {
        val requestEpoch = authSessionCoordinator.currentEpoch
        val wasLoggedIn = CookieUtil.isLogin
        val expectedUid = CookieUtil.uid
        val expectedToken = CookieUtil.token
        viewModelScope.launch(Dispatchers.IO) {
            networkRepo.checkLoginInfo()
                .collect { result ->
                    val response = result.getOrNull()
                    if (response != null) {
                        response.body()?.data?.let { login ->
                            if (wasLoggedIn && authSessionCoordinator.currentEpoch == requestEpoch) {
                                val applied = userPreferencesRepository.updateLoginSessionIfMatches(
                                    expectedUid = expectedUid,
                                    expectedToken = expectedToken,
                                    uid = login.uid,
                                    username = login.username.encode,
                                    token = login.token,
                                    userAvatar = login.userAvatar,
                                    epochCheck = { authSessionCoordinator.currentEpoch == requestEpoch },
                                )
                                if (applied) {
                                    CookieUtil.atme = login.notifyCount.atme
                                    CookieUtil.atcommentme = login.notifyCount.atcommentme
                                    CookieUtil.feedlike = login.notifyCount.feedlike
                                    CookieUtil.contacts_follow = login.notifyCount.contactsFollow
                                    CookieUtil.message = login.notifyCount.message
                                    withContext(Dispatchers.Main) {
                                        if (authSessionCoordinator.currentEpoch == requestEpoch) {
                                            badge = login.notifyCount.badge
                                        }
                                    }
                                }
                            }
                        }

                        if (response.body()?.message == "登录信息有误" && wasLoggedIn) {
                            val cleared = userPreferencesRepository.clearLoginSessionIfMatches(
                                expectedUid = expectedUid,
                                expectedToken = expectedToken,
                                epochCheck = { authSessionCoordinator.currentEpoch == requestEpoch },
                            )
                            if (cleared) {
                                authSessionCoordinator.nextEpoch()
                                WebCookieCleaner.clearCoolapkCookies()
                                withContext(Dispatchers.Main) {
                                    badge = 0
                                }
                            }
                        }

                        if (authSessionCoordinator.currentEpoch == requestEpoch) {
                            response.headers().values("Set-Cookie")
                                .firstOrNull()
                                ?.substringBefore(";")
                                ?.takeIf { it.isNotBlank() }
                                ?.let { SESSID = it }
                        }
                    }
                }
        }
    }

    fun resetBadge() {
        badge = 0
    }

}