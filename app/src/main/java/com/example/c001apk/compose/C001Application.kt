package com.example.c001apk.compose

import android.app.Application
import android.os.Build
import coil.Coil
import coil.ImageLoader
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import com.example.c001apk.compose.util.dp
import dagger.hilt.android.HiltAndroidApp
import me.zhanghai.android.appiconloader.coil.AppIconFetcher
import me.zhanghai.android.appiconloader.coil.AppIconKeyer

/**
 * Created by bggRGjQaUbCoE on 2024/5/29
 */
lateinit var c001Application: C001Application

@HiltAndroidApp
class C001Application : Application() {

    override fun onCreate() {
        super.onCreate()

        c001Application = this

        Coil.setImageLoader(
            ImageLoader.Builder(this)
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
        )

    }

}