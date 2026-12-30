@file:OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)

package io.github.miyukiru.octonya.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.mikepenz.markdown.m3.Markdown
import com.mikepenz.markdown.m3.markdownColor
import com.mikepenz.markdown.m3.markdownTypography
import io.github.miyukiru.octonya.theme.LocalSyntaxPalette
import io.github.miyukiru.octonya.theme.SyntaxPalette
import io.github.miyukiru.octonya.theme.full
import io.github.miyukiru.octonya.ui.components.M3EIcon
import io.github.miyukiru.octonya.ui.components.M3EIconGlyph
import io.github.miyukiru.octonya.ui.components.M3EIconSize
import io.github.miyukiru.octonya.ui.render.ImageMirror
import io.github.miyukiru.octonya.ui.render.LocalImageMirror
import io.github.miyukiru.octonya.ui.render.LocalMarkdownEngine
import io.github.miyukiru.octonya.ui.render.MarkdownEngine
import io.github.miyukiru.octonya.ui.shell.ShellButton
import io.github.miyukiru.octonya.ui.shell.ShellGroup
import io.github.miyukiru.octonya.util.AppImageLoader
import io.github.miyukiru.octonya.util.CodeFont
import io.github.miyukiru.octonya.util.MdBlock
import io.github.miyukiru.octonya.util.highlightCode
import io.github.miyukiru.octonya.util.inlineSpan
import io.github.miyukiru.octonya.util.parseMarkdown
import io.github.miyukiru.octonya.util.parseMarkdownCommonMark
import io.github.miyukiru.octonya.util.saveImageToGallery
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * README / Release 说明统一分发入口。
 * COMMONMARK = CommonMark AST 解析 + Compose 原生渲染（默认主引擎）；
 * LEGACY = 原自研行扫描解析 + 同一套原生渲染；MDR = 第二套可切换 Compose 引擎。
 * 三套都读同一套主题令牌，代码预览 / diff / 字体预览不参与切换。
 */
@Composable
fun MarkdownView(src: String, modifier: Modifier = Modifier, imageBase: String = "") {
    when (LocalMarkdownEngine.current) {
        MarkdownEngine.MDR -> MdrMarkdownView(src, modifier)
        else -> NativeMarkdownView(src, modifier, imageBase)
    }
}

