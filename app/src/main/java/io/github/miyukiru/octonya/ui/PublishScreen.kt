package io.github.miyukiru.octonya.ui

import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import io.github.miyukiru.octonya.data.MainViewModel
import io.github.miyukiru.octonya.data.UiState
import io.github.miyukiru.octonya.ui.components.M3EField
import io.github.miyukiru.octonya.ui.components.M3EIconGlyph
import io.github.miyukiru.octonya.ui.shell.ShellButton
import io.github.miyukiru.octonya.ui.shell.ShellGroup
import io.github.miyukiru.octonya.ui.shell.ShellListRow
import io.github.miyukiru.octonya.ui.shell.ShellSectionLabel
import io.github.miyukiru.octonya.ui.shell.ShellTopBar

/**
 * 推送上传项目：新建仓库 + 通过 Contents API 逐文件提交。
 * 说明：这不是完整 git push（不打包 commit/tree 对象），适合把选中的本地文件一次性发布到新仓库。
 */
@Composable
fun PublishScreen(vm: MainViewModel, state: UiState, back: () -> Unit) {
    val ctx = LocalContext.current
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var privateRepo by remember { mutableStateOf(false) }
    var picked by remember { mutableStateOf(listOf<Pair<String, String>>()) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        picked = uris.mapNotNull { uri ->
            runCatching {
                val bytes = ctx.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return@mapNotNull null
                val label = uri.lastPathSegment?.substringAfterLast('/')?.takeIf { it.isNotBlank() }
                    ?: "file_${uri.hashCode()}"
                label to Base64.encodeToString(bytes, Base64.NO_WRAP)
            }.getOrNull()
        }
    }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { ShellTopBar("发布项目", subtitle = "新建仓库并上传本地文件",
            leadingGlyph = M3EIconGlyph.ARROW_BACK, onLeading = back) }
        item { ShellSectionLabel("仓库信息") }
        item {
            ShellGroup {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    M3EField(name, { name = it }, "仓库名", Modifier.fillMaxWidth())
                    M3EField(desc, { desc = it }, "简介（可选）", Modifier.fillMaxWidth())
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("私有仓库", style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                        Switch(checked = privateRepo, onCheckedChange = { privateRepo = it })
                    }
                }
            }
        }
        item { ShellSectionLabel("选择文件", trailing = "${picked.size} 个") }
        item {
            Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ShellButton("选择文件", { picker.launch(arrayOf("*/*")) }, glyph = M3EIconGlyph.ATTACH_FILE)
                ShellButton("清空", { picked = emptyList() }, filled = false, glyph = M3EIconGlyph.DELETE)
            }
        }
        item {
            ShellGroup {
                if (picked.isEmpty()) {
                    Text("未选择文件。新建仓库会自动初始化 README 与 main 分支。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        modifier = Modifier.padding(16.dp))
                } else picked.forEach { (label, _) ->
                    ShellListRow(title = label, glyph = M3EIconGlyph.CODE,
                        subtitle = "将提交到仓库根目录")
                }
            }
        }
        item { Spacer(Modifier.height(4.dp)) }
        item {
            ShellButton("创建仓库并上传", {
                vm.publishProject(name, desc, privateRepo, picked)
            }, Modifier.padding(horizontal = 16.dp).fillMaxWidth(), glyph = M3EIconGlyph.UPLOAD)
        }
        item {
            Text("通过 GitHub Contents API 逐文件提交，非完整 git push；单次适合少量文本文件，"
                + "二进制与大文件建议使用桌面端 git。",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                modifier = Modifier.padding(horizontal = 20.dp))
        }
    }
}
