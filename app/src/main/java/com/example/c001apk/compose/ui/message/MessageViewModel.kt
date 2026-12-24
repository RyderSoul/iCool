package com.example.c001apk.compose.ui.message

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.example.c001apk.compose.constant.Constants
import com.example.c001apk.compose.logic.repository.AuthSessionCoordinator
import com.example.c001apk.compose.logic.repository.BlackListRepo
import com.example.c001apk.compose.logic.repository.NetworkRepo
import com.example.c001apk.compose.logic.repository.UserPreferencesRepository
import com.example.c001apk.compose.logic.state.FooterState
import com.example.c001apk.compose.logic.state.LoadingState
import com.example.c001apk.compose.ui.base.BaseViewModel
import com.example.c001apk.compose.util.CookieUtil
import com.example.c001apk.compose.util.CookieUtil.atcommentme
import com.example.c001apk.compose.util.CookieUtil.atme
import com.example.c001apk.compose.util.CookieUtil.contacts_follow
import com.example.c001apk.compose.util.CookieUtil.feedlike
import com.example.c001apk.compose.util.CookieUtil.isLogin
import com.example.c001apk.compose.util.CookieUtil.message
import com.example.c001apk.compose.util.CookieUtil.uid
import com.example.c001apk.compose.util.SessionCookieStore
import com.example.c001apk.compose.util.WebCookieCleaner
import com.example.c001apk.compose.util.encode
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
 * Created by bggRGjQaUbCoE on 2024/6/11
 */
@HiltViewModel(assistedFactory = MessageViewModel.ViewModelFactory::class)
class MessageViewModel @AssistedInject constructor(
    @Assisted val url: String,
    networkRepo: NetworkRepo,
    blackListRepo: BlackListRepo,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val authSessionCoordinator: AuthSessionCoordinator,
) : BaseViewModel(networkRepo, blackListRepo) {

    var fffList by mutableStateOf<List<String>>(emptyList())
        private set
    var badgeList by mutableStateOf(listOf(atme, atcommentme, feedlike, contacts_follow, message))
        private set

    private var profileJob: Job? = null
    private var checkCountJob: Job? = null
    private var sessionGeneration = 0L

    init {
        loadingState = LoadingState.Success(emptyList())
    }

    @AssistedFactory
    interface ViewModelFactory {
        fun create(url: String): MessageViewModel
    }

    override suspend fun customFetchData() =
        networkRepo.getMessage(url, page, lastItem)

    private fun fetchProfile() {
        profileJob?.cancel()
        val generation = sessionGeneration
        val currentUid = uid
        profileJob = viewModelScope.launch(Dispatchers.IO) {
            networkRepo.getProfile(currentUid)
                .collect { result ->
                    if (generation != sessionGeneration) return@collect
                    val data = result.getOrNull()
                    if (data?.data != null) {
                        val nextFff = listOf(
                            data.data.feed?.id ?: "0",
                            data.data.follow ?: "0",
                            data.data.fans ?: "0"
                        )
                        userPreferencesRepository.updateProfileInfo(
                            userAvatar = data.data.userAvatar.orEmpty(),
                            username = data.data.username.encode,
                            level = data.data.level ?: "0",
                            experience = data.data.experience ?: "0",
                            nextLevelExperience = data.data.nextLevelExperience ?: "0",
                        )
                        withContext(Dispatchers.Main) {
                            if (generation != sessionGeneration) return@withContext
                            fffList = nextFff
                        }
                    } else {
                        result.exceptionOrNull()?.printStackTrace()
                    }
                }
        }
    }

    fun onLogout() {
        val expectedUid = CookieUtil.uid
        val expectedToken = CookieUtil.token
        val logoutEpoch = authSessionCoordinator.nextEpoch()
        sessionGeneration++
        profileJob?.cancel()
        profileJob = null
        checkCountJob?.cancel()
        checkCountJob = null
        cancelFetch()
        CookieUtil.atme = null
        CookieUtil.atcommentme = null
        CookieUtil.feedlike = null
        CookieUtil.contacts_follow = null
        CookieUtil.message = null
        WebCookieCleaner.clearCoolapkCookies()
        SessionCookieStore.clearSessId()
        fffList = emptyList()
        badgeList = List(5) { null }
        loadingState = LoadingState.Success(emptyList())
        footerState = FooterState.Success
        viewModelScope.launch {
            userPreferencesRepository.clearLoginSessionIfMatches(
                expectedUid = expectedUid,
                expectedToken = expectedToken,
                epochCheck = { authSessionCoordinator.currentEpoch == logoutEpoch },
            )
        }
    }

    private fun onCheckCount() {
        checkCountJob?.cancel()
        val generation = sessionGeneration
        checkCountJob = viewModelScope.launch(Dispatchers.IO) {
            networkRepo.checkCount()
                .collect { result ->
                    if (generation != sessionGeneration) return@collect
                    result.getOrNull()?.data?.let { count ->
                        withContext(Dispatchers.Main) {
                            if (generation != sessionGeneration) return@withContext
                            badgeList = listOf(
                                count.atme, count.atcommentme, count.feedlike, count.contactsFollow, count.message
                            )
                        }
                    }
                }
        }
    }

    override fun refresh() {
        if (isLogin && !isRefreshing && !isLoadMore) {
            page = 1
            isEnd = false
            isLoadMore = false
            isRefreshing = true
            firstItem = null
            lastItem = null
            fetchProfile()
            onCheckCount()
            fetchData()
        } else {
            viewModelScope.launch {
                isRefreshing = true
                delay(50)
                isRefreshing = false
            }
        }
    }

    fun clearBadge(index: Int) {
        badgeList = badgeList.mapIndexed { i, count ->
            if (index == i) null
            else count
        }
    }

    var deleteId: String = Constants.EMPTY_STRING
    fun onPostDelete() {
        val targetDeleteId = deleteId
        if (targetDeleteId.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            networkRepo.postDelete("/v6/notification/delete", targetDeleteId)
                .collect { result ->
                    val data = result.getOrNull()
                    withContext(Dispatchers.Main) {
                        if (data != null) {
                            if (!data.message.isNullOrEmpty()) {
                                toastText = data.message
                            } else if (data.data?.count?.contains("成功") == true) {
                                val current = (loadingState as? LoadingState.Success)?.response
                                if (current != null) {
                                    loadingState = LoadingState.Success(current.filterNot { it.id == targetDeleteId })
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

}