package com.example.c001apk.compose.ui.topic

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.c001apk.compose.constant.Constants.EMPTY_STRING
import com.example.c001apk.compose.logic.model.HomeFeedResponse
import com.example.c001apk.compose.logic.repository.BlackListRepo
import com.example.c001apk.compose.logic.repository.FollowedCirclesInvalidator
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
 * Created by bggRGjQaUbCoE on 2024/6/9
 */
@HiltViewModel(assistedFactory = TopicViewModel.ViewModelFactory::class)
class TopicViewModel @AssistedInject constructor(
    @Assisted("url") val url: String,
    @Assisted("tag") val tag: String?,
    @Assisted("id") var id: String?,
    private val networkRepo: NetworkRepo,
    private val blackListRepo: BlackListRepo,
    private val followedCirclesInvalidator: FollowedCirclesInvalidator,
) : ViewModel() {

    @AssistedFactory
    interface ViewModelFactory {
        fun create(
            @Assisted("url") url: String,
            @Assisted("tag") tag: String?,
            @Assisted("id") id: String?,
        ): TopicViewModel
    }

    var topicState by mutableStateOf<LoadingState<HomeFeedResponse.Data>>(LoadingState.Loading)
        private set

    private var fetchJob: Job? = null
    private var fetchGeneration = 0L

    init {
        fetchTopicLayout()
    }

    var entityType: String = EMPTY_STRING
    var title: String = EMPTY_STRING
    var selectedTab: String? = null
    var tabList: List<HomeFeedResponse.TabList>? = null

    var isFollowed by mutableStateOf(false)
    var isBlocked by mutableStateOf(false)
        private set

    private fun fetchTopicLayout() {
        fetchJob?.cancel()
        val generation = ++fetchGeneration
        val requestId = id
        fetchJob = viewModelScope.launch(Dispatchers.IO) {
            networkRepo.getTopicLayout(url, tag, requestId)
                .collect { state ->
                    if (generation != fetchGeneration) return@collect
                    if (state is LoadingState.Success) {
                        val response = state.response
                        val nextTitle = response.title.orEmpty()
                        val blocked = if (nextTitle.isNotEmpty()) blackListRepo.checkTopic(nextTitle) else false
                        withContext(Dispatchers.Main) {
                            if (generation != fetchGeneration) return@withContext
                            id = response.id
                            entityType = response.entityType.orEmpty()
                            title = nextTitle
                            tabList = response.tabList
                            selectedTab = response.selectedTab
                            isFollowed = response.userAction?.follow == 1
                            isBlocked = blocked
                            topicState = state
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            if (generation != fetchGeneration) return@withContext
                            topicState = state
                        }
                    }
                }
        }
    }

    fun refresh() {
        topicState = LoadingState.Loading
        fetchTopicLayout()
    }

    var toastText by mutableStateOf<String?>(null)
        private set

    fun resetToastText() {
        toastText = null
    }

    fun onGetFollow() {
        val currentTitle = title
        if (currentTitle.isBlank()) return
        val wasFollowed = isFollowed
        val targetFollowed = !wasFollowed
        val followUrl = if (wasFollowed) "/v6/feed/unFollowTag" else "/v6/feed/followTag"
        viewModelScope.launch(Dispatchers.IO) {
            networkRepo.getFollow(followUrl, currentTitle, null)
                .collect { result ->
                    val response = result.getOrNull()
                    withContext(Dispatchers.Main) {
                        if (response != null) {
                            if (!response.message.isNullOrEmpty()) {
                                if (response.message.contains("关注成功")) {
                                    isFollowed = targetFollowed
                                    followedCirclesInvalidator.invalidate()
                                }
                                toastText = response.message
                            }
                        } else {
                            toastText = result.exceptionOrNull()?.message ?: "response is null"
                            result.exceptionOrNull()?.printStackTrace()
                        }
                    }
                }
        }
    }

    fun onPostFollow() {
        val currentId = id.orEmpty()
        if (currentId.isBlank()) return
        val wasFollowed = isFollowed
        val targetFollowed = !wasFollowed
        val payload = hashMapOf(
            "id" to currentId,
            "status" to if (wasFollowed) "0" else "1",
        )
        viewModelScope.launch(Dispatchers.IO) {
            networkRepo.postFollow(payload)
                .collect { result ->
                    val response = result.getOrNull()
                    withContext(Dispatchers.Main) {
                        if (response != null) {
                            if (!response.message.isNullOrEmpty()) {
                                if (response.message.contains("成功")) {
                                    isFollowed = targetFollowed
                                    followedCirclesInvalidator.invalidate()
                                }
                                toastText = response.message
                            }
                        } else {
                            toastText = result.exceptionOrNull()?.message ?: "response is null"
                            result.exceptionOrNull()?.printStackTrace()
                        }
                    }
                }
        }
    }

    fun blockTopic() {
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