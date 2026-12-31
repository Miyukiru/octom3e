package io.github.miyukiru.octonya.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.miyukiru.octonya.data.MainViewModel
import io.github.miyukiru.octonya.data.UiState
import io.github.miyukiru.octonya.ui.components.M3EField
import io.github.miyukiru.octonya.ui.components.M3EIconGlyph
import io.github.miyukiru.octonya.ui.shell.AppSheet
import io.github.miyukiru.octonya.ui.shell.SheetActionRow
import io.github.miyukiru.octonya.ui.shell.ShellButton
import io.github.miyukiru.octonya.ui.shell.ShellGroup
import io.github.miyukiru.octonya.ui.shell.ShellListRow
import io.github.miyukiru.octonya.ui.shell.ShellSectionLabel
import io.github.miyukiru.octonya.ui.shell.ShellTopBar

@Composable
fun SearchScreen(vm: MainViewModel, state: UiState, nav: (String) -> Unit) {
    var confirmClear by remember { mutableStateOf(false) }
    BackHandler(enabled = confirmClear) { confirmClear = false }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)) {
            item { ShellTopBar("搜索", subtitle = "关键词 · owner/name · 仓库链接") }
            item {
                ShellGroup {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        M3EField(state.searchQuery, vm::onSearchQueryChange,
                            "输入关键词或粘贴 GitHub 链接", Modifier.fillMaxWidth(),
                            M3EIconGlyph.SEARCH)
                        ShellButton("搜索 / 打开链接", {
                            val q = state.searchQuery.trim()
                            if (q.isBlank()) return@ShellButton
                            vm.addSearchHistory(q)
                            val isLink = q.contains("github.com/", true) ||
                                Regex("^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$").matches(q)
                            if (isLink) vm.openRepoByUrl(q) { nav("repo") } else vm.search()
                        }, Modifier.fillMaxWidth(), glyph = M3EIconGlyph.SEARCH)
                    }
                }
            }
            if (state.settings.searchHistory.isNotEmpty()) {
                item { ShellSectionLabel("搜索历史",
                    trailing = "${state.settings.searchHistory.size} 条") }
                item {
                    ShellGroup {
                        Column(Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            state.settings.searchHistory.forEach { h ->
                                ShellListRow(title = h, subtitle = "点击重新搜索",
                                    glyph = M3EIconGlyph.HISTORY,
                                    onClick = { vm.onSearchQueryChange(h); vm.search() })
                            }
                            ShellButton("清空搜索历史", { confirmClear = true },
                                Modifier.fillMaxWidth(), glyph = M3EIconGlyph.DELETE)
                        }
                    }
                }
            }
            item { ShellSectionLabel("结果", trailing = "${state.searchResults.size} 个") }
            if (state.searchResults.isEmpty()) item {
                Text("试试搜索一个项目，或直接粘贴仓库地址",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp))
            }
            items(state.searchResults, key = { it.id }) { repo ->
                ShellGroup {
                    ShellListRow(title = repo.name, subtitle = repo.description ?: repo.fullName,
                        glyph = M3EIconGlyph.FOLDER, trailing = "★ ${repo.stars}",
                        onClick = { vm.openRepo(repo); nav("repo") })
                }
                Spacer(Modifier.height(2.dp))
            }
        }
        if (confirmClear) ClearHistorySheet(
            count = state.settings.searchHistory.size,
            onDismiss = { confirmClear = false },
            onConfirm = { vm.clearSearchHistory(); confirmClear = false })
    }
}

/** 清空搜索历史的二次验证：与全应用一致的一个分组框两格动作行。 */
@Composable
private fun ClearHistorySheet(count: Int, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AppSheet(title = "清空搜索历史？", onDismiss = onDismiss,
        bottomBar = {
            SheetActionRow(listOf(
                Triple("取消", M3EIconGlyph.CHECK, onDismiss),
                Triple("确认清空", M3EIconGlyph.DELETE, onConfirm)
            ))
        }) {
        Text("将删除本机保存的全部 $count 条搜索记录，此操作不可撤销。",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface)
        Spacer(Modifier.height(6.dp))
        Text("仅清除本机历史，不影响 GitHub 账号、仓库与收藏数据。",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f))
    }
}
