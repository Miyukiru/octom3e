package io.github.miyukiru.octonya.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import io.github.miyukiru.octonya.data.MainViewModel
import io.github.miyukiru.octonya.data.UiState
import io.github.miyukiru.octonya.theme.LocalSyntaxPalette
import io.github.miyukiru.octonya.ui.components.M3EIconGlyph
import io.github.miyukiru.octonya.ui.shell.IdeEditor
import io.github.miyukiru.octonya.ui.shell.IdeLine
import io.github.miyukiru.octonya.ui.shell.ShellIconButton
import io.github.miyukiru.octonya.util.DiffKind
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
            IdeLine(gutter = marker, text = AnnotatedString(dl.text.ifEmpty { " " }),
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
