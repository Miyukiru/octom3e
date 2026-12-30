package io.github.miyukiru.octonya.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import io.github.miyukiru.octonya.data.MainViewModel
import io.github.miyukiru.octonya.data.UiState
import io.github.miyukiru.octonya.theme.DiffHunkColor
import io.github.miyukiru.octonya.theme.DiffHunkStyle
import io.github.miyukiru.octonya.theme.DiffInlineStyle
import io.github.miyukiru.octonya.theme.DiffPalette
import io.github.miyukiru.octonya.theme.DiffStyle
import io.github.miyukiru.octonya.theme.DiffThemePreset
import io.github.miyukiru.octonya.theme.LocalDiffStyle
import io.github.miyukiru.octonya.theme.LocalSyntaxPalette
import io.github.miyukiru.octonya.theme.SyntaxPalette
import io.github.miyukiru.octonya.theme.markerColor
import io.github.miyukiru.octonya.theme.palette
import io.github.miyukiru.octonya.theme.toSyntaxPalette
import io.github.miyukiru.octonya.ui.components.M3EIconGlyph
import io.github.miyukiru.octonya.ui.shell.IdeEditor
import io.github.miyukiru.octonya.ui.shell.IdeLine
import io.github.miyukiru.octonya.ui.shell.ShellIconButton
import io.github.miyukiru.octonya.util.DiffKind
import io.github.miyukiru.octonya.util.highlightCode
import androidx.compose.ui.unit.Dp

/**
 * 全屏 diff：默认使用 diff-view.html 参考视图（13 主题 × 深/浅 + 三档可切换样式），
 * 选 Classic 时完整保留原来的语法色板 IDE 视图。样式可在页面内或设置页自定义。
 */
@Composable
fun DiffScreen(vm: MainViewModel, state: UiState, back: () -> Unit) {
    val classic = LocalSyntaxPalette.current
    val style = LocalDiffStyle.current
    val p: DiffPalette? = if (style.isClassic) null else style.palette()
    val syn: SyntaxPalette = p?.toSyntaxPalette() ?: classic
    val files = state.diffFiles
    var idx by remember(state.diffTitle) { mutableStateOf(0) }
    var showStyle by remember { mutableStateOf(false) }
    var view by remember { mutableStateOf(0) }
    val file = files.getOrNull(idx.coerceAtMost(files.size - 1).coerceAtLeast(0))
    val csvAvailable = file != null && hasCsvContent(file.filename, file.patch)

    val lines = remember(file, style, p, syn) {
        if (file == null) emptyList()
        else buildDiffLines(file.patch ?: "（无文本 diff）", p, style, syn, classic)
    }

    if (view == 1 && csvAvailable && file != null) {
        CsvDiffPanel(
            fileName = file.filename.substringAfterLast('/'),
            patch = file.patch ?: "",
            style = style,
            editorBg = style.palette().bgContainer,
            onBack = { view = 0 })
        return
    }

    IdeEditor(
        fileName = file?.filename?.substringAfterLast('/') ?: state.diffTitle.ifBlank { "变更对比" },
        lines = lines,
        subtitle = file?.filename ?: "暂无 diff 内容",
        language = "DIFF",
        statusRight = file?.let { "+${it.additions} −${it.deletions} · ${files.size} 文件" } ?: "0 文件",
        editorBg = p?.bgContainer ?: classic.bg,
        gutterColor = p?.textLineNum ?: classic.comment,
        onBack = back,
        diffPalette = p,
        wordWrap = state.settings.diffWrap,
        onToggleWrap = { vm.setDiffWrap(!state.settings.diffWrap) },
        tabsRow = if (p != null && csvAvailable) {
            { DiffViewTabs(view, { v -> view = v }, p) }
        } else null,
        actions = {
            DiffActions(files.size, vm, state, syn, onPrev = { idx = (idx - 1 + files.size) % files.size },
                onNext = { idx = (idx + 1) % files.size }, onStyle = { showStyle = true })
        })

    if (showStyle) DiffStyleSheet(vm, state, onDismiss = { showStyle = false })
}

