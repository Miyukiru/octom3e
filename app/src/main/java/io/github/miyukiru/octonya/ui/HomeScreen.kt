package io.github.miyukiru.octonya.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import io.github.miyukiru.octonya.data.MainViewModel
import io.github.miyukiru.octonya.data.Repo
import io.github.miyukiru.octonya.data.UiState
import io.github.miyukiru.octonya.ui.components.M3EIconGlyph
import io.github.miyukiru.octonya.ui.shell.ShellButton
import io.github.miyukiru.octonya.ui.shell.ShellGroup
import io.github.miyukiru.octonya.ui.shell.ShellGroupDivider
import io.github.miyukiru.octonya.ui.shell.ShellIconButton
import io.github.miyukiru.octonya.ui.shell.ShellListRow
import io.github.miyukiru.octonya.ui.shell.ShellSectionLabel
import io.github.miyukiru.octonya.ui.shell.ShellTopBar

/** 新主页：紧凑顶栏 + 单行资料条 + 分组仓库列表，不再用大标题与大 hero 卡。 */
@Composable
fun HomeScreen(vm: MainViewModel, state: UiState, nav: (String) -> Unit) {
    val u = state.user
    // 长按菜单与二次验证弹层：两层不叠加，返回键先关确认再关菜单
    var pressed by remember { mutableStateOf<Repo?>(null) }
    var confirm by remember { mutableStateOf<Pair<Repo, RepoManageAction>?>(null) }
    BackHandler(enabled = pressed != null || confirm != null) {
        if (confirm != null) confirm = null else pressed = null
    }

    Box(Modifier.fillMaxSize()) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)) {
        item {
            ShellTopBar(
                title = u?.name?.takeIf { it.isNotBlank() } ?: "OctoNya",
                subtitle = u?.let { "@${it.login}" } ?: "第三方 GitHub 客户端",
                actions = {
                    ShellIconButton(M3EIconGlyph.STAR) { vm.loadStarred(); nav("starred") }
                    Spacer(Modifier.size(6.dp))
                    ShellIconButton(M3EIconGlyph.CALL_MERGE) { vm.loadMyForks(); nav("forks") }
                    Spacer(Modifier.size(6.dp))
                    ShellIconButton(M3EIconGlyph.ARCHIVE) { nav("publish") }
                    Spacer(Modifier.size(6.dp))
                    ShellIconButton(M3EIconGlyph.REFRESH) { vm.refresh() }
                })
        }
        item {
            // 资料条：单行头像 + 统计，替代原来的大卡片
            ShellGroup {
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    if (u != null && u.avatarUrl.isNotBlank()) {
                        AsyncImage(model = u.avatarUrl, contentDescription = null,
                            modifier = Modifier.size(44.dp).clip(CircleShape))
                        Spacer(Modifier.size(12.dp))
                    }
                    Column(Modifier.weight(1f)) {
                        Text(u?.name?.takeIf { it.isNotBlank() } ?: u?.login.orEmpty(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.W600,
                            color = MaterialTheme.colorScheme.onSurface)
                        Text("${u?.publicRepos ?: 0} 仓库 · ${u?.followers ?: 0} 粉丝 · ${u?.following ?: 0} 关注",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    }
                    // 统计行右侧矢量按钮：进入粉丝 / 关注列表
                    ShellIconButton(M3EIconGlyph.FAVORITE) { vm.openFollow(0); nav("follow") }
                }
                ShellGroupDivider()
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ShellButton("管理主页", { nav("profile") }, Modifier.weight(1f), glyph = M3EIconGlyph.PERSON)
                    ShellButton("我的收藏", { vm.loadStarred(); nav("starred") },
                        Modifier.weight(1f), filled = false, glyph = M3EIconGlyph.STAR)
                }
            }
        }
        item {
            Box(Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                ContributionGraph(u?.login.orEmpty(), state.settings)
            }
        }
        item { ShellSectionLabel("我的仓库", trailing = "${state.repos.size} 个") }
        if (state.repos.isEmpty()) item {
            Text("暂无仓库", style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp))
        }
        items(state.repos, key = { it.id }) { repo ->
            ShellGroup {
                ShellListRow(
                    title = repo.name,
                    subtitle = repo.description?.takeIf { it.isNotBlank() } ?: repo.fullName,
                    glyph = M3EIconGlyph.FOLDER,
                    badge = if (repo.private) "私密" else "公开",
                    trailing = "★ ${repo.stars}",
                    onClick = { vm.openRepo(repo); nav("repo") },
                    onLongClick = { pressed = repo })
            }
            Spacer(Modifier.height(2.dp))
        }
    }
    // 弹层放在内容层之后绘制，保证完全覆盖、底层文字不透视重叠
    pressed?.let { r ->
        RepoManageSheet(r, onDismiss = { pressed = null },
            onAction = { a -> pressed = null; confirm = r to a })
    }
    confirm?.let { (r, a) ->
        RepoConfirmSheet(r, a, onDismiss = { confirm = null }, onConfirmed = {
            confirm = null
            when (a) {
                RepoManageAction.PUBLIC -> vm.setRepoVisibility(r, false)
                RepoManageAction.PRIVATE -> vm.setRepoVisibility(r, true)
                RepoManageAction.DELETE -> vm.deleteRepo(r)
            }
        })
    }
    }
}
