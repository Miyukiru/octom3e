package io.github.miyukiru.octonya.ui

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
    val file = files.getOrNull(idx.coerceAtMost(files.size - 1).coerceAtLeast(0))

    val lines = remember(file, style, p, syn) {
        if (file == null) emptyList()
        else buildDiffLines(file.patch ?: "（无文本 diff）", p, style, syn, classic)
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
    }
}

@Composable
private fun StyleChips(items: List<Pair<String, String>>, current: String,
                       onSelect: (String) -> Unit) {
    androidx.compose.foundation.layout.FlowRow(
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp),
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
    var oldNo = 0; var newNo = 0
    return parsed.mapIndexed { index, dl ->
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

        // 正文：表格行列边界染色 + 语法高亮 + 行内差异着色
        val text: AnnotatedString = buildAnnotatedString {
            if (prefixLen > 0 && p == null) append(dl.text.substring(0, prefixLen))
            val isTable = body.trimStart().startsWith("|")
            if (isTable) {
                body.split("|").forEachIndexed { i, seg ->
                    if (i > 0) withStyle(SpanStyle(color = syn.keyword)) { append("|") }
                    if (seg.isNotEmpty()) append(highlightCode(seg, syn).subSequence(0, seg.length))
                }
            } else append(highlightCode(body, syn))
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
            val body2 = dl.text.removePrefix("+").removePrefix("-")
            val isTable = body2.trimStart().startsWith("|")
            val classicText = if (isTable) buildAnnotatedString {
                val pre = dl.text.length - body2.length
                if (pre > 0) append(dl.text.substring(0, pre))
                body2.split("|").forEachIndexed { i, seg ->
                    if (i > 0) withStyle(SpanStyle(color = classic.keyword)) { append("|") }
                    if (seg.isNotEmpty()) append(highlightCode(seg, classic).subSequence(0, seg.length))
                }
            } else plain
            return@mapIndexed IdeLine(
                gutter = if (isTable) "▦" else marker, text = classicText,
                background = bg, color = fg)
        }

        when (dl.kind) {
            DiffKind.HUNK -> {
                val mc = p.markerColor(style)
                val pill = style.hunkStyle == DiffHunkStyle.PILL
                val hunk = buildAnnotatedString {
                    val m = Regex("""@@\s+(-\d+(?:,\d+)?)\s+(\+\d+(?:,\d+)?)\s+@@\s*(.*)""").find(dl.text)
                    fun piece(s: String, c: androidx.compose.ui.graphics.Color, bgAlpha: Float) {
                        withStyle(SpanStyle(color = c,
                            background = if (pill) c.copy(alpha = bgAlpha)
                                else androidx.compose.ui.graphics.Color.Unspecified)) { append(s) }
                    }
                    if (m != null) {
                        piece("@@ ", mc, 0.16f); piece(m.groupValues[1] + " ", p.textDelSign, 0.14f)
                        piece(m.groupValues[2] + " ", p.textAddSign, 0.14f); piece("@@", mc, 0.16f)
                        withStyle(SpanStyle(color = p.textHunk.copy(alpha = 0.85f))) {
                            append("  " + m.groupValues[3])
                        }
                    } else piece(dl.text, mc, 0.16f)
                }
                IdeLine(gutter = "", text = hunk, background = p.bgHunk,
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
