package io.github.miyukiru.octonya.ui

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
import androidx.compose.ui.text.withStyle
import io.github.miyukiru.octonya.data.MainViewModel
import io.github.miyukiru.octonya.data.UiState
import io.github.miyukiru.octonya.theme.LocalSyntaxPalette
import io.github.miyukiru.octonya.ui.components.M3EIconGlyph
import io.github.miyukiru.octonya.ui.shell.IdeEditor
import io.github.miyukiru.octonya.ui.shell.IdeLine
import io.github.miyukiru.octonya.ui.shell.ShellIconButton
import io.github.miyukiru.octonya.util.DiffKind
import io.github.miyukiru.octonya.util.highlightCode
import io.github.miyukiru.octonya.util.parseDiffLines

/** IDE 风格全屏 diff：+ / − 整行色块、行号槽显示变更符号、顶部文件切换。 */
@Composable
fun DiffScreen(vm: MainViewModel, state: UiState, back: () -> Unit) {
    val palette = LocalSyntaxPalette.current
    val files = state.diffFiles
    var idx by remember(state.diffTitle) { mutableStateOf(0) }
    val file = files.getOrNull(idx.coerceAtMost(files.size - 1).coerceAtLeast(0))

    val lines = remember(file, palette) {
        if (file == null) emptyList()
        else parseDiffLines(file.patch ?: "（无文本 diff）").map { dl ->
            val (bg, fg) = when (dl.kind) {
                DiffKind.ADD -> palette.added.copy(alpha = 0.16f) to palette.added
                DiffKind.DELETE -> palette.deleted.copy(alpha = 0.16f) to palette.deleted
                DiffKind.HUNK -> palette.keyword.copy(alpha = 0.14f) to palette.keyword
                DiffKind.META -> palette.type.copy(alpha = 0.10f) to palette.type
                DiffKind.CONTEXT -> palette.bg to palette.fg
            }
            val marker = when (dl.kind) {
                DiffKind.ADD -> "+"; DiffKind.DELETE -> "−"
                DiffKind.HUNK -> "@"; DiffKind.META -> "·"; DiffKind.CONTEXT -> " "
            }
            // Markdown 表格行（| a | b |）：在 IDE 行内把竖线当作列边界染色，
            // 单元格按代码语法高亮，表头/分隔行叠一层表格底色，兼顾 +/− 色块语义。
            val body = dl.text.removePrefix("+").removePrefix("-")
            val isTable = body.trimStart().startsWith("|")
            val text: AnnotatedString = if (isTable) buildAnnotatedString {
                val prefixLen = dl.text.length - body.length
                if (prefixLen > 0) append(dl.text.substring(0, prefixLen))
                // 竖线作为列边界用关键词色，单元格内部照常语法高亮；
                // 等宽字体下各列自然对齐，像 IDE 里的结构化表格视图。
                body.split("|").forEachIndexed { i, seg ->
                    if (i > 0) withStyle(SpanStyle(color = palette.keyword)) { append("|") }
                    if (seg.isNotEmpty()) append(highlightCode(seg, palette).subSequence(0, seg.length))
                }
            } else AnnotatedString(dl.text.ifEmpty { " " })
            IdeLine(gutter = if (isTable) "▦" else marker, text = text,
                background = bg, color = fg)
        }
    }

    IdeEditor(
        fileName = file?.filename?.substringAfterLast('/') ?: state.diffTitle.ifBlank { "变更对比" },
        lines = lines,
        subtitle = file?.filename ?: "暂无 diff 内容",
        language = "DIFF",
        statusRight = file?.let { "+${it.additions} −${it.deletions} · ${files.size} 文件" } ?: "0 文件",
        editorBg = palette.bg,
        gutterColor = palette.comment,
        onBack = back,
        actions = {
            if (files.size > 1) {
                ShellIconButton(M3EIconGlyph.ARROW_BACK,
                    onClick = { idx = (idx - 1 + files.size) % files.size },
                    tint = MaterialTheme.colorScheme.onSurface)
                ShellIconButton(M3EIconGlyph.OPEN_IN_NEW,
                    onClick = { idx = (idx + 1) % files.size },
                    tint = MaterialTheme.colorScheme.onSurface)
            }
        })
}
