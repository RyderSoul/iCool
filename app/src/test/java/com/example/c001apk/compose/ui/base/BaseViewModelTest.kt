package com.example.c001apk.compose.ui.base

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.c001apk.compose.logic.dao.StringEntityDao
import com.example.c001apk.compose.logic.model.HomeFeedResponse
import com.example.c001apk.compose.logic.model.StringEntity
import com.example.c001apk.compose.logic.network.ApiService
import com.example.c001apk.compose.logic.repository.BlackListRepo
import com.example.c001apk.compose.logic.repository.NetworkRepo
import com.example.c001apk.compose.logic.state.FooterState
import com.example.c001apk.compose.logic.state.LoadingState
import com.example.c001apk.compose.util.CookieUtil
import com.example.c001apk.compose.util.FeedItemKeys
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.lang.reflect.Proxy

class BaseViewModelTest {

    private var origShowSquare: Boolean = true
    private lateinit var testScope: CoroutineScope

    @Before
    fun setUp() {
        origShowSquare = CookieUtil.showSquare
        CookieUtil.showSquare = true
        testScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    }

    @After
    fun tearDown() {
        CookieUtil.showSquare = origShowSquare
        testScope.cancel()
    }

    @Test
    fun batchBlacklistFilter_blocksUidFromUidAndCaseInsensitiveTopics() = runBlocking {
        val userDao = FakeStringEntityDao(mutableListOf(StringEntity("100"), StringEntity("200")))
        val topicDao = FakeStringEntityDao(mutableListOf(StringEntity("iphone"), StringEntity("广告")))
        val blackListRepo = BlackListRepo(userDao, topicDao)

        val pageItems = listOf(
            testFeed(id = "1", entityId = "e1", uid = "100", tags = "数码"), // blocked by uid
            testFeed(id = "2", entityId = "e2", uid = "999", fromuid = "200", tags = "数码"), // blocked by fromuid
            testFeed(id = "3", entityId = "e3", uid = "300", tags = "iPhone 16 Pro"), // blocked by case-insensitive tags
            testFeed(id = "4", entityId = "e4", uid = "301", ttitle = "超值广告推荐"), // blocked by ttitle
            testFeed(
                id = "5",
                entityId = "e5",
                uid = "302",
                relationRows = arrayListOf(
                    HomeFeedResponse.RelationRows("r1", null, "IPHONE 配件", null, "topic")
                )
            ), // blocked by relationRows[0] case-insensitive
            testFeed(id = "6", entityId = "e6", uid = "303", tags = "Android", ttitle = "搞机"), // allowed!
            testFeed(id = "7", entityId = "e7", entityType = "unknown_type", entityTemplate = "unknown_tpl"), // filtered by type
        )

        val vm = TestBaseViewModel(
            networkRepo = dummyNetworkRepo(),
            blackListRepo = blackListRepo,
            scope = testScope,
            pages = listOf(LoadingState.Success(pageItems)),
        )

        vm.fetchData()
        vm.awaitFetchIdle()

        val success = vm.loadingState as LoadingState.Success
        assertEquals(listOf("6"), success.response.map { it.id })
        assertEquals("1", vm.firstItem)
        assertEquals("7", vm.lastItem)
        assertEquals(2, vm.page)
        assertFalse(vm.isEnd)
    }

    @Test
    fun showSquareFalse_filtersIconMiniCards() = runBlocking {
        CookieUtil.showSquare = false
        val blackListRepo = BlackListRepo(FakeStringEntityDao(), FakeStringEntityDao())
        val items = listOf(
            testFeed(id = "1", entityId = "c1", entityType = "card", entityTemplate = "iconMiniScrollCard"),
            testFeed(id = "2", entityId = "c2", entityType = "card", entityTemplate = "iconMiniGridCard"),
            testFeed(id = "3", entityId = "c3", entityType = "card", entityTemplate = "titleCard"),
            testFeed(id = "4", entityId = "f4", entityType = "feed"),
        )
        val vm = TestBaseViewModel(
            networkRepo = dummyNetworkRepo(),
            blackListRepo = blackListRepo,
            scope = testScope,
            pages = listOf(LoadingState.Success(items)),
        )

        vm.fetchData()
        vm.awaitFetchIdle()

        val success = vm.loadingState as LoadingState.Success
        assertEquals(listOf("3", "4"), success.response.map { it.id })
    }

