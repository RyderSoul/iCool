package com.example.c001apk.compose.ui.feed.reply

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.c001apk.compose.logic.dao.StringEntityDao
import com.example.c001apk.compose.logic.model.CreateFeedResponse
import com.example.c001apk.compose.logic.model.FeedContentResponse
import com.example.c001apk.compose.logic.model.StringEntity
import com.example.c001apk.compose.logic.network.ApiService
import com.example.c001apk.compose.logic.repository.NetworkRepo
import com.example.c001apk.compose.logic.repository.RecentEmojiRepo
import com.example.c001apk.compose.ui.base.BaseViewModelTest.Companion.testFeed
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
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
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

class ReplyViewModelTest {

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
    fun onPostReply_blocksReentryWhileInFlightAndRecoversAfterCompletion() = runBlocking {
        val callCount = AtomicInteger(0)
        val firstLatch = CountDownLatch(1)
        val secondLatch = CountDownLatch(1)
        val pendingCallbacks = java.util.Collections.synchronizedList(
            mutableListOf<Pair<Call<FeedContentResponse>, Callback<FeedContentResponse>>>()
        )

        val fakeApi = Proxy.newProxyInstance(
            ApiService::class.java.classLoader,
            arrayOf(ApiService::class.java)
        ) { _, method, _ ->
            if (method.name == "postReply") {
                val n = callCount.incrementAndGet()
                deferredCall<FeedContentResponse> { call, callback ->
                    pendingCallbacks.add(call to callback)
                    if (n == 1) firstLatch.countDown() else secondLatch.countDown()
                }
            } else {
                throw UnsupportedOperationException("Unexpected call: ${method.name}")
            }
        } as ApiService

        val vm = createViewModel(fakeApi)
        vm.type = "feed"
        vm.rid = "123"
        vm.replyAndFeedData["message"] = "hello"

        // Trigger twice concurrently -> only 1 call dispatched
        vm.onPostReply()
        assertTrue(vm.isSubmitting.value)
        vm.onPostReply()
        assertTrue(firstLatch.await(2, TimeUnit.SECONDS))
        assertEquals(1, callCount.get())

        // Complete the in-flight request -> isSubmitting recovers to false
        val (call, cb) = pendingCallbacks.removeAt(0)
        cb.onResponse(
            call,
            Response.success(
                FeedContentResponse(
                    status = 1,
                    error = null,
                    message = null,
                    messageStatus = null,
                    data = testFeed(id = "r1"),
                )
            )
        )
        vm.awaitSubmitIdle()

        assertFalse(vm.isSubmitting.value)
        assertTrue(vm.postFinished.value)

        // Subsequent submission works again and recovers after network failure
        vm.onPostReply()
        assertTrue(vm.isSubmitting.value)
        assertTrue(secondLatch.await(2, TimeUnit.SECONDS))
        val (call2, cb2) = pendingCallbacks.removeAt(0)
        cb2.onFailure(call2, RuntimeException("network error"))
        vm.awaitSubmitIdle()

        assertEquals(2, callCount.get())
        assertFalse(vm.isSubmitting.value)
        assertEquals("network error", vm.toastText.value)
    }

    @Test
    fun onPostCreateFeed_blocksReentryAndRecoversOnCancel() = runBlocking {
        val callCount = AtomicInteger(0)
        val startedLatch = CountDownLatch(1)

        val fakeApi = Proxy.newProxyInstance(
            ApiService::class.java.classLoader,
            arrayOf(ApiService::class.java)
        ) { _, method, _ ->
            if (method.name == "postCreateFeed") {
                callCount.incrementAndGet()
                deferredCall<CreateFeedResponse> { _, _ ->
                    startedLatch.countDown()
                }
            } else {
                throw UnsupportedOperationException("Unexpected call: ${method.name}")
            }
        } as ApiService

        val cancellableScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        val vm = createViewModel(fakeApi, scope = cancellableScope)
        vm.type = "createFeed"
        vm.replyAndFeedData["message"] = "new post"

        vm.onPostCreateFeed()
        vm.onPostCreateFeed()
        assertTrue(startedLatch.await(2, TimeUnit.SECONDS))
        assertEquals(1, callCount.get())
        assertTrue(vm.isSubmitting.value)

        // Cancelling scope must reset isSubmitting via finally
        cancellableScope.cancel()
        vm.awaitSubmitIdle()
        assertFalse(vm.isSubmitting.value)
    }

    private fun createViewModel(
        api: ApiService,
        scope: CoroutineScope = testScope,
    ): ReplyViewModel {
        val networkRepo = NetworkRepo(api, api, api, api)
        val recentEmojiRepo = RecentEmojiRepo(EmptyStringEntityDao())
        return object : ReplyViewModel(recentEmojiRepo, networkRepo) {
            override val ioDispatcher: CoroutineDispatcher = Dispatchers.Unconfined
            override val vmScope: CoroutineScope = scope
        }
    }

    private fun <T> deferredCall(
        onEnqueue: (Call<T>, Callback<T>) -> Unit
    ): Call<T> = object : Call<T> {
        @Volatile private var canceled = false
        override fun enqueue(callback: Callback<T>) {
            onEnqueue(this, callback)
        }

        override fun execute(): Response<T> = throw UnsupportedOperationException()
        override fun isExecuted(): Boolean = false
        override fun cancel() { canceled = true }
        override fun isCanceled(): Boolean = canceled
        override fun clone(): Call<T> = this
        override fun request(): Request = Request.Builder().url("https://api.coolapk.com/").build()
        override fun timeout(): Timeout = Timeout.NONE
    }

    private class EmptyStringEntityDao : StringEntityDao {
        override suspend fun insert(data: StringEntity) {}
        override suspend fun insertList(list: List<StringEntity>) {}
        override suspend fun loadAllList(): List<StringEntity> = emptyList()
        override fun loadAllListLive(): LiveData<List<StringEntity>> = MutableLiveData(emptyList())
        override fun loadAllListFlow(): Flow<List<StringEntity>> = flowOf(emptyList())
        override suspend fun isExist(data: String): Boolean = false
        override suspend fun isContain(data: String): Boolean = false
        override suspend fun delete(data: String) {}
        override suspend fun delete(data: StringEntity) {}
        override suspend fun deleteAll() {}
        override suspend fun updateHistory(data: String, newId: Long) {}
        override suspend fun updateEmoji(oldData: String, newData: String, newId: Long) {}
    }
}
