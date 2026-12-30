package io.github.miyukiru.octonya.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.net.URLEncoder

/**
 * README 图片地址统一归一化。
 * 覆盖：绝对 URL、data: URI、github.com/.../blob|raw/... 链接、?raw=true、
 * 以 / 开头的仓库内绝对路径、./assets/xxx.png 相对路径（相对 README 所在目录）。
 */
fun resolveReadmeImageUrl(url: String, base: String): String {
    val u = url.trim().removePrefix("<").removeSuffix(">")
        .substringBefore(" \"").substringBefore(" '")
    if (u.startsWith("http://") || u.startsWith("https://") || u.startsWith("data:")) {
        // github.com/owner/repo/blob/branch/path?raw=true 这类网页链接要换成 raw
        val blob = Regex("""^https?://github\.com/([^/]+)/([^/]+)/(?:blob|raw)/([^?#]+).*$""").find(u)
        if (blob != null) {
            val (o, r, rest) = blob.destructured
            return "https://raw.githubusercontent.com/$o/$r/$rest"
        }
        return u.removeSuffix("?raw=true").removeSuffix("&raw=true")
    }
    if (base.isBlank()) return u
    val root = base.trimEnd('/')
    if (u.startsWith("/")) {
        // /owner/repo/... 或 /assets/...：先尝试当作仓库内绝对路径
        val m = Regex("""^/([^/]+)/([^/]+)/(.*)$""").find(u)
        if (m != null && m.groupValues[3].isNotBlank() &&
            (m.groupValues[3].startsWith("assets/") || m.groupValues[3].startsWith("raw/"))) {
            val (o, r, rest) = m.destructured
            return "https://raw.githubusercontent.com/$o/$r/${rest.removePrefix("raw/")}"
        }
        return root + u
    }
    return root + "/" + u.removePrefix("./").trimStart('/')
}

/** 图片扩展名（含常见 README 动图与新型格式），用于文件树分流。 */
private val IMAGE_EXT = setOf(
    "png", "jpg", "jpeg", "webp", "gif", "bmp", "svg", "avif", "apng", "ico", "heic")

/** 字体扩展名；ttf/otf 可原生渲染，woff/woff2 属 Web 字体。 */
private val FONT_EXT = setOf("ttf", "otf", "ttc", "woff", "woff2")

fun isImagePath(path: String): Boolean = path.substringAfterLast('.', "").lowercase() in IMAGE_EXT
fun isFontPath(path: String): Boolean = path.substringAfterLast('.', "").lowercase() in FONT_EXT
fun isNativeFontPath(path: String): Boolean =
    path.substringAfterLast('.', "").lowercase() in setOf("ttf", "otf", "ttc")

/** 下载图片字节；README 图片与 assets 预览共用。 */
suspend fun fetchBytes(url: String): ByteArray? = withContext(Dispatchers.IO) {
    runCatching {
        val client = OkHttpClient()
        val req = Request.Builder().url(url)
            .header("User-Agent", "OctoNya/1.0").build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) null else resp.body?.bytes()
        }
    }.getOrNull()
}

/**
 * 把远端图片存入系统相册 Pictures/OctoNya。
 * API 29+ 走 MediaStore 分区存储（无需权限），旧版写公共目录并触发媒体扫描。
 */
suspend fun saveImageToGallery(ctx: Context, url: String): Boolean = withContext(Dispatchers.IO) {
    val bytes = fetchBytes(url) ?: return@withContext false
    val name = runCatching {
        val clean = url.substringBefore('?').substringAfterLast('/')
        URLEncoder.encode(clean.ifBlank { "octonya_image" }, "UTF-8")
            .replace("+", "_").take(60)
    }.getOrDefault("octonya_image")
    val ext = when {
        url.substringBefore('?').endsWith(".gif", true) -> "gif"
        url.substringBefore('?').endsWith(".webp", true) -> "webp"
        url.substringBefore('?').endsWith(".svg", true) -> "png" // SVG 转 PNG 落盘
        else -> "png"
    }
    val mime = if (ext == "webp") "image/webp" else if (ext == "gif") "image/gif" else "image/png"
    // SVG / AVIF 等 Coil 能显示但 BitmapFactory 不能解的格式，先解码成 Bitmap 再转 PNG
    val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    // SVG 徽章等非位图格式 Android 原生解不开，宁可提示失败也不往相册写坏文件
    if (bmp == null && url.contains(".svg", true)) return@withContext false
    val outBytes = if (bmp != null && url.contains(".svg", true)) {
        java.io.ByteArrayOutputStream().use {
            bmp.compress(Bitmap.CompressFormat.PNG, 100, it); it.toByteArray() }
    } else null

    runCatching {
        if (Build.VERSION.SDK_INT >= 29) {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, "$name.$ext")
                put(MediaStore.Images.Media.MIME_TYPE, mime)
                put(MediaStore.Images.Media.RELATIVE_PATH,
                    Environment.DIRECTORY_PICTURES + "/OctoNya")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
            val uri = ctx.contentResolver.insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return@runCatching false
            ctx.contentResolver.openOutputStream(uri)?.use { os ->
                os.write(outBytes ?: bytes)
            }
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            ctx.contentResolver.update(uri, values, null, null)
            true
        } else {
            @Suppress("DEPRECATION")
            val dir = File(Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_PICTURES), "OctoNya")
            if (!dir.exists()) dir.mkdirs()
            val f = File(dir, "$name.$ext")
            f.writeBytes(outBytes ?: bytes)
            android.media.MediaScannerConnection.scanFile(ctx, arrayOf(f.absolutePath),
                arrayOf(mime), null)
            true
        }
    }.getOrDefault(false)
}
