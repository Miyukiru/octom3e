package io.github.miyukiru.octonya.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import io.github.miyukiru.octonya.data.MainViewModel
import io.github.miyukiru.octonya.data.UiState
import io.github.miyukiru.octonya.theme.LocalSyntaxPalette
import io.github.miyukiru.octonya.ui.components.M3EIconGlyph
import io.github.miyukiru.octonya.ui.shell.IdeEditor
import io.github.miyukiru.octonya.ui.shell.IdeLine
import io.github.miyukiru.octonya.ui.shell.ShellButton
import io.github.miyukiru.octonya.ui.shell.ShellIconButton
import io.github.miyukiru.octonya.util.downloadWithMirror
import io.github.miyukiru.octonya.util.highlightCode

/** IDE 风格全屏代码预览：标签栏 + 行号槽 + 语法高亮 + 状态栏。 */
@Composable
fun FilePreviewScreen(vm: MainViewModel, state: UiState, nav: (String) -> Unit, back: () -> Unit) {
    val ctx = LocalContext.current
    val palette = LocalSyntaxPalette.current
    val clip = LocalClipboardManager.current
    val isMarkdown = state.filePath.endsWith(".md", true) ||
        state.filePath.endsWith(".markdown", true)
    var rendered by remember(state.filePath) { mutableStateOf(false) }
    val text = state.fileContent ?: "加载中…"
    val name = state.filePath.substringAfterLast('/').ifBlank { state.filePath }
    val lang = state.filePath.substringAfterLast('.', "").uppercase()

    if (state.filePreviewKind != "text") {
        AssetPreviewScreen(state, back)
        return
    }

    if (rendered && isMarkdown) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            ShellButton("返回代码预览", { rendered = false }, glyph = M3EIconGlyph.ARROW_BACK)
            MarkdownView(text, settings = state.settings)
        }
        return
    }

    val lines = remember(text, palette) {
        text.lines().mapIndexed { i, line ->
            IdeLine(gutter = (i + 1).toString(),
                text = highlightCode(line, palette, lang))
        }
    }

    IdeEditor(
        fileName = name,
        lines = lines,
        subtitle = state.filePath,
        language = lang,
        statusRight = "只读 · ${lines.size} 行",
        editorBg = palette.bg,
        gutterColor = palette.comment,
        onBack = back,
        actions = {
            if (isMarkdown) {
                ShellButton("渲染", { rendered = true }, filled = false, glyph = M3EIconGlyph.DESCRIPTION)
            }
            ShellIconButton(M3EIconGlyph.EDIT) {
                vm.openEditor(state.filePath); nav("editor")
            }
            ShellIconButton(M3EIconGlyph.CONTENT_COPY) {
                clip.setText(AnnotatedString(text))
            }
            ShellIconButton(M3EIconGlyph.DOWNLOAD) {
                state.fileDownloadUrl?.let { downloadWithMirror(ctx, state.settings, it) }
            }
        })
}
