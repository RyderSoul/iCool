package com.example.c001apk.compose.ui.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.c001apk.compose.constant.Constants.EMPTY_STRING
import com.example.c001apk.compose.logic.model.HomeFeedResponse
import com.example.c001apk.compose.logic.repository.BlackListRepo
import com.example.c001apk.compose.logic.repository.NetworkRepo
import com.example.c001apk.compose.logic.state.LoadingState
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Created by bggRGjQaUbCoE on 2024/6/10
 */
@HiltViewModel(assistedFactory = AppViewModel.ViewModelFactory::class)
class AppViewModel @AssistedInject constructor(
    @Assisted var packageName: String,
    private val networkRepo: NetworkRepo,
    private val blackListRepo: BlackListRepo,
) : ViewModel() {

    @AssistedFactory
    interface ViewModelFactory {
        fun create(packageName: String): AppViewModel
    }

    var id: String = EMPTY_STRING
    var title: String = EMPTY_STRING
    var versionName: String = EMPTY_STRING
    var versionCode: String = EMPTY_STRING
    var commentStatusText: String = EMPTY_STRING
    var commentStatus: Int = -1

    var isFollowed by mutableStateOf(false)
    var isBlocked by mutableStateOf(false)
        private set

    var appState by mutableStateOf<LoadingState<HomeFeedResponse.Data>>(LoadingState.Loading)
        private set

    private var fetchAppJob: Job? = null
    private var fetchAppGeneration = 0L
    private var fetchUpdateJob: Job? = null
    private var fetchUpdateGeneration = 0L
    private var downloadJob: Job? = null
    private var cachedDownloadKey: String? = null

    init {
        if (packageName.isNotEmpty()) {
            fetchAppInfo()
        }
    }

    private fun fetchAppInfo() {
        fetchAppJob?.cancel()
        val generation = ++fetchAppGeneration
        val requestPkg = packageName
        fetchAppJob = viewModelScope.launch(Dispatchers.IO) {
            networkRepo.getAppInfo(requestPkg)
                .collect { state ->
                    if (generation != fetchAppGeneration) return@collect
                    if (state is LoadingState.Success) {
                        val response = state.response
                        val nextTitle = response.title.orEmpty()
                        val blocked = if (nextTitle.isNotEmpty()) blackListRepo.checkTopic(nextTitle) else false
                        withContext(Dispatchers.Main) {
                            if (generation != fetchAppGeneration) return@withContext
                            id = response.id.orEmpty()
                            title = nextTitle
                            versionName = response.apkversionname.orEmpty()
                            versionCode = response.apkversioncode.orEmpty()
                            commentStatus = response.commentStatus ?: -1
                            commentStatusText = response.commentStatusText.orEmpty()
                            isFollowed = response.userAction?.follow == 1
                            isBlocked = blocked
                            appState = state
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            if (generation != fetchAppGeneration) return@withContext
                            appState = state
                        }
                    }
                }
        }
    }

    fun refresh() {
        appState = LoadingState.Loading
        fetchAppInfo()
    }

    var downloadApk by mutableStateOf(false)
        private set
    var downloadUrl: String = EMPTY_STRING

    fun onGetDownloadLink() {
        val reqPkg = packageName
        val reqId = id
        val reqVersionCode = versionCode
        if (reqPkg.isBlank() || reqId.isBlank() || reqVersionCode.isBlank()) {
            toastText = "应用信息尚未就绪，请稍后重试"
            return
        }
        val requestKey = "$reqPkg|$reqId|$reqVersionCode"
        if (cachedDownloadKey == requestKey && downloadUrl.isNotEmpty()) {
            downloadApk = true
            return
        }
        downloadJob?.cancel()
        downloadJob = viewModelScope.launch(Dispatchers.IO) {
            networkRepo.getAppDownloadLink(reqPkg, reqId, reqVersionCode)
                .collect { result ->
                    val link = result.getOrNull()
                    withContext(Dispatchers.Main) {
                        if (!link.isNullOrBlank()) {
                            cachedDownloadKey = requestKey
                            downloadUrl = link
                            downloadApk = true
                        } else {
                            toastText =
                                result.exceptionOrNull()?.message ?: "获取下载链接失败"
                            result.exceptionOrNull()?.printStackTrace()
                        }
                    }
                }
        }
    }

    fun reset() {
        downloadApk = false
    }

    var updateState by mutableStateOf<LoadingState<List<HomeFeedResponse.Data>>>(LoadingState.Loading)
        private set

    fun fetchAppsUpdate(pkg: String) {
        fetchUpdateJob?.cancel()
        val generation = ++fetchUpdateGeneration
        updateState = LoadingState.Loading
        fetchUpdateJob = viewModelScope.launch(Dispatchers.IO) {
            networkRepo.getAppsUpdate(pkg)
                .collect { state ->
                    if (generation != fetchUpdateGeneration) return@collect
                    withContext(Dispatchers.Main) {
                        if (generation != fetchUpdateGeneration) return@withContext
                        updateState = state
                    }
                }
        }
    }

    var toastText by mutableStateOf<String?>(null)
        private set

    fun resetToastText() {
        toastText = null
    }

    fun onGetFollowApk() {
        val currentId = id
        if (currentId.isBlank()) return
        val wasFollowed = isFollowed
        val targetFollowed = !wasFollowed
        val followUrl = if (wasFollowed) "/v6/apk/unFollow" else "/v6/apk/follow"
        viewModelScope.launch(Dispatchers.IO) {
            networkRepo.getFollow(followUrl, null, currentId)
                .collect { result ->
                    val response = result.getOrNull()
                    withContext(Dispatchers.Main) {
                        if (response != null) {
                            if (!response.message.isNullOrEmpty()) {
                                toastText = response.message
                            } else if (response.data?.follow != null) {
                                toastText = if (wasFollowed) "取消关注成功" else "关注成功"
                                isFollowed = targetFollowed
                            }
                        } else {
                            toastText = result.exceptionOrNull()?.message ?: "response is null"
                            result.exceptionOrNull()?.printStackTrace()
                        }
                    }
                }
        }
    }

    fun blockApp() {
        val currentTitle = title
        if (currentTitle.isBlank()) return
        val wasBlocked = isBlocked
        viewModelScope.launch(Dispatchers.IO) {
            if (wasBlocked)
                blackListRepo.deleteTopic(currentTitle)
            else
                blackListRepo.saveTopic(currentTitle)
            withContext(Dispatchers.Main) {
                if (title == currentTitle) {
                    isBlocked = !wasBlocked
                }
            }
        }
    }

}