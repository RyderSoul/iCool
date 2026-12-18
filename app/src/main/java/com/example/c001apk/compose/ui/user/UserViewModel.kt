package com.example.c001apk.compose.ui.user

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.example.c001apk.compose.constant.Constants.EMPTY_STRING
import com.example.c001apk.compose.logic.model.HomeFeedResponse
import com.example.c001apk.compose.logic.repository.BlackListRepo
import com.example.c001apk.compose.logic.repository.NetworkRepo
import com.example.c001apk.compose.logic.state.LoadingState
import com.example.c001apk.compose.ui.base.BaseViewModel
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Created by bggRGjQaUbCoE on 2024/6/4
 */
@HiltViewModel(assistedFactory = UserViewModel.ViewModelFactory::class)
class UserViewModel @AssistedInject constructor(
    @Assisted var uid: String,
    networkRepo: NetworkRepo,
    blackListRepo: BlackListRepo,
) : BaseViewModel(networkRepo, blackListRepo) {

    @AssistedFactory
    interface ViewModelFactory {
        fun create(uid: String): UserViewModel
    }

    var userState by mutableStateOf<LoadingState<HomeFeedResponse.Data>>(LoadingState.Loading)
        private set

    private var profileJob: Job? = null
    private var profileGeneration = 0L

    init {
        fetchUserProfile()
    }

    var username: String = EMPTY_STRING
    var isBlocked by mutableStateOf(false)

    private fun fetchUserProfile() {
        profileJob?.cancel()
        val generation = ++profileGeneration
        val requestUid = uid
        profileJob = viewModelScope.launch(Dispatchers.IO) {
            networkRepo.getUserSpace(requestUid)
                .collect { state ->
                    if (generation != profileGeneration) return@collect
                    if (state is LoadingState.Success) {
                        val response = state.response
                        val nextUid = response.uid.orEmpty()
                        val nextUsername = response.username.orEmpty()
                        val blocked = if (nextUid.isNotEmpty()) blackListRepo.checkUid(nextUid) else false
                        withContext(Dispatchers.Main) {
                            if (generation != profileGeneration) return@withContext
                            uid = nextUid
                            username = nextUsername
                            isBlocked = blocked
                            userState = state
                            isRefreshing = false
                            if (blocked) {
                                loadingState = LoadingState.Error("$nextUsername is blocked")
                            } else {
                                fetchData()
                            }
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            if (generation != profileGeneration) return@withContext
                            userState = state
                            isRefreshing = false
                        }
                    }
                }
        }
    }

    override suspend fun customFetchData() = networkRepo.getUserFeed(uid, page, lastItem)

    private fun handleBlocked() {
        viewModelScope.launch {
            isRefreshing = true
            delay(50)
            isRefreshing = false
        }
        loadingState = LoadingState.Error("$username is blocked")
    }

    var isPull = false
    override fun refresh() {
        if (!isRefreshing && !isLoadMore) {
            if (userState is LoadingState.Success) {
                if (isBlocked) {
                    handleBlocked()
                } else {
                    page = 1
                    isEnd = false
                    isLoadMore = false
                    isRefreshing = true
                    firstItem = null
                    lastItem = null
                    fetchData()
                }
            } else {
                if (isPull) {
                    isPull = false
                    viewModelScope.launch {
                        isRefreshing = true
                        delay(50)
                        isRefreshing = false
                    }
                }
                userState = LoadingState.Loading
                fetchUserProfile()
            }
        }
    }

    override fun loadMore() {
        if (isBlocked) {
            handleBlocked()
        } else {
            super.loadMore()
        }
    }

    override fun handleFollowResponse(follow: Int): Boolean {
        val current = (userState as? LoadingState.Success)?.response ?: return true
        userState = LoadingState.Success(current.copy(isFollow = follow))
        return true
    }

    override fun handleLoadMore(response: List<HomeFeedResponse.Data>): List<HomeFeedResponse.Data>? {
        if (response.lastOrNull()?.entityTemplate == "noMoreDataCard") {
            isEnd = true
        }
        return null
    }

    override fun onBlockUser(uid: String) {
        val wasBlocked = isBlocked
        val targetUid = uid.ifBlank { this.uid }
        if (targetUid.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            if (wasBlocked)
                blackListRepo.deleteUid(targetUid)
            else
                blackListRepo.saveUid(targetUid)
            withContext(Dispatchers.Main) {
                if (this@UserViewModel.uid == targetUid) {
                    isBlocked = !wasBlocked
                }
            }
        }
    }

}