@file:OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)

package io.github.miyukiru.octonya.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import android.widget.Toast
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import coil.decode.ImageDecoderDecoder
import coil.decode.SvgDecoder
import coil.imageLoader
import coil.request.ImageRequest
import io.github.miyukiru.octonya.ui.components.M3EIcon
import io.github.miyukiru.octonya.ui.components.M3EIconGlyph
import io.github.miyukiru.octonya.ui.components.M3EIconSize
import io.github.miyukiru.octonya.theme.LocalSyntaxPalette
import io.github.miyukiru.octonya.theme.full
import io.github.miyukiru.octonya.util.CodeFont
import io.github.miyukiru.octonya.util.MdBlock
import io.github.miyukiru.octonya.util.highlightCode
import io.github.miyukiru.octonya.util.inlineSpan
import io.github.miyukiru.octonya.util.parseMarkdown
import io.github.miyukiru.octonya.util.resolveReadmeImageUrl
import io.github.miyukiru.octonya.util.saveImageToGallery

/** README / Release 说明：按 Markdown 块分别排版，代码块独立铺底 + 等宽高亮。 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MarkdownView(src: String, modifier: Modifier = Modifier, imageBase: String = "") {
    val blocks = remember(src) { parseMarkdown(src) }
    val palette = LocalSyntaxPalette.current
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val codeBg = MaterialTheme.colorScheme.surfaceContainer
    var viewer by remember { mutableStateOf<String?>(null) }
    // 目录跳转：每个标题一个 bringIntoView 请求器，驱动外层 LazyColumn / 滚动容器定位
    val headings = remember(blocks) { blocks.filterIsInstance<MdBlock.Heading>() }
    val requesters = remember(blocks) { headings.map { BringIntoViewRequester() } }
    val scope = rememberCoroutineScope()

    // 长按/拖选即可复制 README 正文文字
    androidx.compose.foundation.text.selection.SelectionContainer {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (headings.size >= 2) {
            TocBlock(headings) { i -> scope.launch { requesters[i].bringIntoView() } }
        }
        MarkdownBlocks(blocks, imageBase, fg, accent, codeBg, palette, requesters) { viewer = it }
    }
    }
    viewer?.let { FullImageViewer(it) { viewer = null } }
}

/** README 目录：一个分组框内可点行，点标题滚到正文对应位置。 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TocBlock(headings: List<MdBlock.Heading>, onJump: (Int) -> Unit) {
    var expanded by remember { mutableStateOf(true) }
    Surface(shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.5f),
        modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Row(Modifier.fillMaxWidth().clickable { expanded = !expanded },
                verticalAlignment = Alignment.CenterVertically) {
                M3EIcon(if (expanded) M3EIconGlyph.EXPAND_LESS else M3EIconGlyph.EXPAND_MORE,
                    size = M3EIconSize.LABEL, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text("目录", style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
            }
            if (expanded) {
                Spacer(Modifier.height(8.dp))
                headings.forEachIndexed { i, h ->
                    Row(Modifier.fillMaxWidth().clickable { onJump(i) }
                        .padding(vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Spacer(Modifier.width(((h.level - 1).coerceIn(0, 3) * 10).dp))
                        Text("•", color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelMedium)
                        Spacer(Modifier.width(6.dp))
                        Text(h.text, style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                            maxLines = 1)
                    }
                }
            }
        }
    }
}

/** 块渲染抽成独立可递归 Composable，供 <details> 折叠块内部复用。 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MarkdownBlocks(
    blocks: List<MdBlock>, imageBase: String,
    fg: androidx.compose.ui.graphics.Color, accent: androidx.compose.ui.graphics.Color,
    codeBg: androidx.compose.ui.graphics.Color,
    palette: io.github.miyukiru.octonya.theme.SyntaxPalette,
    requesters: List<BringIntoViewRequester> = emptyList(),
    onImage: (String) -> Unit
) {
    // 普通局部计数：每次重组从 0 开始，绝不能用 remember state（会触发无限重组）
    var headingIndex = 0
    val inline: @Composable (String) -> Unit = { text ->
        Text(buildAnnotatedString { inlineSpan(text, fg, accent, codeBg) },
            style = MaterialTheme.typography.bodyMedium, color = fg)
    }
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
                            Modifier.bringIntoViewRequester(requesters[headingIndex])
                        else Modifier)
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
                is MdBlock.Image -> RemoteImage(resolveImageUrl(block.url, imageBase), block.alt,
                    badge = block.badge, onClick = { onImage(resolveImageUrl(block.url, imageBase)) })
                is MdBlock.BadgeRow -> BadgeRow(block, imageBase) { u -> onImage(u) }
                is MdBlock.Table -> MdTable(block)
                is MdBlock.Details -> DetailsBlock(block.summary, block.body,
                    imageBase, fg, accent, codeBg, palette, onImage)
            }
        }
    }
}

/** README 图片统一 ImageLoader：支持 SVG 徽章、GIF / 动画 WebP / APNG 等动图。 */
@Composable
private fun rememberMarkdownImageLoader(): coil.ImageLoader {
    val ctx = LocalContext.current
    return remember(ctx) {
    ctx.imageLoader.newBuilder().components {
        add(SvgDecoder.Factory())
        if (android.os.Build.VERSION.SDK_INT >= 28) add(ImageDecoderDecoder.Factory())
        else add(coil.decode.GifDecoder.Factory())
    }.build()
    }
}

