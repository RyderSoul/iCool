package com.example.c001apk.compose.ui.home

import com.example.c001apk.compose.logic.model.HomeFeedResponse
import com.example.c001apk.compose.logic.network.ApiService
import com.example.c001apk.compose.logic.repository.FollowedCirclesInvalidator
import com.example.c001apk.compose.logic.repository.NetworkRepo
import com.example.c001apk.compose.ui.base.BaseViewModelTest.Companion.testFeed
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import okhttp3.Request
import okio.Timeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.lang.reflect.Proxy
import java.util.concurrent.atomic.AtomicInteger

class FollowedCirclesViewModelTest {

    private lateinit var testScope: CoroutineScope

    @Before
    fun setUp() {
        testScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    }

    @After
    fun tearDown() {
        testScope.cancel()
    }

    @Test
    fun interleavesProductsAndTopicsCapsAt12AndRefreshesOnInvalidation() = runBlocking {
        val topicCallCount = AtomicInteger(0)
        val productCallCount = AtomicInteger(0)

        var currentTopics = (1..8).map { i ->
            testFeed(id = "t$i", entityId = "et$i", title = "话题$i", url = "/t/topic$i")
        }
        var currentProducts = (1..8).map { i ->
            testFeed(id = "p$i", entityId = "ep$i", title = "数码$i", url = "/product/$i")
        }

        val fakeApi = Proxy.newProxyInstance(
            ApiService::class.java.classLoader,
            arrayOf(ApiService::class.java)
        ) { _, method, args ->
            if (method.name == "getDataList") {
                val url = args?.get(0) as? String
                val data = when (url) {
                    "#/topic/userFollowTagList" -> {
                        topicCallCount.incrementAndGet()
                        currentTopics
                    }
                    "#/product/followProductList" -> {
                        productCallCount.incrementAndGet()
                        currentProducts
                    }
                    else -> emptyList()
                }
                immediateCall(HomeFeedResponse(status = 1, error = null, message = null, messageStatus = null, data = data))
            } else {
                throw UnsupportedOperationException("Unexpected call: ${method.name}")
            }
        } as ApiService

        val networkRepo = NetworkRepo(fakeApi, fakeApi, fakeApi, fakeApi)
        val invalidator = FollowedCirclesInvalidator()

        val vm = object : FollowedCirclesViewModel(networkRepo, invalidator) {
            override val ioDispatcher: CoroutineDispatcher = Dispatchers.Unconfined
            override val mainDispatcher: CoroutineDispatcher = Dispatchers.Unconfined
            override val vmScope: CoroutineScope = testScope
            override fun onInit() {}
        }.apply {
            observeInvalidations()
        }

        vm.loadIfNeeded(isLogin = true, uid = "u1")
        vm.awaitIdle()

        assertFalse(vm.isLoading)
        assertEquals(8, vm.followedTopics.size)
        assertEquals(8, vm.followedProducts.size)
        // Interleaved product/topic capped at 12
        assertEquals(12, vm.combinedCircles.size)
        assertEquals("数码1", vm.combinedCircles[0].title)
        assertEquals("话题1", vm.combinedCircles[1].title)
        assertEquals("数码2", vm.combinedCircles[2].title)
        assertEquals("话题2", vm.combinedCircles[3].title)

        // Second non-forced load for same uid hits cache
        vm.loadIfNeeded(isLogin = true, uid = "u1")
        vm.awaitIdle()
        assertEquals(1, topicCallCount.get())
        assertEquals(1, productCallCount.get())

        // Follow/unfollow mutation invalidates cache and refreshes automatically
        currentTopics = listOf(testFeed(id = "t99", entityId = "et99", title = "新关注话题", url = "/t/new"))
        invalidator.invalidate()
        vm.awaitIdle()

        assertEquals(2, topicCallCount.get())
        assertEquals(2, productCallCount.get())
        assertEquals(listOf("新关注话题"), vm.followedTopics.map { it.title })

        // Logout clears state
        vm.loadIfNeeded(isLogin = false, uid = "")
        vm.awaitIdle()
        assertTrue(vm.followedTopics.isEmpty())
        assertTrue(vm.followedProducts.isEmpty())
        assertTrue(vm.combinedCircles.isEmpty())
    }

    private fun <T> immediateCall(value: T): Call<T> = object : Call<T> {
        override fun enqueue(callback: Callback<T>) {
            callback.onResponse(this, Response.success(value))
        }

        override fun execute(): Response<T> = Response.success(value)
        override fun isExecuted(): Boolean = true
        override fun cancel() {}
        override fun isCanceled(): Boolean = false
        override fun clone(): Call<T> = this
        override fun request(): Request = Request.Builder().url("https://api2.coolapk.com/").build()
        override fun timeout(): Timeout = Timeout.NONE
    }
}
