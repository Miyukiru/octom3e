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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.miyukiru.octonya.data.MainViewModel
import io.github.miyukiru.octonya.data.UiState
import io.github.miyukiru.octonya.ui.components.M3EIconGlyph
import io.github.miyukiru.octonya.ui.shell.ShellButton
import io.github.miyukiru.octonya.ui.shell.ShellGroup
import io.github.miyukiru.octonya.ui.shell.ShellIconButton
import io.github.miyukiru.octonya.ui.shell.ShellListRow
import io.github.miyukiru.octonya.ui.shell.ShellSectionLabel
import io.github.miyukiru.octonya.ui.shell.ShellTopBar

/** 历史 Star 收藏列表：GET /user/starred，按收藏时间倒序；可在此取消收藏。 */
@Composable
fun StarredScreen(vm: MainViewModel, state: UiState, nav: (String) -> Unit, back: () -> Unit) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)) {
        item {
            ShellTopBar("我的收藏", subtitle = "${state.starredRepos.size} 个 starred 仓库",
                leadingGlyph = M3EIconGlyph.ARROW_BACK, onLeading = back,
                actions = { ShellIconButton(M3EIconGlyph.REFRESH) { vm.loadStarred() } })
        }
        item {
            ShellButton("刷新收藏列表", { vm.loadStarred() },
                Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                glyph = M3EIconGlyph.REFRESH)
        }
        item { ShellSectionLabel("按收藏时间", trailing = if (state.starLoading) "加载中" else "") }
        if (state.starredRepos.isEmpty() && !state.starLoading) item {
            Text("还没有点过 Star", style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp))
        }
        items(state.starredRepos, key = { it.fullName }) { repo ->
            ShellGroup {
                ShellListRow(title = repo.name, subtitle = repo.fullName,
                    glyph = M3EIconGlyph.STAR, trailing = "★ ${repo.stars}",
                    onClick = { vm.openRepo(repo); nav("repo") })
            }
            Spacer(Modifier.height(2.dp))
        }
    }
}