/** <details> 折叠块：矢量展开/收起图标 + 内部 Markdown 递归渲染。 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DetailsBlock(
    summary: String, body: List<MdBlock>, imageBase: String,
    fg: androidx.compose.ui.graphics.Color, accent: androidx.compose.ui.graphics.Color,
    codeBg: androidx.compose.ui.graphics.Color,
    palette: io.github.miyukiru.octonya.theme.SyntaxPalette,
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
                MarkdownBlocks(body, imageBase, fg, accent, codeBg, palette,
                    emptyList(), onImage)
            }
        }
    }
}

/** 点击图片后的全屏查看：双指缩放 + 拖动，矢量关闭按钮，不挤压原 README 布局。 */
@Composable
private fun FullImageViewer(url: String, onClose: () -> Unit) {
    var scale by remember { mutableStateOf(1f) }
    var ox by remember { mutableStateOf(0f) }
    var oy by remember { mutableStateOf(0f) }
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var saving by remember { mutableStateOf(false) }
    var saved by remember { mutableStateOf<Boolean?>(null) }
    LaunchedEffect(saved) {
        if (saved != null) {
            Toast.makeText(ctx, if (saved == true) "已保存到相册 Pictures/OctoNya"
                else "保存失败，请检查网络或图片格式", Toast.LENGTH_SHORT).show()
            kotlinx.coroutines.delay(1800); saved = null
        }
    }
    Dialog(onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.94f))
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    scale = (scale * zoom).coerceIn(0.5f, 6f)
                    ox += pan.x; oy += pan.y
                }
            }) {
            val loader = rememberMarkdownImageLoader()
            val viewerCtx = LocalContext.current
            AsyncImage(model = remember(url, viewerCtx) {
                ImageRequest.Builder(viewerCtx).data(url).crossfade(true).build() },
                imageLoader = loader,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
                    .graphicsLayer { scaleX = scale; scaleY = scale; translationX = ox; translationY = oy })
            io.github.miyukiru.octonya.ui.shell.ShellIconButton(
                io.github.miyukiru.octonya.ui.components.M3EIconGlyph.CLOSE,
                onClick = onClose,
                modifier = Modifier.padding(16.dp).align(Alignment.TopStart))
            // 保存到本地相册：矢量下载图标，与关闭按钮同一排
            io.github.miyukiru.octonya.ui.shell.ShellIconButton(
                if (saved == true) M3EIconGlyph.CHECK else M3EIconGlyph.DOWNLOAD,
                onClick = {
                    if (saving) return@ShellIconButton
                    saving = true
                    scope.launch {
                        saved = saveImageToGallery(ctx, url)
                        saving = false
                    }
                },
                modifier = Modifier.padding(16.dp).align(Alignment.TopEnd))
        }
    }
}

