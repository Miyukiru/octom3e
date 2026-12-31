package io.github.miyukiru.octonya.util

import android.content.Context
import android.graphics.Typeface
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

/**
 * 字体预览缓存：按 URL 命中磁盘文件，Typeface 放 LRU，解析在 IO 线程。
 *
 * 19MB 级 CJK 字体在弱网下经常 25s 读超时，这里改成 60s 超时 + Range 断点续传，
 * 并支持多候选地址（raw / github.com/raw / 用户镜像）；进度回调给 UI 显示下载状态。
 */
object FontCache {
    private val memory = LruCache<String, Typeface>(4)
    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build()
    }

    suspend fun load(
        ctx: Context, url: String, name: String,
        candidates: List<String> = emptyList(),
        onProgress: (String) -> Unit = {}
    ): Typeface? = withContext(Dispatchers.IO) {
        memory.get(url)?.let { return@withContext it }
        val ext = name.substringAfterLast('.', "tmp")
        val file = File(ctx.cacheDir, "font_${url.hashCode()}_$ext")
        // 已缓存且能被 Typeface 打开，直接复用
        if (file.exists() && file.length() > 0) {
            val cached = runCatching { Typeface.createFromFile(file) }.getOrNull()
            if (cached != null) { memory.put(url, cached); return@withContext cached }
            file.delete()
        }
        var done = false
        for (u in (listOf(url) + candidates).distinct()) {
            if (downloadResume(u, file, onProgress)) { done = true; break }
        }
        if (!done || !file.exists() || file.length() == 0L) return@withContext null
        val tf = runCatching { Typeface.createFromFile(file) }.getOrNull()
            ?: return@withContext null
        memory.put(url, tf)
        tf
    }

    /** 单次下载（最多 3 段续传）；返回是否拿完整文件。 */
    private fun downloadResume(url: String, file: File, onProgress: (String) -> Unit): Boolean {
        repeat(3) {
            val existing = if (file.exists()) file.length() else 0L
            val req = Request.Builder().url(url)
                .header("User-Agent", "OctoNya/1.0")
                .apply { if (existing > 0) header("Range", "bytes=$existing-") }
                .build()
            runCatching {
                client.newCall(req).execute().use { res ->
                    if (!res.isSuccessful) return false   // 换下一个候选地址
                    val body = res.body ?: return false
                    val append = res.code == 206 && existing > 0
                    val total = body.contentLength().takeIf { it > 0 }
                        ?.plus(if (append) existing else 0L)
                    var read = 0L
                    FileOutputStream(file, append).use { out ->
                        val inp = body.byteStream()
                        val buf = ByteArray(64 * 1024)
                        while (true) {
                            val n = inp.read(buf)
                            if (n < 0) break
                            out.write(buf, 0, n)
                            read += n
                            if (total != null && total > 0) {
                                val pct = ((existing + read) * 100L / total).coerceIn(0L, 100L)
                                val mb = "%.1f".format((existing + read) / 1048576f)
                                onProgress("正在下载字体 $mb MB · $pct%")
                            }
                        }
                    }
                    if (total != null && file.length() < total) return@runCatching // 继续下一段
                    return true
                }
            }.onFailure { return false }
            // 服务端不支持 Range 时，删掉半成品再试下一个候选，避免拼坏文件
            if (existing == 0L) file.delete()
        }
        return false
    }
}
