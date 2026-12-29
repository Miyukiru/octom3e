package io.github.miyukiru.octonya.ui

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import coil.compose.AsyncImage
import io.github.miyukiru.octonya.data.MainViewModel
import io.github.miyukiru.octonya.data.UiState
import io.github.miyukiru.octonya.theme.full
import io.github.miyukiru.octonya.ui.components.M3EFeaturedContainer
import io.github.miyukiru.octonya.ui.components.M3EIcon
import io.github.miyukiru.octonya.ui.components.M3EIconGlyph
import io.github.miyukiru.octonya.ui.components.M3EIconSize
import io.github.miyukiru.octonya.ui.components.M3EPillButton
import io.github.miyukiru.octonya.ui.components.PageHeader
import io.github.miyukiru.octonya.ui.components.M3EPillProgress
import io.github.miyukiru.octonya.ui.components.M3ERow

@Composable
fun HomeScreen(vm: MainViewModel, state: UiState, nav: (String) -> Unit) {
    val ctx = LocalContext.current
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { PageHeader("我的主页", "个人资料与仓库概览") }
        item {
            M3EFeaturedContainer(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp)) {
                    AsyncImage(model = state.user?.avatarUrl, contentDescription = "头像",
                        modifier = Modifier.size(64.dp).clip(MaterialTheme.shapes.full))
                    Spacer(Modifier.height(12.dp))
                    Text(state.user?.name ?: state.user?.login ?: "加载中…",
                        style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text("@${state.user?.login.orEmpty()}", style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary)
                    state.user?.bio?.let { Spacer(Modifier.height(8.dp)); Text(it,
                        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface) }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Stat(M3EIconGlyph.BOOKMARKS, "${state.user?.publicRepos ?: 0} 仓库")
                        Stat(M3EIconGlyph.PERSON, "${state.user?.followers ?: 0} 粉丝")
                        Stat(M3EIconGlyph.FAVORITE, "${state.user?.following ?: 0} 关注")
                    }
                    Spacer(Modifier.height(12.dp))
                    M3EPillButton(onClick = { nav("profile") }, label = "管理个人主页")
                }
            }
        }
        item { Text("我的仓库", style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground) }
        if (state.repos.isEmpty() && !state.loading) item {
            io.github.miyukiru.octonya.ui.components.M3EEmptyState(
                M3EIconGlyph.FOLDER, "还没有仓库", "去 GitHub 创建一个吧") }
        if (state.loading) item { M3EPillProgress() }
        items(state.repos, key = { it.id }) { repo ->
            M3ERow(Modifier.fillMaxWidth(), onClick = { vm.openRepo(repo); nav("repo") },
                headline = { Text(repo.name, style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface) },
                supporting = { Text(buildString {
                    repo.description?.let { append(it.take(80)) }
                    repo.language?.let { if (isNotEmpty()) append(" · "); append(it) }
                }.ifBlank { "暂无描述" }, style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface) },
                leading = { M3EIcon(if (repo.private) M3EIconGlyph.ARCHIVE else M3EIconGlyph.FOLDER,
                    size = M3EIconSize.HERO, tint = MaterialTheme.colorScheme.secondary) },
                trailing = { Row(verticalAlignment = Alignment.CenterVertically) {
                    M3EIcon(M3EIconGlyph.STAR, size = M3EIconSize.INLINE, tint = MaterialTheme.colorScheme.tertiary)
                    Text("${repo.stars}", style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface) } })
        }
        item { M3EPillButton(onClick = {
            ctx.startActivity(Intent(Intent.ACTION_VIEW,
                (state.user?.htmlUrl ?: "https://github.com").toUri()))
        }, label = "在浏览器打开主页") }
    }
}

@Composable private fun Stat(glyph: M3EIconGlyph, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        M3EIcon(glyph, size = M3EIconSize.INLINE, tint = MaterialTheme.colorScheme.tertiary)
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}