/** README 里的相对图片路径（./docs/x.png、assets/logo.png）按仓库 raw 根补全。 */
private fun resolveImageUrl(url: String, base: String): String =
    resolveReadmeImageUrl(url, base)

/** 徽章/远程图片：Coil + SVG 解码，img.shields.io 等 SVG 徽章可直接显示。 */
@Composable
private fun RemoteImage(url: String, alt: String, modifier: Modifier = Modifier,
                        badge: Boolean = false, onClick: (() -> Unit)? = null) {
    // 徽章恢复成以前的 20dp 扁条：SVG 徽章的 intrinsic size 常被解码成 1:1，
    // 若按 FillWidth 铺满会放大成巨大方块压住正文；故固定高度 + 按比例宽度。
    val ctx = LocalContext.current
    val loader = rememberMarkdownImageLoader()
    var failed by remember(url) { mutableStateOf(false) }
    if (failed && !badge) {
        // 不支持的格式（如 API 30 上的 AVIF）不再留一大片空白，给明确提示与外链入口
        Surface(shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.6f),
            modifier = modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth().padding(14.dp),
                verticalAlignment = Alignment.CenterVertically) {
                M3EIcon(M3EIconGlyph.IMAGE, size = M3EIconSize.LABEL,
                    tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("图片无法在此设备解码", style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface)
                    Text(url.takeLast(48), style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        maxLines = 1)
                }
                io.github.miyukiru.octonya.ui.shell.ShellIconButton(M3EIconGlyph.OPEN_IN_NEW) {
                    runCatching { ctx.startActivity(android.content.Intent(
                        android.content.Intent.ACTION_VIEW,
                        android.net.Uri.parse(url))) }
                }
            }
        }
        return
    }
    AsyncImage(
        model = remember(url) { ImageRequest.Builder(ctx).data(url).crossfade(true)
            .allowHardware(false).build() },
        imageLoader = loader,
        contentDescription = alt,
        onError = { failed = true },
        onSuccess = { failed = false },
        contentScale = if (badge) androidx.compose.ui.layout.ContentScale.FillHeight
            else androidx.compose.ui.layout.ContentScale.Fit,
        modifier = modifier.then(if (badge)
            Modifier.height(20.dp).wrapContentWidth()
        // 给正文图片一个最小高度：wrapContentHeight 在部分格式（webp/avif/动图/
        // 无 intrinsic 尺寸的 SVG）上会把 AsyncImage 测成 0，表现为一大片空白。
        else Modifier.fillMaxWidth().heightIn(min = 140.dp, max = 400.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier))
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BadgeRow(block: MdBlock.BadgeRow, imageBase: String, onOpen: (String) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)) {
        block.items.forEach { (alt, url) ->
            RemoteImage(resolveImageUrl(url, imageBase), alt, badge = true,
                onClick = { onOpen(resolveImageUrl(url, imageBase)) })
        }
    }
}

/**
 * 自适应表格：先按每列最长单元格测量出「期望宽度」，再按可用宽度等比放大铺满屏幕；
 * 超出时才横向滚动。不再用固定 160dp 列宽，也不会在横向滚动里用 weight 导致列宽坍塌。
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
                      palette: io.github.miyukiru.octonya.theme.SyntaxPalette,
                      accent: androidx.compose.ui.graphics.Color) {
    val clipboard = androidx.compose.ui.platform.LocalClipboardManager.current
    var copied by remember(text) { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(copied) {
        if (copied) { kotlinx.coroutines.delay(1600); copied = false }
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
                glyph = if (copied) io.github.miyukiru.octonya.ui.components.M3EIconGlyph.CHECK
                    else io.github.miyukiru.octonya.ui.components.M3EIconGlyph.CONTENT_COPY,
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
