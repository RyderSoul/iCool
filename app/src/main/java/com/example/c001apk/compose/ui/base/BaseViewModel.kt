package com.example.c001apk.compose.ui.base

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.c001apk.compose.constant.Constants.entityTemplateList
import com.example.c001apk.compose.constant.Constants.entityTypeList
import com.example.c001apk.compose.logic.model.HomeFeedResponse
import com.example.c001apk.compose.logic.repository.BlackListRepo
import com.example.c001apk.compose.logic.repository.NetworkRepo
import com.example.c001apk.compose.logic.state.FooterState
import com.example.c001apk.compose.logic.state.LoadingState
import com.example.c001apk.compose.util.CookieUtil
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Created by bggRGjQaUbCoE on 2024/6/10
 */

enum class LikeType {
    FEED, REPLY
}

abstract class BaseViewModel(
    val networkRepo: NetworkRepo,
    val blackListRepo: BlackListRepo,
) : ViewModel() {

    internal open val ioDispatcher: CoroutineDispatcher
        get() = Dispatchers.IO

    internal open val mainDispatcher: CoroutineDispatcher
        get() = Dispatchers.Main

    internal open val vmScope: CoroutineScope
        get() = viewModelScope

    var isRefreshing by mutableStateOf(false)

    var loadingState by mutableStateOf<LoadingState<List<HomeFeedResponse.Data>>>(LoadingState.Loading)

    var footerState by mutableStateOf<FooterState>(FooterState.Success)

    var page = 1
    var firstLaunch = 1
    var isLoadMore = false
    var isEnd = false
    var firstItem: String? = null
    var lastItem: String? = null

    private var fetchJob: Job? = null
    private var blockJob: Job? = null
    private var fetchGeneration = 0L
    private var consecutiveEmptyFilteredPages = 0

    internal suspend fun awaitFetchIdle() {
        while (true) {
            val current = fetchJob ?: break
            current.join()
            if (current === fetchJob) break
        }
    }

    internal suspend fun awaitBlockIdle() {
        blockJob?.join()
    }

    abstract suspend fun customFetchData(): Flow<LoadingState<List<HomeFeedResponse.Data>>>

    protected fun cancelFetch() {
        fetchJob?.cancel()
        fetchJob = null
        fetchGeneration++
        isRefreshing = false
        isLoadMore = false
        consecutiveEmptyFilteredPages = 0
    }

    protected fun resetAndFetch() {
        fetchJob?.cancel()
        fetchGeneration++
        consecutiveEmptyFilteredPages = 0
        page = 1
        isEnd = false
        isLoadMore = false
        isRefreshing = false
        firstItem = null
        lastItem = null
        footerState = FooterState.Success
        loadingState = LoadingState.Loading
        fetchData()
    }

    fun fetchData() {
        fetchJob?.cancel()
        val generation = ++fetchGeneration
        val requestIsLoadMore = isLoadMore
        val requestIsRefreshing = isRefreshing
        fetchJob = vmScope.launch(ioDispatcher) {
            customFetchData().collect { state ->
                if (generation != fetchGeneration) return@collect
                when (state) {
                    LoadingState.Empty -> {
                        withContext(mainDispatcher) {
                            if (generation != fetchGeneration) return@withContext
                            if (loadingState is LoadingState.Success && !requestIsRefreshing) {
                                footerState = FooterState.End
                            } else {
                                loadingState = state
                                footerState = FooterState.Success
                            }
                            isEnd = true
                            isLoadMore = false
                            isRefreshing = false
                        }
                    }

                    is LoadingState.Error -> {
                        withContext(mainDispatcher) {
                            if (generation != fetchGeneration) return@withContext
                            if (loadingState is LoadingState.Success) {
                                footerState = FooterState.Error(
                                    errMsg = state.errMsg,
                                    isCaptcha = state.isCaptcha,
                                    captchaType = state.captchaType,
                                )
                            } else {
                                loadingState = state
                            }
                            isEnd = true
                            isLoadMore = false
                            isRefreshing = false
                        }
                    }

                    LoadingState.Loading -> {
                        withContext(mainDispatcher) {
                            if (generation != fetchGeneration) return@withContext
                            if (loadingState is LoadingState.Success) {
                                footerState = FooterState.Loading
                            } else {
                                loadingState = state
                            }
                        }
                    }

                    is LoadingState.Success -> {
                        val allowedTemplates = if (CookieUtil.showSquare) {
                            entityTemplateList
                        } else {
                            entityTemplateList.filterNot {
                                it == "iconMiniScrollCard" || it == "iconMiniGridCard"
                            }
                        }
                        val blockedUids = blackListRepo.getBlockedUidSet()
                        val blockedTopics = blackListRepo.getBlockedTopicList()
                        var filtered = state.response.filter { item ->
                            val templateAllowed = item.entityType in entityTypeList ||
                                item.entityTemplate in allowedTemplates
                            if (!templateAllowed) return@filter false
                            val targetUid = if (!item.fromuid.isNullOrEmpty()) item.fromuid else item.uid.orEmpty()
                            if (targetUid.isNotEmpty() && targetUid in blockedUids) return@filter false
                            if (blockedTopics.isNotEmpty()) {
                                val topicText = "${item.tags.orEmpty()}${item.ttitle.orEmpty()}${item.relationRows?.getOrNull(0)?.title.orEmpty()}"
                                if (topicText.isNotEmpty() && blockedTopics.any { topicText.contains(it, ignoreCase = true) }) {
                                    return@filter false
                                }
                            }
                            true
                        }
                        val nextFirstItem = state.response.firstOrNull()?.id ?: filtered.firstOrNull()?.id
                        val nextLastItem = state.response.lastOrNull()?.id ?: filtered.lastOrNull()?.id

                        handleResponse(filtered)?.let {
                            filtered = it
                        }

                        withContext(mainDispatcher) {
                            if (generation != fetchGeneration) return@withContext
                            onRawSuccessOnMain(state.response)
                            page++
                            firstItem = nextFirstItem
                            lastItem = nextLastItem

                            val previousList = if (requestIsLoadMore) {
                                (loadingState as? LoadingState.Success)?.response ?: emptyList()
                            } else {
                                emptyList()
                            }
                            var combined = previousList + filtered

                            handleLoadMore(combined)?.let {
                                combined = it
                            }

                            val addedCount = (combined.size - previousList.size).coerceAtLeast(0)
                            loadingState = LoadingState.Success(combined)
                            footerState = FooterState.Success
                            isLoadMore = false
                            isRefreshing = false
                            if (addedCount == 0) {
                                if (consecutiveEmptyFilteredPages < MAX_EMPTY_FILTERED_RETRIES) {
                                    consecutiveEmptyFilteredPages++
                                    loadMore()
                                } else {
                                    consecutiveEmptyFilteredPages = 0
                                    if (combined.isEmpty()) {
                                        loadingState = LoadingState.Empty
                                    } else {
                                        footerState = FooterState.End
                                    }
                                    isEnd = true
                                }
                            } else {
                                consecutiveEmptyFilteredPages = 0
                            }
                        }
                    }
                }
            }
        }
    }

    protected open fun onRawSuccessOnMain(rawResponse: List<HomeFeedResponse.Data>) {}

    open fun handleResponse(response: List<HomeFeedResponse.Data>): List<HomeFeedResponse.Data>? {
        return null
    }

    open fun handleLoadMore(response: List<HomeFeedResponse.Data>): List<HomeFeedResponse.Data>? {
        return null
    }

    open fun refresh() {
        if (!isRefreshing) {
            consecutiveEmptyFilteredPages = 0
            page = 1
            isEnd = false
            isLoadMore = false
            isRefreshing = true
            firstItem = null
            lastItem = null
            fetchData()
        }
    }

    open fun loadMore() {
        if (!isRefreshing && !isLoadMore) {
            isEnd = false
            isLoadMore = true
            if (loadingState is LoadingState.Success) {
                footerState = FooterState.Loading
            } else {
                loadingState = LoadingState.Loading
            }
            fetchData()
        }
    }

    var toastText by mutableStateOf<String?>(null)

    fun resetToastText() {
        toastText = null
    }

    fun onLike(id: String, like: Int, likeType: LikeType) {
        val isLike = when (likeType) {
            LikeType.FEED -> if (like == 1) "unlike" else "like"
            LikeType.REPLY -> if (like == 1) "unLikeReply" else "likeReply"
        }
        val likeUrl = "/v6/feed/$isLike"
        val targetLike = if (like == 1) 0 else 1
        vmScope.launch(ioDispatcher) {
            networkRepo.postLike(likeUrl, id)
                .collect { result ->
                    val response = result.getOrNull()
                    withContext(mainDispatcher) {
                        if (response != null) {
                            if (!response.message.isNullOrEmpty()) {
                                toastText = response.message
                            } else if (response.data != null) {
                                if (handleLikeResponse(id, like, response.data.count) == null) {
                                    val currentList =
                                        (loadingState as? LoadingState.Success)?.response
                                            ?: return@withContext
                                    if (currentList.none { it.id == id }) return@withContext
                                    val dataList = currentList.map {
                                        if (it.id == id) {
                                            it.copy(
                                                likenum = response.data.count,
                                                userAction = it.userAction?.copy(like = targetLike)
                                                    ?: HomeFeedResponse.UserAction(like = targetLike)
                                            )
                                        } else it
                                    }
                                    loadingState = LoadingState.Success(dataList)
                                }
                            }
                        } else {
                            toastText = result.exceptionOrNull()?.message ?: "response is null"
                            result.exceptionOrNull()?.printStackTrace()
                        }
                    }
                }
        }
    }

    open fun handleLikeResponse(id: String, like: Int, count: String?): Boolean? {
        return null
    }

    fun onDelete(id: String, deleteType: LikeType) {
        val url = if (deleteType == LikeType.FEED) "/v6/feed/deleteFeed"
        else "/v6/feed/deleteReply"
        vmScope.launch(ioDispatcher) {
            networkRepo.postDelete(url, id)
                .collect { result ->
                    val data = result.getOrNull()
                    withContext(mainDispatcher) {
                        if (data != null) {
                            if (!data.message.isNullOrEmpty()) {
                                toastText = data.message
                            } else if (data.data?.count == "删除成功") {
                                val currentList =
                                    (loadingState as? LoadingState.Success)?.response
                                if (currentList != null) {
                                    handleDeleteResponse(id, currentList)?.let {
                                        loadingState = LoadingState.Success(it)
                                    }
                                }
                                toastText = data.data.count
                            }
                        } else {
                            toastText = result.exceptionOrNull()?.message ?: "response is null"
                            result.exceptionOrNull()?.printStackTrace()
                        }
                    }
                }
        }
    }

    open fun handleDeleteResponse(
        id: String,
        response: List<HomeFeedResponse.Data>
    ): List<HomeFeedResponse.Data>? {
        return response.filterNot { it.id == id }
    }

    open fun onBlockUser(uid: String) {
        blockJob = vmScope.launch(ioDispatcher) {
            blackListRepo.saveUid(uid)

            withContext(mainDispatcher) {
                val current = (loadingState as? LoadingState.Success)?.response ?: return@withContext
                var response = current.filterNot {
                    it.uid == uid || it.fromuid == uid
                }
                handleBlockUser(uid, response)?.let {
                    response = it
                }
                loadingState = LoadingState.Success(response)
            }
        }
    }

    open fun handleBlockUser(
        uid: String,
        response: List<HomeFeedResponse.Data>
    ): List<HomeFeedResponse.Data>? {
        return null
    }

    fun onFollowUser(uid: String, isFollow: Int) {
        val url = if (isFollow == 1) "/v6/user/unfollow" else "/v6/user/follow"
        vmScope.launch(ioDispatcher) {
            networkRepo.postFollowUnFollow(url, uid)
                .collect { result ->
                    val response = result.getOrNull()
                    withContext(mainDispatcher) {
                        if (response != null) {
                            if (!response.message.isNullOrEmpty()) {
                                toastText = response.message
                            } else {
                                val follow = if (isFollow == 1) 0 else 1
                                if (handleFollowResponse(follow) == null) {
                                    val currentList =
                                        (loadingState as? LoadingState.Success)?.response
                                    if (currentList != null && currentList.any { it.uid == uid }) {
                                        val dataList = currentList.map {
                                            if (it.uid == uid)
                                                it.copy(isFollow = follow)
                                            else it
                                        }
                                        loadingState = LoadingState.Success(dataList)
                                    }
                                }
                                toastText = if (follow == 1) "关注成功"
                                else "取消关注成功"
                            }
                        } else {
                            toastText = result.exceptionOrNull()?.message ?: "response is null"
                            result.exceptionOrNull()?.printStackTrace()
                        }
                    }
                }
        }
    }

    open fun handleFollowResponse(follow: Int): Boolean? {
        return null
    }

    companion object {
        internal const val MAX_EMPTY_FILTERED_RETRIES = 2
    }

}