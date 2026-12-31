package io.github.miyukiru.octonya.ui

import android.content.Context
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
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.decode.ImageDecoderDecoder
import coil.decode.SvgDecoder
import coil.imageLoader
import coil.request.ImageRequest
import io.github.miyukiru.octonya.data.UiState
import io.github.miyukiru.octonya.ui.components.M3EIconGlyph
import io.github.miyukiru.octonya.ui.shell.ShellButton
import io.github.miyukiru.octonya.ui.shell.ShellIconButton
import io.github.miyukiru.octonya.ui.shell.ShellTopBar
import io.github.miyukiru.octonya.util.downloadWithMirror
import io.github.miyukiru.octonya.util.FontCache
import io.github.miyukiru.octonya.util.AppImageLoader
import io.github.miyukiru.octonya.util.saveImageToGallery
import io.github.miyukiru.octonya.util.mirrorUrl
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
    // 共用全应用唯一 ImageLoader：SVG 徽章与动图解码器、内存缓存都已注册
    val loader = remember(ctx) { AppImageLoader.get(ctx) }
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
                ImageRequest.Builder(ctx).data(url).crossfade(false)
                    .size(1920, 1920).build() },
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

/** 默认字体预览字样本：字母、数字、符号、标点、CJK、字形辨识与编程字形。 */
private const val DEFAULT_FONT_SAMPLE = """ABCDEFGHIJKLMNOPQRSTUVWXYZ
abcdefghijklmnopqrstuvwxyz
The quick brown fox jumps over the lazy dog.
Sphinx of black quartz, judge my vow.
Numbers & Symbols
0123456789
1234567890 · 2026/12/30 · 12:34:56
+ − × ÷ = ≠ ≈ ≡ ≤ ≥ ± ∞ √ ∑ ∏ ∫ ∂ ∆ ∇
Punctuation
，。！？；：、「」『』（）【】《》〈〉〔〕〖〗——……·
. , ! ? ; : ' " ` ~ @ # ${'$'} % ^ & * ( ) _ + - = [ ] { } / \ < >
<divider color="subtle"/>
CJK Language Support
简体中文：中华人民共和国 · 字体设计与视觉传达
繁體中文：龍飛鳳舞，萬象更新。
日本語：あいうえお カキクケコ 日本語フォント
한국어：가나다라마바사 한글 글꼴 미리보기
<divider color="subtle"/>
Glyph Recognition
<title size="lg" weight="normal">Il1 · O0 · S5 · B8 · rn · m · vv · G6 · Z2</title>
<divider color="subtle"/>
**Programming Typography**
`""" + "\uE000DIL10\uE001 [] () \uE000DIL11\uE001`"

/**
 * 字样本轻量标记：
 * <divider/> 分隔线、<title size="lg" weight="normal"> 标题、**粗体**、`等宽行`，
 * 其余按普通行用当前字体渲染；自定义文本同样走这套解析。
 */
@Composable
private fun FontSampleText(text: String, ff: FontFamily) {
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val hairline = fg.copy(alpha = 0.12f)
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        text.lines().forEach { raw ->
            val line = raw.trimEnd()
            when {
                line.trimStart().startsWith("<divider") ->
                    Box(Modifier.fillMaxWidth().padding(vertical = 6.dp).height(1.dp)
                        .background(hairline))
                line.trimStart().startsWith("<title") -> {
                    val content = Regex("""<title[^>]*>(.*?)</title>""")
                        .find(line)?.groupValues?.getOrNull(1)
                        ?: line.replace(Regex("</?title[^>]*>"), "")
                    val lg = line.contains("size=\"lg\"")
                    val normal = line.contains("weight=\"normal\"")
                    Text(content, fontFamily = ff,
                        fontSize = if (lg) 24.sp else 18.sp,
                        fontWeight = if (normal) FontWeight.Normal else FontWeight.W600,
                        color = accent, lineHeight = 32.sp)
                }
                line.startsWith("**") && line.endsWith("**") && line.length > 4 ->
                    Text(line.removeSurrounding("**"), fontFamily = ff,
                        fontSize = 17.sp, fontWeight = FontWeight.W700,
                        color = fg, lineHeight = 26.sp)
                line.startsWith("`") && line.endsWith("`") && line.length > 2 ->
                    Surface(shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surfaceContainer) {
                        Text(line.removeSurrounding("`"), fontFamily = ff,
                            fontSize = 15.sp, color = fg.copy(alpha = 0.85f),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp))
                    }
                else -> Text(line.ifEmpty { " " }, fontFamily = ff,
                    fontSize = 15.sp, color = fg, lineHeight = 24.sp)
            }
        }
    }
}

