package io.github.miyukiru.octonya.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.miyukiru.octonya.data.MainViewModel
import io.github.miyukiru.octonya.data.UiState
import io.github.miyukiru.octonya.ui.components.M3EIconGlyph
import io.github.miyukiru.octonya.ui.shell.ShellGroup
import io.github.miyukiru.octonya.ui.shell.ShellIconButton
import io.github.miyukiru.octonya.ui.shell.ShellListRow
import io.github.miyukiru.octonya.ui.shell.ShellSectionLabel
import io.github.miyukiru.octonya.ui.shell.ShellTopBar

/** 历史 Star 收藏列表：GET /user/starred（star+json，带收藏时间），按收藏时间倒序。 */
@Composable
fun StarredScreen(vm: MainViewModel, state: UiState, nav: (String) -> Unit, back: () -> Unit) {
    // 进入页面即向服务端同步一次，避免从详情页 star 后回到这里仍是旧数据
    LaunchedEffect(Unit) { vm.loadStarred() }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)) {
        item {
            ShellTopBar("我的收藏", subtitle = "${state.starredRepos.size} 个 starred 仓库",
                leadingGlyph = M3EIconGlyph.ARROW_BACK, onLeading = back,
                // 只保留右上角这一个刷新入口
                actions = { ShellIconButton(M3EIconGlyph.REFRESH) { vm.loadStarred() } })
        }
        item { ShellSectionLabel("按收藏时间", trailing = if (state.starLoading) "加载中" else "") }
        if (state.starredRepos.isEmpty() && !state.starLoading) item {
            Text("还没有点过 Star", style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp))
        }
        items(state.starredRepos, key = { it.fullName }) { repo ->
            ShellGroup {
                val at = state.starredTimes[repo.fullName.lowercase()]
                ShellListRow(title = repo.name,
                    subtitle = repo.fullName + (at?.let { " · 收藏于 $it" } ?: ""),
                    glyph = M3EIconGlyph.STAR, trailing = "★ ${repo.stars}",
                    onClick = { vm.openRepo(repo); nav("repo") })
            }
            Spacer(Modifier.height(2.dp))
        }
    }
}
