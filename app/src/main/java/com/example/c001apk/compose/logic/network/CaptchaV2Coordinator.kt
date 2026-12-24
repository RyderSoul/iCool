package com.example.c001apk.compose.logic.network

import android.app.Activity
import android.app.Application
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import com.example.c001apk.compose.ui.captcha.CaptchaV2Activity
import java.lang.ref.WeakReference
import java.util.UUID
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicReference

/**
 * Coordinates interactive, user-driven NetEase Yidun V2 captcha verification across OkHttp
 * background threads and the foreground Activity.
 *
 * Proofs are passed strictly in-memory via [CompletableFuture] keyed by a random request UUID;
 * they never enter Intents, URLs, logs, or saved instance state.
 */
object CaptchaV2Coordinator : Application.ActivityLifecycleCallbacks {

    const val EXTRA_REQUEST_ID = "icool_captcha_request_id"

    class Pending(val challenge: CaptchaV2Challenge) {
        val id: String = UUID.randomUUID().toString()
        val result: CompletableFuture<String?> = CompletableFuture()
    }

    private var resumedActivity = WeakReference<Activity>(null)
    private val currentPending = AtomicReference<Pending?>()
    val epoch = AtomicLong(0L)
    private val mainHandler by lazy { Handler(Looper.getMainLooper()) }

    fun pending(id: String?): Pending? = currentPending.get()?.takeIf { it.id == id }

    fun complete(id: String, proof: String?) {
        currentPending.get()?.takeIf { it.id == id }?.result?.complete(proof)
    }

    fun request(
        challenge: CaptchaV2Challenge,
        isStillValid: () -> Boolean,
    ): String? {
        val pending = Pending(challenge)
        if (!currentPending.compareAndSet(null, pending)) return null
        epoch.incrementAndGet()
        mainHandler.post {
            val host = resumedActivity.get()
            if (host == null || host.isFinishing || host.isDestroyed || !isStillValid()) {
                pending.result.complete(null)
            } else {
                runCatching {
                    val intent = Intent(host, CaptchaV2Activity::class.java)
                        .putExtra(EXTRA_REQUEST_ID, pending.id)
                    host.startActivity(intent)
                }.onFailure {
                    pending.result.complete(null)
                }
            }
        }
        return try {
            val deadline = System.nanoTime() + TimeUnit.MINUTES.toNanos(5)
            while (isStillValid() && System.nanoTime() < deadline) {
                try {
                    return pending.result.get(250, TimeUnit.MILLISECONDS)
                } catch (_: TimeoutException) {
                    // Continue polling until user finishes, cancels, or request is cancelled
                } catch (_: InterruptedException) {
                    Thread.currentThread().interrupt()
                    return null
                }
            }
            null
        } finally {
            pending.result.complete(null)
            currentPending.compareAndSet(pending, null)
        }
    }

    override fun onActivityResumed(activity: Activity) {
        if (activity !is CaptchaV2Activity) {
            resumedActivity = WeakReference(activity)
        }
    }

    override fun onActivityPaused(activity: Activity) {
        if (resumedActivity.get() === activity) {
            resumedActivity.clear()
        }
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit
    override fun onActivityStarted(activity: Activity) = Unit
    override fun onActivityStopped(activity: Activity) = Unit
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
    override fun onActivityDestroyed(activity: Activity) = Unit
}