/** 方案 C：mikepenz 的纯 Compose 渲染器，颜色与排版映射到当前 M3E 主题。 */
@Composable
private fun MdrMarkdownView(src: String, modifier: Modifier) {
    androidx.compose.foundation.text.selection.SelectionContainer {
        Markdown(
            content = src,
            colors = markdownColor(
                text = MaterialTheme.colorScheme.onSurface,
                codeText = MaterialTheme.colorScheme.onSurface,
                linkText = MaterialTheme.colorScheme.primary,
                codeBackground = MaterialTheme.colorScheme.surfaceContainer,
                dividerColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
            typography = markdownTypography(
                h1 = MaterialTheme.typography.headlineMedium.copy(
                    color = MaterialTheme.colorScheme.primary),
                h2 = MaterialTheme.typography.titleLarge.copy(
                    color = MaterialTheme.colorScheme.primary),
                h3 = MaterialTheme.typography.titleMedium.copy(
                    color = MaterialTheme.colorScheme.primary),
                text = MaterialTheme.typography.bodyMedium,
                paragraph = MaterialTheme.typography.bodyMedium,
                code = MaterialTheme.typography.bodySmall.copy(fontFamily = CodeFont)),
            modifier = modifier.fillMaxWidth())
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NativeMarkdownView(src: String, modifier: Modifier, imageBase: String) {
    val engine = LocalMarkdownEngine.current
    val mirror = LocalImageMirror.current
    val blocks = remember(src, engine) {
        if (engine == MarkdownEngine.LEGACY) parseMarkdown(src) else parseMarkdownCommonMark(src)
    }
    val palette = LocalSyntaxPalette.current
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val codeBg = MaterialTheme.colorScheme.surfaceContainer
    var viewer by remember { mutableStateOf<String?>(null) }

    val headings = remember(blocks) { blocks.filterIsInstance<MdBlock.Heading>() }
    val requesters = remember(blocks) { headings.map { BringIntoViewRequester() } }
    val scope = rememberCoroutineScope()

    // 长按/拖选即可复制 README 正文文字
    androidx.compose.foundation.text.selection.SelectionContainer {
        Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (headings.size > 1) {
                TocBlock(headings) { i -> scope.launch { requesters[i].bringIntoView() } }
            }
            MarkdownBlocks(blocks, imageBase, mirror, fg, accent, codeBg, palette,
                requesters) { viewer = it }
        }
    }
    viewer?.let { FullImageViewer(it) { viewer = null } }
}

/** README 目录：一个分组框内可点行，点标题滚到正文对应位置。 */
@Composable
private fun TocBlock(headings: List<MdBlock.Heading>, onJump: (Int) -> Unit) {
    ShellGroup {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                M3EIcon(M3EIconGlyph.BOOKMARKS, size = M3EIconSize.INLINE,
                    tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text("目录", style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.height(6.dp))
            headings.forEachIndexed { i, h ->
                Text("${"  ".repeat((h.level - 1).coerceIn(0, 3))}· ${h.text}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                    maxLines = 1,
                    modifier = Modifier.fillMaxWidth()
                        .clickable { onJump(i) }
                        .padding(vertical = 5.dp))
            }
        }
    }
}

/** 块渲染抽成独立可递归 Composable，供 <details> 折叠块内部复用。 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MarkdownBlocks(
    blocks: List<MdBlock>, imageBase: String, mirror: ImageMirror,
    fg: Color, accent: Color, codeBg: Color,
    palette: SyntaxPalette,
    requesters: List<BringIntoViewRequester> = emptyList(),
    onImage: (String) -> Unit
) {
    val inline: @Composable (String) -> Unit = { text ->
        Text(buildAnnotatedString { inlineSpan(text, fg, accent, codeBg) },
            style = MaterialTheme.typography.bodyMedium, color = fg)
    }
    var headingIndex = 0
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        blocks.forEach { block ->
            when (block) {
                is MdBlock.Heading -> {
                    val style = when (block.level) {
                        1 -> MaterialTheme.typography.headlineMedium
                        2 -> MaterialTheme.typography.titleLarge
                        3 -> MaterialTheme.typography.titleMedium
                        else -> MaterialTheme.typography.titleSmall
                    }
                    Text(block.text, style = style, color = accent,
                        modifier = if (headingIndex < requesters.size)
                            Modifier.bringIntoViewRequester(requesters[headingIndex]) else Modifier)
                    headingIndex++
                }
                is MdBlock.Paragraph -> inline(block.text)
                is MdBlock.Code -> CodeBlock(block.text, block.language, palette, accent)
                is MdBlock.ListItem -> Row(verticalAlignment = Alignment.Top) {
                    Text(if (block.ordered) "${block.index}." else "•",
                        style = MaterialTheme.typography.bodyMedium, color = accent,
                        modifier = Modifier.padding(end = 8.dp))
                    Box(Modifier.weight(1f)) { inline(block.text) }
                }
                is MdBlock.Quote -> Row {
                    Box(Modifier.size(width = 3.dp, height = 40.dp)
                        .background(accent.copy(alpha = 0.6f), MaterialTheme.shapes.full))
                    Spacer(Modifier.size(10.dp))
                    Text(buildAnnotatedString { inlineSpan(block.text, fg, accent, codeBg) },
                        style = MaterialTheme.typography.bodyMedium,
                        color = fg.copy(alpha = 0.75f))
                }
                is MdBlock.Rule -> Box(Modifier.fillMaxWidth().height(1.dp)
                    .background(fg.copy(alpha = 0.15f)))
                is MdBlock.Image -> RemoteImage(imageUrl(block.url, imageBase, mirror), block.alt,
                    badge = block.badge,
                    onClick = { onImage(imageUrl(block.url, imageBase, mirror)) })
                is MdBlock.BadgeRow -> BadgeRow(block, imageBase, mirror) { u -> onImage(u) }
                is MdBlock.Table -> MdTable(block)
                is MdBlock.Details -> DetailsBlock(block.summary, block.body,
                    imageBase, mirror, fg, accent, codeBg, palette, onImage)
            }
        }
    }
}

/** <details> 折叠块：矢量展开/收起图标 + 内部 Markdown 递归渲染。 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DetailsBlock(
    summary: String, body: List<MdBlock>, imageBase: String, mirror: ImageMirror,
    fg: Color, accent: Color, codeBg: Color,
    palette: SyntaxPalette,
    onImage: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Surface(shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.5f),
        modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Row(Modifier.fillMaxWidth().clickable { expanded = !expanded },
                verticalAlignment = Alignment.CenterVertically) {
                M3EIcon(if (expanded) M3EIconGlyph.EXPAND_LESS else M3EIconGlyph.EXPAND_MORE,
                    size = M3EIconSize.LABEL, tint = accent)
                Spacer(Modifier.width(8.dp))
                Text(summary, style = MaterialTheme.typography.labelLarge,
                    color = accent, modifier = Modifier.weight(1f))
            }
            if (expanded) {
                Spacer(Modifier.height(10.dp))
                MarkdownBlocks(body, imageBase, mirror, fg, accent, codeBg, palette,
                    emptyList(), onImage)
            }
        }
    }
}

/** 点击图片后的全屏查看：双指缩放 + 拖动，矢量关闭与保存按钮。 */
@Composable
private fun FullImageViewer(url: String, onClose: () -> Unit) {
    var scale by remember { mutableStateOf(1f) }
    var ox by remember { mutableStateOf(0f) }
    var oy by remember { mutableStateOf(0f) }
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var saved by remember { mutableStateOf<Boolean?>(null) }
    LaunchedEffect(saved) {
        if (saved != null) {
            android.widget.Toast.makeText(ctx,
                if (saved == true) "已保存到相册 Pictures/OctoNya"
                else "保存失败，请检查网络或图片格式",
                android.widget.Toast.LENGTH_SHORT).show()
            delay(1800); saved = null
        }
    }
    Dialog(onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.94f))
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    scale = (scale * zoom).coerceIn(0.5f, 6f)
                    ox += pan.x; oy += pan.y
                }
            }) {
            AsyncImage(model = remember(url, ctx) {
                ImageRequest.Builder(ctx).data(url).crossfade(false).size(1920, 1920).build() },
                imageLoader = AppImageLoader.get(ctx),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
                    .graphicsLayer { scaleX = scale; scaleY = scale; translationX = ox; translationY = oy })
            io.github.miyukiru.octonya.ui.shell.ShellIconButton(
                M3EIconGlyph.CLOSE, onClick = onClose,
                modifier = Modifier.padding(16.dp).align(Alignment.TopStart))
            io.github.miyukiru.octonya.ui.shell.ShellIconButton(
                if (saved == true) M3EIconGlyph.CHECK else M3EIconGlyph.DOWNLOAD,
                onClick = { scope.launch { saved = saveImageToGallery(ctx, url) } },
                modifier = Modifier.padding(16.dp).align(Alignment.TopEnd))
        }
    }
}