@Composable
private fun RowScope.DiffActions(
    fileCount: Int, vm: MainViewModel, state: UiState, syn: SyntaxPalette,
    onPrev: () -> Unit, onNext: () -> Unit, onStyle: () -> Unit
) {
    ShellIconButton(M3EIconGlyph.PALETTE, onClick = onStyle,
        tint = MaterialTheme.colorScheme.onSurface)
    if (fileCount > 1) {
        ShellIconButton(M3EIconGlyph.ARROW_BACK, onClick = onPrev,
            tint = MaterialTheme.colorScheme.onSurface)
        ShellIconButton(M3EIconGlyph.OPEN_IN_NEW, onClick = onNext,
            tint = MaterialTheme.colorScheme.onSurface)
    }
}

/** 页面内样式切换弹层：主题 + 三档样式，Classic 项保留原版入口。 */
@Composable
private fun DiffStyleSheet(vm: MainViewModel, state: UiState, onDismiss: () -> Unit) {
    val s = state.settings
    io.github.miyukiru.octonya.ui.shell.AppSheet(
        title = "差异视图样式",
        onDismiss = onDismiss,
        bottomBar = {
            io.github.miyukiru.octonya.ui.shell.SheetActionRow(listOf(
                Triple("完成", M3EIconGlyph.CHECK, onDismiss)))
        }) {
        Text("视图主题", style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
        StyleChips(listOf("classic" to "Classic（原版）") +
            DiffThemePreset.all.map { it.id to it.label }, s.diffThemeId, vm::setDiffTheme)
        Text("Hunk 头样式", style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
        StyleChips(DiffHunkStyle.entries.map { it.id to it.label },
            s.diffHunkStyle, vm::setDiffHunkStyle)
        Text("行内字符差异", style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
        StyleChips(DiffInlineStyle.entries.map { it.id to it.label },
            s.diffInlineStyle, vm::setDiffInlineStyle)
        Text("@@ 标记颜色", style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
        StyleChips(DiffHunkColor.entries.map { it.id to it.label },
            s.diffHunkColor, vm::setDiffHunkColor)
        Text("@@ 行底色", style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
        StyleChips(listOf("off" to "无底色（纯文字）", "on" to "有底色"),
            if (s.diffHunkShade) "on" else "off") { vm.setDiffHunkShade(it == "on") }
        Text("正文自动换行", style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
        StyleChips(listOf("on" to "自动换行", "off" to "横向滚动"),
            if (s.diffWrap) "on" else "off") { vm.setDiffWrap(it == "on") }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StyleChips(items: List<Pair<String, String>>, current: String,
                       onSelect: (String) -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.padding(bottom = 10.dp)) {
        items.forEach { (id, label) ->
            io.github.miyukiru.octonya.ui.components.M3EChip(
                label, current == id, { onSelect(id) },
                glyph = M3EIconGlyph.CODE)
        }
    }
}

/** 相邻 −/+ 行做公共前后缀比对，返回 body 内需要行内着色的区间。 */
private fun inlineRanges(a: String, b: String): Pair<IntRange, IntRange> {
    var pre = 0
    while (pre < a.length && pre < b.length && a[pre] == b[pre]) pre++
    var suf = 0
    while (suf < a.length - pre && suf < b.length - pre &&
        a[a.length - 1 - suf] == b[b.length - 1 - suf]) suf++
    return (pre until (a.length - suf)) to (pre until (b.length - suf))
}

private fun buildDiffLines(
    patch: String, p: DiffPalette?, style: DiffStyle, syn: SyntaxPalette,
    classic: SyntaxPalette
): List<IdeLine> {
    val parsed = io.github.miyukiru.octonya.util.parseDiffLines(patch)
    // 行内差异：先扫描相邻 −/+ 对，得到「行索引 -> 差异区间」
    val inline = mutableMapOf<Int, IntRange>()
    for (i in parsed.indices) {
        if (parsed[i].kind != DiffKind.DELETE) continue
        val j = i + 1
        if (j >= parsed.size || parsed[j].kind != DiffKind.ADD) continue
        val (ra, rb) = inlineRanges(parsed[i].text.removePrefix("-"), parsed[j].text.removePrefix("+"))
        if (!ra.isEmpty()) inline[i] = ra
        if (!rb.isEmpty()) inline[j] = rb
    }
    // 内嵌表格：连续 `| ... |` 块的首行作为表头，分隔行 `| --- |` 跳过，
    // 对应 HTML 的 .nested-table / .nested-table-wrap，不再把竖线当普通文本染色。
    val tableHeaderIdx = mutableSetOf<Int>()
    val tableSkip = mutableSetOf<Int>()
    val columnWidths = mutableMapOf<Int, List<Dp>>()
    var inTable = false
    var block = mutableListOf<Int>()
    fun flushBlock() {
        if (block.isEmpty()) return
        // 等宽字体按字符数估列宽：整块取每列最大值，所有行同列等宽，形成完整表格
        var cols = 0
        val maxChars = mutableMapOf<Int, Int>()
        block.forEach { i ->
            val cells = splitCells(parsed[i].text)
            cols = maxOf(cols, cells.size)
            cells.forEachIndexed { c, v ->
                maxChars[c] = maxOf(maxChars[c] ?: 0, v.length)
            }
        }
        val widths = (0 until cols).map { c ->
            ((maxChars[c] ?: 6).coerceIn(6, 44) * 7.2f + 18f).dp
        }
        block.forEach { i -> columnWidths[i] = widths }
        block = mutableListOf()
    }
    parsed.forEachIndexed { i, dl ->
        if (isTableSeparator(dl.text)) { tableSkip += i; return@forEachIndexed }
        val isT = isTableLine(dl.text)
        if (isT) {
            if (!inTable) { tableHeaderIdx += i; inTable = true }
            block += i
        } else { flushBlock(); inTable = false }
    }
    flushBlock()
    var oldNo = 0; var newNo = 0
    return parsed.mapIndexedNotNull { index, dl ->
        val body = dl.text.removePrefix("+").removePrefix("-")
        val prefixLen = dl.text.length - body.length
        val marker = when (dl.kind) {
            DiffKind.ADD -> "+"; DiffKind.DELETE -> "−"
            DiffKind.HUNK -> "@"; DiffKind.META -> "·"; DiffKind.CONTEXT -> " "
        }
        if (dl.kind == DiffKind.HUNK) {
            val m = Regex("""@@ -(\d+)(?:,\d+)? \+(\d+)""").find(dl.text)
            oldNo = m?.groupValues?.getOrNull(1)?.toIntOrNull() ?: oldNo
            newNo = m?.groupValues?.getOrNull(2)?.toIntOrNull() ?: newNo
        }
        val num = when (dl.kind) {
            DiffKind.DELETE -> oldNo.also { oldNo++ }
            DiffKind.ADD -> newNo.also { newNo++ }
            DiffKind.CONTEXT -> newNo.also { oldNo++; newNo++ }
            else -> 0
        }.let { if (it == 0) "" else it.toString() }

        // 结构化表格行（HTML 风格视图）
        if (p != null && index in tableSkip) return@mapIndexedNotNull null
        if (p != null && isTableLine(dl.text) && !isTableSeparator(dl.text)) {
            return@mapIndexedNotNull tableLine(dl, p, num,
                header = index in tableHeaderIdx,
                columnWidths = columnWidths[index].orEmpty())
        }

        // 正文：语法高亮 + 行内差异着色
        val text: AnnotatedString = buildAnnotatedString {
            if (prefixLen > 0 && p == null) append(dl.text.substring(0, prefixLen))
            append(highlightCode(body, syn))
            inline[index]?.let { r ->
                if (r.isEmpty()) return@let
                val c = if (parsed[index].kind == DiffKind.ADD) syn.added else syn.deleted
                addStyle(SpanStyle(
                    color = c,
                    background = if (p != null && style.inlineStyle == DiffInlineStyle.BG)
                        c.copy(alpha = 0.32f) else androidx.compose.ui.graphics.Color.Unspecified,
                    textDecoration = if (p != null && style.inlineStyle == DiffInlineStyle.PLAIN)
                        TextDecoration.Underline else null), r.first, r.last + 1)
            }
        }
        val plain = AnnotatedString(dl.text.ifEmpty { " " })

        if (p == null) {
            // Classic：完整保留原来的语法色板 IDE 视图
            val (bg, fg) = when (dl.kind) {
                DiffKind.ADD -> classic.added.copy(alpha = 0.16f) to classic.added
                DiffKind.DELETE -> classic.deleted.copy(alpha = 0.16f) to classic.deleted
                DiffKind.HUNK -> classic.keyword.copy(alpha = 0.14f) to classic.keyword
                DiffKind.META -> classic.type.copy(alpha = 0.10f) to classic.type
                DiffKind.CONTEXT -> classic.bg to classic.fg
            }
            // Classic 的表格行也用列边界染色（保留原版行为）
            val isTable = body.trimStart().startsWith("|")
            val classicText = if (isTable) buildAnnotatedString {
                val pre = dl.text.length - body.length
                if (pre > 0) append(dl.text.substring(0, pre))
                body.split("|").forEachIndexed { i, seg ->
                    if (i > 0) withStyle(SpanStyle(color = classic.keyword)) { append("|") }
                    if (seg.isNotEmpty()) append(highlightCode(seg, classic).subSequence(0, seg.length))
                }
            } else plain
            return@mapIndexedNotNull IdeLine(
                gutter = if (isTable) "▦" else marker, text = classicText,
                background = bg, color = fg)
        }

        when (dl.kind) {
            DiffKind.HUNK -> {
                val mc = p.markerColor(style)
                // 阴影开关关闭时：既不加整行底色，也不给胶囊加微染背景
                val pill = style.hunkStyle == DiffHunkStyle.PILL && style.hunkShade
                val hunk = buildAnnotatedString {
                    val m = Regex("""@@\s+(-\d+(?:,\d+)?)\s+(\+\d+(?:,\d+)?)\s+@@\s*(.*)""").find(dl.text)
                    fun piece(str: String, c: androidx.compose.ui.graphics.Color, bgAlpha: Float) {
                        withStyle(SpanStyle(color = c,
                            background = if (pill) c.copy(alpha = bgAlpha)
                                else androidx.compose.ui.graphics.Color.Unspecified)) { append(str) }
                    }
                    if (m != null) {
                        piece("@@ ", mc, 0.16f); piece(m.groupValues[1] + " ", p.textDelSign, 0.14f)
                        piece(m.groupValues[2] + " ", p.textAddSign, 0.14f); piece("@@", mc, 0.16f)
                        withStyle(SpanStyle(color = p.textHunk.copy(alpha = 0.85f))) {
                            append("  " + m.groupValues[3])
                        }
                    } else piece(dl.text, mc, 0.16f)
                }
                IdeLine(gutter = "", text = hunk,
                    background = if (style.hunkShade) p.bgHunk else p.bgContainer,
                    color = p.textHunk, borderColor = p.borderContainer, fullSpan = true)
            }
            DiffKind.ADD -> IdeLine(gutter = num, text = text, background = p.bgAdd,
                color = p.textAddCode, sign = "+", signColor = p.textAddSign,
                numColor = p.textAddNum, borderColor = p.borderAdd)
            DiffKind.DELETE -> IdeLine(gutter = num, text = text, background = p.bgDel,
                color = p.textDelCode, sign = "−", signColor = p.textDelSign,
                numColor = p.textDelNum, borderColor = p.borderDel)
            DiffKind.META -> IdeLine(gutter = "", text = buildAnnotatedString {
                withStyle(SpanStyle(color = p.textHunk)) { append(dl.text) }
            }, background = p.bgContainer, color = p.textHunk,
                borderColor = p.borderRow)
            DiffKind.CONTEXT -> IdeLine(gutter = num, text = text,
                background = p.bgContainer, color = p.textCode,
                numColor = p.textLineNum, borderColor = p.borderRow)
        }
    }
}
