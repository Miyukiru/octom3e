package io.github.miyukiru.octonya.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.miyukiru.octonya.data.MainViewModel
import io.github.miyukiru.octonya.data.UiState
import io.github.miyukiru.octonya.ui.components.M3EField
import io.github.miyukiru.octonya.ui.components.M3EIconGlyph
import io.github.miyukiru.octonya.ui.shell.ShellButton
import io.github.miyukiru.octonya.ui.shell.ShellGroup
import io.github.miyukiru.octonya.ui.shell.ShellGroupDivider
import io.github.miyukiru.octonya.ui.shell.ShellIconButton
import io.github.miyukiru.octonya.ui.shell.ShellListRow
import io.github.miyukiru.octonya.ui.shell.ShellSectionLabel
import io.github.miyukiru.octonya.ui.shell.ShellTopBar

/**
 * 「写代码」Dock 页：选仓库 → 选/新建文件 → 直接写码 → 提交到 GitHub。
 * 提交走 Contents API；仓库若配置了 Actions，提交或手动触发即云端编译，
 * 运行结果与日志在 Actions 页查看。全屏工作页，不进宽屏双栏。
 */
@Composable
fun CodeWorkspaceScreen(vm: MainViewModel, state: UiState, nav: (String) -> Unit) {
    var path by remember { mutableStateOf("") }
    var choosingRepo by remember { mutableStateOf(false) }
    val repo = state.selectedRepo
    val lineCount = state.editorText.lines().size

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)) {
        item {
            ShellTopBar("写代码",
                subtitle = repo?.let { "编辑 ${it.fullName}" } ?: "先在下方选择一个仓库",
                actions = {
                    ShellIconButton(M3EIconGlyph.PLAY_ARROW) { vm.openActions(); nav("actions") }
                })
        }
        item { ShellSectionLabel("目标仓库", trailing = "${state.repos.size} 个") }
        item {
            ShellGroup {
                Column(Modifier.padding(12.dp)) {
                    ShellListRow(
                        title = repo?.fullName ?: "未选择仓库",
                        subtitle = if (choosingRepo) "点选一个仓库作为编辑目标" else "点击展开仓库列表",
                        glyph = M3EIconGlyph.FOLDER,
                        trailing = if (choosingRepo) "收起" else "切换",
                        onClick = { choosingRepo = !choosingRepo })
                    if (choosingRepo) {
                        ShellGroupDivider()
                        state.repos.take(30).forEachIndexed { i, r ->
                            if (i > 0) ShellGroupDivider()
                            ShellListRow(title = r.name, subtitle = r.fullName,
                                glyph = M3EIconGlyph.FOLDER,
                                trailing = if (r.private) "私密" else "公开",
                                onClick = { vm.setWritingRepo(r); choosingRepo = false })
                        }
                    }
                }
            }
        }
        item { ShellSectionLabel("文件", trailing = if (state.editorPath.isBlank()) "未打开" else state.editorPath) }
        item {
            ShellGroup {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    M3EField(path, { path = it }, "路径，如 src/Main.kt 或 README.md",
                        Modifier.fillMaxWidth(), M3EIconGlyph.DESCRIPTION)
                    ShellButton("加载 / 新建文件", {
                        val p = path.trim().trimStart('/')
                        if (p.isBlank() || repo == null) return@ShellButton
                        vm.openEditor(p)
                    }, Modifier.fillMaxWidth(), glyph = M3EIconGlyph.EDIT)
                    Text("已存在的文件会读取内容；不存在的路径按新文件提交。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f))
                }
            }
        }
        item { ShellSectionLabel("编辑器", trailing = "$lineCount 行") }
        item {
            ShellGroup {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = state.editorText, onValueChange = vm::onEditorText,
                        enabled = state.editorPath.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().height(320.dp),
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = FontFamily.Monospace, fontSize = 13.sp, lineHeight = 20.sp),
                        shape = MaterialTheme.shapes.small,
                        placeholder = { Text("先加载或新建一个文件，然后在这里写代码。") })
                    OutlinedTextField(value = state.editorMessage,
                        onValueChange = vm::onEditorMessage,
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        shape = MaterialTheme.shapes.small,
                        placeholder = { Text("提交信息") })
                    ShellButton(if (state.editorSaving) "正在提交…" else "保存并提交",
                        { if (!state.editorSaving) vm.saveEditor() },
                        Modifier.fillMaxWidth(), glyph = M3EIconGlyph.UPLOAD)
                    ShellButton("查看 Actions 运行与日志",
                        { vm.openActions(); nav("actions") },
                        Modifier.fillMaxWidth(), glyph = M3EIconGlyph.TERMINAL)
                    Text("提交到仓库默认分支；令牌需 repo 写权限。配置了 Actions 的仓库会自动编译，也可手动触发工作流。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f))
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}
