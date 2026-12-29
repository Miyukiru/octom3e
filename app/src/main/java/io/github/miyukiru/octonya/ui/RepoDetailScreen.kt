package io.github.miyukiru.octonya.ui

import android.content.Intent
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.core.net.toUri
import io.github.miyukiru.octonya.data.MainViewModel
import io.github.miyukiru.octonya.data.UiState
import io.github.miyukiru.octonya.ui.components.M3EChip
import io.github.miyukiru.octonya.ui.components.M3EFeaturedContainer
import io.github.miyukiru.octonya.ui.components.M3EIcon
import io.github.miyukiru.octonya.ui.components.M3EIconGlyph
import io.github.miyukiru.octonya.ui.components.M3EIconSize
import io.github.miyukiru.octonya.ui.components.M3EPillButton
import io.github.miyukiru.octonya.ui.components.M3ERow
import io.github.miyukiru.octonya.util.downloadWithMirror
import io.github.miyukiru.octonya.util.renderMarkdown

private val REPO_TABS = listOf("概览", "代码", "提交", "PR", "Releases", "Issues")

@Composable
fun RepoDetailScreen(vm: MainViewModel, state: UiState, nav: (String) -> Unit, back: () -> Unit) {
    val repo = state.selectedRepo ?: return
    val ctx = LocalContext.current
    var tab by remember { mutableStateOf(0) }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { vm.closeRepo(); back() }) {
                M3EIcon(M3EIconGlyph.ARROW_BACK, size = M3EIconSize.NAV) }
            Text(repo.name, style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground) } }
        item {
            M3EFeaturedContainer(Modifier.fillMaxWidth()) { Column(Modifier.padding(20.dp)) {
                Text(repo.fullName, style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary)
                repo.description?.let { Spacer(Modifier.height(8.dp)); Text(it,
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface) }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Label(M3EIconGlyph.STAR, "${repo.stars} stars")
                    Label(M3EIconGlyph.CALL_MERGE, "${repo.forks} forks")
                    repo.language?.let { Label(M3EIconGlyph.CODE, it) }
                    Label(M3EIconGlyph.PUBLIC, repo.defaultBranch)
                }
                Spacer(Modifier.height(12.dp))
                M3EPillButton(onClick = { downloadWithMirror(ctx, state.settings,
                    "https://github.com/${repo.fullName}/archive/refs/heads/${repo.defaultBranch}.zip") },
                    label = "下载 ${repo.defaultBranch} 源码包")
            } }
        }
        item { Row(Modifier.horizontalScroll(rememberScrollState())) {
            REPO_TABS.forEachIndexed { i, t -> M3EChip(t, tab == i) { tab = i } } } }

        when (tab) {
            0 -> {
                item { Text("README · Markdown 渲染", style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground) }
                item { Text(
                    renderMarkdown(state.readme ?: "暂无 README",
                        MaterialTheme.colorScheme.onSurface, MaterialTheme.colorScheme.primary,
                        MaterialTheme.colorScheme.surfaceContainer),
                    style = MaterialTheme.typography.bodyMedium) }
            }
            1 -> {
                item { Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("路径: /${state.treePath}", style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface)
                    if (state.treePath.isNotEmpty()) M3EPillButton(
                        onClick = { vm.openTreePath(state.treePath.substringBeforeLast('/', "")) }, label = "上一级")
                } }
                val prefix = if (state.treePath.isEmpty()) "" else "${state.treePath}/"
                val children = state.tree.mapNotNull { item ->
                    val p = item.path
                    if (!p.startsWith(prefix)) return@mapNotNull null
                    val rest = p.removePrefix(prefix)
                    if (rest.isEmpty()) return@mapNotNull null
                    if (rest.contains('/')) {
                        val dir = rest.substringBefore('/')
                        if (dir == state.treePath.substringAfterLast('/', "")) return@mapNotNull null
                        Triple("$prefix$dir", true, 0L)
                    } else Triple(p, false, item.size)
                }.distinctBy { it.first }.sortedWith(compareBy({ !it.second }, { it.first }))
                items(children, key = { it.first }) { (path, isDir, size) ->
                    M3ERow(Modifier.fillMaxWidth(), onClick = {
                        if (isDir) vm.openTreePath(path) else { vm.openFile(path); nav("file") } },
                        headline = { Text(path.removePrefix(prefix), style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface) },
                        supporting = { Text(if (isDir) "目录" else "$size B",
                            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface) },
                        leading = { M3EIcon(if (isDir) M3EIconGlyph.FOLDER else M3EIconGlyph.CODE,
                            size = M3EIconSize.LABEL, tint = MaterialTheme.colorScheme.secondary) })
                }
            }
            2 -> {
                if (state.commits.isEmpty()) item { Empty("暂无提交记录") }
                items(state.commits, key = { it.sha }) { c ->
                    M3ERow(Modifier.fillMaxWidth(), onClick = { vm.openCommitDiff(c); nav("diff") },
                        headline = { Text(c.commit.message.lineSequence().first(),
                            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface) },
                        supporting = { Text("${c.sha.take(7)} · ${c.commit.author.name} · ${c.commit.author.date.take(10)}",
                            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface) },
                        leading = { M3EIcon(M3EIconGlyph.HISTORY, size = M3EIconSize.LABEL,
                            tint = MaterialTheme.colorScheme.tertiary) })
                }
            }
            3 -> {
                if (state.pulls.isEmpty()) item { Empty("暂无开放 PR") }
                items(state.pulls, key = { it.number }) { pr ->
                    M3ERow(Modifier.fillMaxWidth(), onClick = { vm.openPrDiff(pr); nav("diff") },
                        headline = { Text(pr.title, style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface) },
                        supporting = { Text("#${pr.number} · ${pr.user?.login.orEmpty()} · ${pr.createdAt.take(10)}",
                            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface) },
                        leading = { M3EIcon(M3EIconGlyph.CALL_MERGE, size = M3EIconSize.LABEL,
                            tint = MaterialTheme.colorScheme.tertiary) })
                }
            }
            4 -> {
                if (state.releases.isEmpty()) item { Empty("暂无 Release") }
                items(state.releases, key = { it.id }) { r ->
                    M3EFeaturedContainer(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) {
                        Text(r.name.ifBlank { r.tagName }, style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary)
                        Text("${r.tagName} · ${r.publishedAt.take(10)}",
                            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                        r.body?.let { Spacer(Modifier.height(8.dp)); Text(it.take(500),
                            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface) }
                        r.assets.forEach { a ->
                            M3EPillButton(onClick = { downloadWithMirror(ctx, state.settings, a.browserDownloadUrl) },
                                label = "下载 ${a.name}") }
                        Spacer(Modifier.height(8.dp))
                        M3EPillButton(onClick = { downloadWithMirror(ctx, state.settings, r.zipballUrl) }, label = "zip 源码")
                        M3EPillButton(onClick = { downloadWithMirror(ctx, state.settings, r.tarballUrl) }, label = "tar 源码")
                    } }
                }
            }
            5 -> {
                if (state.issues.isEmpty()) item { Empty("暂无开放 Issue") }
                items(state.issues, key = { it.number }) { issue ->
                    M3ERow(Modifier.fillMaxWidth(), onClick = {
                        ctx.startActivity(Intent(Intent.ACTION_VIEW, issue.htmlUrl.toUri())) },
                        headline = { Text(issue.title, style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface) },
                        supporting = { Text("#${issue.number} · ${issue.user?.login.orEmpty()}",
                            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface) },
                        leading = { M3EIcon(M3EIconGlyph.INFO, size = M3EIconSize.LABEL,
                            tint = MaterialTheme.colorScheme.tertiary) })
                }
            }
        }
    }
}

@Composable private fun Empty(t: String) = Text(t, style = MaterialTheme.typography.bodyMedium,
    color = MaterialTheme.colorScheme.onSurface)
@Composable private fun Label(glyph: M3EIconGlyph, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        M3EIcon(glyph, size = M3EIconSize.INLINE, tint = MaterialTheme.colorScheme.tertiary)
        Text(text, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}
