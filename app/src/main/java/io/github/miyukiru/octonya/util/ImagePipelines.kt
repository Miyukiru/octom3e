package io.github.miyukiru.octonya.util

import android.content.Context
import coil.ImageLoader
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import coil.decode.SvgDecoder
import coil.imageLoader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

/**
 * 应用级统一图片管线：一个 ImageLoader、一个 OkHttp 客户端。
 * 之前每个 README 图片各自 newBuilder().build()，缓存/连接池/线程池互不共享，
 * 字体 fetchBytes 也每次新建 OkHttpClient，是加载慢的主因。
 */
object ImagePipelines {
    @Volatile private var cached: ImageLoader? = null
    private val http by lazy { OkHttpClient.Builder().build() }

    fun loader(ctx: Context): ImageLoader = cached ?: synchronized(this) {
        cached ?: ctx.applicationContext.imageLoader.newBuilder().components {
            add(SvgDecoder.Factory())
            if (android.os.Build.VERSION.SDK_INT >= 28) add(ImageDecoderDecoder.Factory())
            else add(GifDecoder.Factory())
        }.build().also { cached = it }
    }

    /** 下载字节：README 保存相册、字体预览、缓存共用同一连接池。 */
    suspend fun fetchBytes(url: String): ByteArray? = withContext(Dispatchers.IO) {
        runCatching {
            val req = Request.Builder().url(url).header("User-Agent", "OctoNya/1.0").build()
            http.newCall(req).execute().use { r ->
                if (!r.isSuccessful) null else r.body?.bytes()
            }
        }.getOrNull()
    }

    /** 抓取文本（贡献图 HTML 片段等），复用同一连接池；GitHub 网页需浏览器 UA。 */
    suspend fun fetchText(url: String, browser: Boolean = false): String? = withContext(Dispatchers.IO) {
        runCatching {
            val req = Request.Builder().url(url)
                .header("User-Agent", if (browser)
                    "Mozilla/5.0 (Linux; Android 10; Mobile) AppleWebKit/537.36 Chrome/120 Safari/537.36"
                    else "OctoNya/1.0")
                .apply { if (browser) header("Accept", "text/html,application/xhtml+xml") }
                .build()
            http.newCall(req).execute().use { r ->
                if (!r.isSuccessful) null else r.body?.string()
            }
        }.getOrNull()
    }

    /** 图片地址统一归一化后按用户镜像配置加速（默认 direct 保持直连）。 */
    fun imageUrl(raw: String, imageBase: String, settings: io.github.miyukiru.octonya.data.AppSettings): String =
        mirrorUrl(resolveReadmeImageUrl(raw, imageBase), settings)
}
