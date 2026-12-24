package com.example.c001apk.compose

import android.app.Application
import android.os.Build
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import com.example.c001apk.compose.di.BaseHttpClient
import com.example.c001apk.compose.logic.network.CaptchaV2Coordinator
import com.example.c001apk.compose.util.SessionCookieStore
import com.example.c001apk.compose.util.dp
import dagger.hilt.android.HiltAndroidApp
import me.zhanghai.android.appiconloader.coil.AppIconFetcher
import me.zhanghai.android.appiconloader.coil.AppIconKeyer
import okhttp3.OkHttpClient
import javax.inject.Inject

/**
 * Created by bggRGjQaUbCoE on 2024/5/29
 */
lateinit var c001Application: C001Application

@HiltAndroidApp
class C001Application : Application(), ImageLoaderFactory {

    @Inject
    @BaseHttpClient
    lateinit var baseHttpClient: OkHttpClient

    override fun onCreate() {
        super.onCreate()
        c001Application = this
        SessionCookieStore.init(this)
        registerActivityLifecycleCallbacks(CaptchaV2Coordinator)
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .okHttpClient { baseHttpClient }
            .crossfade(true)
            .components {
                add(AppIconKeyer())
                add(AppIconFetcher.Factory(48.dp, false, this@C001Application))
                if (Build.VERSION.SDK_INT >= 28) {
                    add(ImageDecoderDecoder.Factory())
                } else {
                    add(GifDecoder.Factory())
                }
            }
            .build()
    }
}
