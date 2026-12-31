package io.github.miyukiru.octonya.ui

import android.content.Intent
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import io.github.miyukiru.octonya.data.ForkTerm
import io.github.miyukiru.octonya.data.MainViewModel
import io.github.miyukiru.octonya.data.UiState
import io.github.miyukiru.octonya.ui.components.M3EChip
import io.github.miyukiru.octonya.ui.components.M3EIcon
import io.github.miyukiru.octonya.ui.components.M3EIconGlyph
import io.github.miyukiru.octonya.ui.components.M3EIconSize
import io.github.miyukiru.octonya.ui.shell.ShellButton
import io.github.miyukiru.octonya.ui.shell.ShellGroup
import io.github.miyukiru.octonya.ui.shell.ShellGroupDivider
import io.github.miyukiru.octonya.ui.shell.ShellIconAction
import io.github.miyukiru.octonya.ui.shell.ShellIconButton
import io.github.miyukiru.octonya.ui.shell.ShellListRow
import io.github.miyukiru.octonya.ui.shell.ShellSectionLabel
import io.github.miyukiru.octonya.ui.shell.ShellTopBar
import io.github.miyukiru.octonya.util.downloadWithMirror
import io.github.miyukiru.octonya.util.readmeLanguageLabel

private val REPO_TABS = listOf("概览", "代码", "提交", "PR", "Releases", "Issues")
private val REPO_TAB_GLYPHS = listOf(
    M3EIconGlyph.DESCRIPTION, M3EIconGlyph.CODE, M3EIconGlyph.HISTORY,
    M3EIconGlyph.CALL_MERGE, M3EIconGlyph.ARCHIVE, M3EIconGlyph.INFO)

