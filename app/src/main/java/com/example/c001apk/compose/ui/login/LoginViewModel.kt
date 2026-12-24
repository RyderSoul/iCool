package com.example.c001apk.compose.ui.login

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.c001apk.compose.constant.Constants.EMPTY_STRING
import com.example.c001apk.compose.logic.model.LoginResponse
import com.example.c001apk.compose.logic.repository.AuthSessionCoordinator
import com.example.c001apk.compose.logic.repository.NetworkRepo
import com.example.c001apk.compose.logic.repository.UserPreferencesRepository
import com.example.c001apk.compose.util.CookieUtil.SESSID
import com.example.c001apk.compose.util.CookieUtil.isGetCaptcha
import com.example.c001apk.compose.util.CookieUtil.isGetLoginParam
import com.example.c001apk.compose.util.CookieUtil.isPreGetLoginParam
import com.example.c001apk.compose.util.CookieUtil.isTryLogin
import com.example.c001apk.compose.util.SessionCookieStore
import com.example.c001apk.compose.util.createRequestHash
import com.google.gson.Gson
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jsoup.Jsoup
import javax.inject.Inject

/**
 * Created by bggRGjQaUbCoE on 2024/6/10
 */
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val networkRepo: NetworkRepo,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val authSessionCoordinator: AuthSessionCoordinator,
) : ViewModel() {

    var requestHash by mutableStateOf(EMPTY_STRING)
    var captchaImg by mutableStateOf<Bitmap?>(null)
        private set
    var toastText by mutableStateOf<String?>(null)
        private set
    var isSubmitting by mutableStateOf(false)
        private set

    private var captchaJob: Job? = null
    private var loginJob: Job? = null

    private val urlPreGetParam = "/auth/login?type=mobile"
    private val urlGetParam = "/auth/loginByCoolApk"

    init {
        isPreGetLoginParam = true
        viewModelScope.launch(Dispatchers.IO) {
            onGetLoginParam(urlPreGetParam)
        }
    }

    private suspend fun onGetLoginParam(url: String) {
        networkRepo.getLoginParam(url)
            .collect { result ->
                val response = result.getOrNull()
                if (response != null) {
                    if (url == urlGetParam) {
                        val parsedHash = response.body()?.use { body ->
                            Jsoup.parse(body.string()).createRequestHash()
                        }
                        if (parsedHash != null) {
                            withContext(Dispatchers.Main) {
                                requestHash = parsedHash
                            }
                        }
                    }
                    val session = SessionCookieStore.extractSessIdFromSetCookies(
                        response.headers().values("Set-Cookie")
                    ) ?: response.headers().values("Set-Cookie")
                        .firstOrNull()
                        ?.substringBefore(";")
                        ?.takeIf { it.isNotBlank() }
                    if (session != null) {
                        SESSID = session
                        SessionCookieStore.updateSessId(session)
                    } else {
                        withContext(Dispatchers.Main) {
                            toastText = "无法获取Cookie"
                        }
                        return@collect
                    }
                    if (url == urlPreGetParam) {
                        isGetLoginParam = true
                        onGetLoginParam(urlGetParam)
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        toastText = result.exceptionOrNull()?.message ?: "response is null"
                    }
                    result.exceptionOrNull()?.printStackTrace()
                }
            }
    }

    fun onGetCaptcha() {
        captchaJob?.cancel()
        isGetCaptcha = true
        val timeStamp = System.currentTimeMillis().toString()
        captchaJob = viewModelScope.launch(Dispatchers.IO) {
            networkRepo.getCaptcha("/auth/showCaptchaImage?$timeStamp")
                .collect { result ->
                    val response = result.getOrNull()
                    if (response != null) {
                        val bitmap = response.body()?.use { body ->
                            BitmapFactory.decodeStream(body.byteStream())
                        }
                        withContext(Dispatchers.Main) {
                            captchaImg = bitmap
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            toastText = result.exceptionOrNull()?.message ?: "response is null"
                        }
                        result.exceptionOrNull()?.printStackTrace()
                    }
                }
        }
    }

    var loginData = HashMap<String, String?>()

    fun onLogin(snapshot: Map<String, String?>? = null) {
        if (isSubmitting) return
        val payload = HashMap<String, String?>(snapshot ?: loginData)
        val effectiveHash = payload["requestHash"]?.takeIf { it.isNotBlank() } ?: requestHash
        if (effectiveHash.isBlank()) {
            toastText = "登录参数初始化中，请稍后重试"
            return
        }
        payload["requestHash"] = effectiveHash

        isSubmitting = true
        isTryLogin = true
        loginJob?.cancel()
        loginJob = viewModelScope.launch(Dispatchers.IO) {
            try {
                networkRepo.tryLogin(payload)
                    .collect { result ->
                        val response = result.getOrNull()
                        val rawBody = response?.body()?.use { it.string() }
                        val login = rawBody?.let {
                            runCatching { SHARED_GSON.fromJson(it, LoginResponse::class.java) }.getOrNull()
                        }
                        if (response != null && login != null) {
                            if (login.status == 1) {
                                val cookies = response.headers().values("Set-Cookie")
                                SessionCookieStore.updateFromSetCookies(cookies)
                                val uid =
                                    cookies.find { it.startsWith("uid=") }?.split(";")
                                        ?.getOrNull(0)
                                        ?.replace("uid=", EMPTY_STRING)?.trim()
                                val username =
                                    cookies.find { it.startsWith("username=") }?.split(";")
                                        ?.getOrNull(0)?.replace("username=", EMPTY_STRING)?.trim()
                                val token =
                                    cookies.findLast { it.startsWith("token=") }?.split(";")
                                        ?.getOrNull(0)
                                        ?.replace("token=", EMPTY_STRING)?.trim()
                                if (!uid.isNullOrEmpty() && !username.isNullOrEmpty() && !token.isNullOrEmpty()) {
                                    authSessionCoordinator.nextEpoch()
                                    userPreferencesRepository.updateLoginSession(
                                        uid = uid,
                                        username = username,
                                        token = token,
                                    )
                                } else {
                                    withContext(Dispatchers.Main) {
                                        toastText = "登录凭证解析失败，请重试"
                                    }
                                }
                            } else {
                                login.message?.let { message ->
                                    withContext(Dispatchers.Main) {
                                        toastText = message
                                        when (message) {
                                            "图形验证码不能为空", "图形验证码错误" -> onGetCaptcha()
                                            "密码错误" -> if (captchaImg != null) onGetCaptcha()
                                        }
                                    }
                                }
                            }
                        } else {
                            withContext(Dispatchers.Main) {
                                toastText = result.exceptionOrNull()?.message ?: "登录响应解析失败，请重试"
                            }
                        }
                    }
            } finally {
                withContext(Dispatchers.Main + NonCancellable) {
                    isSubmitting = false
                }
            }
        }
    }

    fun reset() {
        toastText = null
    }

    companion object {
        private val SHARED_GSON = Gson()
    }

}