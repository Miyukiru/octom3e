package io.github.miyukiru.octonya.ui

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import io.github.miyukiru.octonya.data.MainViewModel
import io.github.miyukiru.octonya.data.UiState
import io.github.miyukiru.octonya.theme.LocalSyntaxPalette
import io.github.miyukiru.octonya.ui.components.M3EPillButton
import io.github.miyukiru.octonya.util.CodeFont
import io.github.miyukiru.octonya.util.downloadWithMirror
import io.github.miyukiru.octonya.util.highlightCode

/** 代码预览：语法高亮（4 套预设）+ JetBrains Mono 等宽字体 + 镜像加速下载。 */
@Composable
fun FilePreviewScreen(vm: MainViewModel, state: UiState, back: () -> Unit) {
    val ctx = LocalContext.current
    val palette = LocalSyntaxPalette.current
    val clip = LocalClipboardManager.current
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text(state.filePath, style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(8.dp))
        Row {
            M3EPillButton(onClick = { state.fileDownloadUrl?.let { downloadWithMirror(ctx, state.settings, it) } },
                label = "下载文件")
            M3EPillButton(onClick = { clip.setText(AnnotatedString(state.fileContent.orEmpty())) }, label = "复制")
            M3EPillButton(onClick = back, label = "返回")
        }
        Spacer(Modifier.height(12.dp))
        androidx.compose.material3.Surface(
            color = palette.bg, shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxSize()) {
            Text(
                text = highlightCode(state.fileContent ?: "加载中…", palette),
                fontFamily = CodeFont,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(12.dp)
                    .horizontalScroll(rememberScrollState()).verticalScroll(rememberScrollState()))
        }
    }
}