/** README 里的相对图片路径按仓库 raw 根补全，再按镜像设置加速（第三方徽章直连）。 */
private fun imageUrl(url: String, base: String, m: ImageMirror): String {
    val u = resolveImageUrl(url, base)
    if (!u.startsWith("https://raw.githubusercontent.com/") &&
        !u.startsWith("https://github.com/")) return u
    return when (m.id) {
        "ghproxy_net" -> "https://ghproxy.net/$u"
        "ghproxy_com" -> "https://ghproxy.com/$u"
        "custom" -> if (m.custom.isBlank()) u else m.custom.trimEnd('/') + "/" + u
        else -> u
    }
}

/** README 图片地址归一化：blob/raw 网页链接、?raw=true、仓库内绝对与相对路径。 */
private fun resolveImageUrl(url: String, base: String): String {
    val u = url.trim().removePrefix("<").removeSuffix(">")
        .substringBefore(" \"").substringBefore(" '")
    if (u.startsWith("http://") || u.startsWith("https://") || u.startsWith("data:")) {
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
        val mm = Regex("""^/([^/]+)/([^/]+)/(.*)$""").find(u)
        if (mm != null && mm.groupValues[3].isNotBlank() &&
            (mm.groupValues[3].startsWith("assets/") || mm.groupValues[3].startsWith("raw/"))) {
            val (o, r, rest) = mm.destructured
            return "https://raw.githubusercontent.com/$o/$r/${rest.removePrefix("raw/")}"
        }
        return root + u
    }
    return root + "/" + u.removePrefix("./").trimStart('/')
}

/** 徽章/远程图片：单例 loader + 降采样，不再逐图新建 loader 与 crossfade。 */
@Composable
private fun RemoteImage(url: String, alt: String, modifier: Modifier = Modifier,
                        badge: Boolean = false, onClick: (() -> Unit)? = null) {
    val ctx = LocalContext.current
    val loader = remember(ctx) { AppImageLoader.get(ctx) }
    AsyncImage(
        model = remember(url) {
            ImageRequest.Builder(ctx).data(url).crossfade(false)
                .size(if (badge) 400 else 1080, if (badge) 100 else 1920).build() },
        imageLoader = loader,
        contentDescription = alt,
        contentScale = if (badge) ContentScale.FillHeight else ContentScale.FillWidth,
        modifier = modifier.then(if (badge)
            Modifier.height(20.dp).wrapContentWidth()
        else Modifier.fillMaxWidth().wrapContentHeight()
            .heightIn(min = 64.dp, max = 400.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier))
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BadgeRow(block: MdBlock.BadgeRow, imageBase: String, mirror: ImageMirror,
                     onOpen: (String) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)) {
        block.items.forEach { (alt, url) ->
            val u = imageUrl(url, imageBase, mirror)
            RemoteImage(u, alt, badge = true, onClick = { onOpen(u) })
        }
    }
}