    @Test
    fun emptyFilteredPages_autoRetryCapsAtMaxRetriesAndPreservesRawCursor() = runBlocking {
        val userDao = FakeStringEntityDao(mutableListOf(StringEntity("blocked_u")))
        val blackListRepo = BlackListRepo(userDao, FakeStringEntityDao())

        val pages = listOf(
            LoadingState.Success(listOf(testFeed(id = "10", entityId = "e10", uid = "blocked_u"))),
            LoadingState.Success(listOf(testFeed(id = "20", entityId = "e20", uid = "blocked_u"))),
            LoadingState.Success(listOf(testFeed(id = "30", entityId = "e30", uid = "blocked_u"))),
            LoadingState.Success(listOf(testFeed(id = "40", entityId = "e40", uid = "allowed_u"))),
        )

        val vm = TestBaseViewModel(
            networkRepo = dummyNetworkRepo(),
            blackListRepo = blackListRepo,
            scope = testScope,
            pages = pages,
        )

        vm.fetchData()
        vm.awaitFetchIdle()

        // Initial fetch + MAX_EMPTY_FILTERED_RETRIES (2) = 3 calls total
        assertEquals(BaseViewModel.MAX_EMPTY_FILTERED_RETRIES + 1, vm.fetchCount)
        // Raw cursor advanced across every empty filtered page
        assertEquals(listOf(null, "10", "20"), vm.requestedLastItems)
        assertEquals("30", vm.lastItem)
        assertEquals(LoadingState.Empty, vm.loadingState)
        assertTrue(vm.isEnd)
        assertFalse(vm.isLoadMore)
    }

    @Test
    fun emptyFilteredLoadMoreAfterExistingItems_retriesAndStopsWithFooterEnd() = runBlocking {
        val blackListRepo = BlackListRepo(FakeStringEntityDao(), FakeStringEntityDao())
        val existing = testFeed(id = "1", entityId = "dup_id", uid = "u1")
        val duplicatePage = listOf(testFeed(id = "2", entityId = "dup_id", uid = "u1"))
        val duplicatePage2 = listOf(testFeed(id = "3", entityId = "dup_id", uid = "u1"))
        val duplicatePage3 = listOf(testFeed(id = "4", entityId = "dup_id", uid = "u1"))

        val vm = TestBaseViewModel(
            networkRepo = dummyNetworkRepo(),
            blackListRepo = blackListRepo,
            scope = testScope,
            pages = listOf(
                LoadingState.Success(listOf(existing)),
                LoadingState.Success(duplicatePage),
                LoadingState.Success(duplicatePage2),
                LoadingState.Success(duplicatePage3),
            ),
            deduplicate = true,
        )

        vm.fetchData()
        vm.awaitFetchIdle()
        assertEquals(1, (vm.loadingState as LoadingState.Success).response.size)

        vm.loadMore()
        vm.awaitFetchIdle()

        // 1 initial + 3 loadMore attempts (1 initial loadMore + 2 auto retries)
        assertEquals(4, vm.fetchCount)
        assertEquals(listOf(null, "1", "2", "3"), vm.requestedLastItems)
        assertEquals(1, (vm.loadingState as LoadingState.Success).response.size)
        assertEquals(FooterState.End, vm.footerState)
        assertTrue(vm.isEnd)
    }

    @Test
    fun onBlockUser_filtersBothUidAndFromUidAndPersists() = runBlocking {
        val userDao = FakeStringEntityDao()
        val blackListRepo = BlackListRepo(userDao, FakeStringEntityDao())
        val items = listOf(
            testFeed(id = "1", entityId = "e1", uid = "bad_u"),
            testFeed(id = "2", entityId = "e2", uid = "other", fromuid = "bad_u"),
            testFeed(id = "3", entityId = "e3", uid = "good_u"),
        )
        val vm = TestBaseViewModel(
            networkRepo = dummyNetworkRepo(),
            blackListRepo = blackListRepo,
            scope = testScope,
            pages = listOf(LoadingState.Success(items)),
        )

        vm.fetchData()
        vm.awaitFetchIdle()
        vm.onBlockUser("bad_u")
        vm.awaitBlockIdle()

        val remaining = (vm.loadingState as LoadingState.Success).response
        assertEquals(listOf("3"), remaining.map { it.id })
        assertTrue(blackListRepo.checkUid("bad_u"))
    }

    private class TestBaseViewModel(
        networkRepo: NetworkRepo,
        blackListRepo: BlackListRepo,
        private val scope: CoroutineScope,
        private val pages: List<LoadingState<List<HomeFeedResponse.Data>>>,
        private val deduplicate: Boolean = false,
    ) : BaseViewModel(networkRepo, blackListRepo) {
        override val ioDispatcher: CoroutineDispatcher = Dispatchers.Unconfined
        override val mainDispatcher: CoroutineDispatcher = Dispatchers.Unconfined
        override val vmScope: CoroutineScope = scope

        var fetchCount = 0
        val requestedLastItems = mutableListOf<String?>()

        override suspend fun customFetchData(): Flow<LoadingState<List<HomeFeedResponse.Data>>> {
            requestedLastItems.add(lastItem)
            val index = fetchCount++
            return flowOf(pages.getOrElse(index) { LoadingState.Empty })
        }

        override fun handleLoadMore(response: List<HomeFeedResponse.Data>): List<HomeFeedResponse.Data>? {
            return if (deduplicate) FeedItemKeys.deduplicateFeedItems(response) else null
        }
    }

