package io.github.miyukiru.octonya.util

import android.content.Context
import coil.ImageLoader
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import coil.decode.SvgDecoder
import coil.imageLoader
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

/** 全应用唯一 OkHttp 客户端，图片下载、字体下载与保存相册共用连接池与 DNS 缓存。 */
object AppNetwork {
    val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .build()
    }
}

/**
 * 全应用唯一 ImageLoader：统一 SVG 徽章、GIF / 动画 WebP / APNG 解码器与内存缓存。
 * 之前每个 RemoteImage 都 newBuilder().build()，徽章一多就有十几个独立缓存与线程池。
 */
object AppImageLoader {
    @Volatile private var cached: ImageLoader? = null

    fun get(ctx: Context): ImageLoader = cached ?: synchronized(this) {
        cached ?: ctx.applicationContext.imageLoader.newBuilder()
            .components {
                add(SvgDecoder.Factory())
                if (android.os.Build.VERSION.SDK_INT >= 28) add(ImageDecoderDecoder.Factory())
                else add(GifDecoder.Factory())
            }
            .build().also { cached = it }
    }
}
