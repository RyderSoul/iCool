package com.example.c001apk.compose.ui.feed

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.example.c001apk.compose.constant.Constants.EMPTY_STRING
import com.example.c001apk.compose.logic.model.FeedArticleContentBean
import com.example.c001apk.compose.logic.model.FeedEntity
import com.example.c001apk.compose.logic.model.HomeFeedResponse
import com.example.c001apk.compose.logic.model.LikeResponse
import com.example.c001apk.compose.logic.repository.BlackListRepo
import com.example.c001apk.compose.logic.repository.HistoryFavoriteRepo
import com.example.c001apk.compose.logic.repository.NetworkRepo
import com.example.c001apk.compose.logic.state.FooterState
import com.example.c001apk.compose.logic.state.LoadingState
import com.example.c001apk.compose.ui.base.BaseViewModel
import com.example.c001apk.compose.ui.base.LikeType
import com.example.c001apk.compose.ui.history.HistoryType
import com.example.c001apk.compose.util.CaptchaDiagLog
import com.example.c001apk.compose.util.CookieUtil
import com.example.c001apk.compose.util.FeedItemKeys
import com.google.gson.Gson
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
 * Created by bggRGjQaUbCoE on 2024/6/6
 */
@HiltViewModel(assistedFactory = FeedViewModel.ViewModelFactory::class)
class FeedViewModel @AssistedInject constructor(
    @Assisted var id: String,
    @Assisted var isViewReply: Boolean,
    networkRepo: NetworkRepo,
    blackListRepo: BlackListRepo,
    private val historyFavoriteRepo: HistoryFavoriteRepo,
) : BaseViewModel(networkRepo, blackListRepo) {

    @AssistedFactory
    interface ViewModelFactory {
        fun create(id: String, isViewReply: Boolean): FeedViewModel
    }

    var feedState by mutableStateOf<LoadingState<HomeFeedResponse.Data>>(LoadingState.Loading)
        private set

    var itemSize by mutableIntStateOf(2)

    private var fetchFeedJob: Job? = null
    private var fetchFeedGeneration = 0L
    private var fetchReplyJob: Job? = null
    private var fetchReplyGeneration = 0L
    private var captchaImageJob: Job? = null
    private var captchaValidateJob: Job? = null

    enum class CaptchaRetryTarget {
        FEED,
        REPLY_LIST,
        REPLY_FOOTER,
        SUB_REPLY,
    }

    var showCaptchaDialog by mutableStateOf(false)
        private set
    var activeCaptchaType by mutableStateOf<String?>(null)
        private set
    var captchaBitmap by mutableStateOf<Bitmap?>(null)
        private set
    var isLoadingCaptchaImage by mutableStateOf(false)
        private set
    var isSubmittingCaptcha by mutableStateOf(false)
        private set
    var captchaErrorText by mutableStateOf<String?>(null)
        private set
    private var pendingCaptchaRetryTarget: CaptchaRetryTarget = CaptchaRetryTarget.REPLY_LIST
    private var lastGraphicCaptchaPassedAtMs: Long = 0L

    var replyType: String = "feed"
    private var discussMode: Int = 1
    var listType: String = "lastupdate_desc"
    var feedType: String = "feed"
    private var blockStatus = 0
    var fromFeedAuthor = 0

    private var topId: String? = null
    private var meId: String? = null

    var articleList by mutableStateOf<List<FeedArticleContentBean>?>(null)

    init {
        fetchFeedData()
    }

    var replyCount by mutableStateOf("0")
    var isFav by mutableStateOf(false)
    var isBlocked by mutableStateOf(false)

    private suspend fun recordHistory(
        feedId: String,
        authorUid: String,
        username: String,
        avatar: String,
        device: String,
        message: String,
        pubDate: String,
        type: HistoryType = HistoryType.HISTORY
    ) {
        when (type) {
            HistoryType.FAV -> historyFavoriteRepo.insertFavorite(
                FeedEntity(feedId, authorUid, username, avatar, device, message, pubDate)
            )

            HistoryType.HISTORY -> historyFavoriteRepo.insertHistory(
                FeedEntity(feedId, authorUid, username, avatar, device, message, pubDate)
            )
        }
    }

    private fun fetchFeedData() {
        fetchFeedJob?.cancel()
        val generation = ++fetchFeedGeneration
        val requestId = id
        fetchFeedJob = viewModelScope.launch(Dispatchers.IO) {
            networkRepo.getFeedContent("/v6/feed/detail?id=$requestId")
                .collect { state ->
                    if (generation != fetchFeedGeneration) return@collect
                    if (state is LoadingState.Success) {
                        val response = state.response
                        val nextFeedUid = response.uid.orEmpty()
                        val nextFeedUsername = response.username.orEmpty()
                        val nextReplyCount = response.replynum.orEmpty()
                        val nextFeedTypeName = response.feedTypeName.orEmpty()
                        val nextFeedType = response.feedType.orEmpty()

                        var nextItemSize = 2
                        var nextArticleList: List<FeedArticleContentBean>? = null
                        val parsedArticles =
                            FeedItemKeys.parseFeedArticleContent(response.messageRawOutput, SHARED_GSON)
                        if (parsedArticles.isNotEmpty()) {
                            nextArticleList = parsedArticles
                            nextItemSize = calculateArticleHeaderItemSize(response, parsedArticles.size)
                        }

                        var nextTopId: String? = null
                        var nextMeId: String? = null
                        val updatedTopReplyRows = response.topReplyRows?.let { rows ->
                            val first = rows.getOrNull(0) ?: return@let rows
                            nextTopId = first.id
                            val unameTag = when (first.uid) {
                                nextFeedUid -> " [楼主]"
                                else -> EMPTY_STRING
                            }
                            val formattedFirst = first.copy(
                                username = "${first.username}$unameTag [置顶]",
                                replyRows = first.replyRows?.map {
                                    it.copy(message = generateMess(it, nextFeedUid, first.uid))
                                }
                            )
                            listOf(formattedFirst) + rows.drop(1)
                        }
                        val updatedReplyMeRows = response.replyMeRows?.let { rows ->
                            val first = rows.getOrNull(0) ?: return@let rows
                            nextMeId = first.id
                            val formattedFirst = first.copy(
                                replyRows = first.replyRows?.map {
                                    it.copy(message = generateMess(it, nextFeedUid, first.uid))
                                }
                            )
                            listOf(formattedFirst) + rows.drop(1)
                        }
                        val normalizedResponse = response.copy(
                            topReplyRows = updatedTopReplyRows,
                            replyMeRows = updatedReplyMeRows,
                        )

                        if (CookieUtil.recordHistory && !historyFavoriteRepo.checkHistory(requestId)) {
                            recordHistory(
                                feedId = requestId,
                                authorUid = nextFeedUid,
                                username = normalizedResponse.username.orEmpty(),
                                avatar = normalizedResponse.userAvatar.orEmpty(),
                                device = normalizedResponse.deviceTitle.orEmpty(),
                                message = with(normalizedResponse.message.orEmpty()) {
                                    if (this.length > 150) this.substring(0, 150) else this
                                },
                                pubDate = normalizedResponse.dateline.toString()
                            )
                        }
                        val nextFav = historyFavoriteRepo.checkFavorite(requestId)
                        val nextBlocked = blackListRepo.checkUid(nextFeedUid)

                        withContext(Dispatchers.Main) {
                            if (generation != fetchFeedGeneration) return@withContext
                            feedUid = nextFeedUid
                            feedUsername = nextFeedUsername
                            replyCount = nextReplyCount
                            feedTypeName = nextFeedTypeName
                            feedType = nextFeedType
                            topId = nextTopId
                            meId = nextMeId
                            itemSize = nextItemSize
                            articleList = nextArticleList
                            isFav = nextFav
                            isBlocked = nextBlocked
                            feedState = LoadingState.Success(normalizedResponse)
                            isRefreshing = false
                            fetchData()
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            if (generation != fetchFeedGeneration) return@withContext
                            feedState = state
                            isRefreshing = false
                        }
                    }
                }
        }
    }

    var feedUid: String = EMPTY_STRING
    var feedUsername: String = EMPTY_STRING
    var feedTypeName by mutableStateOf(EMPTY_STRING)

    override suspend fun customFetchData() =
        networkRepo.getFeedContentReply(
            id, listType, page, firstItem, lastItem, discussMode,
            feedType, blockStatus, fromFeedAuthor
        )

    override fun handleResponse(response: List<HomeFeedResponse.Data>): List<HomeFeedResponse.Data> {
        val currentFeedUid = feedUid
        val currentListType = listType
        val currentTopId = topId
        val currentMeId = meId

        val formatted = response.map { item ->
            item.copy(
                username = "${item.username}${if (item.uid == currentFeedUid) " [楼主]" else EMPTY_STRING}",
                replyRows = item.replyRows?.map {
                    it.copy(
                        message = generateMess(
                            it,
                            currentFeedUid,
                            item.uid
                        )
                    )
                }
            )
        }

        return FeedItemKeys.deduplicateFeedItems(formatted)
            .filterNot {
                if (currentListType == "lastupdate_desc")
                    it.id in listOf(currentTopId, currentMeId)
                else false
            }
    }

    var isPull = false
    override fun refresh() {
        if (!isRefreshing && !isLoadMore) {
            if (feedState is LoadingState.Success) {
                resetParams()
                isRefreshing = true
                fetchData()
            } else {
                if (isPull) {
                    isPull = false
                    viewModelScope.launch {
                        isRefreshing = true
                        delay(50)
                        isRefreshing = false
                    }
                }
                feedState = LoadingState.Loading
                fetchFeedData()
            }
        }
    }

    private fun generateMess(
        reply: HomeFeedResponse.Data,
        feedUid: String?,
        uid: String?
    ): String = run {
        val replyTag =
            when (reply.uid) {
                feedUid -> " [楼主] "
                uid -> " [层主] "
                else -> EMPTY_STRING
            }

        val rReplyTag =
            when (reply.ruid) {
                feedUid -> " [楼主] "
                uid -> " [层主] "
                else -> EMPTY_STRING
            }

        val rReplyUser =
            when (reply.ruid) {
                uid -> EMPTY_STRING
                else -> """<a class="feed-link-uname" href="/u/${reply.ruid}">${reply.rusername}${rReplyTag}</a>"""
            }

        val replyPic =
            when (reply.pic) {
                EMPTY_STRING -> EMPTY_STRING
                else -> """ <a class=\"feed-forward-pic\" href=${reply.pic}>查看图片(${reply.picArr?.size})</a>"""
            }

        """<a class="feed-link-uname" href="/u/${reply.uid}">${reply.username}${replyTag}</a>回复${rReplyUser}: ${reply.message}${replyPic}"""

    }

    var isSheet: Boolean = false
    var frid: String? = null
    var replyId: String = EMPTY_STRING
    var replyUid: String = EMPTY_STRING
    var replyName: String = EMPTY_STRING
    private var replyPage = 1
    private var replyLastItem: String? = null
    var isEndReply = false
    private var isLoadMoreReply = false
    var replyLoadingState by mutableStateOf<LoadingState<List<HomeFeedResponse.Data>>>(LoadingState.Loading)
        private set
    var replyFooterState by mutableStateOf<FooterState>(FooterState.Success)
        private set

    private fun getReplyTop(): HomeFeedResponse.Data? {
        val replyTop =
            when (frid ?: replyId) {
                topId ->
                    (feedState as? LoadingState.Success)?.response?.topReplyRows?.getOrNull(0)

                meId ->
                    (feedState as? LoadingState.Success)?.response?.replyMeRows?.getOrNull(0)

                else ->
                    (loadingState as? LoadingState.Success)?.response?.find {
                        it.id == (frid ?: replyId)
                    }
            }
        return if (!frid.isNullOrEmpty())
            replyTop?.replyRows?.find { it.id == replyId }
        else replyTop
    }

    fun fetchTotalReply() {
        fetchReplyJob?.cancel()
        val generation = ++fetchReplyGeneration
        val requestReplyId = replyId
        val requestReplyPage = replyPage
        val requestReplyLastItem = replyLastItem
        val requestReplyUid = replyUid
        val requestIsLoadMore = isLoadMoreReply
        fetchReplyJob = viewModelScope.launch(Dispatchers.IO) {
            networkRepo.getReply2Reply(requestReplyId, requestReplyPage, requestReplyLastItem)
                .collect { state ->
                    if (generation != fetchReplyGeneration) return@collect
                    when (state) {
                        LoadingState.Empty -> {
                            withContext(Dispatchers.Main) {
                                if (generation != fetchReplyGeneration) return@withContext
                                if (replyLoadingState is LoadingState.Success && requestIsLoadMore) {
                                    replyFooterState = FooterState.End
                                } else {
                                    replyLoadingState = getReplyTop()?.let {
                                        LoadingState.Success(listOf(it))
                                    } ?: state
                                    replyFooterState = FooterState.End
                                }
                                isEndReply = true
                                isLoadMoreReply = false
                            }
                        }

                        is LoadingState.Error -> {
                            withContext(Dispatchers.Main) {
                                if (generation != fetchReplyGeneration) return@withContext
                                if (replyLoadingState is LoadingState.Success) {
                                    replyFooterState = FooterState.Error(
                                        errMsg = state.errMsg,
                                        isCaptcha = state.isCaptcha,
                                        captchaType = state.captchaType,
                                    )
                                } else {
                                    replyLoadingState = state
                                }
                                isEndReply = true
                                isLoadMoreReply = false
                            }
                        }

                        LoadingState.Loading -> {
                            withContext(Dispatchers.Main) {
                                if (generation != fetchReplyGeneration) return@withContext
                                if (replyLoadingState is LoadingState.Success) {
                                    replyFooterState = FooterState.Loading
                                } else {
                                    replyLoadingState = state
                                }
                            }
                        }

                        is LoadingState.Success -> {
                            val mapped = state.response
                                .filter { it.entityType == "feed_reply" }
                                .map { reply ->
                                    reply.copy(username = generateName(reply, requestReplyUid))
                                }
                            withContext(Dispatchers.Main) {
                                if (generation != fetchReplyGeneration) return@withContext
                                replyPage++
                                var response = mapped
                                if (replyPage == 2) {
                                    getReplyTop()?.let {
                                        response = listOf(it) + response
                                    }
                                }
                                replyLastItem = response.lastOrNull()?.id
                                replyLoadingState =
                                    if (requestIsLoadMore)
                                        LoadingState.Success(
                                            FeedItemKeys.deduplicateFeedItems(
                                                ((replyLoadingState as? LoadingState.Success)?.response
                                                    ?: emptyList()) + response
                                            )
                                        )
                                    else
                                        LoadingState.Success(FeedItemKeys.deduplicateFeedItems(response))
                                replyFooterState = FooterState.Success
                                isLoadMoreReply = false
                            }
                        }
                    }
                }
        }
    }

    private fun generateName(data: HomeFeedResponse.Data, uid: String): String = run {
        val replyTag =
            when (data.uid) {
                feedUid -> " [楼主] "
                uid -> " [层主] "
                else -> EMPTY_STRING
            }

        val rReplyTag =
            when (data.ruid) {
                feedUid -> " [楼主] "
                uid -> " [层主] "
                else -> EMPTY_STRING
            }

        if (data.ruid == "0" || data.ruid.isNullOrBlank())
            """<a class="feed-link-uname" href="/u/${data.uid}">${data.username}$replyTag</a>"""
        else
            """<a class="feed-link-uname" href="/u/${data.uid}">${data.username}$replyTag</a>回复<a class="feed-link-uname" href="/u/${data.ruid}">${data.rusername}$rReplyTag</a>"""
    }

    fun openReplyThread(replyId: String, replyUid: String, frid: String?) {
        resetReplyState(clearTarget = true)
        this.replyId = replyId
        this.replyUid = replyUid
        this.frid = frid
        fetchTotalReply()
    }

    fun resetReplyState(clearTarget: Boolean = false) {
        fetchReplyJob?.cancel()
        fetchReplyJob = null
        fetchReplyGeneration++
        replyPage = 1
        isLoadMoreReply = false
        isEndReply = false
        replyLastItem = null
        if (clearTarget) {
            frid = null
            isSheet = false
        }
        replyLoadingState = LoadingState.Loading
        replyFooterState = FooterState.Success
    }

    fun loadMoreReply() {
        if (!isLoadMoreReply) {
            isEndReply = false
            isLoadMoreReply = true
            if (replyLoadingState is LoadingState.Success) {
                replyFooterState = FooterState.Loading
            } else {
                replyLoadingState = LoadingState.Loading
            }
            fetchTotalReply()
        }
    }

    override fun handleLikeResponse(id: String, like: Int, count: String?): Boolean? {
        return if (id in listOf(this.id, topId, meId)) {
            var response = (feedState as? LoadingState.Success)?.response ?: return true
            val isLike = if (like == 1) 0 else 1
            when (id) {
                this.id -> {
                    response = response.copy(
                        likenum = count,
                        userAction = HomeFeedResponse.UserAction(isLike)
                    )
                }

                topId -> {
                    response.topReplyRows?.getOrNull(0)?.let {
                        response = response.copy(
                            topReplyRows = listOf(
                                it.copy(
                                    likenum = count,
                                    userAction = HomeFeedResponse.UserAction(isLike)
                                )
                            )
                        )
                    }

                }

                meId -> {
                    response.replyMeRows?.getOrNull(0)?.let {
                        response = response.copy(
                            replyMeRows = listOf(
                                it.copy(
                                    likenum = count,
                                    userAction = HomeFeedResponse.UserAction(isLike)
                                )
                            )
                        )
                    }

                }
            }
            feedState = LoadingState.Success(response)
            true
        } else null
    }

    fun blockUser() {
        val currentlyBlocked = isBlocked
        val targetFeedId = id
        val targetUid = feedUid
        if (targetUid.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            if (currentlyBlocked)
                blackListRepo.deleteUid(targetUid)
            else
                blackListRepo.saveUid(targetUid)
            withContext(Dispatchers.Main) {
                if (id == targetFeedId && feedUid == targetUid) {
                    isBlocked = !currentlyBlocked
                }
            }
        }
    }

    fun onFav() {
        val currentlyFav = isFav
        val targetFeedId = id
        val targetAuthorUid = feedUid
        val responseSnapshot = (feedState as? LoadingState.Success)?.response
        val favEntity = if (!currentlyFav) {
            val response = responseSnapshot ?: return
            FeedEntity(
                id = targetFeedId,
                uid = response.uid ?: targetAuthorUid,
                uname = response.username.orEmpty(),
                avatar = response.userAvatar.orEmpty(),
                device = response.deviceTitle.orEmpty(),
                message = with(response.message.orEmpty()) {
                    if (this.length > 150) this.substring(0, 150) else this
                },
                pubDate = response.dateline.toString(),
            )
        } else null
        viewModelScope.launch(Dispatchers.IO) {
            if (currentlyFav) {
                historyFavoriteRepo.deleteFavorite(targetFeedId)
            } else if (favEntity != null) {
                historyFavoriteRepo.insertFavorite(favEntity)
            }
            withContext(Dispatchers.Main) {
                if (id == targetFeedId) {
                    isFav = !currentlyFav
                }
            }
        }
    }

    override fun handleLoadMore(response: List<HomeFeedResponse.Data>): List<HomeFeedResponse.Data> {
        return FeedItemKeys.deduplicateFeedItems(response)
    }

    override fun handleBlockUser(
        uid: String,
        response: List<HomeFeedResponse.Data>
    ): List<HomeFeedResponse.Data>? {
        var feedResponse = (feedState as? LoadingState.Success)?.response ?: return null
        feedResponse.topReplyRows?.getOrNull(0)?.let { reply ->
            feedResponse = if (reply.uid == uid)
                feedResponse.copy(topReplyRows = null)
            else
                feedResponse.copy(
                    topReplyRows = listOf(
                        reply.copy(
                            replyRows = reply.replyRows?.filterNot { it.uid == uid }
                        )
                    )
                )
        }
        feedResponse.replyMeRows?.getOrNull(0)?.let { reply ->
            feedResponse = if (reply.uid == uid)
                feedResponse.copy(replyMeRows = null)
            else
                feedResponse.copy(
                    replyMeRows = listOf(
                        reply.copy(
                            replyRows = reply.replyRows?.filterNot { it.uid == uid }
                        )
                    )
                )
        }
        feedState = LoadingState.Success(feedResponse)
        return if (frid.isNullOrEmpty()) null
        else response.map { item ->
            if (item.id == frid) {
                item.copy(replyRows = item.replyRows?.filterNot { it.uid == uid })
            } else item
        }
    }

    fun onBlockReplyUser(uid: String) {
        viewModelScope.launch(Dispatchers.IO) {
            blackListRepo.saveUid(uid)

            withContext(Dispatchers.Main) {
                val current = (replyLoadingState as? LoadingState.Success)?.response ?: return@withContext
                val response = current.filterNot { it.uid == uid }
                replyLoadingState = LoadingState.Success(response)
            }
        }
    }

    fun onDeleteRely(id: String, deleteType: LikeType) {
        val url = if (deleteType == LikeType.FEED) "/v6/feed/deleteFeed"
        else "/v6/feed/deleteReply"
        viewModelScope.launch(Dispatchers.IO) {
            networkRepo.postDelete(url, id)
                .collect { result ->
                    val response = result.getOrNull()
                    withContext(Dispatchers.Main) {
                        if (response != null) {
                            if (!response.message.isNullOrEmpty()) {
                                toastText = response.message
                            } else if (response.data?.count == "删除成功") {
                                toastText = response.data.count
                                val current = (replyLoadingState as? LoadingState.Success)?.response
                                if (current != null) {
                                    replyLoadingState = LoadingState.Success(current.filterNot { it.id == id })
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

    fun onLikeReply(id: String, like: Int, likeType: LikeType) {
        val isLike = when (likeType) {
            LikeType.FEED -> if (like == 1) "unlike" else "like"
            LikeType.REPLY -> if (like == 1) "unLikeReply" else "likeReply"
        }
        val likeUrl = "/v6/feed/$isLike"
        val targetLike = if (like == 1) 0 else 1
        viewModelScope.launch(Dispatchers.IO) {
            networkRepo.postLike(likeUrl, id)
                .collect { result ->
                    val response = result.getOrNull()
                    withContext(Dispatchers.Main) {
                        if (response != null) {
                            if (!response.message.isNullOrEmpty()) {
                                toastText = response.message
                            } else if (response.data != null) {
                                if (handleLikeResponse(id, like, response.data.count) == null) {
                                    val current = (replyLoadingState as? LoadingState.Success)?.response
                                    if (current != null) {
                                        val dataList = current.map {
                                            if (it.id == id) {
                                                it.copy(
                                                    likenum = response.data.count,
                                                    userAction = it.userAction?.copy(like = targetLike)
                                                        ?: HomeFeedResponse.UserAction(like = targetLike)
                                                )
                                            } else it
                                        }
                                        replyLoadingState = LoadingState.Success(dataList)
                                    }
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

    fun updateReply(data: HomeFeedResponse.Data) {
        viewModelScope.launch(Dispatchers.Main) {
            if (isSheet) {
                isSheet = false
                val reply = data.copy(username = generateName(data, replyUid))
                var response = (replyLoadingState as? LoadingState.Success)?.response ?: emptyList()
                val position = response.map { it.id }.indexOf(replyId)
                response = response.toMutableList().also {
                    it.add((position + 1).coerceIn(0, it.size), reply)
                }
                replyLoadingState = LoadingState.Success(response)
            } else {
                val reply = data.copy(message = generateMess(data, feedUid, replyUid))
                if ((frid ?: replyId) in listOf(topId, meId)) {
                    var feedResponse = (feedState as? LoadingState.Success)?.response ?: return@launch
                    if ((frid ?: replyId) == topId)
                        feedResponse.topReplyRows?.getOrNull(0)?.let {
                            feedResponse = feedResponse.copy(
                                topReplyRows = listOf(
                                    it.copy(
                                        replyRows = (it.replyRows ?: emptyList()) + listOf(reply)
                                    )
                                )
                            )
                        }
                    else
                        feedResponse.replyMeRows?.getOrNull(0)?.let {
                            feedResponse = feedResponse.copy(
                                replyMeRows = listOf(
                                    it.copy(
                                        replyRows = (it.replyRows ?: emptyList()) + listOf(reply)
                                    )
                                )
                            )
                        }
                    feedState = LoadingState.Success(feedResponse)
                } else {
                    var response = (loadingState as? LoadingState.Success)?.response ?: emptyList()
                    response = if (replyType == "feed") {
                        listOf(data) + response
                    } else {
                        response.map { item ->
                            if (item.id == (frid ?: replyId)) {
                                item.copy(
                                    replyRows = (item.replyRows ?: emptyList()) + listOf(reply)
                                )
                            } else item
                        }
                    }
                    loadingState = LoadingState.Success(response)
                }
            }
        }
    }

    override fun handleDeleteResponse(
        id: String,
        response: List<HomeFeedResponse.Data>
    ): List<HomeFeedResponse.Data>? {
        return if (!frid.isNullOrEmpty()) {
            when (frid) {
                topId, meId -> {
                    var feedResponse = (feedState as? LoadingState.Success)?.response ?: return null
                    if (frid == topId)
                        feedResponse.topReplyRows?.getOrNull(0)?.let { reply ->
                            feedResponse = feedResponse.copy(
                                topReplyRows = listOf(
                                    reply.copy(replyRows = reply.replyRows?.filterNot { it.id == id })
                                )
                            )
                        }
                    else
                        feedResponse.replyMeRows?.getOrNull(0)?.let { reply ->
                            feedResponse = feedResponse.copy(
                                replyMeRows = listOf(
                                    reply.copy(replyRows = reply.replyRows?.filterNot { it.id == id })
                                )
                            )
                        }
                    feedState = LoadingState.Success(feedResponse)
                    null
                }

                else -> {
                    response.map { item ->
                        if (item.id == frid)
                            item.copy(replyRows = item.replyRows?.filterNot { it.id == id })
                        else item
                    }
                }
            }
        } else {
            if (id in listOf(topId, meId)) {
                var feedResponse = (feedState as? LoadingState.Success)?.response ?: return null
                feedResponse = if (id == topId)
                    feedResponse.copy(topReplyRows = null)
                else
                    feedResponse.copy(replyMeRows = null)
                feedState = LoadingState.Success(feedResponse)
                null
            } else super.handleDeleteResponse(id, response)
        }
    }

    fun refresh(id: String, isViewReply: Boolean) {
        resetParams()
        isRefreshing = false
        articleList = null
        itemSize = 2
        resetState()
        this.id = id
        this.isViewReply = isViewReply
        refresh()
    }

    private fun resetParams() {
        page = 1
        isEnd = false
        isLoadMore = false
        firstItem = null
        lastItem = null
    }

    fun openCaptchaVerification(
        captchaType: String?,
        retryTarget: CaptchaRetryTarget,
    ) {
        activeCaptchaType = captchaType ?: "err_request_captcha"
        pendingCaptchaRetryTarget = retryTarget
        if (activeCaptchaType.equals("err_request_captcha_v2", ignoreCase = true)) {
            CaptchaDiagLog.i("dialog_v2_retry target=$retryTarget")
            retryAfterCaptcha()
            return
        }
        val justPassedGraphicCaptcha =
            lastGraphicCaptchaPassedAtMs > 0L &&
                (System.currentTimeMillis() - lastGraphicCaptchaPassedAtMs) < RECENT_VALIDATE_WINDOW_MS &&
                activeCaptchaType.equals("err_request_captcha_v2", ignoreCase = true)
        captchaErrorText = if (justPassedGraphicCaptcha) {
            "刚刚图形验证已通过，但酷安服务端对该评论接口仍返回 V2 风控校验，建议直接点击下方「打开酷安官方网页」查看评论。"
        } else {
            null
        }
        CaptchaDiagLog.i(
            "dialog_open type=$activeCaptchaType target=$retryTarget justPassed=$justPassedGraphicCaptcha"
        )
        showCaptchaDialog = true
        refreshCaptchaImage(clearError = !justPassedGraphicCaptcha)
    }

    fun refreshCaptchaImage(clearError: Boolean = true) {
        captchaImageJob?.cancel()
        isLoadingCaptchaImage = true
        if (clearError) {
            captchaErrorText = null
        }
        val url = "/v6/account/captchaImage?t=${System.currentTimeMillis() / 1000}&w=270&h=113"
        captchaImageJob = viewModelScope.launch(Dispatchers.IO) {
            networkRepo.getValidateCaptcha(url)
                .collect { result ->
                    val bitmap = result.getOrNull()?.body()?.use { body ->
                        BitmapFactory.decodeStream(body.byteStream())
                    }
                    withContext(Dispatchers.Main) {
                        isLoadingCaptchaImage = false
                        if (bitmap != null) {
                            captchaBitmap = bitmap
                        } else {
                            captchaErrorText = "验证码图片加载失败，请点击图片重试或打开官方网页"
                        }
                    }
                }
        }
    }

    fun submitManualCaptcha(code: String) {
        val trimmed = code.trim()
        if (trimmed.isEmpty() || isSubmittingCaptcha) return
        isSubmittingCaptcha = true
        captchaErrorText = null
        val payload = buildRequestValidatePayload(trimmed)
        captchaValidateJob?.cancel()
        captchaValidateJob = viewModelScope.launch(Dispatchers.IO) {
            try {
                networkRepo.postRequestValidate(payload)
                    .collect { result ->
                        val response = result.getOrNull()
                        withContext(Dispatchers.Main) {
                            if (response != null) {
                                if (isValidateSuccess(response)) {
                                    CaptchaDiagLog.i("submit_outcome ok=true target=$pendingCaptchaRetryTarget")
                                    lastGraphicCaptchaPassedAtMs = System.currentTimeMillis()
                                    showCaptchaDialog = false
                                    captchaBitmap = null
                                    captchaErrorText = null
                                    toastText = "验证通过，正在重新加载"
                                    retryAfterCaptcha()
                                } else {
                                    val msg = formatValidateFailureMessage(response)
                                    val willAutoRefresh = shouldAutoRefreshCaptchaOnFailure(response)
                                    CaptchaDiagLog.i(
                                        "submit_outcome ok=false status=${response.status} err=${response.error} msgStatus=${response.messageStatus} autoRefresh=$willAutoRefresh msg=${CaptchaDiagLog.sanitizeBodySnippet(msg, 120)}"
                                    )
                                    captchaErrorText = msg
                                    if (willAutoRefresh) {
                                        refreshCaptchaImage(clearError = false)
                                    }
                                }
                            } else {
                                val errMsg = result.exceptionOrNull()?.message ?: "提交验证失败，请检查网络"
                                CaptchaDiagLog.i("submit_outcome ok=false exception=${CaptchaDiagLog.sanitizeBodySnippet(errMsg, 120)}")
                                captchaErrorText = errMsg
                            }
                        }
                    }
            } finally {
                withContext(Dispatchers.Main) {
                    isSubmittingCaptcha = false
                }
            }
        }
    }

    fun dismissCaptchaDialog() {
        captchaImageJob?.cancel()
        captchaValidateJob?.cancel()
        isLoadingCaptchaImage = false
        isSubmittingCaptcha = false
        showCaptchaDialog = false
        captchaErrorText = null
    }

    private fun retryAfterCaptcha() {
        when (pendingCaptchaRetryTarget) {
            CaptchaRetryTarget.FEED -> {
                feedState = LoadingState.Loading
                fetchFeedData()
            }

            CaptchaRetryTarget.REPLY_LIST -> {
                loadingState = LoadingState.Loading
                refresh()
            }

            CaptchaRetryTarget.REPLY_FOOTER -> {
                loadMore()
            }

            CaptchaRetryTarget.SUB_REPLY -> {
                if (replyLoadingState !is LoadingState.Success) {
                    replyLoadingState = LoadingState.Loading
                    fetchTotalReply()
                } else {
                    loadMoreReply()
                }
            }
        }
    }

    fun resetState() {
        fetchFeedJob?.cancel()
        fetchFeedJob = null
        fetchFeedGeneration++
        dismissCaptchaDialog()
        cancelFetch()
        resetReplyState(clearTarget = true)
        id = EMPTY_STRING
        feedTypeName = EMPTY_STRING
        feedState = LoadingState.Loading
        loadingState = LoadingState.Loading
    }

    companion object {
        private val SHARED_GSON = Gson()
        private const val RECENT_VALIDATE_WINDOW_MS = 30_000L

        internal fun buildRequestValidatePayload(code: String): HashMap<String, String?> {
            return hashMapOf(
                "type" to "err_request_captcha",
                "code" to code.trim(),
                "mobile" to "",
                "idcard" to "",
                "name" to "",
            )
        }

        internal fun isValidateSuccess(response: LikeResponse): Boolean {
            if (!response.error.isNullOrBlank()) return false
            if (!response.messageStatus.isNullOrBlank() && response.messageStatus != "0") return false
            if (!response.message.isNullOrBlank()) return false
            val status = response.status
            if (status != null && status != 0 && status != 1) return false
            val countMsg = response.data?.count?.trim().orEmpty()
            return countMsg == "验证通过" || countMsg.contains("通过") || countMsg.contains("成功")
        }

        internal fun formatValidateFailureMessage(response: LikeResponse): String {
            val primary = response.message?.trim()?.takeIf { it.isNotEmpty() }
                ?: response.data?.count?.trim()?.takeIf { it.isNotEmpty() }
                ?: "验证未通过，请重试或前往酷安官方网页验证"
            val codeTag = response.messageStatus?.trim()?.takeIf { it.isNotEmpty() && it != "0" }
                ?: response.error?.trim()?.takeIf { it.isNotEmpty() && it != "0" }
            return if (codeTag != null && !primary.contains(codeTag)) {
                "$primary（$codeTag）"
            } else {
                primary
            }
        }

        internal fun shouldAutoRefreshCaptchaOnFailure(response: LikeResponse): Boolean {
            val msg = response.message.orEmpty()
            return msg.contains("验证码") || msg.contains("过期")
        }

        internal fun calculateArticleHeaderItemSize(
            response: HomeFeedResponse.Data,
            articleCount: Int,
        ): Int {
            if (articleCount <= 0) return 2
            var size = 2 // header + bottom
            if (!response.messageCover.isNullOrEmpty()) size++
            if (!response.title.isNullOrEmpty()) size++
            if (response.targetRow != null || !response.relationRows.isNullOrEmpty()) size++
            return size + articleCount
        }
    }

}