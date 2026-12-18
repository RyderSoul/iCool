package com.example.c001apk.compose.ui.home

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.c001apk.compose.logic.model.HomeFeedResponse
import com.example.c001apk.compose.logic.repository.FollowedCirclesInvalidator
import com.example.c001apk.compose.logic.repository.NetworkRepo
import com.example.c001apk.compose.logic.state.LoadingState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
open class FollowedCirclesViewModel @Inject constructor(
    private val networkRepo: NetworkRepo,
    private val followedCirclesInvalidator: FollowedCirclesInvalidator,
) : ViewModel() {

    internal open val ioDispatcher: CoroutineDispatcher
        get() = Dispatchers.IO

    internal open val mainDispatcher: CoroutineDispatcher
        get() = Dispatchers.Main

    internal open val vmScope: CoroutineScope
        get() = viewModelScope

    var followedTopics by mutableStateOf<List<HomeFeedResponse.Data>>(emptyList())
        private set

    var followedProducts by mutableStateOf<List<HomeFeedResponse.Data>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    private var hasLoaded = false
    private var loadedUid: String? = null
    private var lastIsLogin = false
    private var lastUid = ""
    private var loadJob: Job? = null
    private var loadGeneration = 0L

    internal suspend fun awaitIdle() {
        while (true) {
            val current = loadJob ?: break
            current.join()
            if (current === loadJob) break
        }
    }

    init {
        onInit()
    }

    protected open fun onInit() {
        observeInvalidations()
    }

    internal fun observeInvalidations() {
        vmScope.launch(mainDispatcher) {
            followedCirclesInvalidator.version
                .drop(1)
                .collect {
                    if (lastIsLogin) {
                        loadIfNeeded(isLogin = true, uid = lastUid, force = true)
                    } else {
                        hasLoaded = false
                    }
                }
        }
    }

    val combinedCircles: List<HomeFeedResponse.Data> by derivedStateOf {
        val result = ArrayList<HomeFeedResponse.Data>(12)
        val maxLen = maxOf(followedProducts.size, followedTopics.size)
        for (i in 0 until maxLen) {
            if (i < followedProducts.size) result.add(followedProducts[i])
            if (i < followedTopics.size) result.add(followedTopics[i])
            if (result.size >= 12) break
        }
        result.distinctBy { it.url ?: it.title }
    }

    fun loadIfNeeded(isLogin: Boolean, uid: String, force: Boolean = false) {
        lastIsLogin = isLogin
        lastUid = uid

        if (!isLogin) {
            loadJob?.cancel()
            loadJob = null
            loadGeneration++
            followedTopics = emptyList()
            followedProducts = emptyList()
            loadedUid = null
            hasLoaded = false
            isLoading = false
            return
        }

        val normalizedUid = uid.ifBlank { "__logged_in__" }
        if (loadedUid != null && loadedUid != normalizedUid) {
            loadJob?.cancel()
            loadJob = null
            loadGeneration++
            followedTopics = emptyList()
            followedProducts = emptyList()
            loadedUid = null
            hasLoaded = false
            isLoading = false
        }

        if ((isLoading && !force) || (hasLoaded && loadedUid == normalizedUid && !force)) return

        loadJob?.cancel()
        val generation = ++loadGeneration
        isLoading = true
        loadJob = vmScope.launch(ioDispatcher) {
            try {
                val topicsDeferred = async {
                    fetchValidItems("#/topic/userFollowTagList", "我关注的话题")
                }
                val productsDeferred = async {
                    fetchValidItems("#/product/followProductList", "我关注的数码吧")
                }
                val topics = topicsDeferred.await()
                val products = productsDeferred.await()
                withContext(mainDispatcher) {
                    if (generation != loadGeneration) return@withContext
                    if (topics != null) followedTopics = topics
                    if (products != null) followedProducts = products
                    if (topics != null || products != null) {
                        loadedUid = normalizedUid
                        hasLoaded = true
                    }
                }
            } finally {
                withContext(mainDispatcher + NonCancellable) {
                    if (generation == loadGeneration) {
                        isLoading = false
                    }
                }
            }
        }
    }

    private suspend fun fetchValidItems(
        url: String,
        title: String,
    ): List<HomeFeedResponse.Data>? {
        val state = try {
            networkRepo.getDataList(url, title, null, null, 1)
                .firstOrNull { it !is LoadingState.Loading }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
        return when (state) {
            is LoadingState.Success -> state.response.filter {
                !it.title.isNullOrBlank() && !it.url.isNullOrBlank()
            }

            LoadingState.Empty -> emptyList()
            else -> null
        }
    }
}