/**
 * 自适应表格：先按每列最长单元格测量出「期望宽度」，再按可用宽度等比放大铺满屏幕；
 * 超出时才横向滚动。不再用固定列宽，也不会在横向滚动里用 weight 导致列宽坍塌。
 */
@Composable
private fun MdTable(block: MdBlock.Table) {
    val line = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
    val headBg = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
    val cols = block.header.size.coerceAtLeast(1)
    val textStyle = MaterialTheme.typography.bodySmall
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current

    val desired: List<Dp> = remember(block, textStyle, density) {
        (0 until cols).map { i ->
            val texts = listOf(block.header.getOrNull(i).orEmpty()) +
                block.rows.map { it.getOrNull(i).orEmpty() }
            val maxPx = texts.maxOf { t ->
                runCatching { measurer.measure(t, textStyle, maxLines = 1).size.width }
                    .getOrDefault(0)
            }
            (with(density) { maxPx.toDp() } + 22.dp).coerceIn(72.dp, 260.dp)
        }
    }

    fun alignOf(i: Int): TextAlign = when (block.align.getOrNull(i)) {
        1 -> TextAlign.Center
        2 -> TextAlign.End
        else -> TextAlign.Start
    }

    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val available = maxWidth
        var desiredTotal = 0.dp
        desired.forEach { desiredTotal += it }
        val factor = if (desiredTotal > 0.dp && desiredTotal < available)
            available / desiredTotal else 1f
        val widths = desired.map { it * factor }
        var total = 0.dp
        widths.forEach { total += it }

        Column(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
            Surface(shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.width(total)) {
                Column {
                    Row(Modifier.width(total).background(headBg)) {
                        block.header.forEachIndexed { i, cell ->
                            Text(cell, style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontFamily = CodeFont, textAlign = alignOf(i),
                                maxLines = 2,
                                modifier = Modifier.width(widths[i]).padding(10.dp))
                        }
                    }
                    block.rows.forEachIndexed { ri, row ->
                        Box(Modifier.width(total).height(1.dp).background(line))
                        Row(Modifier.width(total)
                            .background(if (ri % 2 == 0) MaterialTheme.colorScheme.surface
                            else MaterialTheme.colorScheme.surfaceContainer)) {
                            for (i in 0 until cols) {
                                Text(row.getOrNull(i).orEmpty(),
                                    style = textStyle,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = alignOf(i), maxLines = 6,
                                    modifier = Modifier.width(widths[i]).padding(10.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

/** 代码块：等宽高亮 + 右上角矢量复制按钮（点后短时切成对勾）。 */
@Composable
private fun CodeBlock(text: String, language: String,
                      palette: SyntaxPalette, accent: Color) {
    val clipboard = androidx.compose.ui.platform.LocalClipboardManager.current
    var copied by remember(text) { mutableStateOf(false) }
    LaunchedEffect(copied) {
        if (copied) { delay(1600); copied = false }
    }
    Surface(shape = MaterialTheme.shapes.small, color = palette.bg,
        modifier = Modifier.fillMaxWidth()) {
        Box {
            Column(Modifier.padding(12.dp).padding(end = 36.dp)) {
                if (language.isNotBlank()) {
                    Text(language, style = MaterialTheme.typography.labelMedium,
                        color = accent, fontFamily = CodeFont)
                    Spacer(Modifier.height(6.dp))
                }
                Text(text = highlightCode(text, palette, language), fontFamily = CodeFont,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.horizontalScroll(rememberScrollState()))
            }
            io.github.miyukiru.octonya.ui.shell.ShellIconButton(
                glyph = if (copied) M3EIconGlyph.CHECK else M3EIconGlyph.CONTENT_COPY,
                onClick = {
                    clipboard.setText(androidx.compose.ui.text.AnnotatedString(text))
                    copied = true
                },
                modifier = Modifier.align(Alignment.TopEnd).padding(4.dp),
                tint = if (copied) palette.added else accent,
                container = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.8f))
        }
    }
}
