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
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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

@Composable
fun SearchScreen(vm: MainViewModel, state: UiState, nav: (String) -> Unit) {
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
                        val isLink = q.contains("github.com/", true) ||
                            Regex("^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$").matches(q)
                        if (isLink) vm.openRepoByUrl(q) { nav("repo") } else vm.search()
                    }, Modifier.fillMaxWidth(), glyph = M3EIconGlyph.SEARCH)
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
}