@Composable
fun RepoDetailScreen(vm: MainViewModel, state: UiState, nav: (String) -> Unit, back: () -> Unit) {
    val repo = state.selectedRepo ?: return
    val ctx = LocalContext.current
    // tab 提升到 ViewModel：从代码/diff/文件预览返回时不会掉回「概览」
    val tab = state.repoTab
    val starred = repo.fullName.lowercase() in state.starredIds

    fun shareRepo() {
        runCatching {
            ctx.startActivity(Intent.createChooser(
                Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, "${repo.fullName}\nhttps://github.com/${repo.fullName}")
                    putExtra(Intent.EXTRA_SUBJECT, repo.fullName)
                }, "分享仓库"))
        }
    }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)) {
        item {
            ShellTopBar(repo.name, subtitle = repo.fullName,
                leadingGlyph = M3EIconGlyph.ARROW_BACK,
                onLeading = { vm.closeRepo(); back() },
                actions = {
                    ShellIconButton(M3EIconGlyph.OPEN_IN_NEW) { shareRepo() }
                    Spacer(Modifier.size(6.dp))
                    ShellIconButton(M3EIconGlyph.STAR,
                        onClick = { vm.toggleStar(repo) },
                        tint = if (starred) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.size(6.dp))
                    ShellIconButton(M3EIconGlyph.CALL_MERGE) { vm.forkRepo(repo) }
                    Spacer(Modifier.size(6.dp))
                    ShellIconButton(M3EIconGlyph.PLAY_ARROW) { vm.openActions(); nav("actions") }
                    // 复刻仓库的 Issues / 讨论归原仓库：顶栏直接给一个参与讨论入口
                    state.issuesFromParent?.let { p ->
                        Spacer(Modifier.size(6.dp))
                        ShellIconButton(M3EIconGlyph.FORUM) {
                            vm.openWeb("https://github.com/$p/discussions", "讨论 Discussions")
                        }
                    }
                })
        }
        item {
            ShellGroup {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Meta(M3EIconGlyph.STAR, "${repo.stars}")
                        Meta(M3EIconGlyph.CALL_MERGE, "${repo.forks}")
                        repo.language?.let { Meta(M3EIconGlyph.CODE, it) }
                        Meta(M3EIconGlyph.PUBLIC, repo.defaultBranch)
                    }
                    repo.description?.takeIf { it.isNotBlank() }?.let {
                        Text(it, style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f))
                    }
                }
                ShellGroupDivider()
                Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ShellButton("源码包", {
                        downloadWithMirror(ctx, state.settings,
                            "https://github.com/${repo.fullName}/archive/refs/heads/${repo.defaultBranch}.zip")
                    }, Modifier.weight(1f), glyph = M3EIconGlyph.DOWNLOAD)
                    ShellButton(ForkTerm.of(state.settings.forkTerm).action,
                        { vm.loadForksOf(repo); nav("forks") },
                        Modifier.weight(1f), filled = false, glyph = M3EIconGlyph.CALL_MERGE)
                    ShellButton("分享", ::shareRepo, Modifier.weight(1f), filled = false, glyph = M3EIconGlyph.SHARE)
                    ShellButton(if (starred) "已收藏" else "Star", { vm.toggleStar(repo) },
                        Modifier.weight(1f), filled = !starred, glyph = M3EIconGlyph.STAR)
                }
            }
        }
        item {
            // 一整条分组框内分段切换：不再 6 个独立椭圆框，概览同样带矢量图标
            ShellGroup(Modifier.padding(vertical = 4.dp)) {
                Row(Modifier.fillMaxWidth().padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    REPO_TABS.forEachIndexed { i, t ->
                        val on = tab == i
                        val g = REPO_TAB_GLYPHS.getOrNull(i)
                        Surface(
                            onClick = { vm.setRepoTab(i) },
                            modifier = Modifier.weight(1f).height(44.dp),
                            shape = MaterialTheme.shapes.small,
                            color = if (on) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                            else Color.Transparent) {
                            Row(verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center) {
                                g?.let {
                                    M3EIcon(it, size = M3EIconSize.INLINE,
                                        tint = if (on) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                }
                                Spacer(Modifier.width(4.dp))
                                Text(t, style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    color = if (on) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                            }
                        }
                    }
                }
            }
        }

        when (tab) {
            0 -> {
                item { ShellSectionLabel("README",
                    trailing = if (state.readmeVariants.size > 1) "${state.readmeVariants.size} 种语言" else null) }
                item {
                    // 宽屏双栏时右栏较窄：按实际可用宽度收紧左右边距，
                    // 避免 README 文字/图片被挤成窄条、表格与徽章换行错乱。
                    BoxWithConstraints(Modifier.fillMaxWidth()) {
                    val pad = if (maxWidth < 420.dp) 10.dp else 20.dp
                    Column(Modifier.padding(horizontal = pad)) {
                        if (state.readmeVariants.size > 1) {
                            ReadmeLanguageRow(state.readmeVariants,
                                state.readmePath.ifBlank { state.readmeVariants.first() },
                                vm::switchReadme)
                        }
                        if (state.readme == null) {
                            Text("正在加载 README…", style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        } else {
                            // 相对图片按 README 所在目录解析（docs/README.md 里的 ./assets/x.png）
                            val dir = state.readmePath.substringBeforeLast('/', "")
                                .takeIf { it.isNotBlank() }?.let { "$it/" }.orEmpty()
                            MarkdownView(state.readme,
                                imageBase = "https://raw.githubusercontent.com/${repo.fullName}/${repo.defaultBranch}/$dir")
                        }
                    }
                    }
                }
            }
            1 -> {
                item { ShellSectionLabel("代码", trailing = "/${state.treePath}") }
                if (state.treePath.isNotEmpty()) item {
                    ShellIconAction(M3EIconGlyph.ARROW_BACK,
                        onClick = { vm.openTreePath(state.treePath.substringBeforeLast('/', "")) },
                        modifier = Modifier.padding(horizontal = 16.dp))
                }
                val prefix = if (state.treePath.isEmpty()) "" else "${state.treePath}/"
                val children = state.tree.mapNotNull { item ->
                    val path = item.path
                    if (!path.startsWith(prefix) || path == state.treePath) return@mapNotNull null
                    val rest = path.removePrefix(prefix)
                    if (rest.isEmpty()) return@mapNotNull null
                    if (item.type == "tree" || rest.contains('/')) {
                        val dir = rest.substringBefore('/')
                        if (dir == state.treePath.substringAfterLast('/', "")) return@mapNotNull null
                        Triple(prefix + dir, true, 0L)
                    } else Triple(path, false, item.size)
                }.distinctBy { it.first }
                    .sortedWith(compareBy({ !it.second }, { it.first }))
                items(children, key = { it.first }) { (path, isDir, size) ->
                    ShellGroup {
                        ShellListRow(title = path.removePrefix(prefix),
                            subtitle = if (isDir) "目录" else "$size B",
                            glyph = glyphForPath(path, isDir),
                            onClick = {
                                if (isDir) vm.openTreePath(path)
                                else { vm.openFile(path); nav("file") }
                            })
                    }
                }
            }
            2 -> {
                item { ShellSectionLabel("提交记录", trailing = "${state.commits.size}") }
                items(state.commits, key = { it.sha }) { c ->
                    ShellGroup {
                        ShellListRow(title = c.commit.message.lineSequence().first(),
                            subtitle = "${c.sha.take(7)} · ${c.commit.author.name} · ${c.commit.author.date.take(10)}",
                            glyph = M3EIconGlyph.HISTORY,
                            onClick = { vm.openCommitDiff(c); nav("diff") })
                    }
                }
            }
            3 -> {
                item { ShellSectionLabel("Pull Requests", trailing = "${state.pulls.size}") }
                items(state.pulls, key = { it.number }) { pr ->
                    ShellGroup {
                        ShellListRow(title = pr.title,
                            subtitle = "#${pr.number} · ${pr.user?.login.orEmpty()} · ${pr.createdAt.take(10)}",
                            glyph = M3EIconGlyph.CALL_MERGE,
                            onClick = { vm.openPrDiff(pr); nav("diff") })
                    }
                }
            }
            4 -> {
                item { ShellSectionLabel("Releases", trailing = "${state.releases.size}") }
                items(state.releases, key = { it.id }) { r ->
                    ShellGroup {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(r.name.ifBlank { r.tagName },
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary)
                            Text("${r.tagName} · ${r.publishedAt.replace('T', ' ').take(16)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            // Release 说明同样走结构化 Markdown 渲染（含表格），不再用纯文本
                            MarkdownView(r.body.orEmpty())
                            // 一个分组框、逐行统一风格：不再拆成实心胶囊 + 两枚描边椭圆框
                            val ops = buildList {
                                r.assets.forEach { a ->
                                    val mib = "%.2f MiB".format(a.size / 1048576.0)
                                    val when_ = r.publishedAt.replace('T', ' ').take(16)
                                    add(Triple(a.name, "$mib · $when_ · 镜像加速", a.browserDownloadUrl))
                                }
                                add(Triple("zip 源码", "${r.tagName} 源码归档 · ${r.publishedAt.take(10)}", r.zipballUrl))
                                add(Triple("tar 源码", "${r.tagName} 源码归档 · ${r.publishedAt.take(10)}", r.tarballUrl))
                            }
                            if (ops.isNotEmpty()) Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth()
                                    .border(1.dp,
                                        MaterialTheme.colorScheme.outline.copy(alpha = 0.14f),
                                        MaterialTheme.shapes.small)) {
                                Column {
                                    ops.forEachIndexed { i, (name, desc, url) ->
                                        if (i > 0) ShellGroupDivider()
                                        ShellListRow(name, subtitle = desc,
                                            glyph = M3EIconGlyph.DOWNLOAD,
                                            onClick = { downloadWithMirror(ctx, state.settings, url) })
                                    }
                                }
                            }
                        }
                    }
                }
            }
            5 -> {
                val parent = state.issuesFromParent
                if (parent != null) item {
                    // GitHub 默认关闭 fork 仓库的 Issues / Discussions，都归原仓库
                    ShellGroup {
                        ShellListRow("来自原仓库的 Issues",
                            subtitle = "${ForkTerm.of(state.settings.forkTerm).fromParent(parent)} · GitHub 不开放复刻仓库的 Issues 与讨论",
                            glyph = M3EIconGlyph.INFO)
                        ShellGroupDivider()
                        ShellListRow("参与讨论 Discussions",
                            subtitle = "在应用内打开 $parent/discussions，网页登录后即可发帖",
                            glyph = M3EIconGlyph.FORUM,
                            onClick = { vm.openWeb("https://github.com/$parent/discussions", "讨论 Discussions") })
                        ShellGroupDivider()
                        ShellListRow("发起新讨论",
                            subtitle = "直接打开 $parent/discussions/new",
                            glyph = M3EIconGlyph.ADD_COMMENT,
                            onClick = { vm.openWeb("https://github.com/$parent/discussions/new", "发起新讨论") })
                        ShellGroupDivider()
                        ShellListRow("新建 Issue",
                            subtitle = "GitHub 不开放复刻仓库的 Issues，跳转到原仓库提交",
                            glyph = M3EIconGlyph.EDIT,
                            onClick = { vm.openWeb("https://github.com/$parent/issues/new", "新建 Issue") })
                        ShellGroupDivider()
                        ShellListRow("打开原仓库", subtitle = parent,
                            glyph = M3EIconGlyph.CALL_MERGE,
                            onClick = { vm.openParentRepo(parent); vm.setRepoTab(0) })
                    }
                }
                item { ShellSectionLabel("Issues", trailing = "${state.issues.size}") }
                items(state.issues, key = { it.number }) { issue ->
                    ShellGroup {
                        ShellListRow(title = issue.title,
                            subtitle = "#${issue.number} · ${issue.user?.login.orEmpty()}",
                            glyph = M3EIconGlyph.INFO,
                            onClick = { vm.openWeb(issue.htmlUrl, "#${issue.number} ${issue.title}") })
                    }
                }
            }
        }
    }
}

@Composable
private fun Meta(glyph: M3EIconGlyph, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        M3EIcon(glyph, size = M3EIconSize.INLINE,
            tint = MaterialTheme.colorScheme.tertiary)
        Spacer(Modifier.size(4.dp))
        Text(text, style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f))
    }
}


/** README 语言切换：仅在仓库根目录确实存在多份 README 时显示，矢量图标 chip 组。 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReadmeLanguageRow(variants: List<String>, current: String,
                              onSelect: (String) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.padding(bottom = 12.dp)) {
        variants.forEach { path ->
            M3EChip(readmeLanguageLabel(path), path == current,
                { if (path != current) onSelect(path) },
                glyph = M3EIconGlyph.LANGUAGE)
        }
    }
}