@Composable
private fun FontAssetPreview(url: String, name: String, state: UiState, back: () -> Unit) {
    val ctx = LocalContext.current
    val native = io.github.miyukiru.octonya.util.isNativeFontPath(name)
    val prefs = remember {
        ctx.getSharedPreferences("font_preview", Context.MODE_PRIVATE) }
    var sample by remember {
        mutableStateOf(prefs.getString("custom_text", null) ?: DEFAULT_FONT_SAMPLE) }
    var editing by remember { mutableStateOf(false) }
    fun updateSample(t: String) {
        sample = t
        prefs.edit().putString("custom_text", t).apply()
    }
    var typeface by remember(url) { mutableStateOf<Typeface?>(null) }
    var failed by remember(url) { mutableStateOf(false) }
    var progress by remember(url) { mutableStateOf("正在加载字体…") }
    var attempt by remember(url) { mutableStateOf(0) }
    // 弱网下 raw.githubusercontent.com 常超时：github.com/raw 与用户镜像作为后备，
    // 字体缓存自身支持 Range 断点续传，不会每次从头下 20MB。
    val candidates = remember(url, state.settings.mirrorId, state.settings.mirrorCustom) {
        val out = mutableListOf<String>()
        val m = mirrorUrl(url, state.settings)
        if (m != url) out += m
        val mm = Regex("raw.githubusercontent.com/([^/]+)/([^/]+)/([^/]+)/(.+)").find(url)
        if (mm != null) out += "https://github.com/${mm.groupValues[1]}/${mm.groupValues[2]}" +
            "/raw/${mm.groupValues[3]}/${mm.groupValues[4]}"
        out
    }
    LaunchedEffect(url, attempt) {
        if (!native) return@LaunchedEffect
        failed = false; progress = "正在加载字体…"
        typeface = FontCache.load(ctx, url, name, candidates) { progress = it }
        failed = typeface == null
    }
    Column(Modifier.fillMaxSize()) {
        ShellTopBar(name, subtitle = state.filePath,
            leadingGlyph = M3EIconGlyph.ARROW_BACK, onLeading = back,
            actions = {
                ShellIconButton(if (editing) M3EIconGlyph.CHECK else M3EIconGlyph.EDIT) {
                    editing = !editing
                }
                Spacer(Modifier.size(6.dp))
                if (failed) ShellIconButton(M3EIconGlyph.REFRESH) { attempt++ }
                Spacer(Modifier.size(6.dp))
                ShellIconButton(M3EIconGlyph.DOWNLOAD) {
                    downloadWithMirror(ctx, state.settings, url)
                }
            })
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (editing) {
                Surface(shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Text("自定义预览文本", style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(6.dp))
                        Text("输入即实时预览并保存在本机；支持 <divider/>、<title size=\"lg\">、**粗体** 与 `代码行` 标记。",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f))
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(value = sample, onValueChange = { updateSample(it) },
                            minLines = 6, maxLines = 14,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ShellButton("恢复默认", { updateSample(DEFAULT_FONT_SAMPLE) },
                                Modifier.weight(1f), glyph = M3EIconGlyph.HISTORY)
                            ShellButton("完成", { editing = false },
                                Modifier.weight(1f), glyph = M3EIconGlyph.CHECK)
                        }
                    }
                }
            }
            Surface(shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text("字体预览", style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(4.dp))
                    Text(if (sample == DEFAULT_FONT_SAMPLE) "默认字样本" else "自定义文本",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f))
                    Spacer(Modifier.height(10.dp))
                    when {
                        !native -> Text(
                            "$name 是 Web 字体（WOFF/WOFF2），Android 原生 Typeface 无法直接渲染；可点右上角下载后用系统字体工具查看。",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f))
                        failed -> Column {
                            Text("字体加载失败，请检查网络或开启下载镜像后点右上角重试。",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error)
                            Spacer(Modifier.height(4.dp))
                            Text(progress, style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        }
                        typeface == null -> Text(progress,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        else -> FontSampleText(sample, FontFamily(typeface!!))
                    }
                }
            }
        }
    }
}
