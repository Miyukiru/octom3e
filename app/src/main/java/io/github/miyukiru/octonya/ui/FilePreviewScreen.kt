package io.github.miyukiru.octonya.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import io.github.miyukiru.octonya.data.MainViewModel
import io.github.miyukiru.octonya.data.UiState
import io.github.miyukiru.octonya.theme.LocalSyntaxPalette
import io.github.miyukiru.octonya.ui.components.M3EPillButton
import io.github.miyukiru.octonya.ui.components.PageHeader
import io.github.miyukiru.octonya.util.CodeFont
import io.github.miyukiru.octonya.util.downloadWithMirror
import io.github.miyukiru.octonya.util.highlightCode

/** 代码预览：语法高亮（4 套预设）+ JetBrains Mono 等宽字体 + 镜像加速下载；.md 可切渲染视图。 */
@Composable
fun FilePreviewScreen(vm: MainViewModel, state: UiState, back: () -> Unit) {
    val ctx = LocalContext.current
    val palette = LocalSyntaxPalette.current
    val clip = LocalClipboardManager.current
    val isMarkdown = state.filePath.endsWith(".md", true) ||
        state.filePath.endsWith(".markdown", true)
    var rendered by remember(state.filePath) { mutableStateOf(isMarkdown) }
    val text = state.fileContent ?: "加载中…"

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        PageHeader(state.filePath.substringAfterLast('/').ifBlank { state.filePath }, state.filePath)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            M3EPillButton(onClick = { state.fileDownloadUrl?.let { downloadWithMirror(ctx, state.settings, it) } },
                label = "下载文件")
            M3EPillButton(onClick = { clip.setText(AnnotatedString(text)) }, label = "复制", filled = false)
            if (isMarkdown) M3EPillButton(
                onClick = { rendered = !rendered },
                label = if (rendered) "查看源码" else "渲染预览", filled = false)
            M3EPillButton(onClick = back, label = "返回", filled = false)
        }
        Spacer(Modifier.height(14.dp))
        if (rendered && isMarkdown) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                MarkdownView(text)
            }
        } else {
            androidx.compose.material3.Surface(
                color = palette.bg, shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxSize()) {
                Text(
                    text = highlightCode(text, palette),
                    fontFamily = CodeFont,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(12.dp)
                        .horizontalScroll(rememberScrollState()).verticalScroll(rememberScrollState()))
            }
        }
    }
}
