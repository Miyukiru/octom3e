package io.github.miyukiru.octonya.ui

import android.graphics.Typeface
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.decode.ImageDecoderDecoder
import coil.decode.SvgDecoder
import coil.imageLoader
import coil.request.ImageRequest
import io.github.miyukiru.octonya.data.UiState
import io.github.miyukiru.octonya.ui.components.M3EIconGlyph
import io.github.miyukiru.octonya.ui.shell.ShellIconButton
import io.github.miyukiru.octonya.ui.shell.ShellTopBar
import io.github.miyukiru.octonya.util.downloadWithMirror
import io.github.miyukiru.octonya.util.fetchBytes
import io.github.miyukiru.octonya.util.saveImageToGallery
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

/** 文件树里点开图片 / 字体时的全屏预览，替代把二进制当文本塞进 IDE 编辑器。 */
@Composable
fun AssetPreviewScreen(state: UiState, back: () -> Unit) {
    val url = state.fileDownloadUrl.orEmpty()
    val name = state.filePath.substringAfterLast('/')
    when (state.filePreviewKind) {
        "image" -> ImageAssetPreview(url, name, state, back)
        "font" -> FontAssetPreview(url, name, state, back)
        else -> back()
    }
}

@Composable
private fun ImageAssetPreview(url: String, name: String, state: UiState, back: () -> Unit) {
    val ctx = LocalContext.current
    val loader = remember(ctx) {
        ctx.imageLoader.newBuilder().components {
            add(SvgDecoder.Factory())
            if (android.os.Build.VERSION.SDK_INT >= 28) add(ImageDecoderDecoder.Factory())
            else add(coil.decode.GifDecoder.Factory())
        }.build()
    }
    var scale by remember { mutableStateOf(1f) }
    var ox by remember { mutableStateOf(0f) }
    var oy by remember { mutableStateOf(0f) }
    val scope = rememberCoroutineScope()
    var saved by remember { mutableStateOf<Boolean?>(null) }
    LaunchedEffect(saved) {
        if (saved != null) {
            Toast.makeText(ctx, if (saved == true) "已保存到相册 Pictures/OctoNya"
                else "保存失败，请检查网络或图片格式", Toast.LENGTH_SHORT).show()
            delay(1800); saved = null
        }
    }
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)
        .pointerInput(Unit) {
            detectTransformGestures { _, pan, zoom, _ ->
                scale = (scale * zoom).coerceIn(0.5f, 6f)
                ox += pan.x; oy += pan.y
            }
        }) {
        AsyncImage(
            model = remember(url, ctx) {
                ImageRequest.Builder(ctx).data(url).crossfade(true).build() },
            imageLoader = loader, contentDescription = name,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize().padding(top = 56.dp, bottom = 32.dp)
                .graphicsLayer { scaleX = scale; scaleY = scale; translationX = ox; translationY = oy })
        ShellTopBar(name, subtitle = state.filePath,
            modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                .align(Alignment.TopCenter),
            leadingGlyph = M3EIconGlyph.ARROW_BACK, onLeading = back,
            actions = {
                ShellIconButton(if (saved == true) M3EIconGlyph.CHECK else M3EIconGlyph.DOWNLOAD) {
                    scope.launch { saved = saveImageToGallery(ctx, url) }
                }
                Spacer(Modifier.size(6.dp))
                ShellIconButton(M3EIconGlyph.TUNE) { scale = 1f; ox = 0f; oy = 0f }
            })
        Text(name, style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier.align(Alignment.BottomCenter).padding(8.dp))
    }
}

@Composable
private fun FontAssetPreview(url: String, name: String, state: UiState, back: () -> Unit) {
    val ctx = LocalContext.current
    val native = io.github.miyukiru.octonya.util.isNativeFontPath(name)
    var typeface by remember(url) { mutableStateOf<Typeface?>(null) }
    var failed by remember(url) { mutableStateOf(false) }
    LaunchedEffect(url) {
        if (!native) return@LaunchedEffect
        val bytes = fetchBytes(url)
        if (bytes == null) { failed = true; return@LaunchedEffect }
        runCatching {
            val f = File(ctx.cacheDir, "font_preview_${name.hashCode()}.tmp")
            f.writeBytes(bytes)
            typeface = Typeface.createFromFile(f)
            if (typeface == null) failed = true
        }.onFailure { failed = true }
    }
    Column(Modifier.fillMaxSize()) {
        ShellTopBar(name, subtitle = state.filePath,
            leadingGlyph = M3EIconGlyph.ARROW_BACK, onLeading = back,
            actions = {
                ShellIconButton(M3EIconGlyph.DOWNLOAD) {
                    downloadWithMirror(ctx, state.settings, url)
                }
            })
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text("字体预览", style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(6.dp))
                    when {
                        !native -> Text(
                            "$name 是 Web 字体（WOFF/WOFF2），Android 原生 Typeface 无法直接渲染；可点右上角下载后用系统字体工具查看。",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f))
                        failed -> Text("字体加载失败，请检查网络或文件是否完整。",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error)
                        typeface == null -> Text("正在加载字体…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        else -> {
                            val ff = FontFamily(typeface!!)
                            listOf(28.sp to "糯楷 TingLuWenKai · 字样例",
                                22.sp to "The quick brown fox jumps over the lazy dog",
                                20.sp to "0123456789 · ABCDEF abcdef · 中文标点，。！？",
                                18.sp to "手写楷体覆盖简体与繁體中文、日文假名与韩文音节").forEach { (size, text) ->
                                Text(text, fontFamily = ff, fontSize = size,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = size * 1.6f)
                                Spacer(Modifier.height(10.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
