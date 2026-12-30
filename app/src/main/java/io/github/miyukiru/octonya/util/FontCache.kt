package io.github.miyukiru.octonya.util

import android.content.Context
import android.graphics.Typeface
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * 字体预览缓存：按 URL 命中磁盘文件，Typeface 放 LRU，解析在 IO 线程。
 * 解决 26MB CJK 字体每次进预览重下、createFromFile 卡主线程的问题。
 */
object FontCache {
    private val memory = LruCache<String, Typeface>(4)

    suspend fun load(ctx: Context, url: String, name: String): Typeface? =
        withContext(Dispatchers.IO) {
            memory.get(url)?.let { return@withContext it }
            val file = File(ctx.cacheDir,
                "font_${url.hashCode()}_${name.substringAfterLast('.', "tmp")}")
            if (!file.exists() || file.length() == 0L) {
                val bytes = fetchBytes(url) ?: return@withContext null
                runCatching { file.writeBytes(bytes) }.onFailure { return@withContext null }
            }
            val tf = runCatching { Typeface.createFromFile(file) }.getOrNull()
                ?: return@withContext null
            memory.put(url, tf)
            tf
        }
}
