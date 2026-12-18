package com.example.c001apk.compose.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.atomic.AtomicInteger

class OssUploadUtilTest {

    @Test
    fun outOfOrderSuccesses_notifyAllSuccessExactlyOnceAfterLastCompletes() {
        val successCallbacks = mutableListOf<() -> Unit>()
        val allSuccessIndices = mutableListOf<Int>()
        val failureCount = AtomicInteger(0)

        OssUploadUtil.dispatchBatchUploads(
            totalCount = 3,
            onAllSuccess = { allSuccessIndices.add(it) },
            onFailureOnce = { failureCount.incrementAndGet() },
        ) { _, onTaskSuccess, _ ->
            successCallbacks.add(onTaskSuccess)
            null
        }

        // Complete index 2 first (previously triggered premature publish!)
        successCallbacks[2].invoke()
        assertTrue(allSuccessIndices.isEmpty())

        successCallbacks[0].invoke()
        assertTrue(allSuccessIndices.isEmpty())

        successCallbacks[1].invoke()
        assertEquals(listOf(2), allSuccessIndices)
        assertEquals(0, failureCount.get())
    }

    @Test
    fun syncDispatchExceptionAfterPartialStart_cancelsStartedAndFailsExactlyOnce() {
        val startedSuccessCallbacks = mutableListOf<() -> Unit>()
        val startedFailureCallbacks = mutableListOf<() -> Unit>()
        val cancelledCount = AtomicInteger(0)
        val successCount = AtomicInteger(0)
        val failureCount = AtomicInteger(0)
        var capturedError: Throwable? = null

        OssUploadUtil.dispatchBatchUploads(
            totalCount = 3,
            onAllSuccess = { successCount.incrementAndGet() },
            onFailureOnce = { failureCount.incrementAndGet() },
            onDispatchError = { capturedError = it },
        ) { index, onTaskSuccess, onTaskFailure ->
            if (index == 1) {
                throw IllegalStateException("Simulated sync OSS dispatch error")
            }
            startedSuccessCallbacks.add(onTaskSuccess)
            startedFailureCallbacks.add(onTaskFailure)
            val cancelHandle: () -> Unit = { cancelledCount.incrementAndGet() }
            cancelHandle
        }

        // Task 0 was started then cancelled; failure notified exactly once
        assertEquals(1, cancelledCount.get())
        assertEquals(1, failureCount.get())
        assertEquals(0, successCount.get())
        assertTrue(capturedError is IllegalStateException)

        // Late callbacks from task 0 must neither double-fail nor trigger success
        startedFailureCallbacks[0].invoke()
        startedSuccessCallbacks[0].invoke()
        assertEquals(1, failureCount.get())
        assertEquals(0, successCount.get())
    }

    @Test
    fun multipleAsyncFailures_notifyFailureOnceAndSuppressSuccess() {
        val successes = mutableListOf<() -> Unit>()
        val failures = mutableListOf<() -> Unit>()
        val successCount = AtomicInteger(0)
        val failureCount = AtomicInteger(0)

        OssUploadUtil.dispatchBatchUploads(
            totalCount = 3,
            onAllSuccess = { successCount.incrementAndGet() },
            onFailureOnce = { failureCount.incrementAndGet() },
        ) { _, onTaskSuccess, onTaskFailure ->
            successes.add(onTaskSuccess)
            failures.add(onTaskFailure)
            null
        }

        failures[0].invoke()
        failures[1].invoke()
        successes[2].invoke()

        assertEquals(1, failureCount.get())
        assertEquals(0, successCount.get())
    }

    @Test
    fun zeroTasks_notifiesFailureOnce() {
        val successCount = AtomicInteger(0)
        val failureCount = AtomicInteger(0)

        OssUploadUtil.dispatchBatchUploads(
            totalCount = 0,
            onAllSuccess = { successCount.incrementAndGet() },
            onFailureOnce = { failureCount.incrementAndGet() },
        ) { _, _, _ -> null }

        assertEquals(1, failureCount.get())
        assertEquals(0, successCount.get())
    }
}