    companion object {
        fun dummyNetworkRepo(): NetworkRepo {
            val api = Proxy.newProxyInstance(
                ApiService::class.java.classLoader,
                arrayOf(ApiService::class.java)
            ) { _, method, _ ->
                throw UnsupportedOperationException("Unexpected API call: ${method.name}")
            } as ApiService
            return NetworkRepo(api, api, api, api)
        }

        fun testFeed(
            id: String? = null,
            entityId: String? = null,
            entityType: String? = "feed",
            entityTemplate: String? = null,
            uid: String? = null,
            fromuid: String? = null,
            tags: String? = null,
            ttitle: String? = null,
            url: String? = null,
            title: String? = null,
            dateline: Long? = null,
            fuid: String? = null,
            likeUid: String? = null,
            messageCover: String? = null,
            targetRow: HomeFeedResponse.TargetRow? = null,
            relationRows: ArrayList<HomeFeedResponse.RelationRows>? = null,
        ): HomeFeedResponse.Data = HomeFeedResponse.Data(
            isStickTop = null, likeUserInfo = null, ukey = null, islast = null, isnew = null,
            messagePic = null, messageUid = null, messageUsername = null, messageUserAvatar = null,
            unreadNum = null, isTop = null, shorttitle = null, packageName = null, pkgBitType = null,
            localVersionName = null, localVersionCode = null, expand = false, forwardid = null,
            sourceId = null, istag = null, likeUsername = null, likeUid = likeUid, likeAvatar = null,
            fromUserAvatar = null, fromusername = null, fromuid = fromuid, note = null, extraKey = null,
            feedUid = null, fuid = fuid, rid = null, forwardSourceType = null, forwardSourceFeed = null,
            commentNum = null, fansNum = null, targetId = null, targetType = null, targetTypeTitle = null,
            replyMeRows = null, coverPic = null, isOpen = null, isOpenTitle = null, itemNum = null,
            followNum = null, description = null, subTitle = null, likeTime = null, extraTitle = null,
            extraUrl = null, extraPic = null, feedTypeName = null, vote = null, messageCover = messageCover,
            messageTitle = null, messageRawOutput = null, relationRows = relationRows, targetRow = targetRow,
            changeCount = null, isModified = null, ipLocation = null, isFeedAuthor = null, topReplyRows = null,
            extraDataArr = null, intro = null, tagPics = null, tabList = null, displayUsername = null,
            cover = null, selectedTab = null, homeTabCardRows = null, beLikeNum = null, version = null,
            apkversionname = null, apkversioncode = null, apksize = null, apkfile = null, lastupdate = null,
            follow = null, level = null, fans = null, logintime = null, experience = null, regdate = null,
            nextLevelExperience = null, bio = null, feed = null, gender = null, city = null, downnum = null,
            downCount = null, apkname = null, entityType = entityType, type = null, feedType = null,
            fetchType = null, entityTemplate = entityTemplate, entities = null, id = id, fid = null,
            url = url, uid = uid, ruid = null, changelog = null, username = null, rusername = null,
            tpic = null, message = null, pic = null, tags = tags, ttitle = ttitle, likenum = null,
            commentnum = null, replynum = null, forwardnum = null, favnum = null, dateline = dateline,
            createTime = null, deviceTitle = null, deviceName = null, recentReplyIds = null,
            recentLikeList = null, entityId = entityId, userAvatar = null, infoHtml = null, title = title,
            commentStatusText = null, commentStatus = null, picArr = null, replyRows = null,
            replyRowsMore = null, logo = null, hotNum = null, feedCommentNum = null, hotNumTxt = null,
            feedCommentNumTxt = null, commentnumTxt = null, commentCount = null, aliasTitle = null,
            userAction = null, userInfo = null, fUserInfo = null, isFollow = null,
        )
    }

    private class FakeStringEntityDao(
        private val store: MutableList<StringEntity> = mutableListOf()
    ) : StringEntityDao {
        override suspend fun insert(data: StringEntity) {
            store.add(data)
        }

        override suspend fun insertList(list: List<StringEntity>) {
            store.addAll(list)
        }

        override suspend fun updateHistory(data: String, newId: Long) {
            store.replaceAll { if (it.data == data) it.copy(id = newId) else it }
        }

        override suspend fun updateEmoji(oldData: String, newData: String, newId: Long) {
            store.replaceAll { if (it.data == oldData) StringEntity(newData, newId) else it }
        }

        override fun loadAllListLive(): LiveData<List<StringEntity>> = MutableLiveData(store.toList())

        override fun loadAllListFlow(): Flow<List<StringEntity>> = flowOf(store.toList())

        override suspend fun loadAllList(): List<StringEntity> = store.toList()

        override suspend fun isExist(data: String): Boolean = store.any { it.data == data }

        override suspend fun isContain(data: String): Boolean =
            store.any { it.data.isNotEmpty() && data.contains(it.data, ignoreCase = true) }

        override suspend fun delete(data: String) {
            store.removeAll { it.data == data }
        }

        override suspend fun delete(data: StringEntity) {
            store.removeAll { it.data == data.data }
        }

        override suspend fun deleteAll() {
            store.clear()
        }
    }
}
