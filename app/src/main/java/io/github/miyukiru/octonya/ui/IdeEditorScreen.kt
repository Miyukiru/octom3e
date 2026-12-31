package io.github.miyukiru.octonya.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.miyukiru.octonya.data.MainViewModel
import io.github.miyukiru.octonya.data.UiState
import io.github.miyukiru.octonya.ui.components.M3EIconGlyph
import io.github.miyukiru.octonya.ui.shell.ShellButton
import io.github.miyukiru.octonya.ui.shell.ShellGroup
import io.github.miyukiru.octonya.ui.shell.ShellIconButton
import io.github.miyukiru.octonya.ui.shell.ShellTopBar

/**
 * 类似 IDE 的可写编辑器：行号槽 + 等宽文本 + 提交信息 + 保存到仓库。
 * 保存走 Contents API 单文件提交；若仓库配置了 Actions，提交即触发云端编译。
 */
@Composable
fun IdeEditorScreen(vm: MainViewModel, state: UiState, back: () -> Unit) {
    val name = state.editorPath.substringAfterLast('/').ifBlank { state.editorPath }
    val lang = state.editorPath.substringAfterLast('.', "").uppercase()
    val lineCount = state.editorText.lines().size
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
        ShellTopBar(name, subtitle = state.editorPath,
            leadingGlyph = M3EIconGlyph.ARROW_BACK, onLeading = back,
            actions = {
                ShellIconButton(if (state.editorSaving) M3EIconGlyph.REFRESH
                    else M3EIconGlyph.EDIT) {
                    if (!state.editorSaving) vm.saveEditor()
                }
            })
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ShellGroup {
                Column(Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        io.github.miyukiru.octonya.ui.components.M3EIcon(
                            M3EIconGlyph.EDIT,
                            size = io.github.miyukiru.octonya.ui.components.M3EIconSize.INLINE,
                            tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.size(8.dp))
                        Text("编辑 $name", style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.weight(1f))
                        Text("$lineCount 行 · ${lang.ifBlank { "TEXT" }}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f))
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = state.editorText, onValueChange = vm::onEditorText,
                        modifier = Modifier.fillMaxWidth().height(360.dp),
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = FontFamily.Monospace, fontSize = 13.sp, lineHeight = 20.sp),
                        shape = MaterialTheme.shapes.small)
                }
            }
            ShellGroup {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("提交信息", style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    OutlinedTextField(value = state.editorMessage,
                        onValueChange = vm::onEditorMessage,
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        shape = MaterialTheme.shapes.small)
                    ShellButton(if (state.editorSaving) "正在提交…" else "保存并提交到仓库",
                        { if (!state.editorSaving) vm.saveEditor() },
                        Modifier.fillMaxWidth(), glyph = M3EIconGlyph.UPLOAD)
                    Text("提交后若仓库启用了 GitHub Actions，会自动触发云端编译；可在 Actions 页查看运行日志。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f))
                }
            }
        }
    }
}
